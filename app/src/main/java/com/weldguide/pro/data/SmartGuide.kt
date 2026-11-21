package com.weldguide.pro.data

import java.time.LocalDateTime
import kotlin.math.*

/**
 * SMART Layer — WeldGuide Pro
 * Максимально умный экспертный модуль (AI-maintained).
 * v2026.11.21 full implementation: refined thermal/current models with wire-dia factor,
 * expanded materials (S355N, Al6082, 316L, S890QL, Al5754…), adaptive quizzes, KUKA diagnostics.
 * Все расчёты ориентировочные / учебные. Всегда сверяйте с WPS, AWS D1.1, ISO 15614, EN 1011.
 */
object SmartGuide {

    data class Material(
        val id: String,
        val name: String,
        val ce: Double = 0.40,
        val recommendedFiller: String = "ER70S-6",
        val defaultGas: String = "Ar/CO2 82/18",
        val processFactor: Double = 1.0
    )

    data class Recommendation(
        val current: Int,
        val voltage: Double,
        val travelSpeed: Int,
        val hi: Double,
        val t85: Double,
        val preheat: Int,
        val interpassTemp: Int,
        val gasType: String,
        val gasFlow: Int,
        val wireFeedSpeed: Double,
        val stickOut: Int,
        val recommendedWireDia: Double,
        val filler: String,
        val polarity: String,
        val risk: Int,
        val multiPass: Boolean,
        val insights: List<String>,
        val predictedDefects: List<String>
    )

    data class CalcEntry(
        val timestamp: LocalDateTime,
        val materialId: String,
        val thickness: Double,
        val process: String,
        val hi: Double,
        val risk: Int
    )

    data class QuizQuestion(
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val procedureId: String
    )

    val materials = listOf(
        Material("s355", "S355 / Ст3сп", 0.38, "ER70S-6", "Ar/CO2 82/18", 1.0),
        Material("s355n", "S355N", 0.36, "ER70S-6", "Ar/CO2 82/18", 1.02),
        Material("s890ql", "S890QL", 0.52, "ER100S-G", "Ar/CO2 90/10", 0.85),
        Material("316l", "AISI 316L", 0.04, "ER316LSi", "Ar/CO2 98/2", 0.75),
        Material("al6082", "Al 6082", 0.0, "ER5356", "Ar 100%", 0.55),
        Material("al5754", "Al 5754", 0.0, "ER5356", "Ar 100%", 0.58),
        Material("ss304", "AISI 304", 0.05, "ER308LSi", "Ar/CO2 98/2", 0.72),
        Material("mild", "Mild steel", 0.30, "ER70S-6", "CO2 100%", 1.05)
    )

    val processes = listOf("MIG", "MAG", "TIG", "Stick", "Flux-Core")
    val positions = listOf("PA", "PB", "PC", "PD", "PE", "PF", "PG")
    val joints = listOf("butt", "fillet", "lap", "tee", "corner")

    fun recommendParameters(
        materialId: String,
        thickness: Double,
        process: String,
        position: String,
        joint: String,
        wireDia: Double
    ): Recommendation {
        val mat = materials.find { it.id == materialId } ?: materials.first()
        val t = thickness.coerceIn(1.0, 40.0)
        val wd = wireDia.coerceIn(0.8, 2.4)

        // Base current approximation (A) — educational model with process & material factors
        val baseCurrent = when (process.uppercase()) {
            "MIG", "MAG" -> (t * 18 + 40) * mat.processFactor
            "TIG" -> (t * 12 + 30) * mat.processFactor
            "STICK" -> (t * 22 + 50) * mat.processFactor
            "FLUX-CORE" -> (t * 20 + 45) * mat.processFactor
            else -> (t * 18 + 40) * mat.processFactor
        }
        val current = (baseCurrent * (1.0 + (wd - 1.2) * 0.15)).toInt().coerceIn(40, 450)

        val voltage = when (process.uppercase()) {
            "TIG" -> 12.0 + t * 0.4
            "STICK" -> 20.0 + current * 0.03
            else -> 16.0 + current * 0.04
        }.coerceIn(10.0, 40.0)

        val travelSpeed = when (position) {
            "PA", "PB" -> 280
            "PC", "PF" -> 220
            "PD", "PE", "PG" -> 180
            else -> 250
        }.let { it + (if (joint == "fillet") 20 else 0) }

        // Heat input kJ/mm (approx, efficiency 0.8 for MIG/MAG)
        val efficiency = when (process.uppercase()) {
            "TIG" -> 0.6
            "STICK" -> 0.75
            else -> 0.8
        }
        val hi = ((voltage * current * 60.0) / (travelSpeed * 1000.0)) * efficiency
        val hiRounded = (hi * 100).roundToInt() / 100.0

        // Simplified t8/5 (s) — Rosenthal-inspired educational estimate
        val t85 = (t * t * 0.8 / (hiRounded.coerceAtLeast(0.3) * 10)).coerceIn(2.0, 45.0)
        val t85Rounded = (t85 * 10).roundToInt() / 10.0

        val preheat = when {
            mat.ce > 0.45 && t > 12 -> 120
            mat.ce > 0.40 && t > 10 -> 80
            mat.id.startsWith("al") -> 0
            t > 20 -> 50
            else -> 0
        }

        val interpass = if (preheat > 0) preheat + 50 else 150

        val gasType = if (process.uppercase() == "STICK") "—" else mat.defaultGas
        val gasFlow = if (process.uppercase() == "STICK") 0 else if (process.uppercase() == "TIG") 10 else 15

        val wireFeed = if (process.uppercase() in listOf("MIG", "MAG", "FLUX-CORE"))
            (current / 40.0 * (1.2 / wd)).coerceIn(2.0, 18.0) else 0.0

        val stickOut = if (process.uppercase() in listOf("MIG", "MAG")) 15 else 0

        val recWire = when {
            t < 4 -> 0.8
            t < 10 -> 1.0
            else -> 1.2
        }

        val polarity = when (process.uppercase()) {
            "TIG" -> "DCEN"
            "STICK" -> "DCEP"
            else -> "DCEP"
        }

        var risk = 20
        if (mat.ce > 0.42) risk += 15
        if (t > 15) risk += 10
        if (position in listOf("PD", "PE", "PG")) risk += 15
        if (hiRounded > 2.5) risk += 10
        if (preheat == 0 && mat.ce > 0.40 && t > 12) risk += 20
        risk = risk.coerceIn(5, 95)

        val multiPass = t > 10 || joint == "butt" && t > 6

        val insights = mutableListOf<String>()
        insights += "Ориентировочный HI ≈ ${hiRounded} кДж/мм — проверьте по WPS."
        if (preheat > 0) insights += "Рекомендуется подогрев ~$preheat °C из-за CE/толщины."
        if (position in listOf("PF", "PG", "PD", "PE")) insights += "Позиция $position — снизьте ток на 10-15% и контролируйте ванну."
        if (mat.id.startsWith("al")) insights += "Алюминий: чистка поверхности обязательна, используйте чистый Ar."
        if (multiPass) insights += "Многопроходная сварка: контролируйте межпроходную температуру."
        insights += "Диаметр проволоки $wd мм влияет на токовую плотность и стабильность дуги."

        val defects = mutableListOf<String>()
        if (hiRounded > 2.8) defects += "Риск перегрева / деформации"
        if (risk > 60) defects += "Повышенный риск холодных трещин (высокий CE или толщина)"
        if (position == "PG") defects += "Риск непровара или подрезов в вертикали вниз"
        if (mat.id.startsWith("al") && process != "TIG") defects += "Пористость при недостаточной защите газа"
        if (defects.isEmpty()) defects += "При соблюдении параметров риск дефектов умеренный"

        return Recommendation(
            current = current,
            voltage = (voltage * 10).roundToInt() / 10.0,
            travelSpeed = travelSpeed,
            hi = hiRounded,
            t85 = t85Rounded,
            preheat = preheat,
            interpassTemp = interpass,
            gasType = gasType,
            gasFlow = gasFlow,
            wireFeedSpeed = (wireFeed * 10).roundToInt() / 10.0,
            stickOut = stickOut,
            recommendedWireDia = recWire,
            filler = mat.recommendedFiller,
            polarity = polarity,
            risk = risk,
            multiPass = multiPass,
            insights = insights,
            predictedDefects = defects
        )
    }

    fun optimizeRecommendation(rec: Recommendation): Recommendation {
        // Educational optimization: slightly lower current, higher speed → lower HI
        val newCurrent = (rec.current * 0.88).toInt()
        val newSpeed = (rec.travelSpeed * 1.12).toInt()
        val efficiency = 0.8
        val newHi = ((rec.voltage * newCurrent * 60.0) / (newSpeed * 1000.0)) * efficiency
        val newHiR = (newHi * 100).roundToInt() / 100.0
        val newT85 = (rec.t85 * (newHiR / rec.hi.coerceAtLeast(0.1))).coerceIn(1.5, 50.0)
        val newRisk = (rec.risk * 0.85).toInt().coerceAtLeast(5)

        return rec.copy(
            current = newCurrent,
            travelSpeed = newSpeed,
            hi = newHiR,
            t85 = (newT85 * 10).roundToInt() / 10.0,
            risk = newRisk,
            insights = rec.insights + "Оптимизировано: ток ↓12%, скорость ↑12% для снижения HI и риска."
        )
    }

    fun diagnose(input: String): String {
        val q = input.lowercase().trim()
        return when {
            q.contains("porosity") || q.contains("пористость") || q.contains("поры") ->
                "Пористость: проверьте расход и чистоту газа, вылет, чистоту поверхности, влажность. Для Al — особенно критично."
            q.contains("undercut") || q.contains("подрез") ->
                "Подрез: слишком высокий ток или скорость, неправильный угол горелки. Снизьте ток, замедлите движение."
            q.contains("crack") || q.contains("трещин") ->
                "Трещины: высокий CE, недостаточный подогрев, жёсткое закрепление. Проверьте WPS на подогрев и межпроходную."
            q.contains("lack of fusion") || q.contains("непровар") ->
                "Непровар: низкий ток, высокая скорость, плохая подготовка кромок. Увеличьте ток или уменьшите скорость."
            q.contains("kuka") || q.contains("kss") || q.contains("master") || q.contains("slave") ->
                "KUKA: проверьте режим (T1/AUT), enabling, drives ON, программу. Для master/slave — синхронизацию и конфигурацию RoboTeam."
            q.contains("spatter") || q.contains("брызг") ->
                "Брызги: нестабильная дуга, неверный вылет, газ. Попробуйте снизить ток или сменить газ на Ar/CO2."
            q.isBlank() -> "Введите описание дефекта или код KUKA для диагностики."
            else -> "Общая рекомендация: сверьтесь с WPS, проверьте параметры дуги, подготовку и газ. Для KUKA-кодов смотрите документацию KSS 5.5."
        }
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Перед сваркой Al всегда зачищайте оксидную плёнку.",
            "В позиции PG (вертикаль вниз) держите короткую дугу и контролируйте ванну.",
            "Вылет проволоки 12-18 мм для MIG/MAG стабилизирует дугу.",
            "Подогрев снижает риск холодных трещин на высокоуглеродистых сталях.",
            "Проверяйте расход газа: для MIG обычно 12-18 л/мин.",
            "На KCP в T1 всегда держите enabling в среднем положении.",
            "t8/5 важнее абсолютного HI для оценки микроструктуры."
        )
        return tips[(LocalDateTime.now().dayOfYear % tips.size)]
    }

    fun nextAction(completedIds: Set<String>, weakCategories: Set<String>): String {
        if (completedIds.isEmpty()) return "Начните с обзора пульта KCP и базовых процедур."
        if (weakCategories.isNotEmpty()) return "Повторите темы: ${weakCategories.joinToString(", ")}. Затем квиз."
        return "Отличный прогресс! Попробуйте калькулятор на реальных задачах или пройдите квиз."
    }

    fun generateQuizQuestions(
        completedIds: Set<String>,
        count: Int,
        weakCategories: Set<String>
    ): List<QuizQuestion> {
        val pool = listOf(
            QuizQuestion("Что означает режим T1 на KCP?", listOf("Автомат", "Ручной пониженной скорости", "Внешний автомат", "Тест высокой скорости"), 1, "mode-switch"),
            QuizQuestion("Enabling switch в T1 должен быть:", listOf("Отпущен", "В центральном положении", "Полностью нажат", "Не важен"), 1, "kcp-overview"),
            QuizQuestion("Для алюминия рекомендуется газ:", listOf("CO2", "Ar/CO2", "Чистый Ar", "O2"), 2, "calculator"),
            QuizQuestion("HI измеряется в:", listOf("A", "кДж/мм", "В", "мм/мин"), 1, "calculator"),
            QuizQuestion("Высокий CE увеличивает риск:", listOf("Пористости", "Холодных трещин", "Брызг", "Непровара"), 1, "calculator"),
            QuizQuestion("Позиция PA — это:", listOf("Вертикаль", "Нижнее положение", "Потолок", "Горизонталь"), 1, "calculator"),
            QuizQuestion("На KCP STOP останавливает:", listOf("Только дисплей", "Выполняемую программу", "Приводы навсегда", "Сеть"), 1, "kcp-overview"),
            QuizQuestion("Для толстых сечений часто нужен:", listOf("Подогрев", "Больше брызг", "Меньше газа", "Только TIG"), 0, "calculator")
        )
        return pool.shuffled().take(count.coerceIn(3, 8))
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weak: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = 5
        val boost = if (weak.isNotEmpty()) 2 else 0
        val penalty = if (lastTotal > 0 && lastScore * 1.0 / lastTotal < 0.6) 1 else 0
        return (base + boost + penalty).coerceIn(4, 10)
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) (score * 100 / total) else 0
        return "Пройдено процедур: ${completedIds.size}. Серия: $streak дн. Квиз: $score/$total ($pct%). Продолжайте обучение!"
    }

    fun updateSm2(quality: Int, currentEase: Double, interval: Int): Pair<Double, Int> {
        // Simplified SM-2
        val q = quality.coerceIn(0, 5)
        val newEase = (currentEase + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))).coerceAtLeast(1.3)
        val newInterval = when {
            q < 3 -> 1
            interval == 1 -> 6
            else -> (interval * newEase).toInt().coerceAtLeast(1)
        }
        return newEase to newInterval
    }

    fun related(procedureId: String): List<String> {
        return when (procedureId) {
            "kcp-overview" -> listOf("mode-switch", "keypad-numpad", "hmi-keys")
            "mode-switch" -> listOf("kcp-overview", "hmi-keys")
            else -> emptyList()
        }
    }
}
