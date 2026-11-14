package com.weldguide.pro.data

import kotlin.math.*
import java.time.LocalDate

data class Material(
    val id: String,
    val name: String,
    val density: Double = 7.8,
    val thermalCond: Double = 40.0,
    val preheatBase: Int = 0,
    val carbonEqBase: Double = 0.25,
    val notes: String = ""
)

data class WeldParams(
    val process: String,
    val materialId: String,
    val thicknessMm: Double,
    val jointType: String,
    val position: String,
    val wireDiameterMm: Double,
    val gas: String
)

data class CalcResult(
    val currentA: Double,
    val voltageV: Double,
    val wfsMmin: Double,
    val travelSpeedMmMin: Double,
    val heatInputKJmm: Double,
    val efficiency: Double,
    val t85Approx: Double,
    val estimatedPasses: Int,
    val riskScore: Double,
    val preheatSuggestion: String,
    val interpassSuggestion: String,
    val polarity: String,
    val gasFlowLmin: Double,
    val stickOutMm: String,
    val fillerSuggestion: String,
    val edgePrep: String,
    val tips: List<String>
)

data class Defect(
    val id: String,
    val name: String,
    val causes: List<String>,
    val fixes: List<String>
)

data class DefectDiag(
    val defect: Defect,
    val confidence: Int
)

object SmartGuide {
    val materials = mapOf(
        "mild_steel" to Material("mild_steel", "Мягкая сталь", 7.85, 50.0, 0, 0.25, "S235/S275"),
        "carbon_steel" to Material("carbon_steel", "Углеродистая", 7.85, 45.0, 50, 0.40, "C-Mn"),
        "hsla" to Material("hsla", "HSLA", 7.85, 42.0, 80, 0.45, "Высокопрочная низколегир."),
        "stainless_304" to Material("stainless_304", "Нерж. 304", 8.0, 16.0, 0, 0.05, "Аустенитная"),
        "stainless_316" to Material("stainless_316", "Нерж. 316", 8.0, 15.0, 0, 0.06, "С Mo"),
        "duplex" to Material("duplex", "Дуплекс", 7.8, 15.0, 50, 0.35, "2205"),
        "al_6061" to Material("al_6061", "Al 6061", 2.7, 167.0, 0, 0.0, "Алюминий"),
        "al_5356" to Material("al_5356", "Al 5356", 2.7, 120.0, 0, 0.0, "Присадочная"),
        "ti" to Material("ti", "Титан", 4.5, 17.0, 0, 0.0, "Чистый / сплавы"),
        "cu" to Material("cu", "Медь", 8.96, 401.0, 100, 0.0, "Высокая теплопроводность"),
        "mg" to Material("mg", "Магний", 1.74, 156.0, 0, 0.0, "Лёгкий"),
        "inconel" to Material("inconel", "Inconel", 8.4, 11.0, 50, 0.2, "Никелевый сплав"),
        "ni" to Material("ni", "Никель 200", 8.9, 70.0, 0, 0.0, ""),
        "cast_iron" to Material("cast_iron", "Чугун", 7.2, 50.0, 200, 0.8, "Серый / ковкий")
    )

    private val defects = listOf(
        Defect("porosity", "Пористость", listOf("Влага", "Загрязнение", "Недостаточный газ", "Сквозняк"), listOf("Сухая проволока", "Увеличить расход газа", "Очистить поверхность")),
        Defect("crack", "Трещина", listOf("Высокий CE", "Быстрое охлаждение", "Водород", "Остаточные напряжения"), listOf("Подогрев", "Медленное охлаждение", "Низководородные электроды")),
        Defect("undercut", "Подрез", listOf("Высокий ток", "Быстрая скорость", "Неправильный угол"), listOf("Снизить ток", "Замедлить", "Корректировать угол")),
        Defect("lack_fusion", "Непровар", listOf("Низкий ток", "Быстрая скорость", "Загрязнение"), listOf("Увеличить ток", "Замедлить", "Очистить")),
        Defect("burn_through", "Прожог", listOf("Высокий ток", "Малая толщина", "Медленная скорость"), listOf("Снизить ток", "Увеличить скорость")),
        Defect("spatter", "Брызги", listOf("Неправильный газ", "Длинный stick-out", "Высокое напряжение"), listOf("Корректировать газ/полярность", "Укоротить вылет")),
        Defect("overlap", "Наплыв", listOf("Низкая скорость", "Избыток металла"), listOf("Увеличить скорость", "Снизить WFS")),
        Defect("underfill", "Недозаполнение", listOf("Низкий WFS", "Быстрая скорость"), listOf("Увеличить подачу", "Замедлить")),
        Defect("slag", "Шлак", listOf("Неправильная техника", "Загрязнение"), listOf("Правильный угол", "Очистка между проходами"))
    )

    fun calculate(params: WeldParams): CalcResult {
        val mat = materials[params.materialId] ?: materials["mild_steel"]!!
        val th = params.thicknessMm.coerceIn(1.0, 50.0)
        val wd = params.wireDiameterMm.coerceIn(0.8, 2.4)

        var baseCurrent = th * 40.0
        if (params.jointType == "fillet") baseCurrent *= 1.15
        if (params.position in listOf("3G", "4G", "5G", "6G")) baseCurrent *= 0.85
        if (mat.thermalCond > 100) baseCurrent *= 1.3

        val processFactor = when (params.process) {
            "TIG" -> 0.7
            "MMA" -> 0.9
            "SAW" -> 1.4
            "FCAW" -> 1.1
            else -> 1.0
        }
        val current = (baseCurrent * processFactor).coerceIn(50.0, 500.0)

        val voltage = when (params.process) {
            "TIG" -> 10 + th * 0.5
            "MMA" -> 20 + th * 0.8
            else -> 18 + th * 0.6 + (if (params.gas.contains("CO2")) 2.0 else 0.0)
        }.coerceIn(10.0, 35.0)

        val wfs = when (params.process) {
            "MIG", "FCAW" -> current / (15.0 * wd)
            else -> 0.0
        }.coerceIn(2.0, 20.0)

        val speed = (current * 0.8 / th).coerceIn(100.0, 800.0)

        val eta = when (params.process) {
            "TIG" -> 0.6
            "MMA" -> 0.8
            "SAW" -> 0.95
            else -> 0.8
        }
        val hi = (current * voltage * eta) / (speed * 60.0) * 3.6

        val t85 = (mat.thermalCond / 10.0) * (th / 5.0) * (1.0 / (hi + 0.1)).coerceIn(2.0, 30.0)

        val passes = max(1, ceil(th / (wd * 3.0)).toInt())

        val risk = (mat.carbonEqBase * 100 + (if (hi > 2.5) 20 else 0) + (if (params.position.contains("G") && params.position != "1G") 15 else 0)).coerceIn(0.0, 100.0)

        val preheat = if (mat.preheatBase > 0 || th > 20) "${mat.preheatBase + (th * 2).toInt()} °C" else "Не требуется"
        val interpass = if (passes > 1) "${(150 + th * 2).toInt()} °C max" else "—"

        val polarity = when (params.process) {
            "TIG" -> "DCEN (прямая)"
            "MMA" -> if (params.materialId.contains("stainless")) "DCEP" else "DCEP или AC"
            else -> "DCEP (обратная)"
        }

        val gasFlow = when {
            params.gas.contains("Ar") && params.process == "TIG" -> 8.0
            else -> 12.0 + th * 0.5
        }.coerceIn(6.0, 25.0)

        val stickOut = if (params.process == "MIG") "${(wd * 8).toInt()}-${(wd * 12).toInt()} мм" else "—"

        val filler = when {
            params.materialId.startsWith("al") -> "Al-5356 или 4043"
            params.materialId.contains("stainless") -> "ER308L / 316L"
            params.materialId == "ti" -> "Титановая проволока"
            else -> "ER70S-6 или аналог"
        }

        val edge = when {
            th > 12 -> "V-groove 60°, root gap 2-3 мм"
            th > 6 -> "V-groove 70°"
            else -> "Square butt, gap 1-2 мм"
        }

        val tips = mutableListOf(
            "Проверьте чистоту поверхности и проволоки.",
            "Используйте правильный газ и расход.",
            "Следите за углом горелки и stick-out."
        )
        if (mat.thermalCond > 150) tips.add("Высокая теплопроводность — увеличьте ток и скорость.")
        if (risk > 50) tips.add("Повышенный риск трещин — рассмотрите подогрев и низководородные материалы.")
        if (params.process == "MIG" && params.gas.contains("CO2")) tips.add("CO2 увеличивает проплавление и брызги.")

        return CalcResult(
            current, voltage, wfs, speed, hi, eta, t85, passes, risk,
            preheat, interpass, polarity, gasFlow, stickOut, filler, edge, tips
        )
    }

    fun shopBrief(params: WeldParams): String {
        val calc = calculate(params)
        return """
            Материал: ${materials[params.materialId]?.name ?: params.materialId}
            Процесс: ${params.process}, позиция ${params.position}
            Рекомендуемые: ${calc.currentA.toInt()}A / ${"%.1f".format(calc.voltageV)}V
            Скорость ~${calc.travelSpeedMmMin.toInt()} мм/мин, проходов ~${calc.estimatedPasses}
            Риск: ${calc.riskScore.toInt()}/100. ${calc.preheatSuggestion}
            KUKA: проверьте TCP, ArcTech параметры, enabling в T1.
        """.trimIndent()
    }

    fun diagnoseWithConfidence(query: String): List<DefectDiag> {
        val q = query.lowercase()
        return defects.mapNotNull { def ->
            val score = when {
                q.contains(def.name.lowercase().take(4)) || def.causes.any { q.contains(it.lowercase().take(5)) } -> 80 + (0..15).random()
                q.contains("пора") && def.id == "porosity" -> 90
                q.contains("трещ") && def.id == "crack" -> 85
                q.contains("подрез") && def.id == "undercut" -> 85
                else -> 0
            }
            if (score > 40) DefectDiag(def, score.coerceAtMost(98)) else null
        }.sortedByDescending { it.confidence }
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Перед сваркой Al тщательно очистите оксидную плёнку.",
            "Для HSLA всегда проверяйте CE и подогрев по WPS.",
            "На KCP: в T1 enabling должен быть в среднем положении.",
            "Следите за расходом газа — сквозняк = поры.",
            "Interpass температура критична для многопроходных швов.",
            "Для титана — только инертный газ и чистая среда."
        )
        return tips[LocalDate.now().dayOfYear % tips.size]
    }

    fun nextQuizQuestion(): Pair<String, List<String>> {
        val questions = listOf(
            "Что делает enabling switch на KCP в T1?" to listOf("Разрешает движение при среднем положении", "Выключает робота", "Меняет режим"),
            "Для алюминия лучше использовать?" to listOf("AC TIG или MIG с импульсом", "Только DCEN", "MMA"),
            "Высокий тепловой ввод увеличивает риск?" to listOf("Трещин и деформаций", "Пористости всегда", "Ничего")
        )
        return questions.random()
    }
}
