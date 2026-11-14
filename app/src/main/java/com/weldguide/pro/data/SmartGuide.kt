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

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val procedureId: String = ""
)

object SmartGuide {
    val materials = mapOf(
        "mild_steel" to Material("mild_steel", "Мягкая сталь", 7.85, 50.0, 0, 0.25, "S235/S275"),
        "s355" to Material("s355", "S355", 7.85, 48.0, 50, 0.42, "Конструкционная"),
        "s420" to Material("s420", "S420", 7.85, 45.0, 70, 0.44, "Высокопрочная"),
        "s690" to Material("s690", "S690", 7.85, 40.0, 100, 0.48, "Высокопрочная"),
        "s960" to Material("s960", "S960", 7.85, 38.0, 120, 0.52, "Ультравысокопрочная"),
        "carbon_steel" to Material("carbon_steel", "Углеродистая", 7.85, 45.0, 50, 0.40, "C-Mn"),
        "hsla" to Material("hsla", "HSLA", 7.85, 42.0, 80, 0.45, "Высокопрочная низколегир."),
        "hardox" to Material("hardox", "Hardox", 7.85, 40.0, 100, 0.50, "Износостойкая"),
        "stainless_304" to Material("stainless_304", "Нерж. 304", 8.0, 16.0, 0, 0.05, "Аустенитная"),
        "stainless_316" to Material("stainless_316", "Нерж. 316", 8.0, 15.0, 0, 0.06, "С Mo"),
        "stainless_321" to Material("stainless_321", "Нерж. 321", 8.0, 15.5, 0, 0.05, "Стабилизированная"),
        "duplex" to Material("duplex", "Дуплекс", 7.8, 15.0, 50, 0.35, "2205"),
        "al_6061" to Material("al_6061", "Al 6061", 2.7, 167.0, 0, 0.0, "Алюминий"),
        "al_5356" to Material("al_5356", "Al 5356", 2.7, 120.0, 0, 0.0, "Присадочная"),
        "al_4043" to Material("al_4043", "Al 4043", 2.7, 150.0, 0, 0.0, "Si-присадка"),
        "al_5083" to Material("al_5083", "Al 5083", 2.66, 117.0, 0, 0.0, "Морской"),
        "al_7075" to Material("al_7075", "Al 7075", 2.81, 130.0, 0, 0.0, "Высокопрочный"),
        "ti" to Material("ti", "Титан", 4.5, 17.0, 0, 0.0, "Чистый / сплавы"),
        "cu" to Material("cu", "Медь", 8.96, 401.0, 100, 0.0, "Высокая теплопроводность"),
        "mg" to Material("mg", "Магний", 1.74, 156.0, 0, 0.0, "Лёгкий"),
        "inconel" to Material("inconel", "Inconel", 8.4, 11.0, 50, 0.2, "Никелевый сплав"),
        "ni" to Material("ni", "Никель 200", 8.9, 70.0, 0, 0.0, ""),
        "9ni" to Material("9ni", "9% Ni", 7.9, 25.0, 50, 0.15, "Криогенная"),
        "cast_iron" to Material("cast_iron", "Чугун", 7.2, 50.0, 200, 0.8, "Серый / ковкий")
    )

    private val defects = listOf(
        Defect("porosity", "Пористость", listOf("Влага", "Загрязнение", "Недостаточный газ", "Сквозняк", "Длинный stick-out", "Оксиды"), listOf("Сухая проволока", "Увеличить расход газа", "Очистить поверхность", "Защитить от сквозняка", "Короткий вылет")),
        Defect("crack", "Трещина", listOf("Высокий CE", "Быстрое охлаждение", "Водород", "Остаточные напряжения", "Высокий HI"), listOf("Подогрев", "Медленное охлаждение", "Низководородные электроды", "Контроль interpass", "Снизить HI")),
        Defect("hydrogen_crack", "Водородная трещина", listOf("Водород в металле", "Высокий CE", "Быстрое охлаждение", "Напряжения"), listOf("Низководородные материалы", "Подогрев", "Медленное охлаждение", "Дегазация")),
        Defect("undercut", "Подрез", listOf("Высокий ток", "Быстрая скорость", "Неправильный угол", "Длинная дуга"), listOf("Снизить ток", "Замедлить", "Корректировать угол", "Короткая дуга")),
        Defect("lack_fusion", "Непровар", listOf("Низкий ток", "Быстрая скорость", "Загрязнение", "Неправильный угол", "Большой зазор"), listOf("Увеличить ток", "Замедлить", "Очистить", "Изменить угол", "Уменьшить зазор")),
        Defect("lack_of_fusion_root", "Непровар корня", listOf("Малый зазор", "Большой root face", "Низкий ток", "Неправильный угол"), listOf("Увеличить зазор", "Уменьшить root face", "Увеличить ток", "Правильная техника")),
        Defect("burn_through", "Прожог", listOf("Высокий ток", "Малая толщина", "Медленная скорость", "Большой зазор"), listOf("Снизить ток", "Увеличить скорость", "Использовать импульс", "Подкладка")),
        Defect("spatter", "Брызги", listOf("Неправильный газ", "Длинный stick-out", "Высокое напряжение", "CO2", "Влага"), listOf("Корректировать газ/полярность", "Укоротить вылет", "Снизить напряжение", "Смесь Ar/CO2")),
        Defect("overlap", "Наплыв", listOf("Низкая скорость", "Избыток металла", "Неправильный угол"), listOf("Увеличить скорость", "Снизить WFS", "Корректировать угол")),
        Defect("underfill", "Недозаполнение", listOf("Низкий WFS", "Быстрая скорость", "Неправильный угол"), listOf("Увеличить подачу", "Замедлить", "Корректировать угол")),
        Defect("slag", "Шлак", listOf("Неправильная техника", "Загрязнение", "Неправильный угол", "Быстрая скорость"), listOf("Правильный угол", "Очистка между проходами", "Замедлить")),
        Defect("distortion", "Деформация", listOf("Высокий HI", "Несимметричная сварка", "Жёсткое закрепление", "Большая толщина"), listOf("Снизить HI", "Последовательность сварки", "Предварительный изгиб", "Более мелкие проходы")),
        Defect("incomplete_penetration", "Неполное проплавление", listOf("Низкий ток", "Большой root face", "Малый зазор", "Быстрая скорость"), listOf("Увеличить ток", "Уменьшить root face", "Увеличить зазор", "Замедлить")),
        Defect("cold_lap", "Холодный наплыв", listOf("Низкая температура ванны", "Быстрая скорость", "Неправильный угол"), listOf("Замедлить", "Увеличить ток", "Корректировать угол")),
        Defect("arc_strike", "Прожог дуги / Arc strike", listOf("Случайное касание", "Неправильный старт"), listOf("Избегать касаний вне шва", "Шлифовать повреждения", "Правильный старт"))
    )

    fun calculate(params: WeldParams): CalcResult {
        val mat = materials[params.materialId] ?: materials["mild_steel"]!!
        val th = params.thicknessMm.coerceIn(0.5, 60.0)
        val wd = params.wireDiameterMm.coerceIn(0.6, 2.4)

        // Более точные базовые токи (A/mm)
        var basePerMm = when (params.process) {
            "MIG", "FCAW" -> when {
                th < 2.0 -> 45.0
                th < 4.0 -> 42.0
                th < 8.0 -> 38.0
                th < 16.0 -> 35.0
                else -> 32.0
            }
            "TIG" -> when {
                th < 2.0 -> 35.0
                th < 5.0 -> 30.0
                else -> 25.0
            }
            "MMA" -> when {
                th < 4.0 -> 40.0
                th < 10.0 -> 35.0
                else -> 32.0
            }
            "SAW" -> 50.0
            else -> 38.0
        }
        if (params.jointType == "fillet") basePerMm *= 1.25
        if (params.jointType == "lap") basePerMm *= 1.15
        if (params.position in listOf("3G", "4G", "5G", "6G", "3F", "4F")) basePerMm *= 0.72
        if (mat.thermalCond > 100) basePerMm *= 1.4
        if (mat.thermalCond < 20) basePerMm *= 0.80
        if (params.materialId in listOf("s690", "s960", "hsla", "hardox")) basePerMm *= 0.88

        val current = (basePerMm * th).coerceIn(25.0, 600.0)

        val voltage = when (params.process) {
            "TIG" -> 11.0 + th * 0.28 + (if (params.materialId.startsWith("al")) 3.0 else 0.0)
            "MMA" -> 18.0 + th * 0.55
            "SAW" -> 26.0 + th * 0.35
            else -> 15.5 + th * 0.45 + (if (params.gas.contains("CO2", ignoreCase = true) && !params.gas.contains("Ar", ignoreCase = true)) 2.5 else 0.0)
        }.coerceIn(10.0, 42.0)

        val wfs = when (params.process) {
            "MIG", "FCAW" -> (current / (8.5 + wd * 7.5)).coerceIn(0.8, 35.0)
            else -> 0.0
        }

        val speed = (current * 0.72 / max(th * 0.85, 1.0) * 90).coerceIn(40.0, 1400.0)

        val eta = when (params.process) {
            "TIG" -> 0.55
            "MMA" -> 0.75
            "SAW" -> 0.95
            "FCAW" -> 0.80
            else -> 0.78
        }
        val hi = (voltage * current * 60.0) / (speed * 1000.0) * eta

        val t0 = if (mat.preheatBase > 0) mat.preheatBase.toDouble() else 20.0
        val t85 = ((6700 - 5 * t0) * hi * (1.0 / (500 - t0) - 1.0 / (800 - t0))).coerceIn(0.4, 100.0)

        val passes = max(1, ceil(th / (wd * 2.0)).toInt())

        val risk = (mat.carbonEqBase * 160 + (if (hi > 2.5) 28 else if (hi > 1.5) 14 else 0) + (if (params.position !in listOf("1G", "1F", "2F", "2G")) 20 else 0) + (if (th > 20) 18 else if (th > 10) 10 else 0) + (if (mat.thermalCond > 150) 12 else 0) + (if (params.materialId in listOf("s690", "s960", "hardox")) 15 else 0)).coerceIn(0.0, 100.0)

        val preheat = if (mat.preheatBase > 0 || th > 12 || risk > 40 || mat.carbonEqBase > 0.35) "${(mat.preheatBase + th * 2.2 + (if (risk > 70) 50 else if (risk > 55) 25 else 0)).toInt()} °C" else "Не требуется"
        val interpass = if (passes > 1) "${(120 + th * 2.0).toInt()} °C max" else "—"

        val polarity = when (params.process) {
            "TIG" -> if (params.materialId.startsWith("al")) "AC" else "DCEN (прямая)"
            "MMA" -> if (params.materialId.contains("stainless") || params.materialId == "duplex") "DCEP" else "DCEP или AC"
            else -> "DCEP (обратная)"
        }

        val gasFlow = when {
            params.process == "TIG" -> if (params.materialId.startsWith("al")) 14.0 else 9.0
            params.gas.contains("Ar", ignoreCase = true) -> 10.0 + th * 0.25
            else -> 14.0 + th * 0.35
        }.coerceIn(5.0, 40.0)

        val stickOut = if (params.process == "MIG" || params.process == "FCAW") "${(wd * 6).toInt()}-${(wd * 14).toInt()} мм" else "—"

        val filler = when {
            params.materialId.startsWith("al") -> "Al-5356 / 4043 / 5183 / 5556 / 4047"
            params.materialId.contains("stainless") -> "ER308L / 316L / 309L / 347"
            params.materialId == "ti" -> "Титановая проволока (ERTi-2 / ERTi-5)"
            params.materialId == "duplex" -> "ER2209"
            params.materialId == "inconel" -> "ERNiCrMo-3 / 625"
            params.materialId in listOf("s355", "hsla", "s420") -> "ER70S-6 / ER80S-D2"
            params.materialId in listOf("s690", "s960", "hardox") -> "Matching / ER110S-G / ER120S-G"
            params.materialId == "9ni" -> "ERNiCrMo-3 / matching"
            else -> "ER70S-6 / ER70S-3"
        }

        val edge = when {
            th > 30 -> "Double-V / X-groove, root gap 4-6 мм, root face 1-2 мм"
            th > 20 -> "V или double-V, root gap 3-5 мм, root face 1-2 мм"
            th > 12 -> "V-groove 60°, root gap 2-4 мм, root face 1 мм"
            th > 6 -> "V-groove 60-70°, gap 1.5-3 мм"
            th > 3 -> "V-groove 70° или square с зазором 1-2 мм"
            else -> "Square butt, gap 0.5-1.5 мм"
        }

        val tips = mutableListOf(
            "Проверьте чистоту поверхности, кромок и проволоки перед сваркой.",
            "Контролируйте расход газа и защищайте зону от сквозняка.",
            "Следите за углом горелки (10-15°), stick-out и скоростью."
        )
        if (mat.thermalCond > 150) tips.add("Высокая теплопроводность (Al/Cu) — увеличьте ток, используйте импульс и/или подогрев.")
        if (risk > 50) tips.add("Повышенный риск трещин — обязательный подогрев, низководородные материалы, контроль t8/5 и interpass.")
        if (params.process == "MIG" && params.gas.contains("CO2", ignoreCase = true) && !params.gas.contains("Ar")) tips.add("Чистый CO2: больше проплавления и брызг, рассмотрите Ar/CO2 80/20 или 90/10.")
        if (params.materialId == "ti") tips.add("Титан: полная инертная защита (газ + трейлинг), чистая среда, никаких загрязнений и влаги.")
        if (params.position.contains("4") || params.position.contains("6")) tips.add("Потолочные/сложные позиции: ток -15-25%, короткие проходы, контроль ванны.")
        if (params.materialId.startsWith("al")) tips.add("Al: очистка оксидной плёнки, AC или импульсный MIG, правильный газ (Ar или Ar/He).")
        if (params.materialId in listOf("s690", "s960", "hardox")) tips.add("Высокопрочные стали: строгий контроль HI и t8/5, matching filler, подогрев по WPS.")
        if (th < 2) tips.add("Тонкий лист: используйте импульс, низкий ток, высокую скорость, подкладку.")
        if (params.materialId == "cast_iron") tips.add("Чугун: низкий ток, короткий шов, подогрев, специальные электроды (Ni-based).")

        return CalcResult(
            current, voltage, wfs, speed, hi, eta, t85, passes, risk,
            preheat, interpass, polarity, gasFlow, stickOut, filler, edge, tips
        )
    }

    fun shopBrief(params: WeldParams): String {
        val calc = calculate(params)
        return """
            Материал: ${materials[params.materialId]?.name ?: params.materialId}
            Процесс: ${params.process}, позиция ${params.position}, соед. ${params.jointType}
            Рекомендуемые: ${calc.currentA.toInt()}A / ${"%.1f".format(calc.voltageV)}V
            WFS ~${"%.1f".format(calc.wfsMmin)} м/мин, скорость ~${calc.travelSpeedMmMin.toInt()} мм/мин
            HI: ${"%.2f".format(calc.heatInputKJmm)} кДж/мм, проходов ~${calc.estimatedPasses}
            Риск: ${calc.riskScore.toInt()}/100. Подогрев: ${calc.preheatSuggestion}
            KUKA: проверьте TCP, ArcTech (U/I, WFS), enabling в T1, safety zones, калибровку.
        """.trimIndent()
    }

    fun diagnoseWithConfidence(query: String): List<DefectDiag> {
        val q = query.lowercase()
        return defects.mapNotNull { def ->
            var score = 0
            if (q.contains(def.name.lowercase().take(4)) || q.contains(def.id) || q.contains(def.name.lowercase())) score += 75
            def.causes.forEach { cause ->
                if (q.contains(cause.lowercase().take(5))) score += 18
            }
            if (q.contains("пор") || q.contains("poros")) score = if (def.id == "porosity") 96 else score
            if (q.contains("трещ") || q.contains("crack")) score = if (def.id == "crack") 94 else score
            if (q.contains("водород") || q.contains("hydrogen")) score = if (def.id == "hydrogen_crack") 95 else score
            if (q.contains("подрез") || q.contains("undercut")) score = if (def.id == "undercut") 92 else score
            if (q.contains("непров") || q.contains("fusion") || q.contains("lack")) score = if (def.id == "lack_fusion") 90 else score
            if (q.contains("корень") || q.contains("root")) score = if (def.id == "lack_of_fusion_root") 91 else score
            if (q.contains("брызг") || q.contains("spatter")) score = if (def.id == "spatter") 88 else score
            if (q.contains("прожог") || q.contains("burn")) score = if (def.id == "burn_through") 90 else score
            if (q.contains("наплыв") || q.contains("overlap")) score = if (def.id == "overlap") 85 else score
            if (q.contains("шлак") || q.contains("slag")) score = if (def.id == "slag") 85 else score
            if (q.contains("деформ") || q.contains("distort")) score = if (def.id == "distortion") 87 else score
            if (q.contains("проплав") || q.contains("penetrat")) score = if (def.id == "incomplete_penetration") 89 else score
            if (q.contains("холодн") || q.contains("cold")) score = if (def.id == "cold_lap") 86 else score
            if (q.contains("arc") || q.contains("касание")) score = if (def.id == "arc_strike") 84 else score
            if (score > 25) DefectDiag(def, score.coerceAtMost(98)) else null
        }.sortedByDescending { it.confidence }
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Перед сваркой Al тщательно очистите оксидную плёнку и используйте AC или импульсный MIG.",
            "Для HSLA и S355 всегда проверяйте CE и подогрев по WPS.",
            "На KCP: в T1 enabling должен быть в среднем положении для движения.",
            "Следите за расходом газа — сквозняк = поры. Используйте защитные экраны.",
            "Interpass температура критична для многопроходных швов на высокопрочных сталях.",
            "Для титана — только инертный газ, чистая среда, никакой влаги.",
            "На роботе: всегда калибруйте TCP перед сваркой и проверяйте ArcTech.",
            "Импульсный MIG улучшает контроль тепловвода на Al и тонких листах.",
            "Проверяйте зазор и роот фейс перед сваркой — это влияет на проплавление.",
            "В T1 скорость ограничена — используйте для настройки и проверки траектории.",
            "Для S690 и HSLA строго контролируйте тепловой ввод и t8/5.",
            "При сварке нержавейки избегайте загрязнения углеродом.",
            "На KUKA в AUT проверьте safety zones и external axes.",
            "Для тонких листов используйте импульсный режим для лучшего контроля.",
            "Hardox и S960 требуют matching filler и строгого контроля HI.",
            "Чугун сваривайте короткими швами с подогревом и Ni-электродами.",
            "Всегда проверяйте TCP и tool load data на KUKA перед сваркой.",
            "Для duplex используйте ER2209 и контролируйте interpass <150°C."
        )
        return tips[LocalDate.now().dayOfYear % tips.size]
    }

    fun nextQuizQuestion(): Pair<String, List<String>> {
        val questions = listOf(
            "Что делает enabling switch на KCP в T1?" to listOf("Разрешает движение при среднем положении", "Выключает робота", "Меняет режим"),
            "Для алюминия лучше использовать?" to listOf("AC TIG или импульсный MIG", "Только DCEN", "MMA"),
            "Высокий тепловой ввод увеличивает риск?" to listOf("Трещин и деформаций", "Пористости всегда", "Ничего")
        )
        return questions.random()
    }

    fun nextAction(completedIds: Set<String>): String {
        val total = 25
        val done = completedIds.size
        return when {
            done == 0 -> "Начните с базовых процедур по пульту KCP и безопасности."
            done < 6 -> "Продолжайте изучение режимов и JOG. Пройдено $done процедур."
            done < total / 2 -> "Отличный прогресс! Попробуйте квиз или умный калькулятор параметров."
            else -> "Почти эксперт. Повторите слабые темы и используйте симулятор."
        }
    }

    fun related(procedureId: String): List<String> {
        return when {
            procedureId.contains("safety") || procedureId.contains("t1") || procedureId.contains("mode") -> listOf("enabling", "modes", "kcp-overview")
            procedureId.contains("jog") || procedureId.contains("tcp") -> listOf("tcp", "arc", "simulator")
            procedureId.contains("calc") || procedureId.contains("weld") -> listOf("materials", "defects")
            else -> emptyList()
        }
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weakCategories: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = 6 + completedIds.size / 4
        val adjust = if (lastTotal > 0 && lastScore * 100 / lastTotal < 70) 3 else 0
        return (base + weakCategories.size + adjust).coerceIn(5, 20)
    }

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        val pool = listOf(
            QuizQuestion("Что разрешает enabling switch в T1?", listOf("Движение при среднем положении", "Полный стоп", "Смену режима"), 0, "safety"),
            QuizQuestion("Для Al 6061 предпочтительный процесс?", listOf("Импульсный MIG или AC TIG", "MMA", "SAW"), 0, "al"),
            QuizQuestion("Что такое TCP?", listOf("Tool Center Point", "Temperature Control Point", "Total Current Power"), 0, "tcp"),
            QuizQuestion("Высокий CE увеличивает риск?", listOf("Холодных трещин", "Пор", "Брызг"), 0, "materials"),
            QuizQuestion("Режим T1 на KUKA?", listOf("Ручной с ограниченной скоростью", "Автоматический", "Симуляция"), 0, "modes"),
            QuizQuestion("Пористость часто из-за?", listOf("Влаги или недостаточного газа", "Высокого тока", "Медленной скорости"), 0, "defects"),
            QuizQuestion("ArcTech на KUKA управляет?", listOf("Параметрами дуги", "Движением осей", "Программой"), 0, "arc"),
            QuizQuestion("Для тонких листов лучше?", listOf("Низкий ток, высокая скорость", "Высокий ток", "Много проходов"), 0, "calc"),
            QuizQuestion("Какой газ лучше для стали в MIG?", listOf("Ar/CO2 80/20 или 90/10", "Чистый CO2", "Аргон"), 0, "gas"),
            QuizQuestion("Что такое t8/5?", listOf("Время охлаждения с 800 до 500°C", "Время сварки", "Температура подогрева"), 0, "calc"),
            QuizQuestion("В режиме AUT enabling?", listOf("Не требуется", "Обязателен", "Только в центре"), 0, "modes"),
            QuizQuestion("Для титана нужна?", listOf("Полная инертная защита", "Любой газ", "Подогрев 200°C"), 0, "materials"),
            QuizQuestion("Для S690 важно контролировать?", listOf("HI и t8/5", "Только ток", "Ничего"), 0, "materials"),
            QuizQuestion("Деформация чаще от?", listOf("Высокого теплового ввода", "Низкого тока", "Сквозняка"), 0, "defects"),
            QuizQuestion("На KCP что такое KRL?", listOf("Язык программирования робота", "Тип газа", "Режим"), 0, "krl"),
            QuizQuestion("Для duplex присадка?", listOf("ER2209", "ER308L", "ER70S-6"), 0, "materials"),
            QuizQuestion("Импульсный MIG полезен для?", listOf("Al и тонких листов", "Только толстых", "Чугуна"), 0, "calc"),
            QuizQuestion("Root face влияет на?", listOf("Проплавление", "Только внешний вид", "Газ"), 0, "calc"),
            QuizQuestion("Для S960/Hardox предпочтительная присадка?", listOf("Matching filler", "ER70S-6", "ER308L"), 0, "materials"),
            QuizQuestion("Водородные трещины чаще в?", listOf("Высокопрочных сталях с высоким CE", "Алюминии", "Нержавейке"), 0, "defects"),
            QuizQuestion("Что такое ArcTech Basic на KUKA?", listOf("Пакет для управления параметрами дуги", "Только JOG", "Симулятор"), 0, "arc"),
            QuizQuestion("Для чугуна лучше?", listOf("Ni-электроды + подогрев", "Обычная сталь", "Высокий ток"), 0, "materials"),
            QuizQuestion("Safety zones на KUKA нужны для?", listOf("Ограничения рабочей зоны", "Увеличения скорости", "Смены газа"), 0, "safety"),
            QuizQuestion("t8/5 критичен для?", listOf("Предотвращения трещин в HSLA/S690", "Только алюминия", "Ничего"), 0, "calc"),
            QuizQuestion("На KCP Space Mouse используется для?", listOf("6D-перемещения в JOG", "Ввода текста", "Смены режима"), 0, "kcp")
        )
        return pool.shuffled().take(count.coerceAtMost(pool.size))
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) score * 100 / total else 0
        return "Сертификат учебного курса WeldGuide Pro: пройдено ${completedIds.size} процедур, стрик $streak дней. Квиз: $pct%. Продолжайте тренировку!"
    }

    fun updateSm2(quality: Int, currentEase: Double, interval: Int): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        val newEase = (currentEase + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))).coerceIn(1.3, 2.5)
        val newInterval = if (q < 3) 1 else (interval * newEase).toInt().coerceAtLeast(1)
        return newEase to newInterval
    }
}