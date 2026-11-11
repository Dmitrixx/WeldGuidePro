package com.weldguide.pro.data

import kotlin.math.*
import kotlin.random.Random

data class Material(
    val id: String,
    val name: String,
    val density: Double = 7.85,
    val specificHeat: Double = 0.49,
    val thermalConductivity: Double = 50.0,
    val carbonEquivalent: Double = 0.3,
    val preheatBase: Int = 0,
    val notes: String = ""
)

data class WeldParams(
    val process: String,
    val materialId: String,
    val thicknessMm: Double,
    val jointType: String,
    val position: String,
    val wireDiamMm: Double,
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
    val tips: List<String>,
    val edgePrep: String = "",
    val optimization: String = ""
)

data class Defect(
    val name: String,
    val causes: List<String>,
    val fixes: List<String>,
    val keywords: List<String> = emptyList()
)

data class Diagnosis(
    val defect: Defect,
    val confidence: Int
)

object SmartGuide {
    val materials = mapOf(
        "mild_steel" to Material("mild_steel", "Углеродистая сталь", carbonEquivalent = 0.25, preheatBase = 0, notes = "Универсальная"),
        "stainless" to Material("stainless", "Нерж. 304/316", density = 8.0, specificHeat = 0.5, thermalConductivity = 15.0, carbonEquivalent = 0.1, preheatBase = 0, notes = "Низкая теплопроводность, риск сенсибилизации"),
        "aluminum" to Material("aluminum", "Алюминий", density = 2.7, specificHeat = 0.9, thermalConductivity = 200.0, carbonEquivalent = 0.0, preheatBase = 50, notes = "Высокая теплопроводность, очистка оксидов"),
        "high_strength" to Material("high_strength", "Высокопрочная", carbonEquivalent = 0.45, preheatBase = 100),
        "duplex" to Material("duplex", "Дуплекс", carbonEquivalent = 0.3, preheatBase = 50, notes = "Контроль фазы"),
        "s355" to Material("s355", "S355", carbonEquivalent = 0.4, preheatBase = 50),
        "pipeline_x65" to Material("pipeline_x65", "X65 трубная", carbonEquivalent = 0.42, preheatBase = 100),
        "chromoly_4130" to Material("chromoly_4130", "4130 хромолибден", carbonEquivalent = 0.5, preheatBase = 150),
        "s460" to Material("s460", "S460", carbonEquivalent = 0.45, preheatBase = 80),
        "hardox" to Material("hardox", "Hardox", carbonEquivalent = 0.55, preheatBase = 150),
        "p91" to Material("p91", "P91", carbonEquivalent = 0.6, preheatBase = 200),
        "titanium" to Material("titanium", "Титан", density = 4.5, specificHeat = 0.52, thermalConductivity = 17.0, preheatBase = 0, notes = "Инертный газ обязателен"),
        "nickel_alloy" to Material("nickel_alloy", "Inconel 625", density = 8.4, specificHeat = 0.43, thermalConductivity = 10.0, preheatBase = 0),
        "cast_iron" to Material("cast_iron", "Чугун", carbonEquivalent = 0.8, preheatBase = 200, notes = "Низкая свариваемость"),
        "copper" to Material("copper", "Медь", density = 8.9, specificHeat = 0.385, thermalConductivity = 400.0, preheatBase = 100),
        "magnesium" to Material("magnesium", "Магний", density = 1.74, specificHeat = 1.0, thermalConductivity = 150.0, preheatBase = 50),
        "ah36" to Material("ah36", "AH36 судосталь", carbonEquivalent = 0.38, preheatBase = 50),
        "inconel_718" to Material("inconel_718", "Inconel 718", density = 8.2, thermalConductivity = 11.0, preheatBase = 0),
        "tool_steel" to Material("tool_steel", "Инструментальная", carbonEquivalent = 0.7, preheatBase = 200)
    )

    private val defects = listOf(
        Defect("Пористость", listOf("Влага", "Грязь на кромках", "Низкий расход газа", "Высокая скорость", "Неправильный газ"), listOf("Очистить кромки", "Увеличить газ", "Снизить скорость", "Просушить проволоку", "Проверить смеситель"), listOf("поры", "пористость", "пузыри", "gas")),
        Defect("Трещина", listOf("Высокий CE", "Недостаточный подогрев", "Водород", "Быстрое охлаждение", "Высокий HI"), listOf("Подогрев", "Медленное охлаждение", "Низководородные материалы", "Отпуск", "Контроль HI"), listOf("трещина", "crack", "разрыв")),
        Defect("Непровар", listOf("Низкий ток", "Высокая скорость", "Большой зазор", "Неправильный угол", "Загрязнение"), listOf("Увеличить ток", "Снизить скорость", "Уменьшить зазор", "Корректный угол", "Очистка"), listOf("непровар", "lack of fusion", "непроплавление")),
        Defect("Подрез", listOf("Высокий ток", "Длинная дуга", "Неправильный угол", "Высокая скорость"), listOf("Снизить ток", "Укоротить дугу", "Правильный угол", "Контроль скорости"), listOf("подрез", "undercut")),
        Defect("Шлаковые включения", listOf("Грязь", "Неправильный газ", "Низкая температура ванны", "Плохая очистка между проходами"), listOf("Очистка", "Правильный газ", "Выше ток", "Межпроходная очистка"), listOf("шлак", "включения", "slag")),
        Defect("Прожог", listOf("Высокий ток", "Низкая скорость", "Тонкий материал", "Большой зазор"), listOf("Снизить ток", "Увеличить скорость", "Подкладка", "Импульсный режим"), listOf("прожог", "burn through")),
        Defect("Деформация", listOf("Высокий HI", "Несимметричная сварка", "Отсутствие прихваток"), listOf("Снизить HI", "Последовательность сварки", "Прихватки", "Зажимы"), listOf("деформация", "коробление", "distortion"))
    )

    fun calculate(params: WeldParams): CalcResult {
        val mat = materials[params.materialId] ?: materials["mild_steel"]!!
        val processFactor = when (params.process) {
            "MIG" -> 1.0
            "TIG" -> 0.75
            "MMA" -> 0.9
            "FCAW" -> 1.15
            "SAW" -> 1.25
            else -> 1.0
        }
        val posFactor = when (params.position) {
            "1G", "2F" -> 1.0
            "3G", "3F" -> 0.82
            "4G", "4F" -> 0.72
            "5G", "6G" -> 0.65
            else -> 0.88
        }
        val jointFactor = when (params.jointType) {
            "fillet" -> 0.95
            "lap" -> 0.9
            else -> 1.0
        }
        val gasFactor = when {
            params.gas.contains("He", true) -> 1.1
            params.gas.contains("CO2", true) -> 1.05
            else -> 1.0
        }
        val baseCurrent = (params.thicknessMm * 22 + params.wireDiamMm * 70) * processFactor * posFactor * jointFactor * gasFactor
        val current = baseCurrent.coerceIn(40.0, 450.0)
        val voltage = when (params.process) {
            "MIG" -> 16.5 + params.wireDiamMm * 4.2 + if (params.gas.contains("CO2")) 1.5 else 0.0
            "TIG" -> 10.5 + params.thicknessMm * 0.45
            "MMA" -> 18.0 + params.wireDiamMm * 2.5
            else -> 19.0 + params.wireDiamMm * 3.5
        }.coerceIn(10.0, 40.0)
        val efficiency = when (params.process) {
            "MIG" -> 0.75
            "TIG" -> 0.55
            "MMA" -> 0.7
            "SAW" -> 0.95
            "FCAW" -> 0.8
            else -> 0.7
        }
        val travel = (current * 0.75 / (params.thicknessMm.coerceAtLeast(1.0) * 0.8)).coerceIn(80.0, 700.0)
        val hi = (current * voltage * efficiency * 60) / (travel * 1000) // kJ/mm
        // Улучшенная учебная t8/5 (приближённая формула на основе теплофизики)
        val t85 = ((mat.specificHeat * mat.density * params.thicknessMm.pow(1.8)) / (hi * mat.thermalConductivity * 8 + 0.1)).coerceIn(1.0, 60.0)
        val passes = max(1, ceil(params.thicknessMm / (params.wireDiamMm * 2.2)).toInt())
        val ceRisk = mat.carbonEquivalent * 120
        val thickRisk = if (params.thicknessMm > 15) 25 else if (params.thicknessMm > 10) 15 else 0
        val hiRisk = if (hi > 2.8) 20 else if (hi > 2.0) 10 else 0
        val risk = (ceRisk + thickRisk + hiRisk).coerceIn(0.0, 100.0)
        val preheatTemp = mat.preheatBase + (risk / 4).toInt()
        val preheat = if (risk > 35 || mat.preheatBase > 0) "$preheatTemp°C (учебно)" else "Не требуется"
        val tips = mutableListOf<String>()
        if (risk > 55) tips.add("Высокий риск трещин: обязательный подогрев, контроль HI < 2.0 кДж/мм, низководородные материалы")
        if (params.position in listOf("3G", "4G", "5G", "6G")) tips.add("В сложных позициях: снизьте ток на 12-18%, используйте короткую дугу")
        if (mat.thermalConductivity > 100) tips.add("Высокая теплопроводность: увеличьте ток или используйте подогрев для стабильной ванны")
        tips.add("Учебные расчёты. Всегда проверяйте реальную WPS и квалифицируйте сварщика.")
        val edgePrep = when {
            params.thicknessMm > 12 -> "V-образная или X-образная разделка, угол 60°, притупление 1-2 мм"
            params.thicknessMm > 6 -> "V-образная разделка 60-70°"
            else -> "Без разделки или небольшая фаска"
        }
        val optimization = if (risk > 40) "Для снижения риска: уменьшите HI, добавьте подогрев, используйте многопроходную сварку" else "Оптимально для скорости: можно увеличить ток и скорость при контроле HI"
        return CalcResult(current, voltage, current * 0.045, travel, hi, efficiency, t85, passes, risk, preheat, tips, edgePrep, optimization)
    }

    fun shopBrief(params: WeldParams): String {
        val calc = calculate(params)
        val mat = materials[params.materialId]!!
        return """Материал: ${mat.name} (CE≈${mat.carbonEquivalent}, λ=${mat.thermalConductivity})
Процесс: ${params.process}, газ: ${params.gas}, соединение: ${params.jointType}
Рекомендуемый подогрев: ${calc.preheatSuggestion}
Interpass max: 200-250°C (для сталей)
Подготовка кромок: ${calc.edgePrep}
Оптимизация: ${calc.optimization}
Советы: ${calc.tips.joinToString("; ")}"""
    }

    fun diagnoseWithConfidence(query: String): List<Diagnosis> {
        val q = query.lowercase()
        return defects.mapNotNull { d ->
            var score = 0
            if (q.contains(d.name.lowercase())) score += 70
            score += d.keywords.count { q.contains(it) } * 25
            score += d.causes.count { cause -> cause.lowercase().split(" ").any { q.contains(it.take(4)) } } * 12
            if (score > 15) Diagnosis(d, score.coerceAtMost(98)) else null
        }.sortedByDescending { it.confidence }
    }

    fun suggestAdjustments(diag: Diagnosis): String =
        "Рекомендации: ${diag.defect.fixes.take(3).joinToString(", ")}. Проверьте параметры и подготовку."

    fun updateSm2(quality: Int, ease: Double, interval: Int): Pair<Double, Int> {
        val newEase = (ease + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02))).coerceAtLeast(1.3)
        val newInt = if (quality < 3) 1 else (interval * newEase).toInt().coerceAtLeast(1)
        return newEase to newInt
    }

    fun generateQuizQuestions(completed: Set<String>, count: Int, weak: Set<String>): List<Pair<String, List<String>>> {
        val pool = listOf(
            "Что такое T1?" to listOf("Ручной режим с enabling", "Автомат", "Внешний"),
            "Позиция enabling в T1?" to listOf("Центральная", "Полностью нажата", "Отпущена"),
            "Что такое HI?" to listOf("Тепловложение кДж/мм", "Скорость проволоки", "Диаметр"),
            "Опасность высокого CE?" to listOf("Трещины", "Поры", "Подрез"),
            "Для чего подогрев?" to listOf("Снижение скорости охлаждения", "Увеличение тока", "Очистка"),
            "t8/5 — это?" to listOf("Время охлаждения 800-500°C", "Время дуги", "Скорость подачи"),
            "Пористость чаще от?" to listOf("Загрязнений и влаги", "Высокого тока", "Низкой скорости"),
            "В позиции 3G ток?" to listOf("Снижают", "Повышают", "Не меняют"),
            "Эффективность MIG примерно?" to listOf("0.7-0.8", "0.4", "1.0"),
            "Для алюминия важно?" to listOf("Очистка оксидов и AC/TIG", "Высокий CO2", "Без газа"),
            "Interpass температура?" to listOf("Обычно <250°C", "Любая", "Только подогрев"),
            "KRL — это?" to listOf("Язык программирования KUKA", "Тип сварки", "Газ"),
            "Enabling switch?" to listOf("Разрешение движения в T1", "Аварийная остановка", "Переключение режима"),
            "Для тонкого металла?" to listOf("Импульсный режим или низкий ток", "Максимальный ток", "Без газа"),
            "Шлаковые включения устраняют?" to listOf("Очисткой между проходами", "Увеличением скорости", "Снижением газа")
        )
        val prioritized = if (weak.isNotEmpty()) pool.filter { q -> weak.any { q.first.contains(it, true) } } else pool
        return (prioritized + pool).distinctBy { it.first }.shuffled().take(count.coerceAtLeast(6))
    }

    fun adaptiveQuizCount(completed: Set<String>, weak: Set<String>, lastScore: Int, lastTotal: Int): Int =
        when {
            weak.isNotEmpty() -> 18
            lastScore.toDouble() / lastTotal.coerceAtLeast(1) < 0.65 -> 14
            else -> 10
        }

    fun related(procedureId: String): List<String> = when (procedureId) {
        "kcp-overview" -> listOf("mode-switch", "keypad-numpad", "safety")
        "mode-switch" -> listOf("kcp-overview", "hmi-keys")
        "welding-params" -> listOf("heat-input", "defects")
        else -> listOf("safety", "diagnostics")
    }

    fun dailyTip(): String = listOf(
        "Всегда проверяйте зону перед движением робота.",
        "Enabling в T1 — только центральное положение.",
        "Контролируйте тепловложение для снижения риска трещин.",
        "Очистка кромок — лучшая профилактика пористости.",
        "Для высокопрочных сталей контролируйте t8/5 и подогрев.",
        "В сложных позициях используйте короткую дугу и сниженный ток.",
        "Проверяйте расход газа перед сваркой алюминия и нержавейки.",
        "Многопроходная сварка с очисткой снижает риск включений."
    ).random()

    fun recommendEdgePrep(thickness: Double, joint: String): String {
        return when {
            thickness > 20 -> "X-образная разделка, многопроходная, контроль коробления"
            thickness > 10 -> "V-образная 60°, притупление 1.5 мм, зазор 1-2 мм"
            else -> "Без разделки или фаска 45°"
        }
    }
}
