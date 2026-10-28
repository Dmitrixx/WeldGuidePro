package com.weldguide.pro.data

import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

/**
 * Максимально умный слой WeldGuide Pro.
 * Адаптивные рекомендации, SM-2-подобный spaced repetition, полнотекстовый поиск,
 * расширенные KSS-подсказки, персональные daily tips, улучшенные квизы,
 * mastery-аналитика и контекстный совет.
 * Не заменяет официальную документацию KUKA и обучение оператора.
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
        "Battery" to "Низкий заряд батареи контроллера: риск потери данных mastering/программы. Замените или зарядите по инструкции.",
        "Encoder" to "Ошибка энкодера оси: проверьте кабели, разъёмы, состояние RDC и выполните mastering в T1.",
        "X11" to "Безопасность X11: проверьте E-STOP, ограждения, двери и цепи безопасности перед включением приводов.",
        "RDC" to "RDC/Resolver: проверьте питание, кабели и диагностику. Часто связана с mastering или перегревом.",
        "Drives" to "Приводы не ON: режим T1/T2, E-STOP сброшен, enabling, нет активных ошибок в сообщениях.",
        "Mastering" to "Требуется mastering: только в T1, на низкой скорости, с соблюдением всех правил безопасности.",
        "Safety" to "Перед любым движением: зона свободна, E-STOP доступен, ограждения закрыты, enabling в центре.",
        "TCP" to "Неверный TCP сильно влияет на траекторию сварки. Перекалибруйте инструмент и базу.",
        "Load" to "Load data неверны → неправильная динамика и риск overload. Проверьте массу и центр тяжести.",
        "Overload" to "Перегрузка: снизьте скорость, проверьте нагрузку, механические упоры и траекторию.",
        "Collision" to "Возможное столкновение: немедленно STOP, осмотрите зону, скорректируйте точки или скорость.",
        "Axis" to "Ошибка оси: limits, mastering, кабели, тормоза. Смотрите конкретное сообщение KSS.",
        "Jog" to "JOG недоступен: режим T1/T2, enabling удерживается в центре, Drives ON, нет safety stop.",
        "Teach" to "Режим обучения (T1): низкая скорость, постоянный контроль, подтверждение точек.",
        "Program" to "Ошибка KRL: синтаксис, несуществующие точки, I/O, пределы осей. Используйте проверку в симуляторе.",
        "I/O" to "Проблемы I/O: сигналы не соответствуют ожидаемым. Проверьте проводку, статус в HMI и логику программы.",
        "Safety stop" to "Safety stop: сбросьте причину (E-STOP, ограждение), затем ACK.",
        "Deadman" to "Enabling/deadman: только центральное положение разрешает движение в T1/T2. Паника — полный стоп.",
        "Enabling" to "Enabling не активен. Удерживайте в среднем положении для JOG или запуска.",
        "ACK" to "После устранения причины нажмите ACK для сброса сообщения.",
        "Message" to "Читайте полный текст сообщения KSS — он указывает точную причину и часто код.",
        "Calibration" to "Нужна калибровка Tool или Base. Неточные значения → плохой шов.",
        "Base" to "Неверная база смещает все точки программы. Перекалибруйте или проверьте выбор Base.",
        "Tool" to "Tool/TCP: критично для сварки. Проверьте номер инструмента и калибровку.",
        "Weave" to "Weave: amplitude, frequency, type (sin/triangle) и plane влияют на ширину и качество шва.",
        "Arc" to "Параметры дуги (voltage, current, wire feed, gas) должны соответствовать материалу, толщине и газу.",
        "Multipass" to "Многопроход: правильная последовательность, offsets между проходами, контроль межпроходной температуры.",
        "Heat" to "Тепловложение влияет на зону термического влияния. Контролируйте скорость и ток.",
        "Gas" to "Защитный газ: тип, расход и качество критичны для качества шва (особенно нержавейка/алюминий).",
        "Wire" to "Проволока: диаметр, марка, состояние подающего механизма и контактного наконечника."
    )

    fun hintFor(code: String): String? =
        kssHints.entries.firstOrNull { code.contains(it.key, ignoreCase = true) }?.value

    fun contextualAdvice(procedureId: String?, errorCode: String?): String {
        errorCode?.let { hintFor(it) }?.let { return "⚠ $it" }
        procedureId?.let { id ->
            allProcedures.find { it.id == id }?.let { p ->
                val nextRelated = related(id).firstOrNull()
                val relatedNote = nextRelated?.let { rel ->
                    " Связано: ${allProcedures.find { it.id == rel }?.title}."
                } ?: ""
                return "Совет: внимательно отработайте шаги «${p.title}» на симуляторе KCP2.$relatedNote"
            }
        }
        return "Используйте симулятор для безопасной отработки. При любых сообщениях KSS — читайте их полностью."
    }

    fun overallProgress(completed: Set<String>): Pair<Int, Int> =
        completed.size to allProcedures.size

    fun categoryMastery(completed: Set<String>): Map<String, Pair<Int, Int>> {
        val byCat = allProcedures.groupBy { it.category }
        return byCat.mapValues { (_, procs) ->
            procs.count { it.id in completed } to procs.size
        }
    }

    /** SM-2 inspired ease factor (simplified, stored implicitly via days) */
    private fun intervalDays(id: String, lastReviewed: Map<String, Long>, successStreak: Int = 1): Int {
        val base = if (id in learningPath) 3 else 5
        return (base * successStreak.coerceAtMost(5)).coerceIn(2, 21)
    }

    private fun priorityScore(
        id: String,
        completed: Set<String>,
        weak: Set<String>,
        lastReviewed: Map<String, Long>
    ): Double {
        val proc = allProcedures.find { it.id == id } ?: return 0.0
        val today = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
        val daysSince = today - (lastReviewed[id] ?: 0L)
        var score = 8.0
        if (proc.category in weak) score += 35.0
        if (id !in completed) score += 25.0
        val due = daysSince >= intervalDays(id, lastReviewed)
        if (due) score += 20.0 + (daysSince * 0.8).coerceAtMost(18.0)
        val pathIdx = learningPath.indexOf(id)
        if (pathIdx >= 0) score += (learningPath.size - pathIdx) * 0.6
        return score
    }

    fun adaptiveNext(completed: Set<String>, weak: Set<String>, lastReviewed: Map<String, Long> = emptyMap()): String? {
        val candidates = learningPath.filter { it !in completed }
        if (candidates.isEmpty()) {
            // if path done, pick highest priority review
            return reviewRecommendations(completed, weak, lastReviewed).firstOrNull()
        }
        return candidates.maxByOrNull { priorityScore(it, completed, weak, lastReviewed) }
    }

    fun learningPlan(
        completed: Set<String>,
        weak: Set<String>,
        lastReviewed: Map<String, Long> = emptyMap()
    ): List<Pair<String, String>> {
        return learningPath.filter { it !in completed }
            .sortedByDescending { priorityScore(it, completed, weak, lastReviewed) }
            .take(4)
            .map { id ->
                val proc = allProcedures.find { it.id == id }
                val reason = when {
                    proc?.category in weak -> "⚠ Слабая категория: ${proc?.category}"
                    else -> "Высокий приоритет в учебном пути"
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
                val due = daysSince >= intervalDays(id, lastReviewed)
                cat in weak || due
            }
            .sortedByDescending { priorityScore(it, completed, weak, lastReviewed) }
            .take(6)
    }

    fun search(query: String): List<Procedure> {
        if (query.isBlank()) return emptyList()
        val q = query.lowercase().trim()
        return allProcedures.map { proc ->
            var score = 0
            if (proc.title.lowercase().contains(q)) score += 15
            if (proc.subtitle.lowercase().contains(q)) score += 8
            if (proc.category.lowercase().contains(q)) score += 5
            proc.steps.forEach { step ->
                if (step.title.lowercase().contains(q)) score += 4
                if (step.text.lowercase().contains(q)) score += 3
                step.checks.forEach { if (it.lowercase().contains(q)) score += 2 }
                step.legend.forEach { if (it.title.lowercase().contains(q) || it.desc.lowercase().contains(q)) score += 1 }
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
        if (streakDays > 0) parts += "🔥 Серия: $streakDays дн."
        if (lastQuizTotal > 0) {
            val quizPct = lastQuizScore * 100 / lastQuizTotal
            parts += "Квиз: $quizPct%"
            if (quizPct < 70) parts += "Нужно повторение"
        }
        if (weak.isNotEmpty()) parts += "Слабые: ${weak.joinToString()}"
        val lowMastery = categoryMastery(completed)
            .filter { (it.value.first * 100 / it.value.second.coerceAtLeast(1)) < 50 }
            .keys
        if (lowMastery.isNotEmpty()) parts += "Низкий mastery: ${lowMastery.joinToString()}"
        if (done == total && total > 0) parts += "✅ Все процедуры пройдены! Переходите к повторениям и квизам."
        return parts.joinToString(" • ")
    }

    fun dailyTip(weak: Set<String>, completed: Set<String>): String {
        val tips = listOf(
            "Всегда проверяйте зону и E-STOP перед включением приводов.",
            "В T1 enabling должен быть строго в центральном положении.",
            "Неверный TCP или Base — главная причина плохого шва на роботе.",
            "Перед AUT обязательно прогоните программу в T1 на низкой скорости.",
            "Читайте полный текст сообщений KSS — там почти всегда точная причина.",
            "Load data влияют на динамику. Неправильные → риск overload или плохая точность.",
            "Для сварки критичны: газ, скорость, ток/напряжение и межпроходная температура.",
            "Mastering делайте только в T1 и только когда уверены в безопасности."
        )
        val weakTip = when {
            "safety" in weak.map { it.lowercase() } || weak.any { it.contains("safe", true) } ->
                "Приоритет безопасности: отрабатывайте E-STOP и enabling до автоматизма."
            weak.any { it.contains("weld", true) || it.contains("arc", true) } ->
                "По сварке: проверьте параметры дуги и weave на симуляторе."
            else -> tips.random()
        }
        val next = adaptiveNext(completed, weak)
        val nextNote = next?.let { " Рекомендую сегодня: ${allProcedures.find { p -> p.id == it }?.title}." } ?: ""
        return weakTip + nextNote
    }

    fun adaptiveQuizCount(
        completed: Set<String>,
        weak: Set<String>,
        lastQuizScore: Int,
        lastQuizTotal: Int
    ): Int {
        val base = 5 + (completed.size / 5).coerceAtMost(6)
        val weakBonus = weak.size.coerceAtMost(4)
        val lowScoreBonus = if (lastQuizTotal > 0 && lastQuizScore * 100 / lastQuizTotal < 65) 3 else 0
        return (base + weakBonus + lowScoreBonus).coerceIn(4, 15)
    }

    fun generateQuizQuestions(
        completed: Set<String>,
        count: Int,
        weak: Set<String>
    ): List<QuizQuestion> {
        val pool = allProcedures.filter { it.id in completed }.ifEmpty { return emptyList() }
        val prioritized = pool.sortedByDescending { if (it.category in weak) 3 else 1 }
        val selected = prioritized.shuffled().take(count.coerceAtMost(prioritized.size))
        return selected.mapIndexed { idx, proc ->
            val type = Random.nextInt(6)
            when (type) {
                0 -> {
                    val correct = proc.subtitle
                    val distractors = allProcedures.filter { it.id != proc.id }.shuffled().take(3).map { it.subtitle }
                    val options = (distractors + correct).shuffled()
                    QuizQuestion("q${idx}_${proc.id}", proc.id, "Основная тема «${proc.title}»?", options, options.indexOf(correct))
                }
                1 -> {
                    val correct = proc.category
                    val distractors = allProcedures.map { it.category }.distinct().filter { it != correct }.shuffled().take(3)
                    val options = (distractors + correct).shuffled()
                    QuizQuestion("q${idx}_${proc.id}", proc.id, "Категория процедуры «${proc.title}»?", options, options.indexOf(correct))
                }
                2 -> {
                    val step = proc.steps.firstOrNull()
                    val correct = step?.checks?.firstOrNull() ?: step?.title ?: proc.title
                    val distractors = allProcedures.filter { it.id != proc.id }
                        .flatMap { it.steps.flatMap { s -> s.checks + s.title } }
                        .shuffled().take(3)
                    val options = (distractors + correct).distinct().shuffled().take(4)
                        .ifEmpty { listOf(correct, "Другое", "Не знаю", "Пропустить") }
                    QuizQuestion("q${idx}_${proc.id}", proc.id, "Что важно при «${proc.title}»?", options, options.indexOf(correct).coerceAtLeast(0))
                }
                3 -> {
                    val isTrue = Random.nextBoolean()
                    val statement = if (isTrue) {
                        proc.steps.firstOrNull()?.text?.take(120)?.trim() ?: proc.subtitle
                    } else {
                        "Процедура «${proc.title}» не требует проверки безопасности и enabling."
                    }
                    QuizQuestion("q${idx}_${proc.id}", proc.id, "Верно ли утверждение: $statement", listOf("Верно", "Неверно"), if (isTrue) 0 else 1)
                }
                4 -> {
                    val rel = related(proc.id).firstOrNull()
                    val correct = if (rel != null) allProcedures.find { it.id == rel }?.title ?: "Связанная" else proc.category
                    val distractors = allProcedures.filter { it.id != proc.id }.shuffled().take(3).map { it.title }
                    val options = (distractors + correct).distinct().shuffled().take(4)
                    QuizQuestion("q${idx}_${proc.id}", proc.id, "Наиболее связанная тема с «${proc.title}»?", options, options.indexOf(correct).coerceAtLeast(0))
                }
                else -> {
                    val hint = kssHints.values.random()
                    val correct = "См. подсказку KSS и отрабатывайте на симуляторе"
                    val options = listOf(correct, "Игнорировать сообщение", "Сразу в AUT", "Отключить safety").shuffled()
                    QuizQuestion("q${idx}_${proc.id}", proc.id, "Как правильно реагировать на типичное сообщение KSS?", options, options.indexOf(correct))
                }
            }
        }
    }

    fun generateCertificateText(completed: Set<String>, streak: Int, score: Int, total: Int): String {
        val (done, all) = overallProgress(completed)
        val quizNote = if (total > 0) " Последний квиз: $score/$total." else ""
        return "Учебный сертификат WeldGuide Pro. Пройдено $done из $all процедур. Серия $streak дней.$quizNote Не является официальной квалификацией KUKA."
    }

    fun related(procedureId: String): List<String> {
        val proc = allProcedures.find { it.id == procedureId } ?: return emptyList()
        val pathIdx = learningPath.indexOf(procedureId)
        return allProcedures
            .filter { it.id != procedureId && (it.category == proc.category || (pathIdx >= 0 && learningPath.indexOf(it.id) in (pathIdx - 1)..(pathIdx + 1))) }
            .map { it.id }
            .distinct()
            .take(4)
    }

    fun estimatedDaysToComplete(completed: Set<String>): Int {
        val remaining = learningPath.count { it !in completed }
        return max(1, remaining / 2)
    }
}

data class QuizQuestion(
    val id: String,
    val procedureId: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)
