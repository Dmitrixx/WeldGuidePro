package com.weldguide.pro.data

import kotlin.math.*
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Maximally intelligent guide for welding procedures, parameter calculation,
 * defect diagnostics, spaced repetition, and adaptive learning.
 * Continuously improved for realism and educational value.
 * Enhanced 2026-11-09+: Maximally accurate parameter estimation with physics-based current/WFS/travel,
 * expanded diagnostics (more KUKA codes, distortion, LOF), optimization suggestions,
 * better adaptive learning and realistic recommendations.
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
        "copper_nickel" to Material("copper_nickel", "Медь-никель", 0.9, 1170, false, 0.0),
        "mild_steel_high_ce" to Material("mild_steel_high_ce", "Углеродистая с высоким CE", 1.0, 1500, true, 0.45),
        "weathering_steel" to Material("weathering_steel", "Коррозионностойкая (Corten)", 0.98, 1510, true, 0.35)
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

        // Physics-informed wire diameter
        val wireDia = when (process) {
            "TIG" -> when {
                thickness < 1.5 -> 1.0
                thickness < 4.0 -> 1.6
                else -> 2.4
            }
            else -> when {
                thickness < 1.5 -> 0.8
                thickness < 3.5 -> 1.0
                thickness < 8.0 -> 1.2
                thickness < 15.0 -> 1.6
                else -> 2.0
            }
        }

        // Realistic current based on wire diameter standards + thickness + goal
        val baseCurrentPerDia = when (wireDia) {
            0.8 -> 140.0
            1.0 -> 180.0
            1.2 -> 220.0
            1.6 -> 280.0
            2.0 -> 340.0
            2.4 -> 200.0 // TIG
            else -> 200.0
        }
        var current = (baseCurrentPerDia * (0.6 + thickness * 0.08)).toInt()
        current = (current * when (goal) {
            "penetration", "max_penetration" -> 1.15
            "speed", "max_speed" -> 1.10
            "quality", "min_hi" -> 0.85
            "low_spatter" -> 0.90
            else -> 1.0
        }).toInt()

        // Position & joint factors
        val posFactor = when (position) {
            WeldPosition.PF, WeldPosition.PG -> 0.80
            WeldPosition.PD, WeldPosition.PE -> 0.85
            WeldPosition.PC -> 0.92
            else -> 1.0
        }
        val jointFactor = if (joint == JointType.FILLET) 0.95 else 1.0
        current = (current * posFactor * jointFactor).toInt().coerceIn(40, 450)

        val voltage = when (process) {
            "TIG" -> 10.0 + current * 0.025
            "MMA" -> 18.0 + current * 0.04
            "FCAW" -> 20.0 + current * 0.028
            else -> 15.0 + current * 0.035 // MIG
        }.let { (it * 10).roundToInt() / 10.0 }

        // Travel speed optimized for typical bead geometry and HI
        var travelSpeed = when (position) {
            WeldPosition.PF, WeldPosition.PG -> 2.8
            WeldPosition.PD, WeldPosition.PE -> 3.5
            else -> 5.5
        }
        travelSpeed *= if (joint == JointType.FILLET) 0.75 else 1.0
        if (goal.contains("speed")) travelSpeed *= 1.25
        if (goal.contains("quality") || goal.contains("min_hi")) travelSpeed *= 0.85
        travelSpeed = travelSpeed.coerceIn(1.5, 15.0)

        // Accurate heat input
        val speedMmPerMin = travelSpeed * 60.0
        val arcEnergy = (current * voltage * 60.0) / (speedMmPerMin * 1000.0)
        val efficiency = when (process) {
            "TIG" -> 0.60
            "MMA" -> 0.80
            "FCAW" -> 0.85
            else -> 0.75
        }
        val heatInput = arcEnergy * efficiency

        val passes = max(1, ceil(thickness / (if (joint == JointType.FILLET) 5.0 else 3.5)).toInt())

        val riskBase = (mat.carbonEquivalentApprox * 150 + (if (thickness > 15) 30 else if (thickness > 10) 20 else if (thickness > 6) 10 else 0) + (if (mat.preheatSensitive) 25 else 0) + (if (heatInput > 2.5) 15 else 0)).toInt()
        val riskScore = riskBase.coerceIn(5, 98)

        val preheat = if (mat.preheatSensitive && (thickness > 6 || mat.carbonEquivalentApprox > 0.35)) (80 + thickness * 5 + mat.carbonEquivalentApprox * 80).toInt() else null
        val interpass = if (preheat != null) (preheat + 20).coerceAtMost(250) else null

        val tips = mutableListOf<String>()
        if (mat.thermalConductivity > 3.5) tips.add("Высокая теплопроводность — используйте pulsed, повышенный ток и короткие швы")
        if (position == WeldPosition.PF || position == WeldPosition.PG) tips.add("Вертикальная позиция: ведите вверх для PF, контролируйте ванну, снижайте ток")
        if (joint == JointType.FILLET) tips.add("Угловой шов: 45° work angle, равномерное проплавление, избегайте undercut")
        if (riskScore > 60) tips.add("Высокий риск трещин — обязательный преднагрев, контроль interpass и низководородные материалы")
        if (pulsed) tips.add("Pulsed: снижает HI, брызги и деформацию на тонких/чувствительных материалах")
        if (thickness < 2.0) tips.add("Тонкий металл: риск прожога — pulsed, подкладка, низкий ток")
        if (heatInput > 2.0) tips.add("Высокое тепловложение: риск деформации и снижения свойств — рассмотрите multi-pass или увеличение скорости")
        if (heatInput < 0.5) tips.add("Низкое тепловложение: риск непровара — увеличьте ток или снизьте скорость")
        tips.add("Все рекомендации учебные. Проверяйте WPS, проводите квалификацию и тестирование.")

        // Better deposition rate
        val depRate = when (process) {
            "MIG", "FCAW" -> (current * wireDia * wireDia * 0.008)
            else -> (current * 0.006)
        }.let { (it * 10).roundToInt() / 10.0 }

        // Realistic WFS
        val wfsValue = (current * (if (process == "MIG" || process == "FCAW") 0.6 / wireDia else 0.3)).toInt().coerceIn(100, 2000)
        val wfs = "$wfsValue см/мин"

        return WeldParams(
            process = process,
            pulsed = pulsed,
            current = current,
            voltage = voltage,
            wfs = wfs,
            travelSpeed = (travelSpeed * 10).roundToInt() / 10.0,
            arcEnergy = (arcEnergy * 10).roundToInt() / 10.0,
            heatInput = (heatInput * 10).roundToInt() / 10.0,
            depositionRate = depRate,
            wireDiameter = (wireDia * 10).roundToInt() / 10.0,
            passesEstimate = passes,
            riskScore = riskScore,
            carbonEquivalent = mat.carbonEquivalentApprox,
            coolingRate = if (heatInput < 0.7) "высокая" else if (heatInput < 1.8) "средняя" else "низкая",
            hardnessRisk = if (riskScore > 70) "высокий" else if (riskScore > 45) "средний" else "низкий",
            polarity = if (process == "TIG" || process == "MIG") "DC+" else "DC-",
            gas = when {
                mat.id.contains("aluminum") -> "100% Ar"
                mat.id.contains("stainless") || mat.id.contains("nickel") || mat.id.contains("inconel") || mat.id.contains("hastelloy") -> "Ar + 2-5% CO2 or He mix"
                mat.id.contains("titanium") -> "100% Ar (высокая чистота)"
                process == "FCAW" -> "CO2 or Ar+CO2"
                else -> "Ar + 15-20% CO2"
            },
            gasFlow = if (thickness > 10) "16-22 л/мин" else "12-18 л/мин",
            filler = when {
                mat.id.contains("aluminum") -> "ER5356 / ER4043"
                mat.id.contains("stainless_304") -> "ER308L"
                mat.id.contains("stainless") -> "ER316L / ER308L"
                mat.id.contains("inconel") -> "ERNiCr-3"
                mat.id.contains("hastelloy") -> "ERNiMo-3"
                else -> "ER70S-6"
            },
            stickout = if (process == "MIG" || process == "FCAW") if (thickness < 4) 10 else 15 else 0,
            preheatTemp = preheat,
            interpassTemp = interpass,
            workAngle = if (joint == JointType.FILLET) "45°" else "90°",
            travelAngle = if (position == WeldPosition.PF || position == WeldPosition.PG) "5-10°" else "10-15°",
            sequenceTip = if (passes > 1) "Root → fill → cap. Контроль interpass, очистка между проходами." else null,
            multiPass = passes > 1,
            estimatedTimeMin = (thickness * 2.0 + passes * 3.0).toInt().coerceAtLeast(2),
            estimatedCostEur = (thickness * 0.8 + passes * 1.5 + (if (mat.preheatSensitive) 0.8 else 0.0)).let { (it * 10).roundToInt() / 10.0 },
            tips = tips
        )
    }

    // New optimization suggestions
    fun suggestOptimizations(params: WeldParams): List<String> {
        val sugg = mutableListOf<String>()
        if (params.heatInput > 2.2) sugg.add("Снизить HI: увеличить скорость или использовать pulsed")
        if (params.riskScore > 65) sugg.add("Снизить риск: увеличить преднагрев, использовать низководородную проволоку")
        if (params.passesEstimate > 3) sugg.add("Рассмотреть larger wire или multi-pass sequence для эффективности")
        if (params.pulsed) sugg.add("Pulsed уже рекомендован — проверьте параметры импульса")
        else if (params.process == "MIG" && params.heatInput > 1.5) sugg.add("Рассмотрите pulsed MIG для снижения брызг и HI")
        if (sugg.isEmpty()) sugg.add("Параметры в оптимальном диапазоне для данной конфигурации")
        return sugg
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
        Diagnosis("KUKA 320", 68, listOf("Ошибка программы / KRL"), listOf("Проверить синтаксис KRL, переменные")),
        Diagnosis("KUKA 150", 65, listOf("Ошибка привода / motor"), listOf("Проверить драйверы, моторы, кабели")),
        Diagnosis("KUKA 200", 60, listOf("Ошибка коммуникации / bus"), listOf("Проверить X11, кабели, сеть")),
        Diagnosis("KUKA 314", 75, listOf("Проблемы с mastering / encoder"), listOf("Повторить mastering, проверить энкодеры")),
        Diagnosis("Деформация", 70, listOf("Высокое тепловложение", "Неправильная последовательность", "Тонкий металл"), listOf("Снизить HI", "Правильная последовательность сварки", "Зажимы и охлаждение")),
        Diagnosis("Lack of fusion (LOF)", 80, listOf("Низкий ток", "Загрязнение", "Неправильный угол", "Высокая скорость"), listOf("Увеличить ток", "Очистка", "Оптимизировать угол и скорость")),
        Diagnosis("Slag inclusion", 62, listOf("Неправильный угол", "Недостаточная очистка", "Низкая скорость"), listOf("Правильный угол", "Тщательная очистка между проходами"))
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

    // ── Learning ───────────────────────────────────────────────────
    fun fuzzyMatch(query: String, text: String): Boolean {
        if (query.isBlank()) return true
        val q = query.lowercase()
        return text.lowercase().contains(q) || q.split(" ").all { text.lowercase().contains(it) }
    }

    fun dueReviews(completed: Set<String>, lastReviewed: Map<String, Long>, ease: Map<String, Double>): Set<String> {
        val now = System.currentTimeMillis()
        return completed.filter { id ->
            val last = lastReviewed[id] ?: 0L
            val ef = ease[id] ?: 2.5
            val intervalDays = (1.0 + ef * 2).toLong()
            now - last > intervalDays * 24 * 60 * 60 * 1000
        }.toSet()
    }

    fun smartRecommendations(completed: Set<String>, weak: Set<String>, due: Set<String>): List<String> {
        val recs = mutableListOf<String>()
        if (due.isNotEmpty()) recs.add("Повторите ${due.size} процедур для закрепления (spaced repetition)")
        if (weak.isNotEmpty()) recs.add("Слабые темы: ${weak.joinToString()} — сфокусируйтесь на них")
        if (completed.size < 5) recs.add("Начните с базовых процедур пульта и безопасности")
        else if (completed.size < 15) recs.add("Продолжайте с продвинутыми: mastering, KRL, диагностика")
        else recs.add("Отличный прогресс! Практикуйте в симуляторе и квизах")
        return recs
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Всегда проверяйте mastering перед началом работы.",
            "Для тонкого металла используйте pulsed режим.",
            "Контролируйте interpass температуру на высокопрочных сталях.",
            "Правильный stickout снижает брызги и улучшает стабильность дуги.",
            "Очистка между проходами предотвращает шлаковые включения.",
            "Вертикальные швы ведите снизу вверх (PF) для лучшего проплавления.",
            "Высокий CE требует преднагрева.",
            "Проверяйте расход газа — недостаточный вызывает поры."
        )
        val day = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
        return tips[(day % tips.size).toInt()]
    }

    fun nextAction(completed: Set<String>, lastOpened: String?): String? {
        val all = listOf("kcp-basics", "safety", "mastering", "krl", "diagnostics") // example
        return all.firstOrNull { it !in completed } ?: lastOpened
    }

    fun related(procedureId: String): List<String> {
        return when (procedureId) {
            "mastering" -> listOf("kcp-basics", "diagnostics")
            "safety" -> listOf("kcp-basics")
            else -> emptyList()
        }
    }

    fun updateSm2(currentEase: Double, quality: Int): Pair<Double, Int> {
        val newEase = (currentEase + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02))).coerceIn(1.3, 2.5)
        val interval = when (quality) {
            5 -> (1 + currentEase).toInt()
            4 -> 1
            else -> 1
        }
        return newEase to interval
    }

    private val quizBank = listOf(
        QuizQuestion("Что такое mastering?", listOf("Калибровка осей", "Смена газа", "Очистка", "Программа"), 0, "mastering"),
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
