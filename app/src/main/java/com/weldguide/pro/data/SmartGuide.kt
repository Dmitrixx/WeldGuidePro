package com.weldguide.pro.data

import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.random.Random

/**
 * Умный слой: адаптивные рекомендации с приоритетным скорингом, полнотекстовый поиск, учебный путь,
 * подсказки KSS, квизы с реалистичными дистракторами и вопросами из текста шагов + true/false,
 * персональные инсайты, spaced repetition с учётом времени, mastery по категориям.
 * Не заменяет официальную документацию KUKA.
 * Максимально адаптивное и умное обучение.
 */
object SmartGuide {

    val learningPath: List<String> = listOf(
        "safety-estop",
        "kcp-overview",
        "mode-switch",
        "keypad-numpad",
        "hmi-keys",
        "statusbar",
        "cables",
        "kcp-connect",
        "power-on",
        "machine-rdc",
        "mastering",
        "emt-axes",
        "load-data",
        "tool-calib",
        "base-calib",
        "optics",
        "weld-prep-pendant",
        "weld-line",
        "weld-circle",
        "weld-arc",
        "weld-weave",
        "weld-multipass",
        "weld-checklist",
        "examples-pendant",
        "examples-weld-scenarios",
        "examples-commissioning"
    )

    private val kssHints: Map<String, String> = mapOf(
        "Battery" to "Проверьте батарею контроллера. Низкий заряд может вызывать потерю данных или ошибки запуска.",
        "Encoder" to "Ошибка энкодера: проверьте кабели, мастеринг и состояние осей. Выполните mastering при необходимости.",
        "X11" to "Проверьте безопасностные цепи X11, ограждения и состояние E-STOP.",
        "RDC" to "Проблема с RDC: проверьте подключение, питание и диагностику модуля.",
        "Drives" to "Приводы не включаются: проверьте режим, E-STOP, enabling и сообщения.",
        "Mastering" to "Необходим мастеринг осей. Выполните процедуру в режиме T1 с соблюдением безопасности.",
        "Safety" to "Проверьте цепи безопасности, E-STOP и ограждения перед любым движением.",
        "TCP" to "Проверьте калибровку TCP и базы. Неверный TCP влияет на траекторию сварки.",
        "Load" to "Проверьте данные нагрузки (Load data). Неправильная нагрузка влияет на динамику.",
        "Overload" to "Перегрузка оси или привода: проверьте нагрузку, скорость и механические ограничения.",
        "Collision" to "Возможное столкновение: остановите движение, проверьте траекторию и окружение.",
        "Axis" to "Проблема оси: проверьте limits, mastering, кабели и состояние привода.",
        "Jog" to "Ошибка JOG: убедитесь в режиме T1/T2, enabling switch и разрешении движения.",
        "Teach" to "Режим обучения: используйте T1, low speed и подтверждайте точки.",
        "Program" to "Ошибка программы: проверьте синтаксис KRL, точки и I/O.",
        "I/O" to "Проблема входов/выходов: проверьте сигналы, подключение и статус в HMI.",
        "Safety stop" to "Аварийная остановка: сбросьте E-STOP, проверьте ограждения и ACK.",
        "Deadman" to "Enabling/deadman switch: удерживайте для разрешения движения в T1/T2.",
        "Enabling" to "Enabling switch не активен. Удерживайте для JOG.",
        "ACK" to "Подтвердите сообщение кнопкой ACK после устранения причины.",
        "Message" to "Смотрите сообщения KSS: они указывают конкретную причину.",
        "Calibration" to "Требуется калибровка инструмента или базы.",
        "Base" to "Проверьте базу (Base): неверная база смещает все точки.",
        "Tool" to "Проверьте инструмент (Tool/TCP): влияет на траекторию сварки.",
        "Weave" to "Параметры weave: amplitude, frequency, pattern влияют на шов.",
        "Arc" to "Параметры дуги: voltage, current, wire feed должны соответствовать материалу.",
        "Multipass" to "Многопроходная сварка: проверьте последовательность проходов и offsets."
    )

    fun hintFor(code: String): String? = kssHints.entries.firstOrNull { code.contains(it.key, ignoreCase = true) }?.value

    fun contextualAdvice(procedureId: String?, errorCode: String?): String {
        errorCode?.let { hintFor(it) }?.let { return it }
        procedureId?.let { id ->
            allProcedures.find { it.id == id }?.let { p ->
                val nextRelated = related(id).firstOrNull()
                val relatedNote = if (nextRelated != null) " Связанная тема: ${allProcedures.find { it.id == nextRelated }?.title}." else ""
                return "Рекомендация: изучите шаги процедуры «${p.title}» и отработайте на симуляторе KCP2.$relatedNote"
            }
        }
        return "Используйте симулятор KCP2 для отработки. При ошибках смотрите сообщения KSS."
    }

    fun overallProgress(completed: Set<String>): Pair<Int, Int> =
        completed.size to allProcedures.size

    fun categoryMastery(completed: Set<String>): Map<String, Pair<Int, Int>> {
        val byCat = allProcedures.groupBy { it.category }
        return byCat.mapValues { (_, procs) ->
            val done = procs.count { it.id in completed }
            done to procs.size
        }
    }

    private fun priorityScore(id: String, completed: Set<String>, weak: Set<String>, lastReviewed: Map<String, Long>): Double {
        val proc = allProcedures.find { it.id == id } ?: return 0.0
        val today = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
        val daysSince = today - (lastReviewed[id] ?: 0L)
        var score = 10.0
        if (proc.category in weak) score += 30.0
        if (id !in completed) score += 20.0
        score += (daysSince / 2.0).coerceAtMost(15.0)
        val pathIndex = learningPath.indexOf(id)
        if (pathIndex >= 0) score += (learningPath.size - pathIndex) * 0.5
        return score
    }

    fun adaptiveNext(completed: Set<String>, weak: Set<String>, lastReviewed: Map<String, Long> = emptyMap()): String? {
        val candidates = learningPath.filter { it !in completed }
        if (candidates.isEmpty()) return null
        return candidates.maxByOrNull { priorityScore(it, completed, weak, lastReviewed) }
    }

    fun learningPlan(completed: Set<String>, weak: Set<String>, lastReviewed: Map<String, Long> = emptyMap()): List<Pair<String, String>> {
        return learningPath.filter { it !in completed }
            .sortedByDescending { priorityScore(it, completed, weak, lastReviewed) }
            .take(4)
            .map { id ->
                val proc = allProcedures.find { it.id == id }
                val reason = when {
                    proc?.category in weak -> "Приоритет: слабая категория «${proc?.category}»"
                    else -> "Следующий высокоприоритетный шаг пути"
                }
                id to reason
            }
    }

    fun reviewRecommendations(
        completed: Set<String>,
        weak: Set<String>,
        lastReviewed: Map<String, Long> = emptyMap()
    ): List<String> {
        val today = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
        return completed
            .filter { id ->
                val cat = allProcedures.find { it.id == id }?.category
                val daysSince = today - (lastReviewed[id] ?: 0L)
                cat in weak || daysSince >= 5
            }
            .sortedByDescending { priorityScore(it, completed, weak, lastReviewed) }
            .take(5)
    }

    fun search(query: String): List<Procedure> {
        if (query.isBlank()) return emptyList()
        val q = query.lowercase().trim()
        return allProcedures.map { proc ->
            var score = 0
            if (proc.title.lowercase().contains(q)) score += 12
            if (proc.subtitle.lowercase().contains(q)) score += 6
            if (proc.category.lowercase().contains(q)) score += 4
            proc.steps.forEach { step ->
                if (step.title.lowercase().contains(q)) score += 3
                if (step.text.lowercase().contains(q)) score += 2
                step.checks.forEach { if (it.lowercase().contains(q)) score += 1 }
            }
            proc to score
        }.filter { it.second > 0 }
            .sortedByDescending { it.second }
            .map { it.first }
    }

    fun smartInsight(
        completed: Set<String>,
        weak: Set<String>,
        lastQuizScore: Int,
        lastQuizTotal: Int,
        streakDays: Int
    ): String {
        val (done, total) = overallProgress(completed)
        val pct = if (total > 0) (done * 100 / total) else 0
        val parts = mutableListOf<String>()
        parts += "Прогресс: $done/$total ($pct%)"
        if (streakDays > 0) parts += "Серия: $streakDays дн."
        if (lastQuizTotal > 0) {
            val quizPct = lastQuizScore * 100 / lastQuizTotal
            parts += "Последний квиз: $quizPct%"
            if (quizPct < 70) parts += "Рекомендую повторение слабых тем"
        }
        if (weak.isNotEmpty()) parts += "Слабые: ${weak.joinToString(", ")}"
        val mastery = categoryMastery(completed)
        val lowCats = mastery.filter { it.value.first * 100 / it.value.second.coerceAtLeast(1) < 50 }.keys
        if (lowCats.isNotEmpty()) parts += "Низкий mastery: ${lowCats.joinToString(", ")}"
        if (done == total && total > 0) parts += "Отлично! Все процедуры пройдены."
        return parts.joinToString(" • ")
    }

    fun adaptiveQuizCount(
        completed: Set<String>,
        weak: Set<String>,
        lastQuizScore: Int,
        lastQuizTotal: Int
    ): Int {
        val base = 4 + (completed.size / 4).coerceAtMost(8)
        val weakBonus = weak.size.coerceAtMost(3)
        val lowScoreBonus = if (lastQuizTotal > 0 && lastQuizScore * 100 / lastQuizTotal < 65) 2 else 0
        return (base + weakBonus + lowScoreBonus).coerceIn(3, 12)
    }

    fun generateQuizQuestions(
        completed: Set<String>,
        count: Int,
        weak: Set<String>
    ): List<QuizQuestion> {
        val pool = allProcedures.filter { it.id in completed }.ifEmpty { return emptyList() }
        val prioritized = pool.sortedByDescending { if (it.category in weak) 2 else 1 }
        val selected = prioritized.shuffled().take(count.coerceAtMost(prioritized.size))
        return selected.mapIndexed { idx, proc ->
            val type = Random.nextInt(5)
            when (type) {
                0 -> { // subtitle match
                    val correct = proc.subtitle
                    val distractors = allProcedures.filter { it.id != proc.id }.shuffled().take(3).map { it.subtitle }
                    val options = (distractors + correct).shuffled()
                    QuizQuestion("q${idx}_${proc.id}", proc.id, "Какая основная тема процедуры «${proc.title}»?", options, options.indexOf(correct))
                }
                1 -> { // category
                    val correct = proc.category
                    val distractors = allProcedures.map { it.category }.distinct().filter { it != correct }.shuffled().take(3)
                    val options = (distractors + correct).shuffled()
                    QuizQuestion("q${idx}_${proc.id}", proc.id, "К какой категории относится «${proc.title}»?", options, options.indexOf(correct))
                }
                2 -> { // from first step text snippet or check
                    val step = proc.steps.firstOrNull()
                    val correct = step?.checks?.firstOrNull() ?: step?.title ?: proc.title
                    val distractors = allProcedures.filter { it.id != proc.id }.flatMap { it.steps.flatMap { s -> s.checks + s.title } }.shuffled().take(3)
                    val options = (distractors + correct).distinct().shuffled().take(4).ifEmpty { listOf(correct, "Другое", "Не знаю", "Пропустить") }
                    QuizQuestion("q${idx}_${proc.id}", proc.id, "Что важно при изучении «${proc.title}»?", options, options.indexOf(correct).coerceAtLeast(0))
                }
                3 -> { // true/false style improved
                    val isTrue = Random.nextBoolean()
                    val statement = if (isTrue) {
                        proc.steps.firstOrNull()?.text?.take(100)?.trim() ?: proc.subtitle
                    } else {
                        "Процедура «${proc.title}» не требует проверки безопасности перед выполнением."
                    }
                    val options = listOf("Верно", "Неверно")
                    val correctIndex = if (isTrue) 0 else 1
                    QuizQuestion("q${idx}_${proc.id}", proc.id, "Верно ли: $statement?", options, correctIndex)
                }
                else -> { // related or path
                    val rel = related(proc.id).firstOrNull()
                    val correct = if (rel != null) allProcedures.find { it.id == rel }?.title ?: "Связанная тема" else proc.category
                    val distractors = allProcedures.filter { it.id != proc.id }.shuffled().take(3).map { it.title }
                    val options = (distractors + correct).distinct().shuffled().take(4)
                    QuizQuestion("q${idx}_${proc.id}", proc.id, "Какая тема наиболее связана с «${proc.title}»?", options, options.indexOf(correct).coerceAtLeast(0))
                }
            }
        }
    }

    fun generateCertificateText(completed: Set<String>, streak: Int, score: Int, total: Int): String {
        val (done, all) = overallProgress(completed)
        val quizNote = if (total > 0) " Квиз: $score/$total." else ""
        return "Учебный сертификат WeldGuide Pro. Пройдено $done из $all процедур. Серия $streak дней.$quizNote Не является официальной квалификацией KUKA."
    }

    fun related(procedureId: String): List<String> {
        val proc = allProcedures.find { it.id == procedureId } ?: return emptyList()
        return allProcedures
            .filter { it.id != procedureId && (it.category == proc.category || learningPath.indexOf(it.id) in (learningPath.indexOf(procedureId) - 1)..(learningPath.indexOf(procedureId) + 1)) }
            .map { it.id }
            .take(3)
    }

    fun estimatedDaysToComplete(completed: Set<String>): Int {
        val remaining = learningPath.count { it !in completed }
        return (remaining / 2).coerceAtLeast(1)
    }
}

data class QuizQuestion(
    val id: String,
    val procedureId: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)
