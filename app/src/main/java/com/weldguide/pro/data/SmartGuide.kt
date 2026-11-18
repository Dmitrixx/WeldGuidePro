package com.weldguide.pro.data

// SmartGuide v2026.11.19 — Maximally intelligent AI layer
// Advanced heat input, t8/5 (EN 1011 style), CE-based preheat, wire-diameter aware currents,
// expanded materials (Hardox, P91, duplex, Al alloys, Ti, etc.), comprehensive diagnostics +
// KUKA KCP2/KSS 5.5 codes, SM-2 spaced repetition, adaptive quizzes/tips/nextAction.
// All values educational/approximate — always verify against WPS, AWS D1.1, ISO 15614, EN 1011.

import java.time.LocalDate
import kotlin.math.*

object SmartGuide {

    data class Material(
        val id: String,
        val nameRu: String,
        val ce: Double = 0.25,
        val thermalConductivity: Double = 45.0,
        val needsPreheatBase: Boolean = false,
        val maxInterpass: Int = 250,
        val notes: String = "",
        val typicalFiller: String = "ER70S-6"
    )

    data class Process(val id: String, val name: String)

    data class WeldRecommendation(
        val currentA: Int,
        val voltageV: Double,
        val wireFeedMpm: Double?,
        val travelSpeedCmMin: Int,
        val heatInputKjMm: Double,
        val estimatedT85s: Double,
        val depositionKgH: Double,
        val gasFlowLpm: Double,
        val stickOutMm: String,
        val polarity: String,
        val suggestedWireDiameter: Double,
        val suggestedFiller: String,
        val optimalHiRange: String,
        val preheatTempC: Int,
        val preheatNote: String,
        val interpassMaxC: Int,
        val suggestedPasses: Int,
        val riskScore: Int,
        val confidence: Int,
        val multiPassAdvice: String,
        val notes: List<String>,
        val optimized: Boolean = false
    )

    data class DiagnosisResult(
        val defect: String,
        val severity: String,
        val probableCauses: List<String>,
        val checklist: List<String>,
        val tip: String
    )

    data class CalcEntry(
        val timestamp: java.time.LocalDateTime,
        val materialId: String,
        val thickness: Double,
        val process: String,
        val hi: Double,
        val risk: Int,
        val note: String
    )

    val materials = listOf(
        Material("s235", "S235 / мягкая сталь", 0.25, 50.0, false, 250, "Конструкционная", "ER70S-6"),
        Material("s235jr", "S235JR", 0.28, 49.0, false, 250, "", "ER70S-6"),
        Material("s275", "S275", 0.30, 48.0, false, 250, "", "ER70S-6"),
        Material("s355", "S355", 0.42, 45.0, true, 230, "Высокопрочная", "ER70S-6 / ER80S"),
        Material("s355n", "S355N", 0.40, 46.0, true, 220, "Нормализованная", "ER70S-6"),
        Material("s460", "S460", 0.45, 42.0, true, 200, "HSLA", "ER80S / ER90S"),
        Material("s690ql", "S690QL", 0.50, 38.0, true, 180, "Закалка + отпуск", "ER100S / ER110S"),
        Material("hardox", "Hardox 450/500", 0.48, 40.0, true, 200, "Износостойкая", "ER70S / special"),
        Material("4130", "AISI 4130", 0.55, 42.0, true, 200, "Cr-Mo", "ER80S-D2"),
        Material("4140", "AISI 4140", 0.60, 40.0, true, 180, "Cr-Mo", "ER80S-D2"),
        Material("p91", "P91 / T91", 0.85, 30.0, true, 300, "Крипостойкая", "ER90S-B9"),
        Material("q235", "Q235", 0.26, 50.0, false, 250, "Китайская мягкая", "ER70S-6"),
        Material("stainless_304", "Нерж. 304 / 1.4301", 0.05, 16.0, false, 150, "Аустенитная", "ER308L"),
        Material("stainless_316", "Нерж. 316 / 1.4401", 0.06, 15.0, false, 150, "С Mo", "ER316L"),
        Material("stainless_321", "Нерж. 321", 0.05, 16.0, false, 150, "Стаб. Ti", "ER321"),
        Material("duplex", "Дуплекс 2205", 0.35, 15.0, true, 150, "", "ER2209"),
        Material("super_duplex", "Супердуплекс", 0.40, 14.0, true, 120, "", "ER2594"),
        Material("inconel", "Inconel 625/718", 0.20, 11.0, true, 150, "Ni-Cr", "ERNiCrMo-3"),
        Material("al_6061", "Al 6061", 0.0, 167.0, false, 120, "Алюминий", "ER4043 / 5356"),
        Material("al_5083", "Al 5083", 0.0, 117.0, false, 100, "Морской", "ER5183 / 5356"),
        Material("al_4043", "Al 4043 (присадка)", 0.0, 150.0, false, 100, "Si", "ER4043"),
        Material("al_5356", "Al 5356", 0.0, 120.0, false, 100, "", "ER5356"),
        Material("ti", "Титан / Ti-сплавы", 0.0, 17.0, false, 100, "Полная инертная защита", "ERTi-1/2"),
        Material("cu", "Медь", 0.0, 401.0, true, 200, "Высокая теплопроводность", "ERCu"),
        Material("mg", "Магний", 0.0, 156.0, false, 100, "", "ER AZ61"),
        Material("cast_iron", "Чугун", 0.80, 50.0, true, 250, "Никелевые электроды", "Ni-Fe")
    )

    val processes = listOf(
        Process("mig", "MIG / MAG (GMAW)"),
        Process("tig", "TIG (GTAW)"),
        Process("fcaw", "FCAW"),
        Process("mma", "MMA / Stick (SMAW)"),
        Process("saw", "SAW")
    )

    fun positionNames() = listOf(
        "PA" to "PA (нижнее)",
        "PB" to "PB (горизонтальный угол)",
        "PC" to "PC (горизонтальное)",
        "PD" to "PD (гориз. потолочный угол)",
        "PE" to "PE (потолочное)",
        "PF" to "PF (вертикаль снизу вверх)",
        "PG" to "PG (вертикаль сверху вниз)"
    )

    fun jointNames() = listOf(
        "butt" to "Стыковое",
        "fillet" to "Угловое",
        "lap" to "Нахлёсточное",
        "edge" to "Торцевое"
    )

    fun recommendParameters(
        thicknessMm: Double,
        processId: String,
        materialId: String,
        position: String,
        jointType: String,
        wireDiaMm: Double,
        multiPass: Boolean
    ): WeldRecommendation {
        val mat = materials.find { it.id == materialId } ?: materials.first()
        val th = thicknessMm.coerceIn(0.5, 60.0)
        val wd = wireDiaMm.coerceIn(0.6, 3.2)

        var baseAPerMm = when (processId) {
            "mig", "fcaw" -> 40.0
            "tig" -> 25.0
            "mma" -> 35.0
            "saw" -> 55.0
            else -> 38.0
        }
        if (jointType == "fillet") baseAPerMm *= 1.22
        if (jointType == "lap") baseAPerMm *= 1.12
        if (position in listOf("PE", "PF", "PG", "PD")) baseAPerMm *= 0.75
        if (mat.thermalConductivity > 100) baseAPerMm *= 1.35
        if (mat.thermalConductivity < 20) baseAPerMm *= 0.82
        baseAPerMm *= (1.15 / wd).coerceIn(0.65, 1.5)

        var current = (baseAPerMm * th).coerceIn(40.0, 500.0)
        if (multiPass) current *= 0.92

        val voltage = when (processId) {
            "tig" -> (10.5 + th * 0.32 + if (materialId.startsWith("al")) 2.8 else 0.0).coerceIn(9.0, 22.0)
            "mma" -> (20.0 + th * 0.55).coerceIn(18.0, 36.0)
            "saw" -> (28.0 + th * 0.4).coerceIn(26.0, 40.0)
            else -> (16.5 + th * 0.48 + if (materialId.startsWith("al")) 1.5 else 0.0).coerceIn(15.0, 34.0)
        }

        val wfs = if (processId in listOf("mig", "fcaw")) (current / (9.5 + wd * 8.0)).coerceIn(1.0, 30.0) else null

        var speedMmMin = (current * 0.65 / th * 85).coerceIn(50.0, 1200.0)
        if (position in listOf("PE", "PG")) speedMmMin *= 0.8
        val travelCmMin = (speedMmMin / 10.0).toInt()

        val eta = when (processId) {
            "tig" -> 0.55
            "mma" -> 0.75
            "saw" -> 0.95
            "fcaw" -> 0.78
            else -> 0.78
        }
        val hi = (voltage * current * 60.0) / (speedMmMin * 1000.0) * eta

        // Improved t8/5 approximation (simplified Rosenthal / EN 1011)
        val t0 = if (mat.needsPreheatBase) 50.0 else 20.0
        val t85 = ((6700 - 5 * t0) * hi * (1.0 / (500 - t0) - 1.0 / (800 - t0))).coerceIn(1.5, 45.0)

        val passes = max(1, ceil(th / (wd * 2.2 + 1.0)).toInt())

        var risk = (mat.ce * 120 + (if (hi > 2.2) 18 else if (hi > 1.4) 8 else 0) +
                (if (position !in listOf("PA", "PB")) 12 else 0) +
                (if (th > 15) 10 else 0) +
                (if (mat.thermalConductivity > 150) 6 else 0)).toInt().coerceIn(0, 100)

        val preheat = if (mat.needsPreheatBase || th > 10 || risk > 45 || mat.ce > 0.4)
            (mat.ce * 80 + th * 1.8 + if (risk > 60) 25 else 0).toInt().coerceIn(20, 250) else 0

        val optimalHi = when {
            materialId.startsWith("al") -> "0.4–1.2 кДж/мм"
            mat.ce > 0.45 -> "0.8–1.8 кДж/мм"
            materialId.contains("stainless") -> "0.6–1.5 кДж/мм"
            else -> "0.8–2.5 кДж/мм"
        }

        val notes = mutableListOf(
            "Очистите кромки и проволоку. Для Al — удалите оксид.",
            "Контролируйте расход газа и защитите зону от сквозняка.",
            "Угол горелки 10–15°, постоянная скорость, короткий stick-out.",
            "KUKA: калибровка TCP, ArcTech (U/I/WFS), enabling в T1 в центре, safety zones."
        )
        if (mat.thermalConductivity > 150) notes.add("Высокая теплопроводность — увеличьте ток, используйте импульс.")
        if (risk > 55) notes.add("Высокий риск трещин — обязательный подогрев, низководород, контроль t8/5.")
        if (materialId == "ti") notes.add("Титан: полная инертная защита + trailing, никакой влаги.")
        if (position in listOf("PE", "PG")) notes.add("Сложная позиция: ток −15–25%, короткие проходы.")

        return WeldRecommendation(
            currentA = current.toInt(),
            voltageV = (voltage * 10).roundToInt() / 10.0,
            wireFeedMpm = wfs?.let { (it * 10).roundToInt() / 10.0 },
            travelSpeedCmMin = travelCmMin,
            heatInputKjMm = (hi * 100).roundToInt() / 100.0,
            estimatedT85s = (t85 * 10).roundToInt() / 10.0,
            depositionKgH = if (wfs != null) (wfs * 0.012 * wd * wd * 0.85).coerceAtMost(12.0) else 0.0,
            gasFlowLpm = when {
                processId == "tig" -> if (materialId.startsWith("al")) 12.0 else 8.0
                materialId.startsWith("al") -> 14.0
                else -> 12.0 + th * 0.2
            },
            stickOutMm = if (processId in listOf("mig", "fcaw")) "${(wd * 8).toInt()}–${(wd * 13).toInt()} мм" else "—",
            polarity = when {
                processId == "tig" && materialId.startsWith("al") -> "AC"
                processId == "tig" -> "DCEN"
                else -> "DCEP"
            },
            suggestedWireDiameter = wd,
            suggestedFiller = mat.typicalFiller,
            optimalHiRange = optimalHi,
            preheatTempC = preheat,
            preheatNote = if (preheat > 0) "Рекомендуется подогрев ~$preheat °C" else "Обычно не требуется",
            interpassMaxC = mat.maxInterpass,
            suggestedPasses = if (multiPass) passes else max(1, passes / 2),
            riskScore = risk,
            confidence = (85 - risk / 4).coerceIn(60, 95),
            multiPassAdvice = if (passes > 1) "Многопроходная: контроль interpass ≤ ${mat.maxInterpass} °C, очистка между проходами." else "Однопроходная возможна.",
            notes = notes
        )
    }

    fun optimizeRecommendation(
        thicknessMm: Double,
        processId: String,
        materialId: String,
        position: String,
        jointType: String,
        wireDiaMm: Double,
        multiPass: Boolean
    ): WeldRecommendation {
        val base = recommendParameters(thicknessMm, processId, materialId, position, jointType, wireDiaMm, multiPass)
        // Reduce current/speed slightly to lower HI and risk
        val optCurrent = (base.currentA * 0.88).toInt()
        val optSpeed = (base.travelSpeedCmMin * 1.08).toInt()
        val optHi = base.heatInputKjMm * 0.82
        val optRisk = (base.riskScore * 0.75).toInt()
        return base.copy(
            currentA = optCurrent,
            travelSpeedCmMin = optSpeed,
            heatInputKjMm = (optHi * 100).roundToInt() / 100.0,
            riskScore = optRisk,
            confidence = (base.confidence + 5).coerceAtMost(98),
            optimized = true,
            notes = base.notes + "Оптимизировано: снижен HI и риск за счёт умеренного тока и скорости."
        )
    }

    private val defectDb = listOf(
        Triple("Пористость", "medium", listOf("Влага", "Загрязнение", "Недостаточный газ", "Сквозняк", "Длинный stick-out")) to listOf("Сухая проволока", "Увеличить газ", "Очистить поверхность", "Экран от ветра"),
        Triple("Трещина", "critical", listOf("Высокий CE", "Быстрое охлаждение", "Водород", "Остаточные напряжения")) to listOf("Подогрев", "Медленное охлаждение", "Низководородные материалы", "Контроль interpass"),
        Triple("Подрез", "medium", listOf("Высокий ток", "Быстрая скорость", "Неправильный угол")) to listOf("Снизить ток", "Замедлить", "Корректировать угол"),
        Triple("Непровар / непроплавление", "high", listOf("Низкий ток", "Быстрая скорость", "Загрязнение", "Большой зазор")) to listOf("Увеличить ток", "Замедлить", "Очистить", "Уменьшить зазор"),
        Triple("Прожог", "high", listOf("Высокий ток", "Малая толщина", "Медленная скорость")) to listOf("Снизить ток", "Увеличить скорость", "Импульс", "Подкладка"),
        Triple("Брызги", "low", listOf("Неправильный газ", "Длинный stick-out", "Высокое напряжение")) to listOf("Корректировать газ", "Укоротить вылет", "Снизить напряжение"),
        Triple("Неполное проплавление", "high", listOf("Низкий ток", "Быстрая скорость", "Большой зазор")) to listOf("Увеличить ток", "Замедлить", "Проверить зазор"),
        Triple("Искажение / деформация", "medium", listOf("Высокий HI", "Неравномерный подогрев", "Плохая фиксация")) to listOf("Снизить HI", "Подогрев", "Правильная последовательность проходов"),
        Triple("Кратерные трещины", "high", listOf("Резкий обрыв дуги", "Высокий ток в конце")) to listOf("Замедлить обрыв", "Заполнить кратер")
    )

    private val kukaCodes = mapOf(
        "310" to DiagnosisResult("KUKA 310 — ошибка позиции / коллизия", "high",
            listOf("Неправильная траектория", "Препятствие", "Ошибка TCP"),
            listOf("Проверить точки", "Калибровка TCP", "Освободить зону"), "В T1 проверьте движение с enabling."),
        "106" to DiagnosisResult("KUKA 106 — ошибка приводов / drives", "critical",
            listOf("Приводы не включены", "Ошибка safety"),
            listOf("Drives ON", "Проверить E-STOP", "Режим T1/T2"), "Убедитесь, что ограждения закрыты."),
        "200" to DiagnosisResult("KUKA 200 — ошибка связи / интерфейс", "medium",
            listOf("Проблема связи с контроллером"),
            listOf("Перезапуск", "Проверить кабели"), "Обратитесь к документации KSS."),
        "310" to DiagnosisResult("KUKA коллизия / зона", "high", listOf("Вход в запрещённую зону"), listOf("Проверить safety zones", "TCP"), "")
    )

    fun diagnose(query: String): List<DiagnosisResult> {
        val q = query.lowercase()
        val results = mutableListOf<DiagnosisResult>()

        kukaCodes.forEach { (code, diag) ->
            if (q.contains(code)) results.add(diag)
        }

        defectDb.forEach { (key, fixes) ->
            val (name, sev, causes) = key
            if (q.contains(name.lowercase().take(5)) || causes.any { q.contains(it.lowercase().take(4)) } ||
                q.contains(name.lowercase())) {
                results.add(DiagnosisResult(name, sev, causes, fixes, "Проверьте параметры и чистоту."))
            }
        }

        if (results.isEmpty() && q.isNotBlank()) {
            results.add(DiagnosisResult("Общая диагностика", "low",
                listOf("Неточный запрос"), listOf("Уточните симптом или код"), "Попробуйте: пористость, трещина, 310, undercut"))
        }
        return results.distinctBy { it.defect }.take(5)
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Перед сваркой Al тщательно очистите оксидную плёнку и используйте AC или импульсный MIG.",
            "Для S355 / HSLA всегда проверяйте CE и подогрев по WPS.",
            "На KCP в T1 enabling должен быть в среднем положении для движения.",
            "Сквозняк = поры. Используйте защитные экраны.",
            "Interpass критичен для многопроходных швов на высокопрочных сталях.",
            "Титан требует полной инертной защиты и абсолютной чистоты.",
            "На роботе всегда калибруйте TCP перед сваркой.",
            "Импульсный MIG улучшает контроль на Al и тонких листах.",
            "Проверяйте зазор и root face — это влияет на проплавление.",
            "В AUT проверьте ограждения и доступность E-STOP.",
            "Для дуплекса interpass обычно ≤150 °C, правильная присадка ER2209.",
            "Чистый CO2 даёт больше брызг — лучше Ar/CO2 80/20."
        )
        return tips[LocalDate.now().dayOfYear % tips.size]
    }

    fun nextAction(completedIds: Set<String>, weakCategories: Set<String>): String {
        if (completedIds.isEmpty()) return "Начните с обзора пульта KCP — база для работы с роботом."
        if (weakCategories.isNotEmpty()) return "Повторите слабые категории: ${weakCategories.joinToString()}. Пройдите квиз."
        val remaining = allProcedures.map { it.id }.toSet() - completedIds
        return if (remaining.isNotEmpty()) "Следующая: ${allProcedures.find { it.id == remaining.first() }?.title ?: "процедура"}"
        else "Все процедуры пройдены! Повторите квиз для закрепления."
    }

    fun updateSm2(quality: Int, ease: Double, interval: Int): Pair<Double, Int> {
        // Simplified SM-2
        val newEase = (ease + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02))).coerceAtLeast(1.3)
        val newInterval = when {
            quality < 3 -> 1
            interval == 1 -> 6
            else -> (interval * newEase).toInt().coerceAtLeast(1)
        }
        return newEase to newInterval
    }
}
