package com.weldguide.pro.data

import kotlin.math.*
import java.time.LocalDate
import java.time.ZoneId

/**
 * Maximally intelligent guide for welding procedures, parameter calculation,
 * defect diagnostics, spaced repetition, and adaptive learning.
 * Continuously improved by AI agent (Grok) for realism and educational value.
 * v2.28.0: Improved heat input with efficiency factors, better t8/5 estimation,
 * preheat recommendations, expanded materials/defects/quizzes, smarter tips.
 * Educational approximations only — not a substitute for WPS or qualified personnel.
 */
object SmartGuide {

    data class Material(
        val id: String,
        val name: String,
        val thermalConductivity: Double,
        val meltingPoint: Int,
        val preheatSensitive: Boolean = false,
        val carbonEquivalentApprox: Double = 0.25,
        val density: Double = 7.85,
        val recommendedFiller: String = "ER70S-6",
        val typicalPreheat: String = "None"
    )

    val materials = mapOf(
        "mild_steel" to Material("mild_steel", "Углеродистая сталь", 1.0, 1500, false, 0.25, 7.85, "ER70S-6 / E7018", "None"),
        "stainless" to Material("stainless", "Нержавеющая", 0.4, 1400, true, 0.1, 8.0, "ER308L / E308L", "100-150°C"),
        "aluminum" to Material("aluminum", "Алюминий", 4.0, 660, false, 0.0, 2.7, "ER4043 / ER5356", "None"),
        "cast_iron" to Material("cast_iron", "Чугун", 1.2, 1200, true, 0.8, 7.2, "Никелевый электрод / бронза", "200-300°C"),
        "copper" to Material("copper", "Медь", 6.0, 1085, false, 0.0, 8.96, "ERCu", "None"),
        "titanium" to Material("titanium", "Титан", 0.3, 1668, true, 0.0, 4.5, "ERTi-2", "None (clean)"),
        "galvanized" to Material("galvanized", "Оцинкованная сталь", 1.0, 1500, false, 0.25, 7.85, "ER70S-6", "None"),
        "high_strength" to Material("high_strength", "Высокопрочная сталь", 0.9, 1520, true, 0.45, 7.85, "E11018 / ER100S", "100-150°C"),
        "duplex" to Material("duplex", "Дуплекс нерж", 0.35, 1450, true, 0.15, 7.8, "ER2209", "50-100°C"),
        "nickel" to Material("nickel", "Никелевые сплавы", 0.25, 1450, true, 0.05, 8.4, "ERNiCrMo-3", "50-100°C"),
        "magnesium" to Material("magnesium", "Магний", 2.5, 650, false, 0.0, 1.7, "AZ61A", "None"),
        "hsla" to Material("hsla", "HSLA сталь", 0.95, 1510, true, 0.38, 7.85, "ER70S-6", "50-100°C"),
        "inconel" to Material("inconel", "Inconel (Ni-Cr)", 0.22, 1390, true, 0.05, 8.4, "ERNiCrMo-3", "50-100°C"),
        "tool_steel" to Material("tool_steel", "Инструментальная сталь", 0.85, 1450, true, 0.55, 7.8, "Спец. присадка", "150-250°C"),
        "bronze" to Material("bronze", "Бронза", 1.5, 950, false, 0.0, 8.7, "Бронзовая проволока", "None"),
        "hastelloy" to Material("hastelloy", "Hastelloy (Ni-Mo-Cr)", 0.18, 1370, true, 0.04, 8.9, "ERNiCrMo-4", "50-100°C"),
        "monel" to Material("monel", "Monel (Ni-Cu)", 0.28, 1300, true, 0.05, 8.8, "ERNiCu-7", "50-100°C"),
        "super_duplex" to Material("super_duplex", "Super Duplex", 0.32, 1460, true, 0.18, 7.8, "ER2594", "50-100°C"),
        "aluminum_5xxx" to Material("aluminum_5xxx", "Алюминий 5xxx (Mg)", 3.8, 640, false, 0.0, 2.66, "ER5356", "None"),
        "aluminum_6xxx" to Material("aluminum_6xxx", "Алюминий 6xxx (Mg-Si)", 3.9, 650, false, 0.0, 2.7, "ER4043", "None"),
        "stainless_304" to Material("stainless_304", "Нерж. 304", 0.42, 1400, true, 0.08, 8.0, "ER308L", "100-150°C"),
        "stainless_316" to Material("stainless_316", "Нерж. 316", 0.38, 1375, true, 0.07, 8.0, "ER316L", "100-150°C"),
        "chromoly_4130" to Material("chromoly_4130", "Chromoly 4130", 0.92, 1480, true, 0.55, 7.85, "ER70S-2 / ER80S", "150-200°C"),
        "9ni_steel" to Material("9ni_steel", "9% Ni сталь", 0.85, 1450, true, 0.40, 7.9, "Ni-based", "100-150°C"),
        "hardfacing" to Material("hardfacing", "Наплавка (hardfacing)", 0.9, 1400, true, 0.40, 7.8, "Hardfacing wire", "None"),
        "aluminum_2xxx" to Material("aluminum_2xxx", "Алюминий 2xxx (Cu)", 3.7, 640, false, 0.0, 2.78, "ER2319 / ER4043", "None"),
        "stainless_duplex_2205" to Material("stainless_duplex_2205", "Duplex 2205", 0.35, 1450, true, 0.15, 7.8, "ER2209", "50-100°C"),
        "pipeline_x65" to Material("pipeline_x65", "Pipeline X65", 0.9, 1510, true, 0.42, 7.85, "ER70S-6 / low-H", "100-150°C"),
        "aluminum_7xxx" to Material("aluminum_7xxx", "Алюминий 7xxx (Zn)", 3.5, 630, false, 0.0, 2.8, "ER5356 / ER4043", "None"),
        "stainless_321" to Material("stainless_321", "Нерж. 321 (Ti)", 0.40, 1400, true, 0.09, 8.0, "ER321", "100-150°C"),
        "s355" to Material("s355", "S355 конструкционная", 0.98, 1510, true, 0.42, 7.85, "ER70S-6", "50-100°C"),
        "a36" to Material("a36", "A36 mild steel", 1.0, 1500, false, 0.28, 7.85, "ER70S-6", "None"),
        "aluminum_1xxx" to Material("aluminum_1xxx", "Алюминий 1xxx", 4.1, 660, false, 0.0, 2.7, "ER1100 / ER4043", "None"),
        "stainless_309" to Material("stainless_309", "Нерж. 309", 0.40, 1400, true, 0.10, 8.0, "ER309L", "100-150°C"),
        "pipeline_x70" to Material("pipeline_x70", "Pipeline X70", 0.88, 1520, true, 0.45, 7.85, "ER70S-6 low-H", "100-150°C"),
        "hardox" to Material("hardox", "Hardox wear plate", 0.85, 1450, true, 0.50, 7.85, "Hardfacing / ER70S", "100-150°C"),
        "s460" to Material("s460", "S460 high strength", 0.92, 1520, true, 0.48, 7.85, "ER80S / ER100S", "100-150°C"),
        "stainless_2205" to Material("stainless_2205", "Duplex 2205", 0.35, 1450, true, 0.15, 7.8, "ER2209", "50-100°C")
    )

    data class WeldParams(val process: String, val materialId: String, val thickness: Double, val jointType: String, val position: String, val wireDiam: Double = 1.2, val gas: String = "Ar/CO2")
    data class CalcResult(val currentA: Double, val voltageV: Double, val wfsMmin: Double, val travelSpeedMmMin: Double, val heatInputKJmm: Double, val estimatedPasses: Int, val riskScore: Double, val tips: List<String>, val t85Approx: Double, val preheatSuggestion: String, val efficiency: Double)
    data class Defect(val name: String, val causes: List<String>, val fixes: List<String>, val keywords: List<String>)
    data class DiagnoseResult(val key: String, val defect: Defect, val confidence: Int)
    data class QuizQuestion(val question: String, val options: List<String>, val correctIndex: Int, val procedureId: String = "general")

    private val defects = listOf(
        Defect("Пористость", listOf("Влага в материале/проволоке", "Загрязнение кромок", "Недостаточный расход газа", "Сквозняк"), listOf("Просушить материал и проволоку", "Тщательно очистить кромки", "Увеличить расход газа", "Защитить от сквозняка"), listOf("поры", "пористость", "porosity")),
        Defect("Трещина", listOf("Высокий углеродный эквивалент", "Быстрое охлаждение", "Высокое содержание водорода", "Высокие напряжения"), listOf("Подогрев", "Использовать низководородные материалы", "Медленное охлаждение", "Снизить напряжение"), listOf("трещина", "crack", "трещины")),
        Defect("Непровар", listOf("Низкий ток", "Высокая скорость сварки", "Неправильный угол горелки", "Большой зазор"), listOf("Повысить ток", "Снизить скорость", "Скорректировать угол", "Уменьшить зазор"), listOf("непровар", "lack of fusion")),
        Defect("Подрез", listOf("Высокий ток", "Высокая скорость", "Неправильный угол"), listOf("Снизить ток", "Снизить скорость", "Скорректировать угол"), listOf("подрез", "undercut")),
        Defect("Прожог", listOf("Высокий ток", "Низкая скорость", "Тонкий материал", "Большой зазор"), listOf("Снизить ток", "Увеличить скорость", "Использовать подкладку"), listOf("прожог", "burn through")),
        Defect("Наплыв", listOf("Низкая скорость", "Высокий ток", "Неправильная техника"), listOf("Увеличить скорость", "Снизить ток", "Улучшить технику"), listOf("наплыв", "overlap")),
        Defect("Шлаковые включения", listOf("Недостаточная очистка", "Низкий ток", "Неправильная техника"), listOf("Тщательно чистить между проходами", "Повысить ток", "Улучшить технику"), listOf("шлак", "slag", "включения")),
        Defect("Брызги", listOf("Высокое напряжение", "Неправильный газ", "Загрязнение"), listOf("Снизить напряжение", "Проверить газ", "Очистить"), listOf("брызги", "spatter"))
    )

    fun calculate(params: WeldParams): CalcResult {
        val mat = materials[params.materialId] ?: materials["mild_steel"]!!
        val th = params.thickness.coerceIn(1.0, 50.0)
        val posFactor = when (params.position.uppercase()) { 
            "1G", "1F" -> 1.0 
            "2G", "2F" -> 0.9 
            "3G", "3F" -> 0.75 
            "4G", "4F" -> 0.65 
            "5G", "6G" -> 0.6 
            else -> 0.8 
        }
        val processFactor = when (params.process.uppercase()) { 
            "MIG", "MAG" -> 1.0 
            "TIG" -> 0.65 
            "MMA" -> 0.8 
            "FCAW" -> 1.05 
            "SAW" -> 1.2 
            else -> 1.0 
        }
        val condFactor = 1.0 / (0.4 + mat.thermalConductivity * 0.4)
        var current = (70.0 + th * 25.0) * processFactor * posFactor * condFactor
        if (params.jointType == "fillet") current *= 0.85
        if (params.jointType == "lap") current *= 0.9
        current = current.coerceIn(40.0, 500.0)

        val eta = when (params.process.uppercase()) {
            "TIG" -> 0.6
            "MMA" -> 0.8
            "SAW" -> 1.0
            else -> 0.8 // MIG/FCAW
        }

        val voltage = when (params.process.uppercase()) { 
            "TIG" -> 10.0 + current * 0.035 
            "MMA" -> 18.0 + current * 0.035 
            else -> 15.0 + current * 0.045 
        }.coerceIn(10.0, 42.0)

        val wfs = if (params.process.uppercase() in listOf("MIG", "FCAW", "MAG")) 
            (current / 35.0) * (params.wireDiam / 1.2).pow(1.4) else 0.0

        val travel = (180.0 + th * 12.0) * posFactor
        val arcEnergy = (voltage * current * 60.0) / (travel * 1000.0) // kJ/mm
        val hi = arcEnergy * eta

        val passes = max(1, ceil(th / (if (params.process.uppercase() == "SAW") 8.0 else 5.5)).toInt())

        // Improved t8/5 approximation (simplified Rosenthal-inspired, educational)
        val t85 = (0.45 * th * th / max(hi, 0.4)) * (if (mat.preheatSensitive) 1.25 else 1.0) * (1.0 / mat.thermalConductivity.coerceAtLeast(0.3))

        var risk = mat.carbonEquivalentApprox * 50 + (if (th > 15) 20 else if (th > 10) 10 else 0) + (if (posFactor < 0.75) 15 else 0)
        if (t85 < 6 && mat.carbonEquivalentApprox > 0.35) risk += 20
        if (hi < 0.6 && th > 8) risk += 10
        risk = risk.coerceIn(5.0, 95.0)

        val preheat = if (mat.preheatSensitive && (mat.carbonEquivalentApprox > 0.35 || th > 12)) mat.typicalPreheat else "Не требуется"

        val tips = mutableListOf(
            "Рекомендуемая присадка: ${mat.recommendedFiller}",
            "Эффективность процесса η ≈ ${"%.1f".format(eta)}"
        )
        if (mat.preheatSensitive) tips += "Подогрев: $preheat"
        if (posFactor < 0.8) tips += "В сложных позициях (3G+) снижайте ток на 15-25%"
        if (params.process.uppercase() in listOf("MIG", "FCAW") && params.gas.isBlank()) tips += "Рекомендуемый газ: Ar/CO2 80/20 или 92/8"
        tips += "Учебные значения! Проверяйте на реальном оборудовании и по WPS."

        return CalcResult(current, voltage, wfs, travel, hi, passes, risk, tips, t85, preheat, eta)
    }

    fun shopBrief(params: WeldParams): String {
        val calc = calculate(params)
        val mat = materials[params.materialId]?.name ?: params.materialId
        return "Цеховой бриф: $mat, ${params.thickness} мм, ${params.process} ${params.position}\n" +
               "Ориентир ${calc.currentA.toInt()}A / ${"%.1f".format(calc.voltageV)}V, HI ${"%.2f".format(calc.heatInputKJmm)} кДж/мм, " +
               "t8/5 ~${"%.1f".format(calc.t85Approx)}с, риск ${calc.riskScore.toInt()}/100\n" +
               "Подогрев: ${calc.preheatSuggestion}\n" +
               "Присадка: ${materials[params.materialId]?.recommendedFiller ?: "см. расчёт"}"
    }

    fun diagnose(query: String): List<Pair<String, Defect>> = defects.filter { d -> 
        d.keywords.any { query.lowercase().contains(it.lowercase()) } 
    }.map { it.name to it }

    fun diagnoseWithConfidence(query: String): List<DiagnoseResult> {
        val basic = diagnose(query)
        return if (basic.isEmpty()) listOf(DiagnoseResult("unknown", Defect("Неизвестно", listOf("Уточните описание дефекта"), listOf("Опишите подробнее: поры, трещина, подрез и т.д."), emptyList()), 25))
        else basic.mapIndexed { i, (k, d) -> DiagnoseResult(k, d, (92 - i * 10).coerceAtLeast(40)) }
    }

    fun suggestAdjustments(params: WeldParams, defectKey: String): List<String> = when (defectKey.lowercase()) {
        "поры", "пористость" -> listOf("Увеличить расход газа на 2-4 л/мин", "Очистить и просушить кромки", "Проверить проволоку на влагу")
        "трещина" -> listOf("Подогрев до рекомендуемой температуры", "Низководородная проволока/электроды", "Медленное охлаждение под утеплителем")
        "непровар" -> listOf("Повысить ток на 10-15%", "Снизить скорость сварки", "Проверить угол горелки")
        else -> listOf("Скорректировать параметры согласно расчёту", "Проверить технику и подготовку")
    }

    fun updateSm2(quality: Int, currentEase: Double, interval: Int = 1): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        val newEase = (currentEase + (0.1 - (5 - q) * 0.08)).coerceIn(1.3, 2.5)
        val newInterval = if (q < 3) 1 else max(1, (interval * newEase).toInt())
        return newEase to newInterval
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Проверяйте E-STOP и дверь ячейки перед запуском программы.",
            "Для алюминия используйте AC и чистую горелку.",
            "Подогрев снижает риск холодных трещин в высокопрочных сталях.",
            "В режиме T1 (Teach) всегда работайте с пониженной скоростью.",
            "После сварки проверяйте HI и t8/5 для контроля микроструктуры HAZ.",
            "Для дуплексных сталей контролируйте тепловой режим, чтобы сохранить фазовый баланс."
        )
        return tips[LocalDate.now(ZoneId.systemDefault()).dayOfYear % tips.size]
    }

    fun nextAction(completedIds: Set<String>): String = when (completedIds.size) {
        0 -> "Начните с обзора KCP и режимов безопасности."
        in 1..4 -> "Продолжите процедуры по безопасности и диагностике."
        in 5..10 -> "Практикуйте калькулятор и квизы по слабым темам."
        else -> "Повторяйте материал с SM-2 и изучайте продвинутые процедуры."
    }

    fun related(procedureId: String): List<String> = listOf("kcp-overview", "diagnostics", "safety")

    private val baseQuestions = listOf(
        QuizQuestion("Какой режим для обучения JOG и создания программы?", listOf("T1", "AUT", "EXT"), 0, "modes"),
        QuizQuestion("Что делает E-STOP?", listOf("Немедленно останавливает приводы", "Только звуковой сигнал", "Переключает режим"), 0, "safety"),
        QuizQuestion("Какой газ обычно для MIG стали?", listOf("Ar/CO2", "Чистый Ar", "N2"), 0, "materials"),
        QuizQuestion("Что повышает риск холодных трещин?", listOf("Высокий CE и быстрое охлаждение", "Низкий ток", "Чистые кромки"), 0, "defects"),
        QuizQuestion("Что такое t8/5?", listOf("Время охлаждения от 800 до 500°C", "Время дуги", "Скорость проволоки"), 0, "parameters"),
        QuizQuestion("В каком режиме робот может выполнять программу автоматически?", listOf("AUT", "T1", "T2"), 0, "modes"),
        QuizQuestion("Какой процесс имеет наивысшую эффективность теплового ввода?", listOf("SAW", "TIG", "MIG"), 0, "parameters"),
        QuizQuestion("Для чего нужен подогрев высокопрочных сталей?", listOf("Снизить скорость охлаждения и риск трещин", "Увеличить ток", "Очистить кромки"), 0, "materials")
    )

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> = 
        baseQuestions.shuffled().take(count.coerceIn(4, 10))

    fun adaptiveQuizCount(completedIds: Set<String>, weak: Set<String>, lastScore: Int, lastTotal: Int): Int = 
        (5 + completedIds.size / 4 + weak.size).coerceIn(4, 12)

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String = 
        "Учебный сертификат WeldGuide Pro: пройдено ${completedIds.size} процедур, стрик $streak дней, квиз $score/$total. Продолжайте обучение!"
}
