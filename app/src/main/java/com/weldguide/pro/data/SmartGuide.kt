package com.weldguide.pro.data

import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.abs
import kotlin.math.min

data class WeldParams(
    val process: String,
    val currentA: String,
    val voltageV: String,
    val gas: String,
    val wireSpeed: String,
    val notes: String,
    val heatInputNote: String,
    val travelSpeedNote: String,
    val stickOutNote: String,
    val gasFlowNote: String,
    val polarityNote: String,
    val adjustmentHint: String,
    val pulseNote: String,
    val confidence: String,
    val multiPassNote: String = "",
    val optimizationTips: String = "",
    val riskScore: Int = 0,
    val efficiencyNote: String = "",
    val preheatNote: String = "",
    val goalApplied: String = ""
)

data class DiagnosisResult(
    val severity: String,
    val confidence: Int,
    val likelyCauses: List<String>,
    val checks: List<String>,
    val recommendedFix: String,
    val relatedProcedures: List<String> = emptyList()
)

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val procedureId: String
)

object SmartGuide {
    fun updateSm2(currentEase: Double, quality: Int): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        val newEase = max(1.3, currentEase + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)))
        val interval = when {
            q < 3 -> 1
            q == 3 -> (newEase).roundToInt().coerceAtLeast(1)
            q == 4 -> (newEase * 1.5).roundToInt().coerceAtLeast(2)
            else -> (newEase * 2.2).roundToInt().coerceAtLeast(3)
        }
        return newEase to interval
    }

    private val relatedMap = mapOf(
        "kcp-overview" to listOf("mode-switch", "hmi-keys", "keypad-numpad"),
        "mode-switch" to listOf("kcp-overview", "hmi-keys"),
        "keypad-numpad" to listOf("kcp-overview", "hmi-keys"),
        "hmi-keys" to listOf("kcp-overview", "mode-switch"),
        "welding-basics" to listOf("mig-params", "tig-params"),
        "defects" to listOf("diagnostics", "gas-flow")
    )

    fun related(procedureId: String): List<String> =
        relatedMap[procedureId] ?: allProcedures
            .filter { it.category == allProcedures.find { p -> p.id == procedureId }?.category && it.id != procedureId }
            .take(3).map { it.id }

    private val synonyms = mapOf(
        "black screen" to listOf("чёрный экран", "нет изображения", "black", "дисплей"),
        "wire stick" to listOf("прилипание", "wire stick", "stick", "прилип"),
        "arc blow" to listOf("магнитное дутьё", "arc blow", "дутьё"),
        "porosity" to listOf("пористость", "porosity", "pores", "поры"),
        "tcp" to listOf("tcp", "tool center point", "тсп", "точка инструмента"),
        "e-stop" to listOf("e-stop", "аварийный", "грибок", "аварийка"),
        "undercut" to listOf("подрез", "undercut"),
        "crack" to listOf("трещина", "crack", "cold crack", "hot crack", "трещины"),
        "spatter" to listOf("брызги", "spatter", "разбрызгивание"),
        "incomplete" to listOf("непровар", "incomplete fusion", "lack of fusion", "непроплавление"),
        "burn" to listOf("прожог", "burn-through", "прожег"),
        "wire feed" to listOf("подача проволоки", "wire feed", "feeder"),
        "distortion" to listOf("деформация", "distortion", "warpage", "коробление"),
        "slag" to listOf("шлак", "slag", "inclusion", "включение"),
        "arc unstable" to listOf("нестабильная дуга", "arc instability", "unstable"),
        "mastering" to listOf("mastering", "мастеринг", "106", "ось"),
        "encoder" to listOf("encoder", "энкодер", "battery", "314", "батарея"),
        "collision" to listOf("collision", "столкновение", "collision detection"),
        "lack of fusion" to listOf("непровар", "непроплавление", "lack of fusion", "incomplete"),
        "overlap" to listOf("наплыв", "overlap", "наплывы"),
        "monel" to listOf("monel", "монель"),
        "distortion" to listOf("деформация", "distortion", "warpage", "коробление")
    )

    fun search(query: String): List<Procedure> {
        if (query.isBlank()) return emptyList()
        val q = query.lowercase().trim()
        val expanded = synonyms.entries.flatMap { (k, v) -> if (q.contains(k) || v.any { it in q }) listOf(k) + v else emptyList() } + listOf(q)
        return allProcedures.filter { proc ->
            val text = (proc.title + " " + proc.subtitle + " " + proc.category + " " + proc.steps.joinToString(" ") { it.title + " " + it.text + " " + it.checks.joinToString(" ") }).lowercase()
            expanded.any { term -> text.contains(term) }
        }.sortedByDescending { proc ->
            var score = 0
            if (proc.title.lowercase().contains(q)) score += 10
            if (proc.subtitle.lowercase().contains(q)) score += 5
            if (proc.category.lowercase().contains(q)) score += 3
            score
        }
    }

    fun nextBestAction(completedIds: Set<String>, weakCategories: Set<String>, lastReviewed: Map<String, Long>, streak: Int, easeFactors: Map<String, Double>, quizHistory: List<Pair<Int, Int>>): String {
        val today = java.time.LocalDate.now().toEpochDay()
        val recentQuizAvg = if (quizHistory.isNotEmpty()) quizHistory.takeLast(5).map { it.first.toDouble() / it.second.coerceAtLeast(1) }.average() else 1.0
        val candidates = allProcedures.filter { it.id !in completedIds || (easeFactors[it.id] ?: 2.5) < 2.2 }
        val pick = candidates.filter { it.category in weakCategories }.minByOrNull { lastReviewed[it.id] ?: 0L }
            ?: candidates.filter { (lastReviewed[it.id] ?: 0L) < today - (if (recentQuizAvg < 0.65) 1 else if (recentQuizAvg < 0.8) 2 else 4) }.minByOrNull { lastReviewed[it.id] ?: 0L }
            ?: candidates.minByOrNull { lastReviewed[it.id] ?: 0L }
            ?: allProcedures.firstOrNull()
        val hint = when {
            streak >= 30 -> "Легендарная серия $streak дней! Ты мастер обучения. "
            streak >= 21 -> "Невероятная серия $streak дней! Продолжай. "
            streak >= 14 -> "Выдающаяся серия $streak дней! "
            streak >= 7 -> "Отличная серия $streak дней! "
            recentQuizAvg < 0.55 -> "Сильно рекомендую повторить слабые темы. "
            recentQuizAvg < 0.75 -> "Рекомендую повторить слабые темы. "
            else -> ""
        }
        return if (pick != null) "${hint}Рекомендую: «${pick.title}» (${pick.category})" else "Начни с обзора пульта KCP"
    }

    private val tips = listOf(
        "В T1 enabling всегда в центральном положении.",
        "Перед AUT проверь программу в T1.",
        "TCP проверяй после смены горелки или инструмента.",
        "Для алюминия — push-техника, чистый газ Ar, короткий stick-out.",
        "Оцинковка: риск пористости и токсичных паров — проветривание обязательно.",
        "Heat input по EN 1011: кДж/мм = (U×I×60)/(1000×скорость см/мин) × efficiency.",
        "Тонкий металл (<2 мм): снижай ток, используй pulse или увеличь скорость.",
        "Для вертикали и overhead снижай ток на 10-20%.",
        "Проверяй расход газа перед сваркой — 12-18 л/мин для MIG.",
        "Мульти-пасс: первый проход на меньшем токе для корня, последующие выше.",
        "Для меди используй He или Ar-He смеси для лучшей теплопроводности.",
        "Титан требует чистого Ar и защиты корня.",
        "Всегда проверяй stick-out перед стартом дуги.",
        "После смены наконечника проверь TCP.",
        "Для толстого металла (>10 мм) рассмотри преднагрев 50-150°C в зависимости от материала.",
        "Интерпасс температура не должна превышать 150-250°C для большинства сталей.",
        "Для алюминия используй push-технику и чистый Ar/He.",
        "Проверяй чистоту поверхности перед сваркой — масло, ржавчина вызывают пористость.",
        "Для thick sections (>8 мм) рассчитывай multi-pass и контролируй HI <2.5 кДж/мм.",
        "Pulse mode снижает тепловую нагрузку на тонкий металл и out-of-position.",
        "Inconel: низкий HI, чистый Ar/He, строгий контроль interpass <150°C.",
        "Латунь (brass): риск испарения Zn — вентиляция, низкий ток, короткий arc.",
        "Между проходами очищай шлак/оксиды — иначе пористость и непровар.",
        "Stick-out >20 мм повышает риск нестабильной дуги и брызг.",
        "Высокоскоростная сварка: увеличь WFS и ток, следи за проваром корня.",
        "Monel/Hastelloy: низкий HI, чистый Ar, контроль interpass <150°C.",
        "Для min_distortion: чередуй стороны, используй backstep или skip welding.",
        "Проверяй качество газа — влага вызывает пористость даже на стали.",
        "TCP калибровка: после любой смены горелки или удара.",
        "Для тонкого алюминия: pulse + push, stick-out 10 мм, чистый Ar.",
        "Цирконий/тантал: чистый Ar/He, минимальный HI, защита корня, interpass <100°C.",
        "Для min_porosity: сухой газ, очистка, короткий stick-out, pulse, контроль влажности.",
        "Холодные трещины: преднагрев + низкий HI + контроль водорода (сухой электрод/проволока).",
        "Горячие трещины: снижай скорость, увеличь ток слегка, контролируй состав.",
        "Для SAW: флюс сухой, ток выше, контроль HI критичен для толстых сечений.",
        "Адаптивный режим: после низкого квиза (<60%) повторяй слабые категории чаще.",
        "TCP: 4-точечная или 6-точечная калибровка после любой смены инструмента.",
        "Для overhead: ↓ток 25-30%, короткие проходы, контроль ванны.",
        "Медь: He-смеси или чистый He для лучшей теплоотдачи, высокий ток."
    )

    fun dailyTip(streak: Int, weakCategories: Set<String>): String {
        val base = tips[(streak + weakCategories.hashCode()).absoluteValue % tips.size]
        return if (weakCategories.isNotEmpty()) "$base (фокус: ${weakCategories.joinToString()})" else base
    }

    fun optimizeForGoal(
        material: String,
        process: String,
        thickness: Double,
        wireDia: Double,
        position: String,
        jointType: String,
        goal: String = "none"
    ): WeldParams {
        val base = recommendWeldParams(material, process, thickness, wireDia, position, jointType)
        val g = goal.lowercase().trim()
        if (g.isEmpty() || g == "none") return base.copy(goalApplied = "стандарт")

        fun midAmp(s: String): Int {
            val nums = Regex("""(\d+)""").findAll(s).map { it.groupValues[1].toInt() }.toList()
            return if (nums.size >= 2) (nums[0] + nums[1]) / 2 else nums.firstOrNull() ?: 100
        }
        val mid = midAmp(base.currentA)
        val proc = process.uppercase()

        return when (g) {
            "min_hi", "min_heat", "low_hi" -> {
                val newAmp = (mid * 0.88).roundToInt().coerceIn(25, 450)
                val ampMin = (newAmp * 0.78).roundToInt()
                val ampMax = (newAmp * 1.12).roundToInt()
                val speedBoost = 12
                base.copy(
                    currentA = "$ampMin–$ampMax A",
                    travelSpeedNote = base.travelSpeedNote.replace(Regex("""(\d+)–(\d+)""")) {
                        val a = it.groupValues[1].toInt() + speedBoost
                        val b = it.groupValues[2].toInt() + speedBoost
                        "$a–$b"
                    },
                    optimizationTips = (base.optimizationTips + " Цель min_HI: ток −12%, скорость +~12%, предпочтительно pulse.").trim(),
                    notes = base.notes + " Оптимизация: минимальный heat input.",
                    riskScore = min(95, base.riskScore + 5),
                    goalApplied = "min_HI (↓ток, ↑скорость)"
                )
            }
            "max_speed", "high_speed", "productivity" -> {
                val newAmp = (mid * 1.12).roundToInt().coerceIn(30, 500)
                val ampMin = (newAmp * 0.85).roundToInt()
                val ampMax = (newAmp * 1.15).roundToInt()
                base.copy(
                    currentA = "$ampMin–$ampMax A",
                    travelSpeedNote = base.travelSpeedNote.replace(Regex("""(\d+)–(\d+)""")) {
                        val a = (it.groupValues[1].toInt() * 1.18).roundToInt()
                        val b = (it.groupValues[2].toInt() * 1.18).roundToInt()
                        "$a–$b"
                    },
                    wireSpeed = when {
                        wireDia <= 0.8 -> "5–8 м/мин"
                        wireDia <= 1.0 -> "7–12 м/мин"
                        wireDia <= 1.2 -> "9–15 м/мин"
                        else -> "11–18 м/мин"
                    },
                    optimizationTips = (base.optimizationTips + " Цель max_speed: ↑ток/WFS, следи за проваром и подрезом.").trim(),
                    notes = base.notes + " Оптимизация: максимальная скорость.",
                    riskScore = min(95, base.riskScore + 8),
                    goalApplied = "max_speed (↑ток/WFS)"
                )
            }
            "min_spatter", "low_spatter" -> {
                val newAmp = (mid * 0.92).roundToInt().coerceIn(25, 450)
                val ampMin = (newAmp * 0.8).roundToInt()
                val ampMax = (newAmp * 1.1).roundToInt()
                base.copy(
                    currentA = "$ampMin–$ampMax A",
                    polarityNote = if (proc == "TIG") "DCEN (DC-)" else "DCEP + pulse preferred",
                    pulseNote = "Обязательно pulse / short-circuit для min_spatter",
                    stickOutNote = if (proc == "TIG") "3–6 мм" else "8–12 мм (короткий stick-out)",
                    gasFlowNote = "14–20 л/мин, стабильный поток без сквозняков",
                    optimizationTips = (base.optimizationTips + " Цель min_spatter: pulse, короткий stick-out, стабильный газ, ток чуть ниже.").trim(),
                    notes = base.notes + " Оптимизация: минимум брызг.",
                    riskScore = max(5, base.riskScore - 6),
                    goalApplied = "min_spatter (pulse + short stick-out)"
                )
            }
            "root_pass", "root", "корень" -> {
                val newAmp = (mid * 0.72).roundToInt().coerceIn(25, 350)
                val ampMin = (newAmp * 0.85).roundToInt()
                val ampMax = (newAmp * 1.1).roundToInt()
                base.copy(
                    currentA = "$ampMin–$ampMax A",
                    multiPassNote = "Root pass: ток ≈${newAmp}A. После корня — заполнение ${(mid * 1.05).roundToInt()}A, cap ${(mid * 0.95).roundToInt()}A. Очистка между проходами обязательна.",
                    travelSpeedNote = base.travelSpeedNote.replace(Regex("""(\d+)–(\d+)""")) {
                        val a = (it.groupValues[1].toInt() * 0.85).roundToInt()
                        val b = (it.groupValues[2].toInt() * 0.9).roundToInt()
                        "$a–$b"
                    },
                    optimizationTips = (base.optimizationTips + " Цель root_pass: ↓ток, контроль ванны, ключ — провар корня без прожога.").trim(),
                    notes = base.notes + " Оптимизация: корневой проход.",
                    riskScore = min(95, base.riskScore + 4),
                    goalApplied = "root_pass (↓ток, контроль ванны)"
                )
            }
            "min_distortion", "low_distortion", "деформация" -> {
                val newAmp = (mid * 0.85).roundToInt().coerceIn(25, 400)
                val ampMin = (newAmp * 0.8).roundToInt()
                val ampMax = (newAmp * 1.1).roundToInt()
                base.copy(
                    currentA = "$ampMin–$ampMax A",
                    travelSpeedNote = base.travelSpeedNote.replace(Regex("""(\d+)–(\d+)""")) {
                        val a = (it.groupValues[1].toInt() * 1.1).roundToInt()
                        val b = (it.groupValues[2].toInt() * 1.1).roundToInt()
                        "$a–$b"
                    },
                    multiPassNote = if (base.multiPassNote.isNotBlank()) base.multiPassNote + " Для min_distortion: балансируй последовательность, больше проходов меньшим током." else "Используй multi-pass с низким HI.",
                    optimizationTips = (base.optimizationTips + " Цель min_distortion: ↓ток, ↑скорость, симметричная последовательность, прихватки, контроль interpass.").trim(),
                    notes = base.notes + " Оптимизация: минимальная деформация.",
                    riskScore = max(5, base.riskScore - 4),
                    goalApplied = "min_distortion (↓ток, баланс)"
                )
            }
            "min_porosity", "low_porosity", "пористость" -> {
                val newAmp = (mid * 0.90).roundToInt().coerceIn(25, 450)
                val ampMin = (newAmp * 0.82).roundToInt()
                val ampMax = (newAmp * 1.08).roundToInt()
                base.copy(
                    currentA = "$ampMin–$ampMax A",
                    gasFlowNote = "16–22 л/мин, сухой газ, без сквозняков",
                    stickOutNote = if (proc == "TIG") "3–5 мм" else "8–12 мм",
                    pulseNote = "Pulse preferred для min_porosity",
                    optimizationTips = (base.optimizationTips + " Цель min_porosity: сухой чистый газ, короткий stick-out, pulse, тщательная очистка поверхности и межпроходная.").trim(),
                    notes = base.notes + " Оптимизация: минимальная пористость.",
                    riskScore = max(5, base.riskScore - 8),
                    goalApplied = "min_porosity (сухой газ + pulse)"
                )
            }
            else -> base.copy(goalApplied = "стандарт ($goal)")
        }
    }

    fun recommendWeldParams(material: String, process: String, thickness: Double, wireDia: Double, position: String, jointType: String): WeldParams {
        val mat = material.lowercase()
        val proc = process.uppercase()
        val thickCorr = when {
            thickness < 0.8 -> 0.5
            thickness < 1.2 -> 0.65
            thickness < 2.0 -> 0.8
            thickness < 4.0 -> 0.95
            thickness > 20.0 -> 1.35
            thickness > 16.0 -> 1.25
            thickness > 10.0 -> 1.15
            else -> 1.0
        }
        val posCorr = when (position.lowercase()) {
            "overhead" -> 0.7
            "vertical" -> 0.8
            "horizontal" -> 0.9
            else -> 1.0
        }
        val jointCorr = when (jointType.lowercase()) {
            "fillet" -> 1.2
            "lap" -> 1.08
            "corner" -> 1.1
            else -> 1.0
        }
        val wireCorr = when {
            wireDia <= 0.6 -> 0.85
            wireDia <= 0.8 -> 0.9
            wireDia >= 1.6 -> 1.15
            wireDia >= 1.2 -> 1.05
            else -> 1.0
        }
        val ampPerMm = when {
            mat.contains("al") || mat.contains("алюм") -> 45.0
            mat.contains("stainless") || mat.contains("нерж") -> 33.0
            mat.contains("duplex") -> 31.0
            mat.contains("hsla") || mat.contains("hs") -> 39.0
            mat.contains("galvan") || mat.contains("цинк") -> 35.0
            mat.contains("cast") || mat.contains("чугун") -> 28.0
            mat.contains("copper") || mat.contains("медь") -> 48.0
            mat.contains("titanium") || mat.contains("титан") -> 29.0
            mat.contains("nickel") || mat.contains("никел") -> 36.0
            mat.contains("magnesium") || mat.contains("магний") -> 42.0
            mat.contains("inconel") || mat.contains("инконель") -> 32.0
            mat.contains("brass") || mat.contains("латунь") || mat.contains("латун") -> 34.0
            mat.contains("monel") -> 35.0
            mat.contains("hastelloy") -> 33.0
            mat.contains("carbon") || mat.contains("mild") || mat.contains("углерод") -> 38.0
            mat.contains("tool") || mat.contains("инструмент") -> 30.0
            mat.contains("zircon") || mat.contains("цирконий") -> 27.0
            mat.contains("tantalum") || mat.contains("тантал") -> 26.0
            mat.contains("cobalt") || mat.contains("кобальт") -> 34.0
            mat.contains("superalloy") -> 31.0
            else -> 37.0
        }
        val baseAmp = (thickness * ampPerMm * thickCorr * posCorr * jointCorr * wireCorr).roundToInt().coerceIn(25, 500)
        val ampMin = (baseAmp * 0.75).roundToInt()
        val ampMax = (baseAmp * 1.25).roundToInt()
        val voltBase = when (proc) {
            "TIG" -> 10.0 + thickness * 0.7
            "SAW" -> 22.0 + thickness * 0.4
            else -> 16.0 + thickness * 0.55
        }
        val volt = "${(voltBase * 0.85).roundToInt()}–${(voltBase * 1.15).roundToInt()} V"
        val gas = when {
            mat.contains("al") || mat.contains("алюм") -> "Ar или Ar-He"
            mat.contains("stainless") || mat.contains("нерж") || mat.contains("duplex") || mat.contains("inconel") || mat.contains("hastelloy") || mat.contains("monel") || mat.contains("zircon") || mat.contains("tantalum") -> "Ar или Ar-He"
            mat.contains("titanium") || mat.contains("титан") -> "Чистый Ar (защита корня)"
            mat.contains("copper") || mat.contains("медь") || mat.contains("brass") -> "Ar-He или He"
            else -> "Ar-CO2 80/20 или Ar-O2"
        }
        val wireSpeed = when {
            wireDia <= 0.8 -> "4–7 м/мин"
            wireDia <= 1.0 -> "6–10 м/мин"
            wireDia <= 1.2 -> "8–14 м/мин"
            else -> "10–16 м/мин"
        }
        val travelSpeed = when {
            thickness < 2.0 -> 35
            thickness < 5.0 -> 25
            thickness > 12.0 -> 18
            else -> 28
        }
        val efficiency = when (proc) {
            "TIG" -> 0.55
            "FCAW" -> 0.82
            "SAW" -> 0.95
            else -> 0.78
        }
        val hi = (voltBase * baseAmp * 60 * efficiency) / (1000 * travelSpeed)
        val issues = mutableListOf<String>()
        var risk = 20
        if (hi > 2.5) { issues += "высокий heat input"; risk += 10 }
        if (position != "flat") { issues += "out-of-position"; risk += 8 }
        if (mat.contains("galvan") || mat.contains("brass")) { issues += "риск паров/пористости"; risk += 12 }
        if (thickness < 1.5) { issues += "риск прожога"; risk += 10 }
        val confidence = when {
            thickness in 2.5..7.0 && !mat.contains("galvan") && !mat.contains("titanium") && !mat.contains("cast") && !mat.contains("inconel") && position == "flat" && proc == "MIG" -> "96%"
            thickness in 1.5..10.0 -> "90%"
            else -> "78%"
        }
        val multiPass = if (thickness > 5.0) "Рекомендуется ${((thickness / 3.2).roundToInt().coerceAtLeast(2))} прохода: корень ${(baseAmp * 0.72).roundToInt()}A, заполнение ${(baseAmp * 1.08).roundToInt()}A, cap ${(baseAmp * 0.95).roundToInt()}A." else "Однопроходный обычно достаточен для этой толщины."
        val optTips = mutableListOf<String>()
        if (hi > 2.0) optTips += "Высокий HI — увеличь travel speed на 10-15% или снизь ток на 10%."
        if (thickness < 2.0) optTips += "Используй pulse mode (peak/background) для контроля ванны и снижения прожога."
        if (position != "flat") optTips += "Снизь скорость на 8-12% и ток на 5-10% для лучшего провара в позиции."
        if (thickness > 6.0) optTips += "Контролируй interpass temp <200°C (сталь) / <150°C (нерж/Inconel)."
        if (mat.contains("al")) optTips += "Push technique, короткий stick-out 10-12 мм, чистая поверхность."
        if (mat.contains("inconel")) optTips += "Inconel: минимальный HI, чистый газ, interpass <150°C."
        if (mat.contains("brass") || mat.contains("латунь")) optTips += "Латунь: вентиляция, низкий ток, короткий arc — Zn испаряется."
        if (mat.contains("zircon") || mat.contains("tantalum")) optTips += "Цирконий/тантал: максимальная чистота, защита корня, низкий HI."
        val preheat = when {
            mat.contains("cast") || mat.contains("чугун") -> "Преднагрев 200-350°C + медленное охлаждение"
            thickness > 12.0 && (mat.contains("hsla") || mat.contains("steel")) -> "Преднагрев 80-150°C рекомендуется для снижения трещин"
            mat.contains("titanium") -> "Преднагрев не требуется, но чистота критична"
            mat.contains("inconel") -> "Обычно без преднагрева; контроль interpass важнее"
            else -> "Преднагрев обычно не требуется"
        }
        risk = min(95, risk)
        return WeldParams(
            process = proc,
            currentA = "$ampMin–$ampMax A",
            voltageV = volt,
            gas = gas,
            wireSpeed = wireSpeed,
            notes = "Учебные ориентиры. Не WPS. ${issues.joinToString(", ") { it }.ifEmpty { "стандартные условия" }}",
            heatInputNote = "HI ≈ ${String.format("%.2f", hi)} кДж/мм (efficiency ${efficiency})",
            travelSpeedNote = "$travelSpeed–${travelSpeed + 8} см/мин",
            stickOutNote = if (proc == "TIG") "3–8 мм" else "10–15 мм",
            gasFlowNote = "12–18 л/мин",
            polarityNote = if (proc == "TIG") "DCEN" else "DCEP",
            adjustmentHint = if (issues.isNotEmpty()) "Корректируй: ${issues.joinToString()}" else "Параметры в норме",
            pulseNote = if (thickness < 3.0 || position != "flat") "Рекомендуется pulse" else "Pulse опционально",
            confidence = confidence,
            multiPassNote = multiPass,
            optimizationTips = optTips.joinToString(" "),
            riskScore = risk,
            efficiencyNote = "Efficiency $efficiency",
            preheatNote = preheat
        )
    }

    fun diagnose(symptom: String): DiagnosisResult {
        val s = symptom.lowercase()
        return when {
            "106" in s || "mastering" in s || "ось" in s -> DiagnosisResult("high", 92, listOf("Ошибка mastering", "Потеря позиции оси"), listOf("Проверь mastering", "Калибровка осей"), "Выполни mastering осей в T1.", listOf("diagnostics"))
            "284" in s || "285" in s || "286" in s -> DiagnosisResult("high", 90, listOf("Ошибка движения", "Столкновение"), listOf("Проверь траекторию", "Collision detection"), "Проверь программу и сбрось collision.", listOf("diagnostics"))
            "310" in s || "safety" in s || "безопасн" in s -> DiagnosisResult("high", 95, listOf("Safety circuit", "E-stop", "Защитный контур"), listOf("Проверь E-stop", "Safety devices"), "Проверь цепи безопасности и сбрось.", listOf("diagnostics", "kcp-overview"))
            "314" in s || "encoder" in s || "battery" in s || "батарея" in s -> DiagnosisResult("high", 93, listOf("Батарея encoder", "Потеря данных"), listOf("Замени батарею", "Перемастеринг"), "Замени батарею encoder и выполни mastering.", listOf("diagnostics"))
            "tcp" in s || "tool center" in s || "тсп" in s -> DiagnosisResult("medium", 88, listOf("TCP не откалиброван", "Смена горелки"), listOf("Калибровка TCP", "4/6 точек"), "Выполни калибровку TCP после смены инструмента.", listOf("diagnostics"))
            "black screen" in s || "чёрный" in s || "нет изображения" in s -> DiagnosisResult("high", 85, listOf("Питание пульта", "Связь"), listOf("Перезапуск", "Кабели"), "Проверь питание и связь пульта.", listOf("kcp-overview"))
            "porosity" in s || "порист" in s || "поры" in s -> DiagnosisResult("medium", 86, listOf("Влага в газе", "Загрязнение", "Длинный stick-out"), listOf("Сухой газ", "Очистка", "Stick-out"), "Проверь газ, очисти поверхность, укороти stick-out.", listOf("defects", "gas-flow"))
            "undercut" in s || "подрез" in s -> DiagnosisResult("medium", 84, listOf("Высокий ток", "Высокая скорость", "Угол"), listOf("Снизь ток", "Скорость", "Угол"), "Снизь ток или скорость, скорректируй угол.", listOf("defects"))
            "crack" in s || "трещин" in s -> DiagnosisResult("high", 89, listOf("Высокий HI", "Быстрое охлаждение", "Водород"), listOf("Преднагрев", "↓HI", "Сухие материалы"), "Контролируй HI, преднагрев при необходимости.", listOf("defects"))
            "spatter" in s || "брызг" in s -> DiagnosisResult("low", 80, listOf("Длинный stick-out", "Неправильный газ", "Ток"), listOf("Stick-out", "Газ", "Pulse"), "Укороти stick-out, используй pulse.", listOf("defects", "mig-params"))
            "burn" in s || "прожог" in s -> DiagnosisResult("medium", 87, listOf("Высокий ток", "Низкая скорость", "Тонкий металл"), listOf("↓ток", "↑скорость", "Pulse"), "Снизь ток или увеличь скорость.", listOf("defects"))
            "wire feed" in s || "подач" in s || "feeder" in s -> DiagnosisResult("medium", 83, listOf("Ролики", "Лайнер", "Наконечник"), listOf("Ролики", "Лайнер", "Tip"), "Проверь подающий механизм и расходники.", listOf("mig-params"))
            "distortion" in s || "деформац" in s || "короблен" in s || "warpage" in s -> DiagnosisResult("medium", 83, listOf("Высокий HI", "Несимметричная последовательность", "Отсутствие прихваток"), listOf("↓HI / multi-pass баланс", "Симметричная сварка", "Прихватки / зажим"), "Снижай HI, чередуй стороны, используй прихватки и оснастку.", listOf("defects"))
            "slag" in s || "шлак" in s || "inclusion" in s -> DiagnosisResult("medium", 85, listOf("Плохая очистка между проходами", "Неправильный угол", "Высокая скорость без прогрева"), listOf("Зачистка между проходами", "Угол и техника", "Параметры"), "Тщательно очищай между проходами, скорректируй угол.", listOf("defects"))
            "arc unstable" in s || "нестабильн" in s || "unstable" in s -> DiagnosisResult("medium", 84, listOf("Длинный stick-out", "Плохой контакт tip", "Газ/сквозняк", "Подача"), listOf("Stick-out 10–15 мм", "Tip", "Газ", "Ролики/лайнер"), "Укороти stick-out, проверь tip, газ и подачу.", listOf("mig-params", "defects"))
            "collision" in s || "столкновен" in s -> DiagnosisResult("high", 90, listOf("Collision detection triggered", "Программа/TCP ошибка"), listOf("Проверь траекторию", "TCP", "Сброс collision"), "Сбрось collision, проверь TCP и траекторию в T1.", listOf("diagnostics"))
            "lack of fusion" in s || "непровар" in s || "непроплав" in s -> DiagnosisResult("high", 88, listOf("Низкий ток / высокая скорость", "Плохой угол", "Загрязнение"), listOf("Увеличь ток", "Снизь скорость", "Очистка", "Правильный угол"), "Увеличь ток или снизь скорость, обеспечь чистоту и правильный угол горелки.", listOf("defects", "mig-params"))
            "overlap" in s || "наплыв" in s -> DiagnosisResult("medium", 82, listOf("Низкая скорость", "Высокий ток", "Неправильный угол"), listOf("Увеличь скорость", "Снизь ток", "Угол"), "Скорректируй скорость и угол для лучшего смачивания.", listOf("defects"))
            "cold crack" in s || "холодн" in s || "hydrogen" in s || "водород" in s -> DiagnosisResult("high", 87, listOf("Высокий водород", "Высокий HI + быстрое охлаждение", "Отсутствие преднагрева"), listOf("Сухая проволока/электрод", "Преднагрев", "↓HI", "Медленное охлаждение"), "Сухие материалы, преднагрев, контролируй HI и скорость охлаждения.", listOf("defects", "mig-params"))
            "hot crack" in s || "горяч" in s || "solidification" in s -> DiagnosisResult("high", 85, listOf("Высокая скорость", "Неправильный состав", "Высокий HI"), listOf("↓скорость", "Контроль состава", "Техника"), "Снижай скорость сварки, контролируй ванну и состав.", listOf("defects"))
            "zircon" in s || "цирконий" in s || "tantalum" in s -> DiagnosisResult("medium", 80, listOf("Чистота", "Защита газа", "HI"), listOf("Чистый Ar/He", "Защита корня", "Низкий HI"), "Максимальная чистота и защита инертным газом.", listOf("defects"))
            else -> DiagnosisResult(
                "low", 40,
                listOf("Неизвестный или общий симптом"),
                listOf("Уточни код ошибки KUKA или описание дефекта", "Проверь логи контроллера"),
                "Опиши подробнее: код (106/310/314…), дефект шва или поведение пульта.",
                listOf("diagnostics", "kcp-overview")
            )
        }
    }
}
