package com.weldguide.pro.data

import kotlin.math.*
import java.time.LocalDate
import java.time.ZoneId

/**
 * Maximally intelligent guide for welding procedures, parameter calculation,
 * defect diagnostics, spaced repetition, and adaptive learning.
 * Continuously improved for realism and educational value.
 * Enhanced 2026-11-08+: more materials (Hastelloy, Monel, Al alloys, super duplex),
 * joint-aware calculator (jointFactor), expanded diagnostics (wire stick, arc blow, underfill...),
 * smarter recommendations. Physics-inspired models with thermal conductivity.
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
        "aluminum_6xxx" to Material("aluminum_6xxx", "Алюминий 6xxx (Mg-Si)", 3.9, 650, false, 0.0)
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
        val multiPass: Boolean = false,
        val tips: List<String> = emptyList(),
        val carbonEquivalent: Double = 0.0,
        val estimatedTimeMin: Double = 0.0,
        val estimatedCostEur: Double = 0.0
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

    // ── Search ─────────────────────────────────────────────────────────
    fun fuzzyMatch(query: String, text: String): Boolean {
        if (query.isBlank()) return true
        val q = query.lowercase().trim()
        val t = text.lowercase()
        return t.contains(q) || q.split(" ").all { t.contains(it) }
    }

    // ── Spaced repetition (improved SM-2 style) ───────────────────────────────
    fun updateSm2(ease: Double, quality: Int): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        val newEase = max(1.3, ease + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)))
        val interval = when {
            q < 3 -> 1
            q == 3 -> max(1, (ease * 1.2).toInt())
            else -> max(1, (ease * newEase.pow(max(0.0, q - 2.0))).toInt())
        }
        return newEase to interval
    }

    fun dueReviews(completed: Set<String>, lastReviewed: Map<String, Long>, ease: Map<String, Double>): List<String> {
        val today = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
        return completed.filter { id ->
            val last = lastReviewed[id] ?: 0L
            val ef = ease[id] ?: 2.5
            val days = max(1, (ef * 1.4).toInt())
            today - last >= days
        }.sortedBy { lastReviewed[it] ?: 0L }
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Перед сваркой всегда проверяйте чистоту кромок — оксиды и масло вызывают поры.",
            "Stickout 10–15 мм для MIG снижает разбрызгивание и стабилизирует дугу.",
            "Для нержавейки используйте низкий heat input и контролируйте interpass <150°C.",
            "В позиции PF (вертикаль вверх) снижайте ток на 10–15% относительно PA.",
            "Проверьте полярность: для FCAW self-shielded обычно DCEN.",
            "E-STOP на KCP должен быть всегда доступен и протестирован.",
            "Для алюминия обязательна импульсная сварка (pulsed) или AC TIG.",
            "После сварки проверяйте визуально и при необходимости делайте NDT.",
            "Для оцинкованной стали увеличьте stickout и используйте высокий ток для испарения цинка.",
            "Высокопрочные стали требуют контроля heat input и возможного подогрева по CE.",
            "Проверяйте enabling switch перед каждым JOG — это критично для безопасности.",
            "Для multi-pass контролируйте interpass температуру и очищайте шлак между проходами.",
            "Всегда ACK сообщения на KCP перед продолжением работы.",
            "Для TIG алюминия используйте AC и чистый аргон, предварительно очистите поверхность.",
            "Контролируйте enabling device (deadman) — без него приводы не включаются.",
            "Inconel и никелевые сплавы требуют низкой погонной энергии и чистой среды.",
            "Инструментальные стали склонны к трещинам — используйте подогрев и контролируйте CE.",
            "Высокая теплопроводность (Al, Cu) требует более высокой скорости и pulsed режимов.",
            "Перед AUT всегда тестируйте программу в T1 с включённым enabling.",
            "Hastelloy и Monel: низкий HI, специальная присадка, избегайте загрязнений."
        )
        return tips[(System.currentTimeMillis() / 86400000).toInt() % tips.size]
    }

    fun nextAction(completed: Set<String>, lastOpened: String?): String? {
        val allIds = allProcedures.map { it.id }
        val incomplete = allIds.filter { it !in completed }
        return incomplete.firstOrNull() ?: lastOpened
    }

    fun smartRecommendations(completed: Set<String>, weak: Set<String>, due: List<String>): List<String> {
        val recs = mutableListOf<String>()
        if (due.isNotEmpty()) recs += "Приоритет: повторить ${due.size} процедур по SM-2 (адаптивное повторение)"
        if (weak.isNotEmpty()) recs += "Укрепить слабые темы: ${weak.joinToString()} — сфокусируйтесь на квизах по ним"
        val incomplete = allProcedures.filter { it.id !in completed }
        if (incomplete.isNotEmpty()) {
            val next = incomplete.first()
            recs += "Следующая рекомендуемая: ${next.title} (${next.category})"
        }
        if (completed.size < 5) recs += "Начните с обзора пульта KCP и базовых режимов T1/T2"
        if (completed.size > 10) recs += "Отлично! Переходите к симулятору и практике KRL"
        if (completed.size > 15) recs += "Продвинутый уровень: диагностика, сложные материалы (Inconel, Hastelloy, tool steel) и симулятор KRL"
        return recs
    }

    // ── Welding parameter calculator (enhanced) ─────────────────────────────────────────────
    fun calculate(
        materialId: String,
        thickness: Double,
        processOverride: String?,
        goal: String,
        joint: JointType,
        position: WeldPosition
    ): WeldParams {
        val mat = materials[materialId] ?: materials["mild_steel"]!!
        val t = thickness.coerceIn(0.5, 50.0)
        val ce = mat.carbonEquivalentApprox
        val tc = mat.thermalConductivity

        val process = processOverride ?: when {
            mat.id == "aluminum" || mat.id == "magnesium" || mat.id.startsWith("aluminum_") -> "TIG"
            mat.id == "stainless" && t < 3 -> "TIG"
            mat.id == "titanium" || mat.id == "nickel" || mat.id == "inconel" || mat.id == "hastelloy" || mat.id == "monel" -> "TIG"
            t < 1.5 -> "TIG"
            goal == "low_spatter" || goal == "pulsed" -> "MIG"
            else -> "MIG"
        }
        val pulsed = goal == "pulsed" || (process == "TIG" && (mat.id == "aluminum" || mat.id == "magnesium" || mat.id.startsWith("aluminum_"))) || (process == "MIG" && goal == "pulsed") || tc > 3.0

        val baseCurrent = when (process) {
            "TIG" -> (40 + t * 35).toInt()
            "MMA" -> (50 + t * 40).toInt()
            "FCAW" -> (80 + t * 45).toInt()
            else -> (70 + t * 50).toInt() // MIG
        }
        val posFactor = when (position) {
            WeldPosition.PF, WeldPosition.PG -> 0.85
            WeldPosition.PE -> 0.8
            WeldPosition.PC, WeldPosition.PD -> 0.9
            else -> 1.0
        }
        val jointFactor = when (joint) {
            JointType.FILLET -> 1.05
            JointType.LAP -> 0.95
            JointType.EDGE -> 0.9
            else -> 1.0
        }
        val goalFactor = when (goal) {
            "max_speed" -> 1.1
            "min_hi" -> 0.85
            "penetration" -> 1.15
            else -> 1.0
        }
        // Adjust for thermal conductivity: high TC materials need slightly higher current/speed
        val tcFactor = when {
            tc > 3.0 -> 1.08
            tc < 0.5 -> 0.92
            else -> 1.0
        }
        val current = (baseCurrent * posFactor * goalFactor * tcFactor * jointFactor).toInt().coerceIn(40, 450)

        val voltage = when (process) {
            "TIG" -> 10.0 + t * 0.4
            "MMA" -> 18.0 + t * 0.6
            else -> 16.0 + t * 0.8
        }

        val wfs = when (process) {
            "MIG", "FCAW" -> "${(3.0 + t * 1.2).roundToInt()}–${(5.0 + t * 1.8).roundToInt()} м/мин"
            else -> "—"
        }

        val travel = (4.0 + 8.0 / sqrt(t) * (if (tc > 2.5) 1.15 else 1.0)).coerceIn(2.0, 15.0)
        val efficiency = when (process) { "TIG" -> 0.6; "MMA" -> 0.75; else -> 0.85 }
        val arcEnergy = (current * voltage) / (travel * 1000) // kJ/mm
        val heatInput = arcEnergy * efficiency

        val wireDia = when {
            t < 2 -> 0.8
            t < 6 -> 1.0
            t < 12 -> 1.2
            else -> 1.6
        }

        val passes = max(1, (t / 4.0).roundToInt())
        val multiPass = passes > 1 || t > 8

        var risk = when {
            mat.preheatSensitive && t > 12 -> 70
            position == WeldPosition.PE || position == WeldPosition.PF -> 55
            heatInput > 1.5 -> 60
            ce > 0.4 && t > 10 -> 65
            else -> 30
        }
        if (mat.id == "galvanized" || mat.id == "zinc_coated") risk += 12
        if (mat.id == "high_strength" || mat.id == "hsla" || mat.id == "tool_steel") risk += 15
        if (mat.id == "cast_iron") risk += 20
        if (mat.id == "inconel" || mat.id == "nickel" || mat.id == "hastelloy" || mat.id == "monel") risk += 10
        if (tc > 4.0) risk += 5 // high heat sink

        val preheat = when {
            mat.id == "cast_iron" && t > 6 -> 200 + (t * 5).toInt()
            mat.preheatSensitive && t > 10 && ce > 0.3 -> 80 + (ce * 200).toInt() + (t * 3).toInt()
            mat.id == "high_strength" && t > 8 -> 100 + (t * 4).toInt()
            mat.id == "hsla" && t > 10 -> 80 + (t * 2).toInt()
            mat.id == "tool_steel" && t > 6 -> 150 + (t * 4).toInt()
            mat.id == "inconel" && t > 12 -> 100
            mat.id == "hastelloy" && t > 10 -> 80
            else -> null
        }
        val interpass = when {
            mat.id == "stainless" || mat.id == "duplex" || mat.id == "super_duplex" -> 150
            mat.id == "high_strength" || mat.id == "hsla" || mat.id == "tool_steel" -> 200
            mat.id == "nickel" || mat.id == "inconel" || mat.id == "hastelloy" || mat.id == "monel" -> 100
            else -> null
        }

        val tips = mutableListOf<String>()
        if (mat.id == "aluminum" || mat.id == "magnesium" || mat.id.startsWith("aluminum_")) tips += "Используйте чистую поверхность и аргон 99.99%. Обязательно pulsed или AC."
        if (position == WeldPosition.PF) tips += "Техника «ёлочка» или плетение. Снизьте ток."
        if (multiPass) tips += "Контролируйте interpass температуру. Очищайте между проходами."
        if (goal == "min_hi") tips += "Снизьте ток и увеличьте скорость. Контролируйте проплавление."
        if (mat.id == "galvanized" || mat.id == "zinc_coated") tips += "Увеличьте stickout, хорошая вентиляция. Возможны поры от цинка."
        if (mat.id == "high_strength" || mat.id == "hsla" || mat.id == "tool_steel") tips += "Контролируйте HI и подогрев. Избегайте высокой твёрдости HAZ."
        if (ce > 0.4) tips += "Высокий CE — риск трещин. Рассмотрите подогрев."
        if (mat.id == "titanium" || mat.id == "nickel" || mat.id == "inconel" || mat.id == "hastelloy" || mat.id == "monel") tips += "Требуется защита инертным газом и чистота. Избегайте загрязнения."
        if (tc > 3.0) tips += "Высокая теплопроводность: используйте pulsed и повышенную скорость для контроля ванны."
        if (mat.id == "bronze") tips += "Бронза: низкая температура плавления, избегайте перегрева."
        if (mat.id == "hastelloy" || mat.id == "monel") tips += "Никелевые сплавы: низкий HI, чистая среда, специальная присадка."
        if (mat.id == "super_duplex") tips += "Super duplex: контролируйте interpass и HI для сохранения фазового баланса."
        if (mat.id.startsWith("aluminum_")) tips += "Для Al-сплавов: чистка, pulsed/AC, правильный filler (4043/5356)."

        // Rough time and cost estimate (educational)
        val lengthMm = 100.0 // assume 100mm weld for estimate
        val timeMin = (lengthMm / (travel * 60.0) * passes).coerceAtLeast(0.5)
        val cost = (current * 0.001 * timeMin * 0.15).round(2)

        return WeldParams(
            process = process,
            pulsed = pulsed,
            current = current,
            voltage = voltage.round(1),
            wfs = wfs,
            travelSpeed = travel.round(1),
            arcEnergy = arcEnergy.round(2),
            heatInput = heatInput.round(2),
            depositionRate = (current * 0.008).round(1),
            wireDiameter = wireDia,
            passesEstimate = passes,
            riskScore = risk.coerceIn(0, 100),
            coolingRate = if (heatInput < 0.8 || tc > 2.5) "высокая" else if (heatInput > 1.5) "низкая" else "средняя",
            hardnessRisk = if ((mat.id == "mild_steel" || mat.id == "high_strength" || mat.id == "hsla" || mat.id == "tool_steel") && heatInput > 1.2) "средний" else "низкий",
            polarity = if (process == "FCAW") "DCEN" else "DCEP",
            gas = when (mat.id) {
                "stainless", "duplex", "super_duplex" -> "Ar+2%O2"
                "aluminum", "magnesium", "aluminum_5xxx", "aluminum_6xxx" -> "Ar 100%"
                "titanium", "nickel", "inconel", "hastelloy", "monel" -> "Ar 100%"
                else -> "Ar+18%CO2"
            },
            gasFlow = "12–18 л/мин",
            filler = when (mat.id) {
                "stainless" -> "ER308L / 309L"
                "duplex", "super_duplex" -> "ER2209"
                "aluminum", "aluminum_5xxx", "aluminum_6xxx" -> "ER4043 / 5356"
                "high_strength", "hsla" -> "ER70S-6 или специальный"
                "nickel", "inconel", "hastelloy", "monel" -> "Ni-based filler (ERNiCrMo-3 и др.)"
                "tool_steel" -> "Специальный matching filler"
                "bronze" -> "Bronze filler or matching"
                else -> "ER70S-6"
            },
            stickout = if (process == "MIG") 12 else 8,
            preheatTemp = preheat,
            interpassTemp = interpass,
            workAngle = if (joint == JointType.FILLET) "45°" else "90°",
            travelAngle = if (position == WeldPosition.PF) "10–15° вверх" else "5–10°",
            sequenceTip = if (multiPass) "Корневой → заполнение → облицовка" else null,
            multiPass = multiPass,
            tips = tips,
            carbonEquivalent = ce,
            estimatedTimeMin = timeMin.round(1),
            estimatedCostEur = cost
        )
    }

    // ── Diagnostics (expanded with more KUKA codes and defects) ───────────────────────────────────
    fun diagnose(symptoms: String): List<Diagnosis> {
        val s = symptoms.lowercase()
        val results = mutableListOf<Diagnosis>()

        if (s.contains("поры") || s.contains("porosity")) {
            results += Diagnosis("Поры / Porosity", 85, listOf("Загрязнение кромок", "Влажный газ", "Высокий stickout", "Оксиды"), listOf("Очистить кромки", "Проверить газ", "Снизить stickout", "Использовать чистый аргон"))
        }
        if (s.contains("подрез") || s.contains("undercut")) {
            results += Diagnosis("Подрез", 80, listOf("Высокая скорость", "Неправильный угол", "Высокий ток"), listOf("Снизить скорость", "Корректировать угол", "Снизить ток"))
        }
        if (s.contains("брызги") || s.contains("spatter")) {
            results += Diagnosis("Разбрызгивание", 75, listOf("Высокое напряжение", "Короткий stickout", "Неправильная полярность"), listOf("Снизить U", "Увеличить stickout", "Проверить полярность"))
        }
        if (s.contains("непровар") || s.contains("lack of fusion") || s.contains("lof")) {
            results += Diagnosis("Непровар", 90, listOf("Низкий ток", "Зазор", "Неправильный угол"), listOf("Увеличить ток", "Проверить разделку", "Корректировать угол"))
        }
        if (s.contains("трещин") || s.contains("crack") || s.contains("hot crack") || s.contains("cold crack")) {
            results += Diagnosis("Трещины", 88, listOf("Высокий CE", "Быстрое охлаждение", "Водород", "Высокий HI"), listOf("Подогрев", "Контроль HI", "Низководородные материалы", "Медленное охлаждение"))
        }
        if (s.contains("деформац") || s.contains("distortion") || s.contains("warping")) {
            results += Diagnosis("Деформация", 70, listOf("Высокий HI", "Неправильная последовательность", "Тонкий металл"), listOf("Снизить HI", "Прихватки и sequence", "Закрепление"))
        }
        if (s.contains("шлак") || s.contains("slag") || s.contains("inclusion")) {
            results += Diagnosis("Шлаковые включения", 78, listOf("Плохая очистка", "Неправильный угол", "Высокая скорость"), listOf("Очищать между проходами", "Корректировать технику"))
        }
        if (s.contains("прожог") || s.contains("burn") || s.contains("burn-through")) {
            results += Diagnosis("Прожог", 82, listOf("Высокий ток", "Низкая скорость", "Тонкий металл"), listOf("Снизить ток", "Увеличить скорость", "Backing"))
        }
        if (s.contains("310") || s.contains("drives")) {
            results += Diagnosis("KUKA 310 Drives", 75, listOf("Проблема приводов", "Enabling", "Перегрев"), listOf("Проверить enabling", "Перезапуск приводов", "Проверить температуру"))
        }
        if (s.contains("106")) {
            results += Diagnosis("KUKA 106", 65, listOf("Сообщение системы"), listOf("ACK и проверить статус"))
        }
        if (s.contains("100")) {
            results += Diagnosis("KUKA 100", 60, listOf("Общее системное"), listOf("Проверить логи", "ACK"))
        }
        if (s.contains("150")) {
            results += Diagnosis("KUKA 150", 70, listOf("Проблема связи/приводов"), listOf("Проверить кабели", "Перезапуск"))
        }
        if (s.contains("200")) {
            results += Diagnosis("KUKA 200", 65, listOf("Ошибка программы/KRL"), listOf("Проверить синтаксис KRL", "ACK"))
        }
        if (s.contains("320") || s.contains("314") || s.contains("axis")) {
            results += Diagnosis("KUKA приводы/ось", 70, listOf("Пределы осей", "Калибровка", "Software limits"), listOf("Проверить лимиты", "Перекалибровать", "JOG осторожно"))
        }
        if (s.contains("1") && (s.contains("master") || s.contains("калибр") || s.contains("mastering"))) {
            results += Diagnosis("KUKA 1 Mastering", 80, listOf("Требуется mastering/калибровка"), listOf("Выполнить mastering по инструкции", "Проверить позиции осей"))
        }
        if (s.contains("10") && s.contains("safety")) {
            results += Diagnosis("KUKA 10 Safety", 85, listOf("Safety circuit open", "E-STOP", "Fence"), listOf("Проверить E-STOP", "Закрыть ограждения", "Reset safety"))
        }
        if (s.contains("krl") || s.contains("syntax") || s.contains("runtime")) {
            results += Diagnosis("KRL ошибка", 72, listOf("Синтаксис", "Переменные", "Логика программы"), listOf("Проверить KRL editor", "Validate program", "ACK"))
        }
        if (s.contains("wire stick") || s.contains("залипание")) {
            results += Diagnosis("Wire stick / залипание", 68, listOf("Низкое U", "Плохой контакт", "Загрязнение"), listOf("Увеличить U", "Проверить наконечник", "Очистить"))
        }
        if (s.contains("arc blow")) {
            results += Diagnosis("Arc blow", 60, listOf("Магнитное поле", "DCEN/DCEP"), listOf("Изменить полярность", "Использовать AC", "Магнитный шунт"))
        }
        if (s.contains("underfill") || s.contains("незаполнение")) {
            results += Diagnosis("Underfill", 75, listOf("Низкая скорость подачи", "Высокая скорость"), listOf("Увеличить WFS", "Снизить скорость"))
        }
        if (s.contains("overlap")) {
            results += Diagnosis("Overlap / наплыв", 70, listOf("Низкая скорость", "Неправильный угол"), listOf("Увеличить скорость", "Корректировать технику"))
        }

        if (results.isEmpty() && s.isNotBlank()) {
            results += Diagnosis("Общая проверка", 40, listOf("Нестандартный симптом"), listOf("Опишите подробнее", "Проверьте параметры", "См. коды KUKA в справочнике"))
        }
        return results.sortedByDescending { it.probability }
    }

    // ── Related procedures ─────────────────────────────────────────────────────
    fun related(procedureId: String): List<String> {
        val map = mapOf(
            "kcp-overview" to listOf("mode-switch", "hmi-keys", "keypad-numpad"),
            "mode-switch" to listOf("kcp-overview", "keypad-numpad"),
            "keypad-numpad" to listOf("hmi-keys", "kcp-overview"),
            "hmi-keys" to listOf("kcp-overview", "mode-switch")
        )
        return map[procedureId] ?: emptyList()
    }

    // ── Quiz ─────────────────────────────────────────────────────────────
    fun adaptiveQuizCount(completed: Set<String>, weak: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = 5 + completed.size.coerceAtMost(10)
        return if (weak.isNotEmpty() || (lastTotal > 0 && lastScore * 100 / lastTotal < 70)) base + 3 else base
    }

    fun generateQuizQuestions(completed: Set<String>, count: Int, weak: Set<String>): List<QuizQuestion> {
        val pool = allProcedures.filter { it.id in completed || weak.any { w -> it.category.contains(w, true) } }
        if (pool.isEmpty()) return emptyList()

        val questions = mutableListOf<QuizQuestion>()
        pool.shuffled().take(count.coerceAtMost(pool.size)).forEach { proc ->
            val step = proc.steps.random()
            val q = "Что относится к процедуре «${proc.title}»?"
            val correct = step.title
            val wrongs = allProcedures.filter { it.id != proc.id }.shuffled().take(3).map { it.steps.random().title }
            val options = (wrongs + correct).shuffled()
            questions += QuizQuestion(q, options, options.indexOf(correct), proc.id)
        }
        return questions
    }

    fun generateCertificateText(completed: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) score * 100 / total else 0
        return "Сертификат обучения\nПройдено процедур: ${completed.size}\nСерия: $streak дней\nПоследний квиз: $score/$total ($pct%)\nПродолжайте совершенствоваться! AI постоянно улучшает приложение."
    }
}

private fun Double.round(decimals: Int): Double {
    var multiplier = 1.0
    repeat(decimals) { multiplier *= 10 }
    return round(this * multiplier) / multiplier
}
