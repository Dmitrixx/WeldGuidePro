package com.weldguide.pro.data

import kotlin.math.*

object SmartGuide {

    // Expanded materials database with more accurate empirical factors, densities and additional alloys
    private val materials = mapOf(
        "mild_steel" to MaterialSpec(32.0, 0.8..1.2, "Low carbon steel. Gas: Ar/CO2 mix or CO2. Filler: ER70S-6.", "Ar/CO2 80/20 or C25", 7.85),
        "stainless_304" to MaterialSpec(28.0, 0.9..1.3, "Austenitic stainless. Control interpass <150°C. Gas: Ar/He or tri-mix.", "Ar/2-5%CO2 or Ar/He", 8.0),
        "stainless_316" to MaterialSpec(27.0, 0.9..1.3, "Marine grade. Similar to 304, watch for hot cracking.", "Ar/2%O2 or Ar/CO2", 8.0),
        "stainless_321" to MaterialSpec(26.5, 0.9..1.3, "Stabilized stainless. Good for elevated temp service.", "Ar/CO2 or Ar/He", 8.0),
        "stainless_309" to MaterialSpec(27.5, 0.9..1.3, "Dissimilar welding stainless. Higher ferrite for crack resistance.", "Ar/CO2", 8.0),
        "aluminum_6061" to MaterialSpec(35.0, 0.6..1.0, "Aluminum. AC TIG or pulse MIG. Clean thoroughly. Gas: pure Ar.", "100% Ar", 2.70),
        "aluminum_5052" to MaterialSpec(34.0, 0.6..1.0, "Aluminum sheet. Good formability. Pure Ar.", "100% Ar", 2.68),
        "aluminum_5083" to MaterialSpec(33.5, 0.65..1.05, "Marine aluminum. Higher strength. Clean critical.", "100% Ar", 2.66),
        "aluminum_4043" to MaterialSpec(36.0, 0.55..0.95, "Aluminum filler alloy. Common for castings. Pure Ar.", "100% Ar", 2.69),
        "hardox" to MaterialSpec(31.0, 1.0..1.4, "Wear plate. Preheat for thick sections. Low HI preferred.", "Ar/CO2", 7.85),
        "weldox" to MaterialSpec(30.0, 0.9..1.3, "High strength structural. Match filler to strength.", "Ar/CO2", 7.85),
        "cromoly" to MaterialSpec(28.0, 0.8..1.2, "Chrome-moly. Preheat 150-200°C often required.", "Ar/CO2 or Ar", 7.85),
        "duplex_2205" to MaterialSpec(25.0, 1.0..1.4, "Duplex. Balance ferrite/austenite. Limited HI.", "Ar/2%N2 or special", 7.80),
        "inconel_625" to MaterialSpec(23.0, 1.1..1.5, "Nickel alloy. Stringer beads, low HI.", "Ar or Ar/He", 8.44),
        "titanium_grade2" to MaterialSpec(22.0, 0.7..1.1, "Titanium. Strict inert gas trailing shield. No contamination.", "100% Ar with trailing", 4.51),
        "cast_iron" to MaterialSpec(38.0, 1.2..1.6, "Cast iron. Special Ni electrodes or buttering. Slow cool.", "Special", 7.2),
        "mild_steel_pipe" to MaterialSpec(30.0, 0.85..1.15, "Pipe welding. Often 5G/6G positions.", "Ar/CO2", 7.85),
        "copper" to MaterialSpec(40.0, 0.7..1.1, "High conductivity. High amps, pure Ar or He mixes. Clean thoroughly.", "Ar or Ar/He", 8.96),
        "high_strength_s690" to MaterialSpec(29.0, 0.9..1.3, "HSLA structural. Match consumables, control HI and preheat.", "Ar/CO2", 7.85),
        "nickel_200" to MaterialSpec(24.0, 1.0..1.4, "Pure nickel. Low HI, stringer beads preferred.", "Ar", 8.90),
        "hastelloy_c276" to MaterialSpec(22.5, 1.1..1.5, "Nickel-moly. Excellent corrosion resistance. Low HI critical.", "Ar", 8.89),
        "magnesium_az31" to MaterialSpec(30.0, 0.5..0.9, "Magnesium. Very reactive. Strict cleanliness and inert shielding. Low melting point.", "100% Ar or Ar/He", 1.77),
        "aluminum_5356" to MaterialSpec(34.5, 0.6..1.0, "Aluminum filler. Higher strength for 5xxx series. Pure Ar.", "100% Ar", 2.66),
        "bronze_ph" to MaterialSpec(36.0, 0.8..1.2, "Phosphor bronze. Good conductivity. Ar or Ar/He.", "Ar or Ar/He", 8.8),
        "brass" to MaterialSpec(35.0, 0.75..1.15, "Brass. Zinc fumes caution. Prefer TIG or careful MIG.", "Ar", 8.5),
        "duplex_2507" to MaterialSpec(24.0, 1.05..1.45, "Super duplex. Even stricter HI control than 2205.", "Ar/N2 mix", 7.8),
        "titanium_grade5" to MaterialSpec(21.0, 0.65..1.05, "Ti-6Al-4V. High strength titanium. Extreme cleanliness and shielding.", "100% Ar trailing", 4.43)
    )

    data class MaterialSpec(
        val ampsPerMm: Double,
        val voltageFactor: ClosedRange<Double>,
        val note: String,
        val recommendedGas: String,
        val densityGcm3: Double = 7.85
    )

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
        val wfs: Double, // m/min approx
        val heatInput: Double, // kJ/mm (net, with efficiency)
        val travelSpeed: Double, // mm/min
        val tips: List<String>,
        val riskScore: Int, // 0-100
        val confidence: Int,
        val preheatNote: String? = null,
        val gasNote: String? = null,
        val passesSuggestion: String? = null,
        val depositionRate: Double? = null, // kg/h approx for wire processes
        val recommendedStickoutMm: Double? = null
    )

    private fun processEfficiency(process: String): Double = when (process.uppercase()) {
        "TIG", "GTAW" -> 0.6
        "SAW" -> 1.0
        "PLASMA" -> 0.7
        "LASER" -> 0.85
        else -> 0.8 // MIG, GMAW, FCAW, SMAW
    }

    fun calculate(params: WeldParams): Recommendation {
        val mat = materials[params.material] ?: materials["mild_steel"]!!
        var amps = params.thicknessMm * mat.ampsPerMm

        // Position correction (based on typical deposition limits)
        amps *= when (params.position.uppercase()) {
            "1G", "1F", "PA" -> 1.0
            "2G", "2F", "PB" -> 0.92
            "3G", "3F", "PF" -> 0.78
            "4G", "4F", "PE" -> 0.70
            "5G", "6G" -> 0.75
            else -> 0.85
        }

        // Joint correction
        amps *= when (params.joint.lowercase()) {
            "butt", "groove" -> 1.0
            "fillet" -> 0.88
            "lap" -> 0.82
            "corner" -> 0.90
            else -> 1.0
        }

        // Process correction
        amps *= when (params.process.uppercase()) {
            "SMAW" -> 1.12
            "TIG", "GTAW" -> 0.65
            "FCAW" -> 1.08
            "SAW" -> 1.15
            "MIG", "GMAW" -> 1.0
            "PLASMA" -> 0.85
            "LASER" -> 0.55
            else -> 1.0
        }

        // Wire diameter effect (larger wire = higher current capacity)
        val wireFactor = (params.wireDiamMm / 1.2).coerceIn(0.7, 1.4)
        amps *= wireFactor

        // Goal-based adjustments
        when (params.goal.lowercase()) {
            "max_speed" -> amps *= 1.05
            "min_hi" -> amps *= 0.92
            "max_penetration" -> amps *= 1.08
            "root_pass" -> amps *= 0.85
            "low_spatter" -> amps *= 0.95
            "high_quality" -> amps *= 0.97
            "low_distortion" -> amps *= 0.90
            "pulsed" -> amps *= 0.88  // pulsed typically lower average current
        }

        amps = amps.coerceIn(40.0, 500.0)

        // Voltage estimation (empirical, refined)
        val voltBase = when (params.process.uppercase()) {
            "MIG", "GMAW", "FCAW" -> 16.0 + (amps / 45.0)
            "TIG", "GTAW" -> 10.0 + (amps / 35.0)
            "SMAW" -> 18.0 + (amps / 40.0)
            "SAW" -> 26.0 + (amps / 55.0)
            "PLASMA" -> 20.0 + (amps / 40.0)
            "LASER" -> 0.0 // voltage not typical for pure laser; power-based
            else -> 18.0 + (amps / 50.0)
        }
        val voltage = if (params.process.uppercase() == "LASER") 0.0 else voltBase.coerceIn(10.0, 45.0)

        // Travel speed based on goal
        val baseTravel = when (params.goal.lowercase()) {
            "max_speed" -> 650.0
            "min_hi" -> 480.0
            "root_pass" -> 180.0
            "max_penetration" -> 220.0
            "low_spatter" -> 300.0
            "high_quality" -> 280.0
            "low_distortion" -> 420.0
            "pulsed" -> 380.0
            else -> 320.0
        }
        val thicknessFactor = (1.0 - (params.thicknessMm - 5.0).coerceIn(-3.0, 15.0) * 0.015).coerceIn(0.7, 1.15)
        val travel = (baseTravel * thicknessFactor).coerceIn(120.0, 800.0)

        // Heat input kJ/mm with process efficiency (EN 1011-1 style)
        val eta = processEfficiency(params.process)
        val hi = if (params.process.uppercase() == "LASER") {
            // Approximate for laser: power ~ amps*0.1 kW scale, rough educational
            eta * (amps * 0.15 * 60.0) / (travel * 1000.0)
        } else {
            eta * (amps * voltage * 60.0) / (travel * 1000.0)
        }

        // WFS approximation for wire processes (m/min)
        val wfs = when (params.process.uppercase()) {
            "MIG", "GMAW", "FCAW" -> (amps * 0.12 * (1.2 / params.wireDiamMm)).coerceIn(2.0, 20.0)
            else -> 0.0
        }

        // Approximate deposition rate kg/h for wire using material density
        val deposition = if (wfs > 0) {
            val area = Math.PI * (params.wireDiamMm / 2).pow(2) / 100 // mm2
            val volumePerMin = area * wfs * 1000 // mm3/min
            (volumePerMin * mat.densityGcm3 * 1e-6 * 60).roundTo(2) // kg/h
        } else null

        // Recommended stickout
        val stickout = when (params.process.uppercase()) {
            "MIG", "GMAW" -> (12.0 + params.wireDiamMm * 2).coerceIn(10.0, 20.0)
            "FCAW" -> (15.0 + params.wireDiamMm * 3).coerceIn(12.0, 25.0)
            else -> null
        }

        val tips = mutableListOf<String>()
        if (params.thicknessMm < 2.0) tips.add("Thin material: prefer short-circuit or pulsed mode, lower amps to avoid burn-through.")
        if (params.thicknessMm > 15.0) tips.add("Thick section: multi-pass recommended. Control interpass temperature.")
        if (hi > 2.2) tips.add("Elevated heat input (${hi.roundTo(2)} kJ/mm): risk of distortion/HAZ issues. Consider higher travel or pulsed.")
        if (params.process == "SMAW") tips.add("Use low-hydrogen electrodes (E7018 etc.), bake if needed, keep dry.")
        if (params.material.contains("stainless") || params.material.contains("hardox") || params.material.contains("duplex"))
            tips.add("Strict interpass temperature control (typically <150°C). Stringer beads preferred.")
        if (params.material.contains("aluminum") || params.material.contains("titanium") || params.material.contains("magnesium"))
            tips.add("Critical cleanliness. Use dedicated tools and pure inert gas shielding. Avoid contamination.")
        if (params.process.uppercase() in listOf("PLASMA", "LASER")) tips.add("Plasma/Laser: ensure proper standoff, gas purity, and joint prep for keyhole or conduction mode. Laser is highly focused — precise alignment critical.")
        if (params.goal.lowercase() == "low_distortion") tips.add("Low distortion goal: use balanced sequencing, higher travel speed, and consider pulsed processes.")
        if (params.goal.lowercase() == "pulsed") tips.add("Pulsed mode: helps control heat on thin sections and out-of-position welding. Average current lower than spray.")
        tips.add("Educational estimate only. Always follow approved WPS and qualified procedures.")
        tips.add("Heat input uses process efficiency factor (η=${eta}): net energy into the weld.")

        val risk = when {
            params.thicknessMm < 1.5 -> 75
            hi > 3.0 -> 70
            params.position in listOf("3G", "4G", "5G", "6G") -> 60
            params.material.contains("titanium") || params.material.contains("inconel") || params.material.contains("hastelloy") || params.material.contains("magnesium") -> 55
            params.material.contains("aluminum") && params.thicknessMm > 6 -> 45
            params.process.uppercase() == "LASER" && params.thicknessMm > 10 -> 50
            else -> 25
        }.coerceIn(10, 90)

        val preheat = when {
            params.thicknessMm > 25 && params.material == "mild_steel" -> "Consider preheat 100-150°C for thick mild steel sections."
            params.material == "cromoly" || (params.material == "hardox" && params.thicknessMm > 12) -> "Preheat often required (check procedure, typically 100-200°C)."
            params.material == "cast_iron" -> "Preheat and slow cool strongly recommended for cast iron."
            params.material == "high_strength_s690" && params.thicknessMm > 15 -> "Preheat and controlled interpass for HSLA steels."
            params.material.contains("duplex") && params.thicknessMm > 10 -> "Control preheat/interpass carefully for duplex to maintain phase balance."
            params.material.contains("magnesium") -> "Preheat usually not recommended for magnesium; control cooling carefully."
            else -> null
        }

        val passes = if (params.thicknessMm > 8.0) {
            val estPasses = ((params.thicknessMm / 4.0).roundToInt()).coerceAtLeast(2)
            "Suggested multi-pass (~$estPasses passes) for thickness >8 mm."
        } else null

        val conf = when {
            params.material in materials.keys && params.thicknessMm in 1.0..30.0 -> 90
            else -> 78
        }

        return Recommendation(
            currentA = amps.roundTo(1),
            voltageV = voltage.roundTo(1),
            wfs = wfs.roundTo(1),
            heatInput = hi.roundTo(2),
            travelSpeed = travel.roundTo(0),
            tips = tips,
            riskScore = risk,
            confidence = conf,
            preheatNote = preheat,
            gasNote = "Recommended shielding: ${mat.recommendedGas}",
            passesSuggestion = passes,
            depositionRate = deposition,
            recommendedStickoutMm = stickout?.roundTo(1)
        )
    }

    private fun Double.roundTo(decimals: Int): Double {
        val factor = 10.0.pow(decimals)
        return round(this * factor) / factor
    }

    fun materialKeys(): List<String> = materials.keys.sorted()

    fun materialNote(material: String): String = materials[material]?.note ?: "Unknown material"

    // Expanded related procedures
    private val relatedMap = mapOf(
        "kcp-overview" to listOf("mode-switch", "hmi-keys", "keypad-numpad"),
        "mode-switch" to listOf("kcp-overview", "drives", "safety"),
        "keypad-numpad" to listOf("kcp-overview", "hmi-keys", "program"),
        "hmi-keys" to listOf("kcp-overview", "program", "messages"),
        "welding-basics" to listOf("mig-params", "tig-params", "safety"),
        "mig-params" to listOf("welding-basics", "diagnostics", "materials"),
        "diagnostics" to listOf("mig-params", "welding-basics", "safety"),
        "materials" to listOf("mig-params", "welding-basics", "diagnostics"),
        "safety" to listOf("mode-switch", "diagnostics", "welding-basics")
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
        return pool.shuffled().take(count.coerceAtMost(pool.size)).map { proc ->
            val step = proc.steps.random()
            val correct = step.text.take(100).ifEmpty { step.title }
            QuizQuestion(
                question = "Key point from '${proc.title}' — ${step.title}?",
                options = listOf(
                    correct + if (correct.length < 80) "..." else "",
                    "Incorrect option about safety",
                    "Wrong process parameter",
                    "Irrelevant interface detail"
                ),
                correctIndex = 0,
                procedureId = proc.id
            )
        }
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weakCategories: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = (completedIds.size / 2).coerceIn(5, 20)
        val boost = if (lastTotal > 0 && lastScore.toDouble() / lastTotal < 0.65) 4 else 0
        return (base + boost + weakCategories.size).coerceIn(5, 25)
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) (score * 100 / total) else 0
        return "Учебный сертификат WeldGuide Pro: пройдено ${completedIds.size} процедур. " +
                "Последний квиз: $score/$total ($pct%). Серия обучения: $streak дней. " +
                "Только для обучения — не заменяет официальную квалификацию или WPS."
    }

    fun updateSm2(currentEase: Double, quality: Int): Pair<Double, Int> {
        val newEase = when {
            quality >= 5 -> (currentEase + 0.15).coerceAtMost(2.5)
            quality >= 4 -> (currentEase + 0.1).coerceAtMost(2.5)
            quality == 3 -> currentEase
            else -> (currentEase - 0.2).coerceAtLeast(1.3)
        }
        val intervalDays = when (quality) {
            5 -> 7
            4 -> 4
            3 -> 2
            else -> 1
        }
        return newEase to intervalDays
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Always verify enabling switch in center position for T1/T2 before any motion.",
            "For thick plate SMAW use low-hydrogen electrodes and proper preheat to avoid hydrogen cracking.",
            "Monitor heat input closely on stainless and high-strength steels to control HAZ and distortion.",
            "In AUT mode, enabling is not required — thoroughly test program in T1 first.",
            "Keep welding wire and electrodes dry and clean to prevent porosity.",
            "Use trailing shield for titanium and reactive metals.",
            "Stringer beads are preferred over weaving for many high-strength and stainless applications.",
            "Check gas flow rate and nozzle condition before starting a weld.",
            "Net heat input accounts for process efficiency: lower for TIG, higher for SAW.",
            "For pipe positions (5G/6G) reduce current and use proper technique to control the puddle.",
            "Clean aluminum thoroughly with dedicated stainless brush to avoid porosity and lack of fusion.",
            "Control interpass temperature strictly on duplex and austenitic stainless to maintain corrosion resistance.",
            "For plasma cutting or welding, maintain correct standoff distance and gas purity.",
            "Deposition rate increases with larger wire diameter and higher WFS — balance with heat input.",
            "Always confirm material certs and match filler metal chemistry for critical applications.",
            "Laser welding requires precise joint fit-up and alignment due to small beam size.",
            "Magnesium is highly flammable when molten — ensure proper fire safety and inert atmosphere.",
            "Recommended stickout for MIG is typically 10-15 mm; longer increases voltage drop and spatter.",
            "Use pulsed modes on thin aluminum and stainless to reduce heat input and distortion.",
            "For super duplex (2507) keep heat input even lower than standard duplex to preserve phase balance.",
            "Bronze and brass welding: watch for zinc fumes; good ventilation essential. Prefer TIG.",
            "Dynamic travel speed adjustment helps balance penetration and heat input across thickness ranges."
        )
        return tips.random()
    }

    fun diagnose(issue: String): List<String> {
        val q = issue.lowercase().trim()
        return when {
            q.contains("porosity") || q.contains("pores") || q.contains("пористость") || q.contains("поры") -> listOf(
                "Check shielding gas flow and coverage (no drafts)",
                "Clean base metal thoroughly (oil, rust, paint, moisture)",
                "Ensure wire/electrode is dry",
                "Verify proper gas type and purity",
                "Avoid excessive stickout or voltage"
            )
            q.contains("cracks") || q.contains("cracking") || q.contains("трещины") || q.contains("трещина") -> listOf(
                "Check preheat and interpass temperature",
                "Use correct filler metal matching base",
                "Control cooling rate (avoid rapid cool on hardenable steels)",
                "Reduce restraint or use proper joint design",
                "For hydrogen cracking: low-H electrodes + bake + preheat"
            )
            q.contains("undercut") || q.contains("подрез") -> listOf(
                "Reduce current or increase travel speed",
                "Improve electrode/torch angle and technique",
                "Avoid excessive weaving",
                "Check voltage settings"
            )
            q.contains("spatter") || q.contains("брызги") -> listOf(
                "Adjust voltage and inductance",
                "Check polarity and contact tip condition",
                "Clean workpiece and use anti-spatter",
                "Optimize wire stickout (shorter often better)"
            )
            q.contains("burnthrough") || q.contains("прожог") || q.contains("burn through") -> listOf(
                "Reduce amps significantly",
                "Increase travel speed",
                "Use pulsed mode or short-circuit transfer",
                "Add backing if possible"
            )
            q.contains("lack of fusion") || q.contains("incomplete fusion") || q.contains("непровар") || q.contains("несплавление") -> listOf(
                "Increase current or decrease travel speed",
                "Improve joint preparation and fit-up",
                "Correct torch angle",
                "Clean surfaces thoroughly"
            )
            q.contains("incomplete penetration") || q.contains("lack of penetration") || q.contains("непровар корня") -> listOf(
                "Increase current",
                "Reduce travel speed",
                "Improve joint geometry (root face, gap)",
                "Use proper root technique"
            )
            q.contains("slag inclusion") || q.contains("шлак") || q.contains("шлаковые включения") -> listOf(
                "Thorough interpass cleaning",
                "Correct travel angle and speed",
                "Avoid excessive weaving in some processes",
                "Check electrode type"
            )
            q.contains("distortion") || q.contains("warpage") || q.contains("деформация") || q.contains("коробление") -> listOf(
                "Reduce heat input (higher speed, pulsed, multi-pass balanced)",
                "Use proper fixturing and sequencing",
                "Preheat for uniform expansion",
                "Consider backstepping or skip welding"
            )
            q.contains("overlap") || q.contains("cold lap") || q.contains("нахлест") -> listOf(
                "Increase current or reduce travel speed",
                "Improve torch/electrode angle",
                "Ensure proper joint fit-up and access"
            )
            q.contains("crater crack") || q.contains("crater") || q.contains("трещина кратера") -> listOf(
                "Fill the crater properly at the end of the weld",
                "Use crater fill function if available",
                "Avoid stopping in the middle of the joint without filling"
            )
            q.contains("arc strike") || q.contains("зажиг дуги") -> listOf(
                "Avoid arc strikes outside the weld zone",
                "Grind out any arc strikes on critical materials",
                "Use proper starting technique"
            )
            q.contains("hot cracking") || q.contains("горячие трещины") -> listOf(
                "Control sulfur/phosphorus in base metal",
                "Use proper filler with higher ferrite (for stainless)",
                "Reduce restraint and heat input",
                "Avoid concave bead profiles"
            )
            q.contains("burn through") || q.contains("прожог") || q.contains("прожигание") -> listOf(
                "Reduce current or increase travel speed",
                "Use pulsed mode or short-circuit for thin material",
                "Improve heat sink or backing if possible",
                "Check fit-up and gap"
            )
            q.contains("excessive reinforcement") || q.contains("избыточное усиление") || q.contains("convex") -> listOf(
                "Increase travel speed or reduce WFS",
                "Improve technique and angle",
                "May indicate too cold process — adjust voltage/amps"
            )
            q.contains("undercut") || q.contains("подрез") -> listOf(
                "Reduce current or travel speed slightly",
                "Improve torch angle (more perpendicular)",
                "Use proper weaving technique if applicable"
            )
            q.contains("lack of fusion") || q.contains("непровар") || q.contains("lack of penetration") || q.contains("непроплавление") -> listOf(
                "Increase current or reduce travel speed",
                "Improve joint preparation and cleanliness",
                "Correct angle and stickout",
                "Ensure adequate root opening if needed"
            )
            else -> listOf(
                "Review related procedures and parameters.",
                "Consult approved WPS and qualified welder for specific diagnosis.",
                "Check all basic variables: amps, volts, speed, gas, cleanliness, technique.",
                "Try more specific keywords: porosity, undercut, lack of fusion, cracks, burn through, etc."
            )
        }
    }
}
