package com.weldguide.pro.data

import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.math.*
import kotlin.random.Random

/**
 * SmartGuide — максимально умный экспертный модуль WeldGuide Pro.
 * Все расчёты ориентировочные / учебные. Сверяйте с WPS / AWS D1.1 / ISO 15614 / EN 1011.
 * AI continuous improvement v2026.11.17b — auto-optimize, more materials, deposition, expanded diagnostics & tips.
 */
object SmartGuide {

    data class Material(
        val id: String, val nameRu: String, val nameEn: String, val group: String,
        val ceBase: Double = 0.0, val preheatNote: String = "",
        val ampFactorMig: Double = 40.0, val ampFactorTig: Double = 30.0, val ampFactorFcaw: Double = 38.0,
        val densityGcm3: Double = 7.85, val thermalConductivity: Double = 50.0
    )
    data class ProcessInfo(val id: String, val name: String, val efficiency: Double, val polarity: String, val typicalGas: String)
    data class WeldRecommendation(
        val currentA: Int, val voltageV: Double, val wireFeedMpm: Double? = null,
        val travelSpeedCmMin: Int, val heatInputKjMm: Double, val gasFlowLpm: Int,
        val stickOutMm: String, val polarity: String, val notes: List<String>,
        val riskScore: Int, val confidence: Int, val preheatNote: String,
        val optimalHiRange: String, val multiPassAdvice: String,
        val suggestedPasses: Int = 1, val preheatTempC: Int = 0,
        val estimatedT85s: Double = 0.0,
        val interpassMaxC: Int = 150,
        val depositionKgH: Double = 0.0,
        val optimized: Boolean = false
    )
    data class DiagnosisResult(
        val defect: String, val severity: String, val probableCauses: List<String>,
        val checklist: List<String>, val relatedProcedureIds: List<String>, val tip: String
    )
    data class QuizQuestion(val procedureId: String, val question: String, val options: List<String>, val correctIndex: Int)
    data class CalcEntry(
        val timestamp: LocalDateTime, val materialId: String, val thickness: Double,
        val process: String, val hi: Double, val risk: Int, val note: String = ""
    )

    val materials = listOf(
        Material("s235", "S235 / Ст3", "Mild steel", "carbon", 0.35, "Обычно без подогрева при t < 20 мм", densityGcm3 = 7.85),
        Material("s355", "S355", "Structural steel", "carbon", 0.42, "Подогрев 50–100 °C при t > 20 мм или CE > 0.4"),
        Material("s460", "S460", "High-strength", "carbon", 0.48, "Подогрев 100–150 °C, контроль t8/5"),
        Material("s690", "S690QL", "High-strength QT", "carbon", 0.55, "Строгий контроль t8/5 5–20 с, подогрев по CE", 38.0, 28.0, 36.0),
        Material("hardox", "Hardox 400/450", "Wear plate", "carbon", 0.50, "Подогрев 100–150 °C, низкий HI, короткие валики", 36.0, 28.0, 35.0),
        Material("p91", "P91 / X10CrMoVNb9-1", "Creep-resistant", "carbon", 0.45, "Подогрев 200–250 °C, строгий t8/5 и PWHT", 35.0, 28.0, 34.0, 7.7, 28.0),
        Material("304", "AISI 304 / 08Х18Н10", "Austenitic SS", "stainless", 0.0, "Без подогрева, низкий HI, межслой ≤ 150 °C", 35.0, 28.0, 36.0, 8.0, 15.0),
        Material("316", "AISI 316", "Mo stainless", "stainless", 0.0, "Низкий HI, контроль межслойной температуры", 35.0, 28.0, 36.0, 8.0, 15.0),
        Material("duplex", "2205 / S32205", "Duplex", "duplex", 0.0, "Строгий контроль t8/5 5–15 с, без перегрева", 38.0, 30.0, 37.0, 7.8, 20.0),
        Material("cast", "Чугун (серый)", "Cast iron", "cast", 0.0, "Обязательный подогрев 200–400 °C, никелевые прутки", 25.0, 22.0, 28.0, 7.2, 40.0),
        Material("nickel", "Inconel / Ni-сплавы", "Nickel alloy", "nickel", 0.0, "Низкий HI, чистая зона", 30.0, 25.0, 32.0, 8.4, 12.0),
        Material("al", "Алюминий 5xxx/6xxx", "Aluminum", "aluminum", 0.0, "Предварительная очистка, AC TIG или MIG-пульc", 45.0, 35.0, 0.0, 2.7, 200.0),
        Material("al5083", "Al 5083", "Marine aluminum", "aluminum", 0.0, "Особая очистка, импульс обязателен", 48.0, 36.0, 0.0, 2.66, 120.0),
        Material("al6061", "Al 6061", "Structural Al", "aluminum", 0.0, "Очистка + импульс, склонен к горячим трещинам", 46.0, 35.0, 0.0, 2.70, 170.0),
        Material("cu", "Медь / Cu", "Copper", "copper", 0.0, "Высокий подогрев 300–500 °C, высокая теплопроводность", 50.0, 40.0, 0.0, 8.96, 400.0),
        Material("mg", "Магний", "Magnesium", "magnesium", 0.0, "Очень низкий HI, специальный газ", 28.0, 22.0, 0.0, 1.8, 150.0),
        Material("ti", "Титан Grade 2/5", "Titanium", "titanium", 0.0, "Полная газовая защита, низкий HI", 32.0, 25.0, 0.0, 4.5, 20.0)
    )
    val processes = listOf(
        ProcessInfo("mig", "MIG / GMAW", 0.8, "DCEP", "Ar + 15–25% CO₂"),
        ProcessInfo("tig", "TIG / GTAW", 0.6, "DCEN (сталь) / AC (Al)", "Ar 99.99%"),
        ProcessInfo("fcaw", "FCAW", 0.8, "DCEP", "Самозащитная или CO₂"),
        ProcessInfo("mma", "MMA / SMAW", 0.8, "DCEP / AC", "—")
    )

    fun positionNames() = listOf(
        "PA" to "PA (нижнее)", "PB" to "PB (горизонтальный тавр)", "PC" to "PC (горизонтальное)",
        "PD" to "PD (потолочный тавр)", "PE" to "PE (потолочное)", "PF" to "PF (вертикальное вверх)", "PG" to "PG (вертикальное вниз)"
    )
    fun jointNames() = listOf("butt" to "Стыковое (butt)", "fillet" to "Тавровое / угловое (fillet)", "lap" to "Нахлёсточное (lap)")

    private fun calculatePreheatTemp(mat: Material, thickness: Double, hi: Double): Int {
        if (mat.group in listOf("stainless", "duplex", "aluminum", "magnesium", "titanium")) return 0
        if (mat.group == "copper") return if (thickness > 6) 350 else 250
        if (mat.group == "cast") return if (thickness > 10) 250 else 150
        if (mat.id == "p91") return if (thickness > 12) 220 else 180
        val ce = mat.ceBase
        var temp = 0
        if (ce > 0.40 && thickness > 12) temp = 50
        if (ce > 0.45 && thickness > 15) temp = 100
        if (ce > 0.50 || thickness > 25) temp = 150
        if (ce > 0.55) temp = maxOf(temp, 100)
        if (hi > 2.5) temp += 25
        if (hi > 3.0) temp += 25
        if (mat.id == "hardox") temp = maxOf(temp, 100)
        return temp.coerceIn(0, 400)
    }

    private fun suggestPassCount(thickness: Double, processId: String, multiPass: Boolean): Int {
        if (!multiPass && thickness <= 6) return 1
        val base = when {
            thickness <= 8 -> 2; thickness <= 12 -> 3; thickness <= 20 -> 4
            else -> (thickness / 4.5).roundToInt().coerceIn(4, 12)
        }
        return if (processId == "tig") (base * 1.2).roundToInt() else base
    }

    private fun estimateT85(hi: Double, thickness: Double, mat: Material, preheatC: Int = 0): Double {
        val conductivityFactor = (mat.thermalConductivity / 50.0).coerceIn(0.25, 8.0)
        var base = (hi * 12.0 / conductivityFactor) * (thickness / 10.0).pow(0.5)
        if (preheatC > 50) base *= (1.0 + (preheatC - 50) / 400.0)
        return base.coerceIn(0.8, 80.0).let { (it * 10).roundToInt() / 10.0 }
    }

    fun recommendParameters(
        thicknessMm: Double, processId: String = "mig", materialId: String = "s235",
        position: String = "PA", jointType: String = "butt", wireDiaMm: Double = 1.2, multiPass: Boolean = false
    ): WeldRecommendation {
        val mat = materials.find { it.id == materialId } ?: materials.first()
        val proc = processes.find { it.id == processId } ?: processes.first()
        val ampFactor = when (processId) {
            "tig" -> mat.ampFactorTig; "fcaw" -> mat.ampFactorFcaw; "mma" -> mat.ampFactorMig * 0.9; else -> mat.ampFactorMig
        }
        var current = (thicknessMm * ampFactor).roundToInt()
        when (position) {
            "PF", "PG" -> current = (current * 0.82).roundToInt()
            "PE", "PD" -> current = (current * 0.78).roundToInt()
            "PC" -> current = (current * 0.88).roundToInt()
        }
        if (jointType == "fillet") current = (current * 0.93).roundToInt()
        if (jointType == "lap") current = (current * 0.90).roundToInt()
        if (mat.group == "aluminum" && processId == "mig") current = (current * 1.12).roundToInt()
        if (mat.group == "titanium") current = (current * 0.85).roundToInt()
        if (mat.group == "copper") current = (current * 1.25).roundToInt()
        current = current.coerceIn(40, 520)
        val voltage = when {
            processId == "tig" -> 11.5 + current * 0.035
            processId == "mma" -> 19.5 + current * 0.038
            mat.group == "aluminum" -> 17.5 + current * 0.038
            mat.group == "copper" -> 18.0 + current * 0.042
            else -> 15.5 + current * 0.048 + (wireDiaMm - 1.0) * 1.8
        }.let { (it * 10).roundToInt() / 10.0 }
        var travel = when { thicknessMm < 3 -> 38; thicknessMm < 6 -> 30; thicknessMm < 12 -> 24; else -> 20 }
        if (position in listOf("PF", "PG", "PE")) travel = (travel * 0.72).roundToInt()
        if (multiPass) travel = (travel * 1.08).roundToInt()
        if (mat.group == "duplex" || mat.group == "titanium" || mat.id == "p91") travel = (travel * 1.15).roundToInt()
        val k = proc.efficiency
        val hi = (voltage * current * 60.0 * k) / (travel * 10.0 * 1000.0)
        val gasFlow = when (processId) {
            "tig" -> if (thicknessMm < 4) 8 else 12
            "mig", "fcaw" -> if (wireDiaMm <= 1.0) 12 else if (mat.group == "aluminum") 18 else 15
            else -> 0
        }
        val stickOut = when (processId) {
            "mig", "fcaw" -> when { wireDiaMm <= 1.0 -> "10–15 мм"; wireDiaMm <= 1.2 -> "12–18 мм"; else -> "15–22 мм" }
            "tig" -> "электрод 2–4 мм, дуга 1–3 мм"; else -> "—"
        }
        val notes = mutableListOf("Ориентировочные стартовые параметры. Корректируйте по реальному шву и WPS.")
        if (mat.group == "stainless" || mat.group == "duplex") notes += "Нержавейка/дуплекс: минимизируйте HI, контролируйте межслой ≤ 150 °C."
        if (mat.group == "cast") notes += "Чугун: никелевые прутки, медленное охлаждение, песочная подушка."
        if (mat.group == "aluminum") notes += "Алюминий: используйте импульсный MIG или AC TIG, тщательная очистка оксида, чистый газ."
        if (mat.group == "titanium") notes += "Титан: trailing shield обязателен, полная защита от воздуха."
        if (mat.group == "copper") notes += "Медь: очень высокая теплопроводность — значительный подогрев и высокая энергия."
        if (mat.id == "p91") notes += "P91: обязательный PWHT после сварки, строгий контроль t8/5 и межслой."
        if (mat.id == "hardox") notes += "Hardox: короткие валики, низкий HI, избегайте перегрева (потеря твёрдости)."
        if (position in listOf("PF", "PG", "PE", "PD")) notes += "Положение $position: снижены ток и скорость, короткие валики."
        if (multiPass) notes += "Многопроходная: очищайте между проходами, контролируйте межслойную температуру."
        notes += "Полярность: ${proc.polarity}. Газ: ${proc.typicalGas}."
        val risk = calculateOverallRisk(mat, thicknessMm, hi, position, multiPass)
        val confidence = when {
            thicknessMm in 2.0..20.0 && processId in listOf("mig", "tig") && mat.group !in listOf("titanium", "copper") -> 93
            thicknessMm in 1.0..30.0 -> 84; else -> 70
        }.coerceAtMost(97)
        val optimalHi = when (mat.group) {
            "duplex" -> "0.5–1.5 кДж/мм (жёсткий t8/5)"
            "stainless" -> "0.6–1.8 кДж/мм"
            "aluminum" -> "0.4–1.2 кДж/мм"
            "titanium" -> "0.3–1.0 кДж/мм"
            "copper" -> "1.0–2.5 кДж/мм"
            else -> when (mat.id) {
                "s690", "hardox" -> "0.7–1.6 кДж/мм"
                "p91" -> "0.8–1.8 кДж/мм"
                else -> "0.8–2.5 кДж/мм"
            }
        }
        val passes = suggestPassCount(thicknessMm, processId, multiPass)
        val multiAdvice = if (passes > 1)
            "Рекомендуется $passes проходов. Корень — меньший ток (–15–20%), заполнение — номинал, облицовка — чуть выше. Контроль межслой."
        else "Однопроходная возможна при хорошем доступе и правильной разделке."
        val preheatT = calculatePreheatTemp(mat, thicknessMm, hi)
        val preheatNote = if (preheatT > 0) "Рекомендуемый подогрев ≈ $preheatT °C. ${mat.preheatNote}" else mat.preheatNote.ifBlank { "См. EN 1011 / паспорт материала" }
        val t85 = estimateT85(hi, thicknessMm, mat, preheatT)
        val interpass = when (mat.group) {
            "stainless", "duplex" -> 150; "titanium" -> 100; "aluminum" -> 80; "copper" -> 200
            else -> if (mat.id == "p91") 300 else 250
        }
        if (t85 > 15 && (mat.group == "duplex" || mat.id in listOf("s690", "hardox", "p91"))) {
            notes += "t8/5 ≈ $t85 с — может быть высоким для этого материала; рассмотрите снижение HI или увеличение скорости."
        }
        val dep = if (processId in listOf("mig", "fcaw")) depositionRate(current, wireDiaMm) else 0.0
        return WeldRecommendation(
            currentA = current, voltageV = voltage,
            wireFeedMpm = if (processId in listOf("mig", "fcaw")) wireFeedSpeed(current, wireDiaMm) else null,
            travelSpeedCmMin = travel, heatInputKjMm = (hi * 100).roundToInt() / 100.0,
            gasFlowLpm = gasFlow, stickOutMm = stickOut, polarity = proc.polarity,
            notes = notes, riskScore = risk, confidence = confidence,
            preheatNote = preheatNote, optimalHiRange = optimalHi, multiPassAdvice = multiAdvice,
            suggestedPasses = passes, preheatTempC = preheatT,
            estimatedT85s = t85, interpassMaxC = interpass,
            depositionKgH = dep, optimized = false
        )
    }

    fun optimizeRecommendation(
        thicknessMm: Double, processId: String = "mig", materialId: String = "s235",
        position: String = "PA", jointType: String = "butt", wireDiaMm: Double = 1.2, multiPass: Boolean = false
    ): WeldRecommendation {
        var best = recommendParameters(thicknessMm, processId, materialId, position, jointType, wireDiaMm, multiPass)
        val mat = materials.find { it.id == materialId } ?: materials.first()
        val targetHiMax = when (mat.group) {
            "duplex" -> 1.4; "stainless" -> 1.7; "aluminum" -> 1.1; "titanium" -> 0.9
            else -> when (mat.id) { "s690", "hardox" -> 1.5; "p91" -> 1.7; else -> 2.2 }
        }
        val targetHiMin = when (mat.group) { "aluminum", "titanium" -> 0.35; else -> 0.6 }
        if (best.heatInputKjMm > targetHiMax) {
            for (factor in listOf(1.08, 1.15, 1.22, 1.30, 1.38)) {
                val trial = recommendParameters(thicknessMm, processId, materialId, position, jointType, wireDiaMm, multiPass)
                val newTravel = (trial.travelSpeedCmMin * factor).roundToInt().coerceIn(12, 55)
                val k = processes.find { it.id == processId }?.efficiency ?: 0.8
                val newHi = (trial.voltageV * trial.currentA * 60.0 * k) / (newTravel * 10.0 * 1000.0)
                val newRisk = calculateOverallRisk(mat, thicknessMm, newHi, position, multiPass)
                val newT85 = estimateT85(newHi, thicknessMm, mat, trial.preheatTempC)
                val candidate = trial.copy(
                    travelSpeedCmMin = newTravel,
                    heatInputKjMm = (newHi * 100).roundToInt() / 100.0,
                    riskScore = newRisk,
                    estimatedT85s = newT85,
                    notes = trial.notes + "Оптимизировано: скорость ↑ для снижения HI.",
                    optimized = true,
                    depositionKgH = if (processId in listOf("mig", "fcaw")) depositionRate(trial.currentA, wireDiaMm) else 0.0
                )
                if (candidate.riskScore < best.riskScore || (candidate.heatInputKjMm in targetHiMin..targetHiMax && candidate.riskScore <= best.riskScore + 2)) {
                    best = candidate
                }
            }
        }
        if (best.riskScore > 45 && best.currentA > 80) {
            val reducedI = (best.currentA * 0.92).roundToInt()
            val k = processes.find { it.id == processId }?.efficiency ?: 0.8
            val newHi = (best.voltageV * reducedI * 60.0 * k) / (best.travelSpeedCmMin * 10.0 * 1000.0)
            val newRisk = calculateOverallRisk(mat, thicknessMm, newHi, position, multiPass)
            if (newRisk < best.riskScore) {
                best = best.copy(
                    currentA = reducedI,
                    heatInputKjMm = (newHi * 100).roundToInt() / 100.0,
                    riskScore = newRisk,
                    wireFeedMpm = if (processId in listOf("mig", "fcaw")) wireFeedSpeed(reducedI, wireDiaMm) else null,
                    estimatedT85s = estimateT85(newHi, thicknessMm, mat, best.preheatTempC),
                    notes = best.notes + "Оптимизировано: ток слегка снижен для уменьшения риска.",
                    optimized = true,
                    depositionKgH = if (processId in listOf("mig", "fcaw")) depositionRate(reducedI, wireDiaMm) else 0.0
                )
            }
        }
        return best
    }

    fun wireFeedSpeed(currentA: Int, wireDiaMm: Double): Double {
        val factor = when { wireDiaMm <= 0.8 -> 0.072; wireDiaMm <= 1.0 -> 0.056; wireDiaMm <= 1.2 -> 0.046; else -> 0.036 }
        return ((currentA * factor) * 10).roundToInt() / 10.0
    }
    fun depositionRate(currentA: Int, wireDiaMm: Double, efficiency: Double = 0.95): Double {
        val area = PI * (wireDiaMm / 2).pow(2)
        val wfs = wireFeedSpeed(currentA, wireDiaMm) * 1000 / 60
        return (area * wfs * 0.00785 * 3.6 * efficiency * 10).roundToInt() / 10.0
    }
    fun estimateFillerConsumption(lengthM: Double, throatMm: Double, jointType: String = "fillet", passes: Int = 1, density: Double = 7.85): Double {
        val areaMm2 = if (jointType == "fillet") 0.5 * throatMm * throatMm else throatMm * throatMm * 0.65
        val volCm3 = areaMm2 * lengthM * 10 * passes / 1000.0
        return (volCm3 * density * 1.12 * 10).roundToInt() / 10.0
    }
    fun calculateOverallRisk(mat: Material, thickness: Double, hi: Double, position: String, multiPass: Boolean): Int {
        var score = 18
        if (mat.ceBase > 0.4) score += 14; if (mat.ceBase > 0.45) score += 9; if (mat.ceBase > 0.5) score += 8
        if (thickness > 25) score += 14 else if (thickness > 15) score += 7
        if (hi > 2.5) score += 11 else if (hi > 2.0) score += 5
        if (hi < 0.5 && mat.group != "aluminum") score += 7
        if (position in listOf("PE", "PD", "PG")) score += 11
        if (mat.group in listOf("cast", "duplex", "magnesium", "titanium", "copper")) score += 16
        if (multiPass && mat.group == "duplex") score += 4
        if (mat.group == "aluminum" && hi > 1.5) score += 9
        if (mat.id in listOf("s690", "hardox") && hi > 1.8) score += 10
        if (mat.id == "p91" && hi > 2.0) score += 8
        return score.coerceIn(5, 95)
    }

    private val defectDb = listOf(
        Triple(listOf("пористость", "поры", "porosity"), DiagnosisResult("Пористость", "medium",
            listOf("Загрязнение / масла", "Недостаточный газ или сквозняк", "Влажные электроды", "Длинный stick-out", "Загрязнённая проволока"),
            listOf("Очистить зону", "Проверить расход и шланг", "Увеличить расход при сквозняке", "Укоротить вылет", "Проверить чистоту газа"),
            listOf("welding", "diagnostics"), "Чаще всего — газ или загрязнение.")),
        Triple(listOf("подрез", "undercut"), DiagnosisResult("Подрез (undercut)", "medium",
            listOf("Высокая скорость", "Избыточный ток", "Неправильный угол", "Длинная дуга", "Плохое позиционирование"),
            listOf("Снизить ток 5–10%", "Уменьшить скорость", "Угол 5–15°", "Укоротить дугу"),
            listOf("welding"), "Концентратор напряжений — исправляйте.")),
        Triple(listOf("брызги", "spatter"), DiagnosisResult("Брызги", "low",
            listOf("Неправильные U/I", "Грязная проволока", "Неподходящий газ", "Большой stick-out", "Нестабильная дуга"),
            listOf("Подстроить напряжение", "Очистить", "Проверить газ", "Оптимизировать вылет"),
            listOf("welding"), "На MIG помогает коррекция U и чистота.")),
        Triple(listOf("непровар", "incomplete fusion", "fusion"), DiagnosisResult("Непровар", "high",
            listOf("Низкий ток", "Высокая скорость", "Плохая разделка", "Смещение электрода", "Неправильный угол"),
            listOf("Увеличить ток / снизить скорость", "Проверить разделку", "Держать дугу в центре", "Улучшить доступ"),
            listOf("welding", "program"), "Критический дефект — вырубка и переварка.")),
        Triple(listOf("шлак", "slag"), DiagnosisResult("Шлаковые включения", "medium",
            listOf("Плохая очистка между проходами", "Неправильный угол", "Вязкий шлак", "Слишком высокая скорость"),
            listOf("Тщательно удалять шлак", "Правильный угол", "Подходящий электрод", "Снизить скорость на корне"),
            listOf("welding"), "Дисциплина очистки.")),
        Triple(listOf("деформация", "distortion", "коробление"), DiagnosisResult("Деформация", "medium",
            listOf("Избыточный HI", "Несимметричная последовательность", "Нет прихваток", "Свободное охлаждение"),
            listOf("Снизить HI", "Симметричная сварка", "Жёсткая фиксация", "Прихватки каждые 100–150 мм"),
            listOf("welding"), "Профилактика важнее правки.")),
        Triple(listOf("дуга", "arc blow", "дутьё"), DiagnosisResult("Магнитное дутьё", "medium",
            listOf("Намагниченность детали", "Положение обратного кабеля", "Узкое пространство", "DC сварка"),
            listOf("Переставить обратный кабель", "Размагнитить", "Использовать AC при возможности", "Изменить направление сварки"),
            listOf("welding"), "Часто решается перестановкой заземления.")),
        Triple(listOf("залипание", "stick", "прилипание"), DiagnosisResult("Залипание электрода/проволоки", "low",
            listOf("Низкий ток", "Грязная поверхность", "Слишком короткий stick-out", "Влажный электрод"),
            listOf("Поднять ток", "Очистить", "Правильный вылет", "Сухие электроды"),
            listOf("welding"), "На MMA — техника отрыва, на MIG — коррекция параметров.")),
        Triple(listOf("трещина", "crack", "трещины"), DiagnosisResult("Трещины", "critical",
            listOf("Высокий CE / жёсткость", "Избыточный HI или слишком быстрое охлаждение", "Водород", "Неправильный присадочный материал", "Высокие остаточные напряжения"),
            listOf("Подогрев и контроль t8/5", "Низководородные материалы", "Правильный filler", "Снять напряжения / PWHT", "Последовательность сварки"),
            listOf("welding", "diagnostics"), "Критический дефект. Анализ причин обязателен.")),
        Triple(listOf("прожог", "burn through", "burn-through"), DiagnosisResult("Прожог", "high",
            listOf("Слишком высокий ток", "Малая толщина", "Медленная скорость", "Большой зазор"),
            listOf("Снизить ток", "Увеличить скорость", "Подложка / backing", "Уменьшить зазор"),
            listOf("welding"), "На тонком металле — импульс и backing.")),
        Triple(listOf("непровар корня", "lack of penetration", "penetration"), DiagnosisResult("Недостаточный провар корня", "high",
            listOf("Низкий ток", "Большой угол разделки / тупой корень", "Высокая скорость", "Смещение"),
            listOf("Увеличить ток на корне", "Правильная разделка", "Снизить скорость", "Контроль положения"),
            listOf("welding", "program"), "Часто требует вырубки и повторной сварки корня.")),
        Triple(listOf("подрезка", "underfill"), DiagnosisResult("Недозаполнение (underfill)", "medium",
            listOf("Мало присадочного", "Высокая скорость", "Неправильная техника"),
            listOf("Добавить валик", "Снизить скорость", "Корректировать технику"),
            listOf("welding"), "Легко исправляется дополнительным проходом.")),
        Triple(listOf("вольфрам", "tungsten", "включение вольфрама"), DiagnosisResult("Включения вольфрама", "medium",
            listOf("Касание вольфрамом сварочной ванны", "Слишком острый вольфрам", "Высокий ток на тонком электроде"),
            listOf("Не касаться ванны", "Правильная заточка", "Подходящий диаметр электрода"),
            listOf("welding"), "Типично для TIG при ошибках техники.")),
        Triple(listOf("310", "safety", "безопасность"), DiagnosisResult("KUKA 310 — Safety circuit", "critical",
            listOf("Разомкнута цепь безопасности", "Кнопка аварийного останова", "Дверь/ограждение", "Неисправность safety PLC"),
            listOf("Проверить E-Stop", "Ограждения и interlock", "Диагностика safety", "Сброс после устранения"),
            listOf("diagnostics", "recovery"), "Не обходите safety. Устраните причину.")),
        Triple(listOf("106", "mastering", "мастер"), DiagnosisResult("KUKA 106 — Mastering required", "high",
            listOf("Потеря mastering после обслуживания", "Сбой батареи энкодера", "Механическое вмешательство"),
            listOf("Выполнить mastering по осям", "Проверить батареи энкодеров", "Документировать"),
            listOf("diagnostics", "position"), "Без mastering точность и безопасность под вопросом.")),
        Triple(listOf("314", "encoder", "энкодер", "battery"), DiagnosisResult("KUKA 314 — Encoder battery / cable", "high",
            listOf("Разряжена батарея энкодера", "Плохой контакт кабеля", "Повреждение"),
            listOf("Заменить батарею энкодера", "Проверить разъёмы и кабель", "После замены — mastering"),
            listOf("diagnostics", "drives"), "Смотрите детальный код привода.")),
        Triple(listOf("101", "drives", "привод"), DiagnosisResult("KUKA 101 — Drive / axis fault", "high",
            listOf("Перегрузка оси", "Короткое замыкание", "Неисправность привода", "Механический упор"),
            listOf("Проверить нагрузку и кабели", "Диагностика drive", "Сброс после устранения"),
            listOf("diagnostics", "drives"), "Не игнорируйте повторные 101.")),
        Triple(listOf("hot crack", "горячая трещина"), DiagnosisResult("Горячие трещины", "critical",
            listOf("Широкий интервал затвердевания", "Высокий HI / медленное охлаждение", "Неправильный присадочный (Al, Ni)", "Загрязнения S/P"),
            listOf("Снизить HI", "Правильный filler", "Очистка", "Контроль состава"),
            listOf("welding"), "Особенно актуально для Al и некоторых Ni-сплавов."))
    )

    fun diagnose(input: String): List<DiagnosisResult> {
        val q = input.lowercase().trim()
        if (q.isBlank()) return emptyList()
        val results = defectDb.filter { (kw, _) -> kw.any { q.contains(it) } }.map { it.second }
        return results.ifEmpty {
            listOf(DiagnosisResult("Не найдено точного совпадения", "low",
                listOf("Уточните симптом или код (пористость, 310, undercut, трещина…)"),
                listOf("Попробуйте ключевые слова на русском или английском", "Проверьте код сообщения робота"),
                listOf("diagnostics"), "Добавьте больше деталей для точной диагностики."))
        }
    }

    fun updateSm2(quality: Int, ease: Double, interval: Int): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        var newEase = ease + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))
        newEase = newEase.coerceIn(1.3, 2.8)
        val newInterval = when {
            q < 3 -> 1; interval <= 1 -> 1; interval == 2 -> 3
            else -> (interval * newEase).roundToInt().coerceAtLeast(1)
        }
        return newEase to newInterval
    }

    fun adaptiveQuizCount(weakCategories: Set<String>, totalCompleted: Int): Int {
        val base = 8
        val extra = if (weakCategories.isNotEmpty()) 4 else 0
        val progressBonus = if (totalCompleted > 5) 2 else 0
        return (base + extra + progressBonus).coerceIn(5, 15)
    }

    private val quizBank = listOf(
        QuizQuestion("welding", "Какой параметр сильнее всего влияет на тепловой ввод (HI)?", listOf("Ток и скорость", "Только газ", "Только полярность", "Только stick-out"), 0),
        QuizQuestion("welding", "Для дуплекса критичен контроль:", listOf("t8/5", "Только цвета побежалости", "Только тока", "Только газа"), 0),
        QuizQuestion("welding", "Типичная полярность MIG на стали:", listOf("DCEP", "DCEN", "AC always", "Без разницы"), 0),
        QuizQuestion("diagnostics", "Код KUKA 310 обычно связан с:", listOf("Цепью безопасности", "Только энкодером", "Только программой", "Газом"), 0),
        QuizQuestion("diagnostics", "После замены батареи энкодера обычно требуется:", listOf("Mastering", "Только reboot", "Только калибровка TCP", "Ничего"), 0),
        QuizQuestion("position", "Положение PE — это:", listOf("Потолочное", "Нижнее", "Вертикальное вверх", "Горизонтальное"), 0),
        QuizQuestion("program", "При непроваре корня чаще всего нужно:", listOf("Увеличить ток / снизить скорость на корне", "Увеличить скорость", "Убрать газ", "Снизить ток"), 0),
        QuizQuestion("welding", "Подогрев для S690QL обычно:", listOf("Требуется и контролируется по CE/t", "Никогда не нужен", "Только для TIG", "Только зимой"), 0),
        QuizQuestion("welding", "Для алюминия MIG предпочтителен:", listOf("Импульсный режим", "Только spray без импульса", "Короткое замыкание без очистки", "DCEN"), 0),
        QuizQuestion("recovery", "При срабатывании E-Stop первым делом:", listOf("Устранить причину, затем сброс", "Сразу продолжить программу", "Отключить safety", "Игнорировать"), 0),
        QuizQuestion("drives", "Код 314 часто указывает на:", listOf("Батарею/кабель энкодера", "Только программу", "Только газ", "WPS"), 0),
        QuizQuestion("welding", "Шлаковые включения чаще возникают из-за:", listOf("Плохой очистки между проходами", "Слишком низкого тока", "Избытка газа", "Короткого stick-out"), 0),
        QuizQuestion("welding", "Магнитное дутьё можно уменьшить:", listOf("Перестановкой обратного кабеля", "Увеличением тока в 2 раза", "Отключением заземления", "Только AC всегда"), 0),
        QuizQuestion("welding", "t8/5 — это время охлаждения:", listOf("От 800 °C до 500 °C", "От 1000 до 100", "От 500 до 100", "Полного остывания"), 0),
        QuizQuestion("welding", "Для титана критично:", listOf("Полная газовая защита (trailing shield)", "Максимальный HI", "Подогрев 400 °C", "Отсутствие газа"), 0)
    )

    fun generateQuizQuestions(count: Int = 8, weakCategories: Set<String> = emptySet()): List<QuizQuestion> {
        val preferred = if (weakCategories.isNotEmpty()) {
            quizBank.filter { it.procedureId in weakCategories || it.procedureId.contains("weld") }
        } else quizBank
        val pool = (preferred + quizBank).distinctBy { it.question }.shuffled()
        return pool.take(count.coerceIn(3, 15))
    }

    fun generateCertificateText(score: Int, total: Int, name: String = "Сварщик"): String {
        val pct = if (total > 0) (score * 100 / total) else 0
        val level = when {
            pct >= 90 -> "Эксперт"; pct >= 75 -> "Продвинутый"; pct >= 60 -> "Уверенный"; else -> "Базовый"
        }
        return "Сертификат WeldGuide Pro\n$name\nРезультат: $score/$total ($pct%)\nУровень: $level\nДата: ${LocalDate.now()}\n(Учебный модуль, не заменяет официальную квалификацию)"
    }

    private val tips = listOf(
        "Контролируйте stick-out: слишком длинный → нестабильная дуга и пористость.",
        "На вертикали вверх (PF) снижайте ток на 15–20% и используйте короткие валики.",
        "Дуплекс и S690: следите за t8/5 — слишком медленное охлаждение ухудшает свойства.",
        "Перед MIG по алюминию — тщательная очистка оксида и чистый Ar/Ar+He.",
        "Прихватки каждые 100–150 мм сильно снижают деформацию на длинных швах.",
        "Код 310: никогда не обходите safety circuit — найдите реальную причину.",
        "После замены батареи энкодера выполните mastering всех осей.",
        "Межслойная температура для аустенитных нержавеек обычно ≤ 150 °C.",
        "Hardox и высокопрочные: короткие валики, низкий HI, избегайте перегрева.",
        "P91 требует строгого подогрева, контроля t8/5 и последующего PWHT.",
        "На TIG не касайтесь вольфрамом ванны — включения вольфрама.",
        "Симметричная последовательность сварки — лучшая профилактика коробления.",
        "Влажные электроды MMA — частая причина пористости и водорода.",
        "Импульсный MIG на Al даёт меньше брызг и лучше контроль ванны.",
        "Документируйте параметры реального шва — это основа для улучшения WPS."
    )

    fun dailyTip(): String {
        val dayOfYear = LocalDate.now().dayOfYear
        return tips[dayOfYear % tips.size]
    }

    fun nextAction(completedIds: Set<String>, weakCategories: Set<String>): String {
        return when {
            weakCategories.isNotEmpty() -> "Рекомендация: повторите слабые темы (${weakCategories.take(2).joinToString()}) и пройдите квиз."
            completedIds.size < 3 -> "Начните с базовых процедур: положение, программа, сварка."
            completedIds.size < 8 -> "Продолжайте серию — откройте следующую непройденную процедуру."
            else -> "Вы в хорошей форме. Попробуйте калькулятор параметров или диагностику по коду."
        }
    }
}
