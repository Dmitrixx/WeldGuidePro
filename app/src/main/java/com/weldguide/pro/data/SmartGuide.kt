package com.weldguide.pro.data

import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Maximally intelligent offline smart layer for WeldGuide Pro v1.37.0.
 * Educational only — not official KUKA documentation, WPS or safety substitute.
 * Continuously improved autonomously.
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
        val confidence: String,
        val preheatNote: String = "",
        val multiPassNote: String = ""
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

    // ─── Enhanced Weld parameter calculator ───
    fun recommendWeldParams(
        material: String,
        process: String,
        thickness: Double,
        wireDia: Double,
        position: String,
        jointType: String
    ): WeldParams {
        val th = thickness.coerceIn(0.5, 30.0)
        val wd = wireDia.coerceIn(0.6, 2.4)
        val mat = material.lowercase()
        val isAl = mat.contains("alum") || mat.contains("алюм")
        val isSS = mat.contains("stain") || mat.contains("нерж")
        val isFCAW = process.contains("FCAW", true)
        val isTIG = process.contains("TIG", true)
        val isMIG = !isTIG && !isFCAW

        // Refined base A/mm
        val baseAperMm = when {
            isAl -> 45.0 + 40.0 * (wd - 1.0)
            isSS -> 25.0 + 60.0 * (wd - 0.8)
            else -> 32.0 + 42.0 * (wd - 0.8) // mild steel
        }
        var current = (baseAperMm * th).coerceIn(35.0, 450.0)

        // Position factors (more precise)
        val posFactor = when (position.lowercase()) {
            "overhead", "потолок" -> 0.70
            "vertical", "вертикаль" -> 0.78
            "horizontal", "горизонт" -> 0.90
            else -> 1.0 // flat / downhand
        }
        current *= posFactor

        // Joint type
        if (jointType.contains("fillet", true) || jointType.contains("угловой", true)) current *= 1.18
        if (jointType.contains("butt", true) && th > 4) current *= 0.95

        // Multi-pass logic
        val multiPass = th > 5.0
        val passes = if (multiPass) max(2, (th / 3.5).roundToInt()) else 1
        if (multiPass) current *= 0.92 // slightly lower per pass

        // Voltage
        val voltage = when {
            isTIG -> (9.5 + current * 0.032).coerceIn(9.0, 24.0)
            isAl && isMIG -> (13.5 + current * 0.038).coerceIn(15.0, 30.0)
            isFCAW -> (16.0 + current * 0.048).coerceIn(18.0, 38.0)
            else -> (13.0 + current * 0.052).coerceIn(15.0, 38.0)
        }

        // Travel speed
        var travel = when (position.lowercase()) {
            "overhead", "потолок" -> 150.0 + current * 0.35
            "vertical", "вертикаль" -> 190.0 + current * 0.45
            else -> 260.0 + current * 0.55
        }
        travel = travel.coerceIn(100.0, 900.0)

        // Heat input
        val eff = when {
            isTIG -> 0.55
            isFCAW -> 0.72
            else -> 0.78
        }
        val hi = (voltage * current * 60.0) / (travel * 1000.0) * eff

        // WFS
        val wfs = if (isMIG || isFCAW) (current * 0.032 / wd).coerceIn(1.8, 22.0) else 0.0

        // Gas
        val gas = when {
            isAl -> "100% Ar or Ar+He (pulse preferred)"
            isSS -> "Ar + 1-3% O2 / 2% CO2 or tri-mix"
            isFCAW -> "100% CO2 or 75/25 Ar/CO2"
            else -> "Ar + 5-20% CO2 (or 100% CO2 short-circuit)"
        }

        val polarity = when {
            isTIG && isAl -> "AC"
            isTIG -> "DCEN"
            isMIG && isAl -> "DCEP / AC pulse"
            else -> "DCEP"
        }

        val stickOut = if (isMIG) "8-12 mm (short) / 12-20 mm (spray/pulse)" else "N/A"
        val gasFlow = "10-22 l/min (increase in draft)"

        val preheat = if (th > 12 || (isSS && th > 8)) "Рекомендуется подогрев 100-150°C" else ""

        val notes = buildString {
            append("Учебные ориентиры (не WPS). ")
            if (multiPass) append("Multi-pass ~$passes проходов. ")
            if (hi > 2.0) append("Контролируйте HI для предотвращения деформации. ")
        }

        return WeldParams(
            process = process.uppercase(),
            currentA = "${current.roundToInt()} A",
            voltageV = "%.1f V".format(voltage),
            gas = gas,
            wireSpeed = if (wfs > 0) "%.1f m/min".format(wfs) else "—",
            notes = notes.trim(),
            heatInputNote = "HI ≈ %.2f kJ/mm (eff %.2f)".format(hi, eff),
            travelSpeedNote = "Travel ≈ ${travel.roundToInt()} mm/min",
            stickOutNote = "Stick-out: $stickOut",
            gasFlowNote = "Газ: $gasFlow",
            polarityNote = "Полярность: $polarity",
            adjustmentHint = suggestAdjustment(mat, position, th, hi, isAl),
            pulseNote = if (isMIG && (isAl || th < 2.5)) "Pulse strongly recommended" else "",
            confidence = when {
                th in 1.0..10.0 && position.lowercase() in listOf("flat", "горизонт") -> "88%"
                th in 0.8..15.0 -> "75%"
                else -> "62%"
            },
            preheatNote = preheat,
            multiPassNote = if (multiPass) "Multi-pass: $passes" else "Single pass"
        )
    }

    private fun suggestAdjustment(material: String, position: String, th: Double, hi: Double, isAl: Boolean): String {
        return when {
            hi > 1.8 -> "Снизьте ток / увеличьте travel — высокий HI риск деформации"
            position.contains("overhead", true) || position.contains("потолок", true) -> "Короткие швы, низкий ток, хорошая защита газа"
            isAl && th < 3 -> "Pulse, быстрая скорость, тщательная очистка оксида"
            th > 15 -> "Multi-pass + interpass temp control + preheat"
            else -> "Подберите по внешнему виду валика и проплаву. Начните с нижней границы диапазона."
        }
    }

    // ─── Expanded Diagnosis ───
    private val diagnosisDb = listOf(
        // KSS / Robot
        Triple("310|battery|mastering|master lost|battery low|батарей", DiagnosisResult(
            "Высокая", 92,
            listOf("Разряд батареи", "Потеря мастеринга", "Длительное отключение питания"),
            listOf("Проверьте батарею контроллера", "Выполните полный мастеринг", "Проверьте X11 / кабели"),
            "Замените/зарядите батарею, выполните мастеринг всех осей. Работа без мастеринга опасна."
        )),
        Triple("1445|following|following error|lag|ошибка слежения", DiagnosisResult(
            "Высокая", 88,
            listOf("Превышение скорости/ускорения", "Механическое сопротивление", "Проблема энкодера/привода"),
            listOf("Снизьте override и скорость", "Проверьте свободу оси", "Проверьте нагрузку и смазку"),
            "Остановите, проверьте механику. Не игнорируйте following error."
        )),
        Triple("tcp|tool|tool center|tcp error|калибровка инструмента", DiagnosisResult(
            "Средняя", 82,
            listOf("Неверный TCP", "Смещение горелки", "Ошибка калибровки"),
            listOf("Проверьте TCP в нескольких точках", "Перекалибруйте", "Проверьте крепление"),
            "Выполните точную калибровку TCP. Используйте 4-point или XYZ."
        )),
        Triple("1100|safety|emergency|e-stop|авария", DiagnosisResult(
            "Критическая", 95,
            listOf("Нажата E-STOP", "Цепь безопасности разомкнута", "Ошибка X11"),
            listOf("Проверьте E-STOP", "Проверьте ограждения и двери", "Сбросьте цепь безопасности"),
            "Не сбрасывайте без устранения причины. Проверьте всю цепь безопасности."
        )),
        // Welding defects
        Triple("porosity|пористость|pores|gas holes|поры", DiagnosisResult(
            "Средняя", 78,
            listOf("Загрязнение", "Недостаток/турбулентность газа", "Влага", "Длинный stick-out"),
            listOf("Очистите кромки", "Проверьте расход и сопло", "Сократите stick-out", "Защитите от сквозняка"),
            "Очистка + правильный газ + короткая дуга. Для Al — особенно важно."
        )),
        Triple("cold crack|cold cracks|холодные трещины|hydrogen|водород", DiagnosisResult(
            "Высокая", 75,
            listOf("Водород", "Высокие остаточные напряжения", "Недостаточный подогрев"),
            listOf("Подогрев", "Низководородные материалы", "Контроль interpass temp"),
            "Низководородный процесс, подогрев, медленное охлаждение."
        )),
        Triple("undercut|подрез|недовар|underfill", DiagnosisResult(
            "Средняя", 70,
            listOf("Высокий ток", "Быстрая скорость", "Неправильный угол"),
            listOf("Снизьте ток", "Уменьшите скорость", "Корректируйте угол горелки"),
            "Скорректируйте параметры и технику. Проверьте по шаблону."
        )),
        Triple("spatter|брызги|разбрызгивание", DiagnosisResult(
            "Низкая", 65,
            listOf("Неправильный stick-out", "Высокое напряжение", "Загрязнение"),
            listOf("Оптимизируйте stick-out", "Снизьте V", "Очистите"),
            "Правильный stick-out и параметры минимизируют брызги."
        )),
        Triple("incomplete fusion|непровар|lack of fusion", DiagnosisResult(
            "Высокая", 72,
            listOf("Низкий ток", "Высокая скорость", "Неправильный угол"),
            listOf("Увеличьте ток", "Снизьте скорость", "Правильный угол и дуга"),
            "Обеспечьте достаточный провар. Проверьте корень."
        ))
    )

    fun diagnose(symptom: String): DiagnosisResult {
        val q = symptom.lowercase().trim()
        if (q.isBlank()) return DiagnosisResult("Неизвестно", 0, emptyList(), emptyList(), "Введите код ошибки или симптом")

        for ((pattern, result) in diagnosisDb) {
            if (pattern.split("|").any { keyword -> q.contains(keyword.trim()) }) {
                return result.copy(confidence = min(98, result.confidence + 3))
            }
        }
        // Simple fuzzy: partial matches
        val partial = diagnosisDb.firstOrNull { (pat, _) ->
            pat.split("|").any { kw -> kw.length > 3 && q.contains(kw.take(4)) }
        }
        if (partial != null) return partial.second.copy(confidence = 50, severity = "Низкая")

        return DiagnosisResult(
            "Низкая",
            35,
            listOf("Нестандартный или редкий симптом"),
            listOf("Проверьте логи KSS", "Остановите и осмотрите зону", "Сверьтесь с документацией"),
            "Уточните код/описание. Учебный слой — используйте официальную диагностику KUKA."
        )
    }

    // ─── Search (improved ranking) ───
    fun search(query: String): List<Procedure> {
        if (query.isBlank()) return emptyList()
        val q = query.lowercase()
        return allProcedures.mapNotNull { proc ->
            var score = 0
            if (proc.title.lowercase().contains(q)) score += 12
            if (proc.subtitle.lowercase().contains(q)) score += 6
            if (proc.id.lowercase().contains(q)) score += 4
            if (proc.category.lowercase().contains(q)) score += 5
            proc.steps.forEach { step ->
                if (step.title.lowercase().contains(q)) score += 5
                if (step.text.lowercase().contains(q)) score += 3
                step.checks.forEach { if (it.lowercase().contains(q)) score += 3 }
                step.legend.forEach { 
                    if (it.title.lowercase().contains(q) || it.desc.lowercase().contains(q)) score += 2 
                }
            }
            if (score > 0) proc to score else null
        }.sortedByDescending { it.second }.map { it.first }
    }

    // ─── Related ───
    fun related(procedureId: String): List<String> {
        val proc = allProcedures.find { it.id == procedureId } ?: return emptyList()
        return allProcedures
            .filter { it.id != procedureId && (it.category == proc.category || it.title.contains(proc.title.take(6), true)) }
            .take(5)
            .map { it.id }
    }

    // ─── SM-2 (slightly refined) ───
    fun updateSm2(currentEase: Double, quality: Int): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        var ease = currentEase
        if (q < 3) {
            ease = max(1.3, ease - 0.25)
        } else {
            ease = min(2.8, ease + 0.08 * (q - 2.5))
        }
        val interval = when {
            q < 3 -> 1
            else -> max(1, (ease * (q + 0.5)).roundToInt())
        }
        return ease to interval
    }

    // ─── Next best action ───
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
            daysSince >= (ease * 1.8).toLong().coerceAtLeast(1)
        }

        val weakProcs = allProcedures.filter { it.category in weakCategories && it.id !in completedIds }
        val incomplete = allProcedures.filter { it.id !in completedIds }

        val candidate = when {
            due.isNotEmpty() -> due.minByOrNull { lastReviewed[it.id] ?: 0L }
            weakProcs.isNotEmpty() -> weakProcs.first()
            incomplete.isNotEmpty() -> incomplete.first()
            else -> null
        }

        val recentQuiz = quizHistory.takeLast(5)
        val lowQuiz = recentQuiz.any { (s, t) -> t > 0 && s.toDouble() / t < 0.65 }

        return when {
            candidate != null && lowQuiz -> "Повторите «${candidate.title}» (интервал + слабый квиз)"
            candidate != null -> "Следующая: «${candidate.title}»"
            streak >= 5 -> "Серия $streak дней! Отлично. Сделайте квиз или повторите случайную."
            else -> "Начните с обзора KCP, режимов или квиза."
        }
    }

    // ─── Daily tip (expanded) ───
    fun dailyTip(streak: Int, weakCategories: Set<String>): String {
        val tips = listOf(
            "Всегда проверяйте зону и enabling в центре перед любым движением в T1/T2.",
            "TCP и мастеринг — основа точности. Проверяйте после любых столкновений.",
            "Для толщины >5-6 мм — multi-pass и контроль межпроходной температуры.",
            "Following error (1445) — снизьте скорость, проверьте механику. Не игнорируйте.",
            "Пористость: газ, очистка, stick-out, защита от сквозняка.",
            "Перед AUT: программа отработана в T1, зона свободна, ограждения закрыты.",
            if (streak > 7) "Серия $streak дней — закрепите знания квизом!" else "Ежедневная короткая практика эффективнее редких длинных сессий."
        )
        val idx = (streak + weakCategories.size * 2) % tips.size
        return tips[idx]
    }

    // ─── Quiz helpers (unchanged logic, minor) ───
    fun adaptiveQuizCount(completedIds: Set<String>, weak: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = when {
            completedIds.size < 3 -> 5
            completedIds.size < 8 -> 8
            else -> 10
        }
        val ratio = if (lastTotal > 0) lastScore.toDouble() / lastTotal else 1.0
        return when {
            ratio < 0.55 || weak.isNotEmpty() -> base + 3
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
        return "Учебный сертификат WeldGuide Pro v1.37\n" +
                "Пройдено процедур: ${completedIds.size}\n" +
                "Серия: $streak дней\n" +
                "Квиз: $score/$total ($pct%)\n" +
                "Не заменяет официальное обучение KUKA."
    }

    // New: predict possible issues from params
    fun predictIssues(params: WeldParams): List<String> {
        val issues = mutableListOf<String>()
        val hiStr = params.heatInputNote.substringAfter("≈").trim().substringBefore(" ")
        val hiVal = hiStr.toDoubleOrNull() ?: 0.0
        if (hiVal > 1.5) {
            issues += "Высокий HI — риск деформации и крупных зёрен"
        }
        if (params.notes.contains("Multi-pass")) issues += "Следите за межпроходной температурой"
        if (params.pulseNote.isNotEmpty()) issues += "Используйте pulse для лучшего контроля"
        if (params.preheatNote.isNotEmpty()) issues += params.preheatNote
        return issues.ifEmpty { listOf("Параметры в учебном диапазоне. Контролируйте валик.") }
    }
}
