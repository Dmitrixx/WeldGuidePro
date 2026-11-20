package com.weldguide.pro.data

import java.time.LocalDateTime
import kotlin.math.*

/**
 * SMART Layer — WeldGuide Pro
 * Максимально умный экспертный модуль (AI-maintained).
 * Все расчёты ориентировочные / учебные. Всегда сверяйте с WPS, AWS D1.1, ISO 15614, EN 1011.
 */
object SmartGuide {

    // ─── Materials ───────────────────────────────────────────────
    data class Material(
        val id: String,
        val name: String,
        val ce: Double,          // Carbon equivalent (approx)
        val conductivity: Double, // relative thermal conductivity
        val optimalHi: Double,   // kJ/mm target
        val filler: String,
        val polarity: String,
        val preheatBase: Int,    // °C
        val group: String        // "steel", "stainless", "aluminum", "special"
    )

    val materials = listOf(
        Material("s235", "S235JR", 0.35, 1.0, 0.8, "ER70S-6", "DC+", 50, "steel"),
        Material("s275", "S275JR", 0.38, 1.0, 0.9, "ER70S-6", "DC+", 60, "steel"),
        Material("s355", "S355JR", 0.42, 0.95, 1.0, "ER70S-6", "DC+", 80, "steel"),
        Material("s420", "S420MC", 0.45, 0.9, 1.1, "ER80S-D2", "DC+", 100, "steel"),
        Material("s460", "S460ML", 0.48, 0.85, 1.2, "ER90S-G", "DC+", 120, "steel"),
        Material("s690", "S690QL", 0.55, 0.75, 1.4, "ER110S-G", "DC+", 150, "steel"),
        Material("hardox", "Hardox 450", 0.50, 0.7, 1.3, "ER110S-G", "DC+", 150, "steel"),
        Material("4130", "AISI 4130", 0.55, 0.8, 1.1, "ER80S-D2", "DC+", 150, "steel"),
        Material("4140", "AISI 4140", 0.60, 0.75, 1.2, "ER100S-G", "DC+", 200, "steel"),
        Material("p91", "P91 / X10CrMoVNb9-1", 0.70, 0.6, 1.5, "ER90S-B3", "DC+", 200, "steel"),
        Material("q235", "Q235", 0.36, 1.0, 0.85, "ER70S-6", "DC+", 50, "steel"),
        Material("a36", "ASTM A36", 0.38, 1.0, 0.9, "ER70S-6", "DC+", 60, "steel"),
        Material("304", "AISI 304", 0.05, 0.4, 0.7, "ER308L", "DC+", 0, "stainless"),
        Material("316", "AISI 316", 0.05, 0.4, 0.75, "ER316L", "DC+", 0, "stainless"),
        Material("309", "AISI 309", 0.05, 0.4, 0.8, "ER309L", "DC+", 0, "stainless"),
        Material("310", "AISI 310", 0.05, 0.35, 0.85, "ER310", "DC+", 0, "stainless"),
        Material("duplex", "Duplex 2205", 0.10, 0.45, 0.9, "ER2209", "DC+", 50, "stainless"),
        Material("super_duplex", "Super Duplex 2507", 0.12, 0.4, 1.0, "ER2594", "DC+", 80, "stainless"),
        Material("h13", "Tool Steel H13", 0.55, 0.65, 1.3, "ER110S-G", "DC+", 250, "steel"),
        Material("al5052", "Al 5052", 0.0, 2.5, 0.5, "ER5356", "AC", 0, "aluminum"),
        Material("al6061", "Al 6061", 0.0, 2.3, 0.55, "ER4043", "AC", 0, "aluminum"),
        Material("al5083", "Al 5083", 0.0, 2.4, 0.5, "ER5356", "AC", 0, "aluminum"),
        Material("brass", "Brass", 0.0, 1.8, 0.6, "Silicon Bronze", "DC+", 0, "special"),
        Material("copper", "Copper", 0.0, 4.0, 0.7, "ERCu", "DC+", 0, "special"),
        Material("ti", "Titanium Gr2", 0.0, 0.2, 0.6, "ERTi-2", "DC-", 0, "special"),
        Material("inconel", "Inconel 625", 0.05, 0.3, 1.0, "ERNiCrMo-3", "DC+", 100, "special"),
        Material("hastelloy", "Hastelloy C276", 0.05, 0.3, 1.0, "ERNiCrMo-4", "DC+", 100, "special"),
        Material("9ni", "9% Ni Steel", 0.15, 0.7, 1.2, "ENiCrMo-3", "DC+", 100, "steel"),
        Material("s500", "S500MC", 0.46, 0.88, 1.15, "ER80S-D2", "DC+", 110, "steel"),
        Material("s550", "S550MC", 0.50, 0.82, 1.25, "ER90S-G", "DC+", 130, "steel"),
        Material("al1100", "Al 1100", 0.0, 2.6, 0.45, "ER1100", "AC", 0, "aluminum"),
        Material("al2024", "Al 2024", 0.0, 2.2, 0.6, "ER4043", "AC", 0, "aluminum"),
        Material("al7075", "Al 7075", 0.0, 2.1, 0.65, "ER5356", "AC", 0, "aluminum"),
        Material("monel", "Monel 400", 0.05, 0.35, 0.95, "ERNiCu-7", "DC+", 50, "special"),
        Material("invar", "Invar 36", 0.05, 0.25, 0.8, "ERNiFeCr-1", "DC+", 80, "special"),
        Material("cast_iron", "Cast Iron", 0.8, 0.6, 0.9, "NiFe", "DC+", 200, "special")
    )

    val processes = listOf("MIG", "TIG", "FCAW", "MMA", "SAW")
    val positions = listOf("PA", "PB", "PC", "PD", "PE", "PF", "PG")

    // ─── Data classes ─────────────────────────────────────────────
    data class CalcEntry(
        val timestamp: LocalDateTime,
        val materialId: String,
        val thickness: Double,
        val process: String,
        val hi: Double,
        val risk: Int,
        val note: String = ""
    )

    data class Recommendation(
        val current: Double,          // A
        val voltage: Double,          // V
        val travelSpeed: Double,      // mm/min
        val hi: Double,               // kJ/mm
        val t85: Double,              // s
        val depositionRate: Double,   // kg/h
        val gasFlow: Double,          // l/min
        val stickOut: Double,         // mm
        val preheat: Int,             // °C
        val multiPass: Boolean,
        val filler: String,
        val polarity: String,
        val risk: Int,                // 0-100
        val insights: List<String>,
        val predictedDefects: List<String>,
        val wireFeedSpeed: Double = 0.0,  // m/min approx
        val interpassTemp: Int = 0,       // °C
        val gasType: String = ""
    )

    // ─── Core calculations ───────────────────────────────────────────
    fun recommendParameters(
        materialId: String,
        thickness: Double,
        process: String,
        position: String = "PA",
        jointType: String = "butt",
        wireDiameter: Double = 1.2
    ): Recommendation {
        val mat = materials.find { it.id == materialId } ?: materials.first()
        val posFactor = when (position) {
            "PA", "PB" -> 1.0
            "PC", "PD" -> 0.9
            "PE" -> 0.75
            "PF" -> 0.85
            "PG" -> 0.7
            else -> 1.0
        }
        val jointFactor = when (jointType.lowercase()) {
            "butt", "square" -> 1.0
            "fillet" -> 0.85
            "lap" -> 0.9
            "corner" -> 0.8
            else -> 1.0
        }

        val baseCurrent = when (process) {
            "MIG" -> 80 + thickness * 25
            "TIG" -> 50 + thickness * 30
            "FCAW" -> 90 + thickness * 28
            "MMA" -> 70 + thickness * 22
            "SAW" -> 150 + thickness * 40
            else -> 100 + thickness * 25
        }
        val current = (baseCurrent * posFactor * jointFactor * mat.conductivity.coerceIn(0.5, 1.5)).coerceIn(60.0, 400.0)
        val voltage = when (process) {
            "MIG" -> 18 + current * 0.03
            "TIG" -> 12 + current * 0.02
            "FCAW" -> 20 + current * 0.025
            "MMA" -> 20 + current * 0.02
            "SAW" -> 28 + current * 0.015
            else -> 20.0
        }.coerceIn(10.0, 40.0)

        val travelSpeed = (300 + thickness * 40) * posFactor
        val efficiency = when (process) { "MIG" -> 0.8; "TIG" -> 0.6; "FCAW" -> 0.85; "MMA" -> 0.7; "SAW" -> 0.95; else -> 0.75 }
        val hi = (voltage * current * 60 * efficiency) / (travelSpeed * 1000) // kJ/mm

        // Simplified Rosenthal / EN 1011 t8/5
        val t85 = (thickness.pow(2) * hi * 0.15 / (mat.conductivity + 0.3)) * (1 + (mat.preheatBase / 200.0)) * jointFactor
        val deposition = (current * 0.012 * wireDiameter) * (if (process == "SAW") 1.4 else 1.0)
        val gasFlow = when (process) { "MIG" -> 12 + thickness; "TIG" -> 8 + thickness * 0.5; "FCAW" -> 15.0; else -> 0.0 }
        val stickOut = if (process in listOf("MIG", "FCAW")) 12 + wireDiameter * 5 else 0.0
        val preheat = (mat.preheatBase + (mat.ce * 100) + (thickness * 5) + if (hi > mat.optimalHi * 1.3) 30 else 0).toInt().coerceAtMost(300)
        val multiPass = thickness > 8 || hi > mat.optimalHi * 1.2

        val gasType = when {
            process == "TIG" && mat.group == "aluminum" -> "Ar or Ar/He"
            process == "MIG" && mat.group == "aluminum" -> "Ar or Ar/He"
            process == "MIG" && mat.group == "steel" -> "Ar/CO2 80/20 or 90/10"
            process == "FCAW" -> "CO2 or Ar/CO2"
            process == "TIG" && mat.group == "stainless" -> "Ar"
            process == "SAW" -> "Flux (no gas)"
            else -> if (process in listOf("MIG", "TIG", "FCAW")) "Ar/CO2" else "N/A"
        }
        val wireFeedSpeed = if (process in listOf("MIG", "FCAW")) {
            (current * 0.05 / wireDiameter.coerceAtLeast(0.8)).coerceIn(2.0, 20.0)
        } else 0.0
        val interpassTemp = (preheat + 50 + (mat.ce * 50).toInt()).coerceAtMost(250)

        val risk = calculateRisk(mat, thickness, hi, t85, position, process)
        val insights = getSmartInsights(mat, thickness, hi, t85, risk, position, process, jointType)
        val defects = predictPotentialDefects(mat, thickness, hi, t85, risk, process)

        return Recommendation(
            current = current.roundToInt().toDouble(),
            voltage = (voltage * 10).roundToInt() / 10.0,
            travelSpeed = travelSpeed.roundToInt().toDouble(),
            hi = (hi * 100).roundToInt() / 100.0,
            t85 = (t85 * 10).roundToInt() / 10.0,
            depositionRate = (deposition * 10).roundToInt() / 10.0,
            gasFlow = gasFlow.roundToInt().toDouble(),
            stickOut = stickOut.roundToInt().toDouble(),
            preheat = preheat,
            multiPass = multiPass,
            filler = mat.filler,
            polarity = mat.polarity,
            risk = risk,
            insights = insights,
            predictedDefects = defects,
            wireFeedSpeed = (wireFeedSpeed * 10).roundToInt() / 10.0,
            interpassTemp = interpassTemp,
            gasType = gasType
        )
    }

    fun optimizeRecommendation(rec: Recommendation): Recommendation {
        // Reduce current ~10 %, increase speed ~10 %, recalculate
        val newCurrent = rec.current * 0.9
        val newSpeed = rec.travelSpeed * 1.1
        val efficiency = 0.8 // approx
        val newHi = (rec.voltage * newCurrent * 60 * efficiency) / (newSpeed * 1000)
        val newT85 = rec.t85 * 0.85
        val newRisk = (rec.risk * 0.75).toInt().coerceIn(0, 100)
        return rec.copy(
            current = newCurrent.roundToInt().toDouble(),
            travelSpeed = newSpeed.roundToInt().toDouble(),
            hi = (newHi * 100).roundToInt() / 100.0,
            t85 = (newT85 * 10).roundToInt() / 10.0,
            risk = newRisk,
            insights = rec.insights + "Оптимизировано: ток ↓10 %, скорость ↑10 % → ниже HI и риск",
            predictedDefects = rec.predictedDefects.filterNot { it.contains("горяч", ignoreCase = true) }
        )
    }

    private fun calculateRisk(mat: Material, thickness: Double, hi: Double, t85: Double, position: String, process: String): Int {
        var r = 10
        if (mat.ce > 0.4) r += (mat.ce * 40).toInt()
        if (thickness > 10) r += ((thickness - 10) * 2).toInt()
        if (hi > mat.optimalHi * 1.4) r += 20
        if (t85 > 15) r += 15
        if (position in listOf("PE", "PG")) r += 10
        if (process == "MMA") r += 5
        return r.coerceIn(0, 100)
    }

    fun getSmartInsights(
        mat: Material, thickness: Double, hi: Double, t85: Double, risk: Int,
        position: String, process: String, jointType: String
    ): List<String> {
        val list = mutableListOf<String>()
        if (risk > 60) list += "Высокий риск: рекомендуется подогрев ≥${mat.preheatBase}°C и контроль межпроходной температуры"
        if (hi > mat.optimalHi * 1.3) list += "HI выше оптимального для ${mat.name} — снизьте ток или увеличьте скорость"
        if (t85 > 12 && mat.group == "steel") list += "t8/5 > 12 с — риск снижения ударной вязкости; рассмотрите многопроходную схему"
        if (position in listOf("PE", "PG")) list += "Потолочное/вертикальное вниз: уменьшите ток на 15–20 %, увеличьте контроль ванны"
        if (process == "TIG" && thickness > 6) list += "Для толстых листов TIG рассмотрите корневой проход + заполнение MIG/FCAW"
        if (mat.group == "aluminum") list += "Алюминий: используйте AC, чистую поверхность, Ar/He смесь при толщине >5 мм. Контролируйте скорость подачи проволоки."
        if (jointType.contains("fillet", true)) list += "Угловой шов: контролируйте катет, избегайте подрезов на вертикальной стенке"
        if (mat.ce > 0.5) list += "Высокий CE: строго контролируйте подогрев, межпроходную температуру и используйте низководородные материалы"
        if (list.isEmpty()) list += "Параметры в безопасном диапазоне. Контролируйте скорость и межпроходную температуру."
        return list
    }

    fun predictPotentialDefects(mat: Material, thickness: Double, hi: Double, t85: Double, risk: Int, process: String): List<String> {
        val d = mutableListOf<String>()
        if (hi > mat.optimalHi * 1.5) d += "Горячие трещины / пористость (высокий HI)"
        if (t85 > 20 && mat.ce > 0.4) d += "Холодные трещины / водородное растрескивание"
        if (risk > 70) d += "Непровар или непроплавление при снижении тока"
        if (process == "MIG" && thickness < 3) d += "Прожог тонкого металла"
        if (mat.group == "aluminum") d += "Пористость (влага/оксиды), горячие трещины"
        if (position in listOf("PE", "PG")) d += "Натёки / непровар в потолочном положении"
        if (mat.ce > 0.45 && t85 > 15) d += "Риск холодных трещин из-за высокого CE и медленного охлаждения"
        if (d.isEmpty()) d += "Низкая вероятность типичных дефектов при соблюдении параметров"
        return d
    }

    fun diagnose(codeOrDefect: String): String {
        val q = codeOrDefect.lowercase()
        return when {
            q.contains("kss") || q.contains("ксс") || q.contains("error") ->
                "Код KUKA: проверьте сообщения на KCP, статус приводов, концевые выключатели, шину X11. Перезагрузите систему в T1."
            q.contains("пористость") || q.contains("porosity") ->
                "Пористость: влажный флюс/проволока, недостаточная защита газом, загрязнённая поверхность, высокая скорость."
            q.contains("трещин") || q.contains("crack") ->
                "Трещины: высокий CE + низкий подогрев, высокий HI, водород. Подогрев + межпроходной контроль + низководородные материалы."
            q.contains("непровар") || q.contains("lack") ->
                "Непровар: низкий ток, высокая скорость, плохая подготовка кромок, неправильный угол горелки."
            q.contains("подрез") || q.contains("undercut") ->
                "Подрез: высокий ток, неправильный угол, высокая скорость в угловых швах."
            q.contains("прожог") || q.contains("burn") ->
                "Прожог: слишком высокий ток или низкая скорость для тонкого металла. Снизьте ток, увеличьте скорость."
            q.contains("x11") || q.contains("safety") ->
                "X11 / безопасность: проверьте внешние сигналы безопасности, аварийные выключатели, шину безопасности KUKA."
            else -> "Общая диагностика: проверьте параметры, подготовку, газ, подогрев. Сверьте с WPS."
        }
    }

    // ─── SM-2 (simplified SuperMemo-2) ───────────────────────────────────────
    fun updateSm2(quality: Int, ease: Double, interval: Int): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        val newEase = (ease + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))).coerceAtLeast(1.3)
        val newInterval = when {
            q < 3 -> 1
            interval == 0 -> 1
            interval == 1 -> 6
            else -> (interval * newEase).toInt().coerceAtLeast(1)
        }
        return newEase to newInterval
    }

    // ─── Tips, next action, related, quizzes ─────────────────────────────────────────
    fun dailyTip(): String = listOf(
        "Перед сваркой проверяйте чистоту кромок и отсутствие масла/ржавчины.",
        "Для сталей с CE > 0.4 всегда контролируйте подогрев и межпроходную температуру.",
        "На KCP в режиме T1 скорость Space Mouse ограничена — используйте для точного позиционирования.",
        "Оптимальный HI зависит от толщины и материала; калькулятор даёт ориентир, WPS — закон.",
        "После длинного простоя проверьте калибровку приводов и сообщения диагностики."
    ).random()

    fun nextAction(completedIds: Set<String>, weakCategories: Set<String>): String {
        if (completedIds.isEmpty()) return "Начните с обзора пульта KCP и базовых процедур."
        if (weakCategories.isNotEmpty()) return "Повторите категорию: ${weakCategories.first()} (слабые места)."
        return "Продолжайте квизы и калькулятор для закрепления параметров."
    }

    fun related(procedureId: String): List<String> {
        // Simple related mapping based on category prefixes
        return when {
            procedureId.startsWith("kcp") -> listOf("kcp-overview", "kcp-buttons", "kcp-modes")
            procedureId.contains("weld") || procedureId.contains("param") -> listOf("calc-basic", "defects", "materials")
            else -> listOf("kcp-overview", "quiz-practice")
        }.filter { it != procedureId }.take(3)
    }

    data class QuizQuestion(val question: String, val options: List<String>, val correct: Int, val category: String)

    fun adaptiveQuizCount(completedIds: Set<String>, weak: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = 5 + (completedIds.size / 10).coerceAtMost(5)
        return if (lastTotal > 0 && lastScore.toDouble() / lastTotal < 0.7) base + 2 else base
    }

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        val pool = listOf(
            QuizQuestion("Что означает режим T1 на KCP?", listOf("Полная скорость", "Ограниченная скорость", "Автомат", "Внешний"), 1, "interface"),
            QuizQuestion("Формула теплового вклада HI?", listOf("V×I×60/S", "V+I", "I/S", "V×S"), 0, "calc"),
            QuizQuestion("Для какой стали CE обычно выше?", listOf("S235", "S690QL", "Al 6061", "AISI 304"), 1, "materials"),
            QuizQuestion("Признак пористости?", listOf("Гладкий шов", "Пузырьки в шве", "Высокий валик", "Синий цвет"), 1, "defects"),
            QuizQuestion("Space Mouse на KCP служит для?", listOf("Ввода текста", "Ручного перемещения 6D", "Аварийного останова", "Смены режима"), 1, "interface"),
            QuizQuestion("Рекомендуемый подогрев при высоком CE?", listOf("Не нужен", "50–150°C+", "Всегда 300°C", "Только для Al"), 1, "calc"),
            QuizQuestion("Какой процесс обычно даёт высший КПД наплавки?", listOf("TIG", "SAW", "MMA", "MIG"), 1, "processes"),
            QuizQuestion("X11 на KUKA — это?", listOf("Пульт", "Интерфейс безопасности/внешних сигналов", "Кабель питания", "Оптика"), 1, "interface"),
            QuizQuestion("Рекомендуемый газ для MIG стали?", listOf("Чистый Ar", "Ar/CO2 80/20", "He", "N2"), 1, "processes"),
            QuizQuestion("Что такое t8/5?", listOf("Время охлаждения с 800 до 500 °C", "Время дуги", "Скорость проволоки", "Подогрев"), 0, "calc"),
            QuizQuestion("Для алюминия полярность обычно?", listOf("DC+", "DC-", "AC", "AC/DC"), 2, "materials")
        )
        return pool.shuffled().take(count.coerceIn(3, 10))
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) (score * 100 / total) else 0
        return "Сертификат обучения WeldGuide Pro\nПройдено процедур: ${completedIds.size}\nСерия: $streak дней\nПоследний квиз: $score/$total ($pct%)\nОбразовательный инструмент. Не заменяет официальную квалификацию."
    }
}