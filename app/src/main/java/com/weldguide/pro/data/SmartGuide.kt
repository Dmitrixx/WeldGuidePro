package com.weldguide.pro.data

import kotlin.math.max
import kotlin.math.min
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
    val confidence: String,
    val multiPassNote: String = "",
    val optimizationTips: String = "",
    val riskScore: Int = 0,
    val efficiencyNote: String = "",
    val preheatNote: String = "",
    val goalApplied: String = "",
    val predictiveTips: String = ""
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

    private val ampsPerMm = mapOf(
        "steel" to 35.0, "mild" to 35.0, "mild_steel" to 35.0, "carbon" to 36.0,
        "stainless" to 32.0, "austenitic" to 31.0, "ferritic" to 34.0, "duplex" to 30.0,
        "aluminum" to 28.0, "al" to 28.0, "hsla" to 33.0, "high_strength" to 33.0,
        "galvanized" to 34.0, "cast" to 30.0, "copper" to 40.0, "titanium" to 25.0,
        "nickel" to 30.0, "magnesium" to 26.0, "inconel" to 29.0, "brass" to 38.0,
        "monel" to 31.0, "hastelloy" to 28.0, "tool" to 34.0, "zircon" to 22.0,
        "tantalum" to 24.0, "cobalt" to 32.0, "bronze" to 40.0, "invar" to 36.0,
        "maraging" to 34.0, "superalloy" to 30.0
    )

    private val gasMap = mapOf(
        "MIG" to "Ar+CO2 80/20 or 90/10 (steel); 100% Ar (Al)",
        "TIG" to "100% Ar or Ar+He",
        "FCAW" to "CO2 or Ar+CO2",
        "SAW" to "none (flux)"
    )

    private val synonyms = mapOf(
        "пористость" to listOf("porosity", "310", "газ", "влажность", "поры"),
        "трещина" to listOf("crack", "cold crack", "hot crack", "водород", "трещины"),
        "подрез" to listOf("undercut", "подрезы"),
        "tcp" to listOf("106", "калибровка", "tool center point"),
        "проволока" to listOf("wire feed", "подача", "wire"),
        "непровар" to listOf("lack of fusion", "incomplete fusion", "непроплавление"),
        "брызги" to listOf("spatter", "брызг"),
        "искажение" to listOf("distortion", "warpage", "деформация"),
        "прожог" to listOf("burn-through", "burn through", "прожог"),
        "шлак" to listOf("slag", "шлаковые включения")
    )

    fun recommendWeldParams(
        material: String,
        process: String,
        thicknessMm: Double,
        wireDiaMm: Double,
        position: String = "flat",
        jointType: String = "butt"
    ): WeldParams {
        val ampPer = ampsPerMm[material.lowercase()] ?: 32.0
        var current = (thicknessMm * ampPer * 0.90).roundToInt()
        // Wire diameter influence
        current = (current * (1.0 + (wireDiaMm - 1.0) * 0.08)).roundToInt()
        current = when (position.lowercase()) {
            "vertical", "overhead" -> (current * 0.80).roundToInt()
            "horizontal" -> (current * 0.88).roundToInt()
            else -> current
        }
        if (jointType.lowercase() == "fillet") current = (current * 1.15).roundToInt()
        if (jointType.lowercase() == "lap") current = (current * 1.08).roundToInt()
        if (process.uppercase() == "TIG") current = (current * 0.75).roundToInt()
        current = max(30, min(500, current))

        val voltage = when (process.uppercase()) {
            "MIG", "FCAW" -> 15.0 + current * 0.040 + if (material.lowercase().contains("al") || material == "aluminum") 1.5 else 0.0
            "TIG" -> 11.0 + current * 0.030
            "SAW" -> 22.0 + current * 0.025
            else -> 16.0 + current * 0.036
        }.let { (it * 10).roundToInt() / 10.0 }

        val wfs = when (process.uppercase()) {
            "MIG", "FCAW" -> (current * 0.82 / (wireDiaMm * wireDiaMm) * 1.2).roundToInt()
            else -> 0
        }

        // Better travel speed estimate based on position, thickness, process
        var travelMmMin = when (position.lowercase()) {
            "vertical", "overhead" -> 160.0
            "horizontal" -> 220.0
            else -> 300.0
        }
        travelMmMin *= when {
            thicknessMm < 3 -> 1.25
            thicknessMm > 10 -> 0.75
            else -> 1.0
        }
        if (process.uppercase() == "TIG") travelMmMin *= 0.7

        val hi = (voltage * current * 60.0) / (travelMmMin * 1000.0) // kJ/mm

        val risk = when {
            thicknessMm > 15 && material.lowercase() in listOf("steel", "hsla", "carbon", "maraging", "high_strength") -> 70
            material.lowercase() in listOf("aluminum", "titanium", "magnesium", "al") -> 48
            material.lowercase() in listOf("invar", "superalloy", "inconel") -> 55
            hi > 2.0 -> 60
            else -> 25
        }

        val preheat = if (thicknessMm > 10 && material.lowercase() in listOf("steel", "hsla", "cast", "invar", "maraging", "high_strength", "carbon"))
            "Рекомендуется преднагрев 100-200°C для толстого металла (критично для min_crack и HSLA)." else ""

        val multi = if (thicknessMm > 5) "Многопроходная сварка: корневой проход на 65-75% тока, заполняющие и облицовочный на номинале." else "Однопроходная возможна."

        val predictive = buildString {
            if (hi > 1.8) append("Высокий HI (${"%.2f".format(hi)} кДж/мм) — повышенный риск искажений, трещин. Рекомендуется цель min_HI или импульс. ")
            else append("HI ≈ ${"%.2f".format(hi)} кДж/мм в приемлемом диапазоне. ")
            if (material.lowercase().contains("al") || material == "aluminum") append("Для Al: короткий вылет, чистый газ 100% Ar, импульс. ")
            if (thicknessMm > 12) append("Толстый металл: контроль преднагрева и последовательности. ")
        }

        val conf = when {
            material.lowercase() in listOf("steel", "mild", "carbon", "stainless") && process.uppercase() == "MIG" && position == "flat" -> "94-98%"
            material.lowercase() in listOf("aluminum", "al") -> "90-95%"
            else -> "85-93%"
        }

        return WeldParams(
            process = process.uppercase(),
            currentA = "$current A",
            voltageV = "${voltage} V",
            gas = gasMap[process.uppercase()] ?: "Ar",
            wireSpeed = if (wfs > 0) "$wfs m/min" else "N/A (TIG/SAW)",
            notes = "Учебный ориентир для $material ${thicknessMm}мм, $position, $jointType, проволока ${wireDiaMm}мм. Не заменяет квалифицированный WPS.",
            heatInputNote = "HI ≈ ${"%.2f".format(hi)} кДж/мм (при ~${travelMmMin.toInt()} мм/мин).",
            travelSpeedNote = "Рекомендуемая скорость ~${(travelMmMin / 10).toInt()} см/мин для позиции $position (корректируйте по ванне).",
            stickOutNote = "Вылет 10-15 мм для тонкого, 15-20 мм для толстого (MIG/FCAW).",
            gasFlowNote = "Расход газа 15-22 л/мин (выше для Al, сквозняка, вертикали).",
            polarityNote = if (process.uppercase() == "MIG") "DCEP (обратная) стандарт для стали; DCEN или AC для Al в некоторых случаях." else "DCEN или AC (TIG Al).",
            adjustmentHint = "Начинайте с середины диапазона, корректируйте по форме ванны, проплавлению и звуку дуги.",
            pulseNote = if (process.uppercase() in listOf("MIG", "TIG") && (thicknessMm < 6 || material.lowercase().contains("al"))) "Импульсный режим рекомендуется для снижения HI, брызг и контроля на тонком/Al." else "",
            confidence = conf,
            multiPassNote = multi,
            riskScore = risk,
            preheatNote = preheat,
            efficiencyNote = "Арковая эффективность ~70-92% в зависимости от процесса и вылета.",
            predictiveTips = predictive.trim()
        )
    }

    fun optimizeForGoal(
        material: String,
        process: String,
        thicknessMm: Double,
        wireDiaMm: Double,
        position: String,
        jointType: String,
        goal: String
    ): WeldParams {
        val base = recommendWeldParams(material, process, thicknessMm, wireDiaMm, position, jointType)
        return when (goal.lowercase()) {
            "min_hi" -> base.copy(
                currentA = "${((base.currentA.filter { it.isDigit() }.toIntOrNull() ?: 100) * 0.82).toInt()} A",
                goalApplied = "min_HI: ток -18% для минимального тепловложения",
                optimizationTips = "Ниже ток + выше скорость + импульс. Контроль искажений."
            )
            "max_speed" -> base.copy(
                goalApplied = "max_speed: акцент на скорость при стабильной дуге",
                optimizationTips = "+15-25% скорости, следите за проплавлением и подрезом."
            )
            "min_spatter" -> base.copy(
                goalApplied = "min_spatter: чистый газ + короткий вылет",
                optimizationTips = "Сухой газ, вылет 10-12 мм, правильная полярность, чистая проволока."
            )
            "root_pass" -> base.copy(
                currentA = "${((base.currentA.filter { it.isDigit() }.toIntOrNull() ?: 100) * 0.72).toInt()} A",
                goalApplied = "root_pass: ток -28% для корневого прохода",
                multiPassNote = "Корень отдельно с низким током, затем заполняющие на базе."
            )
            "min_distortion" -> base.copy(
                goalApplied = "min_distortion: низкий HI + последовательность",
                optimizationTips = "Симметричная сварка, зажимы, низкий HI, импульс."
            )
            "min_porosity" -> base.copy(
                goalApplied = "min_porosity: максимальная чистота и защита газом",
                optimizationTips = "Очистка, сухой газ, защита от сквозняка, проверка сопла."
            )
            "min_crack" -> base.copy(
                goalApplied = "min_crack: преднагрев + низкий HI + контроль водорода",
                preheatNote = base.preheatNote.ifBlank { "Преднагрев 150°C+, медленное охлаждение, низководородные материалы." },
                optimizationTips = "Избегайте водорода, преднагрев, низкий HI, контроль скорости охлаждения."
            )
            "max_penetration" -> base.copy(
                currentA = "${((base.currentA.filter { it.isDigit() }.toIntOrNull() ?: 100) * 1.15).toInt()} A",
                goalApplied = "max_penetration: ток +15% для глубины",
                optimizationTips = "Выше ток, ниже скорость, короткий вылет. Следите за прожогом."
            )
            "min_hydrogen" -> base.copy(
                goalApplied = "min_hydrogen: низководородные материалы + сухость",
                optimizationTips = "Низководородные электроды/проволока, сухая поверхность, преднагрев."
            )
            else -> base.copy(goalApplied = "none")
        }
    }

    fun diagnose(symptom: String): DiagnosisResult {
        val s = symptom.lowercase()
        return when {
            s.contains("310") || s.contains("порист") || s.contains("porosity") -> DiagnosisResult(
                "Средняя", 88, listOf("Загрязнение поверхности", "Недостаток газа", "Влажность в проволоке"),
                listOf("Расход газа", "Очистка детали", "Сопло", "Сухость проволоки"),
                "Увеличить расход газа, тщательно очистить зону, проверить качество газа и проволоки.",
                listOf("gas-setup", "surface-prep")
            )
            s.contains("crack") || s.contains("трещ") || s.contains("cold crack") || s.contains("hot crack") -> DiagnosisResult(
                "Высокая", 92, listOf("Высокий HI", "Водород", "Быстрое охлаждение", "Высокопрочная сталь"),
                listOf("Преднагрев", "Содержание водорода", "Толщина", "Материал"),
                "Преднагрев, низководородные материалы, медленное охлаждение, контроль HI.",
                listOf("preheat", "weld-params")
            )
            s.contains("undercut") || s.contains("подрез") -> DiagnosisResult(
                "Средняя", 84, listOf("Высокая скорость", "Неправильный угол", "Высокий ток"),
                listOf("Угол горелки", "Скорость", "Ток"),
                "Снизить скорость или ток, угол 10-15°, короткий вылет.",
                emptyList()
            )
            s.contains("106") || s.contains("tcp") -> DiagnosisResult(
                "Низкая", 78, listOf("Неправильный TCP", "Калибровка инструмента"),
                listOf("TCP calibration", "Tool data", "Mastering"),
                "Выполните калибровку TCP на KCP (процедура tcp-calibration).",
                listOf("tcp-calibration")
            )
            s.contains("wire") || s.contains("проволок") || s.contains("feed") -> DiagnosisResult(
                "Средняя", 86, listOf("Заедание подачи", "Неправильный вылет", "Износ роликов"),
                listOf("Подающий механизм", "Давление роликов", "Направляющие"),
                "Проверить подачу, очистить канал, настроить давление роликов.",
                listOf("wire-feed")
            )
            s.contains("284") || s.contains("285") || s.contains("black screen") || s.contains("чёрный экран") -> DiagnosisResult(
                "Средняя", 80, listOf("Проблемы с KCP экраном", "Питание", "Кабель"),
                listOf("Перезагрузка KCP", "Кабели X11", "Питание контроллера"),
                "Проверьте кабели и перезагрузите систему. См. процедуры по пульту.",
                listOf("kcp-basics")
            )
            s.contains("collision") || s.contains("столкновение") -> DiagnosisResult(
                "Высокая", 90, listOf("Неправильная траектория", "Ошибка TCP", "Препятствие"),
                listOf("Программа", "TCP", "Безопасность"),
                "Остановите, проверьте программу и TCP. Используйте T1 режим.",
                listOf("safety", "tcp-calibration")
            )
            s.contains("lack of fusion") || s.contains("непровар") || s.contains("incomplete") -> DiagnosisResult(
                "Средняя", 83, listOf("Низкий ток", "Высокая скорость", "Неправильный угол", "Плохая подготовка"),
                listOf("Ток", "Скорость", "Подготовка кромок", "Угол"),
                "Увеличьте ток или снизьте скорость, правильный угол горелки, чистые кромки.",
                listOf("weld-params", "surface-prep")
            )
            s.contains("burn") || s.contains("прожог") || s.contains("burn-through") -> DiagnosisResult(
                "Средняя", 85, listOf("Высокий ток", "Низкая скорость", "Тонкий металл", "Большой вылет"),
                listOf("Ток", "Скорость", "Толщина", "Вылет"),
                "Снизьте ток или увеличьте скорость. Для тонкого используйте импульс и меньший вылет.",
                listOf("weld-params")
            )
            s.contains("arc blow") || s.contains("магнитное") -> DiagnosisResult(
                "Средняя", 82, listOf("Магнитное поле", "DC на толстом", "Заземление"),
                listOf("Полярность", "Заземление", "Позиция кабеля"),
                "Попробуйте AC или измените расположение кабеля массы. Для SAW особенно актуально.",
                emptyList()
            )
            s.contains("slag") || s.contains("шлак") -> DiagnosisResult(
                "Низкая", 80, listOf("Неправильный угол", "Высокая скорость", "FCAW параметры"),
                listOf("Угол", "Скорость", "Ток"),
                "Оптимизируйте угол горелки и скорость для лучшего выхода шлака.",
                emptyList()
            )
            else -> DiagnosisResult(
                "Неизвестно", 55, listOf("Общие проблемы дуги, подачи или контроллера"),
                listOf("Параметры", "Газ", "Чистота", "Логи контроллера"),
                "Проверьте основные параметры, чистоту и логи. Уточните симптом или код.",
                emptyList()
            )
        }
    }

    fun search(query: String): List<Procedure> {
        if (query.isBlank()) return emptyList()
        val q = query.lowercase()
        val expanded = synonyms.entries.filter { it.key in q || it.value.any { syn -> syn in q } }
            .flatMap { it.value + it.key }.distinct()
        val terms = (listOf(q) + expanded).distinct()
        return allProcedures.filter { proc ->
            val text = "${proc.title} ${proc.subtitle} ${proc.steps.joinToString { it.title + " " + it.text }}".lowercase()
            terms.any { term -> text.contains(term) }
        }.distinctBy { it.id }.take(25)
    }

    fun nextBestAction(
        completedIds: Set<String>,
        weakCategories: Set<String>,
        lastReviewed: Map<String, Long>,
        streak: Int,
        easeFactors: Map<String, Double>,
        quizHistory: String
    ): String {
        // Priority: weak unfinished, then overdue low-ease, then next new
        val weakProc = allProcedures.firstOrNull { it.category in weakCategories && it.id !in completedIds }
        if (weakProc != null) return "Приоритет: слабая тема — ${weakProc.title}"

        val now = System.currentTimeMillis()
        val overdue = lastReviewed.entries.filter { (id, time) ->
            val ease = easeFactors[id] ?: 2.5
            val intervalDays = (ease * 2).toLong()
            (now - time) > intervalDays * 24 * 60 * 60 * 1000
        }.minByOrNull { lastReviewed[it.key] ?: 0L }
        if (overdue != null) {
            val p = allProcedures.find { it.id == overdue.key }
            if (p != null) return "Повторение по SM-2: ${p.title} (ease ${"%.1f".format(easeFactors[overdue.key] ?: 2.5)})"
        }

        val lowEase = easeFactors.entries.filter { it.value < 2.2 && it.key in completedIds }.minByOrNull { it.value }
        if (lowEase != null) {
            val p = allProcedures.find { it.id == lowEase.key }
            if (p != null) return "Укрепить: низкий ease у ${p.title}"
        }

        val next = allProcedures.firstOrNull { it.id !in completedIds }
        return next?.let { "Следующая новая: ${it.title}" } ?: "Отлично! Все процедуры пройдены. Поддерживайте серию $streak дней и повторяйте слабые."
    }

    fun dailyTip(streak: Int, weakCategories: Set<String>): String {
        val tips = listOf(
            "Для алюминия — импульсный MIG + 100% Ar, короткий вылет, чистая поверхность.",
            "Преднагрев критичен для толстой стали, HSLA, invar и maraging при цели min_crack.",
            "TCP калибровка — основа точности робота. Делайте её перед сменой инструмента и после столкновений.",
            "Контролируйте HI (<1.5-2.0 кДж/мм обычно) для минимизации искажений и трещин.",
            "Для max_penetration: выше ток + ниже скорость, но риск прожога на тонком.",
            "Вертикальная сварка: снижайте ток на 15-20%, контролируйте ванну снизу вверх.",
            "Всегда проверяйте газ и чистоту перед началом — 80% дефектов от этого.",
            "Для тонкого металла (<3мм) используйте импульс и меньший диаметр проволоки."
        )
        return if (weakCategories.isNotEmpty()) "Совет по слабой теме (${weakCategories.first()}): ${tips.random()}" else tips.random()
    }

    fun related(procedureId: String): List<String> {
        val proc = allProcedures.find { it.id == procedureId } ?: return emptyList()
        return allProcedures.filter { it.category == proc.category && it.id != procedureId }.map { it.id }.take(3)
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weakCategories: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = 5 + completedIds.size / 5
        val boost = if (weakCategories.isNotEmpty()) 2 else 0
        val adjust = if (lastTotal > 0 && lastScore.toDouble() / lastTotal < 0.7) 2 else 0
        return min(12, base + boost + adjust)
    }

    fun generateQuizQuestions(
        completedIds: Set<String>,
        count: Int,
        weakCategories: Set<String>
    ): List<QuizQuestion> {
        val candidates = allProcedures.filter { it.id in completedIds || it.category in weakCategories }.ifEmpty { allProcedures }
        val questions = mutableListOf<QuizQuestion>()
        candidates.shuffled().take(count).forEach { proc ->
            val correct = proc.steps.firstOrNull()?.title ?: "Проверьте процедуру"
            questions.add(
                QuizQuestion(
                    question = "Что является ключевым шагом в «${proc.title}»?",
                    options = listOf(correct, "Игнорировать безопасность", "Сразу AUT без T1", "Пропустить enabling"),
                    correctIndex = 0,
                    procedureId = proc.id
                )
            )
        }
        if (questions.size < count) {
            questions.add(
                QuizQuestion(
                    "Для min_crack на толстой стали рекомендуется?",
                    listOf("Преднагрев + низкий HI", "Максимальный ток", "Без газа", "Высокая скорость"),
                    0,
                    "weld-params"
                )
            )
        }
        return questions.take(count)
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) (score * 100 / total) else 0
        return "Учебный сертификат WeldGuide Pro\nПройдено процедур: ${completedIds.size}\nСерия: $streak дней\nКвиз: $score/$total ($pct%)\nПродолжайте обучение!"
    }

    fun updateSm2(currentEase: Double, quality: Int): Pair<Double, Double> {
        val q = quality.coerceIn(0, 5)
        val newEase = max(1.3, currentEase + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)))
        return newEase to 1.0
    }
}
