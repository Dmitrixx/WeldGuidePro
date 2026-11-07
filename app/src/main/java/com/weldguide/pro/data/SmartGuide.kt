package com.weldguide.pro.data

import kotlin.math.*

object SmartGuide {

    // ─── Materials ───────────────────────────────────────────────────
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
        "cast_iron" to Material("cast_iron", "Cast Iron", "cast", 50.0, 0.8, preheatBase = 250, filler = "NiFe", recommendedProcess = "MMA"),
        "s420" to Material("s420", "S420", "steel", 44.0, 0.45, preheatBase = 75),
        "p355" to Material("p355", "P355", "steel", 47.0, 0.38, preheatBase = 50),
        "aisi4130" to Material("aisi4130", "AISI 4130", "steel", 42.0, 0.55, preheatBase = 150, filler = "ER80S-D2"),
        "al6082" to Material("al6082", "Al 6082", "aluminum", 170.0, 0.0, density = 2.7, meltingPoint = 650, gas = "100% Ar", filler = "ER4043", recommendedProcess = "TIG"),
        "bronze" to Material("bronze", "Bronze", "copper", 50.0, 0.0, density = 8.7, gas = "Ar/He", filler = "ERCuSn", recommendedProcess = "TIG"),
        // Added for smarter coverage
        "s700" to Material("s700", "S700", "steel", 36.0, 0.60, preheatBase = 200),
        "al1050" to Material("al1050", "Al 1050", "aluminum", 230.0, 0.0, density = 2.7, gas = "100% Ar", filler = "ER1100", recommendedProcess = "TIG"),
        "hastelloy" to Material("hastelloy", "Hastelloy C276", "nickel", 9.0, 0.0, density = 8.9, gas = "Ar/He", filler = "ERNiCrMo-4", recommendedProcess = "TIG")
    )

    enum class JointType { BUTT, FILLET, LAP, EDGE, CORNER }
    enum class WeldPosition { PA, PB, PC, PD, PE, PF, PG } // ISO 6947

    data class CalcResult(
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
        val multiPass: Boolean,
        val tips: List<String>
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

    fun calculate(
        materialId: String,
        thickness: Double,
        processOverride: String?,
        goal: String,
        joint: JointType,
        position: WeldPosition
    ): CalcResult {
        val mat = materials[materialId] ?: materials["mild_steel"]!!
        val process = processOverride ?: mat.recommendedProcess
        val pulsed = goal == "pulsed" || process == "MIG" && thickness < 3.0

        // Base current A/mm adjusted by conductivity, process, position, goal
        var ampsPerMm = when (process) {
            "TIG" -> 40.0
            "MMA" -> 35.0
            "FCAW" -> 45.0
            else -> 50.0 // MIG
        }
        ampsPerMm *= (50.0 / mat.thermalConductivity).coerceIn(0.6, 1.8)
        if (position in listOf(WeldPosition.PD, WeldPosition.PE, WeldPosition.PG)) ampsPerMm *= 0.85
        if (joint == JointType.FILLET) ampsPerMm *= 1.1
        when (goal) {
            "max_speed" -> ampsPerMm *= 1.15
            "min_hi" -> ampsPerMm *= 0.9
            "penetration" -> ampsPerMm *= 1.2
            "low_spatter" -> ampsPerMm *= 0.95
        }
        val current = (ampsPerMm * thickness).toInt().coerceIn(40, 450)

        val voltage = when (process) {
            "TIG" -> 10.0 + current * 0.02
            "MMA" -> 20.0 + current * 0.04
            else -> 14.0 + current * 0.04
        }.coerceIn(10.0, 40.0)

        val wireDia = when {
            thickness < 3 -> 0.8
            thickness < 6 -> 1.0
            thickness < 12 -> 1.2
            else -> 1.6
        }
        val k = if (process == "FCAW") 80.0 else 110.0
        val wfsMmS = current / (k * wireDia * wireDia)
        val wfs = "${(wfsMmS * 60).toInt()} mm/min"

        val travelSpeed = (current * 0.15 / thickness).coerceIn(2.0, 15.0) // mm/s approx
        val eta = when (process) {
            "TIG" -> 0.6
            "MMA" -> 0.8
            else -> 0.8
        }
        val arcEnergy = (voltage * current) / (travelSpeed * 1000) // kJ/mm
        val heatInput = arcEnergy * eta

        val depRate = (wireDia * wireDia * Math.PI / 4 * mat.density * wfsMmS * 3.6 / 1000).coerceAtLeast(0.5)

        val passes = max(1, (thickness / (wireDia * 2.5)).toInt())
        val multiPass = passes > 1 || thickness > 8

        val riskBase = (mat.carbonEquivalent * 100 + thickness * 2 + (if (heatInput > 1.5) 20 else 0)).toInt()
        val riskScore = riskBase.coerceIn(10, 95)

        val cooling = if (mat.category == "steel") {
            val t85 = 1000.0 / (heatInput * 10).coerceAtLeast(1.0) // rough
            "≈${t85.toInt()} s (t8/5 est.)"
        } else "High (conductive)"
        val hardness = when {
            mat.carbonEquivalent > 0.45 && heatInput < 1.0 -> "High"
            mat.carbonEquivalent > 0.35 -> "Medium"
            else -> "Low"
        }

        val preheat = if (mat.preheatBase > 0 || mat.carbonEquivalent > 0.4) {
            (mat.preheatBase + thickness * 5).toInt().coerceAtMost(300)
        } else null
        val interpass = preheat?.let { (it + 50).coerceAtMost(250) }

        val gasFlow = when (process) {
            "TIG" -> "8-12 L/min"
            else -> "12-20 L/min"
        }

        val tips = mutableListOf<String>()
        if (multiPass) tips += "Используйте multi-pass, контролируйте interpass"
        if (riskScore > 60) tips += "Высокий риск трещин — проверьте preheat и WPS"
        if (mat.category == "aluminum") tips += "Тщательная очистка оксида, AC для TIG"
        if (position != WeldPosition.PA) tips += "В позиции $position снизьте ток на 10-15%"
        tips += "Учебные значения. Сверяйтесь с WPS и документацией."

        return CalcResult(
            process = process,
            pulsed = pulsed,
            current = current,
            voltage = String.format("%.1f", voltage).toDouble(),
            wfs = wfs,
            travelSpeed = String.format("%.1f", travelSpeed).toDouble(),
            arcEnergy = String.format("%.2f", arcEnergy).toDouble(),
            heatInput = String.format("%.2f", heatInput).toDouble(),
            depositionRate = String.format("%.2f", depRate).toDouble(),
            wireDiameter = wireDia,
            passesEstimate = passes,
            riskScore = riskScore,
            coolingRate = cooling,
            hardnessRisk = hardness,
            polarity = if (process == "TIG" || process == "MMA") "DCEN / DC+" else "DCEP",
            gas = mat.gas,
            gasFlow = gasFlow,
            filler = mat.filler,
            stickout = if (process == "MIG" || process == "FCAW") 12 else 0,
            preheatTemp = preheat,
            interpassTemp = interpass,
            workAngle = if (joint == JointType.FILLET) "45°" else "90°",
            travelAngle = if (position in listOf(WeldPosition.PF, WeldPosition.PG)) "10-15° push" else "10-20°",
            sequenceTip = if (multiPass) "Корень → заполнение → облицовка" else null,
            multiPass = multiPass,
            tips = tips
        )
    }

    fun diagnose(symptoms: String): List<Diagnosis> {
        val s = symptoms.lowercase()
        val results = mutableListOf<Diagnosis>()
        if (s.contains("поры") || s.contains("porosity")) {
            results += Diagnosis("Поры", 85, listOf("Влага в газе", "Загрязнение", "Недостаточный расход газа"), listOf("Проверить газ", "Очистить поверхность", "Увеличить flow"))
        }
        if (s.contains("подрез") || s.contains("undercut")) {
            results += Diagnosis("Подрез", 80, listOf("Высокий ток", "Быстрая скорость", "Неправильный угол"), listOf("Снизить ток", "Замедлить", "Скорректировать угол"))
        }
        if (s.contains("брызги") || s.contains("spatter")) {
            results += Diagnosis("Брызги", 75, listOf("Неправильный stickout", "Плохой газ", "Высокое напряжение"), listOf("Оптимизировать stickout", "Проверить газ", "Снизить U"))
        }
        if (s.contains("непровар") || s.contains("lack of fusion")) {
            results += Diagnosis("Непровар", 90, listOf("Низкий ток", "Загрязнение", "Плохой доступ"), listOf("Повысить ток", "Очистить", "Изменить технику"))
        }
        if (s.contains("шлак") || s.contains("slag")) {
            results += Diagnosis("Включения шлака", 70, listOf("Недостаточная очистка", "Неправильный угол"), listOf("Тщательная очистка между проходами", "Корректный угол"))
        }
        if (s.contains("прожог") || s.contains("burn through")) {
            results += Diagnosis("Прожог", 85, listOf("Высокий ток", "Медленная скорость", "Тонкий металл"), listOf("Снизить ток", "Ускорить", "Использовать backing"))
        }
        if (s.contains("трещины") || s.contains("crack")) {
            results += Diagnosis("Трещины", 80, listOf("Высокий CE", "Быстрое охлаждение", "Высокий HI"), listOf("Preheat", "Контроль interpass", "Снизить HI"))
        }
        if (s.contains("310")) results += Diagnosis("KUKA 310", 95, listOf("Ошибка приводов / safety"), listOf("Проверить enabling", "Drives ON", "Сбросить ошибку"))
        if (s.contains("106")) results += Diagnosis("KUKA 106", 90, listOf("Программная ошибка"), listOf("Проверить программу", "Мастеринг"))
        if (s.contains("314")) results += Diagnosis("KUKA 314", 90, listOf("Ошибка оси"), listOf("Проверить энкодеры", "Калибровка"))
        if (s.contains("100") || s.contains("150")) results += Diagnosis("KUKA system", 85, listOf("Системная / safety"), listOf("Перезагрузка", "Проверить кабеля"))
        if (results.isEmpty() && s.isNotBlank()) {
            results += Diagnosis("Общая диагностика", 50, listOf("Недостаточно данных"), listOf("Уточните симптом или код"))
        }
        return results
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Контролируйте t8/5 для сталей — влияет на твёрдость и трещины.",
            "Для алюминия: AC TIG + тщательная очистка оксида.",
            "Документируйте параметры в WPS.",
            "В позиции PG снижайте ток на 10-15%.",
            "Проверяйте расход газа: слишком высокий — турбулентность, низкий — поры.",
            "Stickout 10-15 мм для MIG снижает брызги.",
            "Preheat по CE и толщине предотвращает холодные трещины."
        )
        return tips[(System.currentTimeMillis() / 86400000).toInt() % tips.size]
    }

    fun fuzzyMatch(query: String, text: String): Boolean {
        if (query.isBlank()) return true
        return text.lowercase().contains(query.lowercase()) ||
               query.lowercase().split(" ").any { text.lowercase().contains(it) }
    }

    fun dueReviews(completed: Set<String>, lastReviewed: Map<String, Long>, ease: Map<String, Double>): List<String> {
        // Simple SM-2 like: due if days > interval based on ease
        val now = System.currentTimeMillis() / 86400000
        return completed.filter { id ->
            val last = lastReviewed[id] ?: 0L
            val ef = ease[id] ?: 2.5
            val interval = (1.0 * ef).toLong().coerceAtLeast(1)
            (now - last) >= interval
        }
    }

    fun updateSm2(currentEase: Double, quality: Int): Pair<Double, Int> {
        // quality 0-5, standard SM-2
        val newEase = if (quality >= 3) (currentEase + 0.1 - (5 - quality) * 0.08).coerceIn(1.3, 2.5)
                      else (currentEase - 0.2).coerceAtLeast(1.3)
        return newEase to quality
    }

    fun nextAction(completed: Set<String>, lastOpened: String?): String? {
        if (lastOpened != null && lastOpened !in completed) return lastOpened
        return allProcedures.firstOrNull { it.id !in completed }?.id
    }

    fun related(procedureId: String): List<String> {
        val proc = allProcedures.find { it.id == procedureId } ?: return emptyList()
        return allProcedures.filter { it.category == proc.category && it.id != procedureId }.take(3).map { it.id }
    }

    fun adaptiveQuizCount(completed: Set<String>, weak: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = 5 + completed.size.coerceAtMost(10)
        return if (lastTotal > 0 && lastScore * 100 / lastTotal < 70) base + 3 else base
    }

    fun generateQuizQuestions(completed: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        val candidates = allProcedures.filter { it.id in completed }
        if (candidates.isEmpty()) return emptyList()
        return candidates.shuffled().take(count.coerceAtMost(candidates.size)).map { p ->
            QuizQuestion(
                question = "Что является ключевым в процедуре «${p.title}»?",
                options = listOf("Правильный режим и safety", "Игнорировать enabling", "Максимальная скорость всегда", "Без проверки зоны"),
                correctIndex = 0,
                procedureId = p.id
            )
        }
    }

    fun generateCertificateText(completed: Set<String>, streak: Int, score: Int, total: Int): String {
        val percent = if (total > 0) score * 100 / total else 0
        return "Сертификат учебного прохождения. Пройдено процедур: ${completed.size}. Стрик: $streak дней. Результат квиза: $percent%."
    }
}
