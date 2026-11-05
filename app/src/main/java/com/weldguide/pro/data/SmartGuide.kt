package com.weldguide.pro.data

import kotlin.math.*
import java.time.LocalDate
import java.time.temporal.ChronoUnit

object SmartGuide {
    enum class JointType { BUTT, FILLET, LAP, EDGE, CORNER }
    enum class Process { GMAW, GTAW, SMAW, FCAW, SAW }

    data class Material(
        val id: String,
        val name: String,
        val density: Double,
        val meltingPoint: Int,
        val thermalConductivity: Double,
        val preheatMin: Int = 0,
        val interpassMax: Int = 250,
        val recommendedFiller: String = "",
        val notes: String = "",
        val carbonEquiv: Double = 0.0
    )

    data class WeldParams(
        val process: Process,
        val pulsed: Boolean = false,
        val current: Int,
        val voltage: Double,
        val wfs: String,
        val travelSpeed: Double,
        val heatInput: Double,
        val depositionRate: Double,
        val wireDiameter: Double,
        val riskScore: Int,
        val polarity: String,
        val gas: String,
        val filler: String,
        val stickout: Int,
        val multiPass: Boolean,
        val passesEstimate: Int,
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
        val procedureId: String,
        val category: String = "knowledge"
    )

    val materials = mapOf(
        "mild_steel" to Material("mild_steel", "Мягкая сталь (S235)", 7.85, 1500, 50.0, 0, 250, "ER70S-6", "Универсальная, низкий CE", 0.35),
        "steel_s355" to Material("steel_s355", "Конструкционная S355", 7.85, 1500, 48.0, 50, 250, "ER70S-6", "Контроль HI и preheat", 0.42),
        "stainless_304" to Material("stainless_304", "Нерж. AISI 304", 8.0, 1450, 16.0, 0, 150, "ER308L", "Низкий HI, защита от сенсибилизации", 0.05),
        "stainless_316" to Material("stainless_316", "Нерж. AISI 316", 8.0, 1450, 15.0, 0, 150, "ER316L", "Коррозионная стойкость", 0.04),
        "stainless_904l" to Material("stainless_904l", "Нерж. 904L", 8.0, 1400, 12.0, 0, 120, "ER904L / спец.", "Высокая коррозионная стойкость, низкий HI", 0.02),
        "aluminum_6061" to Material("aluminum_6061", "Алюминий 6061", 2.70, 660, 170.0, 0, 120, "ER4043 / ER5356", "Высокая теплопроводность, очистка оксида", 0.0),
        "aluminum_5754" to Material("aluminum_5754", "Алюминий 5754", 2.67, 640, 160.0, 0, 100, "ER5356", "Морская, хорошая свариваемость", 0.0),
        "aluminum_5083" to Material("aluminum_5083", "Алюминий 5083", 2.66, 640, 120.0, 0, 100, "ER5183 / ER5356", "Высокая прочность, контроль горячих трещин", 0.0),
        "hardox_450" to Material("hardox_450", "Hardox 450", 7.85, 1500, 40.0, 150, 200, "ER70S-6 или спец.", "Износостойкая, строгий контроль HI и preheat", 0.48),
        "cast_iron" to Material("cast_iron", "Чугун", 7.2, 1200, 50.0, 200, 250, "Ni-based / спец.", "Высокий preheat, медленное охлаждение", 0.0)
    )

    fun calculate(
        materialId: String,
        thicknessMm: Double,
        process: Process? = null,
        goal: String = "balanced",
        joint: JointType = JointType.BUTT
    ): WeldParams {
        val mat = materials[materialId] ?: materials["mild_steel"]!!
        val t = thicknessMm.coerceIn(1.0, 50.0)
        val baseProcess = process ?: Process.GMAW
        val pulsed = goal == "pulsed" || mat.id.startsWith("aluminum") || t < 3.0

        val currentBase = (t * 35 + 40).toInt().coerceIn(60, 350)
        val current = when (goal) {
            "penetration" -> (currentBase * 1.15).toInt()
            "min_hi" -> (currentBase * 0.85).toInt()
            "max_speed" -> (currentBase * 1.05).toInt()
            else -> currentBase
        }.coerceIn(50, 400)

        val voltage = when (baseProcess) {
            Process.GMAW -> 18.0 + t * 0.8 + if (pulsed) -1.0 else 0.0
            Process.GTAW -> 12.0 + t * 0.5
            else -> 20.0 + t * 0.6
        }.coerceIn(14.0, 34.0)

        val travelSpeedMmMin = when (goal) {
            "max_speed" -> 400.0 + t * 20
            "min_hi" -> 250.0 + t * 15
            "penetration" -> 180.0 + t * 10
            else -> 280.0 + t * 15
        }
        val travelSpeed = (travelSpeedMmMin / 60.0).coerceIn(2.0, 12.0)

        val heatInput = (voltage * current * 60.0) / (travelSpeedMmMin * 1000.0)
        val adjustedHI = heatInput * when (joint) {
            JointType.FILLET -> 1.15
            JointType.LAP -> 1.05
            else -> 1.0
        }

        val wireDiam = when {
            t < 3 -> 0.8
            t < 6 -> 1.0
            t < 12 -> 1.2
            else -> 1.6
        }

        val multiPass = t > 8.0 || adjustedHI > 1.5 || mat.carbonEquiv > 0.4
        val passes = if (multiPass) max(2, (t / 4.0).toInt()) else 1

        val risk = (adjustedHI * 25 + (if (mat.preheatMin > 100) 15 else 0) + (if (mat.carbonEquiv > 0.4) 20 else 0)).toInt().coerceIn(5, 95)

        val tips = mutableListOf<String>()
        if (mat.preheatMin > 0) tips += "Рекомендуемый preheat ≥ ${mat.preheatMin}°C"
        if (mat.interpassMax < 200) tips += "Interpass ≤ ${mat.interpassMax}°C"
        if (pulsed) tips += "Pulse mode снижает HI и разбрызгивание"
        if (multiPass) tips += "Оценка проходов: $passes. Контроль температуры между проходами"
        if (mat.id.startsWith("aluminum")) tips += "Обязательная очистка оксида, AC или pulse, чистый аргон"
        if (mat.carbonEquiv > 0.4) tips += "Высокий CE — риск холодных трещин, контролируйте HI и preheat"
        tips += "Учебные ориентиры. Не заменяет WPS и квалификацию."

        return WeldParams(
            process = baseProcess,
            pulsed = pulsed,
            current = current,
            voltage = String.format("%.1f", voltage).toDouble(),
            wfs = "${(current * 0.12).toInt()} м/мин",
            travelSpeed = String.format("%.1f", travelSpeed).toDouble(),
            heatInput = String.format("%.2f", adjustedHI).toDouble(),
            depositionRate = String.format("%.1f", current * 0.012 * wireDiam).toDouble(),
            wireDiameter = wireDiam,
            riskScore = risk,
            polarity = if (baseProcess == Process.GMAW && !mat.id.startsWith("aluminum")) "DCEP" else "AC / DCEN",
            gas = when {
                mat.id.startsWith("aluminum") -> "100% Ar"
                mat.id.startsWith("stainless") -> "Ar + 2% CO2 / He mix"
                else -> "Ar + 18% CO2"
            },
            filler = mat.recommendedFiller,
            stickout = if (pulsed) 12 else 15,
            multiPass = multiPass,
            passesEstimate = passes,
            tips = tips
        )
    }

    fun diagnose(symptoms: String): List<Diagnosis> {
        val s = symptoms.lowercase()
        val results = mutableListOf<Diagnosis>()

        if (s.contains("пор") || s.contains("порист") || s.contains("пузыр")) {
            results += Diagnosis("Поры", 85, listOf("Загрязнение поверхности", "Недостаток защиты газом", "Влага в газе/проволоке", "Слишком длинный stickout"), listOf("Очистить металл", "Проверить расход и чистоту газа", "Укоротить вылет", "Просушить присадку"))
        }
        if (s.contains("трещин") || s.contains("crack")) {
            if (s.contains("холод") || s.contains("cold") || s.contains("водород")) {
                results += Diagnosis("Холодные трещины", 80, listOf("Высокий CE / твёрдость", "Водород", "Быстрое охлаждение", "Высокий HI"), listOf("Preheat", "Низководородные материалы", "Медленное охлаждение", "Контроль HI"))
            } else if (s.contains("горяч") || s.contains("hot")) {
                results += Diagnosis("Горячие трещины", 75, listOf("Высокий S/P", "Широкий шов", "Неправильный состав присадки"), listOf("Правильный filler", "Уменьшить ширину", "Контроль состава"))
            } else {
                results += Diagnosis("Трещины (общие)", 70, listOf("Напряжения", "Неправильный режим", "Материал"), listOf("Проверить HI, preheat, filler"))
            }
        }
        if (s.contains("подрез") || s.contains("undercut")) {
            results += Diagnosis("Подрез", 78, listOf("Слишком высокий ток/скорость", "Неправильный угол", "Длинная дуга"), listOf("Снизить ток или скорость", "Правильный угол горелки", "Короткая дуга"))
        }
        if (s.contains("окисл") || s.contains("окали") || s.contains("oxide")) {
            results += Diagnosis("Окисление / окалина", 72, listOf("Недостаток защиты", "Высокая температура", "Загрязнение"), listOf("Улучшить газовую защиту", "Снизить HI", "Очистка"))
        }
        if (s.contains("непровар") || s.contains("lack of fusion") || s.contains("непроплав")) {
            results += Diagnosis("Непровар / непроплавление", 82, listOf("Низкий ток", "Высокая скорость", "Неправильный угол", "Загрязнение"), listOf("Повысить ток/проплавление", "Снизить скорость", "Правильная подготовка кромок"))
        }
        if (s.contains("разбрызг") || s.contains("spatter")) {
            results += Diagnosis("Разбрызгивание", 65, listOf("Неправильный газ/режим", "Длинный stickout", "Загрязнение"), listOf("Оптимизировать параметры", "Pulse mode", "Короткий вылет"))
        }
        if (results.isEmpty()) {
            results += Diagnosis("Общие рекомендации", 40, listOf("Недостаточно данных"), listOf("Уточните симптомы: поры, трещины, подрез, непровар, окисление"))
        }
        return results.sortedByDescending { it.probability }
    }

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        val questions = mutableListOf<QuizQuestion>()
        val knowledge = listOf(
            QuizQuestion("Формула теплового вклада HI?", listOf("V×I×60 / скорость", "V×I / толщина", "Ток × диаметр", "Напряжение × газ"), 0, "knowledge"),
            QuizQuestion("Для алюминия типичный газ?", listOf("100% Ar", "CO2", "O2", "N2"), 0, "knowledge"),
            QuizQuestion("DCEP означает?", listOf("Электрод положительный", "Электрод отрицательный", "Переменный ток", "Импульсный"), 0, "knowledge"),
            QuizQuestion("Холодные трещины чаще связаны с?", listOf("Водородом и высоким CE", "Только оксидом", "Только газом", "Только скоростью"), 0, "knowledge"),
            QuizQuestion("Enabling switch в T1 должен быть?", listOf("В среднем положении", "Полностью нажат", "Отпущен", "Не нужен"), 0, "kcp-overview")
        )
        questions += knowledge.shuffled().take(3)

        val procs = allProcedures.filter { it.id in completedIds || weakCategories.contains(it.category) }
        procs.shuffled().take(max(1, count - 3)).forEach { p ->
            val step = p.steps.randomOrNull() ?: return@forEach
            questions += QuizQuestion(
                "По процедуре «${p.title}»: ${step.title.take(50)}... Ключевой момент?",
                listOf(step.text.take(70) + "...", "Игнорировать безопасность", "Всегда максимальная скорость", "Не проверять зону"),
                0,
                p.id,
                p.category
            )
        }

        return questions.take(count.coerceIn(5, 12)).shuffled()
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weak: Set<String>, lastScore: Int?, lastTotal: Int?): Int {
        val base = 8
        val weakBonus = weak.size * 2
        val scoreRatio = if (lastTotal != null && lastTotal > 0 && lastScore != null) lastScore.toDouble() / lastTotal else 0.7
        return (base + weakBonus + if (scoreRatio < 0.6) 4 else 0).coerceIn(5, 12)
    }

    fun updateSm2(ease: Double, quality: Int): Pair<Double, Double> {
        val newEase = (ease + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02))).coerceIn(1.3, 2.5)
        val interval = when {
            quality < 3 -> 1.0
            else -> ease * (quality / 5.0)
        }
        return newEase to interval
    }

    fun fuzzyMatch(query: String, text: String): Boolean {
        if (query.isBlank()) return true
        val q = query.lowercase().trim()
        val t = text.lowercase()
        return t.contains(q) || q.split(" ").all { t.contains(it) }
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Перед AUT всегда проверяйте программу в T1 и зону безопасности.",
            "Для алюминия: чистый аргон, очистка оксида, контроль stickout.",
            "HI (кДж/мм) = (U × I × 60) / (скорость мм/мин × 1000).",
            "Hardox и высокоуглеродистые стали: preheat и низкий HI.",
            "Enabling switch — только среднее положение в T1/T2.",
            "Поры часто от влаги или недостаточной газовой защиты.",
            "Pulse mode помогает на тонком металле и алюминии.",
            "Всегда сверяйтесь с WPS и документацией производителя.",
            "Контролируйте interpass температуру на нержавейке и Hardox.",
            "Правильная подготовка кромок снижает риск непровара."
        )
        val day = ChronoUnit.DAYS.between(LocalDate.of(2024, 1, 1), LocalDate.now()).toInt()
        return tips[day % tips.size]
    }

    fun nextAction(completedIds: Set<String>, lastOpened: String?): String? {
        val incomplete = allProcedures.filter { it.id !in completedIds }
        return incomplete.firstOrNull()?.id ?: lastOpened
    }

    fun related(procedureId: String): List<String> {
        val relatedMap = mapOf(
            "kcp-overview" to listOf("mode-switch", "keypad-numpad"),
            "mode-switch" to listOf("kcp-overview", "hmi-keys"),
            "keypad-numpad" to listOf("kcp-overview")
        )
        return relatedMap[procedureId] ?: emptyList()
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) (score * 100 / total) else 0
        return "Пройдено процедур: ${completedIds.size}. Серия: $streak дней. Результат квиза: $pct%."
    }
}
