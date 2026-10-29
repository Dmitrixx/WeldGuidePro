package com.weldguide.pro.data

import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

object SmartGuide {

    data class WeldParams(
        val process: String,
        val currentA: String,
        val voltageV: String,
        val wireSpeed: String,
        val gas: String,
        val notes: String,
        val heatInputNote: String = "",
        val travelSpeedNote: String = "",
        val stickOutNote: String = "",
        val gasFlowNote: String = ""
    )

    data class DiagnosisResult(
        val severity: String, // low | medium | high
        val likelyCauses: List<String>,
        val checks: List<String>,
        val relatedProcedureIds: List<String>
    )

    data class QuizQuestion(
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val procedureId: String,
        val explanation: String = ""
    )

    // --- SM-2-like spaced repetition ---
    fun updateSm2(ease: Double, quality: Int): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        val newEase = max(1.3, ease + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)))
        val intervalDays = when {
            q < 3 -> 1
            else -> max(1, (ease * (q / 5.0) * 3).toInt())
        }
        return newEase to intervalDays
    }

    fun nextBestAction(
        completedIds: Set<String>,
        weakCategories: Set<String>,
        lastReviewed: Map<String, Long>,
        streak: Int,
        easeFactors: Map<String, Double>
    ): String {
        val today = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
        val due = allProcedures.filter { proc ->
            val last = lastReviewed[proc.id] ?: 0L
            val ease = easeFactors[proc.id] ?: 2.5
            val interval = max(1, (ease * 2).toInt())
            (today - last) >= interval && proc.id !in completedIds
        }

        if (due.isNotEmpty()) {
            val next = due.minByOrNull { lastReviewed[it.id] ?: 0L }
            return "Пора повторить: ${next?.title ?: "урок"} (due review, SM-2)"
        }

        if (weakCategories.isNotEmpty()) {
            val weakProc = allProcedures.firstOrNull { it.category in weakCategories && it.id !in completedIds }
            if (weakProc != null) return "Слабая тема: ${weakProc.title} (${weakProc.category})"
        }

        val unfinished = allProcedures.firstOrNull { it.id !in completedIds }
        if (unfinished != null) return "Продолжить обучение: ${unfinished.title}"

        if (streak >= 3) return "Отличная серия $streak дней! Пройдите квиз или симулятор."
        return "Все процедуры пройдены. Практикуйтесь на пульте KCP2."
    }

    fun dailyTip(weakCategories: Set<String>): String {
        val tips = mutableListOf(
            "В T1 всегда держите enabling в центральном положении.",
            "Перед AUT проверьте ограждения и зону безопасности.",
            "Пористость часто связана с газом, чистотой или вылетом.",
            "Сингулярность: избегайте вытянутого положения и низкого A5.",
            "E-STOP проверяйте в начале смены.",
            "Drives ON только после проверки зоны.",
            "Stick-out 10-15 мм обычно оптимален для MIG.",
            "Для угловых швов снижайте ток на 10-15%.",
            "Диаметр проволоки влияет на ток: толще — выше ток.",
            "Расход газа: 12-18 л/мин для MIG обычно.",
            "После коллизии всегда проверяйте mastering.",
            "Используйте калькулятор параметров перед настройкой."
        )
        if ("welding" in weakCategories) tips.add(0, "Повторите параметры сварки и дефекты.")
        if ("interface" in weakCategories) tips.add(0, "Отработайте режимы T1/T2/AUT на симуляторе.")
        if ("commissioning" in weakCategories) tips.add(0, "Мастеринг и референсные точки — критичны.")
        return tips.random()
    }

    fun searchProcedures(query: String): List<Procedure> {
        if (query.isBlank()) return allProcedures
        val q = query.lowercase()
        return allProcedures.map { proc ->
            var score = 0
            if (proc.title.lowercase().contains(q)) score += 10
            if (proc.subtitle.lowercase().contains(q)) score += 5
            if (proc.category.lowercase().contains(q)) score += 4
            proc.steps.forEach { step ->
                if (step.title.lowercase().contains(q)) score += 3
                if (step.text.lowercase().contains(q)) score += 1
                step.checks.forEach { if (it.lowercase().contains(q)) score += 2 }
            }
            proc to score
        }.filter { it.second > 0 }.sortedByDescending { it.second }.map { it.first }
    }

    fun diagnose(symptom: String): DiagnosisResult {
        val s = symptom.lowercase()
        return when {
            s.contains("porosity") || s.contains("пористост") || s.contains("пор") ->
                DiagnosisResult(
                    "medium",
                    listOf("Недостаточный газ", "Загрязнение поверхности", "Слишком большой вылет", "Сквозняк"),
                    listOf("Проверить расход газа", "Очистить зону", "Уменьшить stick-out", "Закрыть двери"),
                    listOf("welding-defects", "gas-setup")
                )
            s.contains("undercut") || s.contains("подрез") ->
                DiagnosisResult(
                    "medium",
                    listOf("Слишком высокая скорость", "Неправильный угол", "Высокий ток"),
                    listOf("Снизить скорость", "Скорректировать угол", "Уменьшить ток"),
                    listOf("welding-defects")
                )
            s.contains("fusion") || s.contains("непровар") || s.contains("lack of fusion") ->
                DiagnosisResult(
                    "high",
                    listOf("Низкий ток", "Неправильный угол", "Загрязнение", "Слишком быстрая скорость"),
                    listOf("Увеличить ток", "Проверить подготовку кромок", "Очистить"),
                    listOf("welding-defects")
                )
            s.contains("spatter") || s.contains("брызг") ->
                DiagnosisResult(
                    "low",
                    listOf("Высокое напряжение", "Неправильный газ", "Загрязнение", "Большой stick-out"),
                    listOf("Снизить напряжение", "Проверить газ", "Очистить", "Уменьшить вылет"),
                    listOf("welding-defects", "welding-setup")
                )
            s.contains("crack") || s.contains("трещин") ->
                DiagnosisResult(
                    "high",
                    listOf("Высокий тепловой ввод", "Загрязнение", "Неправильный материал присадки", "Остаточные напряжения"),
                    listOf("Снизить ток/скорость", "Очистить", "Проверить WPS", "Предварительный подогрев"),
                    listOf("welding-defects")
                )
            s.contains("encoder") || s.contains("314") || s.contains("position") ->
                DiagnosisResult(
                    "high",
                    listOf("Проблема с энкодером", "Кабель RDC", "Мастеринг сбит"),
                    listOf("Проверить кабели", "Выполнить mastering", "Перезагрузка контроллера"),
                    listOf("mastering", "cables")
                )
            s.contains("e-stop") || s.contains("emergency") || s.contains("авар") ->
                DiagnosisResult(
                    "high",
                    listOf("Нажат E-STOP", "Цепь безопасности разомкнута"),
                    listOf("Проверить все E-STOP", "Сбросить цепь"),
                    listOf("kcp-overview", "safety")
                )
            s.contains("singularity") || s.contains("сингуляр") ->
                DiagnosisResult(
                    "medium",
                    listOf("Ось близка к сингулярности", "Вытянутое положение"),
                    listOf("Изменить ориентацию", "Jog от сингулярности"),
                    listOf("singularity")
                )
            s.contains("collision") || s.contains("столкнов") || s.contains("crash") ->
                DiagnosisResult(
                    "high",
                    listOf("Коллизия с оснасткой/деталью", "Неверная программа"),
                    listOf("Проверить зону", "Откатить программу", "Проверить tool/base"),
                    listOf("recovery", "program")
                )
            s.contains("drives") || s.contains("привод") ->
                DiagnosisResult(
                    "medium",
                    listOf("Drives OFF", "Ошибка привода", "Температура"),
                    listOf("Drives ON", "Проверить охлаждение", "Сообщения"),
                    listOf("kcp-overview", "drives")
                )
            s.contains("wire") || s.contains("проволок") || s.contains("feed") || s.contains("stick") ->
                DiagnosisResult(
                    "medium",
                    listOf("Проблема подачи", "Ролики", "Линер", "Натяжение", "Прилипание проволоки"),
                    listOf("Проверить ролики", "Очистить канал", "Натяжение", "Проверить контактный наконечник"),
                    listOf("welding-setup")
                )
            s.contains("arc blow") || s.contains("дутье") ->
                DiagnosisResult(
                    "medium",
                    listOf("Магнитное поле", "Неправильное заземление", "Высокий ток"),
                    listOf("Изменить точку заземления", "Снизить ток", "Использовать AC для некоторых материалов"),
                    listOf("welding-setup")
                )
            s.contains("burn") || s.contains("прожог") || s.contains("burn-through") ->
                DiagnosisResult(
                    "medium",
                    listOf("Слишком высокий ток", "Медленная скорость", "Тонкий материал", "Большой gap"),
                    listOf("Снизить ток", "Увеличить скорость", "Проверить толщину", "Уменьшить зазор"),
                    listOf("welding-defects", "welding-setup")
                )
            s.contains("slag") || s.contains("шлак") ->
                DiagnosisResult(
                    "medium",
                    listOf("Неправильный угол", "Загрязнение", "Недостаточный ток", "Плохая очистка между проходами"),
                    listOf("Скорректировать угол", "Очистить", "Проверить ток", "Улучшить очистку"),
                    listOf("welding-defects")
                )
            s.contains("incomplete") || s.contains("неполный") || s.contains("penetration") ->
                DiagnosisResult(
                    "high",
                    listOf("Низкий ток", "Быстрая скорость", "Неправильный угол", "Загрязнение"),
                    listOf("Увеличить ток", "Снизить скорость", "Проверить подготовку"),
                    listOf("welding-defects")
                )
            else -> DiagnosisResult(
                "low",
                listOf("Общая диагностика: проверьте сообщения KSS", "Осмотрите кабели и датчики", "Запишите точный код ошибки"),
                listOf("Откройте окно сообщений", "Запишите код", "Сверьте с руководством KSS", "Проверьте кабели X11/RDC"),
                listOf("kcp-overview", "diagnostics")
            )
        }
    }

    fun recommendWeldParams(
        material: String,
        thickness: Double,
        process: String,
        position: String = "flat",
        jointType: String = "butt",
        stickOut: Double = 12.0,
        wireDia: Double = 1.0
    ): WeldParams {
        val t = thickness.coerceIn(0.5, 25.0)
        val wd = wireDia.coerceIn(0.6, 2.4)
        var current = when (process.uppercase()) {
            "TIG" -> (40 + t * 12).toInt()
            "FCAW" -> (80 + t * 18).toInt()
            else -> (70 + t * 15).toInt() // MIG
        }
        // Wire diameter adjustment (thicker wire needs more current)
        current = (current * (wd / 1.0).coerceIn(0.7, 1.4)).toInt()
        var voltage = when (process.uppercase()) {
            "TIG" -> 10.0 + t * 0.4
            else -> 16.0 + t * 0.6
        }
        var speedFactor = 1.0
        val posNote = when (position.lowercase()) {
            "horiz", "horizontal" -> { current = (current * 0.9).toInt(); speedFactor = 0.9; "Горизонталь: чуть меньше тока" }
            "vert", "vertical" -> { current = (current * 0.85).toInt(); speedFactor = 0.75; "Вертикаль: ниже ток, медленнее" }
            "over", "overhead" -> { current = (current * 0.8).toInt(); speedFactor = 0.7; "Потолочная: осторожно, низкий ток" }
            else -> "Положение 1G/flat: стандартные параметры"
        }

        val jointNote = when (jointType.lowercase()) {
            "fillet", "угол" -> { current = (current * 0.9).toInt(); "Угловой шов: -10% тока" }
            "lap", "нахлест" -> { current = (current * 0.95).toInt(); "Нахлёст: небольшое снижение тока" }
            else -> "Стыковой шов: стандарт"
        }

        val so = stickOut.coerceIn(5.0, 25.0)
        val stickNote = when {
            so > 18 -> { current = (current * 1.05).toInt(); "Большой вылет: чуть выше ток, риск пористости" }
            so < 8 -> { current = (current * 0.95).toInt(); "Малый вылет: ниже ток" }
            else -> "Вылет ~$so мм: оптимально"
        }

        val materialNote = when (material.lowercase()) {
            "stainless" -> "Нержавейка: держите низкий тепловой ввод"
            "aluminum" -> "Алюминий: выше ток, чистая поверхность, AC для TIG"
            else -> "Сталь: стандартные настройки"
        }

        val heat = (current * voltage / 1000.0 / (0.4 * speedFactor)).let { "%.2f".format(it) }
        val gasFlow = when (process.uppercase()) {
            "TIG" -> "8-12 L/min"
            "FCAW" -> "15-20 L/min"
            else -> "12-18 L/min"
        }
        return WeldParams(
            process = process.uppercase(),
            currentA = "$current A",
            voltageV = "${"%.1f".format(voltage)} V",
            wireSpeed = if (process.uppercase() == "TIG") "—" else "${(current * 0.12).toInt()} m/min",
            gas = when {
                material.lowercase() == "aluminum" -> "Ar 100%"
                process.uppercase() == "FCAW" -> "CO2 или Ar/CO2"
                else -> "Ar/CO2 80/20"
            },
            notes = "$materialNote. $posNote. $jointNote. Wire Ø$wd mm. Учебные значения — сверяйте с WPS.",
            heatInputNote = "Ориентир теплового ввода: ~$heat кДж/мм",
            travelSpeedNote = "Скорость сварки скорректирована под позицию (×${"%.2f".format(speedFactor)})",
            stickOutNote = stickNote,
            gasFlowNote = "Рекомендуемый расход газа: $gasFlow"
        )
    }

    fun exportProgressSummary(
        completedIds: Set<String>,
        streak: Int,
        quizHistory: List<Pair<Int, Int>>,
        easeFactors: Map<String, Double>
    ): String {
        val avg = if (quizHistory.isNotEmpty()) {
            quizHistory.map { it.first * 100.0 / maxOf(it.second, 1) }.average().toInt()
        } else 0
        return buildString {
            appendLine("WeldGuide Pro — учебный прогресс")
            appendLine("Пройдено: ${completedIds.size}/${allProcedures.size}")
            appendLine("Серия: $streak дней")
            appendLine("Средний квиз: $avg%")
            appendLine("Ease factors: ${easeFactors.size} процедур")
            appendLine("Экспорт: ${LocalDate.now()}")
        }
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) score * 100 / total else 0
        return "Сертификат обучения (учебный)\nПройдено процедур: ${completedIds.size}\nКвиз: $score/$total ($pct%)\nСерия: $streak дней\nНе заменяет официальную квалификацию."
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weakCategories: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = 5 + completedIds.size / 3
        val weakBonus = weakCategories.size * 2
        val recent = if (lastTotal > 0 && lastScore * 100 / lastTotal < 70) 3 else 0
        return (base + weakBonus + recent).coerceIn(5, 15)
    }

    fun generateQuizQuestions(
        completedIds: Set<String>,
        count: Int,
        weakCategories: Set<String>
    ): List<QuizQuestion> {
        val pool = allProcedures.filter { it.id in completedIds || it.category in weakCategories }
        if (pool.isEmpty()) return emptyList()

        val questions = mutableListOf<QuizQuestion>()
        val used = mutableSetOf<String>()

        repeat(count.coerceAtMost(pool.size * 2)) {
            val proc = pool.random()
            if (proc.id in used && used.size < pool.size) return@repeat
            used.add(proc.id)

            val q = when (proc.category) {
                "interface" -> QuizQuestion(
                    "Какой режим требует enabling-switch в центральном положении?",
                    listOf("T1/T2", "AUT", "AUT EXT", "Все режимы"),
                    0,
                    proc.id,
                    "В T1 и T2 enabling обязателен."
                )
                "welding" -> QuizQuestion(
                    "Что чаще всего вызывает пористость?",
                    listOf("Недостаток защитного газа", "Слишком низкий ток", "Высокая скорость проволоки", "Правильный угол"),
                    0,
                    proc.id,
                    "Газ, чистота и вылет — основные причины."
                )
                else -> QuizQuestion(
                    "Что нужно проверить перед включением Drives ON?",
                    listOf("Зону безопасности и ограждения", "Только экран", "Цвет пульта", "Ничего"),
                    0,
                    proc.id,
                    "Безопасность прежде всего."
                )
            }
            questions.add(q)
        }
        return questions.take(count)
    }

    fun related(procedureId: String): List<String> {
        val map = mapOf(
            "kcp-overview" to listOf("mode-switch", "hmi-keys", "keypad-numpad"),
            "mode-switch" to listOf("kcp-overview", "safety"),
            "welding-defects" to listOf("welding-setup", "gas-setup"),
            "mastering" to listOf("cables", "recovery"),
            "singularity" to listOf("program", "recovery")
        )
        return map[procedureId] ?: allProcedures
            .filter { it.id != procedureId && it.category == allProcedures.find { p -> p.id == procedureId }?.category }
            .take(2)
            .map { it.id }
    }
}
