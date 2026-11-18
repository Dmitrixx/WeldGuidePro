package com.weldguide.pro.data

// SmartGuide v2026.11.18c — Enhanced AI layer: refined formulas, expanded diagnostics, material-specific HI/gas, better risk & t8/5

import java.time.LocalDateTime
import kotlin.math.*

object SmartGuide {

    data class Material(
        val id: String,
        val nameRu: String,
        val ce: Double = 0.0,
        val thermalConductivity: Double = 1.0,
        val needsPreheatBase: Boolean = false,
        val maxInterpass: Int = 250,
        val notes: String = "",
        val typicalFiller: String = ""
    )

    data class Process(
        val id: String,
        val name: String,
        val kFactor: Double = 0.8,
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
        val suggestedWireDiameter: Double = 1.2,
        val suggestedFiller: String = ""
    )

    data class DiagnosisResult(
        val defect: String,
        val severity: String,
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
        Material("s235", "S235 (конструкционная сталь)", 0.35, typicalFiller = "ER70S-6 / OK 12.51"),
        Material("s275", "S275", 0.38, typicalFiller = "ER70S-6"),
        Material("s355", "S355", 0.45, needsPreheatBase = true, typicalFiller = "ER70S-6"),
        Material("s355j2", "S355J2", 0.42, needsPreheatBase = true, typicalFiller = "ER70S-6"),
        Material("s420", "S420", 0.46, needsPreheatBase = true, typicalFiller = "ER80S-G"),
        Material("s460", "S460", 0.48, needsPreheatBase = true, typicalFiller = "ER80S-G"),
        Material("s690ql", "S690QL", 0.55, needsPreheatBase = true, maxInterpass = 200, typicalFiller = "ER110S-G / спец."),
        Material("hardox400", "Hardox 400", 0.50, needsPreheatBase = true, maxInterpass = 225, typicalFiller = "Спец. для Hardox"),
        Material("hardox450", "Hardox 450", 0.52, needsPreheatBase = true, maxInterpass = 225, typicalFiller = "Спец. для Hardox"),
        Material("hardox500", "Hardox 500", 0.55, needsPreheatBase = true, maxInterpass = 200, typicalFiller = "Спец. для Hardox"),
        Material("p91", "P91 (9Cr-1Mo)", 0.0, needsPreheatBase = true, maxInterpass = 300, notes = "Требует спец. процедуры и PWHT", typicalFiller = "E9015-B9 / ER90S-B9"),
        Material("304", "Нержавеющая 304", thermalConductivity = 0.5, typicalFiller = "ER308L / 308LSi"),
        Material("316", "Нержавеющая 316", thermalConductivity = 0.5, typicalFiller = "ER316L"),
        Material("316l", "Нержавеющая 316L", thermalConductivity = 0.5, typicalFiller = "ER316L"),
        Material("duplex2205", "Duplex 2205", thermalConductivity = 0.6, notes = "Контроль interpass и теплового ввода", typicalFiller = "ER2209"),
        Material("superduplex2507", "Super Duplex 2507", thermalConductivity = 0.6, notes = "Строгий контроль HI и interpass", typicalFiller = "ER2594"),
        Material("castiron", "Чугун", needsPreheatBase = true, notes = "Высокий риск трещин", typicalFiller = "Ni-based / спец."),
        Material("inconel625", "Inconel 625", thermalConductivity = 0.4, notes = "Требует чистоты и контроля подачи", typicalFiller = "ERNiCrMo-3"),
        Material("al", "Алюминий (общий)", thermalConductivity = 4.0, typicalFiller = "ER4043 / ER5356"),
        Material("al5083", "Al 5083", thermalConductivity = 4.0, typicalFiller = "ER5356"),
        Material("al6061", "Al 6061", thermalConductivity = 4.0, typicalFiller = "ER4043 / ER5356"),
        Material("al5754", "Al 5754", thermalConductivity = 4.0, typicalFiller = "ER5356"),
        Material("copper", "Медь", thermalConductivity = 6.0, typicalFiller = "ERCu"),
        Material("mg", "Магний", thermalConductivity = 3.0, notes = "Высокая опасность пожара", typicalFiller = "Спец. Mg-wire"),
        Material("titanium", "Титан", thermalConductivity = 0.3, notes = "Инертная защита обязательна", typicalFiller = "ERTi-2 / спец."),
        Material("s355n", "S355N", 0.43, needsPreheatBase = true, typicalFiller = "ER70S-6"),
        Material("al5052", "Al 5052", thermalConductivity = 4.0, typicalFiller = "ER5356"),
        Material("ss321", "Нержавеющая 321", thermalConductivity = 0.5, typicalFiller = "ER321"),
        Material("mild", "Низкоуглеродистая (mild steel)", 0.28, typicalFiller = "ER70S-6")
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

        var baseCurrent = when (processId) {
            "tig" -> (thicknessMm * 12 + 25).coerceIn(40.0, 220.0)
            "mma" -> (thicknessMm * 15 + 35).coerceIn(50.0, 280.0)
            else -> (thicknessMm * 18 + 30).coerceIn(80.0, 380.0)
        }.toInt()
        // Material conductivity adjustment
        if (mat.thermalConductivity > 3.0) baseCurrent = (baseCurrent * 1.15).toInt()  // Al, Cu
        if (mat.thermalConductivity < 0.5) baseCurrent = (baseCurrent * 0.92).toInt()  // SS, Ni

        if (position in listOf("PE", "PF", "PG")) baseCurrent = (baseCurrent * 0.82).toInt()
        if (position == "PD") baseCurrent = (baseCurrent * 0.88).toInt()
        if (jointType == "fillet") baseCurrent = (baseCurrent * 1.05).toInt()

        var voltage = when (processId) {
            "tig" -> 11.5 + thicknessMm * 0.25
            "mma" -> 19.0 + thicknessMm * 0.35
            else -> 17.5 + thicknessMm * 0.32
        }

        var travelCmMin = when (processId) {
            "tig" -> 10 + (thicknessMm / 3).toInt()
            "mma" -> 12 + (thicknessMm / 2).toInt()
            else -> 20 + (thicknessMm / 1.5).toInt()
        }

        val wfs = if (processId in listOf("mig", "fcaw")) {
            (baseCurrent / 38.0) * (1.2 / wireDiaMm).coerceIn(0.65, 1.6)
        } else null

        val travelMmMin = travelCmMin * 10.0
        val hi = (voltage * baseCurrent * 60.0 * proc.kFactor) / (1000.0 * travelMmMin)

        val preheat = calculatePreheat(mat, thicknessMm, hi)
        val interpass = mat.maxInterpass

        val t85 = estimateT85(thicknessMm, hi, preheat, mat.thermalConductivity)

        val passes = if (multiPass || thicknessMm > 8) maxOf(2, (thicknessMm / 3.5).toInt()) else 1

        val risk = calculateOverallRisk(mat, thicknessMm, hi, position, processId, jointType)

        val notes = mutableListOf<String>()
        if (mat.notes.isNotBlank()) notes += mat.notes
        if (hi > 2.2) notes += "Высокий HI — проверьте допустимый диапазон по WPS"
        if (position in listOf("PE", "PF")) notes += "Потолочное/вертикальное — снизьте ток и контролируйте ванну"
        if (mat.typicalFiller.isNotBlank()) notes += "Рекомендуемый присадочный: ${mat.typicalFiller}"

        val conf = (70 + (if (thicknessMm in 4.0..16.0) 10 else 0) - (if (position in listOf("PE","PG")) 10 else 0)).coerceIn(50, 90)

        return WeldRecommendation(
            currentA = baseCurrent,
            voltageV = (voltage * 10).roundToInt() / 10.0,
            wireFeedMpm = wfs?.let { (it * 10).roundToInt() / 10.0 },
            travelSpeedCmMin = travelCmMin,
            heatInputKjMm = (hi * 100).roundToInt() / 100.0,
            estimatedT85s = (t85 * 10).roundToInt() / 10.0,
            depositionKgH = if (wfs != null) (wfs * wireDiaMm * wireDiaMm * 0.11).roundToInt() / 10.0 else 0.0,
            gasFlowLpm = when (processId) { "tig" -> 8; "fcaw" -> 16; else -> 12 },
            stickOutMm = when (processId) { "mig", "fcaw" -> 12 + (wireDiaMm * 3).toInt(); else -> 0 },
            polarity = proc.defaultPolarity,
            optimalHiRange = "0.7–2.0 кДж/мм (ориентировочно)",
            preheatTempC = preheat,
            preheatNote = if (preheat > 0) "Рекомендуется подогрев ≈ $preheat °C" else "Подогрев обычно не требуется",
            interpassMaxC = interpass,
            suggestedPasses = passes,
            riskScore = risk,
            confidence = conf,
            multiPassAdvice = if (passes > 1) "Многопроходная: контролируйте interpass и очистку" else "Однопроходная возможна",
            notes = notes,
            suggestedWireDiameter = suggestedWireDiameter(thicknessMm, processId),
            suggestedFiller = mat.typicalFiller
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
        val optCurrent = (base.currentA * 0.90).toInt()
        val optTravel = (base.travelSpeedCmMin * 1.20).toInt()
        val optVoltage = base.voltageV * 0.97
        val travelMmMin = optTravel * 10.0
        val optHi = (optVoltage * optCurrent * 60.0 * (processes.find { it.id == processId }?.kFactor ?: 0.8)) / (1000.0 * travelMmMin)

        return base.copy(
            currentA = optCurrent,
            voltageV = (optVoltage * 10).roundToInt() / 10.0,
            travelSpeedCmMin = optTravel,
            heatInputKjMm = (optHi * 100).roundToInt() / 100.0,
            riskScore = (base.riskScore * 0.70).toInt().coerceAtLeast(12),
            optimized = true,
            notes = base.notes + "Оптимизировано: снижен HI и риск (учебный helper)"
        )
    }

    private fun calculatePreheat(mat: Material, thickness: Double, hi: Double): Int {
        if (!mat.needsPreheatBase && thickness < 18 && mat.ce < 0.38) return 0
        var temp = 0
        if (mat.ce > 0.38) temp += ((mat.ce - 0.38) * 450).toInt()
        if (thickness > 12) temp += ((thickness - 12) * 5).toInt()
        if (hi > 1.8) temp += 25
        if (mat.id.contains("hardox") || mat.id.contains("s690")) temp += 30
        return temp.coerceIn(0, 280)
    }

    private fun estimateT85(thickness: Double, hi: Double, preheat: Int, conductivity: Double): Double {
        val base = 3.5 + hi * 2.8 - (thickness * 0.04) + (preheat / 40.0)
        return (base / conductivity.coerceAtLeast(0.25)).coerceIn(1.8, 30.0)
    }

    private fun calculateOverallRisk(mat: Material, thickness: Double, hi: Double, position: String, process: String, joint: String): Int {
        var risk = 18
        risk += (mat.ce * 45).toInt()
        if (thickness > 16) risk += 12
        if (hi > 2.2) risk += 18
        if (position in listOf("PE", "PF", "PG")) risk += 14
        if (joint == "fillet" && thickness > 10) risk += 8
        if (mat.id.contains("hardox") || mat.id.contains("s690") || mat.id == "p91" || mat.id == "titanium" || mat.id == "superduplex2507") risk += 22
        if (process == "mma" && thickness > 15) risk += 6
        return risk.coerceIn(5, 95)
    }

    fun suggestedWireDiameter(thickness: Double, process: String): Double {
        return when {
            thickness < 2.5 -> 0.8
            thickness < 5 -> 1.0
            thickness < 10 -> 1.2
            thickness < 20 -> 1.6
            else -> 2.0
        }
    }

    fun diagnose(query: String): List<DiagnosisResult> {
        val q = query.lowercase()
        val results = mutableListOf<DiagnosisResult>()

        if (q.contains("порист") || q.contains("porosity")) {
            results += DiagnosisResult("Пористость", "medium",
                listOf("Загрязнение", "Недостаточная защита газом", "Влага", "Длинный stick-out", "Неправильный газ", "Сквозняк"),
                listOf("Очистить поверхность", "Проверить расход и чистоту газа", "Укоротить stick-out", "Прогреть при необходимости", "Проверить сквозняк"),
                "Пористость часто связана с защитой ванны и чистотой.")
        }
        if (q.contains("подрез") || q.contains("undercut")) {
            results += DiagnosisResult("Подрез", "medium",
                listOf("Слишком высокий ток", "Неправильный угол", "Высокая скорость", "Неправильная техника"),
                listOf("Снизить ток", "Скорректировать угол горелки", "Замедлить скорость", "Практиковать технику"),
                "Подрез ослабляет сечение.")
        }
        if (q.contains("трещ") || q.contains("crack")) {
            results += DiagnosisResult("Трещины", "high",
                listOf("Высокий CE", "Недостаточный подогрев", "Высокий HI", "Водород", "Быстрое охлаждение"),
                listOf("Проверить подогрев", "Контролировать HI", "Использовать низководородные материалы", "Замедлить охлаждение"),
                "Трещины — критический дефект. Остановите работу и проверьте WPS.")
        }
        if (q.contains("непровар") || q.contains("lack of fusion") || q.contains("lof")) {
            results += DiagnosisResult("Непровар / Lack of Fusion", "high",
                listOf("Низкий ток", "Неправильный угол", "Загрязнение", "Слишком высокая скорость"),
                listOf("Увеличить ток", "Скорректировать угол", "Очистить", "Замедлить"),
                "Непровар критичен для прочности.")
        }
        if (q.contains("310") || q.contains("код 310")) {
            results += DiagnosisResult("KUKA код 310", "medium",
                listOf("Проблема с приводами / безопасностью", "E-STOP", "Enabling"),
                listOf("Проверить E-STOP", "Проверить enabling", "Перезапустить приводы", "Проверить цепь безопасности"),
                "Обратитесь к документации KUKA. Не игнорируйте коды безопасности.")
        }
        if (q.contains("106") || q.contains("код 106")) {
            results += DiagnosisResult("KUKA код 106", "low",
                listOf("Проблема с приводами", "Перегрев / ошибка оси"),
                listOf("Проверить диагностику приводов", "Перезапустить", "Проверить кабели"),
                "См. документацию KUKA по коду 106.")
        }
        if (q.contains("брызг") || q.contains("spatter")) {
            results += DiagnosisResult("Брызги", "low",
                listOf("Высокий ток", "Неправильный газ", "Длинный stick-out", "Загрязнение"),
                listOf("Снизить ток/напряжение", "Проверить газ", "Укоротить stick-out", "Очистить"),
                "Брызги снижают эффективность и требуют очистки.")
        }
        if (q.contains("шлак") || q.contains("slag")) {
            results += DiagnosisResult("Шлаковые включения", "medium",
                listOf("Недостаточная очистка", "Неправильный угол", "Высокая скорость"),
                listOf("Тщательная очистка между проходами", "Скорректировать угол", "Замедлить"),
                "Шлак критичен для многопроходных швов.")
        }
        if (q.contains("прожог") || q.contains("burn") || q.contains("burn-through")) {
            results += DiagnosisResult("Прожог", "high",
                listOf("Высокий ток", "Низкая скорость", "Тонкий материал", "Большой gap"),
                listOf("Снизить ток", "Увеличить скорость", "Использовать backing", "Контролировать gap"),
                "Прожог ослабляет соединение.")
        }
        if (q.contains("вольфрам") || q.contains("tungsten")) {
            results += DiagnosisResult("Вольфрамовые включения (TIG)", "medium",
                listOf("Контакт электрода с ванной", "Неправильная заточка", "Высокий ток"),
                listOf("Не касаться ванны", "Правильная заточка", "Снизить ток"),
                "Вольфрам — серьёзный дефект в TIG.")
        }

        if (results.isEmpty()) {
            results += DiagnosisResult("Общая диагностика", "low",
                listOf("Уточните симптом"),
                listOf("Опишите дефект подробнее", "Проверьте параметры по калькулятору", "Проверьте WPS"),
                "Используйте ключевые слова: пористость, подрез, трещина, непровар, 310, 106...")
        }

        return results
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Всегда проверяйте зону перед движением робота в T1.",
            "Для Hardox и S690 контролируйте подогрев и interpass строго.",
            "В потолочном положении снижайте ток на 10–15%.",
            "Super Duplex требует низкого HI и строгого контроля interpass.",
            "Inconel 625 чувствителен к загрязнениям — тщательная очистка обязательна.",
            "Для алюминия используйте правильную полярность и чистый газ.",
            "Перед многопроходной сваркой очищайте каждый проход.",
            "Проверяйте расход газа перед началом работы."
        )
        return tips[LocalDateTime.now().dayOfYear % tips.size]
    }

    fun nextAction(completedIds: Set<String>, weakCategories: Set<String>): String {
        if (weakCategories.isNotEmpty()) return "Повторите процедуры из слабых категорий: ${weakCategories.joinToString()}"
        if (completedIds.size < 3) return "Начните с обзора пульта KCP и режимов."
        if (completedIds.size < 8) return "Продолжайте изучение процедур сварки."
        return "Отлично! Повторяйте слабые места и пройдите квиз."
    }

    fun generateQuizQuestions(count: Int = 5): List<QuizQuestion> {
        val pool = listOf(
            QuizQuestion("Что делает enabling switch в режиме T1?", listOf("Включает приводы", "Разрешает движение в центральном положении", "Аварийный стоп"), 1, "kcp-overview"),
            QuizQuestion("В каком режиме enabling не требуется?", listOf("T1", "T2", "AUT"), 2, "mode-switch"),
            QuizQuestion("Для чего нужен подогрев на высокоуглеродистых сталях?", listOf("Увеличить скорость", "Снизить риск трещин", "Улучшить внешний вид"), 1, "calculator"),
            QuizQuestion("Что означает HI?", listOf("Тепловой ввод", "Скорость подачи", "Диаметр проволоки"), 0, "calculator"),
            QuizQuestion("Какой газ чаще используют для нержавеющей MIG?", listOf("CO2", "Ar + CO2 / Ar + O2", "Ацетилен"), 1, "calculator"),
            QuizQuestion("Что важно для Duplex сталей?", listOf("Высокий HI", "Контроль interpass и низкий HI", "Быстрое охлаждение"), 1, "calculator"),
            QuizQuestion("В каком режиме скорость ограничена для безопасности?", listOf("AUT", "T1", "EXT"), 1, "mode-switch"),
            QuizQuestion("Что делать при коде 310?", listOf("Игнорировать", "Проверить безопасность и документацию", "Увеличить скорость"), 1, "diagnostics"),
            QuizQuestion("Для чего нужен stick-out контроль в MIG?", listOf("Красота", "Защита ванны и стабильность дуги", "Скорость"), 1, "calculator")
        )
        return pool.shuffled().take(count.coerceAtMost(pool.size))
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val level = when {
            completedIds.size > 12 && score * 100 / total.coerceAtLeast(1) > 85 -> "Продвинутый"
            completedIds.size > 6 -> "Средний"
            else -> "Начальный"
        }
        return "Уровень: $level · Пройдено процедур: ${completedIds.size} · Стрик: $streak дн. · Квиз: $score/$total"
    }

    fun updateSm2(quality: Int, ease: Double, interval: Int): Pair<Double, Int> {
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
