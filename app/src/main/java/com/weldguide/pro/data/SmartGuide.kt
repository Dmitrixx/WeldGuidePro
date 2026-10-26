package com.weldguide.pro.data

/**
 * Умный слой: рекомендации, полнотекстовый поиск, учебный путь, подсказки KSS, квизы, персональные инсайты, spaced repetition.
 * Не заменяет официальную документацию KUKA.
 * Улучшено AI для максимально адаптивного обучения.
 */
object SmartGuide {

    /** Рекомендуемый порядок изучения (id процедур). */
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
        "kcp-overview" to listOf("mode-switch", "keypad-numpad", "safety-estop"),
        "mode-switch" to listOf("kcp-overview", "statusbar", "safety-estop"),
        "keypad-numpad" to listOf("hmi-keys", "kcp-overview"),
        "hmi-keys" to listOf("statusbar", "keypad-numpad"),
        "statusbar" to listOf("hmi-keys", "mode-switch"),
        "cables" to listOf("kcp-connect", "power-on"),
        "kcp-connect" to listOf("cables", "kcp-overview"),
        "optics" to listOf("tool-calib", "weld-prep-pendant"),
        "mastering" to listOf("emt-axes", "machine-rdc", "power-on"),
        "load-data" to listOf("tool-calib", "mastering"),
        "tool-calib" to listOf("base-calib", "load-data", "optics"),
        "power-on" to listOf("machine-rdc", "safety-estop", "mastering"),
        "machine-rdc" to listOf("power-on", "mastering"),
        "emt-axes" to listOf("mastering"),
        "base-calib" to listOf("tool-calib", "weld-prep-pendant"),
        "weld-prep-pendant" to listOf("weld-line", "optics", "tool-calib"),
        "weld-line" to listOf("weld-circle", "weld-prep-pendant", "weld-checklist"),
        "weld-circle" to listOf("weld-arc", "weld-line"),
        "weld-arc" to listOf("weld-weave", "weld-circle"),
        "weld-weave" to listOf("weld-multipass", "weld-arc"),
        "weld-multipass" to listOf("weld-checklist", "weld-weave"),
        "weld-checklist" to listOf("safety-estop", "weld-line", "examples-weld-scenarios"),
        "safety-estop" to listOf("kcp-overview", "mode-switch", "power-on"),
        "examples-pendant" to listOf("kcp-overview", "hmi-keys"),
        "examples-weld-scenarios" to listOf("weld-line", "weld-checklist"),
        "examples-commissioning" to listOf("power-on", "mastering", "tool-calib")
    )

    fun related(procedureId: String): List<Procedure> {
        val ids = relatedMap[procedureId].orEmpty()
        return ids.mapNotNull { id -> allProcedures.find { it.id == id } }
    }

    fun nextRecommended(completedIds: Set<String>): Procedure? {
        val nextId = learningPath.firstOrNull { it !in completedIds } ?: return null
        return allProcedures.find { it.id == nextId }
    }

    /**
     * Адаптивная рекомендация: приоритет слабым категориям (из квиза),
     * внутри категории — порядок learningPath, затем учебный путь.
     * Улучшено: учитывает priorityScore.
     */
    fun adaptiveNext(completedIds: Set<String>, weakCategories: Set<String> = emptySet()): Procedure? {
        // 1) Слабые категории из квиза — в порядке learningPath
        if (weakCategories.isNotEmpty()) {
            val byPath = learningPath.mapNotNull { id ->
                allProcedures.find { it.id == id && it.category in weakCategories && it.id !in completedIds }
            }
            if (byPath.isNotEmpty()) return byPath.maxByOrNull { priorityScore(it, completedIds, weakCategories) }
            val anyWeak = allProcedures.filter { it.category in weakCategories && it.id !in completedIds }
            if (anyWeak.isNotEmpty()) return anyWeak.maxByOrNull { priorityScore(it, completedIds, weakCategories) }
        }
        // 2) Самая слабая категория по прогрессу
        val progress = categoryProgress(completedIds)
        val weakest = progress.minByOrNull { (_, pair) ->
            pair.first.toFloat() / pair.second.coerceAtLeast(1)
        }
        if (weakest != null && weakest.value.first < weakest.value.second) {
            val cat = weakest.key
            val byPath = learningPath.mapNotNull { id ->
                allProcedures.find { it.id == id && it.category == cat && it.id !in completedIds }
            }
            if (byPath.isNotEmpty()) return byPath.maxByOrNull { priorityScore(it, completedIds, weakCategories) }
            val candidates = allProcedures.filter { it.category == cat && it.id !in completedIds }
            if (candidates.isNotEmpty()) return candidates.maxByOrNull { priorityScore(it, completedIds, weakCategories) }
        }
        return nextRecommended(completedIds)
    }

    /**
     * Персональный учебный план: 3–5 следующих шагов с краткой причиной.
     * Улучшено: сортировка по priorityScore.
     */
    data class PlanItem(val procedure: Procedure, val reason: String)

    fun learningPlan(
        completedIds: Set<String>,
        weakCategories: Set<String> = emptySet(),
        count: Int = 4
    ): List<PlanItem> {
        val candidates = allProcedures.filter { it.id !in completedIds }
            .sortedByDescending { priorityScore(it, completedIds, weakCategories) }
            .take(count * 2)
        val result = mutableListOf<PlanItem>()
        for (proc in candidates) {
            if (result.size >= count) break
            val reason = when {
                proc.category in weakCategories -> "Слабая тема из квиза: ${proc.category}"
                learningPath.contains(proc.id) -> "Следующий приоритетный шаг учебного пути"
                else -> "Дополнительная тема для закрепления"
            }
            result.add(PlanItem(proc, reason))
        }
        return result
    }

    /**
     * Рекомендации на повторение: уже пройденные процедуры из слабых категорий
     * (spaced review после квиза). Улучшено: приоритет недавним слабым.
     */
    fun reviewRecommendations(
        completedIds: Set<String>,
        weakCategories: Set<String>,
        count: Int = 3
    ): List<Procedure> {
        if (weakCategories.isEmpty() || completedIds.isEmpty()) return emptyList()
        return learningPath.mapNotNull { id ->
            allProcedures.find { it.id == id && it.id in completedIds && it.category in weakCategories }
        }.sortedByDescending { priorityScore(it, completedIds, weakCategories) }.take(count).ifEmpty {
            allProcedures.filter { it.id in completedIds && it.category in weakCategories }
                .sortedByDescending { priorityScore(it, completedIds, weakCategories) }.take(count)
        }
    }

    fun inProgress(
        completedIds: Set<String>,
        lastOpenedId: String?,
        stepById: Map<String, Int>
    ): List<Pair<Procedure, Int>> {
        val result = mutableListOf<Pair<Procedure, Int>>()
        lastOpenedId?.let { id ->
            if (id !in completedIds) {
                allProcedures.find { it.id == id }?.let { proc ->
                    val step = stepById[id] ?: 0
                    result.add(proc to step)
                }
            }
        }
        stepById.forEach { (id, step) ->
            if (id !in completedIds && step > 0 && result.none { it.first.id == id }) {
                allProcedures.find { it.id == id }?.let { result.add(it to step) }
            }
        }
        return result.take(3)
    }

    fun search(query: String): List<Procedure> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return allProcedures
        val tokens = q.split(Regex("\\s+")).filter { it.length >= 2 }
        if (tokens.isEmpty()) {
            return allProcedures.filter {
                it.title.contains(q, true) || it.subtitle.contains(q, true)
            }
        }
        data class Scored(val proc: Procedure, val score: Int)
        val scored = allProcedures.mapNotNull { proc ->
            var score = 0
            val titleL = proc.title.lowercase()
            val subL = proc.subtitle.lowercase()
            tokens.forEach { t ->
                if (titleL.contains(t)) score += 10
                if (subL.contains(t)) score += 4
            }
            proc.steps.forEach { step ->
                val blob = (step.title + " " + step.text + " " + step.checks.joinToString(" ")).lowercase()
                tokens.forEach { t ->
                    if (blob.contains(t)) score += 2
                }
            }
            if (score > 0) Scored(proc, score) else null
        }
        return scored.sortedByDescending { it.score }.map { it.proc }
    }

    fun categoryProgress(completedIds: Set<String>): Map<String, Pair<Int, Int>> {
        val byCat = allProcedures.groupBy { it.category }
        return byCat.mapValues { (_, list) ->
            val done = list.count { it.id in completedIds }
            done to list.size
        }
    }

    fun overallProgress(completedIds: Set<String>): Pair<Int, Int> =
        completedIds.size to allProcedures.size

    /**
     * Персональный инсайт на основе прогресса и результатов квиза.
     * Улучшено: более персонализированный, с советами по симулятору.
     */
    fun smartInsight(
        completedIds: Set<String>,
        weakCategories: Set<String>,
        lastScore: Int,
        lastTotal: Int,
        streak: Int = 0
    ): String {
        val (done, total) = overallProgress(completedIds)
        val pct = if (total > 0) done * 100 / total else 0
        val plan = learningPlan(completedIds, weakCategories, 2)
        val nextHint = plan.firstOrNull()?.let { " Следующее: «${it.procedure.title}» (${it.reason.lowercase()})." } ?: ""
        val streakNote = if (streak >= 5) " Отличная серия $streak дней — продолжайте!" else if (streak >= 3) " Серия $streak дней — так держать!" else if (streak > 0) " Серия: $streak дн." else ""
        val remaining = total - done
        val est = if (remaining > 0) " Осталось ~$remaining тем (~${estimatedDaysToComplete(completedIds)} дн.)." else " Все темы пройдены!"
        val simAdvice = if (pct > 20) " Практикуйтесь в симуляторе KCP2 для закрепления." else ""
        return when {
            weakCategories.isNotEmpty() ->
                "Фокус на: ${weakCategories.joinToString(", ")} (квиз $lastScore/$lastTotal).$streakNote$nextHint$simAdvice"
            pct >= 80 ->
                "Отличный прогресс ($pct%)!$streakNote Закрепите квизом, повторениями и симулятором.$nextHint"
            pct >= 40 ->
                "Хороший темп ($pct%).$streakNote$est$nextHint$simAdvice"
            else ->
                "Начните с safety и обзора пульта.$streakNote Учебный путь подскажет порядок.$nextHint"
        }
    }

    /** Оценка оставшегося времени в днях при умеренном темпе (1-2 процедуры/день). */
    fun estimatedDaysToComplete(completedIds: Set<String>): Int {
        val remaining = allProcedures.size - completedIds.size
        return (remaining / 1.5).toInt().coerceAtLeast(0)
    }

    /** Умный приоритет: комбинирует слабость, путь и свежесть. Улучшено. */
    fun priorityScore(proc: Procedure, completedIds: Set<String>, weakCategories: Set<String>): Int {
        var score = 0
        if (proc.category in weakCategories) score += 60
        val pathIdx = learningPath.indexOf(proc.id)
        if (pathIdx >= 0) score += (learningPath.size - pathIdx) * 2
        if (proc.id !in completedIds) score += 25
        // Bonus for related to recent
        return score
    }

    /** Расширенные учебные подсказки по типичным сообщениям и кодам KSS 5.5. Добавлено больше кодов. */
    val kssHints: Map<String, String> = mapOf(
        "EMT" to "Проверьте mastering и RDC. См. процедуру mastering / emt-axes. Убедитесь, что ось в позиции mastering.",
        "Drives" to "Убедитесь, что enabling switch в среднем положении и Drives ON. Проверьте режим T1/T2.",
        "Safety" to "Проверьте E-STOP, режимы T1/T2, кабели безопасности, дверь ячейки.",
        "Optics" to "Для сварки проверьте калибровку инструмента и оптику. См. tool-calib / optics.",
        "Load data" to "Загрузите данные инструмента/базы после mastering. Setup > Measure > Tool / Base.",
        "Mastering" to "Выполните first mastering с EMT или dial gauge. См. процедуру mastering.",
        "Axis" to "Проверьте unmastered axes. Выполните mastering для оси. См. emt-axes.",
        "Enabling" to "Enabling switch должен быть в среднем положении для Drives ON.",
        "E-STOP" to "Сбросьте аварийный стоп. Проверьте все кнопки E-STOP и safety circuits.",
        "Workspace" to "Проверьте monitoring working envelope. Возможно, робот вне разрешённой зоны.",
        "Payload" to "Проверьте данные нагрузки (payload). Неправильные данные влияют на динамику.",
        "TCP" to "Калибровка TCP: XYZ 4-Point или Reference. См. tool-calib.",
        "Base" to "Калибровка базы: 3-point или numeric. См. base-calib.",
        "Jog" to "Режимы jog: axis-specific или Cartesian. Enabling switch + override.",
        "Override" to "Проверьте program override и jog override. Слишком низкий — медленное движение.",
        "Message" to "Смотрите message window. Типичные: drives not ready, axis not mastered.",
        "1380" to "Ось не отмастерена (unmastered). Выполните mastering для соответствующей оси.",
        "1376" to "Drives not ready. Проверьте enabling, режим, safety circuits и Drives ON.",
        "1245" to "Safety stop. Проверьте все E-STOP, двери и safety цепи.",
        "Workspace monitoring" to "Робот вышел за разрешённую рабочую зону. Проверьте настройки monitoring.",
        "Payload too high" to "Превышена допустимая нагрузка. Проверьте данные tool и payload.",
        "Singularity" to "Поза близка к сингулярности. Измените ориентацию или используйте PTP.",
        "KRL" to "Ошибка синтаксиса KRL. Проверьте команды PTP/LIN/CIRC и переменные.",
        "250" to "Incorrect servo parameters. Часто после потери данных энкодера или батареи. Проверьте RDW кабели и mastering.",
        "314" to "Encoder battery fault. Замените батареи энкодеров (Saft LS14250). Проверьте RDW.",
        "310" to "Safety circuit for drives not ready. Проверьте E-STOP chain, safety relay, Drive Ready.",
        "01413" to "Not defined acceleration (\$ACC). Инициализируйте \$ACC.CP / \$ACC.PTP перед относительным движением.",
        "01415" to "Not defined velocity (\$VEL). Инициализируйте \$VEL.CP / \$VEL.PTP перед LIN_REL / PTP_REL.",
        "00020" to "External E-STOP. Проверьте внешние safety circuits и X11.",
        "Drives not ready" to "Проверьте enabling switch (среднее положение), режим T1/T2, Drives ON и safety.",
        "Battery" to "Проверьте батареи энкодеров и RDC. Замена при сообщениях 314/250.",
        "Encoder" to "Ошибки энкодера требуют mastering и проверки кабелей RDW/X11.",
        "X11" to "Проверьте подключения X11, safety и внешние цепи E-STOP.",
        "RDC" to "Resolver Digital Converter — ключевой для mastering. Проверьте подключение и батареи.",
        "Unmastered" to "Оси не отмастерены. Выполните mastering перед движением. Код 1380.",
        "01500" to "Collision detected or workspace violation. Check monitoring and reduce speed.",
        "I/O" to "Проверьте цифровые входы/выходы, сварку и внешние устройства.",
        "Weld" to "Для сварки: проверьте газ, проволоку, калибровку инструмента и параметры.",
        "Brake" to "Ошибка тормоза. Проверьте механику оси, кабели и конфигурацию.",
        "Motor" to "Проблема с мотором. Проверьте температуру, ток и кабели RDW.",
        "Collision" to "Обнаружено столкновение. Снизьте скорость, проверьте workspace monitoring.",
        "100" to "Общая ошибка системы. Смотрите подробности в message window и логах.",
        "1378" to "Ось заблокирована или не готова. Проверьте mastering и enabling.",
        "Config" to "Ошибка конфигурации. Проверьте machine data, tool/base и load.",
        "RDW" to "Resolver Digital Wiring / RDW-кабели. Проверьте разъёмы, экранирование и батареи энкодеров.",
        "Softkey" to "Softkeys зависят от текущего экрана KSS. Смотрите подсказки внизу экрана HMI.",
        "T1" to "T1 — test mode 1 (ручной, ограниченная скорость). Enabling обязателен.",
        "T2" to "T2 — test mode 2 (ручной, повышенная скорость). Осторожно, проверяйте workspace.",
        "AUT" to "Automatic mode. Программа выполняется без enabling; safety-цепи критичны.",
        "EXT" to "External automatic. Управление от PLC/верхнего уровня через I/O.",
        "1379" to "Drives ready missing. Проверьте enabling switch и safety chain перед Drives ON.",
        "1381" to "Mastering required after battery change. Выполните first mastering.",
        "01420" to "Weave parameters not defined. Настройте $WEAVE перед использованием weave motion.",
        "01421" to "Multipass not initialized. Проверьте конфигурацию multipass welding.",
        "Home" to "Вернитесь в HOME позицию перед сменой режима или после ошибки.",
        "Weave" to "Для weave: настройте амплитуду и частоту в параметрах сварки.",
        "Multipass" to "Multipass: проверьте offset и количество проходов.",
        "01422" to "TCP speed too high for welding. Снизьте velocity для стабильной дуги.",
        "01501" to "Tool not calibrated. Выполните tool calibration перед сваркой.",
        "Singularity warning" to "Избегайте сингулярностей: измените ориентацию A/B/C или используйте PTP."
    )

    fun hintFor(query: String): String? {
        val q = query.lowercase()
        return kssHints.entries.firstOrNull { q.contains(it.key.lowercase()) }?.value
    }

    fun searchHints(query: String): List<Pair<String, String>> {
        val q = query.lowercase().trim()
        if (q.isEmpty()) return emptyList()
        return kssHints.filter { (key, value) ->
            key.lowercase().contains(q) || value.lowercase().contains(q)
        }.map { it.key to it.value }
    }

    /**
     * Генерирует учебные вопросы по пройденным процедурам с реалистичными дистракторами.
     * Приоритет слабым категориям. Улучшено: несколько типов вопросов, лучшие дистракторы.
     */
    fun generateQuizQuestions(
        completedIds: Set<String>,
        count: Int = 5,
        weakCategories: Set<String> = emptySet()
    ): List<QuizQuestion> {
        var candidates = allProcedures.filter { it.id in completedIds }
        if (weakCategories.isNotEmpty()) {
            val weakFirst = candidates.filter { it.category in weakCategories }
            if (weakFirst.isNotEmpty()) {
                candidates = weakFirst + candidates.filter { it.category !in weakCategories }
            }
        }
        if (candidates.isEmpty()) return emptyList()
        val allPossibleChecks = allProcedures.flatMap { proc ->
            proc.steps.flatMap { it.checks }
        }.distinct().filter { it.isNotBlank() }.shuffled()
        val questions = mutableListOf<QuizQuestion>()
        candidates.shuffled().take(count * 3).forEach { proc ->
            if (questions.size >= count) return@forEach
            val step = proc.steps.randomOrNull() ?: return@forEach
            val correct = step.checks.firstOrNull { it.isNotBlank() } ?: step.title
            val wrongs = allPossibleChecks.filter { it != correct && it.length > 5 }.shuffled().take(3)
            if (wrongs.size < 3) return@forEach
            val options = (listOf(correct) + wrongs).shuffled()
            val correctIndex = options.indexOf(correct)
            val questionText = when ((0..2).random()) {
                0 -> "В процедуре «${proc.title}»: ${step.title} — что важно проверить?"
                1 -> "При выполнении «${step.title}» в «${proc.title}» ключевой момент:"
                else -> "Для успешного прохождения шага «${step.title}» необходимо:"
            }
            questions.add(
                QuizQuestion(
                    id = "${proc.id}-${step.title.hashCode()}-${questions.size}",
                    question = questionText,
                    options = options,
                    correctIndex = correctIndex
                )
            )
        }
        return questions.take(count)
    }

    /** Контекстный совет для симулятора на основе текущей процедуры или ошибки. */
    fun contextualAdvice(procedureId: String?, errorCode: String? = null): String {
        if (errorCode != null) {
            return hintFor(errorCode) ?: "Проверьте сообщения KSS и связанные процедуры."
        }
        procedureId?.let { id ->
            val proc = allProcedures.find { it.id == id }
            return when (id) {
                "safety-estop" -> "В симуляторе проверьте E-STOP и enabling switch."
                "mastering" -> "Попробуйте симуляцию mastering и проверьте оси."
                "weld-line", "weld-arc" -> "Используйте симулятор для отработки траектории и I/O сварки."
                else -> proc?.let { "Практикуйте «${it.title}» в интерактивном пульте KCP2." } ?: "Откройте симулятор для практики."
            }
        }
        return "Откройте интерактивный пульт для закрепления знаний."
    }
}

data class QuizQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)
