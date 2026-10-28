package com.weldguide.pro.data

import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Maximally intelligent offline layer for WeldGuide Pro v1.16.0.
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
        "battery" to "Encoder battery low → replace battery → mastering of affected axes."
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
        "kcp-overview" -> listOf("mode-switch", "hmi-keys", "keypad-numpad", "safety-estop")
        "mode-switch" -> listOf("kcp-overview", "hmi-keys", "safety-estop")
        "keypad-numpad" -> listOf("kcp-overview", "hmi-keys")
        "hmi-keys" -> listOf("kcp-overview", "mode-switch")
        "safety-estop" -> listOf("mode-switch", "kcp-overview", "diagnostics")
        "welding" -> listOf("route", "diagnostics", "recovery")
        "route" -> listOf("welding", "orientation", "position")
        "orientation" -> listOf("position", "route")
        "position" -> listOf("orientation", "route")
        "diagnostics" -> listOf("safety-estop", "recovery", "drives")
        "recovery" -> listOf("diagnostics", "safety-estop")
        "drives" -> listOf("diagnostics", "mode-switch")
        "program" -> listOf("run", "route")
        "run" -> listOf("program", "mode-switch")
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
                "E-STOP не сбрасывается сам — поверните грибок, подтвердите сообщения, затем Drives ON.",
                "После любого E-STOP сначала выясните причину, только потом сбрасывайте.",
                "Перед AUT: программа проверена в T1, зона свободна, ограждения закрыты."
            ),
            "welding" to listOf(
                "Для алюминия: удалите оксидную плёнку непосредственно перед сваркой и используйте push-технику.",
                "Тепловой ввод = (U × I × 60) / скорость (мм/мин) ≈ кДж/мм. Держите в пределах WPS.",
                "В FCAW следите за шлаком — чистите между проходами."
            )
        )
        val general = listOf(
            "KSS 314 / батарея энкодера — частая причина потери референса осей после простоя.",
            "Избегайте сингулярностей в зоне запястья при сварке — меняйте конфигурацию или путь.",
            "Mastering восстанавливает абсолютное положение после замены батареи энкодера.",
            "Перед любым движением: взгляд на робота, рука на enabling / E-STOP."
        )

        val pool = mutableListOf<String>()
        weakCategories.forEach { cat ->
            tipsByCategory[cat]?.let { pool.addAll(it) }
        }
        if (pool.isEmpty()) pool.addAll(general + tipsByCategory.values.flatten())
        return pool[Random.nextInt(pool.size)]
    }

    fun adaptiveQuizCount(
        completedIds: Set<String>,
        weakCategories: Set<String>,
        lastScore: Int,
        lastTotal: Int
    ): Int {
        val base = when {
            completedIds.size < 3 -> 5
            completedIds.size < 8 -> 8
            else -> 12
        }
        val weakBoost = if (weakCategories.isNotEmpty()) 3 else 0
        val performanceAdjust = if (lastTotal > 0 && lastScore * 100 / lastTotal < 70) 2 else 0
        return (base + weakBoost + performanceAdjust).coerceIn(5, 18)
    }

    private val quizPool = listOf(
        QuizQuestion("mode-switch", "В каком режиме enabling должен быть в центральном положении?", listOf("AUT", "T1", "AUT EXT", "Любом"), 1, "В T1 и T2 enabling обязателен в центре."),
        QuizQuestion("kcp-overview", "Что делает красная грибовидная кнопка на KCP?", listOf("Drives ON", "E-STOP", "Start", "Softkey"), 1, "Это аварийный останов."),
        QuizQuestion("mode-switch", "Перед переходом в AUT необходимо...", listOf("Остановить программу и проверить в T1", "Сразу нажать Start", "Выключить приводы", "Снять ключ режима"), 0, "Проверка в T1 обязательна."),
        QuizQuestion("hmi-keys", "Softkeys — это...", listOf("Фиксированные кнопки", "Контекстные клавиши внизу экрана", "Клавиши режимов", "Только цифры"), 1),
        QuizQuestion("kcp-overview", "Сколько позиций у enabling switch?", listOf("2", "3", "4", "1"), 1, "Отпущено / центр / паника."),
        QuizQuestion("mode-switch", "В AUT EXT управление идёт от...", listOf("Пульта", "Внешней системы (PLC)", "Space Mouse", "Только T2"), 1),
        QuizQuestion("safety-estop", "После срабатывания E-STOP первым делом нужно...", listOf("Сразу нажать Start", "Выяснить причину и проверить зону", "Выключить питание", "Сменить режим"), 1),
        QuizQuestion("keypad-numpad", "Клавиша NUM переключает...", listOf("Режим сварки", "Цифры ↔ управление курсором", "Язык интерфейса", "Скорость"), 1),
        QuizQuestion("kcp-overview", "Space Mouse используется для...", listOf("Только выбора меню", "6D ручного перемещения", "Ввода текста", "Сброса ошибок"), 1),
        QuizQuestion("mode-switch", "В режиме AUT enabling на KCP...", listOf("Обязателен", "Не действует", "Работает только при панике", "Заменяет E-STOP"), 1),
        QuizQuestion("hmi-keys", "Status keys в основном отвечают за...", listOf("Только навигацию", "Функции робота и значения", "Только сообщения", "Клавиатуру"), 1),
        QuizQuestion("safety-estop", "Enabling в положении «паника»...", listOf("Разрешает движение", "Вызывает останов", "Включает приводы", "Ничего не делает"), 1),
        QuizQuestion("kcp-overview", "Тепловой ввод примерно равен...", listOf("(U×I)/скорость", "(U×I×60)/скорость мм/мин", "Только ток", "Напряжение × 10"), 1, "Формула: (V × A × 60) / travel speed (mm/min) ≈ kJ/mm."),
        QuizQuestion("mode-switch", "KSS 314 чаще всего означает...", listOf("E-STOP", "Низкий заряд батареи энкодера", "Сингулярность", "Неправильный газ"), 1),
        QuizQuestion("safety-estop", "Перед сваркой алюминия обязательно...", listOf("Предварительный нагрев всегда", "Удалить оксидную плёнку", "Использовать CO₂", "Выключить приводы"), 1),
        QuizQuestion("hmi-keys", "Mastering нужен после...", listOf("Любого квиза", "Замены батареи энкодера или вмешательства", "Смены режима", "Каждого запуска"), 1),
        QuizQuestion("kcp-overview", "Для тонкой стали предпочтительнее...", listOf("Spray transfer", "Short-circuit transfer", "Только TIG", "FCAW без газа"), 1),
        QuizQuestion("mode-switch", "Сингулярность запястья...", listOf("Всегда безопасна", "Нужно избегать или менять конфигурацию", "Лечится E-STOP", "Только в AUT"), 1),
        QuizQuestion("welding", "Основная цель ограничения теплового ввода...", listOf("Ускорить сварку", "Контроль структуры и деформаций", "Сэкономить газ", "Увеличить ток"), 1, "Слишком высокий HI ухудшает свойства и увеличивает деформации."),
        QuizQuestion("welding", "Для нержавейки критично...", listOf("Высокий HI", "Back purge корня и низкий interpass", "Только FCAW", "CO₂ 100%"), 1),
        QuizQuestion("welding", "Push-техника чаще применяется для...", listOf("Толстой стали", "Алюминия", "Только вертикали", "Чугуна"), 1),
        QuizQuestion("safety-estop", "Drives ON после E-STOP возможен только когда...", listOf("Сразу после грибка", "Сообщения подтверждены и цепь безопасности закрыта", "Режим T1", "Программа остановлена"), 1),
        QuizQuestion("diagnostics", "Первый шаг при неизвестном сообщении KSS...", listOf("Перезагрузить контроллер", "Записать код и текст, проверить safety", "Игнорировать", "Сменить режим"), 1),
        QuizQuestion("recovery", "После столкновения рекомендуется...", listOf("Продолжить цикл", "Осмотреть зону, soft limits, точки", "Увеличить скорость", "Отключить monitoring"), 1),
        QuizQuestion("drives", "Если приводы не включаются, проверить...", listOf("Только программу", "Safety chain, enabling, сообщения", "Только Space Mouse", "Язык HMI"), 1),
        QuizQuestion("program", "Перед первым запуском новой программы в AUT...", listOf("Сразу Start", "Проверить в T1 на пониженной скорости", "Только в EXT", "Без enabling"), 1),
        QuizQuestion("route", "Точки сварки лучше учить...", listOf("На максимальной скорости", "С учётом доступа, ориентации горелки и сингулярностей", "Только в joint", "Без tool"), 1),
        QuizQuestion("orientation", "Ориентация TCP влияет на...", listOf("Только скорость", "Угол горелки, доступ и качество шва", "Только язык", "Цвет экрана"), 1),
        QuizQuestion("mode-switch", "Ключ режима можно вынуть — тогда...", listOf("Режим сбрасывается", "Переключатель блокируется", "Робот останавливается", "Включается AUT"), 1),
        QuizQuestion("kcp-overview", "В T1 скорость ограничена для...", listOf("Экономии энергии", "Безопасности оператора рядом с роботом", "Ускорения цикла", "Сварки"), 1),
        QuizQuestion("welding", "Формула теплового ввода использует скорость в...", listOf("м/с", "мм/мин", "об/мин", "Гц"), 1),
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
