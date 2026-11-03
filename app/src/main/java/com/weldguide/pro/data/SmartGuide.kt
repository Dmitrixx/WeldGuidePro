package com.weldguide.pro.data

import kotlin.math.*

object SmartGuide {

    // Materials database: amps per mm, typical voltage range, notes
    private val materials = mapOf(
        "mild_steel" to MaterialSpec(28.0, 0.8..1.2, "Low carbon steel, general purpose"),
        "stainless_304" to MaterialSpec(26.0, 0.9..1.3, "Austenitic stainless"),
        "stainless_316" to MaterialSpec(25.5, 0.9..1.3, "Marine grade stainless"),
        "aluminum_6061" to MaterialSpec(32.0, 0.6..1.0, "Aluminum alloy, clean"),
        "hardox" to MaterialSpec(30.0, 1.0..1.4, "Wear resistant plate"),
        "weldox" to MaterialSpec(29.0, 0.9..1.3, "High strength steel"),
        "cromoly" to MaterialSpec(27.0, 0.8..1.2, "Chrome-moly"),
        "duplex_2205" to MaterialSpec(24.0, 1.0..1.4, "Duplex stainless"),
        "inconel_625" to MaterialSpec(22.0, 1.1..1.5, "Nickel alloy"),
        "titanium_grade2" to MaterialSpec(20.0, 0.7..1.1, "Titanium, inert gas"),
        "cast_iron" to MaterialSpec(35.0, 1.2..1.6, "Cast iron, special electrodes")
    )

    data class MaterialSpec(val ampsPerMm: Double, val voltageFactor: ClosedRange<Double>, val note: String)

    data class WeldParams(
        val process: String,
        val material: String,
        val thicknessMm: Double,
        val position: String = "1G",
        val joint: String = "butt",
        val wireDiamMm: Double = 1.2,
        val goal: String = "balanced"
    )

    data class Recommendation(
        val currentA: Double,
        val voltageV: Double,
        val wfs: Double, // m/min or ipm approx
        val heatInput: Double, // kJ/mm
        val travelSpeed: Double, // mm/min
        val tips: List<String>,
        val riskScore: Int, // 0-100
        val confidence: Int,
        val preheatNote: String? = null
    )

    fun calculate(params: WeldParams): Recommendation {
        val mat = materials[params.material] ?: materials["mild_steel"]!!
        var amps = params.thicknessMm * mat.ampsPerMm
        // Corrections
        amps *= when (params.position) {
            "1G", "1F" -> 1.0
            "2G", "2F" -> 0.9
            "3G", "3F", "4G", "4F" -> 0.75
            else -> 0.85
        }
        amps *= when (params.joint) {
            "butt" -> 1.0
            "fillet" -> 0.9
            "lap" -> 0.85
            else -> 1.0
        }
        amps *= when (params.process) {
            "SMAW" -> 1.1
            "TIG" -> 0.7
            "FCAW" -> 1.05
            else -> 1.0
        }
        // Wire diam correction
        amps *= (params.wireDiamMm / 1.2)
        amps = amps.coerceIn(50.0, 450.0)

        val voltBase = when (params.process) {
            "MIG", "FCAW" -> 18.0 + (amps / 50.0)
            "TIG" -> 12.0 + (amps / 40.0)
            "SMAW" -> 20.0 + (amps / 45.0)
            "SAW" -> 28.0 + (amps / 60.0)
            else -> 20.0
        }
        val voltage = voltBase.coerceIn(12.0, 40.0)

        val travel = when (params.goal) {
            "max_speed" -> 600.0
            "min_HI" -> 450.0
            "root_pass" -> 200.0
            "max_penetration" -> 250.0
            else -> 350.0
        }
        val hi = (amps * voltage * 60.0) / (travel * 1000.0) // kJ/mm approx

        val wfs = when (params.process) {
            "MIG", "FCAW" -> amps * 0.15 // rough m/min
            else -> 0.0
        }

        val tips = mutableListOf<String>()
        if (params.thicknessMm < 2.0) tips.add("Thin material: use lower amps, short circuit or pulse to avoid burnthrough.")
        if (params.process == "SMAW") tips.add("Use low-hydrogen electrodes (E7018) for better quality, keep dry.")
        if (hi > 2.5) tips.add("High heat input: risk of distortion. Increase travel speed or use multi-pass.")
        if (params.material.contains("stainless") || params.material.contains("hardox")) tips.add("Control interpass temp <150°C for stainless/hardox.")
        tips.add("Always verify with WPS and qualified procedure. This is educational estimate only.")

        val risk = when {
            params.thicknessMm < 1.5 -> 70
            hi > 3.0 -> 65
            params.position in listOf("3G", "4G") -> 55
            else -> 30
        }

        return Recommendation(
            currentA = amps.roundTo(1),
            voltageV = voltage.roundTo(1),
            wfs = wfs.roundTo(1),
            heatInput = hi.roundTo(2),
            travelSpeed = travel,
            tips = tips,
            riskScore = risk,
            confidence = 85,
            preheatNote = if (params.thicknessMm > 20 && params.material == "mild_steel") "Consider preheat 100-150°C for thick sections" else null
        )
    }

    private fun Double.roundTo(decimals: Int): Double {
        val factor = 10.0.pow(decimals)
        return round(this * factor) / factor
    }

    // Related procedures mapping
    private val relatedMap = mapOf(
        "kcp-overview" to listOf("mode-switch", "hmi-keys", "keypad-numpad"),
        "mode-switch" to listOf("kcp-overview", "drives"),
        "keypad-numpad" to listOf("kcp-overview", "hmi-keys"),
        "hmi-keys" to listOf("kcp-overview", "program")
        // Extend as needed
    )

    fun related(procedureId: String): List<String> = relatedMap[procedureId] ?: emptyList()

    data class QuizQuestion(
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val procedureId: String
    )

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        val pool = allProcedures.filter { it.id in completedIds || weakCategories.contains(it.category) }
        if (pool.isEmpty()) return emptyList()
        // Simple generation based on steps
        return pool.shuffled().take(count.coerceAtMost(pool.size)).map { proc ->
            val step = proc.steps.random()
            QuizQuestion(
                question = "What is a key point in '${proc.title}' step '${step.title}'?",
                options = listOf(step.text.take(80) + "...", "Wrong option A", "Wrong option B", "Wrong option C"),
                correctIndex = 0,
                procedureId = proc.id
            )
        }
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weakCategories: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = (completedIds.size / 2).coerceIn(5, 15)
        return if (lastTotal > 0 && lastScore.toDouble() / lastTotal < 0.7) base + 3 else base
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) (score * 100 / total) else 0
        return "Учебный сертификат: пройдено ${completedIds.size} процедур. Квиз: $score/$total ($pct%). Серия: $streak дней. Только для обучения, не официальный."
    }

    fun updateSm2(currentEase: Double, quality: Int): Pair<Double, Int> {
        // Simplified SM-2
        val newEase = when {
            quality >= 4 -> (currentEase + 0.1).coerceAtMost(3.0)
            quality == 3 -> currentEase
            else -> (currentEase - 0.2).coerceAtLeast(1.3)
        }
        val interval = when (quality) {
            5 -> 6
            4 -> 3
            else -> 1
        }
        return newEase to interval
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Always check enabling switch position in T1/T2 before jogging.",
            "For SMAW on thick plate use low hydrogen electrodes and proper preheat.",
            "Monitor heat input to control distortion on stainless and high strength steels.",
            "In AUT mode, enabling is not required but verify program thoroughly in T1 first.",
            "Keep welding wire dry and clean to avoid porosity."
        )
        return tips.random()
    }

    fun diagnose(issue: String): List<String> {
        return when (issue.lowercase()) {
            "porosity" -> listOf("Check gas flow and coverage", "Clean base metal", "Avoid windy conditions", "Dry electrodes/wire")
            "cracks" -> listOf("Check preheat and interpass temp", "Use proper filler", "Control cooling rate")
            "undercut" -> listOf("Reduce current or travel speed", "Improve technique/angle")
            "spatter" -> listOf("Adjust voltage/current", "Check polarity", "Clean contact tip")
            "burnthrough" -> listOf("Reduce amps", "Increase travel speed", "Use pulse mode")
            else -> listOf("Review related procedures and parameters. Consult WPS.")
        }
    }
}
