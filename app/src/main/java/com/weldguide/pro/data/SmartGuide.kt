package com.weldguide.pro.data

import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Maximally intelligent offline layer for WeldGuide Pro v1.17.0.
 * Adaptive recommendations, diagnostics, parameter suggestions with heat-input estimates,
 * SM-2 spaced repetition, expanded quiz analytics, symptom diagnosis and contextual guidance.
 * Does NOT replace official KUKA documentation, WPS or safety assessment.
 */
object SmartGuide {

    data class QuizQuestion(
        val procedureId: String,
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val explanation: String = ""
    )

    data class WeldParams(
        val material: String,
        val thicknessMm: Double,
        val process: String,
        val currentA: String,
        val voltageV: String,
        val wireSpeed: String,
        val gas: String,
        val notes: String,
        val heatInputNote: String = "",
        val travelSpeedNote: String = ""
    )

    data class DiagnosisResult(
        val likelyCauses: List<String>,
        val checks: List<String>,
        val relatedProcedureIds: List<String>,
        val severity: String // low / medium / high
    )

    // Expanded educational KSS 5.5 / common message hints
    private val kssHints = mapOf(
        "314" to "KSS 314: Encoder battery low / empty. Replace the encoder battery on the robot or external axis and re-reference axes after replacement.",
        "250" to "KSS 250: Synchronization / Servo error. Check drive modules, motor cables, and that all axes are properly referenced.",
        "310" to "KSS 310: Safety circuit open. Check E-STOP chain, safety gates, enabling switch position (center in T1/T2), and external safety signals.",
        "223" to "KSS 223: Axis not referenced. Perform mastering / referencing procedure for the affected axis(es).",
        "404" to "KSS 404 / KSS00404: Emergency stop activated. Reset E-STOP button, acknowledge messages, then Drives ON.",
        "KSS00404" to "Emergency stop is active. Twist-release the mushroom button and acknowledge all messages before enabling drives.",
        "101" to "KSS 101: Operator safety / enabling switch not in center position (T1/T2). Hold the enabling switch in the middle position.",
        "135" to "KSS 135: Program selection or path error. Check selected program and that the robot is in a valid start position.",
        "200" to "KSS 200: Motion or path planning error. Verify points are reachable and no singularities are crossed.",
        "50" to "KSS 50: System / initialization. Check power cycle sequence and controller status.",
        "100" to "KSS 100: Operator / mode related. Verify mode switch and enabling.",
        "140" to "KSS 140: Position / path. Check if robot is in a valid position for the operation.",
        "300" to "KSS 300: Safety related. Inspect safety circuit, gates, light curtains and external E-STOP.",
        "500" to "KSS 500: Technology / process. Often related to external equipment or welding interface.",
        "151" to "KSS 151: Invalid position or configuration. Check axis limits and singularity.",
        "214" to "KSS 214: Motor or drive fault. Check cabling and temperature.",
        "260" to "KSS 260 (approx): Collision / torque monitoring. Check for mechanical interference, soft limits and program path.",
        "15" to "Safety stop / safety-related stop. Check safety gates, light curtains, enabling and E-STOP chain.",
        "16" to "Operator safety stop. Enabling released or panic position.",
        "encoder" to "Encoder / battery issues frequently cause axis reference loss after long downtime.",
        "singularity" to "Near singularity: reduce speed, change path or use alternative configuration. Avoid wrist singularities in welding.",
        "mastering" to "Mastering / referencing restores absolute position after battery loss or mechanical intervention.",
        "collision" to "Collision detection / torque: stop, inspect path and fixtures, reduce speed, re-teach critical points.",
        "drives" to "Drives OFF or not ready: acknowledge messages, check safety, then Drives ON.",
        "estop" to "E-STOP active until mushroom is twist-released and messages acknowledged.",
        "battery" to "Encoder battery low → replace battery → mastering of affected axes.",
        "320" to "KSS 320 (approx): Program / selection error. Verify program is selected, valid, and start position is correct.",
        "330" to "Path or point not reachable. Check coordinates, tool/base, and singularities.",
        "400" to "General emergency or safety stop. Acknowledge and check chain.",
        "tool" to "Tool calibration defines TCP. Inaccurate tool → path errors and bad welds.",
        "base" to "Base calibration defines workpiece frame. Essential for accurate welding paths."
    )

    fun kssHint(codeOrText: String): String? {
        val key = codeOrText.uppercase().trim()
        if (key.isBlank()) return null
        return kssHints.entries.firstOrNull { (k, _) ->
            key.contains(k.uppercase()) || k.uppercase().contains(key)
        }?.value
    }

    /** Symptom-based educational diagnosis (offline heuristics). */
    fun diagnose(symptoms: String): DiagnosisResult {
        val s = symptoms.lowercase()
        val causes = mutableListOf<String>()
        val checks = mutableListOf<String>()
        val related = mutableListOf<String>()
        var severity = "medium"

        when {
            s.contains("encoder") || s.contains("314") || s.contains("батаре") || s.contains("референс") || s.contains("master") -> {
                causes += "Низкий заряд / разряд батареи энкодера"
                causes += "Потеря абсолютного положения после простоя"
                checks += "Проверить сообщение KSS 314 / battery"
                checks += "Заменить батарею энкодера"
                checks += "Выполнить mastering затронутых осей"
                related += "safety-estop"
                related += "mode-switch"
                related += "mastering"
                severity = "high"
            }
            s.contains("estop") || s.contains("e-stop") || s.contains("авар") || s.contains("404") || s.contains("грибок") -> {
                causes += "Активирован E-STOP"
                causes += "Цепь безопасности разомкнута"
                checks += "Повернуть грибок E-STOP"
                checks += "Подтвердить все сообщения"
                checks += "Проверить ограждения и внешние E-STOP"
                checks += "Drives ON после сброса"
                related += "safety-estop"
                related += "mode-switch"
                severity = "high"
            }
            s.contains("enabl") || s.contains("101") || s.contains("разрешающ") -> {
                causes += "Enabling не в центральном положении (T1/T2)"
                checks += "Удерживать enabling в среднем положении"
                checks += "Проверить режим T1/T2"
                related += "mode-switch"
                related += "kcp-overview"
            }
            s.contains("singul") || s.contains("сингул") || s.contains("запясть") -> {
                causes += "Близость к сингулярности (часто wrist)"
                checks += "Снизить скорость"
                checks += "Изменить конфигурацию / ориентацию"
                checks += "Перестроить путь сварки"
                related += "orientation"
                related += "route"
            }
            s.contains("collision") || s.contains("столкн") || s.contains("torque") || s.contains("момент") -> {
                causes += "Срабатывание мониторинга момента / столкновения"
                checks += "Осмотреть зону и оснастку"
                checks += "Проверить soft limits и точки программы"
                checks += "Снизить скорость подхода"
                related += "recovery"
                related += "route"
                severity = "high"
            }
            s.contains("drive") || s.contains("привод") || s.contains("servo") || s.contains("250") || s.contains("214") -> {
                causes += "Ошибка привода / серво"
                checks += "Кабели двигателей и энкодеров"
                checks += "Температура модулей"
                checks += "Референс осей"
                related += "drives"
                related += "diagnostics"
            }
            s.contains("weld") || s.contains("свар") || s.contains("arc") || s.contains("дуга") -> {
                causes += "Проблема сварочного интерфейса / параметров"
                checks += "Проверить старт дуги, газ, ток"
                checks += "Сверить с утверждённым WPS"
                checks += "Сообщения technology / process (KSS ~500)"
                related += "welding"
                related += "diagnostics"
            }
            else -> {
                causes += "Недостаточно данных — используйте точный код KSS"
                checks += "Записать полный текст сообщения"
                checks += "Проверить safety → drives → program"
                related += "diagnostics"
                related += "safety-estop"
                severity = "low"
            }
        }

        if (!checks.any { it.contains("зона", ignoreCase = true) }) {
            checks += "Перед любыми действиями убедитесь, что зона робота свободна"
        }

        return DiagnosisResult(
            likelyCauses = causes.distinct(),
            checks = checks.distinct(),
            relatedProcedureIds = related.distinct(),
            severity = severity
        )
    }

    /** Starting weld parameter recommendations (educational only — always follow approved WPS). */
    fun recommendWeldParams(
        material: String,
        thicknessMm: Double,
        process: String = "MIG"
    ): WeldParams {
        val t = thicknessMm.coerceIn(0.5, 25.0)
        val mat = material.lowercase()
        val proc = process.lowercase()

        val (procName, iMid, vMid, notesBase) = when {
            mat.contains("steel") || mat.contains("сталь") || mat == "steel" -> when {
                proc.contains("tig") -> arrayOf("TIG", 70.0 + t * 12, 12.0, "DCEN, 2% lanthanated / thoriated tungsten. Back purge for root if needed. Short arc, clean joint.")
                proc.contains("fcaw") || proc.contains("flux") -> arrayOf("FCAW", 110.0 + t * 20, 20.0, "Self- or gas-shielded. Good for outdoor / thick sections. Remove slag between passes.")
                else -> arrayOf("MIG/MAG", 90.0 + t * 20, 18.0, "Short-circuit for thin sheet, spray or pulsed for thicker. Confirm transfer mode with WPS.")
            }
            mat.contains("stainless") || mat.contains("нерж") || mat == "ss" -> arrayOf(
                if (proc.contains("tig")) "TIG" else "MIG",
                80.0 + t * 15,
                16.5,
                "Lower heat input. Back purging essential for root. Matching filler. Avoid sensitization (keep interpass low)."
            )
            mat.contains("aluminum") || mat.contains("алюм") || mat == "alu" -> arrayOf(
                if (proc.contains("tig")) "TIG" else "MIG",
                105.0 + t * 18,
                19.5,
                "Push technique. Remove oxide immediately before welding. AC for TIG. High travel speed to limit heat."
            )
            else -> return WeldParams(
                material, t, process,
                "Consult WPS", "—", "—", "Per material",
                "Unknown material — always use qualified Welding Procedure Specification and material data sheet.",
                "Do not guess parameters.",
                ""
            )
        }

        val iLow = (iMid * 0.85).roundToInt()
        val iHigh = (iMid * 1.15).roundToInt()
        val vLow = (vMid * 0.92).roundToInt()
        val vHigh = (vMid * 1.08).roundToInt()
        val ws = if (procName == "TIG") "—" else "${(3.0 + t * 0.6).roundToInt()}–${(5.0 + t * 0.8).roundToInt()} m/min"
        val gas = when {
            procName.contains("TIG") && mat.contains("alu") -> "Ar 100% or Ar/He"
            procName.contains("TIG") -> "Ar 100%"
            mat.contains("alu") -> "Ar 100% or Ar/He"
            mat.contains("stainless") -> "Ar/CO₂ 98/2 or tri-mix"
            else -> "Ar/CO₂ 82/18 or 90/10"
        }

        val travelLow = when {
            t < 2.0 -> 180
            t < 6.0 -> 140
            else -> 100
        }
        val travelHigh = when {
            t < 2.0 -> 280
            t < 6.0 -> 220
            else -> 180
        }
        val typicalTravel = ((travelLow + travelHigh) / 2.0)
        val hiApprox = (vMid * iMid * 60) / typicalTravel / 1000.0
        val hiLow = (vMid * iMid * 60) / travelHigh / 1000.0
        val hiHigh = (vMid * iMid * 60) / travelLow / 1000.0

        val hiNote = "Ориентир теплового ввода ≈ ${"%.2f".format(hiApprox)} кДж/мм " +
            "(диапазон ~${"%.2f".format(hiLow)}–${"%.2f".format(hiHigh)} при ${travelLow}–${travelHigh} мм/мин). Держите строго в пределах WPS."
        val travelNote = "Рекомендуемая скорость: $travelLow–$travelHigh мм/мин " +
            "(выше для тонкого, ниже для толстого / многопроходной). Точно по WPS."

        return WeldParams(
            material, t, procName,
            "$iLow–$iHigh A",
            "$vLow–$vHigh V",
            ws,
            gas,
            notesBase,
            hiNote,
            travelNote
        )
    }

    fun related(procedureId: String): List<String> = when (procedureId) {
        "kcp-overview" -> listOf("mode-switch", "hmi-keys", "keypad-numpad", "safety-estop", "power-on")
        "mode-switch" -> listOf("kcp-overview", "hmi-keys", "safety-estop", "drives")
        "keypad-numpad" -> listOf("kcp-overview", "hmi-keys", "program")
        "hmi-keys" -> listOf("kcp-overview", "mode-switch", "statusbar")
        "safety-estop" -> listOf("mode-switch", "kcp-overview", "diagnostics", "power-on")
        "welding", "weld-line", "weld-circle", "weld-arc", "weld-weave", "weld-multipass", "weld-checklist", "weld-prep-pendant" -> listOf("route", "diagnostics", "recovery", "tool-calib", "base-calib")
        "route" -> listOf("welding", "orientation", "position", "tool-calib")
        "orientation" -> listOf("position", "route", "tool-calib")
        "position" -> listOf("orientation", "route")
        "diagnostics" -> listOf("safety-estop", "recovery", "drives", "mastering")
        "recovery" -> listOf("diagnostics", "safety-estop", "mastering")
        "drives" -> listOf("diagnostics", "mode-switch", "power-on")
        "program" -> listOf("run", "route", "examples-pendant")
        "run" -> listOf("program", "mode-switch")
        "mastering" -> listOf("diagnostics", "tool-calib", "base-calib", "load-data")
        "tool-calib" -> listOf("base-calib", "mastering", "welding")
        "base-calib" -> listOf("tool-calib", "mastering", "welding")
        "power-on" -> listOf("safety-estop", "drives", "kcp-overview")
        else -> emptyList()
    }

    /** SM-2 inspired next action with due reviews and weak topics. */
    fun nextBestAction(
        completedIds: Set<String>,
        weakCategories: Set<String>,
        lastReviewed: Map<String, Long>,
        streak: Int,
        easeFactors: Map<String, Double> = emptyMap()
    ): String {
        val today = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
        val incomplete = allProcedures.filter { it.id !in completedIds }

        val dueReviews = completedIds.mapNotNull { id ->
            val ease = easeFactors[id] ?: 2.5
            val days = lastReviewed[id]?.let { today - it } ?: 30L
            if (days >= (ease * 1.5).toLong() || ease < 2.0) {
                allProcedures.find { it.id == id } to days
            } else null
        }.sortedByDescending { it.second }

        if (dueReviews.isNotEmpty()) {
            val best = dueReviews.first().first!!
            return "Повторить: «${best.title}» (низкий ease или давно не смотрели)"
        }

        val scored = incomplete.map { p ->
            val daysSince = lastReviewed[p.id]?.let { today - it } ?: 30L
            val weakBoost = if (p.category in weakCategories) 25 else 0
            val ease = easeFactors[p.id] ?: 2.5
            val dueBoost = if (daysSince >= (ease * 2).toLong()) 15 else 0
            val ageScore = min(daysSince.toInt(), 40)
            p to (ageScore + weakBoost + dueBoost)
        }.sortedByDescending { it.second }

        return when {
            scored.isNotEmpty() && scored.first().second > 20 -> {
                val best = scored.first().first
                "Приоритет: «${best.title}» — давно не смотрели или слабая тема"
            }
            scored.isNotEmpty() -> {
                val best = scored.first().first
                "Рекомендуется: «${best.title}» (${best.subtitle})"
            }
            weakCategories.isNotEmpty() -> "Повторите слабые категории: ${weakCategories.joinToString(", ")}"
            streak >= 5 -> "Серия $streak дней! Отличный прогресс — закрепите квизом или симулятором."
            else -> "Основные процедуры пройдены. Практикуйтесь на интерактивном пульте KCP2."
        }
    }

    fun dailyTip(weakCategories: Set<String> = emptySet()): String {
        val tipsByCategory = mapOf(
            "interface" to listOf(
                "В T1 всегда держите enabling в центральном положении. Паника = немедленный останов.",
                "Softkeys — контекстные. Смотрите подписи внизу экрана перед нажатием.",
                "Space Mouse: маленькие движения = точное позиционирование. Не торопитесь."
            ),
            "safety" to listOf(
                "E-STOP не сбрасывается сам — поверните грибок, подтвердите сообщения, проверьте цепь.",
                "Перед любым движением убедитесь, что зона свободна и ограждения закрыты.",
                "Enabling в панике = немедленный останов. Практикуйте сброс."
            ),
            "welding" to listOf(
                "Всегда сверяйте параметры с утверждённым WPS. Калькулятор — только стартовый ориентир.",
                "Для алюминия: удалите оксид, push-техника, высокая скорость.",
                "Контролируйте тепловой ввод для избежания деформаций и плохой структуры."
            ),
            "kinematics" to listOf(
                "Избегайте сингулярностей запястья при сварке. Меняйте конфигурацию.",
                "Калибровка tool и base критична для точности."
            )
        )
        val relevant = if (weakCategories.isNotEmpty()) {
            weakCategories.flatMap { tipsByCategory[it] ?: emptyList() }
        } else {
            tipsByCategory.values.flatten()
        }
        return if (relevant.isNotEmpty()) relevant.random() else "Практикуйтесь на интерактивном пульте."
    }

    fun adaptiveQuizCount(completed: Int, total: Int, weak: Int): Int {
        return when {
            completed < 5 -> 5
            weak > 3 -> 8
            completed > total * 0.7 -> 6
            else -> 7
        }.coerceIn(5, 10)
    }

    private val quizPool = listOf(
        QuizQuestion("kcp-overview", "Что делает E-STOP?", listOf("Выключает приводы и останавливает движение", "Меняет режим", "Запускает программу", "Калибрует tool"), 0),
        QuizQuestion("mode-switch", "В каком режиме нужен enabling?", listOf("Только AUT", "T1 и T2", "Только EXT", "Никогда"), 1),
        QuizQuestion("safety-estop", "После нажатия E-STOP что делать первым?", listOf("Сразу Drives ON", "Повернуть грибок и подтвердить сообщения", "Сменить режим", "Запустить программу"), 1),
        QuizQuestion("welding", "Для тонкой стали лучше...", listOf("Spray transfer", "Short-circuit", "Только FCAW", "Высокий HI"), 1),
        QuizQuestion("mastering", "Mastering нужен после...", listOf("Любого квиза", "Замены батареи энкодера или мех. вмешательства", "Смены режима", "Каждого запуска"), 1, "Потеря абсолютного положения требует mastering."),
        QuizQuestion("tool-calib", "Калибровка инструмента (TCP) влияет на...", listOf("Только язык", "Точность траектории и качество шва", "Только скорость", "Цвет экрана"), 1),
        QuizQuestion("base-calib", "Калибровка базы (workpiece) нужна для...", listOf("Только в T1", "Точного позиционирования относительно детали", "Отключения drives", "E-STOP"), 1),
        QuizQuestion("weld-multipass", "Между проходами многопроходной сварки важно...", listOf("Увеличить ток всегда", "Удалять шлак и контролировать interpass temp", "Игнорировать WPS", "Выключить газ"), 1),
        QuizQuestion("safety-estop", "Enabling switch в T1/T2 должен быть...", listOf("Отпущен", "В центральном положении", "В панике", "Не важен"), 1),
        QuizQuestion("safety-estop", "Внешний E-STOP от ограждения действует...", listOf("Только в T1", "В любой режиме, пока цепь разомкнута", "Только в AUT", "Никогда"), 1)
    )

    fun generateQuizQuestions(
        completedIds: Set<String>,
        count: Int,
        weakCategories: Set<String>
    ): List<QuizQuestion> {
        val byWeak = if (weakCategories.isNotEmpty()) {
            quizPool.filter { q ->
                val proc = allProcedures.find { it.id == q.procedureId }
                proc?.category in weakCategories
            }
        } else emptyList()

        val relevant = quizPool.filter { it.procedureId in completedIds || completedIds.isEmpty() }
        val preferred = (byWeak + relevant).distinctBy { it.question }
        val pool = if (preferred.size >= count) preferred else quizPool
        return pool.shuffled().take(count.coerceAtMost(pool.size))
    }

    fun generateCertificateText(
        completedIds: Set<String>,
        streak: Int,
        score: Int,
        total: Int
    ): String {
        val percent = if (total > 0) score * 100 / total else 0
        val grade = when {
            percent >= 90 -> "Отлично"
            percent >= 75 -> "Хорошо"
            percent >= 60 -> "Удовлетворительно"
            else -> "Требуется повторение"
        }
        return "Учебный сертификат WeldGuide Pro\n" +
            "Пройдено процедур: ${completedIds.size}/${allProcedures.size}\n" +
            "Квиз: $score/$total ($percent%) — $grade\n" +
            "Серия: $streak дн.\n" +
            "Только для обучения. Не заменяет официальную сертификацию KUKA / работодателя."
    }

    fun searchProcedures(query: String): List<Procedure> {
        if (query.isBlank()) return allProcedures
        val q = query.lowercase().trim()
        val tokens = q.split(Regex("\\s+")).filter { it.length > 1 }

        return allProcedures
            .map { p ->
                var score = 0
                if (p.title.lowercase().contains(q)) score += 10
                if (p.subtitle.lowercase().contains(q)) score += 6
                if (p.category.lowercase().contains(q)) score += 4
                if (p.id.lowercase().contains(q)) score += 5
                tokens.forEach { t ->
                    if (p.title.lowercase().contains(t)) score += 3
                    if (p.subtitle.lowercase().contains(t)) score += 2
                    p.steps.forEach { s ->
                        if (s.title.lowercase().contains(t)) score += 2
                        if (s.text.lowercase().contains(t)) score += 1
                        s.checks.forEach { c -> if (c.lowercase().contains(t)) score += 1 }
                    }
                }
                p to score
            }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .map { it.first }
    }

    /** Simple SM-2 interval update (educational). Returns new ease and interval days. */
    fun updateSm2(ease: Double, quality: Int): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        val newEase = max(1.3, ease + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)))
        val interval = when {
            q < 3 -> 1
            q == 3 -> 3
            q == 4 -> max(4, (newEase * 2).roundToInt())
            else -> max(6, (newEase * 3.5).roundToInt())
        }
        return newEase to interval
    }

    /** Exportable progress summary for sharing or backup (educational). */
    fun exportProgressSummary(
        completedIds: Set<String>,
        streak: Int,
        quizHistory: List<Pair<Int, Int>>,
        easeFactors: Map<String, Double> = emptyMap()
    ): String {
        val avg = if (quizHistory.isNotEmpty()) {
            quizHistory.map { it.first * 100.0 / maxOf(it.second, 1) }.average()
        } else null
        val weakEase = easeFactors.filter { it.value < 2.2 }.keys.take(5)
        return buildString {
            appendLine("WeldGuide Pro — сводка прогресса")
            appendLine("Дата: ${LocalDate.now()}")
            appendLine("Пройдено: ${completedIds.size}/${allProcedures.size}")
            appendLine("Серия: $streak дн.")
            if (avg != null) appendLine("Средний квиз: ${"%.0f".format(avg)}%")
            if (quizHistory.isNotEmpty()) {
                appendLine("Последние квизы: ${quizHistory.takeLast(5).joinToString { "${it.first}/${it.second}" }}")
            }
            if (weakEase.isNotEmpty()) {
                appendLine("Низкий ease (нужно повторить): ${weakEase.joinToString()}")
            }
            appendLine("Только для личного учёта обучения.")
        }.trim()
    }
}
