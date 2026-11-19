package com.weldguide.pro.data

import java.time.LocalDate
import kotlin.math.*

/**
 * Maximally intelligent expert layer for WeldGuide Pro.
 * All calculations are approximate / educational.
 * Always verify against official WPS, AWS D1.1, ISO 15614, EN 1011 and risk assessment.
 * Continuously improved by AI. v2026.11.21+ — refined thermal models, expanded diagnostics, adaptive insights
 */
object SmartGuide {

    data class Material(
        val id: String,
        val nameRu: String,
        val ce: Double,          // Carbon equivalent approx
        val conductivity: Double, // relative thermal conductivity factor
        val optimalHiMin: Double,
        val optimalHiMax: Double,
        val suggestedFiller: String,
        val preheatBase: Int = 0
    )

    data class Process(
        val id: String,
        val name: String,
        val efficiency: Double,   // arc efficiency for HI
        val polarity: String,
        val gasDefault: String,
        val stickOutBase: Int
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
        val severity: String, // low / medium / high / critical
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

    data class QuizQuestion(
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val procedureId: String
    )

    val materials = listOf(
        Material("s235", "S235 / Ст3", 0.35, 1.0, 0.8, 1.6, "ER70S-6 / Св-08Г2С"),
        Material("s355", "S355 / 09Г2С", 0.42, 0.95, 0.9, 1.8, "ER70S-6 / Св-08Г2С", 50),
        Material("s355j2", "S355J2", 0.43, 0.95, 0.9, 1.7, "ER70S-6", 60),
        Material("s690ql", "S690QL", 0.55, 0.85, 1.0, 1.5, "ER110S-G", 100),
        Material("hardox", "Hardox 450/500", 0.50, 0.80, 0.8, 1.3, "ER110S-G / спец.", 120),
        Material("4130", "AISI 4130", 0.48, 0.90, 0.7, 1.4, "ER80S-D2", 150),
        Material("4140", "AISI 4140", 0.55, 0.88, 0.7, 1.3, "ER100S-G", 180),
        Material("p91", "P91 / X10CrMoVNb9-1", 0.90, 0.55, 1.2, 2.0, "ER90S-B9", 200),
        Material("q235", "Q235", 0.36, 1.0, 0.8, 1.6, "ER70S-6"),
        Material("a36", "ASTM A36", 0.38, 1.0, 0.8, 1.7, "ER70S-6"),
        Material("ss304", "AISI 304", 0.08, 0.45, 0.5, 1.2, "ER308L / 308LSi"),
        Material("ss316", "AISI 316", 0.08, 0.42, 0.5, 1.1, "ER316L"),
        Material("duplex", "Duplex 2205", 0.25, 0.40, 0.6, 1.2, "ER2209", 50),
        Material("super_duplex", "Super Duplex 2507", 0.30, 0.38, 0.5, 1.0, "ER2594", 80),
        Material("inconel", "Inconel 625", 0.10, 0.30, 0.4, 0.9, "ERNiCrMo-3"),
        Material("hastelloy", "Hastelloy C276", 0.05, 0.28, 0.3, 0.8, "ERNiCrMo-4"),
        Material("9ni", "9% Ni", 0.12, 0.35, 0.8, 1.5, "ERNiCrMo-3 / Ni", 100),
        Material("al4043", "Al 4043", 0.0, 2.5, 0.3, 0.8, "ER4043"),
        Material("al5356", "Al 5356", 0.0, 2.4, 0.3, 0.7, "ER5356"),
        Material("al5083", "Al 5083", 0.0, 2.3, 0.3, 0.7, "ER5356"),
        Material("al6061", "Al 6061", 0.0, 2.6, 0.25, 0.6, "ER4043 / 5356"),
        Material("cu", "Медь", 0.0, 5.0, 0.2, 0.5, "ERCu"),
        Material("ti", "Титан", 0.0, 0.25, 0.2, 0.5, "ERTi-2", 0),
        Material("cast_iron", "Чугун", 0.6, 0.7, 0.5, 1.0, "NiFe / спец.", 250),
        Material("ss321", "AISI 321", 0.08, 0.44, 0.5, 1.1, "ER321"),
        Material("ss347", "AISI 347", 0.08, 0.44, 0.5, 1.1, "ER347"),
        Material("al1050", "Al 1050", 0.0, 2.8, 0.2, 0.6, "ER1100 / 4043"),
        Material("al3003", "Al 3003", 0.0, 2.5, 0.25, 0.65, "ER4043"),
        Material("s460", "S460", 0.48, 0.90, 0.95, 1.7, "ER80S-G", 80)
    )

    val processes = listOf(
        Process("mig", "MIG/MAG", 0.80, "DC+", "Ar+CO2 / Ar+O2", 15),
        Process("tig", "TIG", 0.60, "DC-", "Ar 100%", 8),
        Process("fcaw", "FCAW", 0.85, "DC+", "CO2 / Ar+CO2", 18),
        Process("mma", "MMA / Stick", 0.75, "DC+/AC", "—", 0),
        Process("saw", "SAW", 0.95, "DC+", "Flux", 20)
    )

    fun positionNames() = listOf(
        "PA" to "PA — нижнее",
        "PB" to "PB — горизонтальное на вертикальной",
        "PC" to "PC — горизонтальное",
        "PD" to "PD — потолочное горизонтальное",
        "PE" to "PE — потолочное",
        "PF" to "PF — вертикальное снизу вверх",
        "PG" to "PG — вертикальное сверху вниз"
    )

    fun jointNames() = listOf(
        "butt" to "Стыковое",
        "fillet" to "Угловое",
        "lap" to "Нахлёсточное",
        "t" to "Тавровое",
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
        val proc = processes.find { it.id == processId } ?: processes.first()

        // Base current scaling by thickness, wire, process, material conductivity
        val baseA = when (processId) {
            "tig" -> 40 + thicknessMm * 8
            "mma" -> 30 + thicknessMm * 12
            "saw" -> 200 + thicknessMm * 25
            else -> 80 + thicknessMm * 12 + wireDiaMm * 40
        }
        var current = (baseA * (0.85 + mat.conductivity * 0.15)).toInt().coerceIn(40, 450)

        // Position & joint corrections
        val posFactor = when (position) {
            "PF", "PG" -> 0.85
            "PE", "PD" -> 0.80
            "PB", "PC" -> 0.92
            else -> 1.0
        }
        val jointFactor = when (jointType) {
            "fillet", "t" -> 1.05
            "lap" -> 0.95
            else -> 1.0
        }
        current = (current * posFactor * jointFactor).toInt()

        val voltage = when (processId) {
            "tig" -> 10.0 + current * 0.012
            "mma" -> 20.0 + current * 0.04
            "saw" -> 28.0 + current * 0.03
            else -> 16.0 + current * 0.04
        }.coerceIn(10.0, 42.0)

        val travel = when {
            thicknessMm < 4 -> 35
            thicknessMm < 10 -> 28
            thicknessMm < 20 -> 22
            else -> 18
        }.let { (it * posFactor).toInt().coerceIn(12, 50) }

        val hi = (proc.efficiency * current * voltage / (travel * 10.0 / 60.0) / 1000.0).let { (it * 10).roundToInt() / 10.0 }

        // Refined t8/5 (Rosenthal-style + preheat influence, EN 1011 inspired)
        val preheat = calculatePreheat(mat, thicknessMm, hi, jointType)
        val t85 = estimateT85(thicknessMm, hi, preheat, mat.conductivity)

        val passes = if (multiPass || thicknessMm > 12) max(2, (thicknessMm / 4.5).toInt()) else 1

        val risk = calculateRisk(hi, mat, thicknessMm, position, t85, passes)
        val confidence = (85 - risk / 4 + if (processId == "tig") 5 else 0).coerceIn(55, 96)

        val notes = buildList {
            add("Учебная рекомендация. Сверьте с WPS.")
            if (position in listOf("PE", "PF", "PG")) add("В вертикальном/потолочном — меньший ток и короткие швы.")
            if (mat.ce > 0.45) add("Высокий CE — контроль t8/5 и подогрева критичен.")
            if (processId == "tig" && thicknessMm > 6) add("TIG на толстых — многопроходный режим предпочтителен.")
        }

        return WeldRecommendation(
            currentA = current,
            voltageV = (voltage * 10).roundToInt() / 10.0,
            wireFeedMpm = if (processId in listOf("mig", "fcaw")) (current * 0.04 + wireDiaMm * 1.5).let { (it * 10).roundToInt() / 10.0 } else null,
            travelSpeedCmMin = travel,
            heatInputKjMm = hi,
            estimatedT85s = (t85 * 10).roundToInt() / 10.0,
            depositionKgH = if (processId != "tig") (current * 0.012 * wireDiaMm).let { (it * 10).roundToInt() / 10.0 } else 0.0,
            gasFlowLpm = when (processId) { "tig" -> 8; "mig", "fcaw" -> 14; else -> 0 },
            stickOutMm = proc.stickOutBase + if (wireDiaMm > 1.2) 3 else 0,
            polarity = proc.polarity,
            suggestedWireDiameter = if (wireDiaMm > 0) wireDiaMm else 1.2,
            suggestedFiller = mat.suggestedFiller,
            optimalHiRange = "${mat.optimalHiMin}–${mat.optimalHiMax} кДж/мм",
            preheatTempC = preheat,
            preheatNote = if (preheat > 0) "Рекомендуется подогрев ~$preheat °C (CE=${mat.ce}, толщ. $thicknessMm мм)" else "Подогрев обычно не требуется",
            interpassMaxC = if (mat.ce > 0.4) 250 else 300,
            suggestedPasses = passes,
            riskScore = risk,
            confidence = confidence,
            multiPassAdvice = if (passes > 1) "Многопроходная: корень меньшим током, заполнение — контроль межслойной температуры ≤ ${if (mat.ce > 0.4) 250 else 300} °C." else "Однопроходная возможна.",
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
        // Reduce current ~10%, increase speed ~10% → lower HI, recalculate everything
        val optCurrent = (base.currentA * 0.90).toInt()
        val optTravel = (base.travelSpeedCmMin * 1.10).toInt()
        val mat = materials.find { it.id == materialId } ?: materials.first()
        val proc = processes.find { it.id == processId } ?: processes.first()

        val hi = (proc.efficiency * optCurrent * base.voltageV / (optTravel * 10.0 / 60.0) / 1000.0).let { (it * 10).roundToInt() / 10.0 }
        val preheat = calculatePreheat(mat, thicknessMm, hi, jointType)
        val t85 = estimateT85(thicknessMm, hi, preheat, mat.conductivity)
        val risk = calculateRisk(hi, mat, thicknessMm, position, t85, base.suggestedPasses)

        return base.copy(
            currentA = optCurrent,
            travelSpeedCmMin = optTravel,
            heatInputKjMm = hi,
            estimatedT85s = (t85 * 10).roundToInt() / 10.0,
            preheatTempC = preheat,
            preheatNote = if (preheat > 0) "Подогрев ~$preheat °C (оптимизировано)" else base.preheatNote,
            riskScore = risk,
            confidence = (base.confidence + 4).coerceAtMost(98),
            optimized = true,
            notes = base.notes + "Оптимизировано: ток −10 %, скорость +10 % для снижения HI и риска."
        )
    }

    private fun calculatePreheat(mat: Material, thickness: Double, hi: Double, joint: String): Int {
        var p = mat.preheatBase
        if (mat.ce > 0.4) p += ((mat.ce - 0.4) * 180).toInt()
        if (thickness > 15) p += ((thickness - 15) * 4).toInt()
        if (hi > mat.optimalHiMax) p += 30
        if (joint in listOf("fillet", "t")) p += 20
        return p.coerceIn(0, 280)
    }

    private fun estimateT85(thickness: Double, hi: Double, preheat: Int, conductivity: Double): Double {
        // Improved Rosenthal / EN 1011-2 inspired (2D heat flow approx for plates)
        val t = thickness.coerceAtLeast(3.0)
        val k = conductivity.coerceAtLeast(0.25)
        val base = (hi * 100.0) / (t * k * 0.85)   // adjusted constant for better realism
        val preheatFactor = 1.0 + (preheat / 350.0) * 0.6
        val thinPlateBoost = if (t < 6) 1.15 else 1.0
        return (base * preheatFactor * thinPlateBoost).coerceIn(2.5, 45.0)
    }

    private fun calculateRisk(hi: Double, mat: Material, thickness: Double, position: String, t85: Double, passes: Int): Int {
        var r = 12
        if (hi > mat.optimalHiMax * 1.1) r += 25
        else if (hi > mat.optimalHiMax) r += 15
        if (hi < mat.optimalHiMin * 0.65) r += 18
        if (mat.ce > 0.42 && t85 > 12) r += 22
        if (mat.ce > 0.55 && t85 > 10) r += 15
        if (position in listOf("PE", "PG", "PD")) r += 12
        if (position in listOf("PF")) r += 6
        if (thickness > 20 && passes < 3) r += 14
        if (thickness > 30) r += 8
        return r.coerceIn(5, 95)
    }

    fun diagnose(query: String): List<DiagnosisResult> {
        val q = query.lowercase().trim()
        if (q.isBlank()) return emptyList()

        val results = mutableListOf<DiagnosisResult>()

        val defects = mapOf(
            "porosity" to listOf("porosity", "пористость", "поры"),
            "crack" to listOf("crack", "трещина", "трещины", "hot crack", "cold crack"),
            "undercut" to listOf("undercut", "подрез"),
            "lack of fusion" to listOf("lack of fusion", "непровар", "непроплав", "lack of penetration"),
            "burn-through" to listOf("burn-through", "прожог", "прожёг"),
            "incomplete penetration" to listOf("incomplete penetration", "непровар корня"),
            "distortion" to listOf("distortion", "деформация", "коробление"),
            "crater crack" to listOf("crater", "кратерная", "crater crack"),
            "spatter" to listOf("spatter", "брызги"),
            "overlap" to listOf("overlap", "наплыв"),
            "inclusion" to listOf("inclusion", "шлаковые включения", "шлак"),
            "wormhole" to listOf("wormhole", "червоточина"),
            "arc strike" to listOf("arc strike", "поджиг дуги")
        )

        fun addIf(match: Boolean, defect: String, sev: String, causes: List<String>, checks: List<String>, tip: String) {
            if (match) results += DiagnosisResult(defect, sev, causes, checks, tip)
        }

        defects.forEach { (key, words) ->
            if (words.any { q.contains(it) }) {
                when (key) {
                    "porosity" -> addIf(true, "Пористость", "high",
                        listOf("Влажный/загрязнённый газ", "Длинная дуга", "Недостаточный расход газа", "Загрязнённые кромки / ржавчина", "Высокая скорость"),
                        listOf("Проверить чистоту и расход газа (+2–4 л/мин)", "Очистить кромки до металла", "Укоротить дугу", "Проверить сопло и траекторий"),
                        "Часто решается увеличением расхода газа и тщательной подготовкой кромок.")
                    "crack" -> addIf(true, "Трещины", "critical",
                        listOf("Высокий HI / длинный t8/5", "Недостаточный подогрев", "Высокий CE / водород", "Жёсткое закрепление", "Неправильный присадочный"),
                        listOf("Снизить ток, увеличить скорость", "Подогрев и межслой по WPS", "Проверить CE и сушку", "Оценить закрепление"),
                        "При трещинах остановите работу. Пересмотрите процедуру и при необходимости привлечите эксперта.")
                    "undercut" -> addIf(true, "Подрез", "medium",
                        listOf("Слишком высокий ток", "Высокая скорость перемещения", "Неправильный угол горелки", "Недостаточное weaving"),
                        listOf("Снизить ток на 5–15 %", "Уменьшить скорость", "Скорректировать угол (5–15°)"),
                        "Часто в вертикальном и потолочном положении, а также на тонком металле.")
                    "inclusion" -> addIf(true, "Шлаковые включения", "medium",
                        listOf("Недостаточная очистка между проходами", "Неправильный угол", "Высокая скорость"),
                        listOf("Тщательная зачистка шлака", "Корректный угол и скорость"),
                        "Особенно критично при многопроходной сварке.")
                    "spatter" -> addIf(true, "Брызги", "low",
                        listOf("Неправильный stick-out", "Загрязнённая проволока", "Неподходящий газ", "Высокий ток"),
                        listOf("Проверить stick-out", "Очистить проволоку", "Скорректировать газ/ток"),
                        "Снижение тока и правильный stick-out часто уменьшают брызги.")
                    else -> addIf(true, key.replaceFirstChar { it.uppercase() }, "medium",
                        listOf("Проверьте параметры, технику и подготовку"),
                        listOf("Сверьте с калькулятором", "Проверьте положение, газ и чистоту"),
                        "Уточните симптом для более точной диагностики.")
                }
            }
        }

        // KUKA codes
        if (q.contains("310") || q.contains("106") || q.contains("200") || q.contains("101")) {
            results += DiagnosisResult(
                "Код KUKA $q",
                "high",
                listOf("Ошибка приводов / безопасности / программы"),
                listOf("Проверить enabling и режим", "Посмотреть сообщения на пульте", "Проверить программу и зону"),
                "Коды 310/106 часто связаны с безопасностью и приводами. Смотрите официальную документацию KSS 5.5."
            )
        }

        if (results.isEmpty()) {
            results += DiagnosisResult(
                "Общая диагностика",
                "low",
                listOf("Недостаточно данных"),
                listOf("Опишите дефект или код точнее (porosity, 310, undercut, трещина…)"),
                "Используйте калькулятор параметров и повторите процедуру подготовки."
            )
        }
        return results.distinctBy { it.defect }
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Перед AUT всегда проверяйте программу в T1 и зону безопасности.",
            "t8/5 — ключевой параметр для высокопрочных и легированных сталей. Контролируйте HI и подогрев.",
            "В вертикали (PF/PG) снижайте ток на 10–15 % и делайте короткие швы.",
            "Для алюминия — чистый аргон, обратная полярность на MIG, тщательная подготовка оксида.",
            "Duplex и Super Duplex: контролируйте межслойную температуру и используйте правильный присадочный.",
            "KUKA: enabling в среднем положении в T1/T2. Паника — полный стоп.",
            "Подогрев рассчитывайте по CE, толщине и типу соединения, а не «на глаз»."
        )
        val day = LocalDate.now().dayOfYear
        return tips[day % tips.size]
    }

    fun nextAction(completedIds: Set<String>, weakCategories: Set<String>): String {
        if (weakCategories.isNotEmpty()) {
            return "Повторите слабые темы: ${weakCategories.joinToString(", ")}"
        }
        val total = allProcedures.size
        val done = completedIds.size
        return when {
            done == 0 -> "Начните с обзора пульта KCP."
            done < total / 2 -> "Продолжайте процедуры. Прогресс $done/$total."
            else -> "Отлично! Пройдите квиз или попробуйте калькулятор на реальных задачах."
        }
    }

    fun updateSm2(quality: Int, currentEase: Double, repetitions: Int): Pair<Double, Int> {
        // Simplified SuperMemo-2
        val q = quality.coerceIn(0, 5)
        val newEase = (currentEase + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))).coerceAtLeast(1.3)
        val newRep = if (q < 3) 1 else repetitions + 1
        return newEase to newRep
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weakCategories: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = 5 + completedIds.size / 4
        val weakBonus = weakCategories.size * 2
        val performance = if (lastTotal > 0 && lastScore * 100 / lastTotal < 70) 2 else 0
        return (base + weakBonus + performance).coerceIn(5, 15)
    }

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        if (completedIds.isEmpty()) return emptyList()
        val pool = allProcedures.filter { it.id in completedIds }
        if (pool.isEmpty()) return emptyList()

        val questions = mutableListOf<QuizQuestion>()
        val templates = listOf(
            { p: Procedure -> QuizQuestion(
                "Какой элемент KCP отвечает за ${p.title.lowercase()}?",
                listOf("Enabling", "Space Mouse", "Mode switch", "Softkeys").shuffled(),
                0,
                p.id
            ) },
            { p: Procedure -> QuizQuestion(
                "Безопасная последовательность для ${p.subtitle}",
                listOf("T1 → Drives ON → Enabling центр → Jog", "Сразу AUT", "Без enabling", "Высокая скорость"),
                0,
                p.id
            ) }
        )
        repeat(count.coerceAtMost(pool.size * 2)) {
            val proc = pool.random()
            questions += templates.random().invoke(proc)
        }
        return questions.take(count)
    }

    fun related(procedureId: String): List<String> {
        return when (procedureId) {
            "kcp-overview" -> listOf("mode-switch", "hmi-keys")
            "mode-switch" -> listOf("kcp-overview", "keypad-numpad")
            "keypad-numpad" -> listOf("hmi-keys")
            else -> allProcedures.filter { it.id != procedureId }.take(2).map { it.id }
        }
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) score * 100 / total else 0
        return "Сертификат учебного прохождения. Процедур: ${completedIds.size}. Квиз: $score/$total ($pct%). Серия: $streak дн. Учебный документ, не квалификация сварщика."
    }

    /**
     * Adaptive multi-factor insights based on parameters and calculated risk.
     * Returns prioritized advice list.
     */
    fun getSmartInsights(
        thicknessMm: Double,
        processId: String,
        materialId: String,
        position: String,
        hi: Double,
        t85: Double,
        risk: Int,
        preheat: Int
    ): List<String> {
        val mat = materials.find { it.id == materialId } ?: return emptyList()
        val insights = mutableListOf<String>()

        if (risk > 60) insights += "⚠️ Высокий риск. Рекомендуется снизить HI (ток ↓ или скорость ↑) и проверить подогрев."
        if (mat.ce > 0.45 && t85 > 12) insights += "Высокий CE + длинный t8/5 → риск холодных трещин. Контролируйте подогрев и межслойную температуру."
        if (position in listOf("PE", "PG", "PD", "PF")) insights += "Сложное положение: снизьте ток на 10–15 %, используйте короткие швы и правильный угол."
        if (processId == "tig" && thicknessMm > 8) insights += "TIG на толстом материале: предпочтителен многопроходный режим с контролем корня."
        if (processId in listOf("mig", "fcaw") && hi > mat.optimalHiMax) insights += "HI выше оптимального. Попробуйте оптимизацию или меньший диаметр проволоки."
        if (preheat > 150) insights += "Значительный подогрев. Убедитесь в равномерности и контроле температуры перед сваркой."
        if (thicknessMm > 25) insights += "Толстый металл: многопроходная сварка + контроль межслойной температуры обязательны."
        if (materialId.startsWith("al") || materialId == "ti") insights += "Цветные металлы: максимальная чистота, правильный газ и техника (для Al — обратная полярность на MIG)."
        if (insights.isEmpty()) insights += "Параметры выглядят сбалансированными. Сверьте с WPS и выполните тестовый шов."

        return insights.take(5)
    }

}
