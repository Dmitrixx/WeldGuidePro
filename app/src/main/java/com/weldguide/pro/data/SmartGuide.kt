package com.weldguide.pro.data

import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.*

object SmartGuide {

    // ── Materials ──────────────────────────────────────────────
    data class Material(
        val id: String,
        val name: String,
        val density: Double,          // g/cm³
        val preheatBase: Int?,        // °C for thick sections
        val carbonEq: Double? = null,
        val preferredProcess: String = "MIG"
    )

    val materials = mapOf(
        "mild_steel" to Material("mild_steel", "Ст3 / Mild Steel", 7.85, 50, 0.35, "MIG"),
        "low_alloy" to Material("low_alloy", "09Г2С / Low Alloy", 7.85, 100, 0.42, "MIG"),
        "stainless" to Material("stainless", "Нерж. 304/316", 7.9, null, null, "TIG"),
        "aluminum" to Material("aluminum", "Алюминий", 2.7, null, null, "TIG"),
        "cast_iron" to Material("cast_iron", "Чугун", 7.2, 200, null, "MMA"),
        "galvanized" to Material("galvanized", "Оцинковка", 7.85, 0, 0.35, "MIG")
    )

    enum class JointType { BUTT, FILLET, LAP, EDGE, CORNER }
    enum class WeldPosition { PA, PB, PC, PD, PE, PF, PG }

    data class WeldParams(
        val process: String,
        val pulsed: Boolean,
        val current: Int,
        val voltage: Double,
        val wfs: String,
        val travelSpeed: Double,       // mm/s
        val arcEnergy: Double,         // kJ/mm
        val heatInput: Double,         // kJ/mm with η
        val depositionRate: Double,    // kg/h
        val wireDiameter: Double,
        val passesEstimate: Int,
        val riskScore: Int,
        val polarity: String,
        val gas: String,
        val filler: String,
        val stickout: Int,
        val preheatTemp: Int?,
        val workAngle: String,
        val travelAngle: String,
        val sequenceTip: String?,
        val multiPass: Boolean,
        val tips: List<String>
    )

    data class Diagnosis(
        val defect: String,
        val probability: Int,
        val causes: List<String>,
        val fixes: List<String>
    )

    // ── Core calculator ──────────────────────────────────────────────
    fun calculate(
        materialId: String,
        thickness: Double,
        processOverride: String?,
        goal: String,
        joint: JointType,
        position: WeldPosition
    ): WeldParams {
        val mat = materials[materialId] ?: materials["mild_steel"]!!
        val process = processOverride ?: autoProcess(mat, thickness, position)
        val pulsed = goal == "pulsed" || (process == "MIG" && thickness < 3.0 && goal != "penetration")

        val baseCurrent = when (process) {
            "MIG" -> (thickness * 35 + 40).toInt()
            "TIG" -> (thickness * 28 + 20).toInt()
            "FCAW" -> (thickness * 32 + 50).toInt()
            "MMA" -> (thickness * 30 + 40).toInt()
            else -> (thickness * 35).toInt()
        }.coerceIn(40, 450)

        val current = when (goal) {
            "max_speed" -> (baseCurrent * 1.15).toInt()
            "min_hi" -> (baseCurrent * 0.85).toInt()
            "penetration" -> (baseCurrent * 1.2).toInt()
            "low_spatter" -> (baseCurrent * 0.9).toInt()
            else -> baseCurrent
        }.coerceIn(40, 500)

        val voltage = when (process) {
            "MIG" -> 14.0 + current / 25.0
            "TIG" -> 10.0 + current / 40.0
            "FCAW" -> 22.0 + current / 30.0
            "MMA" -> 20.0 + current / 50.0
            else -> 20.0
        }

        val travelMmMin = when (goal) {
            "max_speed" -> 350 - thickness * 15
            "min_hi" -> 280 - thickness * 10
            "penetration" -> 180 - thickness * 5
            else -> 250 - thickness * 12
        }.coerceIn(80.0, 600.0)

        val travelSpeed = travelMmMin / 60.0

        val eta = when (process) {
            "TIG" -> 0.6
            else -> 0.8
        }
        val arcEnergy = (voltage * current * 60) / (1000 * travelMmMin)
        val heatInput = arcEnergy * eta

        val wireDia = when {
            thickness < 3 -> 0.8
            thickness < 6 -> 1.0
            thickness < 12 -> 1.2
            else -> 1.6
        }

        val depRate = when (process) {
            "MIG", "FCAW" -> current * 0.012 * wireDia
            else -> current * 0.008
        }

        val passes = max(1, ceil(thickness / (if (joint == JointType.FILLET) 4.0 else 3.0)).toInt())

        val risk = calculateRisk(mat, thickness, heatInput, position, joint)

        val preheat = mat.preheatBase?.let { base ->
            if (thickness > 10 || (mat.carbonEq ?: 0.0) > 0.4) base + (thickness * 2).toInt() else null
        }?.coerceAtMost(250)

        val (workAng, travelAng) = anglesFor(position, joint)
        val seq = if (passes > 1) sequenceFor(passes, joint) else null

        val tips = mutableListOf<String>()
        if (heatInput > 1.5) tips += "Высокий HI — риск деформации и ЗТВ"
        if (position in listOf(WeldPosition.PD, WeldPosition.PE, WeldPosition.PF)) tips += "Позиция сложная — снизьте ток на 10-15%"
        if (mat.id == "aluminum") tips += "Обязательна чистка + импульс / AC для TIG"
        if (mat.id == "galvanized") tips += "Удалите цинк в зоне шва — токсичные пары"
        if (pulsed) tips += "Импульсный режим снижает брызги и HI"

        return WeldParams(
            process = process,
            pulsed = pulsed,
            current = current,
            voltage = String.format("%.1f", voltage).toDouble(),
            wfs = "${(current * 0.8).toInt()} см/мин",
            travelSpeed = String.format("%.1f", travelSpeed).toDouble(),
            arcEnergy = String.format("%.2f", arcEnergy).toDouble(),
            heatInput = String.format("%.2f", heatInput).toDouble(),
            depositionRate = String.format("%.2f", depRate).toDouble(),
            wireDiameter = wireDia,
            passesEstimate = passes,
            riskScore = risk,
            polarity = if (process == "TIG" && mat.id == "aluminum") "AC" else "DC+",
            gas = gasFor(process, mat),
            filler = fillerFor(mat, process),
            stickout = if (process == "MIG") 12 else 8,
            preheatTemp = preheat,
            workAngle = workAng,
            travelAngle = travelAng,
            sequenceTip = seq,
            multiPass = passes > 1,
            tips = tips
        )
    }

    private fun autoProcess(mat: Material, t: Double, pos: WeldPosition): String {
        return when {
            mat.id == "aluminum" || mat.id == "stainless" -> if (t < 6) "TIG" else "MIG"
            mat.id == "cast_iron" -> "MMA"
            pos in listOf(WeldPosition.PD, WeldPosition.PE) -> "TIG"
            t < 2.0 -> "TIG"
            else -> "MIG"
        }
    }

    private fun calculateRisk(mat: Material, t: Double, hi: Double, pos: WeldPosition, joint: JointType): Int {
        var r = 20
        r += (t * 1.5).toInt()
        r += (hi * 15).toInt()
        if (pos != WeldPosition.PA) r += 15
        if (joint == JointType.FILLET) r += 5
        if ((mat.carbonEq ?: 0.0) > 0.4) r += 20
        if (mat.id == "cast_iron") r += 25
        return r.coerceIn(5, 95)
    }

    private fun anglesFor(pos: WeldPosition, joint: JointType): Pair<String, String> {
        val work = when (joint) {
            JointType.FILLET -> "45°"
            JointType.BUTT -> "90°"
            else -> "60-70°"
        }
        val travel = when (pos) {
            WeldPosition.PA -> "10-15° push"
            WeldPosition.PF -> "5-10°"
            WeldPosition.PG -> "10-15° drag"
            else -> "5-10°"
        }
        return work to travel
    }

    private fun sequenceFor(passes: Int, joint: JointType): String =
        if (joint == JointType.BUTT) "Корень → заполнение → облицовка ($passes проходов)"
        else "Последовательные проходы с перекрытием"

    private fun gasFor(process: String, mat: Material) = when {
        process == "TIG" && mat.id == "aluminum" -> "Ar 100%"
        process == "TIG" -> "Ar 100%"
        process == "MIG" && mat.id == "stainless" -> "Ar+2%O₂ / Ar+2%CO₂"
        process == "MIG" -> "Ar+18%CO₂ / CO₂"
        process == "FCAW" -> "CO₂ / Ar+CO₂"
        else -> "—"
    }

    private fun fillerFor(mat: Material, process: String) = when (mat.id) {
        "mild_steel", "low_alloy" -> "Св-08Г2С / ER70S-6"
        "stainless" -> "308L / 316L"
        "aluminum" -> "ER4043 / ER5356"
        "cast_iron" -> "Ni-чугун / ЦЧ-4"
        else -> "ER70S-6"
    }

    // ── Diagnostics ──────────────────────────────────────────────────
    fun diagnose(symptoms: String): List<Diagnosis> {
        val s = symptoms.lowercase()
        val results = mutableListOf<Diagnosis>()

        if (s.contains("поры") || s.contains("porosity") || s.contains("газов")) {
            results += Diagnosis("Поры", 85, listOf("Влага в газе/проволоке", "Загрязнение", "Длинный stickout", "Сквозняк"), listOf("Сухая проволока", "Увеличить расход газа", "Почистить металл", "Сократить stickout"))
        }
        if (s.contains("подрез") || s.contains("undercut")) {
            results += Diagnosis("Подрез", 80, listOf("Высокий ток", "Быстрая скорость", "Неправильный угол"), listOf("Снизить ток", "Замедлить", "Угол 5-15°"))
        }
        if (s.contains("брызги") || s.contains("spatter")) {
            results += Diagnosis("Брызги", 75, listOf("Высокое напряжение", "Короткий stickout", "Плохой газ"), listOf("Снизить U", "Stickout 10-15 мм", "Импульсный режим"))
        }
        if (s.contains("непровар") || s.contains("lack of fusion")) {
            results += Diagnosis("Непровар", 82, listOf("Низкий ток", "Высокая скорость", "Грязь"), listOf("Увеличить ток", "Замедлить", "Почистить"))
        }
        if (s.contains("шлак") || s.contains("slag")) {
            results += Diagnosis("Шлаковые включения", 70, listOf("Неправильный угол", "Быстрая скорость", "Не сняли шлак"), listOf("Угол электрода", "Медленнее", "Зачистка между проходами"))
        }
        if (s.contains("прожог") || s.contains("burn through")) {
            results += Diagnosis("Прожог", 78, listOf("Высокий ток", "Медленная скорость", "Тонкий металл"), listOf("Снизить ток", "Ускорить", "Подкладка / импульс"))
        }
        if (s.contains("трещин")) {
            results += Diagnosis("Трещины", 70, listOf("Высокий CE", "Быстрое охлаждение", "Водород"), listOf("Подогрев", "Медленное охлаждение", "Сухие материалы"))
        }

        // KUKA codes
        if (s.contains("310")) results += Diagnosis("KUKA 310 — Safety circuit", 95, listOf("Разомкнута цепь безопасности", "E-Stop", "Двери", "Enabling"), listOf("Проверить E-Stop", "Закрыть ограждения", "Enabling в среднем положении", "ESC диагностика"))
        if (s.contains("106")) results += Diagnosis("KUKA 106 — Mastering required", 90, listOf("Нет мастеринга", "Потеря позиции"), listOf("Выполнить mastering EMT", "Проверить батареи энкодеров"))
        if (s.contains("314")) results += Diagnosis("KUKA 314 — Encoder battery", 92, listOf("Разряжена батарея энкодера", "Повреждение RDW"), listOf("Заменить батареи LS14250", "Проверить кабели RDW"))
        if (s.contains("100")) results += Diagnosis("KUKA 100 — EMSTOP / RDW", 85, listOf("Аварийный останов", "Проблема RDW"), listOf("Сбросить E-Stop", "Проверить RDW/кабели"))
        if (s.contains("150")) results += Diagnosis("KUKA 150 — Brakes / EMT", 80, listOf("Тормоза", "Ошибка EMT"), listOf("Проверить тормоза", "Повторить mastering"))

        return results.sortedByDescending { it.probability }
    }

    // ── Learning / SM-2 / tips ────────────────────────────────────────────
    fun fuzzyMatch(query: String, text: String): Boolean {
        if (query.isBlank()) return true
        val q = query.lowercase().trim()
        val t = text.lowercase()
        return t.contains(q) || q.split(" ").all { t.contains(it) }
    }

    fun dueReviews(completed: Set<String>, lastReviewed: Map<String, Long>, ease: Map<String, Double>): List<String> {
        val today = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
        return completed.filter { id ->
            val last = lastReviewed[id] ?: 0L
            val ef = ease[id] ?: 2.5
            val interval = (1.0 * ef).toLong().coerceAtLeast(1)
            today - last >= interval
        }.sortedBy { lastReviewed[it] ?: 0L }
    }

    fun nextAction(completed: Set<String>, lastOpened: String?): String? {
        if (lastOpened != null && lastOpened !in completed) return lastOpened
        return allProcedures.firstOrNull { it.id !in completed }?.id
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Перед AUT всегда проверь программу в T1.",
            "Enabling switch — только среднее положение в T1/T2.",
            "Stickout 10-15 мм для MIG снижает брызги.",
            "Для алюминия — чистка + AC или импульс.",
            "Heat Input контролируй по WPS, не «на глаз».",
            "После мастеринга проверь точность в нескольких точках.",
            "Код 310 — почти всегда цепь безопасности или E-Stop.",
            "Между проходами зачищай шлак полностью."
        )
        val day = LocalDate.now().dayOfYear
        return tips[day % tips.size]
    }

    fun updateSm2(currentEase: Double, quality: Int): Pair<Double, Int> {
        // Simplified SM-2
        val q = quality.coerceIn(0, 5)
        val newEase = (currentEase + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))).coerceIn(1.3, 2.5)
        val interval = when {
            q < 3 -> 1
            else -> (currentEase * (if (q == 5) 1.3 else 1.0)).toInt().coerceAtLeast(1)
        }
        return newEase to interval
    }
}
