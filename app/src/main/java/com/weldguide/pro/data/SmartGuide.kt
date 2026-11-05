package com.weldguide.pro.data

import kotlin.math.*
import java.time.LocalDate
import java.time.temporal.ChronoUnit

object SmartGuide {
    enum class JointType { BUTT, FILLET, LAP, EDGE, CORNER }
    enum class WeldPosition { PA, PB, PC, PD, PE, PF, PG } // ISO: PA flat, PE overhead, PF vertical up etc.
    enum class Process { GMAW, GTAW, SMAW, FCAW, SAW }

    data class Material(
        val id: String,
        val name: String,
        val density: Double,
        val meltingPoint: Int,
        val thermalConductivity: Double,
        val preheatMin: Int = 0,
        val interpassMax: Int = 250,
        val recommendedFiller: String = "",
        val notes: String = "",
        val carbonEquiv: Double = 0.0
    )

    data class WeldParams(
        val process: Process,
        val pulsed: Boolean = false,
        val current: Int,
        val voltage: Double,
        val wfs: String,
        val travelSpeed: Double,
        val arcEnergy: Double,
        val heatInput: Double,
        val depositionRate: Double,
        val wireDiameter: Double,
        val riskScore: Int,
        val polarity: String,
        val gas: String,
        val filler: String,
        val stickout: Int,
        val multiPass: Boolean,
        val passesEstimate: Int,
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
        val procedureId: String,
        val category: String = "knowledge"
    )

    private fun efficiency(process: Process): Double = when (process) {
        Process.GMAW, Process.FCAW, Process.SMAW -> 0.8
        Process.GTAW -> 0.6
        Process.SAW -> 1.0
    }

    val materials = mapOf(
        "mild_steel" to Material("mild_steel", "Мягкая сталь (S235)", 7.85, 1500, 50.0, 0, 250, "ER70S-6", "Универсальная, низкий CE", 0.35),
        "steel_s355" to Material("steel_s355", "Конструкционная S355", 7.85, 1500, 48.0, 50, 250, "ER70S-6", "Контроль HI и preheat", 0.42),
        "stainless_304" to Material("stainless_304", "Нерж. AISI 304", 8.0, 1450, 16.0, 0, 150, "ER308L", "Низкий HI, защита от сенсибилизации", 0.05),
        "stainless_316" to Material("stainless_316", "Нерж. AISI 316", 8.0, 1450, 15.0, 0, 150, "ER316L", "Коррозионная стойкость", 0.04),
        "stainless_904l" to Material("stainless_904l", "Нерж. 904L", 8.0, 1400, 12.0, 0, 120, "ER904L / спец.", "Высокая коррозионная стойкость, низкий HI", 0.02),
        "duplex_2205" to Material("duplex_2205", "Duplex 2205", 7.8, 1400, 15.0, 50, 150, "ER2209", "Баланс феррит/аустенит, контроль HI", 0.0),
        "aluminum_6061" to Material("aluminum_6061", "Алюминий 6061", 2.70, 660, 170.0, 0, 120, "ER4043 / ER5356", "Высокая теплопроводность, очистка оксида", 0.0),
        "aluminum_5754" to Material("aluminum_5754", "Алюминий 5754", 2.67, 640, 160.0, 0, 100, "ER5356", "Морская, хорошая свариваемость", 0.0),
        "aluminum_5083" to Material("aluminum_5083", "Алюминий 5083", 2.66, 640, 120.0, 0, 100, "ER5183 / ER5356", "Высокая прочность, контроль горячих трещин", 0.0),
        "hardox_450" to Material("hardox_450", "Hardox 450", 7.85, 1500, 40.0, 150, 200, "ER70S-6 или спец.", "Износостойкая, строгий контроль HI и preheat", 0.48),
        "cast_iron" to Material("cast_iron", "Чугун", 7.2, 1200, 50.0, 200, 250, "Ni-based / спец.", "Высокий preheat, медленное охлаждение", 0.0),
        "titanium_grade2" to Material("titanium_grade2", "Титан Grade 2", 4.5, 1660, 20.0, 0, 100, "ERTi-2", "Инертная защита, низкий HI, чистота", 0.0),
        "copper" to Material("copper", "Медь", 8.96, 1085, 400.0, 100, 150, "ERCu", "Высокая теплопроводность, preheat", 0.0),
        "inconel_625" to Material("inconel_625", "Inconel 625", 8.4, 1350, 10.0, 0, 150, "ERNiCrMo-3", "Жаропрочный, низкий HI", 0.0)
    )

    fun calculate(
        materialId: String,
        thicknessMm: Double,
        process: Process? = null,
        goal: String = "balanced",
        joint: JointType = JointType.BUTT,
        position: WeldPosition = WeldPosition.PA
    ): WeldParams {
        val mat = materials[materialId] ?: materials["mild_steel"]!!
        val t = thicknessMm.coerceIn(1.0, 50.0)
        val baseProcess = process ?: if (mat.id.startsWith("aluminum") || mat.id.startsWith("titanium")) Process.GMAW else Process.GMAW
        val pulsed = goal == "pulsed" || mat.id.startsWith("aluminum") || t < 3.0 || goal == "low_spatter"
        val eta = efficiency(baseProcess)

        val currentBase = (t * 32 + 50).toInt().coerceIn(60, 350)
        var current = when (goal) {
            "penetration" -> (currentBase * 1.18).toInt()
            "min_hi" -> (currentBase * 0.82).toInt()
            "max_speed" -> (currentBase * 1.08).toInt()
            "low_spatter" -> (currentBase * 0.9).toInt()
            else -> currentBase
        }.coerceIn(50, 420)

        // Position adjustment for gravity/pool control (smart real-world factor)
        val posFactor = when (position) {
            WeldPosition.PA, WeldPosition.PB -> 1.0
            WeldPosition.PC, WeldPosition.PD -> 0.88
            WeldPosition.PE, WeldPosition.PF, WeldPosition.PG -> 0.72
        }
        current = (current * posFactor).toInt().coerceIn(40, 380)

        val voltage = when (baseProcess) {
            Process.GMAW -> 17.5 + t * 0.75 + if (pulsed) -1.2 else 0.0
            Process.GTAW -> 11.5 + t * 0.45
            Process.FCAW -> 19.0 + t * 0.7
            Process.SMAW -> 20.0 + t * 0.5
            Process.SAW -> 28.0 + t * 0.4
        }.coerceIn(12.0, 36.0)

        val travelSpeedMmMin = when (goal) {
            "max_speed" -> 420.0 + t * 18
            "min_hi" -> 220.0 + t * 12
            "penetration" -> 160.0 + t * 8
            else -> 270.0 + t * 14
        }
        val speedAdj = when (position) {
            WeldPosition.PE, WeldPosition.PF -> 1.25 // higher speed to control pool
            else -> 1.0
        }
        val travelSpeed = (travelSpeedMmMin / 60.0 * speedAdj).coerceIn(1.5, 16.0)

        val arcEnergy = (voltage * current * 60.0) / (travelSpeedMmMin * 1000.0)
        val heatInputRaw = arcEnergy * eta
        val adjustedHI = heatInputRaw * when (joint) {
            JointType.FILLET -> 1.12
            JointType.LAP -> 1.06
            JointType.CORNER -> 1.08
            else -> 1.0
        }

        val wireDiam = when {
            t < 2.5 -> 0.8
            t < 5 -> 1.0
            t < 10 -> 1.2
            else -> 1.6
        }

        val multiPass = t > 7.0 || adjustedHI > 1.4 || mat.carbonEquiv > 0.4 || mat.preheatMin > 100
        val passes = if (multiPass) max(2, (t / 3.5).toInt().coerceAtMost(12)) else 1

        var risk = (adjustedHI * 22 + (if (mat.preheatMin > 80) 12 else 0) + (if (mat.carbonEquiv > 0.4) 18 else 0) + (if (t > 15) 8 else 0)).toInt()
        if (mat.id.startsWith("aluminum") || mat.id == "titanium_grade2") risk += 5
        risk = risk.coerceIn(8, 92)

        val tips = mutableListOf<String>()
        if (mat.preheatMin > 0) tips += "Рекомендуемый preheat ≥ ${mat.preheatMin}°C"
        if (mat.interpassMax < 200) tips += "Interpass ≤ ${mat.interpassMax}°C"
        if (pulsed) tips += "Pulse mode снижает HI, разбрызгивание и помогает на тонком/алюминии"
        if (multiPass) tips += "Оценка проходов: $passes. Контроль температуры между проходами и очистка"
        if (mat.id.startsWith("aluminum")) tips += "Обязательная очистка оксида, чистый Ar, короткий stickout"
        if (mat.id == "titanium_grade2") tips += "Инертная атмосфера, крайне чистая поверхность, низкий HI"
        if (mat.carbonEquiv > 0.4) tips += "Высокий CE — риск холодных трещин, контролируйте HI и preheat"
        if (position in listOf(WeldPosition.PE, WeldPosition.PF, WeldPosition.PG)) tips += "Позиция ${position.name}: снижен ток (~${(posFactor*100).toInt()}%), повышена скорость для контроля ванны. Тренируйте технику в T1."
        tips += "Учебные ориентиры. Не заменяет WPS и квалификацию."

        return WeldParams(
            process = baseProcess,
            pulsed = pulsed,
            current = current,
            voltage = String.format("%.1f", voltage).toDouble(),
            wfs = "${(current * 0.105 / wireDiam).toInt()} м/мин",
            travelSpeed = String.format("%.1f", travelSpeed).toDouble(),
            arcEnergy = String.format("%.2f", arcEnergy).toDouble(),
            heatInput = String.format("%.2f", adjustedHI).toDouble(),
            depositionRate = String.format("%.1f", current * 0.011 * wireDiam * eta).toDouble(),
            wireDiameter = wireDiam,
            riskScore = risk,
            polarity = when {
                baseProcess == Process.GMAW && !mat.id.startsWith("aluminum") && mat.id != "titanium_grade2" -> "DCEP"
                mat.id.startsWith("aluminum") -> "AC / DCEP pulse"
                else -> "DCEN / AC"
            },
            gas = when {
                mat.id.startsWith("aluminum") || mat.id == "titanium_grade2" -> "100% Ar"
                mat.id.startsWith("stainless") || mat.id == "duplex_2205" || mat.id == "inconel_625" -> "Ar + 2% CO2 / He mix"
                mat.id == "copper" -> "Ar / He"
                else -> "Ar + 18% CO2"
            },
            filler = mat.recommendedFiller,
            stickout = if (pulsed) 10 else 15,
            multiPass = multiPass,
            passesEstimate = passes,
            tips = tips
        )
    }

    fun diagnose(symptoms: String): List<Diagnosis> {
        val s = symptoms.lowercase()
        val results = mutableListOf<Diagnosis>()

        if (s.contains("пор") || s.contains("порист") || s.contains("пузыр") || s.contains("gas") || s.contains("poros")) {
            results += Diagnosis("Поры / Porosity", 86, listOf("Загрязнение поверхности (масло, ржавчина, краска)", "Недостаток / турбулентная защита газом", "Влага в газе/проволоке/флюсе", "Слишком длинный stickout или сквозняк"), listOf("Очистить металл до блеска", "Проверить расход и чистоту газа", "Укоротить вылет", "Просушить присадку"))
        }
        if (s.contains("трещин") || s.contains("crack")) {
            if (s.contains("холод") || s.contains("cold") || s.contains("водород") || s.contains("delayed")) {
                results += Diagnosis("Холодные трещины", 82, listOf("Высокий CE / твёрдость HAZ", "Водород из влаги", "Быстрое охлаждение", "Высокий HI или напряжения"), listOf("Preheat и контроль interpass", "Низководородные материалы", "Медленное охлаждение", "Контроль HI"))
            } else if (s.contains("горяч") || s.contains("hot") || s.contains("solidif")) {
                results += Diagnosis("Горячие трещины", 76, listOf("Высокий S/P", "Широкий шов / неправильный состав присадки", "Высокое стеснение"), listOf("Правильный filler", "Уменьшить ширину шва", "Контроль состава и скорости"))
            } else {
                results += Diagnosis("Трещины (общие)", 70, listOf("Напряжения", "Неправильный режим", "Материал / подготовка"), listOf("Проверить HI, preheat, filler, секвенцию"))
            }
        }
        if (s.contains("подрез") || s.contains("undercut")) {
            results += Diagnosis("Подрез", 79, listOf("Слишком высокий ток/скорость", "Неправильный угол горелки", "Длинная дуга / высокое напряжение"), listOf("Снизить ток или скорость", "Правильный угол", "Короткая дуга"))
        }
        if (s.contains("окисл") || s.contains("окали") || s.contains("oxide") || s.contains("scale")) {
            results += Diagnosis("Окисление / окалина", 73, listOf("Недостаток защиты", "Высокая температура", "Загрязнение"), listOf("Улучшить газовую защиту", "Снизить HI", "Очистка"))
        }
        if (s.contains("непровар") || s.contains("непроплав") || s.contains("lack of fusion") || s.contains("incomplete fusion")) {
            results += Diagnosis("Непровар / непроплавление", 83, listOf("Низкий ток / HI", "Высокая скорость", "Неправильный угол", "Загрязнение / плохая подготовка кромок"), listOf("Повысить ток", "Снизить скорость", "Правильная подготовка кромок и угол"))
        }
        if (s.contains("разбрызг") || s.contains("spatter")) {
            results += Diagnosis("Разбрызгивание", 66, listOf("Неправильный газ/режим", "Длинный stickout", "Загрязнение", "Высокое напряжение"), listOf("Оптимизировать параметры", "Pulse mode", "Короткий вылет"))
        }
        if (s.contains("шлак") || s.contains("slag") || s.contains("включен")) {
            results += Diagnosis("Шлаковые включения", 74, listOf("Плохая очистка между проходами", "Низкий ток", "Неправильный угол"), listOf("Тщательная очистка шлака", "Повысить ток", "Правильный угол и техника"))
        }
        if (s.contains("прожог") || s.contains("burn") || s.contains("сквозной") || s.contains("прожиг")) {
            results += Diagnosis("Прожог / Burn-through", 71, listOf("Слишком высокий ток на тонком металле", "Низкая скорость", "Неправильный зазор"), listOf("Снизить ток", "Повысить скорость", "Pulse или точечная сварка"))
        }
        if (s.contains("деформ") || s.contains("коробл") || s.contains("искрив") || s.contains("distortion")) {
            results += Diagnosis("Деформация / коробление", 68, listOf("Высокий HI", "Несимметричная секвенция", "Большой объём наплавки"), listOf("Снизить HI", "Сбалансированная секвенция", "Зажимы / фиксация"))
        }
        if (s.contains("наплыв") || s.contains("overlap") || s.contains("cold lap")) {
            results += Diagnosis("Наплыв / Overlap", 64, listOf("Низкий ток", "Высокая скорость", "Неправильный угол"), listOf("Повысить ток", "Снизить скорость", "Правильный угол"))
        }
        if (s.contains("недозаполн") || s.contains("underfill") || s.contains("неполный")) {
            results += Diagnosis("Недозаполнение / Underfill", 69, listOf("Недостаточный объём металла", "Высокая скорость", "Низкий ток"), listOf("Снизить скорость", "Повысить ток/WFS", "Дополнительный проход"))
        }
        if (s.contains("усилен") || s.contains("reinforcement") || s.contains("высот шва")) {
            results += Diagnosis("Избыточное усиление", 61, listOf("Слишком медленная скорость", "Высокий ток", "Неправильный угол"), listOf("Повысить скорость", "Снизить ток", "Правильная техника"))
        }
        if (results.isEmpty()) {
            results += Diagnosis("Общие рекомендации", 35, listOf("Недостаточно данных"), listOf("Уточните симптомы: поры, трещины, подрез, непровар, шлак, прожог, деформация, недозаполнение"))
        }
        return results.sortedByDescending { it.probability }
    }

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        val questions = mutableListOf<QuizQuestion>()
        val knowledge = listOf(
            QuizQuestion("Формула теплового вклада HI (с η)?", listOf("(V×I×60 / скорость) × η", "V×I / толщина", "Ток × диаметр", "Напряжение × газ"), 0, "knowledge"),
            QuizQuestion("Для алюминия типичный газ?", listOf("100% Ar", "CO2", "O2", "N2"), 0, "knowledge"),
            QuizQuestion("DCEP означает?", listOf("Электрод положительный", "Электрод отрицательный", "Переменный ток", "Импульсный"), 0, "knowledge"),
            QuizQuestion("Холодные трещины чаще связаны с?", listOf("Водородом и высоким CE", "Только оксидом", "Только газом", "Только скоростью"), 0, "knowledge"),
            QuizQuestion("Enabling switch в T1 должен быть?", listOf("В среднем положении", "Полностью нажат", "Отпущен", "Не нужен"), 0, "kcp-overview"),
            QuizQuestion("Типичный η для GMAW?", listOf("~0.8", "~0.6", "1.0", "0.4"), 0, "knowledge"),
            QuizQuestion("Для титана критично?", listOf("Инертная защита и чистота", "Высокий CO2", "Быстрое охлаждение", "Большой stickout"), 0, "knowledge")
        )
        questions += knowledge.shuffled().take(4)

        val procs = allProcedures.filter { it.id in completedIds || weakCategories.contains(it.category) }
        procs.shuffled().take(max(1, count - 4)).forEach { p ->
            val step = p.steps.randomOrNull() ?: return@forEach
            questions += QuizQuestion(
                "По процедуре «${p.title}»: ${step.title.take(50)}... Ключевой момент?",
                listOf(step.text.take(70) + "...", "Игнорировать безопасность", "Всегда максимальная скорость", "Не проверять зону"),
                0,
                p.id,
                p.category
            )
        }

        return questions.take(count.coerceIn(5, 12)).shuffled()
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weak: Set<String>, lastScore: Int?, lastTotal: Int?): Int {
        val base = 8
        val weakBonus = weak.size * 2
        val scoreRatio = if (lastTotal != null && lastTotal > 0 && lastScore != null) lastScore.toDouble() / lastTotal else 0.7
        return (base + weakBonus + if (scoreRatio < 0.6) 4 else 0).coerceIn(5, 12)
    }

    fun updateSm2(ease: Double, quality: Int): Pair<Double, Double> {
        val newEase = (ease + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02))).coerceIn(1.3, 2.5)
        val interval = when {
            quality < 3 -> 1.0
            else -> ease * (quality / 5.0)
        }
        return newEase to interval
    }

    fun fuzzyMatch(query: String, text: String): Boolean {
        if (query.isBlank()) return true
        val q = query.lowercase().trim()
        val t = text.lowercase()
        return t.contains(q) || q.split(" ").all { t.contains(it) }
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Перед AUT всегда проверяйте программу в T1 и зону безопасности.",
            "Для алюминия: чистый аргон, очистка оксида, контроль stickout, pulse.",
            "HI (кДж/мм) ≈ η × (U × I × 60) / (скорость мм/мин × 1000). η≈0.8 для GMAW.",
            "Hardox и высокоуглеродистые стали: preheat и низкий HI.",
            "Enabling switch — только среднее положение в T1/T2.",
            "Поры часто от влаги, загрязнения или недостаточной газовой защиты.",
            "Pulse mode помогает на тонком металле, алюминии и снижает разбрызгивание.",
            "Всегда сверяйтесь с WPS и документацией производителя.",
            "Контролируйте interpass температуру на нержавейке и Hardox.",
            "Правильная подготовка кромок снижает риск непровара.",
            "Для титана — полная инертная защита и крайне чистая поверхность.",
            "Очищайте шлак между проходами — иначе включения.",
            "В потолочной позиции (PE) снижайте ток и увеличивайте скорость для контроля ванны."
        )
        val day = ChronoUnit.DAYS.between(LocalDate.of(2024, 1, 1), LocalDate.now()).toInt()
        return tips[day % tips.size]
    }

    fun nextAction(completedIds: Set<String>, lastOpened: String?): String? {
        val incomplete = allProcedures.filter { it.id !in completedIds }
        return incomplete.firstOrNull()?.id ?: lastOpened
    }

    fun related(procedureId: String): List<String> {
        val relatedMap = mapOf(
            "kcp-overview" to listOf("mode-switch", "keypad-numpad", "hmi-keys"),
            "mode-switch" to listOf("kcp-overview", "hmi-keys"),
            "keypad-numpad" to listOf("kcp-overview"),
            "hmi-keys" to listOf("kcp-overview", "mode-switch")
        )
        return relatedMap[procedureId] ?: emptyList()
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) (score * 100 / total) else 0
        return "Пройдено процедур: ${completedIds.size}. Серия: $streak дней. Результат квиза: $pct%."
    }
}
