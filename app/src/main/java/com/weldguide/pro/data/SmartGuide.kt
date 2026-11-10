package com.weldguide.pro.data

import kotlin.math.*
import kotlin.random.Random

data class Material(
    val id: String,
    val name: String,
    val density: Double = 7.85, // g/cm3
    val specificHeat: Double = 0.49, // J/g·K approx
    val thermalConductivity: Double = 50.0, // W/m·K
    val carbonEquivalent: Double = 0.3,
    val preheatBase: Int = 0,
    val notes: String = ""
)

data class WeldParams(
    val process: String,
    val materialId: String,
    val thickness: Double,
    val jointType: String,
    val position: String,
    val wireDiameter: Double,
    val gas: String
)

data class CalcResult(
    val currentA: Double,
    val voltageV: Double,
    val wfsMmin: Double,
    val travelSpeedMmMin: Double,
    val heatInputKJmm: Double,
    val efficiency: Double,
    val t85Approx: Double,
    val estimatedPasses: Int,
    val riskScore: Double,
    val preheatSuggestion: String,
    val interpassSuggestion: String = "",
    val tips: List<String>
)

data class Defect(
    val id: String,
    val name: String,
    val keywords: List<String>,
    val causes: List<String>,
    val fixes: List<String>
)

data class Diagnosis(
    val defect: Defect,
    val confidence: Int
)

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val procedureId: String,
    val category: String = ""
)

object SmartGuide {

    val materials: Map<String, Material> = mapOf(
        "mild_steel" to Material("mild_steel", "Мягкая сталь", carbonEquivalent = 0.25, preheatBase = 0),
        "stainless" to Material("stainless", "Нержавейка", thermalConductivity = 15.0, carbonEquivalent = 0.1, notes = "Низкая теплопроводность"),
        "aluminum" to Material("aluminum", "Алюминий", density = 2.7, thermalConductivity = 200.0, carbonEquivalent = 0.0, notes = "Высокая теплопроводность, очистка оксида"),
        "high_strength" to Material("high_strength", "Высокопрочная", carbonEquivalent = 0.45, preheatBase = 50),
        "duplex" to Material("duplex", "Дуплекс", thermalConductivity = 15.0, carbonEquivalent = 0.3, notes = "Контроль интерметаллидов"),
        "s355" to Material("s355", "S355", carbonEquivalent = 0.40, preheatBase = 20),
        "pipeline_x65" to Material("pipeline_x65", "Pipeline X65", carbonEquivalent = 0.42, preheatBase = 50),
        "chromoly_4130" to Material("chromoly_4130", "4130 Chromoly", carbonEquivalent = 0.55, preheatBase = 150),
        "s460" to Material("s460", "S460", carbonEquivalent = 0.48, preheatBase = 75),
        "hardox" to Material("hardox", "Hardox", carbonEquivalent = 0.50, preheatBase = 100),
        "p91" to Material("p91", "P91 (9Cr-1Mo)", carbonEquivalent = 1.2, preheatBase = 200, notes = "Высокотемпературная, строгий контроль"),
        "weathering" to Material("weathering", "Атмосферостойкая (Corten)", carbonEquivalent = 0.40, preheatBase = 20)
    )

    private val defects = listOf(
        Defect("porosity", "Пористость", listOf("поры", "пористость", "газовая", "pores"), 
            listOf("Загрязнение поверхности", "Неправильный газ", "Сквозняк", "Влажная проволока"),
            listOf("Очистить металл", "Проверить расход газа", "Увеличить stick-out контроль", "Сухая проволока")),
        Defect("crack", "Трещина", listOf("трещина", "crack", "горячая", "холодная"),
            listOf("Высокий CE", "Быстрое охлаждение", "Высокий HI", "Водород"),
            listOf("Подогрев", "Снизить HI", "Пост-нагрев", "Низководородные материалы")),
        Defect("undercut", "Подрез", listOf("подрез", "undercut"),
            listOf("Высокий ток", "Быстрая скорость", "Неправильный угол"),
            listOf("Снизить ток", "Замедлить", "Угол горелки 10-15°")),
        Defect("lack_fusion", "Непровар", listOf("непровар", "непроплавление", "lack of fusion"),
            listOf("Низкий ток", "Загрязнение", "Неправильная подготовка"),
            listOf("Увеличить ток", "Очистить", "Правильный угол и скорость")),
        Defect("slag", "Шлаковые включения", listOf("шлак", "slag"),
            listOf("Неправильная техника", "Низкий ток"),
            listOf("Очистка между проходами", "Правильный угол")),
        Defect("distortion", "Деформация", listOf("деформация", "коробление", "distortion"),
            listOf("Высокий HI", "Несимметричная сварка"),
            listOf("Снизить HI", "Чередование сторон", "Зажимы")),
        Defect("spatter", "Брызги", listOf("брызги", "spatter"),
            listOf("Высокое напряжение", "Загрязнение"),
            listOf("Настроить U/I", "Очистить")),
        Defect("overlap", "Наплыв", listOf("наплыв", "overlap"),
            listOf("Низкая скорость", "Избыток металла"),
            listOf("Увеличить скорость", "Снизить подачу"))
    )

    fun calculate(params: WeldParams): CalcResult {
        val mat = materials[params.materialId] ?: materials["mild_steel"]!!
        val processFactor = when (params.process) {
            "MIG" -> 1.0; "TIG" -> 0.8; "MMA" -> 0.9; "FCAW" -> 1.05; "SAW" -> 1.2; else -> 1.0
        }
        val posFactor = when (params.position) {
            "1G", "1F" -> 1.0; "2F" -> 0.95; "3G" -> 0.85; "4G" -> 0.8; "5G", "6G" -> 0.75; else -> 1.0
        }
        val jointFactor = when (params.jointType) {
            "butt" -> 1.0; "fillet" -> 0.9; "lap" -> 0.95; else -> 1.0
        }

        val baseCurrent = 180.0 + (params.thickness * 8.0) + (params.wireDiameter * 40.0)
        val current = (baseCurrent * processFactor * posFactor * jointFactor).coerceIn(60.0, 400.0)
        val voltage = when (params.process) {
            "MIG" -> 18.0 + (current / 40.0)
            "TIG" -> 12.0 + (current / 50.0)
            else -> 20.0 + (current / 45.0)
        }.coerceIn(10.0, 36.0)
        val wfs = (current / 25.0) * (params.wireDiameter / 1.2).coerceAtLeast(0.5)
        val travel = (250.0 * posFactor).coerceIn(100.0, 450.0)
        val efficiency = when (params.process) {
            "MIG", "FCAW" -> 0.8; "TIG" -> 0.6; "MMA" -> 0.75; "SAW" -> 0.95; else -> 0.8
        }
        val hi = (voltage * current * 60.0) / (travel * 1000.0) * efficiency
        val t85 = (mat.thermalConductivity / 10.0) * (params.thickness / 6.0) * (hi * 0.5) + Random.nextDouble(1.0, 3.0)
        val passes = max(1, ceil(params.thickness / 4.0).toInt())
        val risk = (mat.carbonEquivalent * 40 + (if (params.thickness > 12) 20 else 0) + (if (params.position in listOf("3G","4G","5G","6G")) 15 else 0)).coerceIn(0.0, 100.0)
        val preheat = if (mat.preheatBase > 0 || mat.carbonEquivalent > 0.4 || params.thickness > 15) 
            "${mat.preheatBase + (params.thickness * 2).toInt()} °C" else "Не требуется / ≤20 °C"
        val interpass = if (params.thickness > 10) "150-250 °C" else "≤150 °C"

        val tips = mutableListOf<String>()
        if (mat.notes.isNotEmpty()) tips.add(mat.notes)
        if (params.position in listOf("3G", "4G")) tips.add("Вертикаль/потолок: меньший ток, короткая дуга")
        if (params.gas.contains("CO2", ignoreCase = true) && params.process == "MIG") tips.add("CO2 увеличивает проплавление, но больше брызг")
        tips.add("Всегда проверяйте WPS и квалификацию сварщика")

        return CalcResult(current, voltage, wfs, travel, hi, efficiency, t85, passes, risk, preheat, interpass, tips)
    }

    fun shopBrief(params: WeldParams): String {
        val calc = calculate(params)
        return buildString {
            append("Цеховой бриф для ${params.process} / ${materials[params.materialId]?.name ?: params.materialId}\n")
            append("Толщина ${params.thickness} мм, позиция ${params.position}, ${params.jointType}\n")
            append("Рекомендуемый газ: ${params.gas} (проверьте расход 12-18 л/мин)\n")
            append("Подогрев: ${calc.preheatSuggestion}\n")
            append("Interpass: ${calc.interpassSuggestion}\n")
            append("Ожидаемый HI ≈ ${"%.2f".format(calc.heatInputKJmm)} кДж/мм — контролируйте t8/5 ≈ ${"%.1f".format(calc.t85Approx)} с\n")
            if (calc.riskScore > 50) append("⚠ Повышенный риск трещин — дополнительный контроль\n")
            append("Техника: чистая поверхность, правильный stick-out, равномерная скорость.")
        }
    }

    fun diagnoseWithConfidence(query: String): List<Diagnosis> {
        val q = query.lowercase()
        return defects.mapNotNull { def ->
            val matches = def.keywords.count { q.contains(it) }
            if (matches > 0) {
                val conf = (60 + matches * 15 + Random.nextInt(0, 10)).coerceAtMost(98)
                Diagnosis(def, conf)
            } else null
        }.sortedByDescending { it.confidence }
    }

    fun suggestAdjustments(params: WeldParams, issue: String): List<String> {
        val diags = diagnoseWithConfidence(issue)
        return diags.firstOrNull()?.defect?.fixes ?: listOf("Уточните описание дефекта")
    }

    fun related(procedureId: String): List<String> {
        val map = mapOf(
            "kcp-overview" to listOf("mode-switch", "keypad-numpad"),
            "mode-switch" to listOf("kcp-overview", "hmi-keys"),
            "keypad-numpad" to listOf("kcp-overview")
        )
        return map[procedureId] ?: emptyList()
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Перед сваркой всегда проверяйте enabling switch в центральном положении в T1/T2.",
            "Для высокопрочных сталей контролируйте t8/5 — слишком быстрое охлаждение повышает риск трещин.",
            "Пористость чаще всего от загрязнения или неправильного газа. Очистите и проверьте расход.",
            "В позиции 3G/4G снижайте ток на 10-15% и используйте короткую дугу.",
            "SM-2 помогает запоминать: повторяйте слабые процедуры чаще."
        )
        return tips[Random.nextInt(tips.size)]
    }

    fun nextAction(completedIds: Set<String>): String {
        val done = completedIds.size
        return if (done == 0) "Начните с обзора пульта KCP"
        else if (done < 5) "Продолжайте базовые процедуры интерфейса"
        else "Отличная работа! Попробуйте квиз или калькулятор параметров."
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weak: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = 5 + completedIds.size.coerceAtMost(5)
        return if (weak.isNotEmpty() || (lastTotal > 0 && lastScore * 100 / lastTotal < 70)) base + 3 else base
    }

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        val pool = listOf(
            QuizQuestion("В каком режиме enabling switch обязателен?", listOf("T1/T2", "AUT", "AUT EXT", "Всегда"), 0, "mode-switch"),
            QuizQuestion("Что означает E-STOP на пульте?", listOf("Аварийный останов", "Включение приводов", "Смена режима", "Старт программы"), 0, "kcp-overview"),
            QuizQuestion("Для снижения риска трещин при высоком CE рекомендуется:", listOf("Подогрев", "Увеличить скорость", "Снизить газ", "Больше тока"), 0, "diagnostics"),
            QuizQuestion("HI (тепловой ввод) измеряется в:", listOf("кДж/мм", "A", "V", "м/мин"), 0, "calculator"),
            QuizQuestion("Space Mouse используется для:", listOf("Ручного перемещения", "Ввода текста", "Смены режима", "Диагностики"), 0, "kcp-overview")
        )
        return pool.shuffled().take(count.coerceAtMost(pool.size))
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) score * 100 / total else 0
        return "Сертификат обучения WeldGuide Pro\nПройдено процедур: ${completedIds.size}\nСтрик: $streak дней\nПоследний квиз: $score/$total ($pct%)\nУчебный результат — продолжайте практику на реальном оборудовании."
    }

    fun updateSm2(quality: Int, ease: Double, interval: Int): Pair<Double, Int> {
        val newEase = (ease + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02))).coerceAtLeast(1.3)
        val newInterval = when (quality) {
            5 -> (interval * newEase).toInt().coerceAtLeast(1)
            4 -> (interval * 1.2).toInt()
            else -> 1
        }
        return newEase to newInterval
    }
}
