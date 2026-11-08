package com.weldguide.pro.data

import kotlin.math.*
import java.time.LocalDate
import java.time.ZoneId

/**
 * Maximally intelligent guide for welding procedures, parameter calculation,
 * defect diagnostics, spaced repetition, and adaptive learning.
 */
object SmartGuide {

    // ── Materials ────────────────────────────────────────────────
    data class Material(
        val id: String,
        val name: String,
        val thermalConductivity: Double, // relative
        val meltingPoint: Int,
        val preheatSensitive: Boolean = false
    )

    val materials = mapOf(
        "mild_steel" to Material("mild_steel", "Углеродистая сталь", 1.0, 1500),
        "stainless" to Material("stainless", "Нержавеющая", 0.4, 1400, true),
        "aluminum" to Material("aluminum", "Алюминий", 4.0, 660),
        "cast_iron" to Material("cast_iron", "Чугун", 1.2, 1200, true),
        "copper" to Material("copper", "Медь", 6.0, 1085),
        "titanium" to Material("titanium", "Титан", 0.3, 1668, true)
    )

    enum class JointType { BUTT, FILLET, LAP, EDGE, CORNER }
    enum class WeldPosition { PA, PB, PC, PD, PE, PF, PG }

    data class WeldParams(
        val process: String,
        val pulsed: Boolean = false,
        val current: Int,
        val voltage: Double,
        val wfs: String,
        val travelSpeed: Double, // mm/s
        val arcEnergy: Double,
        val heatInput: Double,
        val depositionRate: Double,
        val wireDiameter: Double,
        val passesEstimate: Int,
        val riskScore: Int,
        val coolingRate: String,
        val hardnessRisk: String,
        val polarity: String,
        val gas: String,
        val gasFlow: String,
        val filler: String,
        val stickout: Int,
        val preheatTemp: Int? = null,
        val interpassTemp: Int? = null,
        val workAngle: String,
        val travelAngle: String,
        val sequenceTip: String? = null,
        val multiPass: Boolean = false,
        val tips: List<String> = emptyList()
    )

    data class Diagnosis(
        val defect: String,
        val probability: Int,
        val causes: List<String>,
        val fixes: List<String>
    )

    data class QuizQuestion(
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val procedureId: String
    )

    // ── Search ─────────────────────────────────────────────────────
    fun fuzzyMatch(query: String, text: String): Boolean {
        if (query.isBlank()) return true
        val q = query.lowercase().trim()
        val t = text.lowercase()
        return t.contains(q) || q.split(" ").all { t.contains(it) }
    }

    // ── Spaced repetition (SM-2) ─────────────────────────────────────
    fun updateSm2(ease: Double, quality: Int): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        val newEase = max(1.3, ease + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)))
        val interval = when {
            q < 3 -> 1
            else -> (1 * newEase.pow(max(0, q - 2))).toInt().coerceAtLeast(1)
        }
        return newEase to interval
    }

    fun dueReviews(completed: Set<String>, lastReviewed: Map<String, Long>, ease: Map<String, Double>): List<String> {
        val today = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
        return completed.filter { id ->
            val last = lastReviewed[id] ?: 0L
            val ef = ease[id] ?: 2.5
            val days = max(1, (ef * 2).toInt())
            today - last >= days
        }.sortedBy { lastReviewed[it] ?: 0L }
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Перед сваркой всегда проверяйте чистоту кромок — оксиды и масло вызывают поры.",
            "Stickout 10–15 мм для MIG снижает разбрызгивание и стабилизирует дугу.",
            "Для нержавейки используйте низкий heat input и контролируйте interpass <150°C.",
            "В позиции PF (вертикаль вверх) снижайте ток на 10–15% относительно PA.",
            "Проверьте полярность: для FCAW self-shielded обычно DCEN.",
            "E-STOP на KCP должен быть всегда доступен и протестирован.",
            "Для алюминия обязательна импульсная сварка (pulsed) или AC TIG.",
            "После сварки проверяйте визуально и при необходимости делайте NDT."
        )
        return tips[(System.currentTimeMillis() / 86400000).toInt() % tips.size]
    }

    fun nextAction(completed: Set<String>, lastOpened: String?): String? {
        val allIds = allProcedures.map { it.id }
        val incomplete = allIds.filter { it !in completed }
        return incomplete.firstOrNull() ?: lastOpened
    }

    // ── Welding parameter calculator ─────────────────────────────────────
    fun calculate(
        materialId: String,
        thickness: Double,
        processOverride: String?,
        goal: String,
        joint: JointType,
        position: WeldPosition
    ): WeldParams {
        val mat = materials[materialId] ?: materials["mild_steel"]!!
        val t = thickness.coerceIn(0.5, 50.0)

        val process = processOverride ?: when {
            mat.id == "aluminum" -> "TIG"
            mat.id == "stainless" && t < 3 -> "TIG"
            t < 1.5 -> "TIG"
            goal == "low_spatter" || goal == "pulsed" -> "MIG"
            else -> "MIG"
        }
        val pulsed = goal == "pulsed" || process == "TIG" && mat.id == "aluminum"

        val baseCurrent = when (process) {
            "TIG" -> (40 + t * 35).toInt()
            "MMA" -> (50 + t * 40).toInt()
            "FCAW" -> (80 + t * 45).toInt()
            else -> (70 + t * 50).toInt() // MIG
        }
        val posFactor = when (position) {
            WeldPosition.PF, WeldPosition.PG -> 0.85
            WeldPosition.PE -> 0.8
            else -> 1.0
        }
        val current = (baseCurrent * posFactor).toInt().coerceIn(40, 450)

        val voltage = when (process) {
            "TIG" -> 10.0 + t * 0.4
            "MMA" -> 18.0 + t * 0.6
            else -> 16.0 + t * 0.8
        }

        val wfs = when (process) {
            "MIG", "FCAW" -> "${(3.0 + t * 1.2).roundToInt()}–${(5.0 + t * 1.8).roundToInt()} м/мин"
            else -> "—"
        }

        val travel = (4.0 + 8.0 / sqrt(t)).coerceIn(2.0, 15.0)
        val efficiency = when (process) { "TIG" -> 0.6; "MMA" -> 0.75; else -> 0.85 }
        val arcEnergy = (current * voltage) / (travel * 1000) // kJ/mm rough
        val heatInput = arcEnergy * efficiency

        val wireDia = when {
            t < 2 -> 0.8
            t < 6 -> 1.0
            else -> 1.2
        }

        val passes = max(1, (t / 4.0).roundToInt())
        val multiPass = passes > 1 || t > 8

        val risk = when {
            mat.preheatSensitive && t > 12 -> 70
            position == WeldPosition.PE || position == WeldPosition.PF -> 55
            heatInput > 1.5 -> 60
            else -> 30
        }

        val preheat = if (mat.preheatSensitive && t > 10) 100 + (t * 5).toInt() else null
        val interpass = if (mat.id == "stainless") 150 else null

        val tips = mutableListOf<String>()
        if (mat.id == "aluminum") tips += "Используйте чистую поверхность и аргон 99.99%"
        if (position == WeldPosition.PF) tips += "Техника «ёлочка» или плетение"
        if (multiPass) tips += "Контролируйте interpass температуру"
        if (goal == "min_hi") tips += "Снизьте ток и увеличьте скорость"

        return WeldParams(
            process = process,
            pulsed = pulsed,
            current = current,
            voltage = voltage.round(1),
            wfs = wfs,
            travelSpeed = travel.round(1),
            arcEnergy = arcEnergy.round(2),
            heatInput = heatInput.round(2),
            depositionRate = (current * 0.008).round(1),
            wireDiameter = wireDia,
            passesEstimate = passes,
            riskScore = risk,
            coolingRate = if (heatInput < 0.8) "высокая" else "средняя",
            hardnessRisk = if (mat.id == "mild_steel" && heatInput > 1.2) "средний" else "низкий",
            polarity = if (process == "FCAW") "DCEN" else "DCEP",
            gas = when (mat.id) {
                "stainless" -> "Ar+2%O2"
                "aluminum" -> "Ar 100%"
                else -> "Ar+18%CO2"
            },
            gasFlow = "12–18 л/мин",
            filler = when (mat.id) {
                "stainless" -> "ER308L / 309L"
                "aluminum" -> "ER4043 / 5356"
                else -> "ER70S-6"
            },
            stickout = if (process == "MIG") 12 else 8,
            preheatTemp = preheat,
            interpassTemp = interpass,
            workAngle = if (joint == JointType.FILLET) "45°" else "90°",
            travelAngle = if (position == WeldPosition.PF) "10–15° вверх" else "5–10°",
            sequenceTip = if (multiPass) "Корневой → заполнение → облицовка" else null,
            multiPass = multiPass,
            tips = tips
        )
    }

    // ── Diagnostics ──────────────────────────────────────────────────
    fun diagnose(symptoms: String): List<Diagnosis> {
        val s = symptoms.lowercase()
        val results = mutableListOf<Diagnosis>()

        if (s.contains("поры") || s.contains("porosity")) {
            results += Diagnosis("Поры", 85, listOf("Загрязнение", "Недостаток газа", "Влажность"), listOf("Очистить кромки", "Увеличить расход газа", "Проверить баллон"))
        }
        if (s.contains("подрез") || s.contains("undercut")) {
            results += Diagnosis("Подрез", 80, listOf("Высокая скорость", "Неправильный угол"), listOf("Снизить скорость", "Корректировать угол"))
        }
        if (s.contains("брызги") || s.contains("spatter")) {
            results += Diagnosis("Разбрызгивание", 75, listOf("Высокое напряжение", "Короткий stickout"), listOf("Снизить U", "Увеличить stickout"))
        }
        if (s.contains("непровар") || s.contains("lack of fusion")) {
            results += Diagnosis("Непровар", 90, listOf("Низкий ток", "Зазор"), listOf("Увеличить ток", "Проверить разделку"))
        }
        if (s.contains("310") || s.contains("drives")) {
            results += Diagnosis("KUKA 310 Drives", 70, listOf("Проблема приводов", "Enabling"), listOf("Проверить enabling", "Перезапуск приводов"))
        }
        if (s.contains("106")) {
            results += Diagnosis("KUKA 106", 65, listOf("Сообщение системы"), listOf("ACK и проверить статус"))
        }
        if (s.contains("wire stick") || s.contains("залипание")) {
            results += Diagnosis("Залипание проволоки", 80, listOf("Низкая скорость подачи", "Короткий stickout"), listOf("Увеличить WFS", "Проверить контактный наконечник"))
        }
        if (s.contains("кратер") || s.contains("crater")) {
            results += Diagnosis("Кратер", 70, listOf("Резкий обрыв дуги"), listOf("Использовать crater fill", "Плавно снижать ток"))
        }

        if (results.isEmpty() && s.isNotBlank()) {
            results += Diagnosis("Общая проверка", 40, listOf("Нестандартный симптом"), listOf("Опишите подробнее", "Проверьте параметры"))
        }
        return results.sortedByDescending { it.probability }
    }

    // ── Related procedures ─────────────────────────────────────────────────
    fun related(procedureId: String): List<String> {
        val map = mapOf(
            "kcp-overview" to listOf("mode-switch", "hmi-keys"),
            "mode-switch" to listOf("kcp-overview", "keypad-numpad"),
            "keypad-numpad" to listOf("hmi-keys"),
            "hmi-keys" to listOf("kcp-overview")
        )
        return map[procedureId] ?: emptyList()
    }

    // ── Quiz ───────────────────────────────────────────────────────
    fun adaptiveQuizCount(completed: Set<String>, weak: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = 5 + completed.size.coerceAtMost(10)
        return if (weak.isNotEmpty() || (lastTotal > 0 && lastScore * 100 / lastTotal < 70)) base + 3 else base
    }

    fun generateQuizQuestions(completed: Set<String>, count: Int, weak: Set<String>): List<QuizQuestion> {
        val pool = allProcedures.filter { it.id in completed || weak.any { w -> it.category.contains(w, true) } }
        if (pool.isEmpty()) return emptyList()

        val questions = mutableListOf<QuizQuestion>()
        pool.shuffled().take(count.coerceAtMost(pool.size)).forEach { proc ->
            val step = proc.steps.random()
            val q = "Что относится к процедуре «${proc.title}»?"
            val correct = step.title
            val wrongs = allProcedures.filter { it.id != proc.id }.shuffled().take(3).map { it.steps.random().title }
            val options = (wrongs + correct).shuffled()
            questions += QuizQuestion(q, options, options.indexOf(correct), proc.id)
        }
        return questions
    }

    fun generateCertificateText(completed: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) score * 100 / total else 0
        return "Сертификат обучения\nПройдено процедур: ${completed.size}\nСерия: $streak дней\nПоследний квиз: $score/$total ($pct%)\nПродолжайте совершенствоваться!"
    }
}

private fun Double.round(decimals: Int): Double {
    var multiplier = 1.0
    repeat(decimals) { multiplier *= 10 }
    return round(this * multiplier) / multiplier
}
