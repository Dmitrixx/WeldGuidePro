package com.weldguide.pro.data

import java.time.LocalDate

/**
 * Умный слой: адаптивные рекомендации, полнотекстовый поиск, учебный путь,
 * подсказки KSS, квизы с реалистичными дистракторами, персональные инсайты,
 * spaced review. Не заменяет официальную документацию KUKA.
 * Максимально адаптивное обучение.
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

    private val relatedMap: Map<String, List<String>> = mapOf(
        "safety-estop" to listOf("mode-switch", "kcp-overview", "power-on"),
        "kcp-overview" to listOf("mode-switch", "hmi-keys", "keypad-numpad", "statusbar"),
        "mode-switch" to listOf("power-on", "statusbar", "safety-estop"),
        "mastering" to listOf("emt-axes", "load-data", "tool-calib", "base-calib"),
        "tool-calib" to listOf("base-calib", "weld-prep-pendant", "optics"),
        "base-calib" to listOf("tool-calib", "weld-line", "weld-circle"),
        "weld-line" to listOf("weld-circle", "weld-arc", "weld-weave", "weld-multipass"),
        "weld-arc" to listOf("weld-multipass", "weld-checklist", "weld-weave"),
        "weld-weave" to listOf("weld-arc", "weld-multipass"),
        "cables" to listOf("kcp-connect", "machine-rdc"),
        "optics" to listOf("weld-prep-pendant", "tool-calib")
    )

    private val kssHints: Map<String, String> = mapOf(
        "01420" to "Battery low — проверьте батарею RDC / KCP. Учебная подсказка.",
        "01421" to "Encoder error — проверьте кабель энкодера и mastering.",
        "01422" to "X11 safety — проверьте цепь безопасности X11.",
        "01501" to "RDC communication — перезапуск / кабели.",
        "01502" to "Axis card error — проверьте подключение осей.",
        "weave" to "Weave: амплитуда и частота в программе KRL. Проверьте TCP.",
        "multipass" to "Multipass: смещения по слоям. Используйте base/tool правильно.",
        "home" to "HOME position — безопасная позиция перед стартом программы.",
        "singularity" to "Сингулярность — избегайте вытянутых позиций A2/A3/A5.",
        "estop" to "E-STOP нажат — сбросьте и проверьте цепь безопасности.",
        "drives" to "Drives OFF — включите приводы после проверки зоны.",
        "tcp" to "TCP калибровка — проверьте инструмент и точки.",
        "base" to "Base калибровка — используйте 3-точечный или 4-точечный метод."
    )

    fun overallProgress(completedIds: Set<String>): Pair<Int, Int> {
        val total = allProcedures.size.coerceAtLeast(learningPath.size)
        val done = completedIds.count { it in learningPath || allProcedures.any { p -> p.id == it } }
        return done to total
    }

    fun smartInsight(
        completedIds: Set<String>,
        weakCategories: Set<String>,
        lastScore: Int,
        lastTotal: Int,
        streak: Int
    ): String {
        val (done, total) = overallProgress(completedIds)
        val pct = if (total > 0) done * 100 / total else 0
        val days = estimatedDaysToComplete(completedIds)
        val quiz = if (lastTotal > 0) " Последний квиз: $lastScore/$lastTotal." else ""
        val weak = if (weakCategories.isNotEmpty()) " Слабые категории: ${weakCategories.joinToString()}." else ""
        val streakTxt = if (streak > 1) " Серия $streak дней!" else ""
        val focus = dailyFocus(completedIds, weakCategories)
        return "Прогресс $pct% ($done/$total). Осталось ~$days дней при умеренном темпе.$quiz$weak$streakTxt Фокус сегодня: $focus Откройте симулятор KCP2 для практики."
    }

    fun dailyFocus(completedIds: Set<String>, weakCategories: Set<String>): String {
        val next = adaptiveNext(completedIds, weakCategories)
        return if (next != null) {
            allProcedures.find { it.id == next }?.title ?: next
        } else "Повторение или практика в симуляторе"
    }

    fun estimatedDaysToComplete(completedIds: Set<String>): Int {
        val remaining = learningPath.count { it !in completedIds }
        return (remaining / 3).coerceAtLeast(1)
    }

    fun adaptiveNext(completedIds: Set<String>, weakCategories: Set<String>): String? {
        // Priority: weak categories first, then learning path order
        val weakProcs = allProcedures.filter { it.category in weakCategories && it.id !in completedIds }
        if (weakProcs.isNotEmpty()) return weakProcs.first().id
        return learningPath.firstOrNull { it !in completedIds }
    }

    fun learningPlan(completedIds: Set<String>, weakCategories: Set<String>): List<Pair<String, String>> {
        val plan = mutableListOf<Pair<String, String>>()
        adaptiveNext(completedIds, weakCategories)?.let { plan.add(it to "Следующий приоритет") }
        learningPath.filter { it !in completedIds }.take(4).forEach { id ->
            if (plan.none { it.first == id }) plan.add(id to "По учебному пути")
        }
        return plan.take(5)
    }

    fun reviewRecommendations(completedIds: Set<String>, weakCategories: Set<String>): List<String> {
        return allProcedures
            .filter { it.id in completedIds && it.category in weakCategories }
            .sortedBy { learningPath.indexOf(it.id) }
            .map { it.id }
            .take(5)
    }

    fun search(query: String): List<Procedure> {
        if (query.isBlank()) return emptyList()
        val q = query.lowercase()
        return allProcedures.filter { proc ->
            proc.title.lowercase().contains(q) ||
            proc.subtitle.lowercase().contains(q) ||
            proc.category.lowercase().contains(q) ||
            proc.icon.contains(q) ||
            proc.steps.any { it.title.lowercase().contains(q) || it.text.lowercase().contains(q) || it.checks.any { c -> c.lowercase().contains(q) } }
        }.sortedByDescending { relevance(it, q) }
    }

    private fun relevance(proc: Procedure, q: String): Int {
        var score = 0
        if (proc.title.lowercase().contains(q)) score += 15
        if (proc.subtitle.lowercase().contains(q)) score += 8
        if (proc.category.lowercase().contains(q)) score += 6
        proc.steps.forEach { 
            if (it.title.lowercase().contains(q)) score += 4
            if (it.text.lowercase().contains(q)) score += 2
            if (it.checks.any { c -> c.lowercase().contains(q) }) score += 3
        }
        return score
    }

    fun related(id: String): List<String> = relatedMap[id] ?: emptyList()

    fun hintFor(codeOrKey: String): String? = kssHints[codeOrKey]

    fun searchHints(query: String): List<Pair<String, String>> =
        kssHints.filter { it.key.contains(query, true) || it.value.contains(query, true) }.toList()

    fun adaptiveQuizCount(completedIds: Set<String>, weakCategories: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = 5
        val weakBonus = weakCategories.size.coerceAtMost(3)
        val scoreRatio = if (lastTotal > 0) lastScore.toFloat() / lastTotal else 1f
        val penalty = if (scoreRatio < 0.6f) 2 else 0
        return (base + weakBonus + penalty).coerceIn(5, 12)
    }

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        val source = allProcedures.filter { it.id in completedIds }.ifEmpty { allProcedures.take(8) }
        val prioritized = source.sortedByDescending { if (it.category in weakCategories) 2 else 1 }
        return prioritized.take(count).mapIndexed { idx, proc ->
            val step = proc.steps.randomOrNull() ?: proc.steps.first()
            val correct = step.title
            val distractors = allProcedures.flatMap { it.steps }.filter { it.title != correct }.shuffled().take(3).map { it.title }
            val options = (listOf(correct) + distractors).shuffled()
            QuizQuestion(
                id = "${proc.id}-q$idx",
                procedureId = proc.id,
                question = "Какой из шагов относится к процедуре «${proc.title}»?",
                options = options,
                correctIndex = options.indexOf(correct)
            )
        }
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, lastScore: Int, lastTotal: Int): String {
        val (done, total) = overallProgress(completedIds)
        val pct = if (total > 0) done * 100 / total else 0
        val date = LocalDate.now().toString()
        return """Сертификат прогресса WeldGuide Pro
Дата: $date
Пройдено: $done из $total ($pct%)
Серия дней: $streak
Последний квиз: $lastScore/$lastTotal
Продолжайте обучение в симуляторе KCP2!
Это учебный документ, не официальная квалификация KUKA.""".trimIndent()
    }

    fun contextualAdvice(procedureId: String?, errorCode: String?): String {
        errorCode?.let { hintFor(it) }?.let { return it }
        procedureId?.let { id ->
            allProcedures.find { it.id == id }?.let { 
                val rel = related(id).joinToString()
                return "Совет: ${it.subtitle}. Проверьте связанные: $rel" 
            }
        }
        return "Используйте симулятор KCP2 для отработки. Проверьте режим и enabling."
    }
}

data class QuizQuestion(
    val id: String,
    val procedureId: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)
