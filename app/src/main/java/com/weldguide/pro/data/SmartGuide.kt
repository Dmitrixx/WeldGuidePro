package com.weldguide.pro.data

import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.math.*
import kotlin.random.Random

/**
 * SmartGuide — максимально умный экспертный модуль WeldGuide Pro.
 * Все расчёты ориентировочные / учебные. Сверяйте с WPS / AWS / ISO / EN 1011.
 * Непрерывно улучшается AI.
 */
object SmartGuide {

    data class Material(
        val id: String, val nameRu: String, val nameEn: String, val group: String,
        val ceBase: Double = 0.0, val preheatNote: String = "",
        val ampFactorMig: Double = 40.0, val ampFactorTig: Double = 30.0, val ampFactorFcaw: Double = 38.0
    )
    data class ProcessInfo(val id: String, val name: String, val efficiency: Double, val polarity: String, val typicalGas: String)
    data class WeldRecommendation(
        val currentA: Int, val voltageV: Double, val wireFeedMpm: Double? = null,
        val travelSpeedCmMin: Int, val heatInputKjMm: Double, val gasFlowLpm: Int,
        val stickOutMm: String, val polarity: String, val notes: List<String>,
        val riskScore: Int, val confidence: Int, val preheatNote: String,
        val optimalHiRange: String, val multiPassAdvice: String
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
        Material("s235", "S235 / Ст3", "Mild steel", "carbon", 0.35, "Обычно без подогрева при t < 20 мм"),
        Material("s355", "S355", "Structural steel", "carbon", 0.42, "Подогрев 50–100 °C при t > 20 мм или CE > 0.4"),
        Material("s460", "S460", "High-strength", "carbon", 0.48, "Подогрев 100–150 °C, контроль t8/5"),
        Material("304", "AISI 304 / 08Х18Н10", "Austenitic SS", "stainless", 0.0, "Без подогрева, низкий HI, межслой ≤ 150 °C", 35.0, 28.0, 36.0),
        Material("316", "AISI 316", "Mo stainless", "stainless", 0.0, "Низкий HI, контроль межслойной температуры", 35.0, 28.0, 36.0),
        Material("duplex", "2205 / S32205", "Duplex", "duplex", 0.0, "Строгий контроль t8/5 5–15 с, без перегрева", 38.0, 30.0, 37.0),
        Material("cast", "Чугун (серый)", "Cast iron", "cast", 0.0, "Обязательный подогрев 200–400 °C, никелевые прутки", 25.0, 22.0, 28.0),
        Material("nickel", "Inconel / Ni-сплавы", "Nickel alloy", "nickel", 0.0, "Низкий HI, чистая зона", 30.0, 25.0, 32.0),
        Material("al", "Алюминий 5xxx/6xxx", "Aluminum", "aluminum", 0.0, "Предварительная очистка, AC TIG или MIG-пульc", 45.0, 35.0, 0.0),
        Material("mg", "Магний", "Magnesium", "magnesium", 0.0, "Очень низкий HI, специальный газ", 28.0, 22.0, 0.0)
    )
    val processes = listOf(
        ProcessInfo("mig", "MIG / GMAW", 0.8, "DCEP", "Ar + 15–25% CO₂"),
        ProcessInfo("tig", "TIG / GTAW", 0.6, "DCEN (сталь) / AC (Al)", "Ar 99.99%"),
        ProcessInfo("fcaw", "FCAW", 0.8, "DCEP", "Самозащитная или CO₂"),
        ProcessInfo("mma", "MMA / SMAW", 0.8, "DCEP / AC", "—")
    )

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
            "PF", "PG" -> current = (current * 0.85).roundToInt()
            "PE", "PD" -> current = (current * 0.8).roundToInt()
            "PC" -> current = (current * 0.9).roundToInt()
        }
        if (jointType == "fillet") current = (current * 0.95).roundToInt()
        current = current.coerceIn(40, 450)
        val voltage = when (processId) {
            "tig" -> 12.0 + current * 0.04; "mma" -> 20.0 + current * 0.04
            else -> 16.0 + current * 0.05 + (wireDiaMm - 1.0) * 2
        }.let { (it * 10).roundToInt() / 10.0 }
        var travel = when { thicknessMm < 3 -> 35; thicknessMm < 6 -> 28; thicknessMm < 12 -> 22; else -> 18 }
        if (position in listOf("PF", "PG", "PE")) travel = (travel * 0.75).roundToInt()
        if (multiPass) travel = (travel * 1.1).roundToInt()
        val k = proc.efficiency
        val hi = (voltage * current * 60.0 * k) / (travel * 10.0 * 1000.0)
        val gasFlow = when (processId) { "tig" -> if (thicknessMm < 4) 8 else 12; "mig", "fcaw" -> if (wireDiaMm <= 1.0) 12 else 16; else -> 0 }
        val stickOut = when (processId) {
            "mig", "fcaw" -> when { wireDiaMm <= 1.0 -> "10–15 мм"; wireDiaMm <= 1.2 -> "12–18 мм"; else -> "15–22 мм" }
            "tig" -> "электрод 2–4 мм, дуга 1–3 мм"; else -> "—"
        }
        val notes = mutableListOf("Ориентировочные стартовые параметры. Корректируйте по реальному шву и WPS.")
        if (mat.group == "stainless" || mat.group == "duplex") notes += "Нержавейка/дуплекс: минимизируйте HI, контролируйте межслой."
        if (mat.group == "cast") notes += "Чугун: никелевые прутки, медленное охлаждение."
        if (position in listOf("PF", "PG", "PE", "PD")) notes += "Положение $position: снижены ток и скорость."
        if (multiPass) notes += "Многопроходная: очищайте между проходами, контролируйте межслой."
        notes += "Полярность: ${proc.polarity}. Газ: ${proc.typicalGas}."
        val risk = calculateOverallRisk(mat, thicknessMm, hi, position, multiPass)
        val confidence = when {
            thicknessMm in 2.0..20.0 && processId in listOf("mig", "tig") -> 90
            thicknessMm in 1.0..30.0 -> 80; else -> 65
        }.coerceAtMost(95)
        val optimalHi = when (mat.group) {
            "duplex" -> "0.5–1.5 кДж/мм (жёсткий t8/5)"; "stainless" -> "0.6–1.8 кДж/мм"
            "aluminum" -> "0.4–1.2 кДж/мм"; else -> "0.8–2.5 кДж/мм"
        }
        val multiAdvice = if (multiPass || thicknessMm > 8)
            "Рекомендуется многопроходная схема. Корень — меньший ток, заполнение — номинал."
        else "Однопроходная возможна при хорошем доступе."
        return WeldRecommendation(
            currentA = current, voltageV = voltage,
            wireFeedMpm = if (processId in listOf("mig", "fcaw")) wireFeedSpeed(current, wireDiaMm) else null,
            travelSpeedCmMin = travel, heatInputKjMm = (hi * 100).roundToInt() / 100.0,
            gasFlowLpm = gasFlow, stickOutMm = stickOut, polarity = proc.polarity,
            notes = notes, riskScore = risk, confidence = confidence,
            preheatNote = mat.preheatNote.ifBlank { "См. EN 1011 / паспорт материала" },
            optimalHiRange = optimalHi, multiPassAdvice = multiAdvice
        )
    }

    fun wireFeedSpeed(currentA: Int, wireDiaMm: Double): Double {
        val factor = when { wireDiaMm <= 0.8 -> 0.07; wireDiaMm <= 1.0 -> 0.055; wireDiaMm <= 1.2 -> 0.045; else -> 0.035 }
        return ((currentA * factor) * 10).roundToInt() / 10.0
    }
    fun depositionRate(currentA: Int, wireDiaMm: Double, efficiency: Double = 0.95): Double {
        val area = PI * (wireDiaMm / 2).pow(2)
        val wfs = wireFeedSpeed(currentA, wireDiaMm) * 1000 / 60
        return (area * wfs * 0.00785 * 3.6 * efficiency * 10).roundToInt() / 10.0
    }
    fun estimateFillerConsumption(lengthM: Double, throatMm: Double, jointType: String = "fillet", passes: Int = 1): Double {
        val areaMm2 = if (jointType == "fillet") 0.5 * throatMm * throatMm else throatMm * throatMm * 0.7
        val volCm3 = areaMm2 * lengthM * 10 * passes / 1000.0
        return (volCm3 * 0.00785 * 1.15 * 10).roundToInt() / 10.0
    }
    fun calculateOverallRisk(mat: Material, thickness: Double, hi: Double, position: String, multiPass: Boolean): Int {
        var score = 20
        if (mat.ceBase > 0.4) score += 15; if (mat.ceBase > 0.45) score += 10
        if (thickness > 25) score += 15 else if (thickness > 15) score += 8
        if (hi > 2.5) score += 12 else if (hi > 2.0) score += 6
        if (hi < 0.5 && mat.group != "aluminum") score += 8
        if (position in listOf("PE", "PD", "PG")) score += 12
        if (mat.group in listOf("cast", "duplex", "magnesium")) score += 18
        if (multiPass && mat.group == "duplex") score += 5
        return score.coerceIn(5, 95)
    }

    private val defectDb = listOf(
        Triple(listOf("пористость", "поры", "porosity"), DiagnosisResult("Пористость", "medium",
            listOf("Загрязнение / масла", "Недостаточный газ или сквозняк", "Влажные электроды", "Длинный stick-out"),
            listOf("Очистить зону", "Проверить расход и шланг", "Увеличить расход при сквозняке", "Укоротить вылет"),
            listOf("welding", "diagnostics"), "Чаще всего — газ или загрязнение.")),
        Triple(listOf("подрез", "undercut"), DiagnosisResult("Подрез (undercut)", "medium",
            listOf("Высокая скорость", "Избыточный ток", "Неправильный угол", "Длинная дуга"),
            listOf("Снизить ток 5–10%", "Уменьшить скорость", "Угол 5–15°", "Укоротить дугу"),
            listOf("welding"), "Концентратор напряжений — исправляйте.")),
        Triple(listOf("брызги", "spatter"), DiagnosisResult("Брызги", "low",
            listOf("Неправильные U/I", "Грязная проволока", "Неподходящий газ", "Большой stick-out"),
            listOf("Подстроить напряжение", "Очистить", "Проверить газ", "Оптимизировать вылет"),
            listOf("welding"), "На MIG помогает коррекция U.")),
        Triple(listOf("непровар", "incomplete fusion", "fusion"), DiagnosisResult("Непровар", "high",
            listOf("Низкий ток", "Высокая скорость", "Плохая разделка", "Смещение электрода"),
            listOf("Увеличить ток / снизить скорость", "Проверить разделку", "Держать дугу в центре"),
            listOf("welding", "program"), "Критический дефект — вырубка и переварка.")),
        Triple(listOf("шлак", "slag"), DiagnosisResult("Шлаковые включения", "medium",
            listOf("Плохая очистка между проходами", "Неправильный угол", "Вязкий шлак"),
            listOf("Тщательно удалять шлак", "Правильный угол", "Подходящий электрод"),
            listOf("welding"), "Дисциплина очистки.")),
        Triple(listOf("деформация", "distortion", "коробление"), DiagnosisResult("Деформация", "medium",
            listOf("Избыточный HI", "Несимметричная последовательность", "Нет прихваток"),
            listOf("Снизить HI", "Симметричная сварка", "Жёсткая фиксация"),
            listOf("welding"), "Профилактика важнее правки.")),
        Triple(listOf("дуга", "arc blow"), DiagnosisResult("Магнитное дутьё", "medium",
            listOf("Намагниченность", "Положение обратного кабеля", "Узкое пространство"),
            listOf("Переставить массу", "Размагнитить", "Изменить направление", "AC при возможности"),
            listOf("welding", "diagnostics"), "Часто решается перестановкой массы.")),
        Triple(listOf("прилипание", "wire stick", "залипание", "stick"), DiagnosisResult("Залипание", "low",
            listOf("Низкое напряжение", "Медленный старт", "Грязный наконечник"),
            listOf("Поднять U", "Проверить soft start", "Заменить наконечник"),
            listOf("welding"), "На MIG: +1–2 В или чистый наконечник.")),
        Triple(listOf("310", "safety"), DiagnosisResult("Ошибка 310 — Safety circuit", "critical",
            listOf("Разомкнута цепь безопасности", "E-STOP", "Ограждения", "Enabling"),
            listOf("Проверить E-STOP", "Концевики ограждений", "Enabling", "Сбросить и проверить цепь"),
            listOf("diagnostics", "recovery"), "Не обходите защиту.")),
        Triple(listOf("106", "mastering"), DiagnosisResult("106 — Mastering required", "high",
            listOf("Потеряна привязка осей", "Замена двигателя", "Сбой батареи энкодера"),
            listOf("Выполнить mastering", "Проверить батареи", "Проверить TCP после"),
            listOf("diagnostics", "orientation", "position"), "Обязательная процедура.")),
        Triple(listOf("314", "encoder", "батарея", "battery"), DiagnosisResult("314 — Encoder battery / cable", "high",
            listOf("Разряжена батарея энкодера", "Обрыв кабеля", "Повреждение разъёма"),
            listOf("Заменить батарею по инструкции", "Проверить кабель", "Возможен mastering"),
            listOf("diagnostics", "drives"), "Меняйте батареи планово."))
    )

    fun diagnose(input: String): List<DiagnosisResult> {
        val q = input.lowercase().trim()
        if (q.isBlank()) return emptyList()
        val results = defectDb.filter { (kw, _) -> kw.any { q.contains(it) } }.map { it.second }
        return if (results.isEmpty()) listOf(DiagnosisResult("Неоднозначный симптом", "low",
            listOf("Недостаточно данных"), listOf("Уточните код KUKA или вид дефекта"),
            listOf("diagnostics"), "Опишите код или внешний вид шва подробнее.")) else results.take(4)
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Перед AUT всегда проверяйте зону и ограждения. Enabling в AUT не работает.",
            "t8/5 критичен для дуплекса и высокопрочных сталей — контролируйте тепловой цикл.",
            "На MIG подрез чаще всего лечится снижением скорости или тока на 5–10%.",
            "После замены батареи энкодера почти всегда нужен mastering.",
            "Межслойная температура для аустенитных нержавеек обычно ≤ 150 °C.",
            "При вертикальной сварке снижайте ток и используйте короткие валики.",
            "Чистота кромок и проволоки — 80% успеха против пористости.",
            "Space Mouse + enabling в центре = безопасный ручной ход в T1.",
            "HI = (U × I × 60 × k) / (v × 1000). k ≈ 0.6 TIG, 0.8 MIG/MMA.",
            "Непровар корня — критический дефект. Лучше переварить.",
            "Прихватки должны быть качественными: они остаются в шве.",
            "Сквозняк сдувает газовую защиту — увеличьте расход или экраны."
        )
        return tips[LocalDate.now().dayOfYear % tips.size]
    }

    fun nextAction(completedIds: Set<String>, weakCategories: Set<String>): String {
        if (weakCategories.isNotEmpty()) return "Повторите тему «${weakCategories.first()}» — слабое место по квизу."
        val done = completedIds.size
        val total = allProcedures.size
        return when {
            done == 0 -> "Начните с обзора пульта KCP — база для всего остального."
            done < 3 -> "Пройдите ещё несколько процедур интерфейса, затем к сварке."
            done < total / 2 -> "Хороший прогресс. Рекомендуем диагностику и восстановление."
            done < total -> "Почти всё пройдено. Закройте оставшиеся темы и пройдите квиз."
            else -> "Все процедуры пройдены. Поддерживайте знания регулярными квизами."
        }
    }

    fun updateSm2(quality: Int, ease: Double, interval: Int): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        var newEase = ease + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))
        if (newEase < 1.3) newEase = 1.3
        val newInterval = when {
            q < 3 -> 1; interval <= 1 -> 1; interval == 2 -> 6
            else -> (interval * newEase).roundToInt().coerceAtLeast(1)
        }
        return newEase to newInterval
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weakCategories: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = when { completedIds.size < 3 -> 5; completedIds.size < 8 -> 8; else -> 10 }
        val ratio = if (lastTotal > 0) lastScore.toDouble() / lastTotal else 0.7
        return when {
            ratio < 0.5 || weakCategories.size >= 2 -> (base + 2).coerceAtMost(12)
            ratio > 0.85 -> (base - 1).coerceAtLeast(5)
            else -> base
        }
    }

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        val pool = allProcedures.filter { it.id in completedIds || it.category in weakCategories }.ifEmpty { allProcedures.take(6) }
        val questions = mutableListOf<QuizQuestion>()
        val rng = Random(System.currentTimeMillis())
        val used = mutableSetOf<String>()
        for (proc in pool.shuffled(rng)) {
            if (questions.size >= count) break
            val step = proc.steps.randomOrNull(rng) ?: continue
            if (step.checks.isEmpty() && step.legend.isEmpty()) continue
            val key = "${proc.id}-${step.title}"
            if (key in used) continue
            used += key
            val correct = when {
                step.checks.isNotEmpty() -> step.checks.random(rng)
                step.legend.isNotEmpty() -> step.legend.random(rng).let { "${it.num}. ${it.title}" }
                else -> step.text.take(80)
            }
            val wrongs = mutableListOf<String>()
            allProcedures.filter { it.id != proc.id }.shuffled(rng).take(6).forEach { other ->
                other.steps.flatMap { it.checks + it.legend.map { l -> l.title } }.shuffled(rng).take(1).forEach {
                    if (it != correct && it !in wrongs) wrongs += it
                }
            }
            while (wrongs.size < 3) wrongs += "Вариант ${wrongs.size + 1}"
            val options = (listOf(correct) + wrongs.take(3)).shuffled(rng)
            questions += QuizQuestion(proc.id, "По «${proc.title}»: ${step.title}. Что верно?", options, options.indexOf(correct).coerceAtLeast(0))
        }
        return questions.take(count)
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, quizScore: Int, quizTotal: Int): String {
        val pct = if (quizTotal > 0) (quizScore * 100 / quizTotal) else 0
        return "Пройдено процедур: ${completedIds.size}. Серия дней: $streak. Квиз: $quizScore/$quizTotal ($pct%). Учебный результат, не сертификат KUKA."
    }

    fun materialNames() = materials.map { it.id to it.nameRu }
    fun processNames() = processes.map { it.id to it.name }
    fun positionNames() = listOf("PA" to "PA (нижнее)", "PB" to "PB (гориз. тавр)", "PC" to "PC (горизонтальное)", "PD" to "PD (потолочный тавр)", "PE" to "PE (потолочное)", "PF" to "PF (верт. снизу вверх)", "PG" to "PG (верт. сверху вниз)")
    fun jointNames() = listOf("butt" to "Стыковой", "fillet" to "Тавровый / угловой", "lap" to "Нахлёсточный")
}
