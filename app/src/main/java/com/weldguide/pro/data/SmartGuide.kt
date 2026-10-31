package com.weldguide.pro.data

import kotlin.math.roundToInt

/**
 * SmartGuide — офлайн умный слой WeldGuide Pro.
 * Эмпирические рекомендации, диагностика, spaced repetition, адаптивный квиз.
 * Учебные ориентиры, НЕ заменяют WPS, документацию KUKA и оценку рисков.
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

    // ---------- Поиск ----------
    fun search(query: String): List<Procedure> {
        if (query.isBlank()) return emptyList()
        val q = query.trim().lowercase()
        return allProcedures.mapNotNull { proc ->
            val score = scoreProcedure(proc, q)
            if (score > 0) proc to score else null
        }.sortedByDescending { it.second }.map { it.first }
    }

    private fun scoreProcedure(proc: Procedure, q: String): Int {
        var s = 0
        if (proc.title.lowercase().contains(q)) s += 10
        if (proc.subtitle.lowercase().contains(q)) s += 6
        if (proc.category.lowercase().contains(q)) s += 4
        proc.steps.forEach { step ->
            if (step.title.lowercase().contains(q)) s += 5
            if (step.text.lowercase().contains(q)) s += 2
            step.checks.forEach { if (it.lowercase().contains(q)) s += 3 }
            step.legend.forEach {
                if (it.title.lowercase().contains(q) || it.desc.lowercase().contains(q)) s += 2
            }
        }
        q.split(" ").forEach { word ->
            if (word.length > 2) {
                if (proc.title.lowercase().contains(word)) s += 2
            }
        }
        return s
    }

    // ---------- Следующее лучшее действие (SM-2-like) ----------
    fun nextBestAction(
        completedIds: Set<String>,
        weakCategories: Set<String>,
        lastReviewed: Map<String, Long>,
        streak: Int,
        easeFactors: Map<String, Double>,
        quizHistory: List<Pair<Int, Int>>
    ): String {
        val today = java.time.LocalDate.now(java.time.ZoneId.systemDefault()).toEpochDay()
        val due = allProcedures.filter { proc ->
            val reviewed = lastReviewed[proc.id] ?: 0L
            val ease = easeFactors[proc.id] ?: 2.5
            val interval = (ease * 2).toLong().coerceAtLeast(1)
            reviewed == 0L || (today - reviewed) >= interval
        }

        val weakDue = due.filter { it.category in weakCategories }
        val candidate = weakDue.firstOrNull() ?: due.firstOrNull()
            ?: allProcedures.firstOrNull { it.id !in completedIds }

        return when {
            candidate != null && candidate.category in weakCategories ->
                "Повтори слабую тему: «${candidate.title}» (${candidate.category}). Серия $streak дн."
            candidate != null ->
                "Следующее: «${candidate.title}». ${if (streak > 3) "Хорошая серия!" else "Продолжай"}"
            else -> "Все основные процедуры пройдены. Пройди квиз или открой симулятор пульта."
        }
    }

    fun dailyTip(streak: Int, weakCategories: Set<String>): String {
        val tips = listOf(
            "Перед AUT всегда проверяй программу в T1 и зону безопасности.",
            "Enabling switch — только среднее положение в T1/T2. Паника = полный стоп.",
            "Heat Input = (U × I × 60) / (v × 1000) кДж/мм. Следи за HI на тонком металле.",
            "Пористость чаще от влаги, грязи или плохого газа. Чисти и суши.",
            "Following error 1445 — обычно механика, нагрузка или настройка.",
            "TCP (tool center point) должен быть точным для точной сварки.",
            "В overhead и vertical снижай ток и скорость на 10-20%.",
            "E-STOP красный — всегда доступен. Не полагайся только на softkeys.",
            "Multi-pass: первый проход с меньшим HI, последующие — с проплавлением.",
            "Алюминий: AC или импульс, чистый аргон, тщательная подготовка."
        )
        val weakTip = if (weakCategories.isNotEmpty())
            " Слабые темы: ${weakCategories.take(2).joinToString()}. Повтори их."
        else ""
        return tips[streak % tips.size] + weakTip
    }

    // ---------- Калькулятор параметров сварки (эмпирический) ----------
    fun recommendWeldParams(
        material: String,
        process: String,
        thicknessMm: Double,
        wireDiaMm: Double,
        position: String,
        jointType: String
    ): WeldParams {
        val mat = material.lowercase()
        val posFactor = when (position.lowercase()) {
            "overhead" -> 0.75
            "vertical" -> 0.85
            "horizontal" -> 0.92
            else -> 1.0
        }
        val jointFactor = if (jointType.lowercase() == "fillet") 1.1 else 1.0
        val multiPass = thicknessMm > 6.0

        val baseAmpPerMm = when {
            mat.contains("alum") || mat.contains("алюм") -> 35.0
            mat.contains("stain") || mat.contains("нерж") -> 28.0
            else -> 32.0
        }
        val wireFactor = when {
            wireDiaMm <= 0.8 -> 0.85
            wireDiaMm >= 1.2 -> 1.15
            else -> 1.0
        }

        var amps = (thicknessMm * baseAmpPerMm * wireFactor * posFactor * jointFactor).coerceIn(40.0, 280.0)
        if (multiPass) amps *= 0.9

        val volts = when (process.uppercase()) {
            "TIG" -> 12.0 + amps * 0.03
            "FCAW" -> 18.0 + amps * 0.04
            else -> 16.0 + amps * 0.045
        }.coerceIn(14.0, 32.0)

        val rangeA = "${(amps * 0.85).roundToInt()}–${(amps * 1.15).roundToInt()}"
        val rangeV = "${"%.1f".format(volts * 0.92)}–${"%.1f".format(volts * 1.08)}"

        val gas = when {
            mat.contains("alum") -> "100% Ar"
            mat.contains("stain") -> "Ar + 2% CO2 или 98/2"
            process.uppercase() == "FCAW" -> "CO2 или Ar/CO2 75/25"
            else -> "Ar/CO2 80/20 или 92/8"
        }
        val wfs = when (process.uppercase()) {
            "TIG" -> "—"
            else -> "${(amps * 0.12).roundToInt()}–${(amps * 0.18).roundToInt()} м/мин"
        }
        val hi = (volts * amps * 0.06) / (thicknessMm.coerceAtLeast(1.0) * 10)
        val confidence = when {
            thicknessMm in 1.5..8.0 && process.uppercase() in listOf("MIG", "TIG") -> "высокая (типовые условия)"
            else -> "средняя (ориентир, проверяй на образце)"
        }

        return WeldParams(
            process = process.uppercase(),
            currentA = "$rangeA А",
            voltageV = "$rangeV В",
            gas = gas,
            wireSpeed = wfs,
            notes = "Ориентир для ${thicknessMm} мм, $position, $jointType. Начинай с нижней границы.",
            heatInputNote = "Примерный HI ≈ ${"%.2f".format(hi)} кДж/мм. Для тонкого металла держи ниже.",
            travelSpeedNote = "Скорость 20–40 см/мин. Выше — меньше HI, но риск непровара.",
            stickOutNote = "Вылет 10–15 мм (MIG). Короче — стабильнее дуга.",
            gasFlowNote = "10–18 л/мин. Защищай от сквозняка.",
            polarityNote = if (process.uppercase() == "TIG" && mat.contains("alum")) "AC" else "DC+",
            adjustmentHint = if (multiPass) "Multi-pass: первый проход мягче, последующие с проплавлением." else "Один проход — следи за проплавлением и формой шва.",
            pulseNote = if (mat.contains("alum") || thicknessMm < 2.0) "Рекомендуется импульс для контроля тепла." else "Импульс опционален.",
            confidence = confidence
        )
    }

    // ---------- Диагностика ----------
    fun diagnose(symptom: String): DiagnosisResult {
        val s = symptom.trim().lowercase()
        if (s.isBlank()) return DiagnosisResult("низкая", 0, listOf("Пустой запрос"), emptyList(), "Введите код или симптом.")

        if (s.contains("1445") || s.contains("following")) {
            return DiagnosisResult("средняя", 85,
                listOf("Перегрузка оси", "Механическое сопротивление", "Неверные параметры динамики", "Проблема редуктора/двигателя"),
                listOf("Проверь нагрузку и внешние усилия", "Jog по осям отдельно", "Смотри актуальные значения в HMI", "Mastering при необходимости"),
                "Сними нагрузку, проверь механику, при необходимости перемастери. Учебно — не на реальном роботе.")
        }
        if (s.contains("tcp") || s.contains("tool")) {
            return DiagnosisResult("средняя", 80,
                listOf("Неточный TCP", "Смещение инструмента", "Неверный tool number"),
                listOf("Проверь активный tool", "Пересчитай TCP 4- или 6-точечным методом", "Сверь с эталоном"),
                "Выполни калибровку TCP. Точный TCP критичен для сварки.")
        }
        if (s.contains("battery") || s.contains("mastering") || s.contains("мастер")) {
            return DiagnosisResult("высокая", 90,
                listOf("Разряжена батарея mastering", "Потеря mastering после отключения", "Проблема RDC"),
                listOf("Проверь батарею на RDC", "Выполни mastering всех осей", "Сверь позиции после"),
                "Замени батарею (если применимо) и выполни полный mastering. Только обученный персонал.")
        }
        if (s.contains("e-stop") || s.contains("emergency") || s.contains("аварии") || s.contains("safety")) {
            return DiagnosisResult("критическая", 95,
                listOf("Нажата E-STOP", "Цепь безопасности разомкнута", "Ограждение / световая завеса"),
                listOf("Проверь все E-STOP", "Сбрось safety circuit", "Закрой ограждения"),
                "Не сбрасывай без выяснения причины. Безопасность превыше всего.")
        }

        if (s.contains("порист") || s.contains("porosity") || s.contains("pore")) {
            return DiagnosisResult("средняя", 88,
                listOf("Влага в проволоке/флюсе", "Грязь/масло на детали", "Недостаточный расход газа", "Сквозняк"),
                listOf("Просуши проволоку", "Зачисти зону", "Проверь газ и сопло", "Защити от ветра"),
                "Устрани источник влаги/загрязнения, увеличь защиту газом.")
        }
        if (s.contains("холодн") || s.contains("hot crack") || s.contains("трещин") || s.contains("crack")) {
            val isHot = s.contains("горяч") || s.contains("hot")
            return DiagnosisResult("высокая", 82,
                listOf(if (isHot) "Горячие трещины (S, P, низкий Mn)" else "Холодные трещины (водород, жёсткость)"),
                listOf("Проверь химию металла", "Подогрев при необходимости", "Контроль HI и последовательности"),
                "Для холодных — сушка, подогрев, низководородные материалы. Для горячих — химия и форма шва.")
        }
        if (s.contains("подрез") || s.contains("undercut")) {
            return DiagnosisResult("средняя", 80,
                listOf("Слишком высокий ток/скорость", "Неправильный угол горелки", "Длинная дуга"),
                listOf("Снизь ток или скорость", "Угол 10–15° в сторону шва", "Короткая дуга"),
                "Уменьши тепловую нагрузку на кромку.")
        }
        if (s.contains("брызг") || s.contains("spatter")) {
            return DiagnosisResult("низкая", 75,
                listOf("Неверный stick-out", "Загрязнённая поверхность", "Неоптимальные параметры"),
                listOf("Stick-out 10–15 мм", "Зачисти", "Подбери V/A"),
                "Оптимизируй параметры и защиту.")
        }
        if (s.contains("непровар") || s.contains("lack of fusion") || s.contains("lof")) {
            return DiagnosisResult("высокая", 85,
                listOf("Недостаточный ток", "Слишком высокая скорость", "Плохая подготовка кромок"),
                listOf("Увеличь ток", "Снизь скорость", "Зачисти и подгони кромки"),
                "Обеспечь проплавление. На multi-pass проверяй каждый слой.")
        }
        if (s.contains("деформац") || s.contains("distort") || s.contains("warping")) {
            return DiagnosisResult("средняя", 78,
                listOf("Высокий HI", "Несимметричная последовательность", "Жёсткая конструкция"),
                listOf("Снизь HI", "Чередуй стороны", "Используй прихватки и обратную последовательность"),
                "Контролируй тепло и последовательность проходов.")
        }
        if (s.contains("wire feed") || s.contains("подач") || s.contains("провол")) {
            return DiagnosisResult("средняя", 80,
                listOf("Засор роликов/канала", "Неверное давление роликов", "Изогнутый liner"),
                listOf("Прочисти канал", "Проверь давление", "Замени liner при износе"),
                "Стабильная подача критична для MIG/FCAW.")
        }
        if (s.contains("arc blow") || s.contains("магнитн")) {
            return DiagnosisResult("средняя", 70,
                listOf("Магнитное дутьё на постоянном токе", "Несимметричный ток"),
                listOf("Попробуй AC если возможно", "Измени расположение зажима", "Снизь ток"),
                "Перемести зажим массы или используй AC.")
        }

        return DiagnosisResult("низкая", 40,
            listOf("Симптом не распознан точно"),
            listOf("Уточни код ошибки или описание", "Проверь сообщения в HMI", "Сверь с чек-листом процедуры"),
            "Открой соответствующую процедуру в руководстве или симулятор.")
    }

    // ---------- Квиз ----------
    fun adaptiveQuizCount(completedIds: Set<String>, weakCategories: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = (completedIds.size.coerceAtMost(8) + 3).coerceIn(5, 12)
        val ratio = if (lastTotal > 0) lastScore.toDouble() / lastTotal else 1.0
        return if (ratio < 0.7 || weakCategories.isNotEmpty()) (base + 2).coerceAtMost(15) else base
    }

    fun generateQuizQuestions(
        completedIds: Set<String>,
        count: Int,
        weakCategories: Set<String>
    ): List<QuizQuestion> {
        val pool = allProcedures.filter { it.id in completedIds || it.category in weakCategories }
            .ifEmpty { allProcedures.take(5) }
        val questions = mutableListOf<QuizQuestion>()

        pool.shuffled().forEach { proc ->
            if (questions.size >= count) return@forEach
            proc.steps.flatMap { it.checks }.randomOrNull()?.let { check ->
                val options = listOf(check, "Не требуется", "Только в AUT", "Игнорировать").shuffled()
                questions.add(QuizQuestion(
                    question = "Что важно проверить в процедуре «${proc.title}»?",
                    options = options,
                    correctIndex = options.indexOf(check),
                    procedureId = proc.id
                ))
            }
            proc.steps.flatMap { it.legend }.randomOrNull()?.let { leg ->
                val fake = listOf("Не используется", "Только softkey", "Опционально")
                val options = (listOf(leg.desc) + fake).shuffled()
                questions.add(QuizQuestion(
                    question = "Что означает «${leg.title}»?",
                    options = options,
                    correctIndex = options.indexOf(leg.desc),
                    procedureId = proc.id
                ))
            }
        }
        return questions.take(count)
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) (score * 100 / total) else 0
        val level = when {
            pct >= 90 && completedIds.size >= 5 -> "Продвинутый"
            pct >= 70 -> "Базовый+"
            else -> "Начальный"
        }
        return "Учебный сертификат WeldGuide Pro\nУровень: $level\nПройдено процедур: ${completedIds.size}\nКвиз: $score/$total ($pct%)\nСерия: $streak дней\n\nНе заменяет официальное обучение KUKA."
    }

    // ---------- SM-2 ----------
    fun updateSm2(ease: Double, quality: Int): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        val newEase = (ease + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))).coerceAtLeast(1.3)
        val interval = when {
            q < 3 -> 1
            else -> (ease * q).toInt().coerceAtLeast(1)
        }
        return newEase to interval
    }
}
