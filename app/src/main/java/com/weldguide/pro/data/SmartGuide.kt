package com.weldguide.pro.data

import kotlin.math.*

object SmartGuide {

    // ─── Materials ───────────────────────────────────────────────
    data class Material(
        val id: String,
        val name: String,
        val category: String,
        val thermalConductivity: Double, // W/m·K approx
        val carbonEquivalent: Double = 0.0, // for preheat
        val density: Double = 7.85, // g/cm³
        val meltingPoint: Int = 1500,
        val recommendedProcess: String = "MIG",
        val gas: String = "Ar/CO2 82/18",
        val filler: String = "ER70S-6",
        val preheatBase: Int = 0,
        val notes: String = ""
    )

    val materials = mapOf(
        "mild_steel" to Material("mild_steel", "S235 / Mild Steel", "steel", 50.0, 0.25, gas = "Ar/CO2 82/18", filler = "ER70S-6"),
        "s275" to Material("s275", "S275", "steel", 48.0, 0.32),
        "s355" to Material("s355", "S355", "steel", 46.0, 0.40, preheatBase = 50),
        "s355j2" to Material("s355j2", "S355J2", "steel", 46.0, 0.42, preheatBase = 50),
        "s460" to Material("s460", "S460", "steel", 42.0, 0.48, preheatBase = 100),
        "s690" to Material("s690", "S690", "steel", 38.0, 0.55, preheatBase = 150),
        "hardox" to Material("hardox", "Hardox", "steel", 40.0, 0.50, preheatBase = 100),
        "304" to Material("304", "AISI 304", "stainless", 15.0, 0.0, gas = "Ar/2-3%CO2 or Ar/He", filler = "ER308L", recommendedProcess = "TIG"),
        "304l" to Material("304l", "AISI 304L", "stainless", 15.0, 0.0, gas = "Ar/2%CO2", filler = "ER308L"),
        "316" to Material("316", "AISI 316", "stainless", 14.0, 0.0, gas = "Ar/2%CO2", filler = "ER316L"),
        "316l" to Material("316l", "AISI 316L", "stainless", 14.0, 0.0, gas = "Ar/2%CO2", filler = "ER316L"),
        "321" to Material("321", "AISI 321", "stainless", 15.0, 0.0, filler = "ER321"),
        "duplex" to Material("duplex", "Duplex 2205", "stainless", 18.0, 0.0, preheatBase = 50, filler = "ER2209"),
        "superduplex" to Material("superduplex", "Super Duplex", "stainless", 17.0, 0.0, preheatBase = 100, filler = "ER2594"),
        "6061" to Material("6061", "Al 6061", "aluminum", 160.0, 0.0, density = 2.7, meltingPoint = 650, gas = "100% Ar", filler = "ER4043", recommendedProcess = "TIG"),
        "5083" to Material("5083", "Al 5083", "aluminum", 120.0, 0.0, density = 2.66, gas = "100% Ar", filler = "ER5356"),
        "5052" to Material("5052", "Al 5052", "aluminum", 140.0, 0.0, density = 2.68, gas = "100% Ar", filler = "ER5356"),
        "6060" to Material("6060", "Al 6060", "aluminum", 200.0, 0.0, density = 2.7, gas = "100% Ar", filler = "ER4043"),
        "6063" to Material("6063", "Al 6063", "aluminum", 200.0, 0.0, density = 2.7, gas = "100% Ar", filler = "ER4043"),
        "titanium" to Material("titanium", "Titanium Gr2", "titanium", 22.0, 0.0, density = 4.5, gas = "100% Ar (purge)", filler = "ERTi-2", recommendedProcess = "TIG"),
        "inconel625" to Material("inconel625", "Inconel 625", "nickel", 10.0, 0.0, density = 8.4, gas = "Ar/He", filler = "ERNiCrMo-3", recommendedProcess = "TIG"),
        "inconel718" to Material("inconel718", "Inconel 718", "nickel", 11.0, 0.0, density = 8.2, gas = "Ar/He", filler = "ERNiFeCr-2", recommendedProcess = "TIG"),
        "nickel" to Material("nickel", "Nickel 200", "nickel", 90.0, 0.0, density = 8.9, gas = "Ar", filler = "ERNi-1"),
        "copper" to Material("copper", "Copper", "copper", 400.0, 0.0, density = 8.9, meltingPoint = 1085, gas = "Ar/He", filler = "ERCu", recommendedProcess = "TIG"),
        "cast_iron" to Material("cast_iron", "Cast Iron", "cast", 50.0, 0.8, preheatBase = 250, filler = "NiFe", recommendedProcess = "MMA")
    )

    // ─── Enums ─────────────────────────────────────────────────
    enum class JointType { BUTT, FILLET, LAP, EDGE, CORNER }
    enum class WeldPosition { PA, PB, PC, PD, PE, PF, PG }

    // ─── Result ───────────────────────────────────────────────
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
        val coolingRate: String = "",
        val hardnessRisk: String = "",
        val tips: List<String> = emptyList()
    )

    // ─── Calculate ───────────────────────────────────────────
    fun calculate(
        materialId: String,
        thickness: Double,
        processOverride: String?,
        goal: String,
        joint: JointType,
        position: WeldPosition
    ): WeldParams {
        val mat = materials[materialId] ?: materials["mild_steel"]!!
        val process = processOverride ?: autoSelectProcess(mat, thickness, goal)
        var pulsed = goal == "pulsed" || (process == "TIG" && thickness < 3.0)

        val (ampsPerMm, baseV) = baseParams(mat, process, thickness)
        var current = (ampsPerMm * thickness).toInt().coerceIn(40, 450)
        var voltage = baseV + current * 0.03 // simple current-based V

        // Position & joint adjustments
        val posFactor = positionFactor(position)
        current = (current * posFactor).toInt()
        if (joint == JointType.FILLET) current = (current * 0.9).toInt()

        // Goal adjustments
        when (goal) {
            "max_speed" -> { current = (current * 1.15).toInt(); voltage += 1.0 }
            "min_hi" -> { current = (current * 0.85).toInt(); voltage -= 0.5 }
            "penetration" -> { current = (current * 1.2).toInt() }
            "low_spatter" -> { voltage -= 0.8 }
            "pulsed" -> pulsed = true
        }

        val wireDia = selectWire(mat, process, thickness)
        val wfs = estimateWFS(current, wireDia, process)
        val travelSpeed = estimateTravelSpeed(thickness, process, goal, position)
        val arcEnergy = (current * voltage) / (travelSpeed * 1000) // kJ/mm rough
        val efficiency = processEfficiency(process)
        val heatInput = arcEnergy * efficiency

        val deposition = estimateDeposition(current, wireDia, process)
        val passes = estimatePasses(thickness, joint, process)
        val multiPass = passes > 1 || thickness > 6.0

        val preheat = calculatePreheat(mat, thickness, heatInput)
        val interpass = if (preheat != null) preheat + 50 else null

        val risk = calculateRisk(mat, thickness, heatInput, position, process, multiPass)
        val cooling = estimateCoolingRate(mat, thickness, heatInput)
        val hardness = hardnessRisk(mat, cooling, heatInput)

        val (workAng, travelAng) = angles(joint, position)
        val sequence = sequenceTip(joint, multiPass, thickness)
        val tips = buildTips(mat, process, position, risk, pulsed, hardness)

        return WeldParams(
            process = process,
            pulsed = pulsed,
            current = current,
            voltage = String.format("%.1f", voltage).toDouble(),
            wfs = wfs,
            travelSpeed = String.format("%.1f", travelSpeed).toDouble(),
            arcEnergy = String.format("%.2f", arcEnergy).toDouble(),
            heatInput = String.format("%.2f", heatInput).toDouble(),
            depositionRate = String.format("%.1f", deposition).toDouble(),
            wireDiameter = wireDia,
            passesEstimate = passes,
            riskScore = risk,
            polarity = polarity(process),
            gas = mat.gas,
            gasFlow = gasFlow(process, wireDia),
            filler = mat.filler,
            stickout = stickout(process),
            preheatTemp = preheat,
            interpassTemp = interpass,
            workAngle = workAng,
            travelAngle = travelAng,
            sequenceTip = sequence,
            multiPass = multiPass,
            coolingRate = cooling,
            hardnessRisk = hardness,
            tips = tips
        )
    }

    private fun autoSelectProcess(mat: Material, t: Double, goal: String): String {
        return when {
            mat.category == "aluminum" && t < 4 -> "TIG"
            mat.category == "titanium" || mat.category == "nickel" -> "TIG"
            mat.recommendedProcess == "TIG" && t < 6 -> "TIG"
            t > 12 && mat.category == "steel" -> "FCAW"
            goal == "low_spatter" && mat.category == "steel" -> "MIG"
            else -> mat.recommendedProcess
        }
    }

    private fun baseParams(mat: Material, process: String, t: Double): Pair<Double, Double> {
        val amps = when (process) {
            "TIG" -> 30.0 + t * 8
            "MMA" -> 40.0 + t * 12
            "FCAW" -> 35.0 + t * 10
            else -> 25.0 + t * 9 // MIG
        }
        val v = when (process) {
            "TIG" -> 10.0 + t * 0.4
            "MMA" -> 20.0 + t * 0.5
            else -> 16.0 + t * 0.6
        }
        val condFactor = (50.0 / mat.thermalConductivity).coerceIn(0.7, 1.4)
        return Pair(amps * condFactor, v)
    }

    private fun positionFactor(pos: WeldPosition): Double = when (pos) {
        WeldPosition.PA -> 1.0
        WeldPosition.PB -> 0.95
        WeldPosition.PC -> 0.85
        WeldPosition.PD -> 0.8
        WeldPosition.PE -> 0.75
        WeldPosition.PF -> 0.8
        WeldPosition.PG -> 0.7
    }

    private fun selectWire(mat: Material, process: String, t: Double): Double = when {
        process == "TIG" -> if (t < 3) 1.6 else 2.4
        t < 3 -> 0.8
        t < 8 -> 1.0
        t < 15 -> 1.2
        else -> 1.6
    }

    private fun estimateWFS(current: Int, wire: Double, process: String): String {
        if (process == "TIG" || process == "MMA") return "—"
        val base = current / (wire * 40.0)
        return String.format("%.1f м/мин", base.coerceIn(2.0, 18.0))
    }

    private fun estimateTravelSpeed(t: Double, process: String, goal: String, pos: WeldPosition): Double {
        var speed = when (process) {
            "TIG" -> 1.5 + t * 0.1
            "MMA" -> 2.0 + t * 0.15
            else -> 3.0 + t * 0.2
        }
        if (goal == "max_speed") speed *= 1.3
        if (goal == "min_hi") speed *= 1.15
        if (pos == WeldPosition.PG || pos == WeldPosition.PE) speed *= 0.7
        return speed.coerceIn(1.0, 15.0)
    }

    private fun processEfficiency(process: String): Double = when (process) {
        "TIG" -> 0.6
        "MMA" -> 0.75
        "FCAW" -> 0.85
        else -> 0.8 // MIG
    }

    private fun estimateDeposition(current: Int, wire: Double, process: String): Double {
        if (process == "TIG") return 0.3
        return (current * wire * 0.015).coerceIn(0.5, 8.0)
    }

    private fun estimatePasses(t: Double, joint: JointType, process: String): Int {
        val base = when {
            t <= 3 -> 1
            t <= 6 -> 2
            t <= 10 -> 3
            t <= 16 -> 4
            else -> 5 + ((t - 16) / 4).toInt()
        }
        return if (joint == JointType.FILLET) (base * 0.8).toInt().coerceAtLeast(1) else base
    }

    private fun calculatePreheat(mat: Material, t: Double, hi: Double): Int? {
        val ce = mat.carbonEquivalent
        val base = mat.preheatBase
        if (base == 0 && ce < 0.35 && t < 20) return null
        var pre = base + (ce * 200).toInt() + (t * 2).toInt()
        if (hi > 2.5) pre -= 20
        return pre.coerceIn(0, 350).takeIf { it > 20 }
    }

    private fun calculateRisk(mat: Material, t: Double, hi: Double, pos: WeldPosition, process: String, multi: Boolean): Int {
        var score = 20.0
        score += (t - 5).coerceAtLeast(0.0) * 1.5
        score += hi * 8
        score += when (pos) { WeldPosition.PG, WeldPosition.PE -> 15; WeldPosition.PC, WeldPosition.PD -> 8; else -> 0 }
        score += if (mat.category == "stainless" || mat.category == "nickel") 5 else 0
        score += if (multi) 5 else 0
        score -= if (process == "TIG") 10 else 0
        return score.toInt().coerceIn(5, 95)
    }

    private fun estimateCoolingRate(mat: Material, t: Double, hi: Double): String {
        val rate = (mat.thermalConductivity / (hi * t * 0.1)).coerceIn(1.0, 50.0)
        return when {
            rate > 20 -> "очень высокая (~${rate.toInt()} °C/s)"
            rate > 10 -> "высокая (~${rate.toInt()} °C/s)"
            rate > 5 -> "средняя (~${rate.toInt()} °C/s)"
            else -> "низкая (~${rate.toInt()} °C/s)"
        }
    }

    private fun hardnessRisk(mat: Material, cooling: String, hi: Double): String {
        if (mat.category != "steel") return "низкий"
        return when {
            cooling.contains("очень высокая") && hi < 1.5 -> "высокий (риск мартенсита)"
            cooling.contains("высокая") -> "средний"
            else -> "низкий"
        }
    }

    private fun polarity(process: String): String = when (process) {
        "TIG" -> "DCEN (electrode -)"
        "MMA" -> "DCEP"
        else -> "DCEP (wire +)"
    }

    private fun gasFlow(process: String, wire: Double): String = when (process) {
        "TIG" -> "8–12 л/мин"
        "FCAW" -> "12–18 л/мин"
        else -> "${(10 + wire * 5).toInt()}–${(14 + wire * 6).toInt()} л/мин"
    }

    private fun stickout(process: String): Int = when (process) {
        "TIG" -> 5
        "FCAW" -> 15
        else -> 12
    }

    private fun angles(joint: JointType, pos: WeldPosition): Pair<String, String> {
        val work = when (joint) {
            JointType.FILLET -> "45°"
            JointType.BUTT -> "90°"
            else -> "70–80°"
        }
        val travel = when (pos) {
            WeldPosition.PG -> "10–15° push"
            WeldPosition.PF -> "5–10° drag"
            else -> "10–15°"
        }
        return work to travel
    }

    private fun sequenceTip(joint: JointType, multi: Boolean, t: Double): String? {
        if (!multi) return null
        return when {
            t > 12 -> "Root → hot pass → fill → cap. Контроль interpass."
            joint == JointType.FILLET -> "Сначала root, затем fill layers."
            else -> "Multi-pass с контролем температуры между проходами."
        }
    }

    private fun buildTips(mat: Material, process: String, pos: WeldPosition, risk: Int, pulsed: Boolean, hardness: String): List<String> {
        val tips = mutableListOf<String>()
        if (risk > 60) tips += "Высокий риск: уменьшите HI, используйте preheat, контролируйте скорость."
        if (pos == WeldPosition.PG || pos == WeldPosition.PE) tips += "Позиция сложная: короткая дуга, правильный угол, возможно pulsed."
        if (mat.category == "aluminum") tips += "Алюминий: чистая поверхность, AC или pulsed, высокая WFS."
        if (mat.category == "stainless") tips += "Нержавейка: низкий HI, контролируйте interpass <150°C."
        if (pulsed) tips += "Pulsed режим снижает тепловложение и брызги."
        if (hardness.contains("высокий")) tips += "Риск высокой твёрдости: увеличьте HI или preheat."
        if (process == "TIG") tips += "TIG: высокая чистота газа, правильный stickout вольфрама."
        tips += "Всегда сверяйтесь с WPS и документацией производителя."
        return tips
    }

    // ─── Diagnostics ───────────────────────────────────────────
    data class Diagnosis(
        val defect: String,
        val probability: Int,
        val causes: List<String>,
        val fixes: List<String>
    )

    fun diagnose(symptoms: String): List<Diagnosis> {
        val s = symptoms.lowercase()
        val results = mutableListOf<Diagnosis>()

        if (s.contains("поры") || s.contains("porosity") || s.contains("пористость")) {
            results += Diagnosis("Поры / Porosity", 85, listOf("Загрязнение поверхности", "Недостаток газа", "Влажность", "Слишком длинная дуга"), listOf("Очистить металл", "Проверить расход газа", "Укоротить дугу", "Просушить присадку"))
        }
        if (s.contains("подрез") || s.contains("undercut")) {
            results += Diagnosis("Подрез / Undercut", 80, listOf("Высокая скорость", "Неправильный угол", "Высокий ток"), listOf("Снизить скорость", "Корректировать угол", "Уменьшить ток"))
        }
        if (s.contains("брызги") || s.contains("spatter")) {
            results += Diagnosis("Брызги / Spatter", 75, listOf("Высокое напряжение", "Неправильный газ", "Загрязнение"), listOf("Снизить U", "Проверить смесь", "Очистить"))
        }
        if (s.contains("непровар") || s.contains("lack of fusion") || s.contains("непроплав")) {
            results += Diagnosis("Непровар / Lack of fusion", 82, listOf("Низкий ток", "Высокая скорость", "Неправильный угол"), listOf("Увеличить ток", "Снизить скорость", "Корректировать технику"))
        }
        if (s.contains("шлак") || s.contains("slag")) {
            results += Diagnosis("Шлаковые включения", 70, listOf("Неправильная техника", "Низкий ток"), listOf("Улучшить очистку между проходами", "Увеличить ток"))
        }
        if (s.contains("прожог") || s.contains("burn through")) {
            results += Diagnosis("Прожог / Burn-through", 78, listOf("Высокий ток", "Медленная скорость", "Тонкий металл"), listOf("Снизить ток", "Увеличить скорость", "Использовать backing"))
        }
        if (s.contains("трещины") || s.contains("crack")) {
            results += Diagnosis("Трещины", 90, listOf("Высокий CE", "Быстрое охлаждение", "Высокий HI"), listOf("Preheat", "Контроль interpass", "Правильный HI"))
        }
        if (s.contains("310")) results += Diagnosis("KUKA 310 – Drive error / Axis", 88, listOf("Проблема привода", "Перегрузка", "Датчик"), listOf("Проверить drives", "Сбросить ошибку", "Проверить нагрузку"))
        if (s.contains("106")) results += Diagnosis("KUKA 106 – Safety / Enabling", 85, listOf("Enabling не в центре", "Safety circuit"), listOf("Проверить enabling", "Safety devices"))
        if (s.contains("314")) results += Diagnosis("KUKA 314 – Arc / Welding", 80, listOf("Проблема дуги", "Параметры"), listOf("Проверить WPS", "Газ, ток"))
        if (s.contains("100") || s.contains("150")) results += Diagnosis("KUKA 100/150 – System / Communication", 75, listOf("Связь", "Конфигурация"), listOf("Перезагрузка", "Проверить сеть"))
        if (s.contains("distortion") || s.contains("деформац")) results += Diagnosis("Деформация", 70, listOf("Высокий HI", "Неправильная sequence"), listOf("Снизить HI", "Правильная последовательность", "Clamping"))
        if (s.contains("incomplete root") || s.contains("непровар корня")) results += Diagnosis("Неполный корень", 77, listOf("Низкий ток root", "Плохая подготовка"), listOf("Увеличить ток root", "Правильный зазор"))

        return results.sortedByDescending { it.probability }
    }

    // ─── Helpers for UI / Progress ───────────────────────────────
    fun fuzzyMatch(query: String, text: String): Boolean {
        if (query.isBlank()) return true
        val q = query.lowercase().trim()
        val t = text.lowercase()
        if (t.contains(q)) return true
        // simple fuzzy: all chars in order
        var i = 0
        for (c in t) {
            if (i < q.length && c == q[i]) i++
        }
        return i == q.length
    }

    fun dueReviews(completed: Set<String>, lastReviewed: Map<String, Long>, ease: Map<String, Double>): List<String> {
        val now = System.currentTimeMillis()
        return completed.filter { id ->
            val last = lastReviewed[id] ?: 0L
            val factor = ease[id] ?: 2.5
            val interval = (86400000 * factor * 2).toLong() // rough SM-2 days
            now - last > interval
        }.sortedBy { lastReviewed[it] ?: 0L }
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Перед сваркой всегда проверяйте чистоту поверхности и зазор.",
            "В позиции PG уменьшайте ток на 10-15% и используйте короткую дугу.",
            "Heat Input = (U × I × 60) / (v × 1000) × η. Контролируйте η процесса.",
            "Для S355 при толщине >20 мм часто нужен preheat 50-100°C.",
            "Pulsed MIG снижает тепловложение и брызги на тонком металле.",
            "KUKA 310 часто связан с проблемами приводов или перегрузкой осей.",
            "Interpass температура для нержавейки обычно не выше 150°C.",
            "Правильный stickout для MIG: 10-15 мм, для FCAW: 15-20 мм."
        )
        val day = (System.currentTimeMillis() / 86400000).toInt()
        return tips[day % tips.size]
    }

    fun nextAction(completed: Set<String>, lastOpened: String?): String? {
        if (lastOpened != null && lastOpened !in completed) return lastOpened
        return allProcedures.firstOrNull { it.id !in completed }?.id
    }
}
