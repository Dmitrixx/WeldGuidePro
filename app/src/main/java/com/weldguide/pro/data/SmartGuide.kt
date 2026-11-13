package com.weldguide.pro.data

import kotlin.math.*
import kotlin.random.Random

data class MaterialInfo(
    val name: String,
    val density: Double = 7.85, // g/cm³
    val thermalConductivity: Double = 45.0, // W/m·K
    val meltingPoint: Int = 1500, // °C
    val carbonEquivalent: Double = 0.35,
    val preheatBase: Int = 0,
    val notes: String = ""
)

data class WeldParams(
    val process: String,
    val materialId: String,
    val thicknessMm: Double,
    val jointType: String,
    val position: String,
    val wireDiameterMm: Double,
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
    val polarity: String,
    val gasFlowLmin: Double,
    val stickOutMm: String,
    val fillerSuggestion: String,
    val edgePrep: String,
    val tips: List<String>
)

data class DefectInfo(
    val name: String,
    val keywords: List<String>,
    val causes: List<String>,
    val fixes: List<String>
)

data class Diagnosis(
    val defect: DefectInfo,
    val confidence: Int
)

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val procedureId: String
)

object SmartGuide {

    val materials: Map<String, MaterialInfo> = mapOf(
        "mild_steel" to MaterialInfo("Сталь низкоуглеродистая", 7.85, 50.0, 1500, 0.30, 0, "Хорошая свариваемость"),
        "carbon_steel" to MaterialInfo("Углеродистая сталь", 7.85, 45.0, 1450, 0.45, 100, "Возможен подогрев при CE>0.4"),
        "stainless_304" to MaterialInfo("Нержавеющая 304", 8.0, 16.0, 1400, 0.20, 0, "Низкая теплопроводность, риск коробления"),
        "stainless_316" to MaterialInfo("Нержавеющая 316", 8.0, 15.0, 1370, 0.22, 0, "Для агрессивных сред"),
        "al_6061" to MaterialInfo("Алюминий 6061", 2.70, 167.0, 650, 0.0, 0, "Высокая теплопроводность, нужен AC TIG или специальный MIG"),
        "al_1100" to MaterialInfo("Алюминий 1100", 2.71, 222.0, 660, 0.0, 0, "Чистый Al, отличная свариваемость, низкая прочность"),
        "al_5083" to MaterialInfo("Алюминий 5083", 2.66, 120.0, 570, 0.0, 0, "Морской сплав, чувствителен к трещинам"),
        "titanium" to MaterialInfo("Титан", 4.51, 17.0, 1660, 0.0, 0, "Требует инертный газ с обеих сторон, чистота"),
        "copper" to MaterialInfo("Медь", 8.96, 401.0, 1085, 0.0, 0, "Очень высокая теплопроводность"),
        "cast_iron" to MaterialInfo("Чугун", 7.2, 50.0, 1200, 0.6, 200, "Сложно, риск трещин, часто ремонт")
    )

    private val defects = listOf(
        DefectInfo("Пористость", listOf("поры", "пористость", "газовая пора", "пузыри"),
            listOf("Загрязнение поверхности", "Недостаточный расход газа", "Влажная проволока/электрод", "Сквозняк", "Неправильный газ"),
            listOf("Очистить металл", "Увеличить расход газа", "Проверить баллон и редуктор", "Сухой присадочный материал", "Защитить от сквозняка")),
        DefectInfo("Трещины", listOf("трещина", "трещины", "горячая трещина", "холодная"),
            listOf("Высокий CE", "Быстрое охлаждение", "Высокие напряжения", "Неправильный присадочный", "Водород"),
            listOf("Подогрев", "Медленное охлаждение", "Правильный присадочный с низким CE", "Контроль водорода", "Послесварочная термообработка")),
        DefectInfo("Непровар", listOf("непровар", "непроплавление", "не проварено"),
            listOf("Низкий ток", "Высокая скорость", "Неправильный угол", "Загрязнение", "Большой зазор"),
            listOf("Увеличить ток", "Снизить скорость", "Правильный угол горелки", "Очистить", "Контролировать зазор")),
        DefectInfo("Подрез", listOf("подрез", "подрезы"),
            listOf("Высокий ток", "Неправильный угол", "Высокая скорость", "Неправильная техника"),
            listOf("Снизить ток", "Исправить угол", "Снизить скорость", "Тренировка техники")),
        DefectInfo("Прожог", listOf("прожог", "прожоги", "дырка"),
            listOf("Высокий ток", "Низкая скорость", "Тонкий металл", "Большой зазор"),
            listOf("Снизить ток", "Увеличить скорость", "Использовать подкладку", "Уменьшить зазор")),
        DefectInfo("Брызги", listOf("брызги", "спрэи", "разбрызгивание"),
            listOf("Неправильный газ", "Длинный stick-out", "Загрязнение", "Неправильная полярность"),
            listOf("Правильный газ (для MIG Ar/CO2)", "Короткий stick-out", "Очистка", "Проверить полярность")),
        DefectInfo("Наплыв", listOf("наплыв", "наплав"),
            listOf("Низкая скорость", "Высокий ток", "Неправильная техника"),
            listOf("Увеличить скорость", "Снизить ток", "Правильная техника")),
        DefectInfo("Шлаковые включения", listOf("шлак", "шлаковые", "включения"),
            listOf("Неочищенный предыдущий слой", "Неправильный угол", "Низкий ток"),
            listOf("Тщательная очистка", "Правильный угол", "Достаточный ток для всплытия шлака"))
    )

    fun calculate(params: WeldParams): CalcResult {
        val mat = materials[params.materialId] ?: materials["mild_steel"]!!
        val th = params.thicknessMm.coerceIn(0.5, 50.0)
        val wd = params.wireDiameterMm.coerceIn(0.6, 2.4)

        // Base current roughly proportional to thickness and process
        var baseCurrent = when (params.process) {
            "MIG", "FCAW" -> 80 + th * 25
            "TIG" -> 50 + th * 20
            "MMA" -> 70 + th * 30
            "SAW" -> 150 + th * 40
            else -> 100 + th * 25
        }

        // Material adjustments
        when (params.materialId) {
            "al_6061", "al_1100", "al_5083" -> baseCurrent *= 1.15 // higher for Al
            "stainless_304", "stainless_316" -> baseCurrent *= 0.9
            "titanium" -> baseCurrent *= 0.85
            "copper" -> baseCurrent *= 1.3
            "cast_iron" -> baseCurrent *= 0.8
        }

        // Position factor
        val posFactor = when (params.position) {
            "1G", "1F", "2F" -> 1.0
            "3G", "3F" -> 0.9
            "4G", "4F" -> 0.85
            "5G", "6G" -> 0.8
            else -> 1.0
        }
        baseCurrent *= posFactor

        val current = baseCurrent.coerceIn(40.0, 400.0)

        val voltage = when (params.process) {
            "MIG", "FCAW" -> 18 + current * 0.05
            "TIG" -> 10 + current * 0.03
            "MMA" -> 20 + current * 0.04
            else -> 20 + current * 0.045
        }.coerceIn(10.0, 40.0)

        val wfs = if (params.process in listOf("MIG", "FCAW")) {
            (current / (wd * 15)).coerceIn(2.0, 20.0)
        } else 0.0

        val travelSpeed = (150 + th * 10).coerceIn(80.0, 400.0) * posFactor

        val efficiency = when (params.process) {
            "MIG" -> 0.85
            "TIG" -> 0.7
            "MMA" -> 0.8
            "FCAW" -> 0.85
            "SAW" -> 0.95
            else -> 0.8
        }

        // HI = (V * I * η) / (speed mm/s * 1000) in kJ/mm
        val speedMmS = travelSpeed / 60.0
        val hi = (voltage * current * efficiency) / (speedMmS * 1000.0)

        // Rough t8/5
        val t85 = (hi * mat.thermalConductivity / 10.0).coerceIn(1.0, 30.0)

        val passes = max(1, (th / (params.process == "SAW" ? 8.0 else 4.0)).toInt())

        val risk = (mat.carbonEquivalent * 40 + (th - 6).coerceAtLeast(0.0) * 2 + (1 - posFactor) * 30).coerceIn(0.0, 100.0)

        val preheat = if (mat.preheatBase > 0 || mat.carbonEquivalent > 0.4 || th > 20) {
            "${mat.preheatBase + (th * 2).toInt()} °C (ориентир)"
        } else "Обычно не требуется"

        val polarity = when (params.process) {
            "MIG" -> if (params.gas.contains("CO2", true) || params.gas.contains("Ar", true)) "DC+" else "DC+"
            "TIG" -> if (params.materialId.startsWith("al")) "AC" else "DC-"
            "MMA" -> "DC+ / DC- в зависимости от электрода"
            else -> "DC+"
        }

        var gasFlow = when (params.process) {
            "MIG", "FCAW" -> 12 + th * 0.5
            "TIG" -> 8 + th * 0.3
            else -> 0.0
        }
        if (params.materialId.startsWith("al") || params.materialId == "titanium" || params.materialId == "copper") gasFlow *= 1.3
        if (params.position in listOf("3G", "4G", "5G", "6G")) gasFlow *= 1.15
        gasFlow = gasFlow.coerceIn(8.0, 25.0)

        val stickOut = when (wd) {
            in 0.6..0.9 -> "10-12 мм"
            in 1.0..1.2 -> "12-15 мм"
            else -> "15-20 мм"
        }

        val filler = when {
            params.materialId.startsWith("al") -> "AlSi5 / AlMg5 (ER4043 / ER5356)"
            params.materialId.startsWith("stainless") -> "ER308L / ER316L"
            params.materialId == "titanium" -> "Чистый Ti или соответствующий сплав"
            else -> "ER70S-6 / аналогичный"
        }

        val edge = when {
            th < 3 -> "Без разделки или небольшая"
            th < 10 -> "V-разделка 60°"
            else -> "X или U-разделка"
        }

        val tips = mutableListOf<String>()
        tips += "Учебные значения. Всегда сверяйте с WPS и процедурами."
        if (params.materialId.startsWith("al")) tips += "Для алюминия: чистая поверхность, AC для TIG, специальная проволока."
        if (risk > 50) tips += "Повышенный риск: рассмотрите подогрев и контроль охлаждения."
        if (params.position !in listOf("1G", "2F")) tips += "Позиционная сварка: снизьте ток на 10-15%, контролируйте ванну."
        tips += "KUKA: используйте ArcTech, touch sensing и seam tracking для стабильности."

        return CalcResult(
            current, voltage, wfs, travelSpeed, hi, efficiency, t85, passes, risk,
            preheat, polarity, gasFlow, stickOut, filler, edge, tips
        )
    }

    fun shopBrief(params: WeldParams): String {
        val calc = calculate(params)
        return """
            Процесс: ${params.process} | Материал: ${materials[params.materialId]?.name ?: params.materialId}
            Толщина ${params.thicknessMm} мм, соединение ${params.jointType}, позиция ${params.position}
            Рекомендуемый ток ~${calc.currentA.toInt()} A, напряжение ~${"%.1f".format(calc.voltageV)} V
            Скорость ~${calc.travelSpeedMmMin.toInt()} мм/мин, HI ~${"%.2f".format(calc.heatInputKJmm)} кДж/мм
            Полярность: ${calc.polarity}
            Газ: ${params.gas} ~${calc.gasFlowLmin.toInt()} л/мин
            ${calc.preheatSuggestion}
            Риск: ${calc.riskScore.toInt()}/100
        """.trimIndent()
    }

    fun diagnoseWithConfidence(query: String): List<Diagnosis> {
        val q = query.lowercase()
        return defects.mapNotNull { def ->
            val matches = def.keywords.count { q.contains(it) }
            if (matches > 0) {
                val conf = (60 + matches * 15).coerceAtMost(95)
                Diagnosis(def, conf)
            } else null
        }.sortedByDescending { it.confidence }
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Перед сваркой алюминия тщательно очистите оксидную плёнку.",
            "Для KUKA KSS 5.5: калибровка TCP методом XYZ 4-Point даёт высокую точность.",
            "В позиции 3G/4G снижайте ток на 10-15% и контролируйте ванну.",
            "ArcTech на KUKA помогает поддерживать стабильную дугу.",
            "Touch sensing и seam tracking повышают качество при серийном производстве.",
            "Всегда проверяйте enabling switch в центральном положении в T1/T2.",
            "Подогрев углеродистых сталей с высоким CE снижает риск трещин.",
            "Для титана защитный газ нужен с обеих сторон шва.",
            "Регулярно проверяйте расход газа и чистоту сопла.",
            "В симуляторе отрабатывайте последовательность Drives ON → Enabling → JOG."
        )
        return tips[Random.nextInt(tips.size)]
    }

    fun nextAction(completedIds: Set<String>): String {
        val allIds = allProcedures.map { it.id }
        val remaining = allIds.filter { it !in completedIds }
        return if (remaining.isEmpty()) {
            "Все процедуры пройдены! Повторите квиз или попробуйте симулятор."
        } else {
            val next = allProcedures.find { it.id == remaining.first() }
            "Следующая рекомендация: ${next?.title ?: remaining.first()}"
        }
    }

    fun related(procedureId: String): List<String> {
        // Simple related based on category or id
        val proc = allProcedures.find { it.id == procedureId } ?: return emptyList()
        return allProcedures.filter { it.category == proc.category && it.id != procedureId }.map { it.id }.take(3)
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weakCategories: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = 5 + completedIds.size / 3
        val weakBonus = weakCategories.size * 2
        val performance = if (lastTotal > 0) lastScore.toDouble() / lastTotal else 0.7
        val adj = if (performance < 0.6) 3 else if (performance > 0.9) -1 else 0
        return (base + weakBonus + adj).coerceIn(5, 15)
    }

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        val knowledge = listOf(
            QuizQuestion("В каком режиме KUKA требуется enabling switch в центральном положении?",
                listOf("AUT", "T1 и T2", "AUT EXT", "Все режимы"), 1, "mode-switch"),
            QuizQuestion("Какая полярность обычно для TIG на алюминии?",
                listOf("DC-", "DC+", "AC", "AC/DC"), 2, "kcp-overview"),
            QuizQuestion("Что означает E-STOP на пульте KCP?",
                listOf("Аварийный останов", "Включение приводов", "Выбор режима", "Старт программы"), 0, "kcp-overview"),
            QuizQuestion("Для алюминия 1100 характерна:",
                listOf("Высокая прочность", "Отличная свариваемость и низкая прочность", "Высокий CE", "Плохая теплопроводность"), 1, "calculator"),
            QuizQuestion("Подогрев обычно требуется при:",
                listOf("Низком CE и тонком металле", "Высоком углеродном эквиваленте или толстом сечении", "Алюминии", "Нержавейке 304"), 1, "calculator"),
            QuizQuestion("Какой расход газа обычно выше?",
                listOf("Для стали в 1G", "Для алюминия и позиционных швов", "Для тонкой нержавейки", "Всегда одинаковый"), 1, "calculator"),
            QuizQuestion("Space Mouse на KCP используется для:",
                listOf("Ввода текста", "Ручного 6D-перемещения", "Выбора режима", "Аварийного останова"), 1, "kcp-overview"),
            QuizQuestion("В AUT режиме enabling switch:",
                listOf("Обязателен", "Не используется", "Только для T2", "Всегда в панике"), 1, "mode-switch")
        )

        val selected = knowledge.shuffled().take(count.coerceAtLeast(1))
        return selected
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) (score * 100 / total) else 0
        return "Учебный сертификат\nПройдено процедур: ${completedIds.size}\nСтрик: $streak дней\nРезультат квиза: $score/$total ($pct%)\n\nЭто учебное достижение. Не заменяет профессиональную квалификацию."
    }

    // Simple SM-2 like ease factor update
    fun updateSm2(quality: Int, currentEase: Double, interval: Int): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        val newEase = (currentEase + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))).coerceIn(1.3, 2.5)
        val newInterval = if (q < 3) 1 else (interval * newEase).toInt().coerceAtLeast(1)
        return newEase to newInterval
    }
}
