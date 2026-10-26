package com.weldguide.pro.data

/**
 * Умный слой: рекомендации, полнотекстовый поиск, учебный путь, подсказки KSS, квизы, персональные инсайты.
 * Не заменяет официальную документацию KUKA.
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
     * Адаптивная рекомендация: приоритет слабым категориям (из квиза или прогресса), затем учебный путь.
     */
    fun adaptiveNext(completedIds: Set<String>, weakCategories: Set<String> = emptySet()): Procedure? {
        for (cat in weakCategories) {
            val candidates = allProcedures.filter { it.category == cat && it.id !in completedIds }
            if (candidates.isNotEmpty()) return candidates.first()
        }
        val progress = categoryProgress(completedIds)
        val weakest = progress.minByOrNull { (_, pair) ->
            pair.first.toFloat() / pair.second.coerceAtLeast(1)
        }
        if (weakest != null && weakest.value.first < weakest.value.second) {
            val cat = weakest.key
            val candidates = allProcedures.filter { it.category == cat && it.id !in completedIds }
            if (candidates.isNotEmpty()) return candidates.first()
        }
        return nextRecommended(completedIds)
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
     */
    fun smartInsight(
        completedIds: Set<String>,
        weakCategories: Set<String>,
        lastScore: Int,
        lastTotal: Int
    ): String {
        val (done, total) = overallProgress(completedIds)
        val pct = if (total > 0) done * 100 / total else 0
        return when {
            weakCategories.isNotEmpty() -> "Фокус: ${weakCategories.joinToString(", ")} (последний квиз $lastScore/$lastTotal). Продолжайте практики по слабым темам."
            pct >= 80 -> "Отличный прогресс ($pct%)! Рекомендуем закрепить знания квизом и симулятором."
            pct >= 40 -> "Хороший темп ($pct%). Следуйте рекомендациям — это ускорит освоение."
            else -> "Начните с safety и обзора пульта. Учебный путь подскажет порядок."
        }
    }

    /** Расширенные учебные подсказки по типичным сообщениям и кодам KSS 5.5. */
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
        "Config" to "Ошибка конфигурации. Проверьте machine data, tool/base и load."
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
     * Генерирует учебные вопросы по пройденным процедурам с реалистичными дистракторами из других процедур.
     * Приоритет слабым категориям если указаны.
     */
    fun generateQuizQuestions(completedIds: Set<String>, count: Int = 5, weakCategories: Set<String> = emptySet()): List<QuizQuestion> {
        var candidates = allProcedures.filter { it.id in completedIds }
        if (weakCategories.isNotEmpty()) {
            val weakFirst = candidates.filter { it.category in weakCategories }
            if (weakFirst.isNotEmpty()) candidates = weakFirst + candidates.filter { it.category !in weakCategories }
        }
        if (candidates.isEmpty()) return emptyList()
        val allPossibleChecks = allProcedures.flatMap { proc ->
            proc.steps.flatMap { it.checks }
        }.distinct().filter { it.isNotBlank() }.shuffled()
        val questions = mutableListOf<QuizQuestion>()
        candidates.shuffled().take(count * 2).forEach { proc ->
            if (questions.size >= count) return@forEach
            val step = proc.steps.randomOrNull() ?: return@forEach
            val correct = step.checks.firstOrNull { it.isNotBlank() } ?: step.title
            val wrongs = allPossibleChecks.filter { it != correct && it.length > 5 }.shuffled().take(3)
            if (wrongs.size < 3) return@forEach
            val options = (listOf(correct) + wrongs).shuffled()
            val correctIndex = options.indexOf(correct)
            questions.add(
                QuizQuestion(
                    id = "${proc.id}-${step.title.hashCode()}",
                    question = "В процедуре «${proc.title}»: ${step.title} — что важно?",
                    options = options,
                    correctIndex = correctIndex
                )
            )
        }
        return questions.take(count)
    }
}

data class QuizQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)
