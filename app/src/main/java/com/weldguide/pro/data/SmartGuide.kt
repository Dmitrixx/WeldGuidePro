package com.weldguide.pro.data

import kotlin.math.*
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Maximally intelligent guide for welding procedures, parameter calculation,
 * defect diagnostics, spaced repetition, and adaptive learning.
 * Continuously improved for realism and educational value.
 * Enhanced 2026-11-09+: Improved heat input formulas, expanded diagnostics,
 * more accurate parameter estimation, better adaptive learning.
 */
object SmartGuide {

    // ── Materials ──────────────────────────────────────────────────
    data class Material(
        val id: String,
        val name: String,
        val thermalConductivity: Double, // relative to mild steel (~50 W/mK)
        val meltingPoint: Int,
        val preheatSensitive: Boolean = false,
        val carbonEquivalentApprox: Double = 0.25
    )

    val materials = mapOf(
        "mild_steel" to Material("mild_steel", "Углеродистая сталь", 1.0, 1500, false, 0.25),
        "stainless" to Material("stainless", "Нержавеющая", 0.4, 1400, true, 0.1),
        "aluminum" to Material("aluminum", "Алюминий", 4.0, 660, false, 0.0),
        "cast_iron" to Material("cast_iron", "Чугун", 1.2, 1200, true, 0.8),
        "copper" to Material("copper", "Медь", 6.0, 1085, false, 0.0),
        "titanium" to Material("titanium", "Титан", 0.3, 1668, true, 0.0),
        "galvanized" to Material("galvanized", "Оцинкованная сталь", 1.0, 1500, false, 0.25),
        "high_strength" to Material("high_strength", "Высокопрочная сталь", 0.9, 1520, true, 0.45),
        "duplex" to Material("duplex", "Дуплекс нерж", 0.35, 1450, true, 0.15),
        "nickel" to Material("nickel", "Никелевые сплавы", 0.25, 1450, true, 0.05),
        "magnesium" to Material("magnesium", "Магний", 2.5, 650, false, 0.0),
        "hsla" to Material("hsla", "HSLA сталь", 0.95, 1510, true, 0.38),
        "inconel" to Material("inconel", "Inconel (Ni-Cr)", 0.22, 1390, true, 0.05),
        "tool_steel" to Material("tool_steel", "Инструментальная сталь", 0.85, 1450, true, 0.55),
        "bronze" to Material("bronze", "Бронза", 1.5, 950, false, 0.0),
        "zinc_coated" to Material("zinc_coated", "Цинковое покрытие (толстое)", 1.0, 1500, false, 0.25),
        "hastelloy" to Material("hastelloy", "Hastelloy (Ni-Mo-Cr)", 0.18, 1370, true, 0.04),
        "monel" to Material("monel", "Monel (Ni-Cu)", 0.28, 1300, true, 0.05),
        "super_duplex" to Material("super_duplex", "Super Duplex", 0.32, 1460, true, 0.18),
        "aluminum_5xxx" to Material("aluminum_5xxx", "Алюминий 5xxx (Mg)", 3.8, 640, false, 0.0),
        "aluminum_6xxx" to Material("aluminum_6xxx", "Алюминий 6xxx (Mg-Si)", 3.9, 650, false, 0.0),
        "aluminum_2xxx" to Material("aluminum_2xxx", "Алюминий 2xxx (Cu)", 3.5, 660, true, 0.0),
        "stainless_304" to Material("stainless_304", "Нерж. 304", 0.42, 1400, true, 0.08),
        "stainless_316" to Material("stainless_316", "Нерж. 316", 0.38, 1375, true, 0.07),
        "copper_nickel" to Material("copper_nickel", "Медь-никель", 0.9, 1170, false, 0.0)
    )

    enum class JointType { BUTT, FILLET, LAP, EDGE, CORNER }
    enum class WeldPosition { PA, PB, PC, PD, PE, PF, PG }

    data class WeldParams(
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
        val carbonEquivalent: Double,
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
        val estimatedTimeMin: Int,
        val estimatedCostEur: Double,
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

    // ── Calculator ─────────────────────────────────────────────────
    fun calculate(
        materialId: String,
        thickness: Double,
        processOverride: String?,
        goal: String,
        joint: JointType,
        position: WeldPosition
    ): WeldParams {
        val mat = materials[materialId] ?: materials["mild_steel"]!!
        val process = processOverride ?: when {
            mat.thermalConductivity > 3.5 -> "MIG"
            mat.id.contains("stainless") || mat.id.contains("nickel") || mat.id.contains("inconel") || mat.id.contains("hastelloy") -> "TIG"
            mat.id.contains("cast_iron") -> "MMA"
            else -> "MIG"
        }
        val pulsed = (process == "MIG" && (thickness < 3.5 || mat.thermalConductivity > 3.0 || goal.contains("pulsed"))) ||
                     (process == "TIG" && thickness < 2.0)

        // Better wire diameter selection
        val wireDia = when {
            thickness < 2.0 -> 0.8
            thickness < 6.0 -> 1.0
            thickness < 12.0 -> 1.2
            else -> 1.6
        }.let { if (process == "TIG") it * 0.8 else it }

        // More realistic current based on thickness, process, wire, goal
        var baseCurrent = when (process) {
            "TIG" -> (70 + thickness * 28).toInt()
            "MMA" -> (85 + thickness * 32).toInt()
            "FCAW" -> (110 + thickness * 22).toInt()
            else -> (90 + thickness * 25).toInt() // MIG
        }
        baseCurrent = (baseCurrent * when (goal) {
            "penetration", "max_penetration" -> 1.18
            "speed", "max_speed" -> 1.12
            "quality", "min_hi" -> 0.88
            "low_spatter" -> 0.92
            else -> 1.0
        }).toInt()

        // Position factor
        val posFactor = when (position) {
            WeldPosition.PF, WeldPosition.PG -> 0.85
            WeldPosition.PD, WeldPosition.PE -> 0.9
            WeldPosition.PC -> 0.95
            else -> 1.0
        }
        val current = (baseCurrent * posFactor).toInt().coerceIn(50, 380)

        val voltage = when (process) {
            "TIG" -> 11.5 + current * 0.028
            "MMA" -> 19.5 + current * 0.042
            "FCAW" -> 22.0 + current * 0.03
            else -> 17.5 + current * 0.032
        }.let { (it * 10).roundToInt() / 10.0 }

        // Travel speed in mm/s, adjusted
        var travelSpeed = when (position) {
            WeldPosition.PF, WeldPosition.PG -> 3.2
            WeldPosition.PD, WeldPosition.PE -> 3.8
            else -> 5.2
        }
        travelSpeed *= if (joint == JointType.FILLET) 0.82 else 1.0
        if (goal.contains("speed")) travelSpeed *= 1.15
        if (goal.contains("quality") || goal.contains("min_hi")) travelSpeed *= 0.9
        travelSpeed = travelSpeed.coerceIn(2.0, 12.0)

        // Correct heat input calculation
        // HI (kJ/mm) = (U * I * 60) / (v_mm_per_min * 1000) * η
        val speedMmPerMin = travelSpeed * 60.0
        val arcEnergy = (current * voltage * 60.0) / (speedMmPerMin * 1000.0) // kJ/mm without η
        val efficiency = when (process) {
            "TIG" -> 0.55
            "MMA" -> 0.75
            "FCAW" -> 0.82
            else -> 0.72
        }
        val heatInput = arcEnergy * efficiency

        val passes = max(1, ceil(thickness / (if (joint == JointType.FILLET) 4.5 else 3.2)).toInt())

        val riskBase = (mat.carbonEquivalentApprox * 120 + (if (thickness > 12) 25 else if (thickness > 8) 15 else 0) + (if (mat.preheatSensitive) 20 else 0)).toInt()
        val riskScore = riskBase.coerceIn(5, 98)

        val preheat = if (mat.preheatSensitive && thickness > 5) (70 + thickness * 6 + mat.carbonEquivalentApprox * 50).toInt() else null
        val interpass = if (preheat != null) (preheat + 15).coerceAtMost(250) else null

        val tips = mutableListOf<String>()
        if (mat.thermalConductivity > 3.5) tips.add("Высокая теплопроводность — рекомендуется pulsed и повышенный ток")
        if (position == WeldPosition.PF || position == WeldPosition.PG) tips.add("Вертикальная позиция: контролируйте ванну, уменьшите скорость и ток при необходимости")
        if (joint == JointType.FILLET) tips.add("Угловой шов: угол электрода ~45°, обеспечьте равномерное проплавление обеих кромок")
        if (riskScore > 55) tips.add("Высокий риск трещин/закалки — обязателен контроль преднагрева и interpass")
        if (pulsed) tips.add("Pulsed режим снижает тепловложение и брызги")
        if (thickness < 2.0) tips.add("Тонкий металл: риск прожога, используйте подкладку или pulsed")
        tips.add("Все рекомендации учебные. Проверяйте WPS, проводите квалификацию и тестирование.")

        // Deposition rate approx kg/h
        val depRate = when (process) {
            "MIG", "FCAW" -> (current * wireDia * 0.012)
            else -> (current * 0.008)
        }.let { (it * 10).roundToInt() / 10.0 }

        return WeldParams(
            process = process,
            pulsed = pulsed,
            current = current,
            voltage = voltage,
            wfs = "${(current * (if (process == "MIG") 0.75 else 0.5)).toInt()} см/мин",
            travelSpeed = (travelSpeed * 10).roundToInt() / 10.0,
            arcEnergy = (arcEnergy * 10).roundToInt() / 10.0,
            heatInput = (heatInput * 10).roundToInt() / 10.0,
            depositionRate = depRate,
            wireDiameter = (wireDia * 10).roundToInt() / 10.0,
            passesEstimate = passes,
            riskScore = riskScore,
            carbonEquivalent = mat.carbonEquivalentApprox,
            coolingRate = if (heatInput < 0.8) "высокая" else if (heatInput < 1.5) "средняя" else "низкая",
            hardnessRisk = if (riskScore > 65) "высокий" else if (riskScore > 40) "средний" else "низкий",
            polarity = if (process == "TIG" || process == "MIG") "DC+" else "DC-",
            gas = when {
                mat.id.contains("aluminum") -> "100% Ar"
                mat.id.contains("stainless") || mat.id.contains("nickel") || mat.id.contains("inconel") -> "Ar + 2-5% CO2"
                mat.id.contains("titanium") -> "100% Ar (чистота)"
                else -> "Ar + 15-20% CO2"
            },
            gasFlow = if (thickness > 10) "15-20 л/мин" else "12-16 л/мин",
            filler = when {
                mat.id.contains("aluminum") -> "ER5356 / ER4043"
                mat.id.contains("stainless_304") -> "ER308L"
                mat.id.contains("stainless") -> "ER316L / ER308L"
                mat.id.contains("inconel") -> "ERNiCr-3"
                else -> "ER70S-6"
            },
            stickout = if (process == "MIG" || process == "FCAW") if (thickness < 4) 10 else 15 else 0,
            preheatTemp = preheat,
            interpassTemp = interpass,
            workAngle = if (joint == JointType.FILLET) "45°" else "90°",
            travelAngle = if (position == WeldPosition.PF || position == WeldPosition.PG) "5-10°" else "10-15°",
            sequenceTip = if (passes > 1) "Root pass → fill passes → cap. Контролируйте interpass температуру." else null,
            multiPass = passes > 1,
            estimatedTimeMin = (thickness * 1.8 + passes * 2.5).toInt().coerceAtLeast(2),
            estimatedCostEur = (thickness * 0.7 + passes * 1.2 + (if (mat.preheatSensitive) 0.5 else 0.0)).let { (it * 10).roundToInt() / 10.0 },
            tips = tips
        )
    }

    // ── Diagnostics ─────────────────────────────────────────────────
    private val defectDb = listOf(
        Diagnosis("Поры", 88, listOf("Влага в газе или проволоке", "Загрязнение поверхности", "Недостаточный расход защитного газа", "Слишком длинный stickout"), listOf("Сухая проволока и газ", "Тщательная очистка", "Проверить расход газа 12-18 л/мин", "Укоротить stickout")),
        Diagnosis("Подрез", 72, listOf("Слишком высокий ток", "Высокая скорость сварки", "Неправильный угол электрода", "Неправильная техника"), listOf("Снизить ток на 10-15%", "Замедлить движение", "Скорректировать угол", "Практиковать технику")),
        Diagnosis("Непровар", 78, listOf("Низкий ток", "Большой зазор или неправильная подготовка", "Загрязнение", "Недостаточный угол"), listOf("Увеличить ток", "Правильная подготовка кромок", "Очистка", "Оптимизировать угол")),
        Diagnosis("Прожог", 62, listOf("Высокий ток на тонком металле", "Медленная скорость", "Отсутствие подкладки"), listOf("Снизить ток", "Увеличить скорость", "Использовать подкладку или pulsed")),
        Diagnosis("Трещины", 82, listOf("Высокий углеродный эквивалент", "Быстрое охлаждение", "Водород в шве", "Высокие напряжения"), listOf("Преднагрев", "Медленное охлаждение", "Низководородные материалы", "Правильная последовательность")),
        Diagnosis("Arc blow", 68, listOf("Магнитное поле", "DC на намагниченной детали", "Неправильное положение заземления"), listOf("Перейти на AC", "Изменить положение заземления", "Размагничивание")),
        Diagnosis("Wire stick", 58, listOf("Низкое напряжение", "Короткий stickout", "Плохой контакт наконечника", "Загрязнение"), listOf("Увеличить напряжение", "Проверить наконечник", "Очистить", "Правильный stickout")),
        Diagnosis("KUKA 310", 92, listOf("Потеря mastering", "Проблемы с датчиками осей", "После столкновения или перегрузки"), listOf("Выполнить mastering всех осей", "Проверить датчики", "Проверить механику")),
        Diagnosis("KUKA 100", 75, listOf("Срабатывание safety circuit", "E-Stop", "Открыты ограждения", "Проблемы с enabling switch"), listOf("Сбросить safety", "Проверить все цепи безопасности", "Закрыть ограждения")),
        Diagnosis("KUKA 1", 87, listOf("Требуется mastering"), listOf("Выполнить процедуру mastering через KCP")),
        Diagnosis("KUKA 10", 80, listOf("Safety stop"), listOf("Acknowledge и проверка причин")),
        Diagnosis("Кратер", 52, listOf("Резкий обрыв дуги", "Отсутствие crater fill"), listOf("Использовать crater fill", "Плавное завершение шва")),
        Diagnosis("Брызги", 48, listOf("Высокий ток", "Неправильный газ", "Загрязнение", "Неправильный stickout"), listOf("Снизить ток или использовать pulsed", "Правильный газ", "Очистка")),
        Diagnosis("Шлак", 65, listOf("Неправильный угол", "Низкая скорость", "Недостаточная очистка между проходами"), listOf("Правильный угол", "Очистка между проходами", "Оптимальная скорость")),
        Diagnosis("Underfill", 60, listOf("Недостаточное количество металла", "Высокая скорость", "Низкий ток"), listOf("Увеличить подачу проволоки", "Замедлить", "Увеличить ток")),
        Diagnosis("Overlap", 55, listOf("Слишком низкая скорость", "Высокий ток", "Неправильная техника"), listOf("Увеличить скорость", "Скорректировать параметры")),
        Diagnosis("KUKA 106", 70, listOf("Ошибка оси / перегрузка"), listOf("Проверить нагрузку, скорость, механику оси")),
        Diagnosis("KUKA 320", 68, listOf("Ошибка программы / KRL"), listOf("Проверить синтаксис KRL, переменные"))
    )

    fun diagnose(symptoms: String): List<Diagnosis> {
        val q = symptoms.lowercase().trim()
        if (q.isBlank()) return emptyList()
        return defectDb.filter { d ->
            d.defect.lowercase().contains(q) ||
            d.causes.any { it.lowercase().contains(q) } ||
            q.split(" ").any { word -> d.defect.lowercase().contains(word) || d.causes.any { it.lowercase().contains(word) } }
        }.sortedByDescending { it.probability }
    }

    // ── Search & Learning ─────────────────────────────────────────────
    fun fuzzyMatch(query: String, text: String): Boolean {
        if (query.isBlank()) return true
        val q = query.lowercase().trim()
        val t = text.lowercase()
        return t.contains(q) || q.split("\\s+".toRegex()).all { word -> t.contains(word) }
    }

    fun dueReviews(completed: Set<String>, lastReviewed: Map<String, Long>, ease: Map<String, Double>): Set<String> {
        val now = System.currentTimeMillis()
        return completed.filter { id ->
            val last = lastReviewed[id] ?: 0L
            val ef = ease[id] ?: 2.5
            val days = ChronoUnit.DAYS.between(
                java.time.Instant.ofEpochMilli(last).atZone(ZoneId.systemDefault()).toLocalDate(),
                LocalDate.now()
            )
            days >= (ef * 1.8).toLong().coerceAtLeast(1)
        }.toSet()
    }

    fun smartRecommendations(completed: Set<String>, weak: Set<String>, due: Set<String>): List<String> {
        val recs = mutableListOf<String>()
        if (due.isNotEmpty()) recs.add("Повторите процедуры со сроком: ${due.size} шт. (spaced repetition)")
        if (weak.isNotEmpty()) recs.add("Усильте слабые темы: ${weak.take(3).joinToString(", ")}")
        val progress = completed.size
        when {
            progress < 5 -> recs.add("Начните с основ пульта KCP, режимов и безопасности")
            progress < 12 -> recs.add("Переходите к калибровке, mastering и базовой сварке")
            progress < 20 -> recs.add("Практикуйте multipass, диагностику и сложные позиции")
            else -> recs.add("Глубокая практика: оптимизация параметров и диагностика сложных дефектов")
        }
        return recs
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Всегда проверяйте mastering перед началом смены — код 310 частая причина простоев",
            "Контролируйте stickout 10-15 мм для MIG — влияет на напряжение и стабильность",
            "Преднагрев критичен для сталей с CE > 0.4 и толщиной > 8 мм",
            "В режиме T1 скорость ограничена для безопасности оператора",
            "Pulsed MIG идеален для алюминия и тонкого металла — меньше прожогов",
            "Документируйте параметры в WPS и проводите тестовые швы",
            "Между проходами очищайте шлак полностью для многопроходных швов",
            "Для вертикальных швов (PF/PG) снижайте скорость и контролируйте ванну",
            "Проверяйте расход газа регулярно — поры часто из-за недостаточной защиты",
            "E-STOP требует ручного сброса — никогда не игнорируйте safety circuit"
        )
        return tips[LocalDate.now().dayOfYear % tips.size]
    }

    fun nextAction(completed: Set<String>, lastOpened: String?): String? {
        val order = listOf("kcp-overview", "mode-switch", "safety-estop", "mastering", "tool-calib", "weld-prep-pendant", "weld-line", "weld-circle")
        return order.firstOrNull { it !in completed } ?: lastOpened
    }

    fun related(procedureId: String): List<String> {
        val map = mapOf(
            "kcp-overview" to listOf("mode-switch", "hmi-keys", "statusbar"),
            "mastering" to listOf("tool-calib", "base-calib", "load-data"),
            "weld-line" to listOf("weld-circle", "weld-arc", "weld-weave"),
            "safety-estop" to listOf("mode-switch", "power-on"),
            "tool-calib" to listOf("base-calib", "mastering")
        )
        return map[procedureId] ?: emptyList()
    }

    // ── SM-2 ────────────────────────────────────────────────────
    fun updateSm2(currentEase: Double, quality: Int): Pair<Double, Int> {
        val newEase = when {
            quality >= 5 -> (currentEase + 0.15).coerceAtMost(3.0)
            quality == 4 -> (currentEase + 0.1).coerceAtMost(2.8)
            quality == 3 -> currentEase
            quality == 2 -> (currentEase - 0.15).coerceAtLeast(1.3)
            else -> (currentEase - 0.3).coerceAtLeast(1.3)
        }
        val interval = when {
            quality >= 4 -> (currentEase * 2.2).toInt().coerceAtLeast(1)
            quality == 3 -> (currentEase * 1.5).toInt().coerceAtLeast(1)
            else -> 1
        }
        return newEase to interval
    }

    // ── Quiz ──────────────────────────────────────────────────────
    private val quizBank = listOf(
        QuizQuestion("Что означает режим T1?", listOf("Полная скорость", "Ограниченная скорость для обучения", "Автоматический", "Внешний"), 1, "mode-switch"),
        QuizQuestion("Код 310 обычно связан с:", listOf("Safety", "Mastering", "Перегрузка оси", "Газ"), 1, "mastering"),
        QuizQuestion("Для алюминия предпочтителен процесс:", listOf("MMA", "MIG pulsed", "FCAW", "SAW"), 1, "weld-prep-pendant"),
        QuizQuestion("E-STOP должен:", listOf("Сбрасываться автоматически", "Требовать ручного сброса", "Игнорироваться", "Только звуковой"), 1, "safety-estop"),
        QuizQuestion("Mastering нужен для:", listOf("Калибровки осей", "Смены газа", "Очистки", "Смены программы"), 0, "mastering"),
        QuizQuestion("Heat input увеличивается при:", listOf("Высокой скорости", "Низком токе", "Высоком токе и низкой скорости", "Холодном газе"), 2, "weld-line"),
        QuizQuestion("Для углового шва угол обычно:", listOf("90°", "45°", "15°", "0°"), 1, "weld-line"),
        QuizQuestion("Поры чаще от:", listOf("Высокого тока", "Влага/загрязнение", "Медленной скорости", "Правильного газа"), 1, "weld-checklist"),
        QuizQuestion("Код 100 связан с:", listOf("Mastering", "Safety circuit", "KRL ошибкой", "Осью"), 1, "safety-estop"),
        QuizQuestion("Для тонкого алюминия лучше:", listOf("Высокий ток непрерывный", "Pulsed MIG", "MMA", "Высокая скорость без контроля"), 1, "weld-prep-pendant"),
        QuizQuestion("Interpass температура важна для:", listOf("Алюминия", "Высокопрочных сталей", "Меди", "Всегда игнорируется"), 1, "weld-line"),
        QuizQuestion("Stickout для MIG обычно:", listOf("5 мм", "10-15 мм", "25 мм", "50 мм"), 1, "weld-prep-pendant")
    )

    fun generateQuizQuestions(completed: Set<String>, count: Int, weak: Set<String>): List<QuizQuestion> {
        val relevant = quizBank.filter { it.procedureId in completed || completed.isEmpty() }
        val prioritized = if (weak.isNotEmpty()) {
            relevant.filter { weak.any { w -> it.question.lowercase().contains(w.lowercase()) || it.procedureId.contains(w.lowercase()) } } + relevant
        } else relevant
        return prioritized.distinct().shuffled().take(count.coerceAtLeast(3).coerceAtMost(10))
    }

    fun adaptiveQuizCount(completed: Set<String>, weak: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = 4 + completed.size / 4
        val adjust = if (lastTotal > 0 && lastScore * 100 / lastTotal < 65) 2 else 0
        return (base + adjust + weak.size).coerceIn(4, 12)
    }

    fun generateCertificateText(completed: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) score * 100 / total else 0
        return "Учебный сертификат: пройдено ${completed.size} процедур, стрик $streak дней, результат квиза $pct%. Продолжайте практику и повторяйте слабые темы!"
    }
}
