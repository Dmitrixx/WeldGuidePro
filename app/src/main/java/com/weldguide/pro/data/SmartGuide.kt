package com.weldguide.pro.data

import kotlin.math.*

object SmartGuide {

    private val materials = mapOf(
        "mild_steel" to MaterialSpec(32.0, 0.8..1.2, "Low carbon steel. Gas: Ar/CO2 mix or CO2. Filler: ER70S-6.", "Ar/CO2 80/20 or C25", 7.85, "ER70S-6 / E7018"),
        "stainless_304" to MaterialSpec(28.0, 0.9..1.3, "Austenitic stainless. Control interpass <150°C. Gas: Ar/He or tri-mix.", "Ar/2-5%CO2 or Ar/He", 8.0, "ER308L / E308L"),
        "stainless_316" to MaterialSpec(27.0, 0.9..1.3, "Marine grade. Similar to 304, watch for hot cracking.", "Ar/2%O2 or Ar/CO2", 8.0, "ER316L / E316L"),
        "stainless_321" to MaterialSpec(26.5, 0.9..1.3, "Stabilized stainless. Good for elevated temp service.", "Ar/CO2 or Ar/He", 8.0, "ER321 / E347"),
        "stainless_309" to MaterialSpec(27.5, 0.9..1.3, "Dissimilar welding stainless. Higher ferrite for crack resistance.", "Ar/CO2", 8.0, "ER309L / E309L"),
        "stainless_430" to MaterialSpec(29.0, 0.85..1.25, "Ferritic stainless. Lower thermal expansion. Avoid high HI.", "Ar/CO2 or Ar", 7.7, "ER430 / E430"),
        "aluminum_6061" to MaterialSpec(35.0, 0.6..1.0, "Aluminum. AC TIG or pulse MIG. Clean thoroughly. Gas: pure Ar.", "100% Ar", 2.70, "ER4043 / ER5356"),
        "aluminum_5052" to MaterialSpec(34.0, 0.6..1.0, "Aluminum sheet. Good formability. Pure Ar.", "100% Ar", 2.68, "ER5356 / ER5554"),
        "aluminum_5083" to MaterialSpec(33.5, 0.65..1.05, "Marine aluminum. Higher strength. Clean critical.", "100% Ar", 2.66, "ER5183 / ER5356"),
        "aluminum_4043" to MaterialSpec(36.0, 0.55..0.95, "Aluminum filler alloy. Common for castings. Pure Ar.", "100% Ar", 2.69, "ER4043"),
        "aluminum_5356" to MaterialSpec(34.5, 0.6..1.0, "Aluminum filler. Higher strength for 5xxx series. Pure Ar.", "100% Ar", 2.66, "ER5356"),
        "aluminum_7075" to MaterialSpec(33.0, 0.55..0.95, "High-strength Al-Zn. Difficult to weld; often not recommended without special procedures.", "100% Ar", 2.81, "Special / ER5356"),
        "pure_aluminum" to MaterialSpec(38.0, 0.5..0.9, "Commercially pure aluminum. Very soft. High thermal conductivity.", "100% Ar", 2.70, "ER1100 / ER4043"),
        "hardox" to MaterialSpec(31.0, 1.0..1.4, "Wear plate. Preheat for thick sections. Low HI preferred.", "Ar/CO2", 7.85, "Match strength / low-H"),
        "weldox" to MaterialSpec(30.0, 0.9..1.3, "High strength structural. Match filler to strength.", "Ar/CO2", 7.85, "Match tensile"),
        "cromoly" to MaterialSpec(28.0, 0.8..1.2, "Chrome-moly. Preheat 150-200°C often required.", "Ar/CO2 or Ar", 7.85, "ER80S-D2 / E8018"),
        "duplex_2205" to MaterialSpec(25.0, 1.0..1.4, "Duplex. Balance ferrite/austenite. Limited HI.", "Ar/2%N2 or special", 7.80, "ER2209 / E2209"),
        "duplex_2507" to MaterialSpec(24.0, 1.05..1.45, "Super duplex. Even stricter HI control than 2205.", "Ar/N2 mix", 7.8, "ER2594 / E2594"),
        "inconel_625" to MaterialSpec(23.0, 1.1..1.5, "Nickel alloy. Stringer beads, low HI.", "Ar or Ar/He", 8.44, "ERNiCrMo-3"),
        "titanium_grade2" to MaterialSpec(22.0, 0.7..1.1, "Titanium. Strict inert gas trailing shield. No contamination.", "100% Ar with trailing", 4.51, "ERTi-2"),
        "titanium_grade5" to MaterialSpec(21.0, 0.65..1.05, "Ti-6Al-4V. High strength titanium. Extreme cleanliness and shielding.", "100% Ar trailing", 4.43, "ERTi-5"),
        "cast_iron" to MaterialSpec(38.0, 1.2..1.6, "Cast iron. Special Ni electrodes or buttering. Slow cool.", "Special", 7.2, "Ni-Fe / Ni pure"),
        "mild_steel_pipe" to MaterialSpec(30.0, 0.85..1.15, "Pipe welding. Often 5G/6G positions.", "Ar/CO2", 7.85, "ER70S-6 / E7018"),
        "copper" to MaterialSpec(40.0, 0.7..1.1, "High conductivity. High amps, pure Ar or He mixes. Clean thoroughly.", "Ar or Ar/He", 8.96, "ERCu / deox copper"),
        "high_strength_s690" to MaterialSpec(29.0, 0.9..1.3, "HSLA structural. Match consumables, control HI and preheat.", "Ar/CO2", 7.85, "Match tensile / low-H"),
        "nickel_200" to MaterialSpec(24.0, 1.0..1.4, "Pure nickel. Low HI, stringer beads preferred.", "Ar", 8.90, "ERNi-1"),
        "hastelloy_c276" to MaterialSpec(22.5, 1.1..1.5, "Nickel-moly. Excellent corrosion resistance. Low HI critical.", "Ar", 8.89, "ERNiCrMo-4"),
        "magnesium_az31" to MaterialSpec(30.0, 0.5..0.9, "Magnesium. Very reactive. Strict cleanliness and inert shielding. Low melting point.", "100% Ar or Ar/He", 1.77, "ER AZ31 / special"),
        "bronze_ph" to MaterialSpec(36.0, 0.8..1.2, "Phosphor bronze. Good conductivity. Ar or Ar/He.", "Ar or Ar/He", 8.8, "ERCuSn-A"),
        "brass" to MaterialSpec(35.0, 0.75..1.15, "Brass. Zinc fumes caution. Prefer TIG or careful MIG.", "Ar", 8.5, "ERCuSi-A / silicon bronze"),
        "monel_400" to MaterialSpec(24.5, 1.05..1.45, "Ni-Cu alloy. Good seawater corrosion resistance. Low HI preferred.", "Ar", 8.80, "ERNiCu-7"),
        "corten" to MaterialSpec(31.5, 0.85..1.25, "Weathering steel. Match filler for atmospheric corrosion resistance.", "Ar/CO2", 7.85, "ER80S-G / E8018-W"),
        "aluminum_2024" to MaterialSpec(34.0, 0.55..0.95, "High-strength Al-Cu. Prone to hot cracking; often not recommended for welding without special filler and procedures.", "100% Ar", 2.78, "ER2319 / special"),
        "stainless_904l" to MaterialSpec(26.0, 0.95..1.35, "Super austenitic. High Mo for corrosion. Control HI and interpass.", "Ar/CO2 or special", 8.0, "ER385 / E385"),
        "hsLA_s355" to MaterialSpec(30.5, 0.85..1.25, "Structural HSLA. Good weldability with matching filler. Control HI for thick sections.", "Ar/CO2", 7.85, "ER70S-6 / matching"),
        "nickel_alloy_825" to MaterialSpec(23.5, 1.05..1.45, "Ni-Fe-Cr. Excellent corrosion resistance. Low HI, stringer beads.", "Ar", 8.1, "ERNiFeCr-1")
    )

    data class MaterialSpec(
        val ampsPerMm: Double,
        val voltageFactor: ClosedRange<Double>,
        val note: String,
        val recommendedGas: String,
        val densityGcm3: Double = 7.85,
        val recommendedFiller: String = "Match base metal"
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
        val wfs: Double,
        val heatInput: Double,
        val travelSpeed: Double,
        val tips: List<String>,
        val riskScore: Int,
        val confidence: Int,
        val preheatNote: String? = null,
        val gasNote: String? = null,
        val passesSuggestion: String? = null,
        val depositionRate: Double? = null,
        val recommendedStickoutMm: Double? = null,
        val polarity: String? = null,
        val interpassMaxC: Int? = null,
        val fillerSuggestion: String? = null
    )

    private fun processEfficiency(process: String): Double = when (process.uppercase()) {
        "TIG", "GTAW" -> 0.6
        "SAW" -> 1.0
        "PLASMA" -> 0.7
        "LASER" -> 0.85
        "SMAW" -> 0.8
        else -> 0.8
    }

    private fun polarityFor(process: String, material: String): String {
        val p = process.uppercase()
        val m = material.lowercase()
        return when {
            p in listOf("TIG", "GTAW") && (m.contains("aluminum") || m.contains("magnesium")) -> "AC (cleaning action)"
            p in listOf("TIG", "GTAW") -> "DCEN (electrode negative)"
            p in listOf("MIG", "GMAW", "FCAW", "SAW") -> "DCEP (electrode positive)"
            p == "SMAW" && m.contains("cast") -> "DCEP or AC (check electrode)"
            p == "SMAW" -> "DCEP (most electrodes) / AC for some"
            p == "PLASMA" -> "DCEN typically"
            p == "LASER" -> "N/A (beam process)"
            else -> "DCEP typical"
        }
    }

    private fun interpassLimit(material: String): Int? {
        val m = material.lowercase()
        return when {
            m.contains("duplex") -> 150
            m.contains("stainless") -> 150
            m.contains("hardox") || m.contains("weldox") || m.contains("s690") || m.contains("cromoly") || m.contains("hsla") || m.contains("s355") -> 200
            m.contains("titanium") || m.contains("inconel") || m.contains("hastelloy") || m.contains("monel") || m.contains("825") -> 150
            m.contains("aluminum") || m.contains("magnesium") -> 100
            else -> null
        }
    }

    fun calculate(params: WeldParams): Recommendation {
        val mat = materials[params.material] ?: materials["mild_steel"]!!
        var amps = params.thicknessMm * mat.ampsPerMm

        amps *= when (params.position.uppercase()) {
            "1G", "1F", "PA" -> 1.0
            "2G", "2F", "PB" -> 0.92
            "3G", "3F", "PF" -> 0.78
            "4G", "4F", "PE" -> 0.70
            "5G", "6G" -> 0.75
            else -> 0.85
        }

        amps *= when (params.joint.lowercase()) {
            "butt", "groove" -> 1.0
            "fillet" -> 0.88
            "lap" -> 0.82
            "corner" -> 0.90
            else -> 1.0
        }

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

        val wireFactor = (params.wireDiamMm / 1.2).coerceIn(0.7, 1.4)
        amps *= wireFactor

        when (params.goal.lowercase()) {
            "max_speed" -> amps *= 1.05
            "min_hi" -> amps *= 0.92
            "max_penetration" -> amps *= 1.08
            "root_pass" -> amps *= 0.85
            "low_spatter" -> amps *= 0.95
            "high_quality" -> amps *= 0.97
            "low_distortion" -> amps *= 0.90
            "pulsed" -> amps *= 0.88
        }

        amps = amps.coerceIn(40.0, 550.0)

        val voltBase = when (params.process.uppercase()) {
            "MIG", "GMAW", "FCAW" -> 16.0 + (amps / 45.0)
            "TIG", "GTAW" -> 10.0 + (amps / 35.0)
            "SMAW" -> 18.0 + (amps / 40.0)
            "SAW" -> 26.0 + (amps / 55.0)
            "PLASMA" -> 20.0 + (amps / 40.0)
            "LASER" -> 0.0
            else -> 18.0 + (amps / 50.0)
        }
        val voltage = if (params.process.uppercase() == "LASER") 0.0 else voltBase.coerceIn(10.0, 45.0)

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
        val processTravelFactor = when (params.process.uppercase()) {
            "SAW" -> 1.15
            "LASER" -> 1.4
            "TIG", "GTAW" -> 0.75
            else -> 1.0
        }
        val travel = (baseTravel * thicknessFactor * processTravelFactor).coerceIn(80.0, 900.0)

        val eta = processEfficiency(params.process)
        val hi = if (params.process.uppercase() == "LASER") {
            eta * (amps * 0.15 * 60.0) / (travel * 1000.0)
        } else {
            eta * (amps * voltage * 60.0) / (travel * 1000.0)
        }

        val wfs = when (params.process.uppercase()) {
            "MIG", "GMAW", "FCAW" -> (amps * 0.12 * (1.2 / params.wireDiamMm)).coerceIn(2.0, 22.0)
            "SAW" -> (amps * 0.08 * (1.2 / params.wireDiamMm)).coerceIn(1.5, 12.0)
            else -> 0.0
        }

        val deposition = if (wfs > 0) {
            val area = Math.PI * (params.wireDiamMm / 2).pow(2) / 100
            val volumePerMin = area * wfs * 1000
            (volumePerMin * mat.densityGcm3 * 1e-6 * 60).roundTo(2)
        } else null

        val stickout = when (params.process.uppercase()) {
            "MIG", "GMAW" -> (12.0 + params.wireDiamMm * 2).coerceIn(10.0, 20.0)
            "FCAW" -> (15.0 + params.wireDiamMm * 3).coerceIn(12.0, 25.0)
            "SAW" -> (20.0 + params.wireDiamMm * 4).coerceIn(15.0, 35.0)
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
        if (params.material == "aluminum_7075" || params.material == "aluminum_2024") tips.add("High-strength aluminum (7075/2024) is generally considered poorly weldable; special procedures and post-weld heat treatment may be required.")
        if (params.material == "brass") tips.add("Brass: zinc fume risk — ensure good ventilation and prefer silicon bronze filler where appropriate.")
        if (params.material == "corten") tips.add("Weathering steel: use matching consumables if atmospheric corrosion resistance of the weld is required.")
        if (params.material.contains("904l") || params.material.contains("825")) tips.add("High-alloy corrosion resistant: strict HI control and cleanliness to maintain properties.")
        tips.add("Educational estimate only. Always follow approved WPS and qualified procedures.")
        tips.add("Heat input uses process efficiency factor (η=${eta}): net energy into the weld.")

        val risk = when {
            params.thicknessMm < 1.5 -> 75
            hi > 3.0 -> 70
            params.position in listOf("3G", "4G", "5G", "6G") -> 60
            params.material.contains("titanium") || params.material.contains("inconel") || params.material.contains("hastelloy") || params.material.contains("magnesium") || params.material == "aluminum_7075" || params.material == "aluminum_2024" -> 55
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
            params.material == "corten" && params.thicknessMm > 20 -> "Consider preheat for thick weathering steel sections."
            params.material.contains("s355") && params.thicknessMm > 20 -> "Consider preheat for thick HSLA sections."
            else -> null
        }

        val passes = if (params.thicknessMm > 8.0) {
            val estPasses = ((params.thicknessMm / 4.0).roundToInt()).coerceAtLeast(2)
            "Suggested multi-pass (~$estPasses passes) for thickness >8 mm."
        } else null

        val conf = when {
            params.material in materials.keys && params.thicknessMm in 1.0..30.0 && params.process.uppercase() in listOf("MIG", "GMAW", "TIG", "GTAW", "FCAW", "SMAW") -> 92
            params.material in materials.keys && params.thicknessMm in 1.0..30.0 -> 88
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
            recommendedStickoutMm = stickout?.roundTo(1),
            polarity = polarityFor(params.process, params.material),
            interpassMaxC = interpassLimit(params.material),
            fillerSuggestion = mat.recommendedFiller
        )
    }

    private fun Double.roundTo(decimals: Int): Double {
        val factor = 10.0.pow(decimals)
        return round(this * factor) / factor
    }

    fun materialKeys(): List<String> = materials.keys.sorted()

    fun materialNote(material: String): String = materials[material]?.note ?: "Unknown material"

    private val relatedMap = mapOf(
        "kcp-overview" to listOf("mode-switch", "hmi-keys", "keypad-numpad"),
        "mode-switch" to listOf("kcp-overview", "drives", "safety"),
        "keypad-numpad" to listOf("kcp-overview", "hmi-keys", "program"),
        "hmi-keys" to listOf("kcp-overview", "program", "messages"),
        "welding-basics" to listOf("mig-params", "tig-params", "safety"),
        "mig-params" to listOf("welding-basics", "diagnostics", "materials"),
        "diagnostics" to listOf("mig-params", "welding-basics", "safety"),
        "materials" to listOf("mig-params", "welding-basics", "diagnostics"),
        "safety" to listOf("mode-switch", "diagnostics", "welding-basics"),
        "drives" to listOf("mode-switch", "safety", "kcp-overview"),
        "program" to listOf("hmi-keys", "keypad-numpad", "run"),
        "run" to listOf("program", "mode-switch", "safety")
    )

    fun related(procedureId: String): List<String> = relatedMap[procedureId] ?: emptyList()

    data class QuizQuestion(
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val explanation: String
    )

    private val quizBank = listOf(
        QuizQuestion("What is the primary purpose of the enabling switch on the KCP?", listOf("Start the program", "Enable drives in T1/T2", "Switch modes", "Acknowledge messages"), 1, "The enabling switch (deadman) must be held to enable drives in teach modes."),
        QuizQuestion("In KSS 5.5, which mode is typically used for production?", listOf("T1", "T2", "AUT", "EXT"), 2, "AUT is the automatic mode for production runs."),
        QuizQuestion("What does mastering do?", listOf("Calibrates axis zero positions", "Loads a program", "Changes language", "Resets the controller"), 0, "Mastering sets the absolute zero positions for the robot axes."),
        QuizQuestion("For aluminum TIG welding, which polarity is typically used?", listOf("DCEN", "DCEP", "AC", "Pulsed DCEN only"), 2, "AC provides cleaning action for aluminum oxide."),
        QuizQuestion("Heat input is commonly calculated as?", listOf("Amps * Voltage / Travel speed", "Amps * Travel / Voltage", "Voltage / Amps * Speed", "WFS * Amps"), 0, "HI (kJ/mm) ≈ (I * V * 60) / (travel * 1000) * efficiency."),
        QuizQuestion("What is a common cause of porosity in MIG welds?", listOf("Too high travel speed", "Insufficient shielding gas or contamination", "Too low voltage", "Wrong joint type"), 1, "Porosity often comes from poor shielding, drafts, or dirty base/filler material."),
        QuizQuestion("Interpass temperature control is especially critical for?", listOf("Mild steel only", "Stainless, duplex, HSLA", "All materials equally", "Only aluminum"), 1, "Stainless, duplex and many HSLA require strict interpass limits to maintain properties."),
        QuizQuestion("Which process typically has the highest process efficiency (η) for heat input calculation?", listOf("TIG", "SAW", "Laser", "Plasma"), 1, "SAW is often taken as η ≈ 1.0."),
        QuizQuestion("For 7075 aluminum, welding is generally?", listOf("Easy with ER4043", "Not recommended without special procedures", "Done with DCEN TIG", "Identical to 6061"), 1, "7xxx series like 7075 are difficult and often avoided or require special PWHT."),
        QuizQuestion("What does error 106 typically indicate on KUKA?", listOf("Safety circuit", "Mastering required", "Drive fault", "Encoder battery"), 1, "106 is often related to mastering being required.")
    )

    fun nextQuizQuestions(count: Int = 5, exclude: Set<Int> = emptySet()): List<QuizQuestion> {
        val available = quizBank.indices.filter { it !in exclude }
        return available.shuffled().take(count).map { quizBank[it] }
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Always verify shielding gas flow and nozzle condition before starting.",
            "For stainless and duplex: keep interpass temperature under 150°C.",
            "Aluminum requires thorough cleaning with dedicated stainless brushes.",
            "Pulsed MIG helps on thin material and out-of-position work.",
            "Low-hydrogen electrodes (E7018) must be kept dry; rebake if exposed.",
            "Mastering is required after battery replacement or major mechanical changes.",
            "Safety circuit (310) issues often relate to doors, enabling switches or relays.",
            "Corten/weathering steel: use matching filler if the weld must weather too.",
            "7075 and 2024 aluminum: generally poorly weldable — check with procedure.",
            "Brass welding produces zinc fumes — ensure excellent ventilation.",
            "For high-alloy materials like 904L or 825: strict heat input control is essential.",
            "Distortion control: use balanced welding sequence and higher travel speeds."
        )
        return tips.random()
    }

    fun diagnose(issue: String): List<String> {
        val q = issue.lowercase().trim()
        return when {
            q.contains("porosity") || q.contains("pores") || q.contains("пористость") || q.contains("поры") -> listOf(
                "Проверьте чистоту стыка, масла, ржавчину, краску.",
                "Проверьте расход и состав защитного газа, утечки, засорённость сопла.",
                "Избегайте сквозняков; увеличьте расход газа при необходимости.",
                "Для алюминия — тщательная зачистка dedicated-щётками, чистый присадочный материал.",
                "Слишком длинный stickout или низкий расход газа часто дают поры."
            )
            q.contains("undercut") || q.contains("подрез") -> listOf(
                "Снизьте ток или скорость перемещения.",
                "Исправьте угол горелки/электрода (слишком большой угол).",
                "Уменьшите weave или используйте stringer beads.",
                "Проверьте правильность положения и технику на вертикали/потолок."
            )
            q.contains("lack of fusion") || q.contains("непровар") || q.contains("непроплавление") || q.contains("incomplete fusion") -> listOf(
                "Увеличьте ток / уменьшите скорость перемещения.",
                "Улучшите подготовку кромок (угол, зазор, притупление).",
                "Очистите стык от окалины, шлака, загрязнений.",
                "Проверьте правильный stickout и режим переноса (spray vs short-circuit)."
            )
            q.contains("burn") || q.contains("прожог") || q.contains("burn-through") || q.contains("burn through") -> listOf(
                "Снизьте ток, увеличьте скорость или используйте pulsed / short-circuit.",
                "Для тонкого металла — подложка, меньший диаметр проволоки/электрода.",
                "Проверьте зазор: слишком большой зазор усиливает прожог."
            )
            q.contains("spatter") || q.contains("брызг") || q.contains("разбрызгивание") -> listOf(
                "Оптимизируйте напряжение и индуктивность (для MIG).",
                "Проверьте полярность и тип газа (Ar-смеси обычно меньше брызг, чем 100% CO2).",
                "Очистите контактный наконечник и сопло; правильный stickout.",
                "Pulsed MIG значительно снижает разбрызгивание."
            )
            q.contains("crack") || q.contains("трещин") || q.contains("hot crack") || q.contains("hot cracking") || q.contains("cold crack") -> listOf(
                "Проверьте химический состав, присадочный материал и подготовку.",
                "Для высокопрочных и чувствительных — контроль HI и межпроходной температуры.",
                "Избегайте загрязнений серой, влагой и других элементов.",
                "Для алюминия 2xxx/7xxx — специальные процедуры или избегайте сварки."
            )
            q.contains("distortion") || q.contains("деформац") || q.contains("warping") -> listOf(
                "Минимизируйте тепловложение: выше скорость, pulsed, меньший ток.",
                "Используйте последовательность сварки (backstep, balanced), прихватки.",
                "Для тонкого — подложки, зажимы, иногда предварительный изгиб.",
                "Контролируйте межпроходную температуру."
            )
            q.contains("slag") || q.contains("шлак") || q.contains("inclusions") -> listOf(
                "Тщательная очистка между проходами (шлакоудаление).",
                "Правильный угол и техника для самоочистки.",
                "Для FCAW/SMAW — правильный stickout и ток.",
                "Избегайте слишком узких валиков."
            )
            q.contains("overlap") || q.contains("наплыв") -> listOf(
                "Увеличьте скорость перемещения или снизьте ток.",
                "Исправьте угол горелки — слишком «плоский» угол даёт наплыв.",
                "Улучшите подготовку и зазор."
            )
            q.contains("arc blow") || q.contains("магнитн") || q.contains("дуговой снос") -> listOf(
                "Измените расположение массы (земля) или используйте две точки заземления.",
                "Сварка навстречу магнитному полю или смена направления.",
                "AC вместо DC иногда помогает; уменьшите ток."
            )
            q.contains("wire stick") || q.contains("прилипание") || q.contains("stubbing") -> listOf(
                "Проверьте WFS vs напряжение (слишком высокая подача / низкое U).",
                "Очистите/замените контактный наконечник.",
                "Правильный stickout и исправный механизм подачи."
            )
            q.contains("excessive reinforcement") || q.contains("высокий валик") || q.contains("избыточн") -> listOf(
                "Увеличьте скорость перемещения или слегка снизьте ток/WFS.",
                "Проверьте угол и технику — слишком медленное перемещение даёт высокий валик."
            )
            q.contains("310") || q.contains("safety circuit") -> listOf(
                "Проверьте safety circuit / enabling / emergency stop цепь.",
                "Убедитесь, что все двери/ограждения и safety реле в норме.",
                "См. сообщения KSS и документацию по safety configuration."
            )
            q.contains("106") || q.contains("mastering") -> listOf(
                "Требуется mastering (калибровка осей).",
                "Выполните процедуру mastering по руководству KUKA для вашей конфигурации.",
                "Проверьте батареи энкодеров и кабели."
            )
            q.contains("314") || q.contains("encoder") || q.contains("battery") -> listOf(
                "Возможна проблема батареи энкодера или кабеля.",
                "Проверьте напряжение батарей и целостность линий энкодеров.",
                "После замены может потребоваться mastering."
            )
            q.isBlank() -> listOf("Опишите симптом или код ошибки (porosity, undercut, 310, cracks...)")
            else -> listOf(
                "Уточните симптом: porosity, undercut, lack of fusion, cracks, spatter, distortion, burn-through, slag, overlap...",
                "Для кодов KUKA укажите номер (310, 106, 314...) — будет дана более точная подсказка.",
                "Всегда сверяйтесь с официальной документацией и WPS."
            )
        }
    }
}