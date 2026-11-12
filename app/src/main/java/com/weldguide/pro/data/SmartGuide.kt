package com.weldguide.pro.data

import kotlin.math.*
import kotlin.random.Random

data class MaterialInfo(
    val name: String,
    val density: Double = 7.85,
    val thermalConductivity: Double = 45.0,
    val meltingPoint: Int = 1500,
    val carbonEquivalent: Double = 0.35,
    val preheatBase: Int = 0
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
    val polarity: String,
    val gasFlowLmin: Double,
    val stickOutMm: String,
    val fillerSuggestion: String,
    val edgePrep: String,
    val tips: List<String>
)

data class DefectInfo(
    val name: String,
    val keywords: List<String>,
    val causes: List<String>,
    val fixes: List<String>
)

data class DiagnoseResult(
    val defect: DefectInfo,
    val confidence: Int
)

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val procedureId: String
)

object SmartGuide {

    val materials = mapOf(
        "mild_steel" to MaterialInfo("Мягкая сталь", carbonEquivalent = 0.30, preheatBase = 0),
        "carbon_steel" to MaterialInfo("Углеродистая сталь", carbonEquivalent = 0.42, preheatBase = 50),
        "s355j2" to MaterialInfo("S355J2", carbonEquivalent = 0.45, preheatBase = 75),
        "15crnimov" to MaterialInfo("15CrNiMoV", carbonEquivalent = 0.55, preheatBase = 100),
        "stainless_304" to MaterialInfo("Нерж. 304", thermalConductivity = 15.0, meltingPoint = 1400, carbonEquivalent = 0.0),
        "stainless_316" to MaterialInfo("Нерж. 316", thermalConductivity = 15.0, meltingPoint = 1400),
        "aluminum_6061" to MaterialInfo("Алюминий 6061", density = 2.7, thermalConductivity = 167.0, meltingPoint = 660),
        "aluminum_5052" to MaterialInfo("Алюминий 5052", density = 2.68, thermalConductivity = 138.0, meltingPoint = 650),
        "al_7075" to MaterialInfo("Al 7075", density = 2.81, thermalConductivity = 130.0, meltingPoint = 635),
        "super_duplex" to MaterialInfo("Super Duplex 2507", thermalConductivity = 15.0, carbonEquivalent = 0.0, preheatBase = 0),
        "hastelloy_c22" to MaterialInfo("Hastelloy C-22", thermalConductivity = 10.0, meltingPoint = 1390)
    )

    private val defects = listOf(
        DefectInfo("Пористость", listOf("пор", "порист", "пузырь", "газовые поры"), 
            listOf("Загрязнение кромок", "Влага в газе/проволоке", "Недостаточный расход газа", "Длинный stick-out"),
            listOf("Очистить кромки до металла", "Проверить газ и расход (15-20 л/мин)", "Укоротить stick-out", "Просушить проволоку")),
        DefectInfo("Трещина", listOf("трещ", "трещин", "холодная трещина", "горячая трещина"),
            listOf("Высокий CE / водород", "Быстрое охлаждение", "Высокие остаточные напряжения", "Неправильный подогрев"),
            listOf("Рассчитать подогрев по CE", "Снизить тепловложение", "Медленное охлаждение", "Проверить содержание водорода")),
        DefectInfo("Непровар", listOf("непровар", "не провар", "несплавление"),
            listOf("Недостаточный ток", "Высокая скорость", "Плохая подготовка кромок", "Длинный stick-out"),
            listOf("Увеличить ток", "Снизить скорость", "Подготовить кромки (V/разделка)", "Укоротить вылет")),
        DefectInfo("Подрез", listOf("подрез", "подрезы"),
            listOf("Высокий ток", "Длинная дуга", "Быстрая скорость", "Неправильный угол"),
            listOf("Снизить ток", "Укоротить дугу", "Снизить скорость", "Исправить угол горелки")),
        DefectInfo("Прожог", listOf("прожог", "прожоги"),
            listOf("Слишком высокий ток", "Малая скорость", "Тонкий металл"),
            listOf("Снизить ток", "Увеличить скорость", "Использовать подкладку")),
        DefectInfo("Брызги", listOf("брызг", "спрей", "разбрызгивание"),
            listOf("Длинная дуга", "Высокий ток", "Плохой газ", "Загрязнение"),
            listOf("Укоротить дугу", "Проверить газ", "Очистить поверхность", "Снизить напряжение")),
        DefectInfo("Наплыв", listOf("наплыв", "наплывы"),
            listOf("Низкая скорость", "Высокий ток", "Плохая техника"),
            listOf("Увеличить скорость", "Снизить ток", "Исправить угол и движение")),
        DefectInfo("Шлаковые включения", listOf("шлак", "включения", "шлаковые"),
            listOf("Плохая очистка между проходами", "Неправильный угол", "Низкий ток"),
            listOf("Очищать шлак между проходами", "Увеличить ток", "Исправить угол горелки"))
    )

    fun dailyTip(): String {
        val tips = listOf(
            "Для алюминия используйте чистый Ar и очистите поверхность до блестящего металла — оксидная плёнка губит шов.",
            "Super Duplex 2507: контролируйте тепловложение <1.5 кДж/мм, чтобы сохранить баланс фаз 50/50.",
            "При CE >0.45 обязателен подогрев. Используйте формулу CE и таблицы EN 1011.",
            "В позиции 3G/я 4G снижайте ток на 10-15% и используйте короткую дугу.",
            "Hastelloy C-22: низкое тепловложение, чистый Ar, без подогрева обычно.",
            "Проверяйте enabling в центральном положении перед любым движением в T1/T2.",
            "Al 7075 склонен к горячим трещинам — используйте низкое тепловложение и правильную присадку."
        )
        return tips.random()
    }

    fun nextAction(completedIds: Set<String>): String {
        return when {
            completedIds.isEmpty() -> "Начните с обзора пульта KCP — базовая процедура."
            completedIds.size < 5 -> "Продолжайте изучение режимов и клавиатуры."
            else -> "Пройдите квиз или повторите слабые темы по SM-2."
        }
    }

    fun recommendGas(materialId: String, process: String): String {
        return when (materialId) {
            "mild_steel", "carbon_steel", "s355j2", "15crnimov" ->
                if (process == "MIG" || process == "FCAW") "Ar/CO₂ 80/20 или 92/8" else "CO₂ или смесь"
            "aluminum_6061", "aluminum_5052", "al_7075" ->
                if (process == "TIG") "Чистый Ar" else "Ar или Ar/He"
            "stainless_304", "stainless_316" ->
                if (process == "MIG") "Ar/CO₂ 98/2 или Ar/O₂" else "Ar или Ar/H₂"
            "super_duplex" -> "Ar/CO₂ или смесь с N₂ (контроль фаз)"
            "hastelloy_c22" -> "Чистый Ar"
            else -> "Ar/CO₂ стандарт"
        }
    }

    fun calculate(params: WeldParams): CalcResult {
        val mat = materials[params.materialId] ?: materials["mild_steel"]!!
        val processFactor = when (params.process) {
            "MIG" -> 1.0
            "TIG" -> 0.65
            "MMA" -> 0.85
            "FCAW" -> 1.1
            "SAW" -> 1.3
            else -> 1.0
        }
        val posFactor = when (params.position) {
            "1G", "2F" -> 1.0
            "3G", "3F" -> 0.85
            "4G", "4F" -> 0.8
            else -> 0.75
        }
        val jointFactor = if (params.jointType == "fillet") 0.9 else 1.0

        var current = (90.0 + params.thicknessMm * 18.0) * processFactor * posFactor * jointFactor
        current = current.coerceIn(40.0, 400.0)

        val voltage = when (params.process) {
            "MIG", "FCAW" -> 18.0 + (current / 40.0)
            "TIG" -> 10.0 + (current / 50.0)
            "MMA" -> 20.0 + (current / 30.0)
            else -> 22.0
        }.coerceIn(10.0, 36.0)

        val wfs = if (params.process == "MIG" || params.process == "FCAW") {
            (current * 0.04 * (1.2 / params.wireDiameterMm.coerceAtLeast(0.8))).coerceIn(1.0, 18.0)
        } else 0.0

        val travel = (180.0 + current * 0.8) * posFactor
        val efficiency = when (params.process) {
            "MIG" -> 0.80
            "TIG" -> 0.60
            "MMA" -> 0.75
            "FCAW" -> 0.82
            "SAW" -> 0.95
            else -> 0.75
        }

        val heatInput = (current * voltage * efficiency * 60) / (travel * 1000) // кДж/мм
        val t85 = (heatInput * 8.0 / mat.thermalConductivity * 10).coerceIn(1.0, 30.0)

        val passes = max(1, ceil(params.thicknessMm / 4.0).toInt())
        val risk = (mat.carbonEquivalent * 40 + (if (params.thicknessMm > 12) 15 else 0) + (if (heatInput > 1.5) 10 else 0)).coerceIn(0.0, 100.0)

        val preheat = if (mat.carbonEquivalent > 0.4 || params.thicknessMm > 20) {
            "${mat.preheatBase + (params.thicknessMm * 2).toInt()}°C"
        } else "Не требуется"

        val polarity = when (params.process) {
            "MIG", "FCAW" -> "DC+"
            "TIG" -> if (params.materialId.contains("al")) "AC" else "DC-"
            "MMA" -> "DC+ или DC-"
            else -> "DC+"
        }

        val gasFlow = when (params.process) {
            "MIG", "FCAW" -> 15.0 + params.thicknessMm * 0.5
            "TIG" -> 8.0 + params.thicknessMm * 0.3
            else -> 12.0
        }

        val stickOut = if (params.process == "MIG" || params.process == "FCAW") "${(params.wireDiameterMm * 10).toInt()}-${(params.wireDiameterMm * 12).toInt()} мм" else "—"
        val filler = when {
            params.materialId.contains("al") -> "ER4043 / ER5356"
            params.materialId.contains("stainless") -> "ER308L / ER316L"
            params.materialId == "super_duplex" -> "ER2209"
            else -> "ER70S-6"
        }
        val edge = if (params.thicknessMm > 6 && params.jointType == "butt") "V-разделка 60°" else "Без разделки или фаска"

        val tips = mutableListOf<String>()
        if (risk > 50) tips.add("Высокий риск трещин — контроль подогрева и тепловложения.")
        if (params.position.contains("3") || params.position.contains("4")) tips.add("В вертикальной/потолочной позиции используйте короткую дугу.")
        tips.add("Газ: ${recommendGas(params.materialId, params.process)}")

        return CalcResult(
            currentA = current,
            voltageV = voltage,
            wfsMmin = wfs,
            travelSpeedMmMin = travel,
            heatInputKJmm = heatInput,
            efficiency = efficiency,
            t85Approx = t85,
            estimatedPasses = passes,
            riskScore = risk,
            preheatSuggestion = preheat,
            polarity = polarity,
            gasFlowLmin = gasFlow,
            stickOutMm = stickOut,
            fillerSuggestion = filler,
            edgePrep = edge,
            tips = tips
        )
    }

    fun shopBrief(params: WeldParams): String {
        val calc = calculate(params)
        val gas = recommendGas(params.materialId, params.process)
        return """Рекомендуемый газ: $gas
Подогрев: ${calc.preheatSuggestion}
Тепловложение: ${"%.2f".format(calc.heatInputKJmm)} кДж/мм
t8/5: ~${"%.1f".format(calc.t85Approx)} с
Риск: ${calc.riskScore.toInt()}/100
Оптимизация: контролируйте скорость и угол горелки.""".trimIndent()
    }

    fun diagnoseWithConfidence(query: String): List<DiagnoseResult> {
        if (query.isBlank()) return emptyList()
        val lower = query.lowercase()
        return defects.mapNotNull { def ->
            val matches = def.keywords.count { lower.contains(it) }
            if (matches > 0) {
                val conf = (60 + matches * 15).coerceAtMost(95)
                DiagnoseResult(def, conf)
            } else null
        }.sortedByDescending { it.confidence }
    }

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        val pool = listOf(
            QuizQuestion("Сколько позиций у enabling switch?", listOf("2", "3", "4", "5"), 1, "kcp-overview"),
            QuizQuestion("В каком режиме enabling не требуется?", listOf("T1", "T2", "AUT", "Все режимы"), 2, "mode-switch"),
            QuizQuestion("Что делает NUM на клавиатуре?", listOf("Включает CAPS", "Переключает NumPad", "Открывает меню", "Старт программы"), 1, "keypad-numpad"),
            QuizQuestion("Какой газ обычно для MIG на мягкой стали?", listOf("Чистый Ar", "Ar/CO2", "Чистый CO2 только", "He"), 1, "welding"),
            QuizQuestion("Для алюминия в TIG какая полярность?", listOf("DC+", "DC-", "AC", "Любая"), 2, "welding")
        )
        return pool.shuffled().take(count.coerceIn(3, pool.size))
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weakCategories: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = 5 + completedIds.size / 5
        val weakBonus = weakCategories.size * 2
        return (base + weakBonus).coerceIn(5, 15)
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) (score * 100 / total) else 0
        return "Учебный сертификат WeldGuide Pro\nПройдено процедур: ${completedIds.size}\nСтрик: $streak дней\nКвиз: $score/$total ($pct%)"
    }

    fun related(procedureId: String): List<String> {
        return when (procedureId) {
            "kcp-overview" -> listOf("mode-switch", "keypad-numpad")
            "mode-switch" -> listOf("kcp-overview", "hmi-keys")
            else -> emptyList()
        }
    }

    fun updateSm2(quality: Int, ease: Double, interval: Int): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        val newEase = (ease + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))).coerceAtLeast(1.3)
        val newInterval = when {
            q < 3 -> 1
            interval == 1 -> 6
            else -> (interval * newEase).toInt().coerceAtLeast(interval + 1)
        }
        return newEase to newInterval
    }
}
