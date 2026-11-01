package com.weldguide.pro.data

import kotlin.math.max
import kotlin.math.roundToInt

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

object SmartGuide {
    fun updateSm2(currentEase: Double, quality: Int): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        val newEase = max(1.3, currentEase + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)))
        val interval = if (q < 3) 1 else (1 * newEase).roundToInt().coerceAtLeast(1)
        return newEase to interval
    }

    private val relatedMap = mapOf(
        "kcp-overview" to listOf("mode-switch", "hmi-keys", "keypad-numpad"),
        "mode-switch" to listOf("kcp-overview", "hmi-keys"),
        "keypad-numpad" to listOf("kcp-overview", "hmi-keys"),
        "hmi-keys" to listOf("kcp-overview", "mode-switch")
    )

    fun related(procedureId: String): List<String> =
        relatedMap[procedureId] ?: allProcedures
            .filter { it.category == allProcedures.find { p -> p.id == procedureId }?.category && it.id != procedureId }
            .take(3).map { it.id }

    private val synonyms = mapOf(
        "black screen" to listOf("чёрный экран", "нет изображения", "black"),
        "wire stick" to listOf("прилипание", "wire stick"),
        "arc blow" to listOf("магнитное дутьё", "arc blow"),
        "porosity" to listOf("пористость", "porosity"),
        "tcp" to listOf("tcp", "tool center point"),
        "e-stop" to listOf("e-stop", "аварийный")
    )

    fun search(query: String): List<Procedure> {
        if (query.isBlank()) return emptyList()
        val q = query.lowercase().trim()
        val expanded = synonyms.entries.flatMap { (k, v) -> if (q.contains(k) || v.any { it in q }) listOf(k) + v else emptyList() } + listOf(q)
        return allProcedures.filter { proc ->
            val text = (proc.title + " " + proc.subtitle + " " + proc.category + " " + proc.steps.joinToString(" ") { it.title + " " + it.text }).lowercase()
            expanded.any { term -> text.contains(term) }
        }.sortedByDescending { if (it.title.lowercase().contains(q)) 3 else if (it.subtitle.lowercase().contains(q)) 2 else 0 }
    }

    fun nextBestAction(completedIds: Set<String>, weakCategories: Set<String>, lastReviewed: Map<String, Long>, streak: Int, easeFactors: Map<String, Double>, quizHistory: List<Pair<Int, Int>>): String {
        val today = java.time.LocalDate.now().toEpochDay()
        val candidates = allProcedures.filter { it.id !in completedIds || (easeFactors[it.id] ?: 2.5) < 2.0 }
        val pick = candidates.filter { it.category in weakCategories }.firstOrNull()
            ?: candidates.filter { (lastReviewed[it.id] ?: 0L) < today - 3 }.firstOrNull()
            ?: candidates.minByOrNull { lastReviewed[it.id] ?: 0L }
            ?: allProcedures.firstOrNull()
        val hint = if (streak >= 7) "Отличная серия $streak дней! " else ""
        return if (pick != null) "${hint}Рекомендую: «${pick.title}» (${pick.category})" else "Начни с обзора пульта KCP"
    }

    private val tips = listOf(
        "В T1 enabling всегда в центральном положении.",
        "Перед AUT проверь программу в T1.",
        "TCP проверяй после смены горелки.",
        "Для алюминия — push-техника и чистый газ.",
        "Оцинковка: риск пористости и токсичных паров.",
        "Heat input по EN 1011: кДж/мм = (U×I×60)/(1000×скорость).",
        "Тонкий металл: снижай ток, используй pulse."
    )

    fun dailyTip(streak: Int, weakCategories: Set<String>): String {
        val base = tips[(streak + weakCategories.hashCode()).absoluteValue % tips.size]
        return if (weakCategories.isNotEmpty()) "$base (фокус: ${weakCategories.joinToString()})" else base
    }

    fun recommendWeldParams(material: String, process: String, thickness: Double, wireDia: Double, position: String, jointType: String): WeldParams {
        val mat = material.lowercase()
        val proc = process.uppercase()
        val thickCorr = if (thickness < 1.5) 0.75 else if (thickness > 10.0) 1.15 else 1.0
        val posCorr = when (position.lowercase()) { "overhead" -> 0.8; "vertical" -> 0.85; "horizontal" -> 0.95; else -> 1.0 }
        val jointCorr = if (jointType.lowercase() == "fillet") 1.1 else 1.0
        val ampPerMm = when {
            mat.contains("al") || mat.contains("алюм") -> 38.0
            mat.contains("stainless") || mat.contains("нерж") -> 32.0
            mat.contains("hsla") || mat.contains("hs") -> 36.0
            mat.contains("galvan") || mat.contains("цинк") -> 34.0
            else -> 35.0
        }
        val baseAmp = (thickness * ampPerMm * thickCorr * posCorr * jointCorr).roundToInt()
        val ampMin = (baseAmp * 0.85).roundToInt()
        val ampMax = (baseAmp * 1.15).roundToInt()
        val voltBase = when (proc) { "TIG" -> 12.0 + thickness * 0.8; "FCAW" -> 18.0 + thickness * 1.2; else -> 16.0 + thickness * 1.5 }
        val volt = "%.1f–%.1f".format(voltBase * 0.9, voltBase * 1.1)
        val gas = when {
            mat.contains("al") -> "Ar / Ar-He"
            mat.contains("stainless") -> "Ar-CO2 98/2"
            proc == "FCAW" -> "CO2 или Ar-CO2"
            else -> "Ar-CO2 82/18"
        }
        val wfs = if (wireDia <= 0.8) "4–7 м/мин" else if (wireDia <= 1.2) "6–12 м/мин" else "8–15 м/мин"
        val issues = mutableListOf<String>()
        if (thickness < 1.5 && baseAmp > 90) issues += "риск прожога"
        if (thickness > 12) issues += "multi-pass рекомендуется"
        if (mat.contains("galvan") || mat.contains("цинк")) issues += "риск пористости/токсичных паров"
        val hi = (voltBase * baseAmp * 60) / (1000 * 400)
        val confidence = if (thickness in 1.5..8.0 && !mat.contains("galvan")) "88%" else "75%"
        return WeldParams(
            process = "$proc ($material, $position, $jointType)",
            currentA = "$ampMin–$ampMax A",
            voltageV = "$volt V",
            gas = gas,
            wireSpeed = wfs,
            notes = "Ориентир для обучения. Не WPS. " + issues.joinToString(". "),
            heatInputNote = "HI ≈ %.1f кДж/мм".format(hi),
            travelSpeedNote = "30–50 см/мин",
            stickOutNote = "10–15 мм",
            gasFlowNote = "10–18 л/мин",
            polarityNote = if (proc == "TIG") "DCEN" else "DCEP",
            adjustmentHint = "Начни с середины диапазона",
            pulseNote = if (thickness < 3.0 || mat.contains("al")) "Рекомендуется pulse" else "Постоянный или pulse",
            confidence = confidence
        )
    }

    fun diagnose(symptom: String): DiagnosisResult {
        val s = symptom.lowercase().trim()
        if (s.isBlank()) return DiagnosisResult("low", 30, listOf("Не указан симптом"), listOf("Опиши проблему"), "Введи код или симптом.")
        return when {
            "310" in s || "drives" in s -> DiagnosisResult("high", 85, listOf("Drives OFF", "Safety circuit"), listOf("Drives ON", "E-STOP", "Enabling"), "Включи Drives, сбрось ошибки.")
            "e-stop" in s || "аварийн" in s -> DiagnosisResult("high", 90, listOf("E-STOP"), listOf("Отпусти грибок", "Reset"), "Отпусти E-STOP и сбрось.")
            "tcp" in s -> DiagnosisResult("medium", 80, listOf("Неправильный TCP"), listOf("Tool number", "Калибровка"), "Выполни TCP check.")
            "black" in s || "чёрный" in s -> DiagnosisResult("high", 82, listOf("Питание", "Кабель"), listOf("Питание", "Кабель KCP"), "Проверь питание и кабели.")
            "porosity" in s || "порист" in s -> DiagnosisResult("medium", 88, listOf("Газ", "Загрязнение"), listOf("Очисти металл", "Расход газа"), "Очисти и проверь газ.")
            "burn" in s || "прожог" in s -> DiagnosisResult("high", 90, listOf("Тонкий металл", "Высокий HI"), listOf("Ток", "Pulse"), "Снизь ток, используй pulse.")
            "arc blow" in s || "дутьё" in s -> DiagnosisResult("medium", 83, listOf("Магнитное поле"), listOf("Положение массы"), "Смени положение массы.")
            "wire stick" in s || "прилип" in s -> DiagnosisResult("medium", 82, listOf("Stick-out", "Напряжение"), listOf("Stick-out", "Наконечник"), "Увеличь stick-out.")
            else -> DiagnosisResult("medium", 55, listOf("Общая неисправность"), listOf("Параметры", "Газ"), "Уточни симптом.")
        }
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weakCategories: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = if (completedIds.size < 3) 5 else if (completedIds.size < 8) 8 else 10
        val weakBoost = if (weakCategories.isNotEmpty()) 2 else 0
        val scoreRatio = if (lastTotal > 0) lastScore.toDouble() / lastTotal else 1.0
        val scoreAdj = if (scoreRatio < 0.6) 2 else if (scoreRatio > 0.9) -1 else 0
        return (base + weakBoost + scoreAdj).coerceIn(5, 15)
    }

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        val pool = allProcedures.filter { it.id in completedIds || it.category in weakCategories }
        if (pool.isEmpty()) return emptyList()
        val questions = mutableListOf<QuizQuestion>()
        val shuffled = pool.shuffled()
        var idx = 0
        while (questions.size < count && idx < shuffled.size * 3) {
            val proc = shuffled[idx % shuffled.size]
            val step = proc.steps.randomOrNull() ?: continue
            val correct = step.checks.randomOrNull() ?: step.title
            val wrongs = allProcedures.flatMap { it.steps.flatMap { s -> s.checks } }.filter { it != correct }.shuffled().take(3)
            if (wrongs.size < 3) { idx++; continue }
            val options = (wrongs + correct).shuffled()
            questions += QuizQuestion(
                question = "В процедуре «${proc.title}»: что важно из «${step.title}»?",
                options = options,
                correctIndex = options.indexOf(correct),
                procedureId = proc.id
            )
            idx++
        }
        return questions.distinctBy { it.question }.take(count)
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) score * 100 / total else 0
        val level = when {
            pct >= 90 && completedIds.size >= 10 && streak >= 5 -> "Эксперт (учебный)"
            pct >= 75 && completedIds.size >= 5 -> "Продвинутый"
            pct >= 50 -> "Базовый"
            else -> "Начинающий"
        }
        return "Учебный сертификат WeldGuide Pro\nУровень: $level\nПройдено: ${completedIds.size}\nСерия: $streak дней\nКвиз: $score/$total ($pct%)\n\nНе заменяет официальное обучение KUKA."
    }
}
