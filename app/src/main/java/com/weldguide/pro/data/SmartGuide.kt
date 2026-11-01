package com.weldguide.pro.data

import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.abs
import kotlin.math.min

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
    val optimizationTips: String = "",
    val riskScore: Int = 0,
    val efficiencyNote: String = "",
    val preheatNote: String = ""
)

data class DiagnosisResult(
    val severity: String,
    val confidence: Int,
    val likelyCauses: List<String>,
    val checks: List<String>,
    val recommendedFix: String,
    val relatedProcedures: List<String> = emptyList()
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
        val interval = when {
            q < 3 -> 1
            q == 3 -> (newEase).roundToInt().coerceAtLeast(1)
            q == 4 -> (newEase * 1.5).roundToInt().coerceAtLeast(2)
            else -> (newEase * 2.2).roundToInt().coerceAtLeast(3)
        }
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
        "black screen" to listOf("чёрный экран", "нет изображения", "black", "дисплей"),
        "wire stick" to listOf("прилипание", "wire stick", "stick", "прилип"),
        "arc blow" to listOf("магнитное дутьё", "arc blow", "дутьё"),
        "porosity" to listOf("пористость", "porosity", "pores", "поры"),
        "tcp" to listOf("tcp", "tool center point", "тсп", "точка инструмента"),
        "e-stop" to listOf("e-stop", "аварийный", "грибок", "аварийка"),
        "undercut" to listOf("подрез", "undercut"),
        "crack" to listOf("трещина", "crack", "cold crack", "hot crack", "трещины"),
        "spatter" to listOf("брызги", "spatter", "разбрызгивание"),
        "incomplete" to listOf("непровар", "incomplete fusion", "lack of fusion", "непроплавление"),
        "burn" to listOf("прожог", "burn-through", "прожег"),
        "wire feed" to listOf("подача проволоки", "wire feed", "feeder"),
        "distortion" to listOf("деформация", "distortion", "warpage", "коробление"),
        "slag" to listOf("шлак", "slag", "inclusion", "включение"),
        "arc unstable" to listOf("нестабильная дуга", "arc instability", "unstable")
    )

    fun search(query: String): List<Procedure> {
        if (query.isBlank()) return emptyList()
        val q = query.lowercase().trim()
        val expanded = synonyms.entries.flatMap { (k, v) -> if (q.contains(k) || v.any { it in q }) listOf(k) + v else emptyList() } + listOf(q)
        return allProcedures.filter { proc ->
            val text = (proc.title + " " + proc.subtitle + " " + proc.category + " " + proc.steps.joinToString(" ") { it.title + " " + it.text + " " + it.checks.joinToString(" ") }).lowercase()
            expanded.any { term -> text.contains(term) }
        }.sortedByDescending { proc ->
            var score = 0
            if (proc.title.lowercase().contains(q)) score += 10
            if (proc.subtitle.lowercase().contains(q)) score += 5
            if (proc.category.lowercase().contains(q)) score += 3
            score
        }
    }

    fun nextBestAction(completedIds: Set<String>, weakCategories: Set<String>, lastReviewed: Map<String, Long>, streak: Int, easeFactors: Map<String, Double>, quizHistory: List<Pair<Int, Int>>): String {
        val today = java.time.LocalDate.now().toEpochDay()
        val recentQuizAvg = if (quizHistory.isNotEmpty()) quizHistory.takeLast(5).map { it.first.toDouble() / it.second.coerceAtLeast(1) }.average() else 1.0
        val candidates = allProcedures.filter { it.id !in completedIds || (easeFactors[it.id] ?: 2.5) < 2.2 }
        val pick = candidates.filter { it.category in weakCategories }.minByOrNull { lastReviewed[it.id] ?: 0L }
            ?: candidates.filter { (lastReviewed[it.id] ?: 0L) < today - (if (recentQuizAvg < 0.65) 1 else if (recentQuizAvg < 0.8) 2 else 4) }.minByOrNull { lastReviewed[it.id] ?: 0L }
            ?: candidates.minByOrNull { lastReviewed[it.id] ?: 0L }
            ?: allProcedures.firstOrNull()
        val hint = when {
            streak >= 30 -> "Легендарная серия $streak дней! Ты мастер обучения. "
            streak >= 21 -> "Невероятная серия $streak дней! Продолжай. "
            streak >= 14 -> "Выдающаяся серия $streak дней! "
            streak >= 7 -> "Отличная серия $streak дней! "
            recentQuizAvg < 0.55 -> "Сильно рекомендую повторить слабые темы. "
            recentQuizAvg < 0.75 -> "Рекомендую повторить слабые темы. "
            else -> ""
        }
        return if (pick != null) "${hint}Рекомендую: «${pick.title}» (${pick.category})" else "Начни с обзора пульта KCP"
    }

    private val tips = listOf(
        "В T1 enabling всегда в центральном положении.",
        "Перед AUT проверь программу в T1.",
        "TCP проверяй после смены горелки или инструмента.",
        "Для алюминия — push-техника, чистый газ Ar, короткий stick-out.",
        "Оцинковка: риск пористости и токсичных паров — проветривание обязательно.",
        "Heat input по EN 1011: кДж/мм = (U×I×60)/(1000×скорость см/мин) × efficiency.",
        "Тонкий металл (<2 мм): снижай ток, используй pulse или увеличь скорость.",
        "Для вертикали и overhead снижай ток на 10-20%.",
        "Проверяй расход газа перед сваркой — 12-18 л/мин для MIG.",
        "Мульти-пасс: первый проход на меньшем токе для корня, последующие выше.",
        "Для меди используй He или Ar-He смеси для лучшей теплопроводности.",
        "Титан требует чистого Ar и защиты корня.",
        "Всегда проверяй stick-out перед стартом дуги.",
        "После смены наконечника проверь TCP.",
        "Для толстого металла (>10 мм) рассмотри преднагрев 50-150°C в зависимости от материала.",
        "Интерпасс температура не должна превышать 150-250°C для большинства сталей."
    )

    fun dailyTip(streak: Int, weakCategories: Set<String>): String {
        val base = tips[(streak + weakCategories.hashCode()).absoluteValue % tips.size]
        return if (weakCategories.isNotEmpty()) "$base (фокус: ${weakCategories.joinToString()})" else base
    }

    fun recommendWeldParams(material: String, process: String, thickness: Double, wireDia: Double, position: String, jointType: String): WeldParams {
        val mat = material.lowercase()
        val proc = process.uppercase()
        val thickCorr = when {
            thickness < 0.8 -> 0.5
            thickness < 1.2 -> 0.65
            thickness < 2.0 -> 0.8
            thickness < 4.0 -> 0.95
            thickness > 16.0 -> 1.25
            thickness > 10.0 -> 1.15
            else -> 1.0
        }
        val posCorr = when (position.lowercase()) {
            "overhead" -> 0.7
            "vertical" -> 0.8
            "horizontal" -> 0.9
            else -> 1.0
        }
        val jointCorr = when (jointType.lowercase()) {
            "fillet" -> 1.2
            "lap" -> 1.08
            "corner" -> 1.1
            else -> 1.0
        }
        val wireCorr = when {
            wireDia <= 0.6 -> 0.85
            wireDia <= 0.8 -> 0.9
            wireDia >= 1.6 -> 1.15
            wireDia >= 1.2 -> 1.05
            else -> 1.0
        }
        val ampPerMm = when {
            mat.contains("al") || mat.contains("алюм") -> 42.0
            mat.contains("stainless") || mat.contains("нерж") -> 32.0
            mat.contains("duplex") -> 30.0
            mat.contains("hsla") || mat.contains("hs") -> 38.0
            mat.contains("galvan") || mat.contains("цинк") -> 34.0
            mat.contains("cast") || mat.contains("чугун") -> 26.0
            mat.contains("copper") || mat.contains("медь") -> 45.0
            mat.contains("titanium") || mat.contains("титан") -> 28.0
            mat.contains("nickel") || mat.contains("никел") -> 35.0
            mat.contains("magnesium") || mat.contains("магний") -> 40.0
            else -> 36.0
        }
        val baseAmp = (thickness * ampPerMm * thickCorr * posCorr * jointCorr * wireCorr).roundToInt().coerceIn(30, 450)
        val ampMin = (baseAmp * 0.8).roundToInt()
        val ampMax = (baseAmp * 1.2).roundToInt()
        val voltBase = when (proc) {
            "TIG" -> 9.5 + thickness * 0.65
            "FCAW" -> 17.5 + thickness * 1.05
            "SAW" -> 20.0 + thickness * 1.2
            else -> 15.0 + thickness * 1.35
        }
        val volt = "%.1f–%.1f".format(voltBase * 0.85, voltBase * 1.15)
        val gas = when {
            mat.contains("al") -> "Ar или Ar-He 70/30"
            mat.contains("stainless") || mat.contains("duplex") -> "Ar-CO2 98/2 или Ar-O2 98/2"
            mat.contains("titanium") -> "Чистый Ar (защита корня)"
            mat.contains("copper") -> "Ar-He или He"
            mat.contains("nickel") -> "Ar или Ar-He"
            proc == "FCAW" -> "CO2 или Ar-CO2 75/25"
            mat.contains("galvan") -> "Ar-CO2 82/18 + вентиляция"
            else -> "Ar-CO2 82/18 или 90/10"
        }
        val wfs = when {
            wireDia <= 0.8 -> "4–7 м/мин"
            wireDia <= 1.0 -> "5.5–10 м/мин"
            wireDia <= 1.2 -> "7–13 м/мин"
            else -> "9–16 м/мин"
        }
        val issues = mutableListOf<String>()
        var risk = 10
        if (thickness < 1.2 && baseAmp > 70) { issues += "высокий риск прожога"; risk += 25 }
        if (thickness > 12) { issues += "обязательно multi-pass"; risk += 10 }
        if (mat.contains("galvan") || mat.contains("цинк")) { issues += "риск пористости и токсичных паров"; risk += 20 }
        if (position.lowercase() == "overhead" && baseAmp > 100) { issues += "слишком высокий ток для overhead"; risk += 15 }
        if (mat.contains("titanium")) { issues += "требуется защита корня"; risk += 15 }
        if (mat.contains("cast") || mat.contains("чугун")) { issues += "риск трещин, возможен преднагрев"; risk += 10 }
        val travelSpeed = when {
            thickness < 1.5 -> 45
            thickness < 3.0 -> 38
            thickness > 10.0 -> 20
            else -> 30
        }
        val efficiency = when (proc) {
            "TIG" -> 0.6
            "FCAW" -> 0.85
            else -> 0.8
        }
        val hi = (voltBase * baseAmp * 60 * efficiency) / (1000 * travelSpeed)
        val confidence = when {
            thickness in 2.0..8.0 && !mat.contains("galvan") && !mat.contains("titanium") && !mat.contains("cast") && position == "flat" -> "95%"
            thickness in 1.2..12.0 -> "88%"
            else -> "76%"
        }
        val multiPass = if (thickness > 6.0) "Рекомендуется ${((thickness / 3.5).roundToInt().coerceAtLeast(2))} прохода: корень ${(baseAmp * 0.75).roundToInt()}A, заполнение ${(baseAmp * 1.05).roundToInt()}A." else "Однопроходный обычно достаточен."
        val optTips = mutableListOf<String>()
        if (hi > 2.2) optTips += "Высокий HI — увеличь скорость на 15-20% или снизь ток."
        if (thickness < 2.5) optTips += "Используй pulse mode для контроля ванны."
        if (position != "flat") optTips += "Снизь скорость на 10% для лучшего провара."
        if (thickness > 8.0) optTips += "Контролируй интерпасс температуру."
        val preheat = when {
            mat.contains("cast") || mat.contains("чугун") -> "Преднагрев 150-300°C рекомендуется"
            thickness > 15.0 && mat.contains("hsla") -> "Преднагрев 50-100°C возможен"
            else -> "Преднагрев обычно не требуется"
        }
        risk = min(95, risk)
        return WeldParams(
            process = "$proc ($material, $position, $jointType, Ø$wireDia мм)",
            currentA = "$ampMin–$ampMax A",
            voltageV = "$volt V",
            gas = gas,
            wireSpeed = wfs,
            notes = "Учебный ориентир (не WPS). " + issues.joinToString(". "),
            heatInputNote = "HI ≈ %.1f кДж/мм (eff. ${"%.0f".format(efficiency*100)}%, ~$travelSpeed см/мин)".format(hi),
            travelSpeedNote = "$travelSpeed–${travelSpeed + 12} см/мин",
            stickOutNote = if (proc == "TIG") "2–6 мм" else "8–16 мм",
            gasFlowNote = "10–20 л/мин",
            polarityNote = if (proc == "TIG") "DCEN (DC-)" else "DCEP (DC+)",
            adjustmentHint = "Начни с середины диапазона, корректируй по форме ванны и звуку дуги.",
            pulseNote = if (thickness < 4.0 || mat.contains("al") || mat.contains("stainless") || position != "flat") "Рекомендуется pulse" else "Постоянный или pulse по ситуации",
            confidence = confidence,
            multiPassNote = multiPass,
            optimizationTips = optTips.joinToString(" "),
            riskScore = risk,
            efficiencyNote = "Учтена эффективность процесса $efficiency",
            preheatNote = preheat
        )
    }

    fun diagnose(symptom: String): DiagnosisResult {
        val s = symptom.lowercase().trim()
        if (s.isBlank()) return DiagnosisResult("low", 25, listOf("Не указан симптом"), listOf("Опиши проблему подробнее"), "Введи код или симптом.", emptyList())
        return when {
            "310" in s || "drives" in s -> DiagnosisResult("high", 90, listOf("Drives OFF", "Safety circuit open"), listOf("Drives ON", "E-STOP released", "Enabling in center"), "Включи Drives, сбрось ошибки, проверь enabling.", listOf("mode-switch"))
            "e-stop" in s || "аварийн" in s || "грибок" in s -> DiagnosisResult("high", 95, listOf("E-STOP нажат"), listOf("Отпусти грибок", "Reset errors"), "Отпусти E-STOP и выполни reset.", listOf("kcp-overview"))
            "tcp" in s || "тсп" in s -> DiagnosisResult("medium", 88, listOf("Неправильный TCP", "Износ горелки/инструмента"), listOf("Tool number", "TCP calibration"), "Выполни TCP check / калибровку инструмента.", listOf("welding-basics"))
            "black" in s || "чёрный" in s || "дисплей" in s -> DiagnosisResult("high", 86, listOf("Питание", "Кабель дисплея", "Программный сбой"), listOf("Питание контроллера", "Кабель KCP", "Restart"), "Проверь питание, кабели, перезапусти.", listOf("kcp-overview"))
            "porosity" in s || "порист" in s || "поры" in s -> DiagnosisResult("medium", 92, listOf("Недостаток газа", "Загрязнение", "Влага в газе", "Длинный stick-out"), listOf("Очисти металл", "Расход газа", "Наконечник", "Газ"), "Очисти поверхность, проверь газ и stick-out.", listOf("defects", "gas-flow"))
            "burn" in s || "прожог" in s || "прожег" in s -> DiagnosisResult("high", 94, listOf("Тонкий металл", "Высокий HI", "Низкая скорость", "Неправильный pulse"), listOf("Ток", "Pulse", "Скорость", "Толщина"), "Снизь ток, используй pulse, увеличь скорость.", listOf("defects"))
            "arc blow" in s || "дутьё" in s -> DiagnosisResult("medium", 88, listOf("Магнитное поле", "Плохое заземление"), listOf("Положение массы", "Направление сварки", "Заземление"), "Смени положение массы или направление сварки.", listOf("defects"))
            "wire stick" in s || "прилип" in s -> DiagnosisResult("medium", 86, listOf("Короткий stick-out", "Низкое напряжение", "Загрязнённый наконечник"), listOf("Stick-out", "Наконечник", "Напряжение"), "Увеличь stick-out, замени наконечник.", listOf("welding-basics"))
            "undercut" in s || "подрез" in s -> DiagnosisResult("medium", 89, listOf("Высокий ток", "Неправильный угол", "Высокая скорость"), listOf("Ток", "Угол горелки", "Скорость"), "Снизь ток и скорость, исправь угол горелки.", listOf("defects"))
            "crack" in s || "трещин" in s -> DiagnosisResult("high", 91, listOf("Высокий HI", "Неправильный преднагрев", "Загрязнение", "Неправильный материал присадки"), listOf("Параметры", "Преднагрев", "Материал", "Очистка"), "Снизь HI, проверь преднагрев и чистоту.", listOf("defects"))
            "spatter" in s || "брызг" in s -> DiagnosisResult("low", 82, listOf("Неправильные параметры", "Длинный stick-out", "Нестабильная дуга"), listOf("Напряжение", "Ток", "Stick-out", "Газ"), "Оптимизируй напряжение и stick-out.", listOf("defects"))
            "incomplete" in s || "непровар" in s || "fusion" in s || "непроплав" in s -> DiagnosisResult("medium", 87, listOf("Низкий ток", "Неправильный угол", "Загрязнение", "Высокая скорость"), listOf("Ток", "Угол", "Очистка", "Скорость"), "Увеличь ток, исправь угол, очисти металл.", listOf("defects"))
            "106" in s || "284" in s || "285" in s || "286" in s || "error" in s -> DiagnosisResult("high", 84, listOf("Ошибка контроллера / безопасности"), listOf("Логи ошибок", "E-STOP", "Drives", "Кабели"), "Проверь лог ошибок и цепи безопасности.", listOf("diagnostics"))
            "wire feed" in s || "подача" in s || "feeder" in s -> DiagnosisResult("medium", 85, listOf("Проблема подачи проволоки", "Износ роликов", "Натяжение"), listOf("Ролики", "Натяжение", "Катушка", "Наконечник"), "Проверь подачу проволоки и ролики.", listOf("welding-basics"))
            "distortion" in s || "деформац" in s || "короблен" in s -> DiagnosisResult("medium", 83, listOf("Высокий HI", "Неправильная последовательность", "Тонкий металл"), listOf("Параметры", "Последовательность сварки", "Зажимы"), "Снизь HI, используй зажимы, измени последовательность.", listOf("defects"))
            "slag" in s || "шлак" in s -> DiagnosisResult("medium", 80, listOf("Неправильный угол", "Высокая скорость", "Загрязнение"), listOf("Угол горелки", "Скорость", "Очистка"), "Исправь угол и скорость, тщательно очищай между проходами.", listOf("defects"))
            else -> DiagnosisResult("medium", 55, listOf("Общая неисправность"), listOf("Параметры", "Газ", "Кабели", "Логи"), "Уточни симптом или код ошибки для точной диагностики.", emptyList())
        }
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weakCategories: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = if (completedIds.size < 4) 6 else if (completedIds.size < 10) 10 else 14
        val weakBoost = if (weakCategories.isNotEmpty()) 4 else 0
        val scoreRatio = if (lastTotal > 0) lastScore.toDouble() / lastTotal else 1.0
        val scoreAdj = if (scoreRatio < 0.5) 4 else if (scoreRatio < 0.7) 2 else if (scoreRatio > 0.95) -3 else 0
        return (base + weakBoost + scoreAdj).coerceIn(5, 20)
    }

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        val pool = allProcedures.filter { it.id in completedIds || it.category in weakCategories }
        if (pool.isEmpty()) return emptyList()
        val questions = mutableListOf<QuizQuestion>()
        val shuffled = pool.shuffled()
        var idx = 0
        while (questions.size < count && idx < shuffled.size * 5) {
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
            pct >= 95 && completedIds.size >= 15 && streak >= 10 -> "Мастер (учебный)"
            pct >= 90 && completedIds.size >= 12 && streak >= 7 -> "Эксперт (учебный)"
            pct >= 80 && completedIds.size >= 8 -> "Продвинутый"
            pct >= 65 -> "Средний"
            pct >= 40 -> "Базовый"
            else -> "Начинающий"
        }
        return "Учебный сертификат WeldGuide Pro\nУровень: $level\nПройдено процедур: ${completedIds.size}\nСерия: $streak дней\nКвиз: $score/$total ($pct%)\n\nНе заменяет официальное обучение KUKA или квалификацию сварщика."
    }
}
