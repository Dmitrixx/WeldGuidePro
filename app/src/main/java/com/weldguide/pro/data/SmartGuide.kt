package com.weldguide.pro.data

import kotlin.math.*

object SmartGuide {

    data class Material(
        val id: String,
        val name: String,
        val density: Double,
        val meltingPoint: Int,
        val thermalConductivity: Double,
        val preheatMin: Int = 0,
        val interpassMax: Int = 250,
        val recommendedFiller: String = "",
        val notes: String = ""
    )

    val materials = mapOf(
        "mild_steel" to Material("mild_steel", "Мягкая сталь (S235)", 7.85, 1500, 50.0, 0, 250, "ER70S-6", "Универсальная"),
        "carbon_steel" to Material("carbon_steel", "Углеродистая сталь", 7.85, 1490, 45.0, 50, 250, "ER70S-6"),
        "hs_steel" to Material("hs_steel", "Высокопрочная сталь", 7.85, 1480, 40.0, 100, 200, "ER100S-G", "Контроль HI, преднагрев"),
        "galvanized" to Material("galvanized", "Оцинкованная сталь", 7.85, 1500, 50.0, 0, 200, "ER70S-6", "Вентиляция, специальный газ"),
        "stainless_304" to Material("stainless_304", "Нерж. 304", 8.0, 1450, 16.0, 0, 150, "ER308L", "Низкий HI"),
        "stainless_316" to Material("stainless_316", "Нерж. 316", 8.0, 1400, 15.0, 0, 150, "ER316L"),
        "stainless_321" to Material("stainless_321", "Нерж. 321", 8.0, 1420, 16.0, 0, 150, "ER321"),
        "stainless_410" to Material("stainless_410", "Нерж. 410", 7.8, 1480, 25.0, 150, 260, "ER410"),
        "duplex_2205" to Material("duplex_2205", "Дуплекс 2205", 7.8, 1450, 15.0, 100, 150, "ER2209", "Контроль HI, феррит"),
        "aluminum_6061" to Material("aluminum_6061", "Алюминий 6061", 2.7, 660, 170.0, 0, 150, "ER4043", "Чистый газ, AC"),
        "aluminum_5052" to Material("aluminum_5052", "Алюминий 5052", 2.68, 650, 140.0, 0, 150, "ER5356"),
        "aluminum_3003" to Material("aluminum_3003", "Алюминий 3003", 2.73, 655, 190.0, 0, 150, "ER4043"),
        "magnesium" to Material("magnesium", "Магний", 1.74, 650, 160.0, 0, 100, "ER AZ61A", "Осторожно, чистота"),
        "tool_steel_h13" to Material("tool_steel_h13", "Инструм. H13", 7.8, 1420, 28.0, 300, 400, "ER H13", "Преднагрев обязателен"),
        "invar_36" to Material("invar_36", "Инвар 36", 8.1, 1425, 10.0, 100, 200, "ERNiFe", "Низкое расширение"),
        "zirconium_702" to Material("zirconium_702", "Цирконий 702", 6.5, 1850, 22.0, 0, 100, "Zr", "Инертный газ, чистота"),
        "titanium" to Material("titanium", "Титан", 4.5, 1660, 20.0, 0, 100, "ERTi-2", "Строгая чистота"),
        "copper" to Material("copper", "Медь", 8.96, 1085, 400.0, 200, 300, "ERCu", "Высокая теплопроводность"),
        "brass" to Material("brass", "Латунь", 8.5, 930, 120.0, 150, 250, "ERCuSi", "Цинк испаряется"),
        "cast_iron" to Material("cast_iron", "Чугун", 7.2, 1200, 50.0, 200, 300, "NiFe", "Медленный охлаждение"),
        "nickel_alloy" to Material("nickel_alloy", "Никелевый сплав", 8.9, 1400, 15.0, 100, 200, "ERNi", "Чистый газ"),
        "aluminum_5083" to Material("aluminum_5083", "Алюминий 5083", 2.66, 570, 120.0, 0, 150, "ER5356", "Морской алюминий"),
        "stainless_309" to Material("stainless_309", "Нерж. 309", 8.0, 1450, 15.0, 0, 150, "ER309", "Для разнородных соединений"),
        "super_duplex_2507" to Material("super_duplex_2507", "Супердуплекс 2507", 7.8, 1350, 14.0, 100, 150, "ER2594", "Строгий контроль HI и феррита"),
        "hastelloy_c276" to Material("hastelloy_c276", "Хастеллой C276", 8.9, 1325, 10.0, 100, 200, "ERNiCrMo-4", "Высокая коррозионная стойкость"),
        "nickel_625" to Material("nickel_625", "Никель 625 (Inconel)", 8.44, 1290, 9.8, 100, 200, "ERNiCrMo-3", "Высокотемпературный, коррозионностойкий"),
        "inconel_718" to Material("inconel_718", "Inconel 718", 8.19, 1260, 11.4, 150, 200, "ERNiFeCr-2", "Аэрокосмический сплав"),
        "aluminum_7075" to Material("aluminum_7075", "Алюминий 7075", 2.81, 635, 130.0, 0, 150, "ER5356", "Высокопрочный, сварка сложна"),
        "steel_s355" to Material("steel_s355", "Сталь S355", 7.85, 1500, 48.0, 0, 250, "ER70S-6", "Конструкционная сталь"),
        "stainless_2205" to Material("stainless_2205", "Дуплекс 2205 (alt)", 7.8, 1450, 15.0, 100, 150, "ER2209", "Дублирует duplex_2205"),
        "aluminum_2024" to Material("aluminum_2024", "Алюминий 2024", 2.78, 502, 120.0, 0, 150, "ER4043", "Аэрокосмический, сварка ограничена"),
        "stainless_304L" to Material("stainless_304L", "Нерж. 304L", 8.0, 1400, 16.0, 0, 150, "ER308L", "Низкоуглеродистая, риск сенсибилизации ниже"),
        "stainless_316L" to Material("stainless_316L", "Нерж. 316L", 8.0, 1375, 15.0, 0, 150, "ER316L", "Морская, молибден"),
        "titanium_grade5" to Material("titanium_grade5", "Титан Grade 5 (Ti-6Al-4V)", 4.43, 1604, 6.7, 0, 100, "ERTi-5", "Высокопрочный, строгая защита газом"),
        "monel_400" to Material("monel_400", "Монель 400", 8.8, 1300, 22.0, 100, 200, "ERNiCu-7", "Ni-Cu, коррозия, чистота")
    )

    enum class Process { MIG, TIG, FCAW, SMAW, SAW, PLASMA, LASER }
    enum class JointType { BUTT, FILLET, LAP, EDGE }

    data class WeldParams(
        val process: Process,
        val current: Int,
        val voltage: Double,
        val wfs: Double,
        val travelSpeed: Double,
        val heatInput: Double,
        val depositionRate: Double,
        val polarity: String,
        val gas: String,
        val filler: String,
        val preheat: Int,
        val interpass: Int,
        val stickout: Int,
        val wireDiameter: Double,
        val riskScore: Int,
        val tips: List<String>,
        val multiPass: Boolean,
        val pulsed: Boolean = false
    )

    fun suggestProcess(materialId: String, thicknessMm: Double): Process {
        val mat = materials[materialId] ?: materials["mild_steel"]!!
        return when {
            mat.id.startsWith("aluminum") || mat.id.startsWith("titanium") || mat.id == "monel_400" || mat.id == "zirconium_702" || mat.id == "magnesium" || mat.id == "brass" || mat.id == "hastelloy_c276" || mat.id == "nickel_625" || mat.id == "inconel_718" -> Process.TIG
            thicknessMm < 1.5 -> Process.TIG
            thicknessMm < 3.0 && (mat.id.contains("stainless") || mat.id.contains("duplex")) -> Process.TIG
            thicknessMm < 6.0 -> Process.MIG
            thicknessMm < 12.0 -> Process.FCAW
            thicknessMm < 25.0 -> Process.SAW
            else -> Process.SAW
        }
    }

    fun calculate(
        materialId: String,
        thicknessMm: Double,
        process: Process? = null,
        goal: String = "balanced",
        joint: JointType = JointType.BUTT
    ): WeldParams {
        val mat = materials[materialId] ?: materials["mild_steel"]!!
        val proc = process ?: suggestProcess(materialId, thicknessMm)
        val thick = thicknessMm.coerceIn(0.5, 50.0)

        val wireDiam = when (proc) {
            Process.TIG -> when {
                thick < 3.0 -> 1.6
                thick < 8.0 -> 2.4
                else -> 3.2
            }
            else -> when {
                thick < 2.0 -> 0.8
                thick < 6.0 -> 1.0
                thick < 12.0 -> 1.2
                else -> 1.6
            }
        }

        val baseCurrent = when (proc) {
            Process.MIG -> (thick * 45).toInt().coerceIn(60, 350)
            Process.TIG -> (thick * 35).toInt().coerceIn(40, 250)
            Process.FCAW -> (thick * 50).toInt().coerceIn(80, 400)
            Process.SMAW -> (thick * 40).toInt().coerceIn(50, 300)
            Process.SAW -> (thick * 55).toInt().coerceIn(150, 600)
            else -> (thick * 40).toInt()
        }
        val current = when (goal) {
            "max_speed" -> (baseCurrent * 1.15).toInt()
            "min_hi" -> (baseCurrent * 0.85).toInt()
            "penetration" -> (baseCurrent * 1.1).toInt()
            "low_spatter" -> (baseCurrent * 0.95).toInt()
            "pulsed" -> (baseCurrent * 0.9).toInt()
            "low_distortion" -> (baseCurrent * 0.8).toInt()
            "quality" -> (baseCurrent * 0.9).toInt()
            else -> baseCurrent
        }.coerceIn(30, 600)
        val jointFactor = when (joint) {
            JointType.BUTT -> 1.0
            JointType.FILLET -> 1.08
            JointType.LAP -> 1.05
            JointType.EDGE -> 0.86
        }
        val jointCurrent = (current * jointFactor).toInt().coerceIn(30, 600)

        val voltage = when (proc) {
            Process.MIG -> 18.0 + thick * 0.8
            Process.TIG -> 10.0 + thick * 0.4
            Process.FCAW -> 20.0 + thick * 0.6
            else -> 22.0 + thick * 0.5
        }.coerceIn(10.0, 40.0) * (if (goal == "pulsed") 0.92 else 1.0)

        val wfs = when (proc) {
            Process.MIG, Process.FCAW -> jointCurrent / 25.0
            else -> 0.0
        }

        val travel = when (goal) {
            "max_speed" -> 35.0
            "min_hi" -> 25.0
            "quality" -> 15.0
            "pulsed" -> 22.0
            "low_distortion" -> 28.0
            else -> 20.0
        } * (1.0 + thick / 20.0)

        val efficiency = when (proc) {
            Process.MIG -> 0.8
            Process.TIG -> 0.6
            Process.FCAW -> 0.85
            Process.SAW -> 0.95
            else -> 0.75
        }
        val hi = (voltage * jointCurrent * 60 * efficiency) / (travel * 1000)

        val wireArea = Math.PI * (wireDiam / 2).pow(2) / 100 // cm2
        val depRate = if (wfs > 0) (wfs / 60.0) * wireArea * mat.density * 60 else 0.0

        val polarity = when (proc) {
            Process.TIG -> if (mat.id.startsWith("aluminum") || mat.id == "magnesium") "AC" else "DCEN"
            else -> "DCEP"
        }

        val gas = when {
            mat.id.startsWith("aluminum") || mat.id == "magnesium" -> "100% Ar"
            mat.id.startsWith("stainless") || mat.id == "duplex_2205" || mat.id == "super_duplex_2507" -> "Ar + 2% CO2"
            proc == Process.MIG && mat.id.contains("steel") -> "Ar/CO2 82/18"
            mat.id.startsWith("titanium") || mat.id == "zirconium_702" -> "100% Ar (чистота + trailing)"
            mat.id == "monel_400" -> "Ar или Ar/He"
            mat.id == "galvanized" -> "Ar/CO2 + special"
            mat.id == "hastelloy_c276" || mat.id == "nickel_625" || mat.id == "inconel_718" -> "100% Ar"
            else -> "Ar/CO2"
        }

        val risk = (hi * 12 + (if (thick > 15) 20 else 0) + (if (mat.preheatMin > 100) 15 else 0) +
            (if (mat.thermalConductivity > 100) 10 else 0) + (if (mat.id == "galvanized") 10 else 0)).toInt().coerceIn(5, 95)

        val tips = mutableListOf<String>()
        if (mat.preheatMin > 0) tips += "Преднагрев ≥ ${mat.preheatMin}°C"
        if (hi > 2.5) tips += "Высокое тепловложение — контролируйте деформацию и межпроходную T"
        if (mat.id.startsWith("aluminum")) tips += "Чистый газ, удалите оксид, AC, чистый вольфрам"
        if (mat.id == "tool_steel_h13") tips += "Обязательный преднагрев и контролируемое охлаждение"
        if (depRate > 5) tips += "Высокая скорость наплавки — следите за перемешиванием"
        if (goal == "pulsed") tips += "Импульсный режим снижает тепловложение и брызги"
        if (goal == "low_distortion") tips += "Режим низких деформаций: сниженный ток и повышенная скорость"
        if (joint == JointType.FILLET) tips += "Угловой шов: цельтесь в корень, контролируйте катет, не завышайте усиление"
        if (joint == JointType.LAP) tips += "Нахлёст: риск прожога верхней кромки — чуть меньше тока, чем на стыке"
        if (joint == JointType.EDGE) tips += "Торцевой шов: пониженный ток, чтобы не оплавить кромки"
        if (goal == "quality") tips += "Режим высокого качества: сниженный ток, медленная скорость"
        if (mat.id == "galvanized") tips += "Оцинковка: хорошая вентиляция, риск цинковой лихорадки"
        if (mat.id == "super_duplex_2507") tips += "Супердуплекс: строгий контроль HI для фазового баланса"
        if (mat.id == "hastelloy_c276" || mat.id == "nickel_625" || mat.id == "inconel_718") tips += "Никелевые сплавы: абсолютная чистота, 100% Ar"
        tips += "Проволока ${wireDiam} мм рекомендуется для данной толщины."
        tips += "Учебные ориентиры, не WPS. Проверяйте на реальном оборудовании."

        return WeldParams(
            process = proc,
            current = jointCurrent,
            voltage = String.format("%.1f", voltage).toDouble(),
            wfs = String.format("%.1f", wfs).toDouble(),
            travelSpeed = String.format("%.1f", travel).toDouble(),
            heatInput = String.format("%.2f", hi).toDouble(),
            depositionRate = String.format("%.2f", depRate).toDouble(),
            polarity = polarity,
            gas = gas,
            filler = mat.recommendedFiller,
            preheat = mat.preheatMin,
            interpass = mat.interpassMax,
            stickout = if (proc == Process.MIG) 15 else if (proc == Process.TIG) 0 else 12,
            wireDiameter = wireDiam,
            riskScore = risk,
            tips = tips,
            multiPass = thick > 8,
            pulsed = goal == "pulsed"
        )
    }

    data class Diagnosis(val defect: String, val probability: Int, val causes: List<String>, val fixes: List<String>)

    fun diagnose(symptoms: String): List<Diagnosis> {
        val s = symptoms.lowercase()
        val results = mutableListOf<Diagnosis>()
        val keywordScores = mutableMapOf<String, Int>()

        fun score(key: String, words: List<String>, base: Int) {
            if (words.any { s.contains(it) }) keywordScores[key] = (keywordScores[key] ?: 0) + base
        }

        score("porosity", listOf("порист", "porosity", "поры"), 80)
        score("crack", listOf("трещин", "crack", "трещина"), 75)
        score("undercut", listOf("подрез", "undercut"), 70)
        score("spatter", listOf("брызг", "spatter"), 60)
        score("burnthrough", listOf("прожог", "burn", "прожёг"), 75)
        score("lackfusion", listOf("непровар", "lack", "непроплав", "fusion"), 65)
        score("distortion", listOf("деформац", "distort", "поводка"), 60)
        score("slag", listOf("шлак", "slag", "включ"), 55)
        score("arcblow", listOf("дутье", "arc blow", "дутьё"), 50)
        score("overlap", listOf("наплыв", "overlap"), 50)
        score("underfill", listOf("непроплав", "underfill", "впадина"), 55)
        score("reinforcement", listOf("усилен", "reinforcement", "высота"), 45)
        score("coldlap", listOf("наплыв холод", "cold lap", "холодн"), 50)
        score("crater", listOf("кратер", "crater"), 70)
        score("incomplete", listOf("неполное проплав", "incomplete penetration", "lack of penetration", "непроплавление корня"), 72)

        if (keywordScores["porosity"] != null) results += Diagnosis("Пористость", keywordScores["porosity"]!!, listOf("Влага в газе/материале", "Загрязнение", "Недостаточный расход газа"), listOf("Сухой чистый газ", "Очистить поверхность", "Проверить расход и сопло"))
        if (keywordScores["crack"] != null) results += Diagnosis("Трещины", keywordScores["crack"]!!, listOf("Высокий HI", "Водород", "Быстрое охлаждение", "Высокий углерод"), listOf("Снизить HI", "Преднагрев", "Медленное охлаждение", "Подходящий присадочный"))
        if (keywordScores["undercut"] != null) results += Diagnosis("Подрез", keywordScores["undercut"]!!, listOf("Высокая скорость", "Неправильный угол", "Высокий ток"), listOf("Снизить скорость", "Корректировать угол", "Снизить ток"))
        if (keywordScores["spatter"] != null) results += Diagnosis("Брызги", keywordScores["spatter"]!!, listOf("Неправильный газ/полярность", "Длинный stickout", "Загрязнение"), listOf("Правильный газ", "Короткий stickout", "Очистить"))
        if (keywordScores["burnthrough"] != null) results += Diagnosis("Прожог", keywordScores["burnthrough"]!!, listOf("Высокий ток", "Низкая скорость", "Тонкий материал"), listOf("Снизить ток", "Увеличить скорость", "Использовать backing"))
        if (keywordScores["lackfusion"] != null) results += Diagnosis("Непровар / непроплавление", keywordScores["lackfusion"]!!, listOf("Низкий ток", "Высокая скорость", "Неправильный угол"), listOf("Увеличить ток", "Снизить скорость", "Корректировать технику"))
        if (keywordScores["distortion"] != null) results += Diagnosis("Деформация", keywordScores["distortion"]!!, listOf("Высокий HI", "Несимметричная сварка", "Отсутствие зажимов"), listOf("Снизить HI", "Последовательность сварки", "Зажимы / предварительная деформация"))
        if (keywordScores["slag"] != null) results += Diagnosis("Шлаковые включения", keywordScores["slag"]!!, listOf("Неправильная техника", "Загрязнение", "Низкий ток"), listOf("Правильная техника очистки", "Чистая поверхность", "Достаточный ток"))
        if (keywordScores["arcblow"] != null) results += Diagnosis("Магнитное дутьё дуги", keywordScores["arcblow"]!!, listOf("Магнитное поле", "DC на магнитных материалах"), listOf("AC или изменить положение", "Размагничивание"))
        if (keywordScores["overlap"] != null) results += Diagnosis("Наплыв", keywordScores["overlap"]!!, listOf("Низкая скорость", "Высокий ток", "Неправильный угол"), listOf("Увеличить скорость", "Корректировать параметры"))
        if (keywordScores["underfill"] != null) results += Diagnosis("Непроплавление / впадина", keywordScores["underfill"]!!, listOf("Недостаточный металл", "Высокая скорость"), listOf("Увеличить наплавку", "Снизить скорость"))
        if (keywordScores["reinforcement"] != null) results += Diagnosis("Избыточное усиление", keywordScores["reinforcement"]!!, listOf("Слишком много металла", "Низкая скорость"), listOf("Снизить подачу", "Увеличить скорость"))
        if (keywordScores["coldlap"] != null) results += Diagnosis("Холодный наплыв", keywordScores["coldlap"]!!, listOf("Низкая энергия", "Загрязнение"), listOf("Увеличить ток/скорость", "Очистить"))
        if (keywordScores["crater"] != null) results += Diagnosis("Кратерные трещины", keywordScores["crater"]!!, listOf("Резкий обрыв дуги", "Усадка кратера", "Высокое напряжение"), listOf("Заварка кратера", "Плавный спад тока", "Не обрывать дугу на краю"))
        if (keywordScores["incomplete"] != null) results += Diagnosis("Неполное проплавление", keywordScores["incomplete"]!!, listOf("Низкий ток", "Узкая разделка", "Слишком высокая скорость", "Длинная дуга"), listOf("Увеличить ток или снизить скорость", "Проверить зазор и притупление", "Короткая дуга в корень"))

        if (results.isEmpty()) {
            results += Diagnosis("Неопределённо", 25, listOf("Уточните симптомы подробнее (поры, трещины, подрез, брызги и т.д.)"), listOf("Опишите видимый дефект, условия, материал"))
        }
        return results.sortedByDescending { it.probability }
    }

    fun related(procedureId: String): List<String> = when (procedureId) {
        "kcp-overview" -> listOf("mode-switch", "keypad-numpad", "hmi-keys", "statusbar")
        "mode-switch" -> listOf("kcp-overview", "hmi-keys", "safety-estop")
        "keypad-numpad" -> listOf("kcp-overview", "hmi-keys")
        "hmi-keys" -> listOf("kcp-overview", "mode-switch", "statusbar")
        "statusbar" -> listOf("hmi-keys", "kcp-overview")
        "weld-prep-pendant" -> listOf("weld-line", "weld-checklist", "examples-weld-scenarios", "safety-estop")
        "weld-line" -> listOf("weld-prep-pendant", "weld-multipass", "weld-weave", "weld-arc")
        "weld-arc" -> listOf("weld-line", "weld-circle")
        "weld-circle" -> listOf("weld-arc", "weld-line")
        "weld-weave" -> listOf("weld-line", "weld-multipass")
        "weld-multipass" -> listOf("weld-line", "weld-checklist", "weld-weave")
        "weld-checklist" -> listOf("weld-prep-pendant", "safety-estop", "examples-weld-scenarios")
        "safety-estop" -> listOf("mode-switch", "weld-checklist", "kcp-overview")
        "examples-weld-scenarios" -> listOf("weld-line", "weld-prep-pendant", "weld-checklist")
        "cables" -> listOf("kcp-connect", "power-on", "machine-rdc")
        "kcp-connect" -> listOf("cables", "kcp-overview", "power-on")
        "mastering" -> listOf("emt-axes", "machine-rdc", "tool-calib")
        "emt-axes" -> listOf("mastering", "machine-rdc")
        "tool-calib" -> listOf("base-calib", "load-data", "weld-prep-pendant")
        "base-calib" -> listOf("tool-calib", "weld-line")
        "load-data" -> listOf("tool-calib", "power-on")
        "power-on" -> listOf("safety-estop", "machine-rdc", "cables")
        "optics" -> listOf("weld-prep-pendant", "weld-checklist", "cables")
        else -> emptyList()
    }

    fun updateSm2(ease: Double, quality: Int): Pair<Double, Int> {
        val newEase = when {
            quality >= 4 -> ease + 0.1
            quality == 3 -> ease
            else -> max(1.3, ease - 0.2)
        }
        val interval = when (quality) {
            5 -> 6
            4 -> 3
            3 -> 1
            else -> 0
        }
        return newEase to interval
    }

    data class QuizQuestion(
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val procedureId: String
    )

    fun adaptiveQuizCount(completed: Set<String>, weak: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val ratio = if (lastTotal > 0) lastScore.toDouble() / lastTotal else 1.0
        val base = (4 + completed.size.coerceAtMost(8) + weak.size).coerceIn(4, 12)
        return if (ratio < 0.7) (base + 2).coerceAtMost(12) else base
    }

    fun generateQuizQuestions(completed: Set<String>, count: Int, weak: Set<String>): List<QuizQuestion> {
        val pool = allProcedures.filter { it.id in completed || it.category in weak }
        if (pool.isEmpty()) return emptyList()
        return pool.shuffled().take(count.coerceAtMost(pool.size)).map { p ->
            val correct = p.subtitle
            val distractors = allProcedures.filter { it.id != p.id }.map { it.subtitle }.shuffled().take(3)
            val options = (listOf(correct) + distractors).shuffled()
            QuizQuestion(
                question = "Какая основная тема у процедуры «${p.title}»?",
                options = options,
                correctIndex = options.indexOf(correct),
                procedureId = p.id
            )
        }
    }

    fun generateCertificateText(completed: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) score * 100 / total else 0
        return "Учебный сертификат WeldGuide Pro\nПройдено процедур: ${completed.size}\nСерия дней: $streak\nПоследний квиз: $score/$total ($pct%)\n\nЭто учебное достижение, не квалификация сварщика."
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Для алюминия всегда используйте чистый аргон и удаляйте оксидную плёнку.",
            "Инструментальные стали (H13) требуют обязательного преднагрева 300°C+ и контролируемого охлаждения.",
            "Инвар имеет очень низкий коэффициент расширения — контролируйте HI.",
            "Тепловложение по EN 1011-1: HI = (U × I × 60 × η) / (v × 1000) кДж/мм.",
            "В T1 режиме всегда держите enabling в центральном положении.",
            "Дуплексные стали чувствительны к HI — избегайте слишком высокого или низкого.",
            "Для титана и циркония — абсолютная чистота газа и поверхности.",
            "Оцинкованная сталь требует хорошей вентиляции из-за цинковых паров.",
            "Импульсный режим MIG снижает брызги и тепловложение на тонких материалах.",
            "Выбирайте диаметр проволоки по толщине: 0.8 мм для <2 мм, 1.2 мм для средних.",
            "Супердуплекс требует точного контроля тепловложения для сохранения фазового баланса.",
            "Хастеллой чувствителен к загрязнению — используйте чистый аргон и чистые инструменты.",
            "Для морских алюминиевых сплавов (5083) предпочтителен ER5356.",
            "Inconel и никелевые сплавы требуют чистого аргона и контроля тепловложения.",
            "Для высокопрочных сталей (S355, HS) контролируйте преднагрев и HI.",
            "Всегда проверяйте enabling в центральном положении перед движением в T1.",
            "Multi-pass сварка: снижайте ток на заполняющих проходах.",
            "Кратер заваривайте спадом тока: резкий обрыв даёт кратерную трещину.",
            "Монель 400 варите чистым присадком ERNiCu-7 и без перегрева.",
            "Титан Grade 5: газовая защита шва и остывающего валика обязательна, иначе альфа-кейс.",
            "Угловой шов нахлёста проще прожечь, чем стыковой той же толщины."
        )
        return tips.random()
    }

    fun fuzzyMatch(query: String, text: String): Boolean {
        if (query.isBlank()) return true
        val q = query.lowercase().trim()
        val t = text.lowercase()
        if (t.contains(q)) return true
        val terms = q.split(" ").filter { it.isNotBlank() }
        if (terms.all { term -> t.contains(term) }) return true
        val words = t.split(Regex("[^\\p{L}\\p{N}]+")).filter { it.length >= 3 }
        return terms.all { term ->
            if (term.length < 4) t.contains(term)
            else words.any { w -> w.length <= term.length + 2 && levenshtein(term, w) <= 1 }
        }
    }

    private fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (kotlin.math.abs(a.length - b.length) > 2) return 3
        val prev = IntArray(b.length + 1) { it }
        val cur = IntArray(b.length + 1)
        for (i in 1..a.length) {
            cur[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                cur[j] = minOf(cur[j - 1] + 1, prev[j] + 1, prev[j - 1] + cost)
            }
            for (j in prev.indices) prev[j] = cur[j]
        }
        return prev[b.length]
    }

    fun nextAction(completed: Set<String>, lastOpened: String?): String? {
        val incomplete = allProcedures.filter { it.id !in completed }
        if (incomplete.isEmpty()) return lastOpened
        // Priority: safety, then interface basics, then weld procedures, then others
        val priority = listOf("safety-estop", "kcp-overview", "mode-switch", "weld-prep-pendant", "weld-line", "weld-checklist")
        val prioritized = priority.firstOrNull { it in incomplete.map { p -> p.id } }
        if (prioritized != null) return prioritized
        val weldRelated = incomplete.filter { it.id.contains("weld") || it.category.contains("weld") }
        return (weldRelated.firstOrNull() ?: incomplete.firstOrNull())?.id ?: lastOpened
    }
}
