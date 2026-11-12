package com.weldguide.pro.data

import kotlin.math.*
import kotlin.random.Random

data class MaterialInfo(
    val name: String,
    val density: Double = 7.85,
    val thermalConductivity: Double = 45.0,
    val meltingPoint: Int = 1500,
    val carbonEquivalent: Double = 0.35,
    val preheatBase: Int = 0,
    val notes: String = ""
)

data class WeldParams(
    val process: String,
    val materialId: String,
    val thickness: Double,
    val jointType: String,
    val position: String,
    val wireDiam: Double,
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

data class DiagResult(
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

    val materials: Map<String, MaterialInfo> = mapOf(
        "mild_steel" to MaterialInfo("Конструкционная сталь", 7.85, 45.0, 1500, 0.35, 0, "Стандартный CE"),
        "stainless_304" to MaterialInfo("Нержавеющая 304", 8.0, 15.0, 1450, 0.0, 0, "Низкая теплопроводность"),
        "stainless_316" to MaterialInfo("Нержавеющая 316", 8.0, 15.0, 1400, 0.0, 0),
        "aluminum_6061" to MaterialInfo("Алюминий 6061", 2.7, 170.0, 650, 0.0, 0, "Высокая теплопроводность"),
        "inconel_625" to MaterialInfo("Inconel 625", 8.44, 9.8, 1350, 0.0, 50, "Суперсплав"),
        "duplex_2205" to MaterialInfo("Duplex 2205", 7.8, 15.0, 1450, 0.0, 100, "Дуплекс"),
        "nickel_200" to MaterialInfo("Nickel 200", 8.9, 70.0, 1455, 0.0, 0),
        "titanium" to MaterialInfo("Титан", 4.5, 17.0, 1660, 0.0, 0, "Защита инертным газом"),
        "copper" to MaterialInfo("Медь", 8.96, 400.0, 1085, 0.0, 0, "Очень высокая теплопроводность")
    )

    private val defects = listOf(
        DefectInfo("Пористость", listOf("поры", "пористость", "газовая пора", "porosity"), listOf("Загрязнение поверхности", "Недостаточный расход газа", "Влажный газ", "Длинный stick-out"), listOf("Очистить металл", "Увеличить расход газа", "Проверить газ", "Укоротить вылет")),
        DefectInfo("Трещина", listOf("трещина", "crack", "горячая трещина", "холодная"), listOf("Высокий CE", "Недостаточный подогрев", "Высокие напряжения", "Неправильный присадочный"), listOf("Подогрев", "Правильный присадочный", "Медленное охлаждение", "Снизить HI")),
        DefectInfo("Непровар", listOf("непровар", "неполный провар", "lack of fusion", "root"), listOf("Низкий ток", "Высокая скорость", "Неправильный угол", "Загрязнение"), listOf("Увеличить ток", "Снизить скорость", "Правильный угол", "Очистить")),
        DefectInfo("Подрез", listOf("подрез", "undercut"), listOf("Высокий ток", "Высокая скорость", "Неправильный угол"), listOf("Снизить ток", "Снизить скорость", "Корректировать угол")),
        DefectInfo("Прожог", listOf("прожог", "burn through", "проплавление"), listOf("Высокий ток", "Низкая скорость", "Тонкий металл"), listOf("Снизить ток", "Увеличить скорость", "Подкладка")),
        DefectInfo("Брызги", listOf("брызги", "spatter"), listOf("Неправильный газ", "Длинный stick-out", "Высокое напряжение"), listOf("Правильный газ", "Оптимизировать stick-out", "Снизить напряжение")),
        DefectInfo("Наплыв", listOf("наплыв", "overlap"), listOf("Низкая скорость", "Высокий ток", "Неправильный угол"), listOf("Увеличить скорость", "Снизить ток")),
        DefectInfo("Шлаковые включения", listOf("шлак", "slag", "включения"), listOf("Недостаточная очистка", "Низкий ток", "Неправильный угол"), listOf("Очистить между проходами", "Увеличить ток"))
    )

    fun calculate(params: WeldParams): CalcResult {
        val mat = materials[params.materialId] ?: materials["mild_steel"]!!
        val processFactor = when (params.process) {
            "MIG", "GMAW" -> 1.0
            "TIG", "GTAW" -> 0.7
            "MMA", "SMAW" -> 0.85
            "FCAW" -> 1.1
            "SAW" -> 1.3
            else -> 1.0
        }
        val positionFactor = when (params.position) {
            "1G", "1F", "PA" -> 1.0
            "2F", "PB" -> 0.95
            "3G", "PF", "PG" -> 0.85
            "4G", "PE" -> 0.8
            "5G", "6G" -> 0.75
            else -> 0.9
        }
        val baseCurrent = params.thickness * 35.0 * processFactor * positionFactor
        val current = (baseCurrent * (1.0 + (params.wireDiam - 1.2) * 0.15)).coerceIn(40.0, 450.0)
        val voltage = when (params.process) {
            "MIG", "GMAW" -> 14.0 + current * 0.04
            "TIG" -> 10.0 + current * 0.02
            "MMA" -> 20.0 + current * 0.02
            else -> 15.0 + current * 0.035
        }.coerceIn(10.0, 40.0)
        val wfs = if (params.process == "MIG" || params.process == "FCAW") {
            (current / (params.wireDiam * params.wireDiam * 8.0)).coerceIn(1.0, 20.0)
        } else 0.0
        val travel = (current * 0.8 / params.thickness.coerceAtLeast(1.0)).coerceIn(100.0, 600.0)
        val efficiency = when (params.process) {
            "MIG", "GMAW" -> 0.8
            "TIG" -> 0.6
            "MMA" -> 0.8
            "SAW" -> 0.95
            else -> 0.75
        }
        val hi = (voltage * current * 60.0) / (travel * 1000.0) * efficiency
        val t85 = (mat.thermalConductivity / 10.0) * (params.thickness / 5.0).pow(1.5) * (1.0 / hi.coerceAtLeast(0.3)).coerceIn(1.0, 30.0)
        val passes = max(1, (params.thickness / 3.5).roundToInt())
        val ce = mat.carbonEquivalent
        val risk = (ce * 80 + (params.thickness / 20.0) * 20 + if (params.position.contains("G") && params.position != "1G") 10 else 0).coerceIn(5.0, 95.0)
        val preheat = if (ce > 0.4 || params.thickness > 12 || mat.preheatBase > 0) {
            val temp = (mat.preheatBase + ce * 200 + params.thickness * 2).toInt().coerceIn(0, 250)
            "$temp °C"
        } else "Не требуется"
        val polarity = when (params.process) {
            "MIG" -> "DC+"
            "TIG" -> "DC-"
            "MMA" -> "DC+"
            else -> "DC+"
        }
        val gasFlow = when (params.process) {
            "MIG" -> 12.0 + params.wireDiam * 3
            "TIG" -> 8.0 + params.thickness
            else -> 15.0
        }
        val stickOut = when (params.process) {
            "MIG" -> "10-15 мм"
            "TIG" -> "—"
            else -> "—"
        }
        val filler = when {
            params.materialId.contains("stainless") -> "ER308L / ER316L"
            params.materialId.contains("aluminum") -> "ER4043 / ER5356"
            params.materialId.contains("inconel") -> "ERNiCrMo-3"
            else -> "ER70S-6"
        }
        val edge = when {
            params.thickness < 3 -> "Без разделки, зазор 0-1 мм"
            params.thickness < 8 -> "V-разделка 60°, притупление 1-2 мм"
            else -> "X или V-разделка, многопроходная"
        }
        val tips = mutableListOf(
            "Учебные значения. Всегда сверяйте с WPS.",
            "Для ${params.position} снизьте ток на 10-15% относительно нижнего положения.",
            "Контролируйте stick-out и расход газа."
        )
        if (mat.thermalConductivity > 100) tips.add("Высокая теплопроводность — увеличьте ток или используйте подогрев.")
        if (ce > 0.45) tips.add("Высокий CE — обязателен подогрев и контроль t8/5.")
        if (params.process == "MIG") tips.add("Для KUKA ArcTech: используйте touch sensing и seam tracking для стабильности.")

        return CalcResult(
            current, voltage, wfs, travel, hi, efficiency, t85, passes, risk,
            preheat, polarity, gasFlow, stickOut, filler, edge, tips
        )
    }

    fun shopBrief(params: WeldParams): String {
        val calc = calculate(params)
        return """
            Материал: ${materials[params.materialId]?.name ?: params.materialId}
            Процесс: ${params.process}, газ: ${params.gas}
            Рекомендуемый подогрев: ${calc.preheatSuggestion}
            Ориентир HI: ${"%.2f".format(calc.heatInputKJmm)} кДж/мм
            Проходов: ~${calc.estimatedPasses}
            Риск дефектов: ${calc.riskScore.toInt()}/100
            Совет: оптимизируйте скорость и угол для позиции ${params.position}.
            Для роботов KUKA: калибруйте TCP и используйте ArcTech.
        """.trimIndent()
    }

    fun diagnoseWithConfidence(query: String): List<DiagResult> {
        val q = query.lowercase()
        return defects.mapNotNull { def ->
            val matches = def.keywords.count { q.contains(it) }
            if (matches > 0) {
                val conf = (60 + matches * 15).coerceAtMost(95)
                DiagResult(def, conf)
            } else null
        }.sortedByDescending { it.confidence }
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Для стабильной дуги на KUKA проверяйте stick-out и расход газа каждые 30 мин.",
            "t8/5 критичен для высокопрочных сталей — держите в диапазоне 5-15 с.",
            "При сварке нержавейки используйте низкий HI и обратную защиту корня.",
            "Touch sensing на KRC2 повышает точность старта дуги.",
            "Очищайте кромки от масла и окалины — главная причина пор."
        )
        return tips.random()
    }

    fun nextAction(completedIds: Set<String>): String {
        val total = 20 // approximate
        val done = completedIds.size
        return when {
            done == 0 -> "Начните с обзора пульта KCP и базовых режимов."
            done < 5 -> "Продолжите процедуры по режимам T1/T2 и enabling."
            done < 10 -> "Перейдите к сварке и диагностике дефектов."
            else -> "Отлично! Повторите слабые темы и пройдите расширенный квиз."
        }
    }

    fun related(procedureId: String): List<String> {
        return listOf("kcp-overview", "modes", "welding-basics").filter { it != procedureId }.take(2)
    }

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        val pool = listOf(
            QuizQuestion("Что означает режим T1 на пульте KUKA?", listOf("Ручной с ограничением скорости", "Автоматический", "Внешний", "Программирование"), 0, "modes"),
            QuizQuestion("Enabling device (разрешающее устройство) нужно для:", listOf("Безопасной работы в T1/T2", "Включения питания", "Смены режима", "Диагностики"), 0, "safety"),
            QuizQuestion("Оптимальный stick-out для MIG 1.2 мм:", listOf("10-15 мм", "25-30 мм", "5 мм", "40 мм"), 0, "welding"),
            QuizQuestion("Полярность для MIG стали обычно:", listOf("DC+", "DC-", "AC", "Пульсирующая"), 0, "welding"),
            QuizQuestion("Основная причина пористости:", listOf("Загрязнение / недостаток газа", "Высокий ток", "Низкая скорость", "Толстый металл"), 0, "diagnostics"),
            QuizQuestion("Для титана критично:", listOf("Полная инертная защита", "Высокий HI", "Подогрев 300°C", "Флюс"), 0, "materials"),
            QuizQuestion("Seam tracking на KUKA помогает:", listOf("Следовать шву в реальном времени", "Увеличить скорость", "Сменить газ", "Калибровать TCP"), 0, "kuka"),
            QuizQuestion("t8/5 — это:", listOf("Время охлаждения с 800 до 500 °C", "Время дуги", "Температура подогрева", "Толщина металла"), 0, "metallurgy")
        )
        return pool.shuffled().take(count.coerceAtLeast(3).coerceAtMost(pool.size))
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weakCategories: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = 5 + completedIds.size / 3
        val weakBonus = weakCategories.size * 2
        val scoreFactor = if (lastTotal > 0 && lastScore * 100 / lastTotal < 70) 2 else 0
        return (base + weakBonus + scoreFactor).coerceIn(5, 12)
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        return """
            Сертификат об окончании учебного модуля WeldGuide Pro
            Пройдено процедур: ${completedIds.size}
            Стрик: $streak дней
            Квиз: $score / $total
            Дата: ${java.time.LocalDate.now()}
            Это учебный документ. Не заменяет официальную квалификацию.
        """.trimIndent()
    }

    fun updateSm2(quality: Int, ease: Double, interval: Int): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        val newEase = (ease + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))).coerceAtLeast(1.3)
        val newInterval = when (q) {
            0, 1 -> 1
            2 -> interval
            else -> (interval * newEase).toInt().coerceAtLeast(1)
        }
        return newEase to newInterval
    }
}
