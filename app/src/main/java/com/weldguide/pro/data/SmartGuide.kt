package com.weldguide.pro.data

import java.time.LocalDateTime
import kotlin.math.*

/**
 * SMART Layer — WeldGuide Pro
 * Максимально умный экспертный модуль (AI-maintained).
 * v2026.11.21+ enhanced: more materials (S690QL, Al5083, duplex), refined current/voltage/HI/t8/5 models,
 * expanded diagnostics (more defects + KUKA codes), larger adaptive quiz pool, better insights & risk.
 * Все расчёты ориентировочные / учебные. Всегда сверяйте с WPS, AWS D1.1, ISO 15614, EN 1011.
 */
object SmartGuide {

    data class Material(
        val id: String,
        val name: String,
        val ce: Double = 0.40,
        val recommendedFiller: String = "ER70S-6",
        val defaultGas: String = "Ar/CO2 82/18",
        val processFactor: Double = 1.0,
        val density: Double = 7.85 // g/cm3 for deposition approx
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
        val depositionRate: Double, // kg/h approx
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
        Material("s690ql", "S690QL", 0.48, "ER100S-G", "Ar/CO2 90/10", 0.88),
        Material("s890ql", "S890QL", 0.52, "ER100S-G", "Ar/CO2 90/10", 0.85),
        Material("316l", "AISI 316L", 0.04, "ER316LSi", "Ar/CO2 98/2", 0.75),
        Material("ss304", "AISI 304", 0.05, "ER308LSi", "Ar/CO2 98/2", 0.72),
        Material("duplex", "Duplex 2205", 0.03, "ER2209", "Ar/CO2 98/2", 0.70),
        Material("al6082", "Al 6082", 0.0, "ER5356", "Ar 100%", 0.55, 2.70),
        Material("al5754", "Al 5754", 0.0, "ER5356", "Ar 100%", 0.58, 2.67),
        Material("al5083", "Al 5083", 0.0, "ER5183", "Ar 100%", 0.52, 2.66),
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

        // Improved base current with more factors (educational)
        val baseCurrent = when (process.uppercase()) {
            "MIG", "MAG" -> (t * 16 + 50) * mat.processFactor
            "TIG" -> (t * 10 + 40) * mat.processFactor
            "STICK" -> (t * 20 + 60) * mat.processFactor
            "FLUX-CORE" -> (t * 18 + 55) * mat.processFactor
            else -> (t * 16 + 50) * mat.processFactor
        }
        val posFactor = when (position) {
            "PA", "PB" -> 1.0
            "PC", "PF" -> 0.9
            else -> 0.8
        }
        val current = (baseCurrent * posFactor * (1.0 + (wd - 1.2) * 0.12)).toInt().coerceIn(40, 450)

        val voltage = when (process.uppercase()) {
            "TIG" -> 11.0 + t * 0.35
            "STICK" -> 18.0 + current * 0.025
            else -> 15.0 + current * 0.035
        }.coerceIn(10.0, 38.0)

        val travelSpeed = when (position) {
            "PA", "PB" -> 300
            "PC", "PF" -> 240
            "PD", "PE", "PG" -> 190
            else -> 260
        }.let { it + (if (joint == "fillet") 25 else 0) - (if (t > 12) 20 else 0) }

        val efficiency = when (process.uppercase()) {
            "TIG" -> 0.55
            "STICK" -> 0.70
            else -> 0.78
        }
        val hi = ((voltage * current * 60.0) / (travelSpeed * 1000.0)) * efficiency
        val hiRounded = (hi * 100).roundToInt() / 100.0

        // Improved t8/5 educational estimate
        val t85 = (t * t * 0.65 / (hiRounded.coerceAtLeast(0.25) * 8.5)).coerceIn(1.5, 50.0)
        val t85Rounded = (t85 * 10).roundToInt() / 10.0

        val preheat = when {
            mat.ce > 0.48 && t > 10 -> 150
            mat.ce > 0.45 && t > 12 -> 120
            mat.ce > 0.40 && t > 8 -> 80
            mat.id.startsWith("al") -> 0
            t > 25 -> 60
            else -> 0
        }

        val interpass = if (preheat > 0) preheat + 40 else 140

        val gasType = if (process.uppercase() == "STICK") "—" else mat.defaultGas
        val gasFlow = if (process.uppercase() == "STICK") 0 else if (process.uppercase() == "TIG") 8 else if (mat.id.startsWith("al")) 18 else 14

        val wireFeed = if (process.uppercase() in listOf("MIG", "MAG", "FLUX-CORE"))
            (current * 0.028 * (1.2 / wd)).coerceIn(1.5, 22.0) else 0.0

        val stickOut = if (process.uppercase() in listOf("MIG", "MAG")) if (wd > 1.4) 18 else 12 else 0

        val recWire = when {
            t < 3 -> 0.8
            t < 8 -> 1.0
            t < 15 -> 1.2
            else -> 1.6
        }

        val polarity = when (process.uppercase()) {
            "TIG" -> "DCEN"
            else -> "DCEP"
        }

        // Deposition rate approx kg/h
        val depRate = if (wireFeed > 0) (wireFeed * 60 * Math.PI * (wd/2)*(wd/2) * mat.density / 1000 * 0.9) else 0.0
        val depRounded = (depRate * 100).roundToInt() / 100.0

        var risk = 15
        if (mat.ce > 0.45) risk += 20
        else if (mat.ce > 0.40) risk += 10
        if (t > 12) risk += 8
        if (position in listOf("PD", "PE", "PG")) risk += 18
        if (hiRounded > 2.2) risk += 12
        if (preheat == 0 && mat.ce > 0.38 && t > 10) risk += 15
        if (mat.id.startsWith("al") && process.uppercase() != "TIG") risk += 10
        risk = risk.coerceIn(5, 95)

        val multiPass = t > 8 || (joint == "butt" && t > 5)

        val insights = mutableListOf<String>()
        insights += "Ориентировочный HI ≈ ${hiRounded} кДж/мм — проверьте по WPS."
        if (preheat > 0) insights += "Рекомендуется подогрев ~$preheat °C из-за CE/толщины."
        if (position in listOf("PF", "PG", "PD", "PE")) insights += "Позиция $position — снизьте ток на 10-15% и контролируйте ванну."
        if (mat.id.startsWith("al")) insights += "Алюминий: обязательна чистка оксидной плёнки, чистый Ar, короткая дуга."
        if (multiPass) insights += "Многопроходная сварка: контролируйте межпроходную температуру и межпроходную очистку."
        insights += "Диаметр проволоки $wd мм влияет на токовую плотность."
        if (depRounded > 0) insights += "Приблизительная скорость наплавки: ${depRounded} кг/ч."

        val defects = mutableListOf<String>()
        if (hiRounded > 2.5) defects += "Риск перегрева / деформации"
        if (risk > 55) defects += "Повышенный риск холодных трещин"
        if (position == "PG") defects += "Риск непровара или подрезов в PG"
        if (mat.id.startsWith("al") && process.uppercase() != "TIG") defects += "Высокий риск пористости на Al"
        if (wireFeed > 15) defects += "Высокая скорость проволоки — следите за стабильностью"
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
            depositionRate = depRounded,
            insights = insights,
            predictedDefects = defects
        )
    }

    fun optimizeRecommendation(rec: Recommendation): Recommendation {
        val newCurrent = (rec.current * 0.85).toInt()
        val newSpeed = (rec.travelSpeed * 1.15).toInt()
        val efficiency = 0.78
        val newHi = ((rec.voltage * newCurrent * 60.0) / (newSpeed * 1000.0)) * efficiency
        val newHiR = (newHi * 100).roundToInt() / 100.0
        val newT85 = (rec.t85 * (newHiR / rec.hi.coerceAtLeast(0.1))).coerceIn(1.2, 55.0)
        val newRisk = (rec.risk * 0.80).toInt().coerceAtLeast(5)

        return rec.copy(
            current = newCurrent,
            travelSpeed = newSpeed,
            hi = newHiR,
            t85 = (newT85 * 10).roundToInt() / 10.0,
            risk = newRisk,
            insights = rec.insights + "Оптимизировано: ток ↓15%, скорость ↑15% для снижения HI и риска."
        )
    }

    fun diagnose(input: String): String {
        val q = input.lowercase().trim()
        return when {
            q.contains("porosity") || q.contains("пористость") || q.contains("поры") ->
                "Пористость: проверьте расход/чистоту газа, вылет, чистоту поверхности, влажность проволоки. Для Al критично."
            q.contains("undercut") || q.contains("подрез") ->
                "Подрез: слишком высокий ток/скорость, неправильный угол горелки. Снизьте ток, замедлите."
            q.contains("crack") || q.contains("трещин") ->
                "Трещины: высокий CE, недостаточный подогрев, жёсткое закрепление. Проверьте WPS."
            q.contains("lack of fusion") || q.contains("непровар") || q.contains("lof") ->
                "Непровар: низкий ток, высокая скорость, плохая подготовка. Увеличьте ток."
            q.contains("kuka") || q.contains("kss") || q.contains("master") || q.contains("slave") || q.contains("robo") ->
                "KUKA: проверьте режим (T1/AUT), enabling, drives ON, программу, ошибки в сообщениях. Для RoboTeam — синхронизацию."
            q.contains("spatter") || q.contains("брызг") ->
                "Брызги: нестабильная дуга, неверный вылет/газ. Снизьте ток или смените на Ar/СО2."
            q.contains("burn through") || q.contains("прожог") ->
                "Прожог: слишком высокий ток/низкая скорость на тонком материале. Снизьте ток."
            q.contains("code") && q.contains("kuka") ->
                "Код KUKA: смотрите сообщение на пульте и документацию KSS 5.5. Частые — диск, приводы, безопасность."
            q.isBlank() -> "Введите описание дефекта или код KUKA для диагностики."
            else -> "Общая рекомендация: сверьтесь с WPS, проверьте параметры дуги, подготовку и газ. Для KUKA — документация KSS."
        }
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Перед сваркой Al всегда зачищайте оксидную плёнку.",
            "В позиции PG держите короткую дугу и контролируйте ванну.",
            "Вылет проволоки 10-18 мм для MIG/MAG стабилизирует дугу.",
            "Подогрев снижает риск холодных трещин на сталях с высоким CE.",
            "Проверяйте расход газа: для MIG 12-20 л/мин в зависимости от материала.",
            "На KCP в T1 всегда держите enabling в среднем положении.",
            "t8/5 важнее абсолютного HI для микроструктуры.",
            "Для толстых сечений используйте многопроходную с контролем температуры."
        )
        return tips[(LocalDateTime.now().dayOfYear % tips.size)]
    }

    fun nextAction(completedIds: Set<String>, weakCategories: Set<String>): String {
        if (completedIds.isEmpty()) return "Начните с обзора пульта KCP и базовых процедур."
        if (weakCategories.isNotEmpty()) return "Повторите темы: ${weakCategories.joinToString(", ")}. Затем квиз."
        return "Отличный прогресс! Попробуйте калькулятор на реальных задачах или симулятор."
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
            QuizQuestion("Для толстых сечений часто нужен:", listOf("Подогрев", "Больше брызг", "Меньше газа", "Только TIG"), 0, "calculator"),
            QuizQuestion("Полярность для большинства MIG:", listOf("DCEN", "DCEP", "AC", "Не важна"), 1, "calculator"),
            QuizQuestion("Space Mouse используется для:", listOf("Ввода текста", "Ручного перемещения робота", "Выбора режима", "Сообщений"), 1, "kcp-overview"),
            QuizQuestion("Режим AUT на KCP:", listOf("Требует enabling", "Автомат с пульта без enabling", "Только для теста", "Внешний"), 1, "mode-switch"),
            QuizQuestion("Для нержавеющей рекомендуется:", listOf("Обычный стальной газ", "Специальный газ и присадка", "CO2", "Без газа"), 1, "calculator"),
            QuizQuestion("E-STOP на KCP:", listOf("Останавливает программу мягко", "Аварийный останов, блокируется", "Только для дисплея", "Включает приводы"), 1, "kcp-overview"),
            QuizQuestion("t8/5 влияет на:", listOf("Цвет шва", "Микроструктуру и твёрдость", "Скорость проволоки", "Потребление газа"), 1, "calculator"),
            QuizQuestion("Drives ON на KCP:", listOf("Включает приводы робота", "Запускает программу", "Открывает меню", "Сохраняет изменения"), 0, "kcp-overview")
        )
        return pool.shuffled().take(count.coerceIn(4, 12))
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weak: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = 6
        val boost = if (weak.isNotEmpty()) 3 else 0
        val penalty = if (lastTotal > 0 && lastScore * 1.0 / lastTotal < 0.5) 2 else 0
        return (base + boost + penalty).coerceIn(5, 12)
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) (score * 100 / total) else 0
        return "Пройдено процедур: ${completedIds.size}. Серия: $streak дн. Квиз: $score/$total ($pct%). Продолжайте обучение!"
    }

    fun updateSm2(quality: Int, currentEase: Double, interval: Int): Pair<Double, Int> {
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
