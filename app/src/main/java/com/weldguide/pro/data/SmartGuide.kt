package com.weldguide.pro.data

import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Maximally intelligent offline smart layer for WeldGuide Pro.
 * Educational only — not official KUKA documentation, WPS or safety substitute.
 */
object SmartGuide {

    data class WeldParams(
        val process: String,
        val currentA: String,
        val voltageV: String,
        val gas: String,
        val wireSpeed: String,
        val notes: String,
        val heatInputNote: String,
        val travelSpeedNote: String,
        val stickOutNote: String,
        val gasFlowNote: String,
        val polarityNote: String,
        val adjustmentHint: String,
        val pulseNote: String,
        val confidence: String
    )

    data class DiagnosisResult(
        val severity: String,
        val confidence: Int,
        val likelyCauses: List<String>,
        val checks: List<String>,
        val recommendedFix: String
    )

    data class QuizQuestion(
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val procedureId: String
    )

    // ─── Weld parameter calculator (empirical educational formulas) ───
    fun recommendWeldParams(
        material: String,
        process: String,
        thickness: Double,
        wireDia: Double,
        position: String,
        jointType: String
    ): WeldParams {
        val th = thickness.coerceIn(0.5, 25.0)
        val wd = wireDia.coerceIn(0.6, 2.4)
        val isAl = material.contains("alum", true)
        val isSS = material.contains("stain", true)
        val isFCAW = process.contains("FCAW", true)
        val isTIG = process.contains("TIG", true)
        val isMIG = !isTIG && !isFCAW

        // Base A/mm (refined empirical)
        val baseAperMm = when {
            isAl -> 50.0 + 35.0 * (wd - 1.0)
            isSS -> 28.0 + 55.0 * (wd - 0.8)
            else -> 36.0 + 38.0 * (wd - 0.8) // steel
        }
        var current = (baseAperMm * th).coerceIn(40.0, 400.0)

        // Position factors
        val posFactor = when (position.lowercase()) {
            "overhead" -> 0.75
            "vertical" -> 0.82
            "horizontal" -> 0.92
            else -> 1.0 // flat
        }
        current *= posFactor

        // Joint
        if (jointType.contains("fillet", true)) current *= 1.15

        // Multi-pass for thick
        val multiPass = th > 6.0
        val passes = if (multiPass) (th / 4.0).roundToInt().coerceAtLeast(2) else 1

        // Voltage (approx)
        val voltage = when {
            isTIG -> (10.0 + current * 0.03).coerceIn(10.0, 22.0)
            isAl && isMIG -> (14.0 + current * 0.04).coerceIn(16.0, 28.0)
            else -> (14.0 + current * 0.05).coerceIn(16.0, 36.0)
        }

        // Travel speed (mm/min) dynamic with position
        var travel = when {
            position == "overhead" -> 180.0 + current * 0.4
            position == "vertical" -> 220.0 + current * 0.5
            else -> 280.0 + current * 0.6
        }
        travel = travel.coerceIn(120.0, 800.0)

        // Heat input kJ/mm (efficiency ~0.8 MIG, 0.6 TIG, 0.75 FCAW)
        val eff = when {
            isTIG -> 0.6
            isFCAW -> 0.75
            else -> 0.8
        }
        val hi = (voltage * current * 60.0) / (travel * 1000.0) * eff

        // Wire feed speed approx (m/min)
        val wfs = if (isMIG || isFCAW) (current * 0.035 * (1.0 / wd)).coerceIn(2.0, 20.0) else 0.0

        // Gas
        val gas = when {
            isAl -> "100% Ar or Ar+He"
            isSS -> "Ar + 1-3% O2 or 2% CO2 (or tri-mix)"
            isFCAW -> "100% CO2 or 75/25 Ar/CO2"
            else -> "Ar + 8-18% CO2 (or 100% CO2 for short circuit)"
        }

        // Polarity
        val polarity = when {
            isTIG && isAl -> "AC"
            isTIG -> "DCEN"
            isMIG && isAl -> "DCEP (or AC pulse)"
            else -> "DCEP"
        }

        val stickOut = if (isMIG) "10-15 mm (short circuit) / 15-25 mm (spray)" else "N/A"
        val gasFlow = "12-20 l/min (adjust for draft)"

        val notes = buildString {
            append("Учебные ориентиры, не WPS. ")
            if (multiPass) append("Рекомендуется multi-pass (~$passes проходов). ")
            if (th > 10) append("Возможен предварительный подогрев. ")
        }

        return WeldParams(
            process = process.uppercase(),
            currentA = "${current.roundToInt()} A",
            voltageV = "${"%.1f".format(voltage)} V",
            gas = gas,
            wireSpeed = if (wfs > 0) "${"%.1f".format(wfs)} m/min" else "—",
            notes = notes.trim(),
            heatInputNote = "HI ≈ ${"%.2f".format(hi)} kJ/mm (eff $eff)",
            travelSpeedNote = "Travel ≈ ${travel.roundToInt()} mm/min",
            stickOutNote = "Stick-out: $stickOut",
            gasFlowNote = "Газ: $gasFlow",
            polarityNote = "Полярность: $polarity",
            adjustmentHint = suggestAdjustment(material, position, th, hi),
            pulseNote = if (isMIG && (isAl || th < 3)) "Pulse рекомендуется для тонких/алюминия" else "",
            confidence = when {
                th in 1.5..8.0 && position == "flat" -> "85%"
                else -> "70%"
            }
        )
    }

    private fun suggestAdjustment(material: String, position: String, th: Double, hi: Double): String {
        return when {
            hi > 1.5 -> "Снизьте ток или увеличьте скорость — высокий HI"
            position == "overhead" -> "Короткие швы, ниже ток, больше защиты"
            material.contains("alum") && th < 3 -> "Быстрее проходы, pulse, хорошая очистка"
            else -> "Подберите по валику и провару. Начните с нижней границы."
        }
    }

    // ─── Diagnosis (fuzzy + codes + defects) ───
    private val diagnosisDb = listOf(
        // Robot / KSS codes
        Triple("310|battery|mastering|master lost|battery low", DiagnosisResult(
            "Высокая", 90,
            listOf("Разряд батареи", "Потеря мастеринга", "Длительное отключение"),
            listOf("Проверьте батарею контроллера", "Выполните мастеринг осей", "Проверьте кабель X11"),
            "Зарядите/замените батарею, выполните полный мастеринг. Не продолжайте работу без мастеринга."
        )),
        Triple("1445|following|following error|lag", DiagnosisResult(
            "Высокая", 85,
            listOf("Превышение скорости/ускорения", "Механическое затормаживание", "Проблема датчика/привода"),
            listOf("Снизьте скорость", "Проверьте свободу движения оси", "Проверьте нагрузку на ось"),
            "Остановите программу, проверьте механику и параметры движения. Не игнорируйте following error."
        )),
        Triple("tcp|tool|tool center|tcp error|tool error", DiagnosisResult(
            "Средняя", 80,
            listOf("Неверный TCP", "Смещение инструмента", "Ошибка калибровки"),
            listOf("Проверьте TCP в точке", "Перекалибруйте инструмент", "Проверьте крепление горелки"),
            "Выполните проверку/калибровку TCP. Используйте точную калибровку."
        )),
        // Welding defects
        Triple("porosity|пористость|pores|gas", DiagnosisResult(
            "Средняя", 75,
            listOf("Загрязнённый металл", "Недостаток газа", "Влага", "Длинный stick-out"),
            listOf("Очистите кромки", "Проверьте расход газа", "Сократите stick-out", "Проверьте сквозняк"),
            "Очистите поверхность, увеличьте газ, проверьте сопло. Для алюминия — тщательная очистка."
        )),
        Triple("cold|cold crack|холодные трещины|hydrogen", DiagnosisResult(
            "Высокая", 70,
            listOf("Водород", "Высокие напряжения", "Недостаток подогрева"),
            listOf("Предварительный подогрев", "Низководородные материалы", "Контроль межпроходной температуры"),
            "Используйте низководородные процессы, подогрев, контролируйте охлаждение."
        )),
        Triple("undercut|подрез|недовар", DiagnosisResult(
            "Средняя", 65,
            listOf("Высокий ток", "Быстрая скорость", "Неправильный угол горелки"),
            listOf("Снизьте ток", "Уменьшите скорость", "Проверьте угол"),
            "Скорректируйте параметры и технику. Проверьте по шаблону."
        ))
    )

    fun diagnose(symptom: String): DiagnosisResult {
        val q = symptom.lowercase().trim()
        if (q.isBlank()) return DiagnosisResult("Неизвестно", 0, emptyList(), emptyList(), "Введите код или симптом")

        for ((pattern, result) in diagnosisDb) {
            if (pattern.split("|").any { q.contains(it.trim()) }) {
                return result.copy(confidence = min(95, result.confidence + 5))
            }
        }
        // Fuzzy fallback
        return DiagnosisResult(
            "Низкая",
            40,
            listOf("Нестандартный симптом"),
            listOf("Проверьте логи контроллера", "Остановите и проверьте зону", "Свяжитесь с документацией"),
            "Уточните описание или используйте официальную диагностику KUKA. Учебный слой."
        )
    }

    // ─── Search (ranked) ───
    fun search(query: String): List<Procedure> {
        if (query.isBlank()) return emptyList()
        val q = query.lowercase()
        return allProcedures.mapNotNull { proc ->
            var score = 0
            if (proc.title.lowercase().contains(q)) score += 10
            if (proc.subtitle.lowercase().contains(q)) score += 5
            if (proc.id.lowercase().contains(q)) score += 3
            proc.steps.forEach { step ->
                if (step.title.lowercase().contains(q)) score += 4
                if (step.text.lowercase().contains(q)) score += 2
                step.checks.forEach { if (it.lowercase().contains(q)) score += 2 }
                step.legend.forEach { if (it.title.lowercase().contains(q) || it.desc.lowercase().contains(q)) score += 1 }
            }
            if (score > 0) proc to score else null
        }.sortedByDescending { it.second }.map { it.first }
    }

    // ─── Related ───
    fun related(procedureId: String): List<String> {
        val proc = allProcedures.find { it.id == procedureId } ?: return emptyList()
        return allProcedures
            .filter { it.id != procedureId && (it.category == proc.category || it.title.contains(proc.title.take(5), true)) }
            .take(4)
            .map { it.id }
    }

    // ─── SM-2 ───
    fun updateSm2(currentEase: Double, quality: Int): Pair<Double, Int> {
        // quality 0-5 (5=perfect)
        val q = quality.coerceIn(0, 5)
        var ease = currentEase
        if (q < 3) {
            ease = max(1.3, ease - 0.2)
        } else {
            ease = min(2.8, ease + 0.1 * (q - 3))
        }
        val interval = when {
            q < 3 -> 1
            else -> max(1, (ease * (q + 1)).roundToInt())
        }
        return ease to interval
    }

    // ─── Next best action (SM-2 + weak + quiz) ───
    fun nextBestAction(
        completedIds: Set<String>,
        weakCategories: Set<String>,
        lastReviewed: Map<String, Long>,
        streak: Int,
        easeFactors: Map<String, Double>,
        quizHistory: List<Pair<Int, Int>>
    ): String {
        val today = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
        val due = allProcedures.filter { proc ->
            val last = lastReviewed[proc.id] ?: 0L
            val ease = easeFactors[proc.id] ?: 2.5
            val daysSince = today - last
            daysSince >= (ease * 2).toLong().coerceAtLeast(1)
        }

        val weakProcs = allProcedures.filter { it.category in weakCategories && it.id !in completedIds }
        val incomplete = allProcedures.filter { it.id !in completedIds }

        val candidate = when {
            due.isNotEmpty() -> due.minByOrNull { lastReviewed[it.id] ?: 0L }
            weakProcs.isNotEmpty() -> weakProcs.first()
            incomplete.isNotEmpty() -> incomplete.first()
            else -> null
        }

        val recentQuiz = quizHistory.takeLast(3)
        val lowQuiz = recentQuiz.any { (s, t) -> t > 0 && s.toDouble() / t < 0.7 }

        return when {
            candidate != null && lowQuiz -> "Повторите «${candidate.title}» (слабый квиз + интервал)"
            candidate != null -> "Следующая: «${candidate.title}»"
            streak >= 3 -> "Отличная серия $streak дней! Повторите случайную процедуру."
            else -> "Начните с обзора пульта KCP или квиза."
        }
    }

    // ─── Daily tip ───
    fun dailyTip(streak: Int, weakCategories: Set<String>): String {
        val tips = listOf(
            "Всегда проверяйте зону перед движением. Enabling в центре в T1/T2.",
            "TCP и мастеринг — основа точности. Проверяйте после столкновений.",
            "Для толщины >6 мм рассматривайте multi-pass и подогрев.",
            "Following error — не игнорируйте. Снизьте скорость и проверьте механику.",
            "Пористость часто из-за газа или загрязнения. Очистка + правильный расход.",
            if (streak > 5) "Серия $streak дней — отлично! Закрепите квизом." else "Ежедневная практика лучше длинных перерывов."
        )
        val idx = (streak + weakCategories.size) % tips.size
        return tips[idx]
    }

    // ─── Quiz ───
    fun adaptiveQuizCount(completedIds: Set<String>, weak: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = when {
            completedIds.size < 3 -> 5
            completedIds.size < 8 -> 8
            else -> 10
        }
        val ratio = if (lastTotal > 0) lastScore.toDouble() / lastTotal else 1.0
        return when {
            ratio < 0.6 || weak.isNotEmpty() -> base + 2
            else -> base
        }.coerceIn(5, 15)
    }

    fun generateQuizQuestions(
        completedIds: Set<String>,
        count: Int,
        weakCategories: Set<String>
    ): List<QuizQuestion> {
        val candidates = allProcedures.filter { it.id in completedIds || it.category in weakCategories }
        if (candidates.isEmpty()) return emptyList()

        val questions = mutableListOf<QuizQuestion>()
        val used = mutableSetOf<String>()

        candidates.shuffled().forEach { proc ->
            if (questions.size >= count) return@forEach
            proc.steps.forEach { step ->
                if (questions.size >= count) return@forEach
                // From checks
                step.checks.forEach { check ->
                    if (questions.size >= count || check in used) return@forEach
                    val wrong = allProcedures.flatMap { it.steps.flatMap { s -> s.checks } }
                        .filter { it != check }.shuffled().take(3)
                    if (wrong.size >= 3) {
                        val options = (listOf(check) + wrong).shuffled()
                        questions += QuizQuestion(
                            "Какое утверждение верно для «${proc.title}»?",
                            options,
                            options.indexOf(check),
                            proc.id
                        )
                        used += check
                    }
                }
                // From legend
                step.legend.forEach { item ->
                    if (questions.size >= count || item.title in used) return@forEach
                    val wrong = allProcedures.flatMap { it.steps.flatMap { s -> s.legend.map { l -> l.title } } }
                        .filter { it != item.title }.shuffled().take(3)
                    if (wrong.size >= 3) {
                        val options = (listOf(item.title) + wrong).shuffled()
                        questions += QuizQuestion(
                            "Что означает «${item.num}» в «${proc.title}»?",
                            options,
                            options.indexOf(item.title),
                            proc.id
                        )
                        used += item.title
                    }
                }
            }
        }
        return questions.take(count)
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) (score * 100 / total) else 0
        return "Учебный сертификат WeldGuide Pro\n" +
                "Пройдено процедур: ${completedIds.size}\n" +
                "Серия: $streak дней\n" +
                "Квиз: $score/$total ($pct%)\n" +
                "Не заменяет официальное обучение KUKA."
    }
}
