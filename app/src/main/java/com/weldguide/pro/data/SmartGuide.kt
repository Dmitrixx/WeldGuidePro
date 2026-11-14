package com.weldguide.pro.data

import kotlin.math.*
import java.time.LocalDate

data class Material(
    val id: String,
    val name: String,
    val density: Double = 7.8,
    val thermalCond: Double = 40.0,
    val preheatBase: Int = 0,
    val carbonEqBase: Double = 0.25,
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
    val interpassSuggestion: String,
    val polarity: String,
    val gasFlowLmin: Double,
    val stickOutMm: String,
    val fillerSuggestion: String,
    val edgePrep: String,
    val tips: List<String>
)

data class Defect(
    val id: String,
    val name: String,
    val causes: List<String>,
    val fixes: List<String>
)

data class DefectDiag(
    val defect: Defect,
    val confidence: Int
)

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val procedureId: String = ""
)

object SmartGuide {
    val materials = mapOf(
        "mild_steel" to Material("mild_steel", "Мягкая сталь", 7.85, 50.0, 0, 0.25, "S235/S275"),
        "carbon_steel" to Material("carbon_steel", "Углеродистая", 7.85, 45.0, 50, 0.40, "C-Mn"),
        "hsla" to Material("hsla", "HSLA", 7.85, 42.0, 80, 0.45, "Высокопрочная низколегир."),
        "stainless_304" to Material("stainless_304", "Нерж. 304", 8.0, 16.0, 0, 0.05, "Аустенитная"),
        "stainless_316" to Material("stainless_316", "Нерж. 316", 8.0, 15.0, 0, 0.06, "С Mo"),
        "duplex" to Material("duplex", "Дуплекс", 7.8, 15.0, 50, 0.35, "2205"),
        "al_6061" to Material("al_6061", "Al 6061", 2.7, 167.0, 0, 0.0, "Алюминий"),
        "al_5356" to Material("al_5356", "Al 5356", 2.7, 120.0, 0, 0.0, "Присадочная"),
        "ti" to Material("ti", "Титан", 4.5, 17.0, 0, 0.0, "Чистый / сплавы"),
        "cu" to Material("cu", "Медь", 8.96, 401.0, 100, 0.0, "Высокая теплопроводность"),
        "mg" to Material("mg", "Магний", 1.74, 156.0, 0, 0.0, "Лёгкий"),
        "inconel" to Material("inconel", "Inconel", 8.4, 11.0, 50, 0.2, "Никелевый сплав"),
        "ni" to Material("ni", "Никель 200", 8.9, 70.0, 0, 0.0, ""),
        "cast_iron" to Material("cast_iron", "Чугун", 7.2, 50.0, 200, 0.8, "Серый / ковкий"),
        "al_4043" to Material("al_4043", "Al 4043", 2.7, 150.0, 0, 0.0, "Si-присадка")
    )

    private val defects = listOf(
        Defect("porosity", "Пористость", listOf("Влага", "Загрязнение", "Недостаточный газ", "Сквозняк", "Длинный stick-out"), listOf("Сухая проволока", "Увеличить расход газа", "Очистить поверхность", "Защитить от сквозняка")),
        Defect("crack", "Трещина", listOf("Высокий CE", "Быстрое охлаждение", "Водород", "Остаточные напряжения"), listOf("Подогрев", "Медленное охлаждение", "Низководородные электроды", "Контроль interpass")),
        Defect("undercut", "Подрез", listOf("Высокий ток", "Быстрая скорость", "Неправильный угол"), listOf("Снизить ток", "Замедлить", "Корректировать угол")),
        Defect("lack_fusion", "Непровар", listOf("Низкий ток", "Быстрая скорость", "Загрязнение", "Неправильный угол"), listOf("Увеличить ток", "Замедлить", "Очистить", "Изменить угол")),
        Defect("burn_through", "Прожог", listOf("Высокий ток", "Малая толщина", "Медленная скорость"), listOf("Снизить ток", "Увеличить скорость", "Использовать импульс")),
        Defect("spatter", "Брызги", listOf("Неправильный газ", "Длинный stick-out", "Высокое напряжение", "CO2"), listOf("Корректировать газ/полярность", "Укоротить вылет", "Снизить напряжение")),
        Defect("overlap", "Наплыв", listOf("Низкая скорость", "Избыток металла", "Неправильный угол"), listOf("Увеличить скорость", "Снизить WFS")),
        Defect("underfill", "Недозаполнение", listOf("Низкий WFS", "Быстрая скорость"), listOf("Увеличить подачу", "Замедлить")),
        Defect("slag", "Шлак", listOf("Неправильная техника", "Загрязнение", "Неправильный угол"), listOf("Правильный угол", "Очистка между проходами"))
    )

    fun calculate(params: WeldParams): CalcResult {
        val mat = materials[params.materialId] ?: materials["mild_steel"]!!
        val th = params.thicknessMm.coerceIn(0.5, 50.0)
        val wd = params.wireDiameterMm.coerceIn(0.6, 2.4)

        // Improved base current heuristics (A per mm, adjusted)
        var basePerMm = when (params.process) {
            "MIG", "FCAW" -> 45.0
            "TIG" -> 35.0
            "MMA" -> 40.0
            "SAW" -> 55.0
            else -> 45.0
        }
        if (params.jointType == "fillet") basePerMm *= 1.2
        if (params.jointType == "lap") basePerMm *= 1.1
        if (params.position in listOf("3G", "4G", "5G", "6G", "3F", "4F")) basePerMm *= 0.82
        if (mat.thermalCond > 100) basePerMm *= 1.25 // Al, Cu etc.
        if (mat.thermalCond < 20) basePerMm *= 0.9 // Ti, stainless, Inconel

        val current = (basePerMm * th).coerceIn(40.0, 450.0)

        val voltage = when (params.process) {
            "TIG" -> 10.0 + th * 0.4 + (if (params.materialId.startsWith("al")) 2.0 else 0.0)
            "MMA" -> 20.0 + th * 0.7
            "SAW" -> 28.0 + th * 0.5
            else -> 16.0 + th * 0.55 + (if (params.gas.contains("CO2", ignoreCase = true)) 1.5 else 0.0)
        }.coerceIn(10.0, 36.0)

        val wfs = when (params.process) {
            "MIG", "FCAW" -> (current / (12.0 + wd * 8.0)).coerceIn(1.5, 25.0)
            else -> 0.0
        }

        val speed = (current * 0.65 / th * 100).coerceIn(80.0, 900.0) // mm/min

        val eta = when (params.process) {
            "TIG" -> 0.65
            "MMA" -> 0.75
            "SAW" -> 0.95
            "FCAW" -> 0.82
            else -> 0.80
        }
        // Standard HI formula: kJ/mm = (V * I * 60) / (speed_mm_min * 1000) * eta
        val hi = (voltage * current * 60.0) / (speed * 1000.0) * eta

        // Improved t8/5 approx (simplified Rosenthal-like)
        val t85 = ((mat.thermalCond * th) / (hi * 50.0 + 1.0)).coerceIn(1.5, 40.0)

        val passes = max(1, ceil(th / (wd * 2.8)).toInt())

        val risk = (mat.carbonEqBase * 120 + (if (hi > 2.0) 15 else 0) + (if (params.position.contains("G") || params.position.contains("F") && params.position != "1G" && params.position != "1F") 12 else 0) + (if (th > 15) 10 else 0)).coerceIn(0.0, 100.0)

        val preheat = if (mat.preheatBase > 0 || th > 16 || risk > 55) "${(mat.preheatBase + th * 1.5).toInt()} °C" else "Не требуется"
        val interpass = if (passes > 1) "${(120 + th * 3).toInt()} °C max" else "—"

        val polarity = when (params.process) {
            "TIG" -> if (params.materialId.startsWith("al")) "AC" else "DCEN (прямая)"
            "MMA" -> if (params.materialId.contains("stainless")) "DCEP" else "DCEP или AC"
            else -> "DCEP (обратная)"
        }

        val gasFlow = when {
            params.process == "TIG" -> if (params.materialId.startsWith("al")) 10.0 else 8.0
            params.gas.contains("Ar", ignoreCase = true) -> 10.0 + th * 0.3
            else -> 14.0 + th * 0.4
        }.coerceIn(6.0, 28.0)

        val stickOut = if (params.process == "MIG" || params.process == "FCAW") "${(wd * 7).toInt()}-${(wd * 12).toInt()} мм" else "—"

        val filler = when {
            params.materialId.startsWith("al") -> "Al-5356 / 4043 / 5356"
            params.materialId.contains("stainless") -> "ER308L / 316L / 309L"
            params.materialId == "ti" -> "Титановая проволока (ERTi)"
            params.materialId == "duplex" -> "ER2209"
            params.materialId == "inconel" -> "ERNiCrMo-3"
            else -> "ER70S-6 / ER70S-3"
        }

        val edge = when {
            th > 15 -> "V-groove 60°, root gap 2-4 мм, root face 1-2 мм"
            th > 8 -> "V-groove 70°, gap 1.5-3 мм"
            else -> "Square butt, gap 0.5-2 мм"
        }

        val tips = mutableListOf(
            "Проверьте чистоту поверхности, кромок и проволоки.",
            "Используйте соответствующий газ и контролируйте расход.",
            "Следите за углом горелки, stick-out и скоростью."
        )
        if (mat.thermalCond > 150) tips.add("Высокая теплопроводность — увеличьте ток и используйте предварительный подогрев/импульс.")
        if (risk > 50) tips.add("Повышенный риск трещин — подогрев, низководородные материалы, контроль t8/5.")
        if (params.process == "MIG" && params.gas.contains("CO2", ignoreCase = true)) tips.add("Чистый CO2 увеличивает проплавление и брызги; рассмотрите смеси Ar/CO2.")
        if (params.materialId == "ti") tips.add("Титан: полная инертная защита, чистая среда, никаких загрязнений.")
        if (params.position.contains("4") || params.position.contains("6")) tips.add("Потолочные/сложные позиции: снизьте ток на 10-20%, короткие проходы.")

        return CalcResult(
            current, voltage, wfs, speed, hi, eta, t85, passes, risk,
            preheat, interpass, polarity, gasFlow, stickOut, filler, edge, tips
        )
    }

    fun shopBrief(params: WeldParams): String {
        val calc = calculate(params)
        return """
            Материал: ${materials[params.materialId]?.name ?: params.materialId}
            Процесс: ${params.process}, позиция ${params.position}, соед. ${params.jointType}
            Рекомендуемые: ${calc.currentA.toInt()}A / ${"%.1f".format(calc.voltageV)}V
            WFS ~${"%.1f".format(calc.wfsMmin)} м/мин, скорость ~${calc.travelSpeedMmMin.toInt()} мм/мин
            HI: ${"%.2f".format(calc.heatInputKJmm)} кДж/мм, проходов ~${calc.estimatedPasses}
            Риск: ${calc.riskScore.toInt()}/100. Подогрев: ${calc.preheatSuggestion}
            KUKA: проверьте TCP, ArcTech (U/I, WFS), enabling в T1, safety zones.
        """.trimIndent()
    }

    fun diagnoseWithConfidence(query: String): List<DefectDiag> {
        val q = query.lowercase()
        return defects.mapNotNull { def ->
            var score = 0
            if (q.contains(def.name.lowercase().take(4)) || q.contains(def.id)) score += 70
            def.causes.forEach { cause ->
                if (q.contains(cause.lowercase().take(4))) score += 20
            }
            if (q.contains("пор") && def.id == "porosity") score = 95
            if (q.contains("трещ") && def.id == "crack") score = 90
            if (q.contains("подрез") && def.id == "undercut") score = 90
            if (q.contains("непров") && def.id == "lack_fusion") score = 85
            if (q.contains("брызг") && def.id == "spatter") score = 85
            if (score > 30) DefectDiag(def, score.coerceAtMost(98)) else null
        }.sortedByDescending { it.confidence }
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Перед сваркой Al тщательно очистите оксидную плёнку и используйте AC или импульсный MIG.",
            "Для HSLA всегда проверяйте CE и подогрев по WPS.",
            "На KCP: в T1 enabling должен быть в среднем положении для движения.",
            "Следите за расходом газа — сквозняк = поры. Используйте защитные экраны.",
            "Interpass температура критична для многопроходных швов на высокопрочных сталях.",
            "Для титана — только инертный газ, чистая среда, никакой влаги.",
            "На роботе: всегда калибруйте TCP перед сваркой.",
            "Импульсный MIG улучшает контроль тепловвода на Al и тонких листах."
        )
        return tips[LocalDate.now().dayOfYear % tips.size]
    }

    fun nextQuizQuestion(): Pair<String, List<String>> {
        val questions = listOf(
            "Что делает enabling switch на KCP в T1?" to listOf("Разрешает движение при среднем положении", "Выключает робота", "Меняет режим"),
            "Для алюминия лучше использовать?" to listOf("AC TIG или импульсный MIG", "Только DCEN", "MMA"),
            "Высокий тепловой ввод увеличивает риск?" to listOf("Трещин и деформаций", "Пористости всегда", "Ничего")
        )
        return questions.random()
    }

    fun nextAction(completedIds: Set<String>): String {
        val total = 20 // approximate number of procedures
        val done = completedIds.size
        return when {
            done == 0 -> "Начните с базовых процедур по пульту KCP и безопасности."
            done < 5 -> "Продолжайте изучение режимов и JOG. Пройдено $done процедур."
            done < total / 2 -> "Отличный прогресс! Попробуйте квиз или калькулятор параметров."
            else -> "Почти эксперт. Повторите слабые темы и используйте симулятор."
        }
    }

    fun related(procedureId: String): List<String> {
        // Simple related mapping based on common ids (assume some exist)
        return when {
            procedureId.contains("safety") || procedureId.contains("t1") -> listOf("enabling", "modes")
            procedureId.contains("jog") -> listOf("tcp", "arc")
            else -> emptyList()
        }
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weakCategories: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = 5 + completedIds.size / 3
        val adjust = if (lastTotal > 0 && lastScore * 100 / lastTotal < 70) 2 else 0
        return (base + weakCategories.size + adjust).coerceIn(5, 15)
    }

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        val pool = listOf(
            QuizQuestion("Что разрешает enabling switch в T1?", listOf("Движение при среднем положении", "Полный стоп", "Смену режима"), 0, "safety"),
            QuizQuestion("Для Al 6061 предпочтительный процесс?", listOf("Импульсный MIG или AC TIG", "MMA", "SAW"), 0, "al"),
            QuizQuestion("Что такое TCP?", listOf("Tool Center Point", "Temperature Control Point", "Total Current Power"), 0, "tcp"),
            QuizQuestion("Высокий CE увеличивает риск?", listOf("Холодных трещин", "Пор", "Брызг"), 0, "materials"),
            QuizQuestion("Режим T1 на KUKA?", listOf("Ручной с ограниченной скоростью", "Автоматический", "Симуляция"), 0, "modes"),
            QuizQuestion("Пористость часто из-за?", listOf("Влаги или недостаточного газа", "Высокого тока", "Медленной скорости"), 0, "defects"),
            QuizQuestion("ArcTech на KUKA управляет?", listOf("Параметрами дуги", "Движением осей", "Программой"), 0, "arc"),
            QuizQuestion("Для тонких листов лучше?", listOf("Низкий ток, высокая скорость", "Высокий ток", "Много проходов"), 0, "calc")
        )
        return pool.shuffled().take(count.coerceAtMost(pool.size))
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) score * 100 / total else 0
        return "Сертификат учебного курса: пройдено ${completedIds.size} процедур, стрик $streak дней. Квиз: $pct%. Продолжайте тренировку!"
    }

    fun updateSm2(quality: Int, currentEase: Double, interval: Int): Pair<Double, Int> {
        // Simplified SM-2
        val q = quality.coerceIn(0, 5)
        val newEase = (currentEase + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))).coerceIn(1.3, 2.5)
        val newInterval = if (q < 3) 1 else (interval * newEase).toInt().coerceAtLeast(1)
        return newEase to newInterval
    }
}
