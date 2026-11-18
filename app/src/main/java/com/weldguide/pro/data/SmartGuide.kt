package com.weldguide.pro.data

import java.time.LocalDateTime
import kotlin.math.*

object SmartGuide {

    data class Material(
        val id: String,
        val nameRu: String,
        val ce: Double = 0.0,          // Carbon equivalent approx
        val thermalConductivity: Double = 1.0, // relative
        val needsPreheatBase: Boolean = false,
        val maxInterpass: Int = 250,
        val notes: String = ""
    )

    data class Process(
        val id: String,
        val name: String,
        val kFactor: Double = 0.8,     // EN 1011 thermal efficiency
        val defaultPolarity: String = "DC+"
    )

    data class WeldRecommendation(
        val currentA: Int,
        val voltageV: Double,
        val wireFeedMpm: Double?,
        val travelSpeedCmMin: Int,
        val heatInputKjMm: Double,
        val estimatedT85s: Double,
        val depositionKgH: Double,
        val gasFlowLpm: Int,
        val stickOutMm: Int,
        val polarity: String,
        val optimalHiRange: String,
        val preheatTempC: Int,
        val preheatNote: String,
        val interpassMaxC: Int,
        val suggestedPasses: Int,
        val riskScore: Int,
        val confidence: Int,
        val multiPassAdvice: String,
        val notes: List<String>,
        val optimized: Boolean = false,
        val suggestedWireDiameter: Double = 1.2
    )

    data class DiagnosisResult(
        val defect: String,
        val severity: String,          // low / medium / high / critical
        val probableCauses: List<String>,
        val checklist: List<String>,
        val tip: String
    )

    data class CalcEntry(
        val timestamp: LocalDateTime,
        val materialId: String,
        val thickness: Double,
        val process: String,
        val hi: Double,
        val risk: Int,
        val note: String
    )

    data class QuizQuestion(
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val procedureId: String
    )

    val materials = listOf(
        Material("s235", "S235 (конструкционная сталь)", 0.35),
        Material("s355", "S355", 0.45, needsPreheatBase = true),
        Material("s355j2", "S355J2", 0.42, needsPreheatBase = true),
        Material("s460", "S460", 0.48, needsPreheatBase = true),
        Material("s690ql", "S690QL", 0.55, needsPreheatBase = true, maxInterpass = 200),
        Material("hardox400", "Hardox 400", 0.50, needsPreheatBase = true, maxInterpass = 225),
        Material("hardox450", "Hardox 450", 0.52, needsPreheatBase = true, maxInterpass = 225),
        Material("hardox500", "Hardox 500", 0.55, needsPreheatBase = true, maxInterpass = 200),
        Material("p91", "P91 (9Cr-1Mo)", 0.0, needsPreheatBase = true, maxInterpass = 300, notes = "Требует спец. процедуры и PWHT"),
        Material("304", "Нержавеющая 304", thermalConductivity = 0.5),
        Material("316", "Нержавеющая 316", thermalConductivity = 0.5),
        Material("316l", "Нержавеющая 316L", thermalConductivity = 0.5),
        Material("duplex2205", "Duplex 2205", thermalConductivity = 0.6, notes = "Контроль interpass и теплового ввода"),
        Material("superduplex2507", "Super Duplex 2507", thermalConductivity = 0.6, notes = "Строгий контроль HI и interpass"),
        Material("castiron", "Чугун", needsPreheatBase = true, notes = "Высокий риск трещин"),
        Material("inconel625", "Inconel 625", thermalConductivity = 0.4, notes = "Требует чистоты и контроля подачи"),
        Material("al", "Алюминий (общий)", thermalConductivity = 4.0),
        Material("al5083", "Al 5083", thermalConductivity = 4.0),
        Material("al6061", "Al 6061", thermalConductivity = 4.0),
        Material("al5754", "Al 5754", thermalConductivity = 4.0),
        Material("copper", "Медь", thermalConductivity = 6.0),
        Material("mg", "Магний", thermalConductivity = 3.0, notes = "Высокая опасность пожара"),
        Material("titanium", "Титан", thermalConductivity = 0.3, notes = "Инертная защита обязательна")
    )

    val processes = listOf(
        Process("mig", "MIG/MAG", 0.8, "DC+"),
        Process("tig", "TIG", 0.6, "DC-"),
        Process("fcaw", "FCAW", 0.8, "DC+"),
        Process("mma", "MMA (Stick)", 0.8, "DC+ / AC")
    )

    fun positionNames() = listOf(
        "PA" to "PA (нижнее)",
        "PB" to "PB (горизонтальное)",
        "PC" to "PC (горизонтальное верт.)",
        "PD" to "PD (потолочное гориз.)",
        "PE" to "PE (потолочное)",
        "PF" to "PF (вертикальное снизу вверх)",
        "PG" to "PG (вертикальное сверху вниз)"
    )

    fun jointNames() = listOf(
        "butt" to "Стыковое",
        "fillet" to "Тавровое (fillet)",
        "lap" to "Нахлёсточное"
    )

    fun recommendParameters(
        thicknessMm: Double,
        processId: String,
        materialId: String,
        position: String,
        jointType: String,
        wireDiaMm: Double = 1.2,
        multiPass: Boolean = false
    ): WeldRecommendation {
        val mat = materials.find { it.id == materialId } ?: materials.first()
        val proc = processes.find { it.id == processId } ?: processes.first()

        // Base current roughly proportional to thickness and process
        var baseCurrent = when (processId) {
            "tig" -> (thicknessMm * 12).coerceIn(40.0, 180.0)
            "mma" -> (thicknessMm * 15).coerceIn(60.0, 220.0)
            else -> (thicknessMm * 18).coerceIn(80.0, 320.0)
        }.toInt()

        // Position adjustments
        if (position in listOf("PE", "PF", "PG")) baseCurrent = (baseCurrent * 0.85).toInt()
        if (position == "PD") baseCurrent = (baseCurrent * 0.9).toInt()

        var voltage = when (processId) {
            "tig" -> 12.0 + thicknessMm * 0.3
            "mma" -> 20.0 + thicknessMm * 0.4
            else -> 18.0 + thicknessMm * 0.35
        }

        var travelCmMin = when (processId) {
            "tig" -> 12
            "mma" -> 15
            else -> 25 + (thicknessMm / 2).toInt()
        }

        // Wire feed approx for MIG/FCAW
        val wfs = if (processId in listOf("mig", "fcaw")) {
            (baseCurrent / 40.0) * (1.2 / wireDiaMm).coerceIn(0.7, 1.5)
        } else null

        // Heat input kJ/mm (approx, k factor)
        val travelMmMin = travelCmMin * 10.0
        val hi = (voltage * baseCurrent * 60.0 * proc.kFactor) / (1000.0 * travelMmMin)

        // Preheat
        val preheat = calculatePreheat(mat, thicknessMm, hi)
        val interpass = mat.maxInterpass

        // t8/5 rough estimate (simplified)
        val t85 = estimateT85(thicknessMm, hi, preheat, mat.thermalConductivity)

        // Passes
        val passes = if (multiPass || thicknessMm > 10) maxOf(2, (thicknessMm / 4.0).toInt()) else 1

        val risk = calculateOverallRisk(mat, thicknessMm, hi, position, processId)

        val notes = mutableListOf<String>()
        if (mat.notes.isNotBlank()) notes += mat.notes
        if (hi > 2.5) notes += "Высокий HI — проверьте допустимый диапазон по WPS"
        if (position in listOf("PE", "PF")) notes += "Потолочное/вертикальное — снизьте ток и контролируйте ванну"

        return WeldRecommendation(
            currentA = baseCurrent,
            voltageV = (voltage * 10).roundToInt() / 10.0,
            wireFeedMpm = wfs?.let { (it * 10).roundToInt() / 10.0 },
            travelSpeedCmMin = travelCmMin,
            heatInputKjMm = (hi * 100).roundToInt() / 100.0,
            estimatedT85s = (t85 * 10).roundToInt() / 10.0,
            depositionKgH = if (wfs != null) (wfs * wireDiaMm * wireDiaMm * 0.12).roundToInt() / 10.0 else 0.0,
            gasFlowLpm = when (processId) { "tig" -> 8; "fcaw" -> 18; else -> 14 },
            stickOutMm = when (processId) { "mig", "fcaw" -> 15; else -> 0 },
            polarity = proc.defaultPolarity,
            optimalHiRange = "0.8–2.2 кДж/мм (ориентировочно)",
            preheatTempC = preheat,
            preheatNote = if (preheat > 0) "Рекомендуется подогрев ≈ $preheat °C" else "Подогрев обычно не требуется",
            interpassMaxC = interpass,
            suggestedPasses = passes,
            riskScore = risk,
            confidence = 75,
            multiPassAdvice = if (passes > 1) "Многопроходная: контролируйте interpass и очистку" else "Однопроходная возможна",
            notes = notes,
            suggestedWireDiameter = suggestedWireDiameter(thicknessMm, processId)
        )
    }

    fun optimizeRecommendation(
        thicknessMm: Double,
        processId: String,
        materialId: String,
        position: String,
        jointType: String,
        wireDiaMm: Double = 1.2,
        multiPass: Boolean = false
    ): WeldRecommendation {
        val base = recommendParameters(thicknessMm, processId, materialId, position, jointType, wireDiaMm, multiPass)
        // Simple optimization: slightly lower current, higher travel speed to reduce HI and risk
        val optCurrent = (base.currentA * 0.92).toInt()
        val optTravel = (base.travelSpeedCmMin * 1.15).toInt()
        val optHi = base.heatInputKjMm * 0.85

        return base.copy(
            currentA = optCurrent,
            travelSpeedCmMin = optTravel,
            heatInputKjMm = (optHi * 100).roundToInt() / 100.0,
            riskScore = (base.riskScore * 0.75).toInt().coerceAtLeast(15),
            optimized = true,
            notes = base.notes + "Оптимизировано: снижен HI и риск (учебный helper)"
        )
    }

    private fun calculatePreheat(mat: Material, thickness: Double, hi: Double): Int {
        if (!mat.needsPreheatBase && thickness < 20 && mat.ce < 0.4) return 0
        var temp = 0
        if (mat.ce > 0.4) temp += ((mat.ce - 0.4) * 400).toInt()
        if (thickness > 15) temp += ((thickness - 15) * 4).toInt()
        if (hi > 2.0) temp += 20
        return temp.coerceIn(0, 250)
    }

    private fun estimateT85(thickness: Double, hi: Double, preheat: Int, conductivity: Double): Double {
        val base = 4.0 + hi * 2.5 - (thickness * 0.05) + (preheat / 50.0)
        return (base / conductivity.coerceAtLeast(0.3)).coerceIn(2.0, 25.0)
    }

    private fun calculateOverallRisk(mat: Material, thickness: Double, hi: Double, position: String, process: String): Int {
        var risk = 20
        risk += (mat.ce * 40).toInt()
        if (thickness > 20) risk += 15
        if (hi > 2.5) risk += 20
        if (position in listOf("PE", "PF", "PG")) risk += 15
        if (mat.id.contains("hardox") || mat.id.contains("s690") || mat.id == "p91" || mat.id == "titanium") risk += 20
        return risk.coerceIn(5, 95)
    }

    fun suggestedWireDiameter(thickness: Double, process: String): Double {
        return when {
            thickness < 3 -> 0.8
            thickness < 6 -> 1.0
            thickness < 12 -> 1.2
            else -> 1.6
        }
    }

    fun diagnose(query: String): List<DiagnosisResult> {
        val q = query.lowercase()
        val results = mutableListOf<DiagnosisResult>()

        if (q.contains("порист") || q.contains("porosity")) {
            results += DiagnosisResult(
                "Пористость",
                "medium",
                listOf("Загрязнение", "Недостаточная защита газом", "Влага", "Длинный stick-out", "Неправильный газ"),
                listOf("Очистить поверхность", "Проверить расход и чистоту газа", "Укоротить stick-out", "Прогреть при необходимости"),
                "Пористость часто связана с защитой ванны и чистотой."
            )
        }
        if (q.contains("подрез") || q.contains("undercut")) {
            results += DiagnosisResult(
                "Подрез",
                "medium",
                listOf("Слишком высокий ток", "Неправильный угол", "Высокая скорость"),
                listOf("Снизить ток", "Скорректировать угол горелки", "Замедлить скорость"),
                "Подрез ослабляет сечение."
            )
        }
        if (q.contains("трещ") || q.contains("crack")) {
            results += DiagnosisResult(
                "Трещины",
                "high",
                listOf("Высокий CE", "Недостаточный подогрев", "Высокий HI", "Водород"),
                listOf("Проверить подогрев", "Контролировать HI", "Использовать низководородные материалы"),
                "Трещины — критический дефект. Остановите работу и проверьте WPS."
            )
        }
        if (q.contains("310") || q.contains("код 310")) {
            results += DiagnosisResult(
                "KUKA код 310",
                "medium",
                listOf("Проблема с приводами / безопасностью"),
                listOf("Проверить E-STOP", "Проверить enabling", "Перезапустить приводы"),
                "Обратитесь к документации KUKA."
            )
        }

        if (results.isEmpty()) {
            results += DiagnosisResult(
                "Общая диагностика",
                "low",
                listOf("Уточните симптом"),
                listOf("Опишите дефект подробнее", "Проверьте параметры по калькулятору"),
                "Используйте ключевые слова: пористость, подрез, трещина, 310, undercut..."
            )
        }

        return results
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Всегда проверяйте зону перед движением робота в T1.",
            "Для Hardox и S690 контролируйте подогрев и interpass строго.",
            "В потолочном положении снижайте ток на 10–15%.",
            "Super Duplex требует низкого HI и строгого контроля interpass.",
            "Inconel 625 чувствителен к загрязнениям — тщательная очистка обязательна."
        )
        return tips[LocalDateTime.now().dayOfYear % tips.size]
    }

    fun nextAction(completedIds: Set<String>, weakCategories: Set<String>): String {
        if (weakCategories.isNotEmpty()) return "Повторите процедуры из слабых категорий: ${weakCategories.joinToString()}"
        if (completedIds.size < 3) return "Начните с обзора пульта KCP и режимов."
        return "Продолжайте изучение следующих процедур или пройдите квиз."
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weak: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = 5 + completedIds.size / 2
        return if (weak.isNotEmpty() || (lastTotal > 0 && lastScore * 100 / lastTotal < 70)) base + 3 else base.coerceIn(5, 15)
    }

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        val pool = listOf(
            QuizQuestion("Что делает enabling switch в режиме T1?", listOf("Включает приводы", "Разрешает движение в центральном положении", "Аварийный стоп"), 1, "kcp-overview"),
            QuizQuestion("В каком режиме enabling не требуется?", listOf("T1", "T2", "AUT"), 2, "mode-switch"),
            QuizQuestion("Для чего нужен подогрев на высокоуглеродистых сталях?", listOf("Увеличить скорость", "Снизить риск трещин", "Улучшить внешний вид"), 1, "calculator"),
            QuizQuestion("Что означает HI?", listOf("Тепловой ввод", "Скорость подачи", "Диаметр проволоки"), 0, "calculator"),
            QuizQuestion("Какой газ чаще используют для нержавеющей MIG?", listOf("CO2", "Ar + CO2 / Ar + O2", "Ацетилен"), 1, "calculator")
        )
        return pool.shuffled().take(count.coerceAtMost(pool.size))
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val level = when {
            completedIds.size > 10 && score * 100 / total.coerceAtLeast(1) > 80 -> "Продвинутый"
            completedIds.size > 5 -> "Средний"
            else -> "Начальный"
        }
        return "Уровень: $level · Пройдено процедур: ${completedIds.size} · Стрик: $streak дн. · Квиз: $score/$total"
    }

    fun updateSm2(quality: Int, ease: Double, interval: Int): Pair<Double, Int> {
        // Simplified SM-2
        val newEase = (ease + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02))).coerceAtLeast(1.3)
        val newInterval = when (quality) {
            in 0..2 -> 1
            3 -> interval
            else -> (interval * newEase).toInt().coerceAtLeast(1)
        }
        return newEase to newInterval
    }

    fun related(procedureId: String): List<String> {
        return when (procedureId) {
            "kcp-overview" -> listOf("mode-switch", "keypad-numpad")
            "mode-switch" -> listOf("kcp-overview")
            else -> emptyList()
        }
    }
}
