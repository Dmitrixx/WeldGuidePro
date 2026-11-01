package com.weldguide.pro.data

import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.abs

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
    val multiPassNote: String = "",
    val optimizationTips: String = ""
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
        "hmi-keys" to listOf("kcp-overview", "mode-switch"),
        "welding-basics" to listOf("mig-params", "tig-params"),
        "defects" to listOf("diagnostics", "gas-flow")
    )

    fun related(procedureId: String): List<String> =
        relatedMap[procedureId] ?: allProcedures
            .filter { it.category == allProcedures.find { p -> p.id == procedureId }?.category && it.id != procedureId }
            .take(3).map { it.id }

    private val synonyms = mapOf(
        "black screen" to listOf("чёрный экран", "нет изображения", "black"),
        "wire stick" to listOf("прилипание", "wire stick", "stick"),
        "arc blow" to listOf("магнитное дутьё", "arc blow"),
        "porosity" to listOf("пористость", "porosity", "pores"),
        "tcp" to listOf("tcp", "tool center point", "тсп"),
        "e-stop" to listOf("e-stop", "аварийный", "грибок"),
        "undercut" to listOf("подрез", "undercut"),
        "crack" to listOf("трещина", "crack", "cold crack", "hot crack"),
        "spatter" to listOf("брызги", "spatter"),
        "incomplete" to listOf("непровар", "incomplete fusion", "lack of fusion")
    )

    fun search(query: String): List<Procedure> {
        if (query.isBlank()) return emptyList()
        val q = query.lowercase().trim()
        val expanded = synonyms.entries.flatMap { (k, v) -> if (q.contains(k) || v.any { it in q }) listOf(k) + v else emptyList() } + listOf(q)
        return allProcedures.filter { proc ->
            val text = (proc.title + " " + proc.subtitle + " " + proc.category + " " + proc.steps.joinToString(" ") { it.title + " " + it.text + " " + it.checks.joinToString(" ") }).lowercase()
            expanded.any { term -> text.contains(term) }
        }.sortedByDescending { if (it.title.lowercase().contains(q)) 3 else if (it.subtitle.lowercase().contains(q)) 2 else 0 }
    }

    fun nextBestAction(completedIds: Set<String>, weakCategories: Set<String>, lastReviewed: Map<String, Long>, streak: Int, easeFactors: Map<String, Double>, quizHistory: List<Pair<Int, Int>>): String {
        val today = java.time.LocalDate.now().toEpochDay()
        val recentQuizAvg = if (quizHistory.isNotEmpty()) quizHistory.takeLast(3).map { it.first.toDouble() / it.second.coerceAtLeast(1) }.average() else 1.0
        val candidates = allProcedures.filter { it.id !in completedIds || (easeFactors[it.id] ?: 2.5) < 2.0 }
        val pick = candidates.filter { it.category in weakCategories }.firstOrNull()
            ?: candidates.filter { (lastReviewed[it.id] ?: 0L) < today - (if (recentQuizAvg < 0.7) 1 else 3) }.firstOrNull()
            ?: candidates.minByOrNull { lastReviewed[it.id] ?: 0L }
            ?: allProcedures.firstOrNull()
        val hint = when {
            streak >= 14 -> "Выдающаяся серия $streak дней! "
            streak >= 7 -> "Отличная серия $streak дней! "
            recentQuizAvg < 0.6 -> "Рекомендую повторить слабые темы. "
            else -> ""
        }
        return if (pick != null) "${hint}Рекомендую: «${pick.title}» (${pick.category})" else "Начни с обзора пульта KCP"
    }

    private val tips = listOf(
        "В T1 enabling всегда в центральном положении.",
        "Перед AUT проверь программу в T1.",
        "TCP проверяй после смены горелки или тола.",
        "Для алюминия — push-техника, чистый газ Ar, короткий stick-out.",
        "Оцинковка: риск пористости и токсичных паров — проветривание обязательно.",
        "Heat input по EN 1011: кДж/мм = (U×I×60)/(1000×скорость см/мин).",
        "Тонкий металл (<2 мм): снижай ток, используй pulse или увеличь скорость.",
        "Для вертикали и overhead снижай ток на 10-20%.",
        "Проверяй расход газа перед сваркой — 12-18 л/мин для MIG.",
        "Мульти-пасс: первый проход на меньшем токе для корня, последующие выше."
    )

    fun dailyTip(streak: Int, weakCategories: Set<String>): String {
        val base = tips[(streak + weakCategories.hashCode()).absoluteValue % tips.size]
        return if (weakCategories.isNotEmpty()) "$base (фокус: ${weakCategories.joinToString()})" else base
    }

    fun recommendWeldParams(material: String, process: String, thickness: Double, wireDia: Double, position: String, jointType: String): WeldParams {
        val mat = material.lowercase()
        val proc = process.uppercase()
        val thickCorr = when {
            thickness < 1.0 -> 0.6
            thickness < 1.5 -> 0.75
            thickness < 3.0 -> 0.9
            thickness > 12.0 -> 1.2
            thickness > 8.0 -> 1.1
            else -> 1.0
        }
        val posCorr = when (position.lowercase()) {
            "overhead" -> 0.75
            "vertical" -> 0.82
            "horizontal" -> 0.92
            else -> 1.0 // flat
        }
        val jointCorr = when (jointType.lowercase()) {
            "fillet" -> 1.15
            "lap" -> 1.05
            else -> 1.0 // butt
        }
        val wireCorr = when {
            wireDia <= 0.8 -> 0.9
            wireDia >= 1.6 -> 1.1
            else -> 1.0
        }
        val ampPerMm = when {
            mat.contains("al") || mat.contains("алюм") -> 40.0
            mat.contains("stainless") || mat.contains("нерж") -> 30.0
            mat.contains("hsla") || mat.contains("hs") -> 37.0
            mat.contains("galvan") || mat.contains("цинк") -> 33.0
            mat.contains("cast") || mat.contains("чугун") -> 28.0
            else -> 35.0 // carbon steel
        }
        val baseAmp = (thickness * ampPerMm * thickCorr * posCorr * jointCorr * wireCorr).roundToInt().coerceIn(40, 400)
        val ampMin = (baseAmp * 0.82).roundToInt()
        val ampMax = (baseAmp * 1.18).roundToInt()
        val voltBase = when (proc) {
            "TIG" -> 10.0 + thickness * 0.7
            "FCAW" -> 18.0 + thickness * 1.1
            else -> 15.5 + thickness * 1.4 // MIG
        }
        val volt = "%.1f–%.1f".format(voltBase * 0.88, voltBase * 1.12)
        val gas = when {
            mat.contains("al") -> "Ar или Ar-He"
            mat.contains("stainless") -> "Ar-CO2 98/2 или Ar-O2"
            proc == "FCAW" -> "CO2 или Ar-CO2 80/20"
            mat.contains("galvan") -> "Ar-CO2 82/18 с проветриванием"
            else -> "Ar-CO2 82/18"
        }
        val wfs = when {
            wireDia <= 0.8 -> "3.5–6.5 м/мин"
            wireDia <= 1.0 -> "5–9 м/мин"
            wireDia <= 1.2 -> "6.5–12 м/мин"
            else -> "8–15 м/мин"
        }
        val issues = mutableListOf<String>()
        if (thickness < 1.5 && baseAmp > 80) issues += "риск прожога"
        if (thickness > 10) issues += "multi-pass рекомендуется"
        if (mat.contains("galvan") || mat.contains("цинк")) issues += "риск пористости/токсичных паров"
        if (position.lowercase() == "overhead" && baseAmp > 120) issues += "слишком высокий ток для overhead"
        val travelSpeed = when {
            thickness < 2.0 -> 40
            thickness > 8.0 -> 25
            else -> 35
        }
        val hi = (voltBase * baseAmp * 60) / (1000 * travelSpeed)
        val confidence = when {
            thickness in 2.0..6.0 && !mat.contains("galvan") && position == "flat" -> "92%"
            thickness in 1.5..10.0 -> "85%"
            else -> "72%"
        }
        val multiPass = if (thickness > 8.0) "Рекомендуется ${((thickness / 4).roundToInt().coerceAtLeast(2))} прохода: корень на ${ (baseAmp * 0.8).roundToInt() }A, заполнение выше." else "Однопроходный достаточен."
        val optTips = mutableListOf<String>()
        if (hi > 2.5) optTips += "Высокий HI — увеличь скорость или снизь ток."
        if (thickness < 3.0) optTips += "Используй pulse для лучшего контроля."
        return WeldParams(
            process = "$proc ($material, $position, $jointType, Ø$wireDia)",
            currentA = "$ampMin–$ampMax A",
            voltageV = "$volt V",
            gas = gas,
            wireSpeed = wfs,
            notes = "Учебный ориентир. Не WPS. " + issues.joinToString(". "),
            heatInputNote = "HI ≈ %.1f кДж/мм (при ~$travelSpeed см/мин)".format(hi),
            travelSpeedNote = "$travelSpeed–${travelSpeed + 15} см/мин",
            stickOutNote = if (proc == "TIG") "2–5 мм" else "10–15 мм",
            gasFlowNote = "12–18 л/мин",
            polarityNote = if (proc == "TIG") "DCEN (DC-)" else "DCEP (DC+)",
            adjustmentHint = "Начни с середины диапазона, корректируй по ванне/шву.",
            pulseNote = if (thickness < 3.5 || mat.contains("al") || position != "flat") "Рекомендуется pulse" else "Постоянный или pulse",
            confidence = confidence,
            multiPassNote = multiPass,
            optimizationTips = optTips.joinToString(" ")
        )
    }

    fun diagnose(symptom: String): DiagnosisResult {
        val s = symptom.lowercase().trim()
        if (s.isBlank()) return DiagnosisResult("low", 30, listOf("Не указан симптом"), listOf("Опиши проблему"), "Введи код или симптом.")
        return when {
            "310" in s || "drives" in s -> DiagnosisResult("high", 88, listOf("Drives OFF", "Safety circuit"), listOf("Drives ON", "E-STOP", "Enabling"), "Включи Drives, сбрось ошибки.")
            "e-stop" in s || "аварийн" in s || "грибок" in s -> DiagnosisResult("high", 92, listOf("E-STOP нажат"), listOf("Отпусти грибок", "Reset"), "Отпусти E-STOP и сбрось ошибки.")
            "tcp" in s || "тсп" in s -> DiagnosisResult("medium", 85, listOf("Неправильный TCP", "Износ инструмента"), listOf("Tool number", "Калибровка TCP"), "Выполни TCP check / калибровку.")
            "black" in s || "чёрный" in s -> DiagnosisResult("high", 84, listOf("Питание", "Кабель дисплея"), listOf("Питание контроллера", "Кабель KCP"), "Проверь питание и кабели.")
            "porosity" in s || "порист" in s -> DiagnosisResult("medium", 90, listOf("Недостаток газа", "Загрязнение металла", "Влага"), listOf("Очисти металл", "Расход газа", "Наконечник"), "Очисти поверхность и проверь газ.")
            "burn" in s || "прожог" in s -> DiagnosisResult("high", 92, listOf("Тонкий металл", "Высокий HI", "Низкая скорость"), listOf("Ток", "Pulse", "Скорость"), "Снизь ток, используй pulse, увеличь скорость.")
            "arc blow" in s || "дутьё" in s -> DiagnosisResult("medium", 86, listOf("Магнитное поле"), listOf("Положение массы", "Направление сварки"), "Смени положение массы или направление.")
            "wire stick" in s || "прилип" in s -> DiagnosisResult("medium", 84, listOf("Короткий stick-out", "Низкое напряжение"), listOf("Stick-out", "Наконечник", "Напряжение"), "Увеличь stick-out, проверь наконечник.")
            "undercut" in s || "подрез" in s -> DiagnosisResult("medium", 87, listOf("Высокий ток", "Неправильный угол", "Быстрая скорость"), listOf("Ток", "Угол горелки", "Скорость"), "Снизь ток и скорость, исправь угол.")
            "crack" in s || "трещин" in s -> DiagnosisResult("high", 89, listOf("Высокий HI", "Неправильный преднагрев", "Загрязнение"), listOf("Параметры", "Преднагрев", "Материал"), "Снизь HI, проверь преднагрев и чистоту.")
            "spatter" in s || "брызг" in s -> DiagnosisResult("low", 80, listOf("Неправильные параметры", "Длинный stick-out"), listOf("Напряжение", "Ток", "Stick-out"), "Оптимизируй напряжение и stick-out.")
            "incomplete" in s || "непровар" in s || "fusion" in s -> DiagnosisResult("medium", 85, listOf("Низкий ток", "Неправильный угол", "Загрязнение"), listOf("Ток", "Угол", "Очистка"), "Увеличь ток, исправь угол, очисти.")
            "106" in s || "284" in s || "285" in s || "286" in s -> DiagnosisResult("high", 82, listOf("Ошибка контроллера / безопасности"), listOf("Логи", "E-STOP", "Drives"), "Проверь лог ошибок и цепи безопасности.")
            else -> DiagnosisResult("medium", 50, listOf("Общая неисправность"), listOf("Параметры", "Газ", "Кабели"), "Уточни симптом или код ошибки.")
        }
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weakCategories: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = if (completedIds.size < 3) 5 else if (completedIds.size < 8) 8 else 12
        val weakBoost = if (weakCategories.isNotEmpty()) 3 else 0
        val scoreRatio = if (lastTotal > 0) lastScore.toDouble() / lastTotal else 1.0
        val scoreAdj = if (scoreRatio < 0.6) 3 else if (scoreRatio > 0.9) -2 else 0
        return (base + weakBoost + scoreAdj).coerceIn(5, 18)
    }

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        val pool = allProcedures.filter { it.id in completedIds || it.category in weakCategories }
        if (pool.isEmpty()) return emptyList()
        val questions = mutableListOf<QuizQuestion>()
        val shuffled = pool.shuffled()
        var idx = 0
        while (questions.size < count && idx < shuffled.size * 4) {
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
            pct >= 90 && completedIds.size >= 12 && streak >= 7 -> "Эксперт (учебный)"
            pct >= 80 && completedIds.size >= 8 -> "Продвинутый"
            pct >= 60 -> "Средний"
            pct >= 40 -> "Базовый"
            else -> "Начинающий"
        }
        return "Учебный сертификат WeldGuide Pro\nУровень: $level\nПройдено: ${completedIds.size}\nСерия: $streak дней\nКвиз: $score/$total ($pct%)\n\nНе заменяет официальное обучение KUKA."
    }
}
