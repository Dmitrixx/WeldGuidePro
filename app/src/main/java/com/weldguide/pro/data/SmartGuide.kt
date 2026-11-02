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
    val goalApplied: String = ""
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
        "steel" to 35.0, "stainless" to 32.0, "duplex" to 30.0, "aluminum" to 28.0,
        "hsla" to 33.0, "galvanized" to 34.0, "cast" to 30.0, "copper" to 40.0,
        "titanium" to 25.0, "nickel" to 30.0, "magnesium" to 26.0, "inconel" to 29.0,
        "brass" to 38.0, "monel" to 31.0, "hastelloy" to 28.0, "carbon" to 36.0,
        "tool" to 34.0, "zircon" to 22.0, "tantalum" to 24.0, "cobalt" to 32.0,
        "bronze" to 40.0, "invar" to 36.0
    )

    private val gasMap = mapOf(
        "MIG" to "Ar+CO2 80/20 or 90/10",
        "TIG" to "100% Ar or Ar+He",
        "FCAW" to "CO2 or Ar+CO2",
        "SAW" to "none (flux)"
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
        var current = (thicknessMm * ampPer * 0.9).roundToInt()
        current = when (position.lowercase()) {
            "vertical", "overhead" -> (current * 0.85).roundToInt()
            "horizontal" -> (current * 0.92).roundToInt()
            else -> current
        }
        if (jointType.lowercase() == "fillet") current = (current * 1.1).roundToInt()
        current = max(40, min(400, current))

        val voltage = when (process.uppercase()) {
            "MIG", "FCAW" -> 14.0 + current * 0.045
            "TIG" -> 10.0 + current * 0.035
            "SAW" -> 20.0 + current * 0.03
            else -> 16.0 + current * 0.04
        }.let { (it * 10).roundToInt() / 10.0 }

        val wfs = when (process.uppercase()) {
            "MIG", "FCAW" -> (current * 0.8 / (wireDiaMm * wireDiaMm) * 1.2).roundToInt()
            else -> 0
        }

        val hi = (voltage * current * 0.06) / max(1.0, thicknessMm * 10)
        val risk = when {
            thicknessMm > 12 && material in listOf("steel", "hsla", "carbon") -> 55
            material in listOf("aluminum", "titanium", "magnesium") -> 40
            else -> 25
        }

        val preheat = if (thicknessMm > 10 && material in listOf("steel", "hsla", "cast", "invar"))
            "Рекомендуется преднагрев 100-150°C для толстого металла." else ""

        val multi = if (thicknessMm > 8) "Многопроходная сварка: корневой проход на меньшем токе." else ""

        return WeldParams(
            process = process.uppercase(),
            currentA = "$current A",
            voltageV = "${voltage} V",
            gas = gasMap[process.uppercase()] ?: "Ar",
            wireSpeed = if (wfs > 0) "$wfs m/min" else "N/A",
            notes = "Ориентир для $material, толщина ${thicknessMm}мм, $position, $jointType. Не WPS.",
            heatInputNote = "Примерный HI ≈ ${"%.1f".format(hi)} кДж/мм (учебно).",
            travelSpeedNote = "Скорость 20-40 см/мин в зависимости от позиции.",
            stickOutNote = "Вылет 10-15 мм для MIG.",
            gasFlowNote = "Расход газа 10-18 л/мин.",
            polarityNote = if (process.uppercase() == "MIG") "DCEP (обратная) обычно." else "DCEN или AC.",
            adjustmentHint = "Начинайте с середины диапазона, корректируйте по ванне.",
            pulseNote = if (process.uppercase() in listOf("MIG", "TIG") && thicknessMm < 4) "Рассмотрите импульсный режим для тонкого." else "",
            confidence = "85-92%",
            multiPassNote = multi,
            riskScore = risk,
            preheatNote = preheat,
            efficiencyNote = "Эффективность ~70-85% для дуговых процессов."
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
                currentA = "${((base.currentA.filter { it.isDigit() }.toIntOrNull() ?: 100) * 0.85).toInt()} A",
                goalApplied = "min_HI: снижен ток для меньшего тепловложения",
                optimizationTips = "Ниже ток, выше скорость, контроль искажений."
            )
            "max_speed" -> base.copy(
                goalApplied = "max_speed: повышенная скорость при стабильной дуге",
                optimizationTips = "Увеличьте скорость на 20%, следите за проплавлением."
            )
            "min_spatter" -> base.copy(
                goalApplied = "min_spatter: оптимизация газа и вылета",
                optimizationTips = "Чистый газ, короткий вылет, правильная полярность."
            )
            "root_pass" -> base.copy(
                currentA = "${((base.currentA.filter { it.isDigit() }.toIntOrNull() ?: 100) * 0.75).toInt()} A",
                goalApplied = "root_pass: пониженный ток для корня",
                multiPassNote = "Корневой проход отдельно, затем заполняющие."
            )
            "min_distortion" -> base.copy(
                goalApplied = "min_distortion: низкий HI + последовательность",
                optimizationTips = "Симметричная сварка, зажимы, низкий HI."
            )
            "min_porosity" -> base.copy(
                goalApplied = "min_porosity: чистая поверхность, газ",
                optimizationTips = "Очистка, сухой газ, защита от сквозняка."
            )
            "min_crack" -> base.copy(
                goalApplied = "min_crack: преднагрев + низкий HI + медленное охлаждение",
                preheatNote = base.preheatNote.ifBlank { "Преднагрев 150°C+, контролируемое охлаждение." },
                optimizationTips = "Избегайте водорода, преднагрев, низкий HI."
            )
            else -> base.copy(goalApplied = "none")
        }
    }

    fun diagnose(symptom: String): DiagnosisResult {
        val s = symptom.lowercase()
        return when {
            s.contains("310") || s.contains("порист") || s.contains("porosity") -> DiagnosisResult(
                "Средняя", 85, listOf("Загрязнение поверхности", "Недостаток газа", "Влажность"),
                listOf("Проверить расход газа", "Очистить деталь", "Проверить сопло"),
                "Увеличить расход газа, очистить зону сварки, проверить чистоту проволоки.",
                listOf("gas-setup", "surface-prep")
            )
            s.contains("crack") || s.contains("трещ") || s.contains("cold crack") -> DiagnosisResult(
                "Высокая", 90, listOf("Высокий HI", "Водород", "Быстрое охлаждение", "Высокопрочная сталь"),
                listOf("Проверить преднагрев", "Содержание водорода", "Толщина"),
                "Преднагрев, низководородные материалы, медленное охлаждение, контроль HI.",
                listOf("preheat", "weld-params")
            )
            s.contains("undercut") || s.contains("подрез") -> DiagnosisResult(
                "Средняя", 80, listOf("Высокая скорость", "Неправильный угол", "Высокий ток"),
                listOf("Угол горелки", "Скорость", "Ток"),
                "Снизить скорость или ток, правильный угол 10-15°.",
                emptyList()
            )
            s.contains("106") || s.contains("tcp") -> DiagnosisResult(
                "Низкая", 75, listOf("Неправильный TCP", "Калибровка"),
                listOf("Проверить TCP", "Tool data"),
                "Выполнить калибровку TCP на KCP.",
                listOf("tcp-calibration")
            )
            s.contains("wire") || s.contains("проволок") -> DiagnosisResult(
                "Средняя", 82, listOf("Заедание подачи", "Неправильный вылет", "Ролики"),
                listOf("Подающий механизм", "Давление роликов", "Направляющие"),
                "Проверить подачу, очистить канал, настроить давление.",
                listOf("wire-feed")
            )
            else -> DiagnosisResult(
                "Неизвестно", 50, listOf("Общие проблемы дуги или подачи"),
                listOf("Параметры", "Газ", "Чистота"),
                "Проверьте основные параметры и чистоту. Уточните симптом.",
                emptyList()
            )
        }
    }

    fun search(query: String): List<Procedure> {
        if (query.isBlank()) return emptyList()
        val q = query.lowercase()
        return allProcedures.filter { proc ->
            proc.title.lowercase().contains(q) || proc.subtitle.lowercase().contains(q) ||
            proc.steps.any { it.title.lowercase().contains(q) || it.text.lowercase().contains(q) }
        }.take(20)
    }

    fun nextBestAction(
        completedIds: Set<String>,
        weakCategories: Set<String>,
        lastReviewed: Map<String, Long>,
        streak: Int,
        easeFactors: Map<String, Double>,
        quizHistory: String
    ): String {
        val weakProc = allProcedures.firstOrNull { it.category in weakCategories && it.id !in completedIds }
        if (weakProc != null) return "Повторите слабую тему: ${weakProc.title}"
        val lowEase = easeFactors.entries.filter { it.value < 2.0 }.minByOrNull { it.value }
        if (lowEase != null) {
            val p = allProcedures.find { it.id == lowEase.key }
            if (p != null) return "Низкий ease: повторите ${p.title}"
        }
        val next = allProcedures.firstOrNull { it.id !in completedIds }
        return next?.let { "Следующая процедура: ${it.title}" } ?: "Все процедуры пройдены! Поддерживайте серию $streak дней."
    }

    fun dailyTip(streak: Int, weakCategories: Set<String>): String {
        val tips = listOf(
            "Для алюминия используйте импульсный MIG и чистый Ar.",
            "Преднагрев критичен для толстой стали и invar для min_crack.",
            "TCP калибровка — основа точности робота.",
            "Контролируйте HI для минимизации искажений.",
            "Bronze и invar требуют особого внимания к тепловложению."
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
