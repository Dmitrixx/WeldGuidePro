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
        "Интерпасс температура не должна превышать 150-250°C для большинства сталей.",
        "Для алюминия используй push-технику и чистый Ar/He.",
        "Проверяй чистоту поверхности перед сваркой — масло, ржавчина вызывают пористость.",
        "Для thick sections (>8 мм) рассчитывай multi-pass и контролируй HI <2.5 кДж/мм.",
        "Pulse mode снижает тепловую нагрузку на тонкий металл и out-of-position."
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
            mat.contains("al") || mat.contains("алюм") -> 45.0
            mat.contains("stainless") || mat.contains("нерж") -> 33.0
            mat.contains("duplex") -> 31.0
            mat.contains("hsla") || mat.contains("hs") -> 39.0
            mat.contains("galvan") || mat.contains("цинк") -> 35.0
            mat.contains("cast") || mat.contains("чугун") -> 28.0
            mat.contains("copper") || mat.contains("медь") -> 48.0
            mat.contains("titanium") || mat.contains("титан") -> 29.0
            mat.contains("nickel") || mat.contains("никел") -> 36.0
            mat.contains("magnesium") || mat.contains("магний") -> 42.0
            else -> 37.0  // refined mild steel
        }
        val baseAmp = (thickness * ampPerMm * thickCorr * posCorr * jointCorr * wireCorr).roundToInt().coerceIn(25, 500)
        val ampMin = (baseAmp * 0.75).roundToInt()
        val ampMax = (baseAmp * 1.25).roundToInt()
        val voltBase = when (proc) {
            "TIG" -> 10.0 + thickness * 0.7
            "FCAW" -> 18.0 + thickness * 1.1
            "SAW" -> 22.0 + thickness * 1.3
            else -> 16.0 + thickness * 1.4
        }
        val volt = "%.1f–%.1f".format(voltBase * 0.82, voltBase * 1.18)
        val gas = when {
            mat.contains("al") -> "Ar или Ar-He 70/30 (лучше He для толстых)"
            mat.contains("stainless") || mat.contains("duplex") -> "Ar-CO2 98/2 или Ar-O2 98/2 (избегать >2% CO2)"
            mat.contains("titanium") -> "Чистый Ar 99.999% (защита корня обязательно)"
            mat.contains("copper") -> "Ar-He 50/50 или He"
            mat.contains("nickel") -> "Ar или Ar-He 70/30"
            proc == "FCAW" -> "CO2 100% или Ar-CO2 75/25"
            mat.contains("galvan") -> "Ar-CO2 82/18 + сильная вентиляция"
            else -> "Ar-CO2 82/18 (оптимально) или 90/10"
        }
        val wfs = when {
            wireDia <= 0.8 -> "3.5–6.5 м/мин"
            wireDia <= 1.0 -> "5–9.5 м/мин"
            wireDia <= 1.2 -> "6.5–12 м/мин"
            else -> "8–15 м/мин"
        }
        val issues = mutableListOf<String>()
        var risk = 8
        if (thickness < 1.0 && baseAmp > 60) { issues += "высокий риск прожога"; risk += 28 }
        if (thickness > 10) { issues += "рекомендуется multi-pass и контроль HI"; risk += 12 }
        if (mat.contains("galvan") || mat.contains("цинк")) { issues += "риск пористости и токсичных паров Zn"; risk += 22 }
        if (position.lowercase() == "overhead" && baseAmp > 90) { issues += "снизь ток для overhead"; risk += 16 }
        if (mat.contains("titanium")) { issues += "обязательна защита корня и чистота"; risk += 18 }
        if (mat.contains("cast") || mat.contains("чугун")) { issues += "риск трещин, преднагрев и низкий HI"; risk += 14 }
        val travelSpeed = when {
            thickness < 1.2 -> 50
            thickness < 2.5 -> 42
            thickness < 6.0 -> 32
            thickness > 12.0 -> 18
            else -> 28
        }
        val efficiency = when (proc) {
            "TIG" -> 0.55
            "FCAW" -> 0.82
            "SAW" -> 0.95
            else -> 0.78
        }
        val hi = (voltBase * baseAmp * 60 * efficiency) / (1000 * travelSpeed)
        if (hi > 2.5) { issues += "высокий heat input"; risk += 10 }
        val confidence = when {
            thickness in 2.5..7.0 && !mat.contains("galvan") && !mat.contains("titanium") && !mat.contains("cast") && position == "flat" && proc == "MIG" -> "96%"
            thickness in 1.5..10.0 -> "90%"
            else -> "78%"
        }
        val multiPass = if (thickness > 5.0) "Рекомендуется ${((thickness / 3.2).roundToInt().coerceAtLeast(2))} прохода: корень ${(baseAmp * 0.72).roundToInt()}A, заполнение ${(baseAmp * 1.08).roundToInt()}A, cap ${(baseAmp * 0.95).roundToInt()}A." else "Однопроходный обычно достаточен для этой толщины."
        val optTips = mutableListOf<String>()
        if (hi > 2.0) optTips += "Высокий HI — увеличь travel speed на 10-15% или снизь ток на 10%."
        if (thickness < 2.0) optTips += "Используй pulse mode (peak/background) для контроля ванны и снижения прожога."
        if (position != "flat") optTips += "Снизь скорость на 8-12% и ток на 5-10% для лучшего провара в позиции."
        if (thickness > 6.0) optTips += "Контролируй interpass temp <200°C (сталь) / <150°C (нерж)."
        if (mat.contains("al")) optTips += "Push technique, короткий stick-out 10-12 мм, чистая поверхность."
        val preheat = when {
            mat.contains("cast") || mat.contains("чугун") -> "Преднагрев 200-350°C + медленное охлаждение"
            thickness > 12.0 && (mat.contains("hsla") || mat.contains("steel")) -> "Преднагрев 80-150°C рекомендуется для снижения трещин"
            mat.contains("titanium") -> "Преднагрев не требуется, но чистота критична"
            else -> "Преднагрев обычно не требуется"
        }
        risk = min(95, risk)
        return WeldParams(
            process = "$proc ($material, $position, $jointType, Ø$wireDia мм)",
            currentA = "$ampMin–$ampMax A",
            voltageV = "$volt V",
            gas = gas,
            wireSpeed = wfs,
            notes = "Учебный ориентир (не WPS, всегда проверяй на образце). " + issues.joinToString(". "),
            heatInputNote = "HI ≈ %.1f кДж/мм (eff. ${"%.0f".format(efficiency*100)}%, ~$travelSpeed см/мин)".format(hi),
            travelSpeedNote = "$travelSpeed–${travelSpeed + 15} см/мин (корректируй по ванне)",
            stickOutNote = if (proc == "TIG") "3–8 мм" else if (wireDia > 1.2) "12–20 мм" else "10–15 мм",
            gasFlowNote = "12–22 л/мин (больше для outdoor/draft)",
            polarityNote = if (proc == "TIG") "DCEN (DC-)" else "DCEP (DC+)",
            adjustmentHint = "Начни с середины диапазона. Корректируй по форме ванны, звуку дуги и внешнему виду шва.",
            pulseNote = if (thickness < 3.5 || mat.contains("al") || mat.contains("stainless") || position != "flat") "Рекомендуется pulse (особенно thin/out-of-position)" else "Constant voltage или pulse по ситуации",
            confidence = confidence,
            multiPassNote = multiPass,
            optimizationTips = optTips.joinToString(" "),
            riskScore = risk,
            efficiencyNote = "Учтена эффективность процесса ≈$efficiency",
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
            "undercut" in s || "подрез" in s -> DiagnosisResult("medium", 87, listOf("Высокий ток", "Неправильный угол", "Быстрая скорость"), listOf("Ток", "Угол горелки", "Скорость"), "Снизь ток, скорректируй угол и скорость.", listOf("defects"))
            else -> DiagnosisResult("low", 40, listOf("Неизвестный симптом"), listOf("Проверь коды ошибок", "Логи контроллера"), "Обратись к документации или повтори симптом точнее.", emptyList())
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
