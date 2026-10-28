package com.weldguide.pro.data

import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Maximally intelligent offline layer for WeldGuide Pro v1.14.0.
 * Adaptive recommendations, diagnostics, parameter suggestions, SM-2 spaced repetition,
 * quiz analytics and contextual guidance.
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
        val heatInputNote: String = ""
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
        "encoder" to "Encoder / battery issues frequently cause axis reference loss after long downtime.",
        "singularity" to "Near singularity: reduce speed, change path or use alternative configuration. Avoid wrist singularities in welding."
    )

    fun kssHint(codeOrText: String): String? {
        val key = codeOrText.uppercase().trim()
        return kssHints.entries.firstOrNull { (k, _) ->
            key.contains(k.uppercase()) || k.uppercase().contains(key)
        }?.value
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

        return when {
            mat.contains("steel") || mat.contains("сталь") || mat == "steel" -> when {
                proc.contains("tig") -> WeldParams(
                    material, t, "TIG",
                    "${(60 + t * 10).roundToInt()}–${(85 + t * 14).roundToInt()} A",
                    "10–14 V",
                    "—",
                    "Ar 100% or Ar/He",
                    "DCEN, 2% lanthanated or thoriated tungsten. Travel ~80–150 mm/min. Back purge for root if needed.",
                    "Low heat input preferred for thin sections."
                )
                proc.contains("fcaw") || proc.contains("flux") -> WeldParams(
                    material, t, "FCAW",
                    "${(90 + t * 18).roundToInt()}–${(130 + t * 22).roundToInt()} A",
                    "${(18 + t * 0.3).roundToInt()}–${(22 + t * 0.4).roundToInt()} V",
                    "${(4 + t * 0.5).roundToInt()}–${(6.5 + t * 0.7).roundToInt()} m/min",
                    "CO₂ or Ar/CO₂",
                    "Self-shielded or gas-shielded. Good for outdoor / thick sections. Follow WPS strictly.",
                    "Higher deposition rate; watch for slag inclusions."
                )
                else -> WeldParams(
                    material, t, "MIG/MAG",
                    "${(75 + t * 18).roundToInt()}–${(105 + t * 23).roundToInt()} A",
                    "${(16.5 + t * 0.35).roundToInt()}–${(19.5 + t * 0.45).roundToInt()} V",
                    "${(3.2 + t * 0.55).roundToInt()}–${(4.8 + t * 0.75).roundToInt()} m/min",
                    "Ar/CO₂ 82/18 or 90/10",
                    "Short-circuit for thin, spray or pulse for thicker. Always confirm with qualified WPS.",
                    "Heat input ≈ (V×A×60)/(travel speed). Keep within WPS limits."
                )
            }
            mat.contains("stainless") || mat.contains("нерж") || mat == "ss" -> WeldParams(
                material, t, if (proc.contains("tig")) "TIG" else "MIG",
                "${(65 + t * 14).roundToInt()}–${(95 + t * 17).roundToInt()} A",
                "${(15.5 + t * 0.25).roundToInt()}–${(18.5 + t * 0.35).roundToInt()} V",
                "${(2.8 + t * 0.45).roundToInt()}–${(4.2 + t * 0.55).roundToInt()} m/min",
                "Ar/CO₂ 98/2 or tri-mix (Ar/He/CO₂)",
                "Lower heat input. Back purging essential for critical joints. Use matching filler.",
                "Avoid excessive heat to prevent sensitization."
            )
            mat.contains("aluminum") || mat.contains("алюм") || mat == "alu" -> WeldParams(
                material, t, if (proc.contains("tig")) "TIG" else "MIG",
                "${(85 + t * 16).roundToInt()}–${(125 + t * 20).roundToInt()} A",
                "${(17.5 + t * 0.4).roundToInt()}–${(21.5 + t * 0.5).roundToInt()} V",
                "${(4.5 + t * 0.9).roundToInt()}–${(7.5 + t * 1.1).roundToInt()} m/min",
                "Ar 100% or Ar/He",
                "AC for TIG (or DCEN with helium for thick). Push technique, clean oxide immediately before welding. High travel speed.",
                "High thermal conductivity — preheat thick sections if needed."
            )
            else -> WeldParams(
                material, t, process,
                "Consult WPS",
                "—",
                "—",
                "Per material",
                "Unknown material — always use qualified Welding Procedure Specification and material data sheet.",
                "Do not guess parameters."
            )
        }
    }

    fun related(procedureId: String): List<String> = when (procedureId) {
        "kcp-overview" -> listOf("mode-switch", "hmi-keys", "keypad-numpad", "safety-estop")
        "mode-switch" -> listOf("kcp-overview", "hmi-keys", "safety-estop")
        "keypad-numpad" -> listOf("kcp-overview", "hmi-keys")
        "hmi-keys" -> listOf("kcp-overview", "mode-switch")
        "safety-estop" -> listOf("mode-switch", "kcp-overview")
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

    fun dailyTip(): String {
        val tips = listOf(
            "В T1 всегда держите enabling в центральном положении. Паника = немедленный останов.",
            "Перед AUT: программа проверена в T1, зона свободна, ограждения закрыты, E-STOP доступен.",
            "E-STOP не сбрасывается сам — поверните грибок, подтвердите сообщения, затем Drives ON.",
            "Для алюминия: удалите оксидную плёнку непосредственно перед сваркой и используйте push-технику.",
            "KSS 314 / батарея энкодера — частая причина потери референса осей после простоя.",
            "Избегайте сингулярностей в зоне запястья при сварке — меняйте конфигурацию или путь.",
            "Тепловой ввод = (U × I × 60) / скорость. Держите в пределах WPS.",
            "После любого E-STOP сначала выясните причину, только потом сбрасывайте."
        )
        return tips[Random.nextInt(tips.size)]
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
        return (base + weakBoost + performanceAdjust).coerceIn(5, 16)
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
        QuizQuestion("safety-estop", "Enabling в положении «паника»...", listOf("Разрешает движение", "Вызывает останов", "Включает приводы", "Ничего не делает"), 1)
    )

    fun generateQuizQuestions(
        completedIds: Set<String>,
        count: Int,
        weakCategories: Set<String>
    ): List<QuizQuestion> {
        val relevant = quizPool.filter { it.procedureId in completedIds || completedIds.isEmpty() }
        val pool = if (relevant.size >= count) relevant else quizPool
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
            "Только для обучения. Не заменяет официальную сертификацию."
    }

    fun searchProcedures(query: String): List<Procedure> {
        if (query.isBlank()) return allProcedures
        val q = query.lowercase()
        return allProcedures.filter {
            it.title.lowercase().contains(q) ||
            it.subtitle.lowercase().contains(q) ||
            it.category.lowercase().contains(q) ||
            it.steps.any { s ->
                s.title.lowercase().contains(q) ||
                s.text.lowercase().contains(q) ||
                s.checks.any { c -> c.lowercase().contains(q) }
            }
        }
    }

    /** Simple SM-2 interval update (educational). Returns new ease and interval days. */
    fun updateSm2(ease: Double, quality: Int): Pair<Double, Int> {
        // quality 0-5, where 5 = perfect
        val q = quality.coerceIn(0, 5)
        val newEase = max(1.3, ease + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)))
        val interval = when {
            q < 3 -> 1
            else -> max(1, (ease * (q / 5.0) * 3).roundToInt())
        }
        return newEase to interval
    }
}
