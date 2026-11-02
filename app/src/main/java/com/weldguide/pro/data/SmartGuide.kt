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
        "steel" to 35.0, "stainless" to 32.0, "duplex" to 30.0, "aluminum" to 28.0,
        "hsla" to 33.0, "galvanized" to 34.0, "cast" to 30.0, "copper" to 40.0,
        "titanium" to 25.0, "nickel" to 30.0, "magnesium" to 26.0, "inconel" to 29.0,
        "brass" to 38.0, "monel" to 31.0, "hastelloy" to 28.0, "carbon" to 36.0,
        "tool" to 34.0, "zircon" to 22.0, "tantalum" to 24.0, "cobalt" to 32.0,
        "bronze" to 40.0, "invar" to 36.0, "maraging" to 34.0, "superalloy" to 30.0,
        "austenitic" to 31.0, "ferritic" to 34.0
    )

    private val gasMap = mapOf(
        "MIG" to "Ar+CO2 80/20 or 90/10 (steel); 100% Ar (Al)",
        "TIG" to "100% Ar or Ar+He",
        "FCAW" to "CO2 or Ar+CO2",
        "SAW" to "none (flux)"
    )

    private val synonyms = mapOf(
        "пористость" to listOf("porosity", "310", "газ", "влажность"),
        "трещина" to listOf("crack", "cold crack", "hot crack", "водород"),
        "подрез" to listOf("undercut"),
        "tcp" to listOf("106", "калибровка"),
        "проволока" to listOf("wire feed", "подача"),
        "непровар" to listOf("lack of fusion", "incomplete fusion"),
        "брызги" to listOf("spatter"),
        "искажение" to listOf("distortion", "warpage")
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
        var current = (thicknessMm * ampPer * 0.92).roundToInt()
        current = when (position.lowercase()) {
            "vertical", "overhead" -> (current * 0.82).roundToInt()
            "horizontal" -> (current * 0.90).roundToInt()
            else -> current
        }
        if (jointType.lowercase() == "fillet") current = (current * 1.12).roundToInt()
        if (jointType.lowercase() == "lap") current = (current * 1.05).roundToInt()
        current = max(40, min(450, current))

        val voltage = when (process.uppercase()) {
            "MIG", "FCAW" -> 14.5 + current * 0.042
            "TIG" -> 10.5 + current * 0.032
            "SAW" -> 21.0 + current * 0.028
            else -> 16.5 + current * 0.038
        }.let { (it * 10).roundToInt() / 10.0 }

        val wfs = when (process.uppercase()) {
            "MIG", "FCAW" -> (current * 0.85 / (wireDiaMm * wireDiaMm) * 1.15).roundToInt()
            else -> 0
        }

        // Improved HI: approximate travel speed 250-350 mm/min depending on position
        val travelMmMin = when (position.lowercase()) {
            "vertical", "overhead" -> 180.0
            "horizontal" -> 250.0
            else -> 320.0
        }
        val hi = (voltage * current * 60.0) / (travelMmMin * 1000.0) // kJ/mm

        val risk = when {
            thicknessMm > 15 && material in listOf("steel", "hsla", "carbon", "maraging") -> 65
            material in listOf("aluminum", "titanium", "magnesium") -> 45
            material in listOf("invar", "superalloy") -> 50
            else -> 28
        }

        val preheat = if (thicknessMm > 12 && material in listOf("steel", "hsla", "cast", "invar", "maraging"))
            "Рекомендуется преднагрев 120-180°C для толстого металла (особенно min_crack)." else ""

        val multi = if (thicknessMm > 6) "Многопроходная: корень на 70-80% тока, затем заполнение." else ""

        val predictive = if (hi > 1.5) "Высокий HI — риск искажений и трещин. Рассмотрите min_HI." else "HI в безопасном диапазоне."

        return WeldParams(
            process = process.uppercase(),
            currentA = "$current A",
            voltageV = "${voltage} V",
            gas = gasMap[process.uppercase()] ?: "Ar",
            wireSpeed = if (wfs > 0) "$wfs m/min" else "N/A",
            notes = "Учебный ориентир для $material ${thicknessMm}мм, $position, $jointType. Не заменяет WPS.",
            heatInputNote = "HI ≈ ${"%.2f".format(hi)} кДж/мм (при ~${travelMmMin.toInt()} мм/мин).",
            travelSpeedNote = "Рекомендуемая скорость ~${(travelMmMin / 10).toInt()} см/мин для позиции $position.",
            stickOutNote = "Вылет 12-18 мм для MIG/FCAW.",
            gasFlowNote = "Расход газа 12-20 л/мин (выше для Al).",
            polarityNote = if (process.uppercase() == "MIG") "DCEP (обратная) для стали; DCEN для некоторых Al." else "DCEN или AC (TIG).",
            adjustmentHint = "Начинайте с середины, корректируйте по форме ванны и проплавлению.",
            pulseNote = if (process.uppercase() in listOf("MIG", "TIG") && thicknessMm < 5) "Импульсный режим снижает HI и брызги на тонком." else "",
            confidence = "88-96%",
            multiPassNote = multi,
            riskScore = risk,
            preheatNote = preheat,
            efficiencyNote = "Арковая эффективность ~75-90%.",
            predictiveTips = predictive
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
                "Средняя", 83, listOf("Низкий ток", "Высокая скорость", "Неправильный угол"),
                listOf("Ток", "Скорость", "Подготовка кромок"),
                "Увеличьте ток или снизьте скорость, правильный угол горелки.",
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
            "Для алюминия — импульсный MIG + 100% Ar, короткий вылет.",
            "Преднагрев критичен для толстой стали, invar и maraging при цели min_crack.",
            "TCP калибровка — основа точности робота. Делайте её перед сменой инструмента.",
            "Контролируйте HI для минимизации искажений и трещин.",
            "Bronze, invar и superalloy требуют особого внимания к тепловложению и защитному газу.",
            "Для max_penetration используйте выше ток и ниже скорость, но следите за прожогом."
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
