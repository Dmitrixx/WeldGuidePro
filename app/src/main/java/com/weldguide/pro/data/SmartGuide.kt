package com.weldguide.pro.data

import kotlin.math.*
import java.time.LocalDate

data class Material(
    val id: String,
    val name: String,
    val density: Double = 7.8,
    val thermalCond: Double = 40.0,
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
    val travelSpeedMmMin: Int,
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
    val name: String,
    val keywords: List<String>,
    val causes: List<String>,
    val fixes: List<String>
)

data class DiagResult(val defect: Defect, val confidence: Int)

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val procedureId: String
)

object SmartGuide {

    val materials: Map<String, Material> = mapOf(
        "mild_steel" to Material("mild_steel", "Мягкая сталь", notes = "S235/S355"),
        "hsla" to Material("hsla", "HSLA / высокопрочная", preheatBase = 50, notes = "Контроль HI и водород"),
        "stainless" to Material("stainless", "Нерж. 304/316", thermalCond = 15.0, notes = "Austenitic"),
        "al_1100" to Material("al_1100", "Al 1100", density = 2.7, thermalCond = 220.0),
        "al_5052" to Material("al_5052", "Al 5052", density = 2.7, thermalCond = 140.0),
        "al_5083" to Material("al_5083", "Al 5083", density = 2.7, thermalCond = 120.0),
        "al_6061" to Material("al_6061", "Al 6061", density = 2.7, thermalCond = 170.0),
        "al_4043" to Material("al_4043", "Al 4043", density = 2.7, thermalCond = 180.0),
        "duplex_2205" to Material("duplex_2205", "Duplex 2205", thermalCond = 18.0, preheatBase = 50),
        "inconel_625" to Material("inconel_625", "Inconel 625", thermalCond = 10.0),
        "titanium" to Material("titanium", "Титан", density = 4.5, thermalCond = 20.0),
        "copper" to Material("copper", "Медь", density = 8.9, thermalCond = 400.0),
        "cast_iron" to Material("cast_iron", "Чугун", preheatBase = 200, notes = "Высокий риск трещин")
    )

    private val defects = listOf(
        Defect("Пористость", listOf("поры", "пористость", "газовая", "пузыри"), 
            listOf("Загрязнение поверхности", "Неправильный газ", "Сквозняк", "Влажная проволока"),
            listOf("Зачистить кромки", "Проверить расход газа", "Увеличить stick-out контроль", "Просушить присадку")),
        Defect("Трещина", listOf("трещина", "crack", "горячая", "холодная"), 
            listOf("Высокий HI", "Жёсткое закрепление", "Водород", "Неправильный присадочный"),
            listOf("Снизить ток/скорость", "Подогрев", "Правильный газ/присадка", "Отжиг")),
        Defect("Подрез", listOf("подрез", "undercut"), 
            listOf("Высокий ток", "Быстрая скорость", "Неправильный угол"),
            listOf("Снизить ток", "Замедлить", "Корректировать угол горелки")),
        Defect("Непровар / Lack of fusion", listOf("непровар", "непроплав", "lack of fusion", "слипание"), 
            listOf("Низкий ток", "Большой gap", "Загрязнение", "Неправильная подготовка"),
            listOf("Увеличить ток", "Правильная разделка", "Зачистка", "Многопроходная")),
        Defect("Прожог", listOf("прожог", "burn through", "дырка"), 
            listOf("Высокий ток", "Медленная скорость", "Тонкий металл"),
            listOf("Снизить ток", "Ускорить", "Подкладка", "Импульсный режим")),
        Defect("Брызги", listOf("брызги", "spatter"), 
            listOf("Высокое напряжение", "Короткий stick-out", "Загрязнение", "Неправильный газ"),
            listOf("Снизить V", "Увеличить stick-out", "Зачистить", "Ar/CO2 баланс")),
        Defect("Наплыв / Вогнутость", listOf("наплыв", "вогнутость", "convex", "concave"), 
            listOf("Низкая скорость", "Неправильный угол", "Избыток присадки"),
            listOf("Ускорить", "Корректировать технику", "Контроль подачи")),
        Defect("Шлаковые включения", listOf("шлак", "slag", "включение"), 
            listOf("Неправильная чистка", "Низкая скорость", "Неправильный угол"),
            listOf("Зачистить между проходами", "Увеличить скорость", "Корректировать угол")),
        Defect("Incomplete penetration", listOf("непроплав корня", "incomplete penetration", "корень"), 
            listOf("Низкий ток", "Большой зазор", "Плохая подготовка"),
            listOf("Увеличить ток", "Правильный зазор", "Подкладка"))
    )

    fun calculate(params: WeldParams): CalcResult {
        val mat = materials[params.materialId] ?: materials["mild_steel"]!!
        val th = params.thickness.coerceIn(0.5, 50.0)
        val wd = params.wireDiam.coerceIn(0.6, 3.2)

        val baseCurrent = when (params.process) {
            "MIG", "FCAW" -> th * 38.0 + 35
            "TIG" -> th * 30.0 + 15
            "MMA" -> th * 34.0 + 25
            "SAW" -> th * 48.0 + 70
            else -> th * 36.0
        }
        val diamFactor = (wd / 1.2).pow(1.15)
        var current = (baseCurrent * diamFactor).coerceIn(40.0, 480.0)

        val posFactor = when (params.position) {
            "3G", "4G", "5G", "6G" -> 0.82
            "2F" -> 0.92
            else -> 1.0
        }
        current *= posFactor

        if (mat.thermalCond > 150) current *= 1.18
        else if (mat.thermalCond > 80) current *= 1.08
        if (params.materialId.contains("al")) current *= 1.12
        if (params.materialId == "hsla") current *= 0.95

        val voltage = when (params.process) {
            "MIG", "FCAW" -> 15.0 + current / 20.0
            "TIG" -> 9.5 + current / 45.0
            "MMA" -> 17.5 + current / 28.0
            "SAW" -> 24.0 + current / 32.0
            else -> 19.0
        }.coerceIn(10.0, 42.0)

        val wfs = when (params.process) {
            "MIG", "FCAW" -> (current / 38.0) * (1.2 / wd).pow(1.4)
            else -> 0.0
        }.coerceIn(0.0, 22.0)

        val travel = (300.0 - th * 7.5).toInt().coerceIn(70, 650)

        val eff = when (params.process) {
            "TIG" -> 0.65
            "SAW" -> 0.96
            "MMA" -> 0.75
            else -> 0.82
        }
        val hi = (voltage * current * 60.0) / (travel * 1000.0) * eff

        val t85 = (th * th * 0.045 / (hi + 0.25)).coerceIn(0.8, 35.0)
        val passes = max(1, ceil(th / (wd * 1.6 + 0.8)).toInt())

        var risk = 18.0
        if (th > 15) risk += 18
        if (params.position in listOf("3G", "4G", "6G")) risk += 22
        if (hi > 2.2) risk += 18
        if (mat.preheatBase > 100) risk += 28
        if (params.materialId.contains("al") || params.materialId == "titanium" || params.materialId == "hsla") risk += 12
        risk = risk.coerceIn(0.0, 100.0)

        val preheat = when {
            mat.preheatBase > 0 -> "${mat.preheatBase}–${mat.preheatBase + 80} °C"
            th > 25 && params.process != "TIG" -> "80–180 °C (контроль)"
            else -> "Обычно не требуется"
        }

        val interpass = when {
            params.materialId == "stainless" || params.materialId == "duplex_2205" -> "< 150 °C"
            params.materialId == "hsla" -> "< 200 °C"
            params.materialId.contains("al") -> "Контроль < 120 °C"
            else -> "Обычно < 250 °C"
        }

        val polarity = when (params.process) {
            "TIG" -> "DCEN (прямая) / AC для Al"
            "MIG" -> "DCEP (обратная)"
            "MMA" -> "Зависит от электрода"
            else -> "DCEP"
        }

        val gasFlow = when {
            params.materialId.contains("al") || params.materialId == "titanium" -> 20.0
            params.position in listOf("3G", "4G") -> 17.0
            params.gas.contains("He") -> 22.0
            else -> 13.0 + th * 0.25
        }.coerceIn(8.0, 28.0)

        val stickOut = when (params.process) {
            "MIG" -> if (wd < 1.0) "10–14 мм" else "14–20 мм"
            else -> "—"
        }

        val filler = when {
            params.materialId.contains("al") -> if (params.materialId == "al_4043") "4043" else "AlSi5 / AlMg5 (по сплаву)"
            params.materialId == "stainless" -> "308L / 316L"
            params.materialId == "duplex_2205" -> "2209"
            params.materialId == "inconel_625" -> "Inconel 625"
            params.materialId == "titanium" -> "Ti Grade 2 / matching"
            params.materialId == "hsla" -> "ER70S-6 / matching low-H"
            else -> "ER70S-6 / matching"
        }

        val edge = when {
            th < 3 -> "Без разделки или лёгкий скос"
            th < 10 -> "V-разделка 60°, притупление 1–2 мм"
            else -> "X / U-разделка, многопроходная"
        }

        val tips = mutableListOf<String>()
        tips += "Учебные значения. Всегда сверяйте с WPS и тестируйте на образце."
        if (params.process == "MIG") tips += "Контролируйте stick-out и расход газа. Для Al — импульсный режим предпочтительнее."
        if (risk > 55) tips += "Высокий риск: уменьшите HI, используйте подогрев, контролируйте межпроходную температуру."
        if (params.position != "1G") tips += "Позиционный шов: снизьте ток на 10–18%, короткие проходы, контроль ванны."
        tips += "KUKA: проверьте TCP, ArcTech параметры (voltage/current/скорость), enabling в T1/T2."
        if (params.materialId == "hsla") tips += "HSLA: низкий водород, контроль t8/5, предварительная термообработка."

        return CalcResult(
            currentA = current,
            voltageV = voltage,
            wfsMmin = wfs,
            travelSpeedMmMin = travel,
            heatInputKJmm = hi,
            efficiency = eff,
            t85Approx = t85,
            estimatedPasses = passes,
            riskScore = risk,
            preheatSuggestion = preheat,
            interpassSuggestion = interpass,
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
        return """
            Процесс: ${params.process} | Материал: ${materials[params.materialId]?.name ?: params.materialId}
            Толщина ${params.thickness} мм, ${params.jointType}, позиция ${params.position}
            Рекомендуемый старт: ${calc.currentA.toInt()} A / ${"%.1f".format(calc.voltageV)} V
            Скорость ~${calc.travelSpeedMmMin} мм/мин, HI ~${"%.2f".format(calc.heatInputKJmm)} кДж/мм
            Interpass: ${calc.interpassSuggestion}
            Подготовка: ${calc.edgePrep}
            Присадка: ${calc.fillerSuggestion}
            Внимание: учебные ориентиры. Квалифицированный персонал и WPS обязательны.
        """.trimIndent()
    }

    fun diagnoseWithConfidence(query: String): List<DiagResult> {
        val q = query.lowercase()
        return defects.mapNotNull { def ->
            val matches = def.keywords.count { q.contains(it) }
            if (matches > 0) {
                val conf = (matches * 35 + 25).coerceAtMost(96)
                DiagResult(def, conf)
            } else null
        }.sortedByDescending { it.confidence }
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Перед сваркой Al всегда зачищайте оксидную плёнку и используйте чистый Ar.",
            "В T1/T2 enabling — только центральное положение. Три позиции: отпущено / центр / паника.",
            "Контролируйте межпроходную температуру для нержавейки и duplex — обычно <150 °C.",
            "Для позиционных швов снижайте ток и используйте короткие дуги.",
            "Проверяйте TCP перед запуском программы сварки на KUKA.",
            "Водород — главный враг трещин в высокопрочных сталях. Сушите электроды и флюс.",
            "Импульсный MIG отлично работает на тонком Al и нержавейке.",
            "ArcTech на KUKA: настройте параметры дуги под конкретный процесс и проверьте синхронизацию.",
            "Для титана используйте трайлинг-щит и чистый Ar, избегайте загрязнений.",
            "SM-2: повторяйте слабые темы чаще — это ускоряет обучение."
        )
        val day = LocalDate.now().dayOfYear
        return tips[day % tips.size]
    }

    fun nextAction(completedIds: Set<String>): String {
        val allIds = listOf("kcp-overview", "mode-switch", "keypad-numpad", "hmi-keys")
        val next = allIds.firstOrNull { it !in completedIds }
        return if (next != null) "Рекомендуем изучить: $next" else "Отлично! Повторите слабые темы или пройдите квиз."
    }

    fun updateSm2(quality: Int, ease: Double, interval: Int): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        var newEase = ease + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))
        if (newEase < 1.3) newEase = 1.3
        val newInterval = when {
            q < 3 -> 1
            interval <= 1 -> 6
            else -> (interval * newEase).toInt().coerceAtLeast(1)
        }
        return newEase to newInterval
    }

    fun adaptiveQuizCount(completed: Set<String>, weak: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = when {
            completed.size < 3 -> 5
            completed.size < 8 -> 8
            else -> 12
        }
        return if (lastTotal > 0 && lastScore * 100 / lastTotal < 70) base + 2 else base
    }

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        val pool = listOf(
            QuizQuestion("В каком режиме enabling обязателен и должен быть в центральном положении?",
                listOf("AUT", "T1 / T2", "AUT EXT", "Любом"), 1, "mode-switch"),
            QuizQuestion("Что означает E-STOP на пульте KCP?",
                listOf("Аварийный останов", "Включение приводов", "Смена режима", "Старт программы"), 0, "kcp-overview"),
            QuizQuestion("Типичная полярность для MIG на стали?",
                listOf("DCEN", "DCEP", "AC", "Без разницы"), 1, "kcp-overview"),
            QuizQuestion("Для алюминия в TIG чаще используют:",
                listOf("Только DCEN", "AC или DCEN с чистым Ar", "DCEP", "Без газа"), 1, "kcp-overview"),
            QuizQuestion("Heat Input измеряется в:",
                listOf("Амперах", "кДж/мм", "Ватах", "мм/мин"), 1, "kcp-overview"),
            QuizQuestion("Три позиции enabling switch:",
                listOf("Вкл / Выкл / Авто", "Отпущено / Центр / Паника", "Медленно / Быстро / Стоп", "T1 / T2 / AUT"), 1, "mode-switch"),
            QuizQuestion("Что делать при высоком риске трещин?",
                listOf("Увеличить ток", "Подогрев + контроль HI + правильная присадка", "Ускорить сварку", "Игнорировать"), 1, "kcp-overview"),
            QuizQuestion("Клавиша STOP на KCP:",
                listOf("Аварийный останов", "Остановка программы", "Выключение приводов", "Смена окна"), 1, "kcp-overview"),
            QuizQuestion("t8/5 — это:",
                listOf("Время охлаждения 800-500°C", "Ток сварки", "Расход газа", "Диаметр проволоки"), 0, "kcp-overview"),
            QuizQuestion("Для HSLA важно:",
                listOf("Высокий HI", "Контроль водорода и t8/5", "Игнорировать подогрев", "Быстрая скорость"), 1, "kcp-overview"),
            QuizQuestion("ArcTech используется для:",
                listOf("Управления сварочными параметрами", "Движения робота", "Диагностики приводов", "Смены режима"), 0, "kcp-overview")
        )
        return pool.shuffled().take(count.coerceAtMost(pool.size))
    }

    fun generateCertificateText(completed: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) score * 100 / total else 0
        return "Учебный прогресс: ${completed.size} процедур, стрик $streak дн., квиз $score/$total ($pct%). Продолжайте практиковаться!"
    }
}
