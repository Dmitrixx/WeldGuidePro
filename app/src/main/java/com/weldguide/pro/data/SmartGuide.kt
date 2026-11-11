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
        "stainless" to Material("stainless", "Нержавейка", thermalConductivity = 15.0, carbonEquivalent = 0.1, notes = "Низкая теплопроводность, контроль межпроходной температуры"),
        "aluminum" to Material("aluminum", "Алюминий", density = 2.7, thermalConductivity = 200.0, carbonEquivalent = 0.0, notes = "Высокая теплопроводность, обязательная очистка оксида"),
        "high_strength" to Material("high_strength", "Высокопрочная", carbonEquivalent = 0.45, preheatBase = 50),
        "duplex" to Material("duplex", "Дуплекс", thermalConductivity = 15.0, carbonEquivalent = 0.3, notes = "Контроль интерметаллидов, ограничение HI"),
        "s355" to Material("s355", "S355", carbonEquivalent = 0.40, preheatBase = 20),
        "pipeline_x65" to Material("pipeline_x65", "Pipeline X65", carbonEquivalent = 0.42, preheatBase = 50),
        "chromoly_4130" to Material("chromoly_4130", "4130 Chromoly", carbonEquivalent = 0.55, preheatBase = 150),
        "s460" to Material("s460", "S460", carbonEquivalent = 0.48, preheatBase = 75),
        "hardox" to Material("hardox", "Hardox", carbonEquivalent = 0.50, preheatBase = 100),
        "p91" to Material("p91", "P91 (9Cr-1Mo)", carbonEquivalent = 1.2, preheatBase = 200, notes = "Высокотемпературная, строгий контроль температуры и PWHT"),
        "weathering" to Material("weathering", "Атмосферостойкая (Corten)", carbonEquivalent = 0.40, preheatBase = 20),
        "titanium" to Material("titanium", "Титан", density = 4.5, thermalConductivity = 17.0, carbonEquivalent = 0.0, notes = "Инертная защита, очень чистая среда"),
        "nickel_alloy" to Material("nickel_alloy", "Никелевый сплав (Inconel)", thermalConductivity = 11.0, carbonEquivalent = 0.15, notes = "Низкая теплопроводность, контроль HI"),
        "cast_iron" to Material("cast_iron", "Чугун", carbonEquivalent = 0.8, preheatBase = 150, notes = "Подогрев обязателен, медленное охлаждение"),
        "copper" to Material("copper", "Медь", density = 8.96, thermalConductivity = 400.0, carbonEquivalent = 0.0, notes = "Очень высокая теплопроводность, нужен высокий ток и подогрев")
    )

    private val defects = listOf(
        Defect("porosity", "Пористость", listOf("поры", "пористость", "газовая", "pores", "дыры", "gas holes"), 
            listOf("Загрязнение поверхности", "Неправильный газ", "Сквозняк", "Влажная проволока", "Длинный stick-out", "Недостаток газа"),
            listOf("Очистить металл", "Проверить расход газа 12-18 л/мин", "Укоротить stick-out", "Сухая проволока", "Защита от сквозняка", "Увеличить подачу газа")),
        Defect("crack", "Трещина", listOf("трещина", "crack", "горячая", "холодная", "трещины", "hot crack", "cold crack"),
            listOf("Высокий CE", "Быстрое охлаждение", "Высокий HI", "Водород", "Стресс"),
            listOf("Подогрев", "Снизить HI", "Пост-нагрев", "Низководородные материалы", "Контроль t8/5", "Медленное охлаждение")),
        Defect("undercut", "Подрез", listOf("подрез", "undercut"),
            listOf("Высокий ток", "Быстрая скорость", "Неправильный угол", "Длинная дуга"),
            listOf("Снизить ток на 10-15%", "Замедлить", "Угол горелки 10-15°", "Короткая дуга")),
        Defect("lack_fusion", "Непровар", listOf("непровар", "непроплавление", "lack of fusion", "несплавление"),
            listOf("Низкий ток", "Загрязнение", "Неправильная подготовка", "Длинная дуга", "Быстрая скорость"),
            listOf("Увеличить ток", "Очистить", "Правильный угол и скорость", "Короткая дуга")),
        Defect("slag", "Шлаковые включения", listOf("шлак", "slag", "включения"),
            listOf("Неправильная техника", "Низкий ток", "Плохая очистка", "Много шлака"),
            listOf("Очистка между проходами", "Правильный угол", "Достаточный ток", "Удалить шлак")),
        Defect("distortion", "Деформация", listOf("деформация", "коробление", "distortion", "warping"),
            listOf("Высокий HI", "Несимметричная сварка", "Тонкий металл"),
            listOf("Снизить HI", "Чередование сторон", "Зажимы", "Обратная деформация", "Теплоотвод")),
        Defect("spatter", "Брызги", listOf("брызги", "spatter"),
            listOf("Высокое напряжение", "Загрязнение", "Неправильный газ", "Длинный stick-out"),
            listOf("Настроить U/I", "Очистить", "Проверить газ", "Короткий stick-out")),
        Defect("overlap", "Наплыв", listOf("наплыв", "overlap", "наплывы"),
            listOf("Низкая скорость", "Избыток металла", "Высокая подача"),
            listOf("Увеличить скорость", "Снизить подачу", "Правильный угол")),
        Defect("burnthrough", "Прожог", listOf("прожог", "burn through", "прогар", "burnthrough"),
            listOf("Слишком высокий ток", "Тонкий металл", "Медленная скорость"),
            listOf("Снизить ток", "Увеличить скорость", "Подложка", "Импульсный режим")),
        Defect("incomplete_penetration", "Неполное проплавление", listOf("неполное проплавление", "incomplete penetration", "непроплав"),
            listOf("Низкий ток", "Неправильный зазор", "Плохая подготовка"),
            listOf("Увеличить ток", "Правильный корень", "Проверить подготовку", "Больший угол разделки")),
        Defect("underfill", "Недозаполнение", listOf("недозаполнение", "underfill", "вогнутость"),
            listOf("Низкая подача", "Высокая скорость", "Недостаток проходов"),
            listOf("Увеличить подачу", "Замедлить", "Добавить проход"))
    )

    fun calculate(params: WeldParams): CalcResult {
        val mat = materials[params.materialId] ?: materials["mild_steel"]!!
        val processFactor = when (params.process) {
            "MIG" -> 1.0; "TIG" -> 0.75; "MMA" -> 0.85; "FCAW" -> 1.05; "SAW" -> 1.25; else -> 1.0
        }
        val posFactor = when (params.position) {
            "1G", "1F" -> 1.0; "2F" -> 0.95; "3G" -> 0.82; "4G" -> 0.78; "5G", "6G" -> 0.72; else -> 1.0
        }
        val jointFactor = when (params.jointType) {
            "butt" -> 1.0; "fillet" -> 0.88; "lap" -> 0.93; else -> 1.0
        }

        // Улучшенный базовый ток
        val baseCurrent = when (params.process) {
            "MIG", "FCAW" -> 150.0 + (params.thickness * 14.0) + (params.wireDiameter * 40.0)
            "TIG" -> 80.0 + (params.thickness * 12.0)
            "MMA" -> 130.0 + (params.thickness * 11.0)
            "SAW" -> 200.0 + (params.thickness * 18.0)
            else -> 170.0 + (params.thickness * 10.0)
        }
        val current = (baseCurrent * processFactor * posFactor * jointFactor).coerceIn(40.0, 500.0)
        val voltage = when (params.process) {
            "MIG" -> 18.0 + (current / 40.0)
            "TIG" -> 12.0 + (current / 50.0)
            "MMA" -> 21.0 + (current / 45.0)
            "SAW" -> 25.0 + (current / 48.0)
            else -> 20.0 + (current / 42.0)
        }.coerceIn(10.0, 40.0)
        val wfs = if (params.process in listOf("MIG", "FCAW")) (current / 20.0) * (params.wireDiameter / 1.2).coerceAtLeast(0.5) else 0.0
        val travel = (260.0 * posFactor * (if (params.thickness > 12) 0.8 else 1.0) * (if (params.process == "TIG") 0.7 else 1.0)).coerceIn(60.0, 600.0)
        val efficiency = when (params.process) {
            "MIG", "FCAW" -> 0.80; "TIG" -> 0.50; "MMA" -> 0.70; "SAW" -> 0.95; else -> 0.75
        }
        val hi = (voltage * current * 60.0) / (travel * 1000.0) * efficiency
        // Улучшенная t8/5 (учебная, на основе упрощённой формулы)
        val thermalFactor = (mat.density * mat.specificHeat) / mat.thermalConductivity
        val t85 = (0.8 * params.thickness * sqrt(hi) * thermalFactor / 10.0 + 1.5).coerceIn(0.5, 40.0)
        val passes = max(1, ceil(params.thickness / 3.2).toInt())
        val risk = (mat.carbonEquivalent * 50 + (if (params.thickness > 15) 20 else 0) + (if (params.position in listOf("3G","4G","5G","6G")) 15 else 0) + (if (hi > 2.8) 12 else 0) + (if (mat.thermalConductivity > 150) -10 else 0)).coerceIn(0.0, 100.0)
        val preheatTemp = mat.preheatBase + (if (mat.carbonEquivalent > 0.42) (params.thickness * 2.0).toInt() else 0) + (if (params.thickness > 20) 30 else 0)
        val preheat = if (preheatTemp > 25 || params.thickness > 18) "$preheatTemp °C" else "Не требуется / ≤20 °C"
        val interpass = when {
            params.thickness > 25 -> "250-350 °C"
            params.thickness > 12 -> "180-280 °C"
            else -> "≤160 °C"
        }

        val tips = mutableListOf<String>()
        if (mat.notes.isNotEmpty()) tips.add(mat.notes)
        if (params.position in listOf("3G", "4G", "5G", "6G")) tips.add("Вертикаль/потолок/трубы: меньший ток, короткая дуга, контроль скорости и угла")
        if (params.gas.contains("CO2", ignoreCase = true) && params.process == "MIG") tips.add("CO2 увеличивает проплавление и брызги — лучше Ar + 15-20% CO2")
        if (risk > 65) tips.add("Высокий риск трещин — обязательный подогрев, контроль HI и t8/5, низководородные материалы")
        if (params.materialId == "aluminum") tips.add("Для алюминия: чистый Ar, очистка оксида, высокая скорость")
        tips.add("Всегда сверяйтесь с WPS, квалификацией сварщика и реальными условиями")

        return CalcResult(current, voltage, wfs, travel, hi, efficiency, t85, passes, risk, preheat, interpass, tips)
    }

    fun shopBrief(params: WeldParams): String {
        val calc = calculate(params)
        return buildString {
            append("Цеховой бриф для ${params.process} / ${materials[params.materialId]?.name ?: params.materialId}\n")
            append("Толщина ${params.thickness} мм, позиция ${params.position}, ${params.jointType}\n")
            append("Рекомендуемый газ: ${params.gas} (расход 12-20 л/мин)\n")
            append("Подогрев: ${calc.preheatSuggestion}\n")
            append("Interpass: ${calc.interpassSuggestion}\n")
            append("Ожидаемый HI ≈ ${"%.2f".format(calc.heatInputKJmm)} кДж/мм — контролируйте t8/5 ≈ ${"%.1f".format(calc.t85Approx)} с\n")
            if (calc.riskScore > 55) append("⚠ Повышенный риск трещин — дополнительный контроль и подогрев\n")
            append("Техника: чистая поверхность, правильный stick-out (10-15 мм для MIG), равномерная скорость, контроль дуги.")
        }
    }

    fun diagnoseWithConfidence(query: String): List<Diagnosis> {
        val q = query.lowercase()
        return defects.mapNotNull { def ->
            val matches = def.keywords.count { q.contains(it) || it.contains(q) && q.length > 3 }
            if (matches > 0) {
                val conf = (60 + matches * 15 + Random.nextInt(0, 10)).coerceAtMost(98)
                Diagnosis(def, conf)
            } else null
        }.sortedByDescending { it.confidence }
    }

    fun suggestAdjustments(params: WeldParams, issue: String): List<String> {
        val diags = diagnoseWithConfidence(issue)
        val fixes = diags.firstOrNull()?.defect?.fixes ?: listOf("Уточните описание дефекта")
        val calc = calculate(params)
        return fixes + if (calc.riskScore > 65) listOf("Рекомендуется дополнительный подогрев и контроль HI") else emptyList()
    }

    fun related(procedureId: String): List<String> {
        val map = mapOf(
            "kcp-overview" to listOf("mode-switch", "keypad-numpad", "safety"),
            "mode-switch" to listOf("kcp-overview", "hmi-keys"),
            "keypad-numpad" to listOf("kcp-overview"),
            "diagnostics" to listOf("calculator", "safety"),
            "calculator" to listOf("diagnostics", "materials")
        )
        return map[procedureId] ?: emptyList()
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Перед сваркой всегда проверяйте enabling switch в центральном положении в T1/T2.",
            "Для высокопрочных сталей контролируйте t8/5 — слишком быстрое охлаждение повышает риск трещин.",
            "Пористость чаще всего от загрязнения или неправильного газа. Очистите и проверьте расход.",
            "В позиции 3G/4G снижайте ток на 10-15% и используйте короткую дугу.",
            "SM-2 помогает запоминать: повторяйте слабые процедуры чаще.",
            "При высоком CE всегда используйте низководородные электроды/проволоку и подогрев.",
            "Для алюминия обязательна очистка от оксида и использование чистого аргона.",
            "Контролируйте stick-out: слишком длинный увеличивает брызги и пористость."
        )
        return tips[Random.nextInt(tips.size)]
    }

    fun nextAction(completedIds: Set<String>): String {
        val done = completedIds.size
        return if (done == 0) "Начните с обзора пульта KCP"
        else if (done < 5) "Продолжайте базовые процедуры интерфейса"
        else if (done < 10) "Отлично! Попробуйте квиз или калькулятор параметров."
        else "Продвинутый уровень — используйте симулятор и разбор дефектов."
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weak: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = 5 + completedIds.size.coerceAtMost(6)
        return if (weak.isNotEmpty() || (lastTotal > 0 && lastScore * 100 / lastTotal < 70)) base + 4 else base
    }

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        val pool = listOf(
            QuizQuestion("В каком режиме enabling switch обязателен?", listOf("T1/T2", "AUT", "AUT EXT", "Всегда"), 0, "mode-switch"),
            QuizQuestion("Что означает E-STOP на пульте?", listOf("Аварийный останов", "Включение приводов", "Смена режима", "Старт программы"), 0, "kcp-overview"),
            QuizQuestion("Для снижения риска трещин при высоком CE рекомендуется:", listOf("Подогрев", "Увеличить скорость", "Снизить газ", "Больше тока"), 0, "diagnostics"),
            QuizQuestion("HI (тепловой ввод) измеряется в:", listOf("кДж/мм", "A", "V", "м/мин"), 0, "calculator"),
            QuizQuestion("Space Mouse используется для:", listOf("Ручного перемещения", "Ввода текста", "Смены режима", "Диагностики"), 0, "kcp-overview"),
            QuizQuestion("Типичный stick-out для MIG:", listOf("10-15 мм", "25-30 мм", "5 мм", "40 мм"), 0, "calculator"),
            QuizQuestion("Для алюминия основной газ:", listOf("Чистый аргон", "CO2", "Азот", "Смесь Ar/CO2"), 0, "materials"),
            QuizQuestion("Высокий CE требует:", listOf("Подогрев и контроль охлаждения", "Больше тока", "Быструю сварку", "Меньше газа"), 0, "diagnostics"),
            QuizQuestion("t8/5 — это время охлаждения от 800 до 500 °C. Влияет на:", listOf("Риск трещин и микроструктуру", "Только на скорость", "На газ", "Не влияет"), 0, "calculator"),
            QuizQuestion("Для титана критично:", listOf("Инертная атмосфера и чистота", "Высокий ток", "CO2 газ", "Быстрое охлаждение"), 0, "materials")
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
