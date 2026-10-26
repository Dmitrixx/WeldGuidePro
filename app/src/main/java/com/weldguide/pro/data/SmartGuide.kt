package com.weldguide.pro.data

/**
 * Умный слой: рекомендации, полнотекстовый поиск, учебный путь, подсказки KSS.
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

    /**
     * Следующая процедура в учебном пути, которую ещё не прошли.
     * Если все пройдены — null.
     */
    fun nextRecommended(completedIds: Set<String>): Procedure? {
        val nextId = learningPath.firstOrNull { it !in completedIds } ?: return null
        return allProcedures.find { it.id == nextId }
    }

    /**
     * Адаптивная рекомендация: приоритет категориям с низким прогрессом.
     */
    fun adaptiveNext(completedIds: Set<String>): Procedure? {
        val progress = categoryProgress(completedIds)
        val weakestCat = progress.minByOrNull { (it.value.first.toFloat() / it.value.second.coerceAtLeast(1)) }?.key
        if (weakestCat != null) {
            val candidates = allProcedures.filter { it.category == weakestCat && it.id !in completedIds }
            if (candidates.isNotEmpty()) return candidates.first()
        }
        return nextRecommended(completedIds)
    }

    /**
     * Процедуры «в процессе»: есть сохранённый шаг, но не completed.
     */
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
                    if (step > 0 || id == lastOpenedId) result.add(proc to step)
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

    /**
     * Полнотекстовый поиск: title, subtitle, шаги (title + text + checks).
     * Простая релевантность: совпадение в title выше.
     * Также ищет в подсказках KSS.
     */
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

    /** Простые подсказки по типичным сообщениям KSS 5.5 (учебные). */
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
        "Message" to "Смотрите message window. Типичные: drives not ready, axis not mastered."
    )

    fun hintFor(query: String): String? {
        val q = query.lowercase()
        return kssHints.entries.firstOrNull { q.contains(it.key.lowercase()) }?.value
    }

    /**
     * Поиск подсказок по коду/сообщению KSS.
     */
    fun searchHints(query: String): List<Pair<String, String>> {
        val q = query.lowercase().trim()
        if (q.isEmpty()) return emptyList()
        return kssHints.filter { (key, value) ->
            key.lowercase().contains(q) || value.lowercase().contains(q)
        }.map { it.key to it.value }
    }
}
