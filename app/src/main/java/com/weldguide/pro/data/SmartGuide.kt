package com.weldguide.pro.data

import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

/**
 * Maximally intelligent offline layer for WeldGuide Pro.
 * Autonomous recommendations, diagnostics, parameter suggestions and spaced repetition.
 * Does NOT replace official KUKA documentation, WPS or safety assessment.
 */
object SmartGuide {

    data class QuizQuestion(
        val procedureId: String,
        val question: String,
        val options: List<String>,
        val correctIndex: Int
    )

    data class WeldParams(
        val material: String,
        val thicknessMm: Double,
        val process: String,
        val currentA: String,
        val voltageV: String,
        val wireSpeed: String,
        val gas: String,
        val notes: String
    )

    // Extended KSS 5.5 educational hints with real message codes
    private val kssHints = mapOf(
        "314" to "KSS 314: Encoder battery low / empty. Replace the encoder battery on the robot or external axis and re-reference axes after replacement.",
        "250" to "KSS 250: Synchronization / Servo error. Check drive modules, motor cables, and that all axes are properly referenced.",
        "310" to "KSS 310: Safety circuit open. Check E-STOP chain, safety gates, enabling switch position (center in T1/T2), and external safety signals.",
        "223" to "KSS 223: Axis not referenced. Perform mastering / referencing procedure for the affected axis(es).",
        "404" to "KSS 404 / KSS00404: Emergency stop activated. Reset E-STOP button, acknowledge messages, then Drives ON.",
        "KSS00404" to "Emergency stop is active. Twist-release the mushroom button and acknowledge all messages before enabling drives.",
        "101" to "KSS 101: Operator safety / enabling switch not in center position (T1/T2). Hold the enabling switch in the middle position.",
        "135" to "KSS 135: Program selection or path error. Check selected program and that the robot is in a valid start position.",
        "200" to "KSS 200: Motion or path planning error. Verify points are reachable and no singularities are crossed."
    )

    fun kssHint(codeOrText: String): String? {
        val key = codeOrText.uppercase().trim()
        return kssHints.entries.firstOrNull { (k, _) ->
            key.contains(k) || k.contains(key)
        }?.value
    }

    /** Starting weld parameter recommendations (educational only — always follow approved WPS). */
    fun recommendWeldParams(
        material: String,
        thicknessMm: Double,
        process: String = "MIG"
    ): WeldParams {
        val t = thicknessMm.coerceIn(0.5, 20.0)
        return when (material.lowercase()) {
            "steel", "сталь" -> when {
                process.lowercase().contains("tig") -> WeldParams(
                    material, t, "TIG",
                    "${(70 + t * 12).toInt()}–${(90 + t * 15).toInt()} A",
                    "11–14 V",
                    "—",
                    "Ar 100% or Ar/He",
                    "DCEN, sharp tungsten. Travel speed ~100–150 mm/min. Verify with WPS."
                )
                else -> WeldParams(
                    material, t, "MIG/MAG",
                    "${(80 + t * 20).toInt()}–${(110 + t * 25).toInt()} A",
                    "${(17 + t * 0.4).toInt()}–${(20 + t * 0.5).toInt()} V",
                    "${(3.5 + t * 0.6).toInt()}–${(5 + t * 0.8).toInt()} m/min",
                    "Ar/CO₂ 80/20 or 90/10",
                    "Short-circuit or spray transfer depending on thickness. Always confirm with qualified WPS."
                )
            }
            "stainless", "нерж", "ss" -> WeldParams(
                material, t, process,
                "${(70 + t * 15).toInt()}–${(100 + t * 18).toInt()} A",
                "${(16 + t * 0.3).toInt()}–${(19 + t * 0.4).toInt()} V",
                "${(3 + t * 0.5).toInt()}–${(4.5 + t * 0.6).toInt()} m/min",
                "Ar/CO₂ 98/2 or tri-mix",
                "Lower heat input preferred. Back purging for critical joints. Follow WPS."
            )
            "aluminum", "алюм", "alu" -> WeldParams(
                material, t, if (process.contains("TIG", true)) "TIG" else "MIG",
                "${(90 + t * 18).toInt()}–${(130 + t * 22).toInt()} A",
                "${(18 + t * 0.5).toInt()}–${(22 + t * 0.6).toInt()} V",
                "${(5 + t * 1.0).toInt()}–${(8 + t * 1.2).toInt()} m/min",
                "Ar 100% or Ar/He",
                "AC for TIG, push technique, clean oxide. High travel speed. Verify with WPS."
            )
            else -> WeldParams(
                material, t, process,
                "Consult WPS",
                "—",
                "—",
                "Per material",
                "Unknown material — always use qualified Welding Procedure Specification."
            )
        }
    }

    fun related(procedureId: String): List<String> = when (procedureId) {
        "kcp-overview" -> listOf("mode-switch", "hmi-keys", "keypad-numpad")
        "mode-switch" -> listOf("kcp-overview", "hmi-keys")
        "keypad-numpad" -> listOf("kcp-overview", "hmi-keys")
        "hmi-keys" -> listOf("kcp-overview", "mode-switch")
        else -> emptyList()
    }

    fun nextBestAction(
        completedIds: Set<String>,
        weakCategories: Set<String>,
        lastReviewed: Map<String, Long>,
        streak: Int
    ): String {
        val today = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
        val incomplete = allProcedures.filter { it.id !in completedIds }

        // Prioritize by weak category + age of last review (SM-2 style)
        val scored = incomplete.map { p ->
            val daysSince = lastReviewed[p.id]?.let { today - it } ?: 30L
            val weakBoost = if (p.category in weakCategories) 20 else 0
            val ageScore = min(daysSince.toInt(), 30)
            p to (ageScore + weakBoost)
        }.sortedByDescending { it.second }

        return when {
            scored.isNotEmpty() -> {
                val best = scored.first().first
                "Рекомендуется продолжить: «${best.title}» (${best.subtitle})"
            }
            weakCategories.isNotEmpty() -> "Повторите слабые темы: ${weakCategories.joinToString()}"
            streak >= 3 -> "Отличная серия $streak дней! Запустите квиз для закрепления."
            else -> "Все основные процедуры пройдены. Откройте интерактивный пульт для практики."
        }
    }

    fun dailyTip(): String {
        val tips = listOf(
            "В T1 всегда держите enabling в центральном положении. Паника = останов.",
            "Перед AUT проверьте программу в T1 и убедитесь, что ограждения закрыты.",
            "E-STOP не сбрасывается автоматически — поверните грибок и подтвердите сообщения.",
            "Для сварки алюминия очистите оксид непосредственно перед процессом.",
            "Коды KSS 314/батарея энкодера — частая причина потери осей после простоя."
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
        return (base + weakBoost + performanceAdjust).coerceIn(5, 15)
    }

    fun generateQuizQuestions(
        completedIds: Set<String>,
        count: Int,
        weakCategories: Set<String>
    ): List<QuizQuestion> {
        val pool = listOf(
            QuizQuestion("mode-switch", "В каком режиме требуется enabling в центральном положении?", listOf("AUT", "T1", "AUT EXT", "Любом"), 1),
            QuizQuestion("kcp-overview", "Что делает красная грибовидная кнопка?", listOf("Drives ON", "E-STOP", "Start", "Softkey"), 1),
            QuizQuestion("mode-switch", "Перед переходом в AUT нужно...", listOf("Остановить программу и проверить в T1", "Сразу нажать Start", "Выключить приводы", "Снять ключ"), 0),
            QuizQuestion("hmi-keys", "Softkeys — это...", listOf("Фиксированные кнопки", "Контекстные клавиши внизу экрана", "Клавиши режимов", "Только цифры"), 1),
            QuizQuestion("kcp-overview", "Enabling switch имеет сколько позиций?", listOf("2", "3", "4", "1"), 1),
            QuizQuestion("mode-switch", "В AUT EXT управление идёт от...", listOf("Пульта", "Внешней системы (PLC)", "Space Mouse", "Только T2"), 1)
        )
        val relevant = pool.filter { it.procedureId in completedIds || completedIds.isEmpty() }
        val selected = (if (relevant.size >= count) relevant else pool).shuffled().take(count)
        return selected
    }

    fun generateCertificateText(
        completedIds: Set<String>,
        streak: Int,
        score: Int,
        total: Int
    ): String {
        val percent = if (total > 0) score * 100 / total else 0
        return "Учебный сертификат WeldGuide Pro\n" +
            "Пройдено процедур: ${completedIds.size}/${allProcedures.size}\n" +
            "Квиз: $score/$total ($percent%)\n" +
            "Серия: $streak дн."
    }

    fun searchProcedures(query: String): List<Procedure> {
        if (query.isBlank()) return allProcedures
        val q = query.lowercase()
        return allProcedures.filter {
            it.title.lowercase().contains(q) ||
            it.subtitle.lowercase().contains(q) ||
            it.steps.any { s -> s.title.lowercase().contains(q) || s.text.lowercase().contains(q) }
        }
    }
}
