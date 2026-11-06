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
        val preferredProcess: String = "MIG",
        val hydrogenRisk: Boolean = false
    )

    val materials = mapOf(
        "mild_steel" to Material("mild_steel", "Ст3 / Mild Steel", 7.85, 50, 0.35, "MIG"),
        "low_alloy" to Material("low_alloy", "09Г2С / Low Alloy", 7.85, 100, 0.42, "MIG", true),
        "high_strength" to Material("high_strength", "Высокопрочная сталь", 7.85, 150, 0.48, "MIG", true),
        "stainless" to Material("stainless", "Нерж. 304/316", 7.9, null, null, "TIG"),
        "duplex" to Material("duplex", "Дуплекс SS", 7.8, 50, null, "TIG"),
        "aluminum" to Material("aluminum", "Алюминий", 2.7, null, null, "TIG"),
        "cast_iron" to Material("cast_iron", "Чугун", 7.2, 200, null, "MMA"),
        "galvanized" to Material("galvanized", "Оцинковка", 7.85, 0, 0.35, "MIG"),
        "copper" to Material("copper", "Медь / Copper", 8.9, null, null, "TIG"),
        "titanium" to Material("titanium", "Титан", 4.5, null, null, "TIG"),
        "nickel" to Material("nickel", "Никелевые сплавы", 8.9, 100, null, "TIG")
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
        val gasFlow: String,
        val filler: String,
        val stickout: Int,
        val preheatTemp: Int?,
        val interpassTemp: Int?,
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

    // ── Core calculator ──────────────────────────────────────────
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
        val pulsed = goal == "pulsed" || (process == "MIG" && thickness < 3.5 && goal != "penetration") || position in listOf(WeldPosition.PF, WeldPosition.PG)

        // Более точные базовые токи по процессам и толщине
        val baseCurrent = when (process) {
            "MIG" -> (thickness * 35 + 40 + if (pulsed) -15 else 0).toInt()
            "TIG" -> (thickness * 28 + 20).toInt()
            "FCAW" -> (thickness * 36 + 35).toInt()
            "MMA" -> (thickness * 32 + 30).toInt()
            else -> (thickness * 35).toInt()
        }.coerceIn(50, 420)

        val current = when (goal) {
            "max_speed" -> (baseCurrent * 1.12).toInt()
            "min_hi" -> (baseCurrent * 0.82).toInt()
            "penetration" -> (baseCurrent * 1.18).toInt()
            "low_spatter" -> (baseCurrent * 0.88).toInt()
            else -> baseCurrent
        }.coerceIn(45, 480)

        val voltage = when (process) {
            "MIG" -> 15.5 + current / 28.0 + if (pulsed) -1.5 else 0.0
            "TIG" -> 11.0 + current / 45.0
            "FCAW" -> 23.5 + current / 32.0
            "MMA" -> 21.0 + current / 55.0
            else -> 20.0
        }

        val travelMmMin = when (goal) {
            "max_speed" -> 420.0 - thickness * 16
            "min_hi" -> 320.0 - thickness * 10
            "penetration" -> 140.0 - thickness * 5
            else -> 280.0 - thickness * 12
        }.coerceIn(60.0, 700.0)

        val travelSpeed = travelMmMin / 60.0

        val eta = when (process) {
            "TIG" -> 0.55
            "MMA" -> 0.75
            "FCAW", "MIG" -> 0.82
            else -> 0.8
        }
        val arcEnergy = (voltage * current * 60) / (1000 * travelMmMin)
        val heatInput = arcEnergy * eta

        val wireDia = when {
            thickness < 2.0 -> 0.8
            thickness < 4.5 -> 1.0
            thickness < 9.0 -> 1.2
            else -> 1.6
        }

        val depRate = when (process) {
            "MIG", "FCAW" -> current * 0.011 * wireDia * (if (pulsed) 0.85 else 1.0)
            else -> current * 0.007
        }

        val passes = max(1, ceil(thickness / (if (joint == JointType.FILLET) 4.2 else 3.0)).toInt())

        val risk = calculateRisk(mat, thickness, heatInput, position, joint)

        val preheat = mat.preheatBase?.let { base ->
            val ceFactor = if ((mat.carbonEq ?: 0.0) > 0.42) 1.4 else 1.0
            if (thickness > 6 || (mat.carbonEq ?: 0.0) > 0.4) (base * ceFactor + thickness * 2.0).toInt() else null
        }?.coerceAtMost(350)

        val interpass = when {
            mat.id == "stainless" || mat.id == "duplex" -> 150
            mat.id == "high_strength" -> 200
            else -> if (thickness > 10) 250 else null
        }

        val (workAng, travelAng) = anglesFor(position, joint)
        val seq = if (passes > 1) sequenceFor(passes, joint) else null

        val tips = mutableListOf<String>()
        if (heatInput > 1.6) tips += "Высокий HI — риск деформации, широкой ЗТВ, снижения ударной вязкости"
        if (heatInput < 0.35 && thickness > 3) tips += "Низкий HI — проверь провар корня и боковых стенок"
        if (position in listOf(WeldPosition.PD, WeldPosition.PE, WeldPosition.PF, WeldPosition.PG)) tips += "Сложная позиция — ток -10-15%, контролируй ванну, используй импульс"
        if (mat.id == "aluminum") tips += "Чистка щёткой/растворителем + AC или импульс; Ar 100%, расход 14-20 л/мин"
        if (mat.id == "galvanized") tips += "Удалите цинк в зоне шва (шлифовка) — токсичные пары ZnO"
        if (mat.id == "stainless" || mat.id == "duplex") tips += "Низкий HI, межпроходная <150°C, Ar+2%O2"
        if (mat.hydrogenRisk) tips += "Риск водородного растрескивания — сухие материалы, подогрев, медленное охлаждение"
        if (pulsed) tips += "Импульсный режим: меньше брызг, лучше контроль ванны на вертикали и тонких"
        if (process == "MIG") tips += "Stickout 10-15 мм, расход газа 12-18 л/мин (больше на сквозняке)"
        if (passes > 2) tips += "Полная зачистка между проходами, контроль межпроходной температуры"
        if (mat.id == "titanium") tips += "Титан: только TIG, Ar 100% + поддув, абсолютная чистота"

        return WeldParams(
            process = process,
            pulsed = pulsed,
            current = current,
            voltage = String.format("%.1f", voltage).toDouble(),
            wfs = "${(current * 0.7).toInt()} см/мин",
            travelSpeed = String.format("%.1f", travelSpeed).toDouble(),
            arcEnergy = String.format("%.2f", arcEnergy).toDouble(),
            heatInput = String.format("%.2f", heatInput).toDouble(),
            depositionRate = String.format("%.2f", depRate).toDouble(),
            wireDiameter = wireDia,
            passesEstimate = passes,
            riskScore = risk,
            polarity = if (process == "TIG" && (mat.id == "aluminum" || mat.id == "copper" || mat.id == "titanium")) "AC" else "DC+",
            gas = gasFor(process, mat),
            gasFlow = gasFlowFor(process, mat, thickness),
            filler = fillerFor(mat, process),
            stickout = if (process == "MIG") (10 + (thickness / 2).toInt().coerceAtMost(8)) else 5,
            preheatTemp = preheat,
            interpassTemp = interpass,
            workAngle = workAng,
            travelAngle = travelAng,
            sequenceTip = seq,
            multiPass = passes > 1,
            tips = tips
        )
    }

    private fun autoProcess(mat: Material, t: Double, pos: WeldPosition): String {
        return when {
            mat.id == "aluminum" || mat.id == "copper" || mat.id == "titanium" || mat.id == "nickel" || mat.id == "stainless" || mat.id == "duplex" -> if (t < 5.5) "TIG" else "MIG"
            mat.id == "cast_iron" -> "MMA"
            pos in listOf(WeldPosition.PD, WeldPosition.PE) -> "TIG"
            t < 1.2 -> "TIG"
            else -> "MIG"
        }
    }

    private fun calculateRisk(mat: Material, t: Double, hi: Double, pos: WeldPosition, joint: JointType): Int {
        var r = 12
        r += (t * 1.6).toInt()
        r += (hi * 16).toInt()
        if (pos != WeldPosition.PA) r += 15
        if (joint == JointType.FILLET) r += 6
        if ((mat.carbonEq ?: 0.0) > 0.4) r += 28
        if (mat.hydrogenRisk) r += 22
        if (mat.id == "cast_iron" || mat.id == "high_strength" || mat.id == "titanium") r += 18
        if (mat.id == "aluminum") r += 12
        return r.coerceIn(5, 98)
    }

    private fun anglesFor(pos: WeldPosition, joint: JointType): Pair<String, String> {
        val work = when (joint) {
            JointType.FILLET -> "40-50°"
            JointType.BUTT -> "90°"
            else -> "55-70°"
        }
        val travel = when (pos) {
            WeldPosition.PA -> "10-15° push"
            WeldPosition.PF -> "5-10°"
            WeldPosition.PG -> "10-15° drag"
            WeldPosition.PD, WeldPosition.PE -> "0-5°"
            else -> "5-10°"
        }
        return work to travel
    }

    private fun sequenceFor(passes: Int, joint: JointType): String =
        if (joint == JointType.BUTT) "Корень → заполнение (с перекрытием) → облицовка ($passes проходов). Контроль деформации."
        else "Последовательные проходы с перекрытием 50-70%, чередование сторон при необходимости"

    private fun gasFor(process: String, mat: Material) = when {
        process == "TIG" && (mat.id == "aluminum" || mat.id == "copper" || mat.id == "titanium") -> "Ar 100%"
        process == "TIG" -> "Ar 100%"
        process == "MIG" && (mat.id == "stainless" || mat.id == "duplex" || mat.id == "nickel") -> "Ar+2%O₂ / Ar+2%CO₂"
        process == "MIG" -> "Ar+18%CO₂ / CO₂ / Ar+CO₂"
        process == "FCAW" -> "CO₂ / Ar+CO₂"
        else -> "—"
    }

    private fun gasFlowFor(process: String, mat: Material, t: Double): String {
        val base = when (process) {
            "TIG" -> if (mat.id == "aluminum") "14-20" else "8-14"
            "MIG" -> "12-18"
            else -> "—"
        }
        return if (t > 8) "$base (увеличь на сквозняке)" else base + " л/мин"
    }

    private fun fillerFor(mat: Material, process: String) = when (mat.id) {
        "mild_steel", "low_alloy", "high_strength" -> "Св-08Г2С / ER70S-6"
        "stainless" -> "308L / 316L"
        "duplex" -> "2209 / ER2209"
        "aluminum" -> "ER4043 / ER5356"
        "cast_iron" -> "Ni-чугун / ЦЧ-4"
        "copper" -> "ERCu / Si-bronze"
        "titanium" -> "ERTi-2 / matching"
        "nickel" -> "ERNiCr-3 / matching"
        else -> "ER70S-6"
    }

    // ── Diagnostics ──────────────────────────────────────────────
    fun diagnose(symptoms: String): List<Diagnosis> {
        val s = symptoms.lowercase()
        val results = mutableListOf<Diagnosis>()

        if (s.contains("поры") || s.contains("porosity") || s.contains("газов")) {
            results += Diagnosis("Поры", 88, listOf("Влага в газе/проволоке", "Загрязнение", "Длинный stickout", "Сквозняк", "Недостаточный расход газа", "Неправильный газ"), listOf("Сухая проволока", "Увеличить расход до 15-22 л/мин", "Почистить металл", "Сократить stickout", "Проверить герметичность", "Правильный газ"))
        }
        if (s.contains("подрез") || s.contains("undercut")) {
            results += Diagnosis("Подрез", 82, listOf("Высокий ток", "Быстрая скорость", "Неправильный угол", "Высокое напряжение"), listOf("Снизить ток 8-12%", "Замедлить", "Угол 5-15°", "Снизить U"))
        }
        if (s.contains("брызги") || s.contains("spatter")) {
            results += Diagnosis("Брызги", 78, listOf("Высокое напряжение", "Короткий stickout", "Плохой газ", "Неправильная полярность", "Не импульс"), listOf("Снизить U", "Stickout 10-15 мм", "Импульсный режим", "Проверить газ и полярность"))
        }
        if (s.contains("непровар") || s.contains("lack of fusion")) {
            results += Diagnosis("Непровар", 85, listOf("Низкий ток", "Высокая скорость", "Грязь", "Неправильный угол", "Низкий HI"), listOf("Увеличить ток", "Замедлить", "Почистить", "Корректировать угол", "Проверить HI"))
        }
        if (s.contains("шлак") || s.contains("slag")) {
            results += Diagnosis("Шлаковые включения", 72, listOf("Неправильный угол", "Быстрая скорость", "Не сняли шлак", "Низкий ток"), listOf("Угол электрода", "Медленнее", "Полная зачистка между проходами", "Увеличить ток"))
        }
        if (s.contains("прожог") || s.contains("burn through")) {
            results += Diagnosis("Прожог", 80, listOf("Высокий ток", "Медленная скорость", "Тонкий металл", "Большой gap"), listOf("Снизить ток", "Ускорить", "Подкладка / импульс", "Уменьшить зазор"))
        }
        if (s.contains("трещин")) {
            results += Diagnosis("Трещины", 75, listOf("Высокий CE", "Быстрое охлаждение", "Водород", "Высокий HI", "Жёсткость"), listOf("Подогрев", "Медленное охлаждение", "Сухие материалы", "Контроль HI", "Снять напряжения"))
        }
        if (s.contains("деформац") || s.contains("distortion")) {
            results += Diagnosis("Деформация", 78, listOf("Высокий HI", "Неправильная последовательность", "Тонкий металл", "Отсутствие зажимов"), listOf("Снизить HI", "Последовательность сварки", "Зажимы / подкладки", "Прерывистая сварка"))
        }
        if (s.contains("подрез") || s.contains("overlap") || s.contains("наплыв")) {
            results += Diagnosis("Наплыв / Overlap", 70, listOf("Низкая скорость", "Высокий ток", "Неправильный угол"), listOf("Ускорить", "Снизить ток", "Корректировать угол"))
        }

        // KUKA codes — расширено
        if (s.contains("310")) results += Diagnosis("KUKA 310 — Safety circuit", 95, listOf("Разомкнута цепь безопасности", "E-Stop", "Двери", "Enabling"), listOf("Проверить E-Stop", "Закрыть ограждения", "Enabling в среднем положении", "ESC диагностика"))
        if (s.contains("106")) results += Diagnosis("KUKA 106 — Mastering required", 90, listOf("Нет мастеринга", "Потеря позиции"), listOf("Выполнить mastering EMT", "Проверить батареи энкодеров"))
        if (s.contains("314")) results += Diagnosis("KUKA 314 — Encoder battery", 92, listOf("Разряжена батарея энкодера", "Повреждение RDW"), listOf("Заменить батареи LS14250", "Проверить кабели RDW"))
        if (s.contains("100")) results += Diagnosis("KUKA 100 — EMSTOP / RDW", 85, listOf("Аварийный останов", "Проблема RDW"), listOf("Сбросить E-Stop", "Проверить RDW/кабели"))
        if (s.contains("150")) results += Diagnosis("KUKA 150 — Brakes / EMT", 80, listOf("Тормоза", "Ошибка EMT"), listOf("Проверить тормоза", "Повторить mastering"))
        if (s.contains("250")) results += Diagnosis("KUKA 250 — Sync lost / servo params", 88, listOf("Потеря синхронизации", "Неверные параметры серво", "Проблемы энкодеров"), listOf("Проверить mastering", "Батареи", "RDW кабели"))
        if (s.contains("223")) results += Diagnosis("KUKA 223 — Axis not referenced", 85, listOf("Ось не отреференсирована", "Потеря данных энкодера"), listOf("Выполнить mastering", "Проверить батареи"))
        if (s.contains("206")) results += Diagnosis("KUKA 206 — Drive fault", 80, listOf("Ошибка привода", "Проблемы питания/кабелей"), listOf("Проверить KPP/KSP", "Кабели приводов"))
        if (s.contains("320")) results += Diagnosis("KUKA 320 — Safety stop", 90, listOf("Срабатывание безопасности", "Проблемы ограждений"), listOf("Проверить все safety circuits"))
        if (s.contains("400") || s.contains("401") || s.contains("402")) results += Diagnosis("KUKA 4xx — Program / syntax", 75, listOf("Ошибка в программе", "Синтаксис", "Неверные координаты"), listOf("Проверить программу в T1", "Синтаксис KRL"))

        return results.sortedByDescending { it.probability }
    }

    // ── Learning / SM-2 / tips ──────────────────────────────────────────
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
            "Перед AUT всегда проверь программу в T1 и safety circuit.",
            "Enabling switch — только среднее положение в T1/T2.",
            "Stickout 10-15 мм для MIG снижает брызги и улучшает защиту.",
            "Для алюминия — чистка + AC или импульс, Ar 100%.",
            "Heat Input контролируй по WPS, не «на глаз».",
            "После мастеринга проверь точность в нескольких точках.",
            "Код 310 — почти всегда цепь безопасности или E-Stop.",
            "Между проходами зачищай шлак/оксиды полностью.",
            "Для тонких листов и вертикали используй импульсный режим.",
            "Проверяй расход газа: 12-18 л/мин для MIG, больше при сквозняке.",
            "Высокий CE (>0.4) требует подогрева и контроля HI.",
            "Титан и никель требуют максимальной чистоты и правильного газа.",
            "Контролируй межпроходную температуру по материалу."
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
            else -> ((1.0 * newEase).toInt().coerceAtLeast(1))
        }
        return newEase to interval
    }
}
