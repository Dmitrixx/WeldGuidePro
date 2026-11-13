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
        "hsla" to MaterialInfo("HSLA / высокопрочная", 7.85, 40.0, 1480, 0.45, 50, "Контроль t8/5"),
        "stainless_304" to MaterialInfo("Нержавеющая 304", 8.0, 15.0, 1450, 0.0, 0, "Низкая теплопроводность"),
        "stainless_316" to MaterialInfo("Нержавеющая 316", 8.0, 15.0, 1400, 0.0, 0),
        "stainless_321" to MaterialInfo("Нержавеющая 321", 8.0, 16.0, 1420, 0.0, 0, "Стабилизированная Ti"),
        "aluminum_6061" to MaterialInfo("Алюминий 6061", 2.7, 170.0, 650, 0.0, 0, "Высокая теплопроводность"),
        "aluminum_5083" to MaterialInfo("Алюминий 5083", 2.66, 120.0, 570, 0.0, 0, "Морской сплав"),
        "stainless_316L" to MaterialInfo("Нержавеющая 316L", 8.0, 15.0, 1400, 0.0, 0, "Низкоуглеродистая, коррозионностойкая"),
        "aluminum_5052" to MaterialInfo("Алюминий 5052", 2.68, 138.0, 607, 0.0, 0, "Хорошая коррозионная стойкость"),
        "p91" to MaterialInfo("P91 / 9Cr-1Mo", 7.8, 25.0, 1500, 0.55, 200, "Высокотемпературная, строгий контроль t8/5"),
        "carbon_high" to MaterialInfo("Высокоуглеродистая сталь", 7.85, 42.0, 1500, 0.55, 100, "Высокий риск трещин"),
        "inconel_625" to MaterialInfo("Inconel 625", 8.44, 9.8, 1350, 0.0, 50, "Суперсплав"),
        "duplex_2205" to MaterialInfo("Duplex 2205", 7.8, 15.0, 1450, 0.0, 100, "Дуплекс"),
        "nickel_200" to MaterialInfo("Nickel 200", 8.9, 70.0, 1455, 0.0, 0),
        "titanium" to MaterialInfo("Титан", 4.5, 17.0, 1660, 0.0, 0, "Защита инертным газом"),
        "copper" to MaterialInfo("Медь", 8.96, 400.0, 1085, 0.0, 0, "Очень высокая теплопроводность"),
        "ar400" to MaterialInfo("AR400 износостойкая", 7.85, 35.0, 1500, 0.5, 150, "Высокий CE, подогрев обязателен")
    )

    private val defects = listOf(
        DefectInfo("Пористость", listOf("поры", "пористость", "газовая пора", "porosity", "gas pore"), listOf("Загрязнение поверхности", "Недостаточный расход газа", "Влажный газ", "Длинный stick-out", "Загрязнённая проволока"), listOf("Очистить металл", "Увеличить расход газа", "Проверить газ и шланги", "Укоротить вылет", "Заменить проволоку")),
        DefectInfo("Трещина", listOf("трещина", "crack", "горячая трещина", "холодная", "hot crack", "cold crack"), listOf("Высокий CE", "Недостаточный подогрев", "Высокие напряжения", "Неправильный присадочный", "Быстрое охлаждение"), listOf("Подогрев", "Правильный присадочный", "Медленное охлаждение", "Снизить HI", "Контроль водорода")),
        DefectInfo("Непровар", listOf("непровар", "неполный провар", "lack of fusion", "root", "lof"), listOf("Низкий ток", "Высокая скорость", "Неправильный угол", "Загрязнение", "Недостаточный зазор"), listOf("Увеличить ток", "Снизить скорость", "Правильный угол", "Очистить", "Проверить зазор")),
        DefectInfo("Подрез", listOf("подрез", "undercut"), listOf("Высокий ток", "Высокая скорость", "Неправильный угол", "Длинная дуга"), listOf("Снизить ток", "Снизить скорость", "Корректировать угол", "Короткая дуга")),
        DefectInfo("Прожог", listOf("прожог", "burn through", "проплавление"), listOf("Высокий ток", "Низкая скорость", "Тонкий металл", "Большой зазор"), listOf("Снизить ток", "Увеличить скорость", "Подкладка", "Уменьшить зазор")),
        DefectInfo("Брызги", listOf("брызги", "spatter"), listOf("Неправильный газ", "Длинный stick-out", "Высокое напряжение", "Загрязнённый газ"), listOf("Правильный газ", "Оптимизировать stick-out", "Снизить напряжение", "Проверить смесь газа")),
        DefectInfo("Наплыв", listOf("наплыв", "overlap"), listOf("Низкая скорость", "Высокий ток", "Неправильный угол", "Большой зазор"), listOf("Увеличить скорость", "Снизить ток", "Корректировать угол")),
        DefectInfo("Шлаковые включения", listOf("шлак", "slag", "включения", "slag inclusion"), listOf("Недостаточная очистка", "Низкий ток", "Неправильный угол", "Многослойная сварка"), listOf("Очистить между проходами", "Увеличить ток", "Правильный угол горелки")),
        DefectInfo("Несоответствие размеров", listOf("несоответствие", "distortion", "деформация"), listOf("Высокий HI", "Неравномерный нагрев", "Неправильная последовательность"), listOf("Снизить HI", "Балансировать нагрев", "Прихваты", "Прерывистая сварка")),
        DefectInfo("Недозаполнение", listOf("недозаполнение", "underfill", "недостаточное заполнение"), listOf("Низкий ток", "Высокая скорость", "Недостаточный присадочный"), listOf("Увеличить ток или снизить скорость", "Добавить присадочный", "Проверить WFS")),
        DefectInfo("Кратерная трещина", listOf("кратер", "crater crack", "трещина в кратере"), listOf("Резкое окончание дуги", "Высокие напряжения", "Неправильный crater fill"), listOf("Использовать crater fill", "Медленно затухать дугу", "Подогрев при необходимости")),
        DefectInfo("Неполное проплавление", listOf("неполное проплавление", "incomplete penetration", "непровар корня"), listOf("Низкий ток", "Большой зазор", "Неправильный угол"), listOf("Увеличить ток", "Уменьшить зазор", "Правильный угол и скорость"))
    )

    fun calculate(params: WeldParams): CalcResult {
        val mat = materials[params.materialId] ?: materials["mild_steel"]!!
        val processFactor = when (params.process) {
            "MIG", "GMAW" -> 1.0
            "TIG", "GTAW" -> 0.65
            "MMA", "SMAW" -> 0.85
            "FCAW" -> 1.15
            "SAW" -> 1.4
            else -> 1.0
        }
        val positionFactor = when (params.position) {
            "1G", "1F", "PA" -> 1.0
            "2F", "PB" -> 0.92
            "3G", "PF", "PG" -> 0.82
            "4G", "PE" -> 0.75
            "5G", "6G" -> 0.7
            else -> 0.88
        }
        val jointFactor = when (params.jointType) {
            "fillet" -> 1.1
            "lap" -> 1.05
            else -> 1.0
        }
        val baseCurrent = (params.thickness * 28.0 + 40.0) * processFactor * positionFactor * jointFactor * (1.0 + (params.wireDiam - 1.0) * 0.15)
        val current = (baseCurrent * (1.0 + (params.wireDiam - 1.2) * 0.18)).coerceIn(30.0, 500.0)
        val voltage = when (params.process) {
            "MIG", "GMAW" -> 13.5 + current * 0.038
            "TIG" -> 9.5 + current * 0.018
            "MMA" -> 19.0 + current * 0.022
            "FCAW" -> 15.0 + current * 0.035
            "SAW" -> 25.0 + current * 0.025
            else -> 14.5 + current * 0.033
        }.coerceIn(9.0, 45.0)
        val wfs = if (params.process == "MIG" || params.process == "FCAW") {
            (current / (params.wireDiam * params.wireDiam * 7.5)).coerceIn(0.8, 25.0)
        } else 0.0
        val travel = (current * 0.75 / params.thickness.coerceAtLeast(0.8)).coerceIn(80.0, 700.0)
        val efficiency = when (params.process) {
            "MIG", "GMAW" -> 0.82
            "TIG" -> 0.58
            "MMA" -> 0.78
            "FCAW" -> 0.85
            "SAW" -> 0.96
            else -> 0.75
        }
        val hi = (voltage * current * 60.0) / (travel * 1000.0) * efficiency
        val t85 = ((mat.thermalConductivity * 0.12) * (params.thickness.pow(1.5) / 10.0) * (0.8 / hi.coerceAtLeast(0.2))).coerceIn(1.0, 60.0)
        val passes = max(1, (params.thickness / 3.2).roundToInt())
        val ce = mat.carbonEquivalent
        val risk = (ce * 85 + (params.thickness / 12.0) * 20 + if (params.position != "1G" && params.position != "1F") 15 else 0 + if (mat.preheatBase > 0) 10 else 0 + if (hi > 2.5) 8 else 0).coerceIn(5.0, 99.0)
        val preheat = if (ce > 0.4 || params.thickness > 10 || mat.preheatBase > 0) {
            val temp = (mat.preheatBase + ce * 180 + params.thickness * 1.8).toInt().coerceIn(0, 300)
            "$temp °C"
        } else "Не требуется"
        val polarity = when (params.process) {
            "MIG" -> "DC+"
            "TIG" -> if (params.materialId.contains("aluminum")) "AC" else "DC-"
            "MMA" -> "DC+"
            else -> "DC+"
        }
        val gasFlow = when (params.process) {
            "MIG" -> 10.0 + params.wireDiam * 3.5 + if (params.position.contains("G")) 2 else 0
            "TIG" -> 6.0 + params.thickness * 0.8
            else -> 12.0
        }
        val stickOut = when (params.process) {
            "MIG" -> "8-15 мм"
            "TIG" -> "—"
            else -> "—"
        }
        val filler = when {
            params.materialId.contains("stainless") -> if (params.materialId.contains("316")) "ER316L" else "ER308L / ER321"
            params.materialId.contains("aluminum") -> if (params.materialId.contains("5083")) "ER5356" else "ER4043 / ER5356"
            params.materialId.contains("inconel") -> "ERNiCrMo-3"
            params.materialId.contains("duplex") -> "ER2209"
            params.materialId.contains("titanium") -> "ERTi-2 / инертный"
            params.materialId.contains("hsla") || params.materialId.contains("ar400") -> "ER70S-6 / низководородный"
            else -> "ER70S-6"
        }
        val edge = when {
            params.thickness < 2.5 -> "Без разделки, зазор 0-0.8 мм"
            params.thickness < 6 -> "V-разделка 60°, притупление 1 мм"
            params.thickness < 12 -> "V или U-разделка, многопроходная"
            else -> "X или двойная V, многопроходная + подкладка"
        }
        val tips = mutableListOf(
            "Учебные значения. Всегда сверяйте с WPS и квалификацией.",
            "Для ${params.position} снизьте ток на 10-20% относительно нижнего положения.",
            "Контролируйте stick-out, расход газа и угол горелки."
        )
        if (mat.thermalConductivity > 100) tips.add("Высокая теплопроводность — увеличьте ток или используйте подогрев/предварительный проход.")
        if (ce > 0.42) tips.add("Высокий CE — обязателен подогрев, контроль t8/5 и медленное охлаждение.")
        if (params.process == "MIG") tips.add("Для KUKA ArcTech: используйте touch sensing, seam tracking и калибруйте TCP регулярно.")
        if (params.materialId.contains("aluminum")) tips.add("Алюминий: очистка от оксида, AC для TIG, высокая скорость.")
        if (params.materialId.contains("titanium")) tips.add("Титан: полная инертная защита корня и зоны, низкий HI.")
        if (params.materialId.contains("p91") || params.materialId.contains("carbon_high")) tips.add("Строгий контроль t8/5 и подогрева, низководородные материалы.")
        if (hi > 2.0) tips.add("Высокий HI — риск деформации и снижения свойств, снизьте ток или увеличьте скорость.")

        return CalcResult(
            current, voltage, wfs, travel, hi, efficiency, t85, passes, risk,
            preheat, polarity, gasFlow, stickOut, filler, edge, tips
        )
    }

    fun shopBrief(params: WeldParams): String {
        val calc = calculate(params)
        return """
            Материал: ${materials[params.materialId]?.name ?: params.materialId}
            Процесс: ${params.process}, газ: ${params.gas}, соединение: ${params.jointType}
            Рекомендуемый подогрев: ${calc.preheatSuggestion}
            Ориентир HI: ${"%.2f".format(calc.heatInputKJmm)} кДж/мм
            Проходов: ~${calc.estimatedPasses}
            Риск дефектов: ${calc.riskScore.toInt()}/100
            Совет: оптимизируйте скорость, угол и stick-out для позиции ${params.position}.
            Для роботов KUKA: калибруйте TCP, используйте ArcTech / touch sensing / seam tracking.
        """.trimIndent()
    }

    fun diagnoseWithConfidence(query: String): List<DiagResult> {
        val q = query.lowercase()
        return defects.mapNotNull { def ->
            val matches = def.keywords.count { q.contains(it) }
            if (matches > 0) {
                val conf = (55 + matches * 12 + if (def.keywords.any { q.contains(it) && it.length > 5 }) 10 else 0).coerceAtMost(97)
                DiagResult(def, conf)
            } else null
        }.sortedByDescending { it.confidence }
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Для стабильной дуги на KUKA проверяйте stick-out и расход газа каждые 30 мин.",
            "t8/5 критичен для высокопрочных сталей — держите в диапазоне 5-15 с.",
            "При сварке нержавейки используйте низкий HI и обратную защиту корня.",
            "Touch sensing на KRC2 повышает точность старта дуги и снижает брак.",
            "Очищайте кромки от масла и окалины — главная причина пор.",
            "Для позиционной сварки снижайте ток и используйте короткую дугу.",
            "Калибровка TCP на KUKA критична для точности сварных траекторий.",
            "При высоком CE используйте низководородные присадочные и контролируйте водород.",
            "Для P91 и высокопрочных — строго следуйте WPS по t8/5 (обычно 5-20 с).",
            "На KUKA регулярно проверяйте калибровку TCP и ArcTech параметры для стабильности.",
            "Влажный газ — частая причина пористости, храните баллоны вертикально и проверяйте осушители."
        )
        return tips.random()
    }

    fun nextAction(completedIds: Set<String>): String {
        val done = completedIds.size
        return when {
            done == 0 -> "Начните с обзора пульта KCP и базовых режимов T1/T2."
            done < 4 -> "Продолжите процедуры по режимам, enabling и HMI."
            done < 8 -> "Перейдите к сварке, диагностике дефектов и калькулятору."
            done < 15 -> "Отлично! Повторите слабые темы, пройдите квиз и изучите KRL/симулятор."
            else -> "Мастер! Используйте симулятор и продвинутые квизы для закрепления."
        }
    }

    fun related(procedureId: String): List<String> {
        val map = mapOf(
            "kcp-overview" to listOf("mode-switch", "hmi-keys"),
            "modes" to listOf("kcp-overview", "safety"),
            "welding-basics" to listOf("diagnostics", "calculator"),
            "diagnostics" to listOf("welding-basics", "materials")
        )
        return map[procedureId] ?: listOf("kcp-overview", "modes")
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
            QuizQuestion("t8/5 — это:", listOf("Время охлаждения с 800 до 500 °C", "Время дуги", "Температура подогрева", "Толщина металла"), 0, "metallurgy"),
            QuizQuestion("В режиме AUT enabling:", listOf("Не требуется", "Обязателен в центре", "Только для E-STOP", "Для Space Mouse"), 0, "modes"),
            QuizQuestion("Для алюминия TIG обычно используют:", listOf("AC", "DC+", "DC-", "Пульс"), 0, "materials"),
            QuizQuestion("Touch sensing на KUKA используется для:", listOf("Определения точки старта дуги", "Смены газа", "Калибровки осей", "Диагностики приводов"), 0, "kuka"),
            QuizQuestion("Высокий углеродный эквивалент требует:", listOf("Подогрева и контроля охлаждения", "Высокого HI", "Минимального газа", "Быстрой сварки"), 0, "metallurgy"),
            QuizQuestion("ArcTech на KUKA используется для:", listOf("Управления процессом сварки", "Только JOG", "Диагностики", "Смены режима"), 0, "kuka"),
            QuizQuestion("Оптимальный расход газа для MIG 1.2 мм в нижнем положении:", listOf("10-15 л/мин", "5 л/мин", "25-30 л/мин", "40 л/мин"), 0, "welding"),
            QuizQuestion("Для P91 критичен контроль:", listOf("t8/5 и подогрева", "Только тока", "Газа CO2", "Высокой скорости"), 0, "metallurgy"),
            QuizQuestion("Seam tracking помогает снизить:", listOf("Отклонения траектории", "Расход газа", "Ток", "Скорость"), 0, "kuka")
        )
        return pool.shuffled().take(count.coerceAtLeast(3).coerceAtMost(pool.size))
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weakCategories: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = 4 + completedIds.size / 4
        val weakBonus = weakCategories.size * 2
        val scoreFactor = if (lastTotal > 0 && lastScore * 100 / lastTotal < 70) 3 else 0
        return (base + weakBonus + scoreFactor).coerceIn(5, 15)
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
