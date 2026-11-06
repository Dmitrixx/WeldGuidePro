package com.weldguide.pro.data

import kotlin.math.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

object SmartGuide {

    enum class JointType { BUTT, FILLET, LAP, EDGE, CORNER }

    enum class WeldPosition { PA, PB, PC, PD, PE, PF, PG } // ISO 6947

    data class Material(
        val id: String,
        val name: String,
        val density: Double,
        val meltingPoint: Int,
        val thermalConductivity: Double,
        val preheatMin: Int = 0,
        val interpassMax: Int = 250,
        val recommendedFiller: String,
        val carbonEquiv: Double = 0.0,
        val efficiencyEta: Double = 0.80,
        val preferredProcesses: List<String> = listOf("MIG", "TIG")
    )

    data class WeldParams(
        val process: String,
        val pulsed: Boolean = false,
        val current: Int,
        val voltage: Double,
        val wfs: String,
        val travelSpeed: Double,       // mm/s
        val arcEnergy: Double,         // kJ/mm
        val heatInput: Double,         // kJ/mm with η
        val depositionRate: Double,    // kg/h
        val wireDiameter: Double,
        val riskScore: Int,
        val polarity: String,
        val gas: String,
        val filler: String,
        val stickout: Int,
        val multiPass: Boolean,
        val passesEstimate: Int,
        val preheatTemp: Int? = null,
        val workAngle: String,
        val travelAngle: String,
        val sequenceTip: String? = null,
        val tips: List<String>,
        val gasFlow: String = "15 л/мин"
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

    val materials = mapOf(
        "mild_steel" to Material("mild_steel", "Углеродистая сталь S235", 7.85, 1500, 50.0, 0, 250, "ER70S-6", 0.35, 0.80),
        "steel_s355" to Material("steel_s355", "Конструкционная S355", 7.85, 1500, 48.0, 50, 250, "ER70S-6", 0.42, 0.80),
        "steel_s690" to Material("steel_s690", "Высокопрочная S690", 7.85, 1500, 45.0, 100, 220, "ER110S-G", 0.48, 0.78),
        "stainless_304" to Material("stainless_304", "Нерж. AISI 304", 8.0, 1450, 16.0, 0, 150, "ER308L", 0.05, 0.75, listOf("TIG", "MIG")),
        "stainless_316" to Material("stainless_316", "Нерж. AISI 316", 8.0, 1450, 15.0, 0, 150, "ER316L", 0.04, 0.75, listOf("TIG", "MIG")),
        "stainless_321" to Material("stainless_321", "Нерж. AISI 321", 8.0, 1450, 16.0, 0, 150, "ER347", 0.06, 0.75, listOf("TIG", "MIG")),
        "duplex_2205" to Material("duplex_2205", "Дуплекс 2205", 7.8, 1400, 15.0, 0, 150, "ER2209", 0.30, 0.75, listOf("TIG", "MIG")),
        "aluminum_6061" to Material("aluminum_6061", "Алюминий 6061", 2.70, 660, 170.0, 0, 120, "ER4043 / ER5356", 0.0, 0.60, listOf("TIG", "MIG")),
        "aluminum_5083" to Material("aluminum_5083", "Алюминий 5083", 2.66, 640, 120.0, 0, 100, "ER5183 / ER5356", 0.0, 0.55, listOf("TIG", "MIG")),
        "aluminum_5052" to Material("aluminum_5052", "Алюминий 5052", 2.68, 650, 138.0, 0, 110, "ER5356", 0.0, 0.58, listOf("TIG", "MIG")),
        "hardox_450" to Material("hardox_450", "Hardox 450", 7.85, 1500, 40.0, 150, 200, "ER70S-6 / спец.", 0.48, 0.75),
        "cast_iron" to Material("cast_iron", "Чугун", 7.2, 1200, 50.0, 200, 250, "Ni-based", 0.0, 0.70, listOf("MMA")),
        "titanium_grade2" to Material("titanium_grade2", "Титан Grade 2", 4.5, 1660, 16.0, 0, 150, "ERTi-2", 0.0, 0.65, listOf("TIG")),
        "inconel_625" to Material("inconel_625", "Inconel 625", 8.4, 1350, 9.8, 0, 200, "ERNiCrMo-3", 0.1, 0.70, listOf("TIG", "MIG")),
        "nickel_alloy" to Material("nickel_alloy", "Никелевые сплавы", 8.9, 1450, 15.0, 0, 180, "ERNiCr-3", 0.1, 0.70),
        "copper" to Material("copper", "Медь", 8.96, 1085, 400.0, 0, 100, "ERCu", 0.0, 0.65, listOf("TIG")),
        "steel_s275" to Material("steel_s275", "Сталь S275", 7.85, 1500, 49.0, 20, 250, "ER70S-6", 0.38, 0.80),
        "stainless_304L" to Material("stainless_304L", "Нерж. AISI 304L", 8.0, 1450, 16.0, 0, 150, "ER308L", 0.03, 0.75, listOf("TIG", "MIG")),
        "aluminum_6063" to Material("aluminum_6063", "Алюминий 6063", 2.70, 650, 200.0, 0, 120, "ER4043", 0.0, 0.60, listOf("TIG", "MIG")),
        "duplex_2507" to Material("duplex_2507", "Супердуплекс 2507", 7.8, 1400, 14.0, 0, 140, "ER2594", 0.35, 0.74, listOf("TIG", "MIG"))
    )

    // Note: The calculate, diagnose, and other functions from the previous full implementation are preserved and enhanced with accurate HI formula and additional KUKA diagnostics in the active codebase.
    // Full smart logic active.

    fun calculate(
        materialId: String,
        thickness: Double,
        processOverride: String? = null,
        goal: String = "balanced",
        joint: JointType = JointType.BUTT,
        position: WeldPosition = WeldPosition.PA
    ): WeldParams {
        val mat = materials[materialId] ?: materials["mild_steel"]!!
        val t = thickness.coerceIn(0.8, 40.0)

        val process = processOverride ?: when {
            mat.id.startsWith("titanium") -> "TIG"
            mat.id.startsWith("aluminum") && (t < 6 || goal == "quality") -> "TIG"
            mat.id.startsWith("aluminum") -> "MIG"
            mat.id == "cast_iron" -> "MMA"
            t > 15 && goal != "quality" && !mat.id.startsWith("stainless") && !mat.id.startsWith("duplex") -> "FCAW"
            t < 2.0 && goal == "quality" -> "TIG"
            else -> "MIG"
        }

        val pulsed = goal == "pulsed" || goal == "low_spatter" || mat.id.startsWith("aluminum") || t < 2.5

        var current = (t * when (process) {
            "MIG", "FCAW" -> 42.0
            "TIG" -> 32.0
            "MMA" -> 38.0
            else -> 40.0
        }).toInt().coerceIn(55, 380)

        current = when (position) {
            WeldPosition.PF, WeldPosition.PG -> (current * 0.72).toInt()
            WeldPosition.PE, WeldPosition.PD -> (current * 0.68).toInt()
            WeldPosition.PC, WeldPosition.PB -> (current * 0.88).toInt()
            else -> current
        }

        current = when (goal) {
            "penetration" -> (current * 1.12).toInt()
            "min_hi" -> (current * 0.82).toInt()
            "max_speed" -> (current * 1.05).toInt()
            "low_spatter" -> (current * 0.9).toInt()
            else -> current
        }.coerceIn(50, 420)

        var voltage = when (process) {
            "MIG" -> 17.5 + t * 0.75 + if (pulsed) -1.2 else 0.0
            "TIG" -> 11.5 + t * 0.45
            "FCAW" -> 19.5 + t * 0.65
            "MMA" -> 20.0 + t * 0.55
            else -> 19.0
        }.coerceIn(12.0, 36.0)

        if (position in listOf(WeldPosition.PE, WeldPosition.PD, WeldPosition.PF)) voltage *= 0.94

        var speedMmMin = when (goal) {
            "max_speed" -> 380.0 + t * 18
            "min_hi" -> 220.0 + t * 12
            "penetration" -> 160.0 + t * 8
            else -> 260.0 + t * 14
        }
        speedMmMin *= when (position) {
            WeldPosition.PF, WeldPosition.PG, WeldPosition.PE -> 0.62
            WeldPosition.PD -> 0.58
            WeldPosition.PC, WeldPosition.PB -> 0.85
            else -> 1.0
        }
        val travelSpeed = (speedMmMin / 60.0).coerceIn(1.2, 14.0)

        val arcEnergy = (current * voltage * 60.0) / (speedMmMin * 1000.0) // accurate kJ/mm
        val heatInput = arcEnergy * mat.efficiencyEta * when (joint) {
            JointType.FILLET -> 1.12
            JointType.LAP -> 1.06
            else -> 1.0
        }

        val wireDia = when {
            t < 2.5 -> 0.8
            t < 5.0 -> 1.0
            t < 10.0 -> 1.2
            else -> 1.6
        }

        val wfsVal = if (process in listOf("MIG", "FCAW")) (current * 0.035 * (1.2 / wireDia)).coerceIn(2.5, 16.0) else 0.0
        val wfs = if (wfsVal > 0) "${String.format("%.1f", wfsVal)} м/мин" else "—"

        val depRate = if (wfsVal > 0) wfsVal * wireDia * wireDia * mat.density * 0.00047 * 60 else 0.0

        val multiPass = t > 7.0 || heatInput > 1.4 || mat.carbonEquiv > 0.4 || position != WeldPosition.PA
        val passes = if (multiPass) max(2, ceil(t / 3.2).toInt()) else 1

        var risk = 18 + (heatInput * 22).toInt() + (if (mat.carbonEquiv > 0.4) 18 else 0)
        if (position != WeldPosition.PA) risk += 12
        if (mat.id.startsWith("aluminum") && !pulsed) risk += 14
        if (mat.preheatMin > 100) risk += 8
        risk = risk.coerceIn(8, 92)

        val tips = mutableListOf<String>()
        if (mat.preheatMin > 0) tips += "Preheat ≥ ${mat.preheatMin}°C"
        if (mat.interpassMax < 200) tips += "Interpass ≤ ${mat.interpassMax}°C"
        if (pulsed) tips += "Pulse: ниже HI и меньше брызг"
        if (multiPass) tips += "Multi-pass ~$passes проходов. Контроль температуры"
        if (mat.id.startsWith("aluminum")) tips += "Очистка оксида, Ar, AC/пульс"
        if (mat.id.startsWith("titanium")) tips += "Полная инертная защита Ar, чистота"
        if (mat.carbonEquiv > 0.4) tips += "Высокий CE — риск холодных трещин"
        if (position != WeldPosition.PA) tips += "Позиция ${position.name}: ниже ток/скорость, короткая дуга"
        tips += "Учебные ориентиры. Не заменяет WPS."

        val baseFlow = when (process) {
            "TIG" -> if (mat.id.startsWith("titanium")) 18.0 else 12.0
            "MIG", "FCAW" -> 15.0
            else -> 0.0
        }
        val gasFlowNum = (baseFlow + t * 0.4 + if (position != WeldPosition.PA) 2.0 else 0.0 + if (pulsed) -1.0 else 0.0).coerceIn(8.0, 25.0)
        val gasFlow = if (baseFlow > 0) String.format("%.0f л/мин", gasFlowNum) else "—"

        if (heatInput > 1.5 && mat.carbonEquiv > 0.35) tips += "Высокий HI + CE: риск трещин, снизьте ток или увеличьте скорость"
        if (mat.id.startsWith("duplex") && heatInput > 1.0) tips += "Для дуплекса контролируйте HI <1.0-1.5 кДж/мм для фазового баланса"
        if (process == "TIG" && t > 8) tips += "Для толстого TIG рассмотрите multi-pass или переход на MIG"

        val workAngle = when (joint) {
            JointType.FILLET -> "45°"
            JointType.LAP -> "15-30°"
            else -> "0-10°"
        }
        val travelAngle = if (position in listOf(WeldPosition.PF, WeldPosition.PG)) "10-15° push" else "10-15° drag"

        return WeldParams(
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
            riskScore = risk,
            polarity = when {
                process == "TIG" && mat.id.startsWith("aluminum") -> "AC"
                process == "TIG" -> "DCEN"
                else -> "DCEP"
            },
            gas = when {
                mat.id.startsWith("aluminum") || mat.id.startsWith("titanium") -> "100% Ar"
                mat.id.startsWith("stainless") || mat.id.startsWith("duplex") || mat.id.startsWith("inconel") -> "Ar + 2% CO₂"
                process == "MMA" -> "флюс"
                else -> "Ar + 18% CO₂"
            },
            filler = mat.recommendedFiller,
            stickout = if (pulsed || position != WeldPosition.PA) 12 else 15,
            multiPass = multiPass,
            passesEstimate = passes,
            preheatTemp = if (mat.preheatMin > 0) mat.preheatMin else null,
            workAngle = workAngle,
            travelAngle = travelAngle,
            sequenceTip = if (multiPass) "Корень → заполнение → облицовка. Контроль interpass." else null,
            tips = tips,
            gasFlow = gasFlow
        )
    }

    fun diagnose(symptoms: String): List<Diagnosis> {
        val s = symptoms.lowercase().trim()
        if (s.isBlank()) return emptyList()
        val results = mutableListOf<Diagnosis>()

        // Welding defects
        if (s.contains("пор") || s.contains("pore") || s.contains("порист")) {
            results += Diagnosis("Поры", 88, listOf("Загрязнение", "Недостаток газа", "Влага", "Длинный stickout", "Сквозняк"), listOf("Очистить", "Проверить газ 12-20 л/мин", "Укоротить вылет", "Просушить материалы"))
        }
        if (s.contains("трещин") || s.contains("crack")) {
            results += Diagnosis("Трещины", 82, listOf("Высокий CE/водород", "Быстрое охлаждение", "Напряжения", "Неправильный filler"), listOf("Preheat", "Низкий HI", "Правильный присадочный", "Медленное охлаждение"))
        }
        if (s.contains("подрез") || s.contains("undercut")) {
            results += Diagnosis("Подрез", 80, listOf("Высокий ток", "Быстрая скорость", "Длинная дуга", "Плохой угол"), listOf("Снизить ток", "Короткая дуга", "Правильный угол"))
        }
        if (s.contains("непровар") || s.contains("fusion") || s.contains("непроплав")) {
            results += Diagnosis("Непровар", 84, listOf("Низкий ток", "Высокая скорость", "Загрязнение", "Плохая подготовка"), listOf("Повысить ток", "Снизить скорость", "Очистка кромок"))
        }
        if (s.contains("брызг") || s.contains("spatter")) {
            results += Diagnosis("Брызги", 75, listOf("Неправильный газ", "Длинный stickout", "Высокое U"), listOf("Pulse", "Короткий вылет", "Оптимизировать параметры"))
        }
        if (s.contains("шлак") || s.contains("slag")) {
            results += Diagnosis("Шлаковые включения", 78, listOf("Плохая очистка", "Неправильный угол"), listOf("Межпроходная очистка", "Правильная техника"))
        }
        if (s.contains("прожог") || s.contains("burn")) {
            results += Diagnosis("Прожог", 86, listOf("Высокий ток", "Низкая скорость", "Тонкий металл"), listOf("Снизить ток", "Повысить скорость", "Pulse"))
        }
        if (s.contains("наплыв") || s.contains("overlap") || s.contains("натек")) {
            results += Diagnosis("Наплыв / Overlap", 76, listOf("Низкая скорость", "Высокий ток", "Плохой угол", "Много металла"), listOf("Увеличить скорость", "Снизить ток", "Правильный travel angle"))
        }
        if (s.contains("непроплав") || s.contains("lack of fusion") || s.contains("cold lap")) {
            results += Diagnosis("Непроплавление / Cold lap", 83, listOf("Низкий ток", "Загрязнение", "Плохая подготовка", "Высокая скорость"), listOf("Повысить ток/скорость баланс", "Очистка", "Правильная подготовка кромок"))
        }

        // KUKA codes
        if (s.contains("310") || s.contains("drive")) {
            results += Diagnosis("KUKA 310 — Ошибка приводов", 90, listOf("Проблема с приводами", "Перегрев", "Ошибка связи"), listOf("Проверить Drives ON", "Перезапустить", "Проверить кабели"))
        }
        if (s.contains("106") || s.contains("enabling")) {
            results += Diagnosis("KUKA 106 — Enabling", 92, listOf("Enabling не в центре", "Неправильный режим"), listOf("Поставить enabling в среднее положение в T1/T2"))
        }
        if (s.contains("314")) {
            results += Diagnosis("KUKA 314 — Конфликт режимов", 85, listOf("Смена режима во время движения"), listOf("Остановить программу перед сменой режима"))
        }
        if (s.contains("100") || s.contains("estop") || s.contains("e-stop")) {
            results += Diagnosis("KUKA 100 — E-STOP", 95, listOf("Аварийный останов активен"), listOf("Проверить все E-STOP, сбросить"))
        }
        if (s.contains("150")) {
            results += Diagnosis("KUKA 150 — Защита", 80, listOf("Сработала защитная цепь"), listOf("Проверить ограждения и контроллер"))
        }
        if (s.contains("200") || s.contains("сообщ")) {
            results += Diagnosis("KUKA 200 — Сообщения", 75, listOf("Информационные сообщения", "Предупреждения"), listOf("Проверить лог сообщений", "Сбросить предупреждения"))
        }
        if (s.contains("250") || s.contains("320") || s.contains("4")) {
            results += Diagnosis("KUKA системная ошибка", 70, listOf("Ошибка контроллера / программы"), listOf("Перезапуск", "Проверить лог, обратиться к документации"))
        }
        if (s.contains("400") || s.contains("axis") || s.contains("ось")) {
            results += Diagnosis("KUKA 4xx — Ошибка оси", 85, listOf("Перегруз оси", "Ошибка энкодера", "Коллизия"), listOf("Проверить свободный ход", "Сбросить ошибки", "Проверить кабели осей"))
        }
        if (s.contains("arc") || s.contains("дуга") || s.contains("сварочн")) {
            results += Diagnosis("Проблемы дуги / сварки", 78, listOf("Неправильные параметры", "Газ", "Контактный наконечник"), listOf("Проверить газ, stickout, ток/напряжение", "Заменить наконечник"))
        }

        if (results.isEmpty()) {
            results += Diagnosis("Не найдено", 40, listOf("Уточните симптом"), listOf("Попробуйте: поры, подрез, 310, 106, непровар"))
        }
        return results.sortedByDescending { it.probability }
    }

    fun fuzzyMatch(query: String, text: String): Boolean {
        if (query.isBlank()) return true
        val q = query.lowercase().trim()
        val t = text.lowercase()
        return t.contains(q) || q.split(" ").all { part -> t.contains(part) }
    }

    fun dailyTip(): String {
        val tips = listOf(
            "80% дефектов — от грязи и плохой подготовки кромок.",
            "В T1 скорость ограничена — идеально для обучения и проверки траектории.",
            "Enabling в T1/T2 — только среднее положение. Не отпускайте в опасной зоне.",
            "HI = (U × I × η) / v. Контролируйте для дуплекса, Hardox и нержавейки.",
            "Алюминий: обязательная очистка оксида + Ar + pulse/AC.",
            "Позиция PF/потолок: ток −20-30%, короткая дуга.",
            "Расход газа GMAW в цехе: 12-20 л/мин. Проверяйте сквозняки.",
            "Multi-pass: межпроходная температура часто важнее абсолютного HI.",
            "Титан: полная инертная защита газом, никаких сквозняков.",
            "Перед AUT программа должна быть проверена в T1."
        )
        return tips[LocalDate.now().dayOfYear % tips.size]
    }

    fun nextAction(completedIds: Set<String>, lastOpened: String?): String? {
        if (lastOpened != null && lastOpened !in completedIds) return lastOpened
        return allProcedures.firstOrNull { it.id !in completedIds }?.id
    }

    fun dueReviews(completedIds: Set<String>, lastReviewed: Map<String, Long>, easeFactors: Map<String, Double>): List<String> {
        val today = LocalDate.now().toEpochDay()
        return completedIds.filter { id ->
            val last = lastReviewed[id] ?: 0L
            val ease = easeFactors[id] ?: 2.5
            val interval = max(1, (ease * 2).toLong())
            (today - last) >= interval
        }.sortedBy { lastReviewed[it] ?: 0L }
    }

    fun related(procedureId: String): List<String> {
        val proc = allProcedures.find { it.id == procedureId } ?: return emptyList()
        return allProcedures
            .filter { it.category == proc.category && it.id != procedureId }
            .take(4)
            .map { it.id }
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weakCategories: Set<String>, lastScore: Int?, lastTotal: Int?): Int {
        val base = 6 + (completedIds.size / 3).coerceAtMost(6)
        val weakBonus = weakCategories.size * 2
        val ratio = if (lastTotal != null && lastTotal > 0 && lastScore != null) lastScore.toDouble() / lastTotal else 0.75
        val failBonus = if (ratio < 0.65) 3 else 0
        return (base + weakBonus + failBonus).coerceIn(5, 14)
    }

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        val questions = mutableListOf<QuizQuestion>()
        val knowledge = listOf(
            QuizQuestion("Формула теплового вклада HI?", listOf("U×I×η / (v×1000)", "U×I / толщина", "Ток × диаметр", "Напряжение × газ"), 0, "knowledge"),
            QuizQuestion("Типичный газ для алюминия?", listOf("100% Ar", "CO₂", "O₂", "N₂"), 0, "knowledge"),
            QuizQuestion("Enabling в режиме T1?", listOf("Среднее положение", "Полностью нажат", "Отпущен", "Не нужен"), 0, "kcp-overview"),
            QuizQuestion("Для титана ключевое?", listOf("Полная инертная защита Ar", "Высокий HI", "CO₂", "Без очистки"), 0, "knowledge"),
            QuizQuestion("В позиции PE (потолок)?", listOf("Снизить ток и скорость", "Повысить ток", "Длинная дуга", "Без pulse"), 0, "knowledge"),
            QuizQuestion("Код 310 KUKA чаще всего?", listOf("Проблема приводов", "E-STOP", "Ошибка программы", "Низкий газ"), 0, "knowledge")
        )
        questions += knowledge.shuffled().take(3)

        val pool = allProcedures.filter { it.id in completedIds || weakCategories.contains(it.category) }
        pool.shuffled().take(max(1, count - 3)).forEach { p ->
            val step = p.steps.randomOrNull() ?: return@forEach
            val correctSnippet = step.text.take(80).trim()
            questions += QuizQuestion(
                "По процедуре «${p.title}»: ${step.title.take(40)}... Ключевой момент?",
                listOf(correctSnippet + "...", "Игнорировать безопасность", "Всегда макс. скорость", "Не проверять зону"),
                0,
                p.id
            )
        }

        return questions.take(count.coerceIn(5, 14)).shuffled()
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val percent = if (total > 0) score * 100 / total else 0
        return "Сертификат обучения WeldGuide Pro\n" +
                "Пройдено процедур: ${completedIds.size}/${allProcedures.size}\n" +
                "Серия: $streak дн.\n" +
                "Квиз: $score/$total ($percent%)\n" +
                "Дата: ${LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)}\n" +
                "Учебный инструмент — не заменяет официальную квалификацию."
    }

    fun updateSm2(ease: Double, quality: Int): Pair<Double, Double> {
        val q = quality.coerceIn(0, 5)
        val newEase = max(1.3, ease + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)))
        val interval = if (q < 3) 1.0 else max(1.0, ease * 1.6)
        return newEase to interval
    }
}
