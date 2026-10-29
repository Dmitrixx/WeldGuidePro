package com.weldguide.pro.data

import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.pow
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
        val gasFlowNote: String = "",
        val polarityNote: String = "",
        val depositionRateNote: String = "",
        val adjustmentHint: String = ""
    )

    data class DiagnosisResult(
        val severity: String, // low | medium | high
        val likelyCauses: List<String>,
        val checks: List<String>,
        val relatedProcedureIds: List<String>,
        val recommendedFix: String = ""
    )

    data class QuizQuestion(
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val procedureId: String,
        val explanation: String = ""
    )

    // --- SM-2-like spaced repetition (improved ease adjustment) ---
    fun updateSm2(ease: Double, quality: Int): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        val newEase = max(1.3, ease + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)))
        val intervalDays = when {
            q < 3 -> 1
            else -> max(1, (newEase * (q / 5.0) * 4).toInt())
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
            val interval = max(1, (ease * 2.2).toInt())
            (today - last) >= interval && proc.id !in completedIds
        }

        if (due.isNotEmpty()) {
            val next = due.minByOrNull { lastReviewed[it.id] ?: 0L }
            return "Пора повторить: ${next?.title ?: "урок"} (due review, SM-2+)"
        }

        if (weakCategories.isNotEmpty()) {
            val weakProc = allProcedures.firstOrNull { it.category in weakCategories && it.id !in completedIds }
            if (weakProc != null) return "Слабая тема: ${weakProc.title} (${weakProc.category})"
        }

        val unfinished = allProcedures.firstOrNull { it.id !in completedIds }
        if (unfinished != null) return "Продолжить обучение: ${unfinished.title}"

        if (streak >= 3) return "Отличная серия $streak дней! Пройдите квиз или симулятор."
        return "Все процедуры пройдены. Практикуйтесь на пульте KCP2 или рассчитывайте параметры."
    }

    fun dailyTip(weakCategories: Set<String>): String {
        val tips = listOf(
            "Тепловой ввод: HI = (V × I × k) / v × 0.06 (кДж/мм). k≈0.8 для MIG, 0.6 для TIG.",
            "Для алюминия TIG часто используется AC с balance ~70-80% EN.",
            "Stick-out 10-15 мм для MIG снижает риск подрезов.",
            "Всегда проверяйте enabling в центральном положении в T1/T2.",
            "Код 314 часто связан с разрядом батареи энкодера — проверьте mastering.",
            "Перед AUT убедитесь, что программа протестирована в T1 и зона свободна.",
            "Полярность DCEP стандарт для стали MIG; DCEN для некоторых флюсов.",
            "Расход газа ~10-15 л/мин для MIG, зависит от диаметра сопла.",
            "Слабые категории: ${weakCategories.joinToString(", ").ifEmpty { "нет" }} — сфокусируйтесь на них.",
            "Используйте калькулятор параметров как стартовую точку, затем подстройте по шву.",
            "Диаметр проволоки сильно влияет на ток: для 1.0 мм MIG ~150-250 A, для 1.2 мм выше.",
            "При пористости сначала проверьте газ и чистоту, потом ток/скорость."
        )
        return tips.random()
    }

    fun searchProcedures(query: String): List<Procedure> {
        if (query.isBlank()) return allProcedures
        val q = query.lowercase()
        return allProcedures.filter { proc ->
            proc.title.lowercase().contains(q) ||
            proc.subtitle.lowercase().contains(q) ||
            proc.category.lowercase().contains(q) ||
            proc.steps.any { step ->
                step.title.lowercase().contains(q) ||
                step.text.lowercase().contains(q) ||
                step.checks.any { it.lowercase().contains(q) } ||
                step.legend.any { it.title.lowercase().contains(q) || it.desc.lowercase().contains(q) }
            }
        }.sortedByDescending { proc ->
            var score = 0
            if (proc.title.lowercase().contains(q)) score += 10
            if (proc.subtitle.lowercase().contains(q)) score += 5
            score
        }
    }

    fun related(procedureId: String): List<String> {
        val proc = allProcedures.find { it.id == procedureId } ?: return emptyList()
        return allProcedures
            .filter { it.id != procedureId && (it.category == proc.category || it.title.contains(proc.category, true)) }
            .take(4)
            .map { it.id }
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weakCategories: Set<String>, lastScore: Int?, lastTotal: Int?): Int {
        val base = 5 + completedIds.size / 3
        val weakBonus = weakCategories.size * 2
        val performance = if (lastTotal != null && lastTotal > 0 && lastScore != null) {
            if (lastScore * 100 / lastTotal < 70) 3 else 0
        } else 0
        return (base + weakBonus + performance).coerceIn(5, 15)
    }

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        val pool = allProcedures.filter { it.id in completedIds || it.category in weakCategories }
        if (pool.isEmpty()) return emptyList()
        val questions = mutableListOf<QuizQuestion>()
        repeat(count.coerceAtMost(pool.size * 2)) {
            val proc = pool.random()
            val step = proc.steps.randomOrNull() ?: return@repeat
            val correct = step.checks.randomOrNull() ?: step.title
            val options = listOf(correct, "Неверное действие", "Игнорировать предупреждение", "Пропустить проверку").shuffled()
            questions.add(
                QuizQuestion(
                    question = "Что важно в процедуре «${proc.title}»: ${step.title}?",
                    options = options,
                    correctIndex = options.indexOf(correct),
                    procedureId = proc.id,
                    explanation = step.text.take(120) + "..."
                )
            )
        }
        return questions.distinctBy { it.question }.take(count)
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val percent = if (total > 0) score * 100 / total else 0
        return """
            Учебный сертификат WeldGuide Pro
            Пройдено процедур: ${completedIds.size}
            Серия: $streak дней
            Результат квиза: $score / $total ($percent%)
            Дата: ${LocalDate.now()}
            Это учебный документ, не официальный сертификат.
        """.trimIndent()
    }

    fun recommendWeldParams(
        material: String,
        thicknessMm: Double,
        process: String,
        position: String,
        jointType: String,
        stickOutMm: Double,
        wireDiaMm: Double
    ): WeldParams {
        val t = thicknessMm.coerceIn(0.5, 25.0)
        val wd = wireDiaMm.coerceIn(0.6, 1.6)
        val procUp = process.uppercase()

        // More accurate base current considering wire diameter (rough empirical)
        val diaFactor = (wd / 1.0).pow(1.6)
        val baseCurrent = when (procUp) {
            "MIG", "GMAW" -> ((t * 35 + 40) * diaFactor).roundToInt()
            "TIG", "GTAW" -> ((t * 28 + 15)).roundToInt()
            "FCAW" -> ((t * 36 + 30) * diaFactor).roundToInt()
            else -> ((t * 32) * diaFactor).roundToInt()
        }
        val current = when (position.lowercase()) {
            "vertical", "overhead" -> (baseCurrent * 0.82).roundToInt()
            else -> baseCurrent
        }.coerceIn(50, 400)

        val voltage = when (procUp) {
            "MIG", "GMAW" -> 14.5 + current / 28.0 + (wd - 1.0) * 1.5
            "TIG", "GTAW" -> 10.5 + current / 35.0
            else -> 16.5 + current / 30.0
        }
        val wireSpeedMmin = when (procUp) {
            "MIG", "GMAW", "FCAW" -> (current * 0.12 / wd.pow(0.5)).roundToInt().coerceIn(2, 20)
            else -> 0
        }
        val wireSpeed = if (wireSpeedMmin > 0) "$wireSpeedMmin м/мин" else "—"

        val gas = when {
            material.contains("alu", true) || material.contains("aluminum", true) -> "Ar 100% или Ar/He"
            material.contains("stainless", true) || material.contains("нерж", true) -> "Ar + 2% CO2 или Ar/O2"
            else -> "Ar + 8-18% CO2"
        }
        val polarity = when {
            procUp == "TIG" && material.contains("alu", true) -> "AC"
            procUp in listOf("MIG", "GMAW", "FCAW") -> "DCEP (электрод +)"
            else -> "DCEN или по рекомендации"
        }
        val k = when (procUp) {
            "TIG", "GTAW" -> 0.6
            else -> 0.8
        }
        val travelSpeed = when (position.lowercase()) {
            "vertical", "overhead" -> 12.0 + t * 0.5
            else -> 22.0 + t * 0.8
        }.coerceIn(8.0, 40.0) // cm/min
        val heatInput = (voltage * current * k) / (travelSpeed * 10) * 0.06 // rough kJ/mm
        val gasFlow = when (procUp) {
            "TIG" -> "6-10 л/мин"
            else -> "12-18 л/мин"
        }
        // Rough deposition rate g/min for MIG (approx 0.9 * wire density * area * speed)
        val depRate = if (procUp in listOf("MIG", "GMAW", "FCAW") && wireSpeedMmin > 0) {
            val area = Math.PI * (wd / 2).pow(2)
            (area * wireSpeedMmin * 7.8 * 0.95 / 100).roundToInt() // rough g/min
        } else 0

        val adjustment = when {
            jointType.contains("fillet", true) -> "Для углового шва можно чуть повысить ток."
            position.contains("overhead", true) -> "В потолочной позиции снижайте ток и увеличивайте stick-out."
            else -> "Наблюдайте за ванной: при избытке металла снизьте скорость проволоки."
        }

        return WeldParams(
            process = process,
            currentA = "$current A",
            voltageV = "%.1f V".format(voltage),
            wireSpeed = wireSpeed,
            gas = gas,
            notes = "Стартовые параметры для $material, толщина ${"%.1f".format(t)} мм, ø${"%.1f".format(wd)} мм, соединение $jointType. Подстройте по внешнему виду шва.",
            heatInputNote = "Ориентир HI ≈ %.2f кДж/мм (k=$k)".format(heatInput),
            travelSpeedNote = "Скорость ≈ %.0f см/мин".format(travelSpeed),
            stickOutNote = "Stick-out ≈ ${"%.0f".format(stickOutMm)} мм",
            gasFlowNote = "Расход газа: $gasFlow",
            polarityNote = "Полярность: $polarity",
            depositionRateNote = if (depRate > 0) "Ориентир наплавки ≈ $depRate г/мин" else "",
            adjustmentHint = adjustment
        )
    }

    fun diagnose(symptom: String): DiagnosisResult {
        val s = symptom.lowercase()
        return when {
            s.contains("314") || s.contains("батаре") || s.contains("encoder") || s.contains("энкодер") ->
                DiagnosisResult(
                    "medium",
                    listOf("Разряд батареи энкодера", "Потеря mastering", "Проблема с кабелем X11"),
                    listOf("Проверить напряжение батареи", "Выполнить mastering", "Проверить разъёмы энкодеров"),
                    listOf("mastering", "diagnostics"),
                    "Выполните mastering после замены батареи."
                )
            s.contains("310") || s.contains("safety") || s.contains("безопас") ->
                DiagnosisResult(
                    "high",
                    listOf("Разомкнута цепь безопасности", "E-STOP нажат", "Ограждение открыто", "Проблема SSB"),
                    listOf("Проверить все E-STOP", "Закрыть ограждения", "Сбросить safety circuit"),
                    listOf("safety", "estop"),
                    "Сбросьте цепь безопасности только после устранения причины."
                )
            s.contains("106") || s.contains("master") || s.contains("мастер") ->
                DiagnosisResult(
                    "medium",
                    listOf("Требуется mastering", "Потеря позиции после выключения"),
                    listOf("Выполнить mastering всех осей", "Проверить батарею"),
                    listOf("mastering"),
                    "Mastering обязателен после сбоя батареи или механического вмешательства."
                )
            s.contains("144") || s.contains("soft") || s.contains("софт") ->
                DiagnosisResult(
                    "medium",
                    listOf("Ошибка программного обеспечения", "Проблема с KSS"),
                    listOf("Перезагрузить контроллер", "Проверить версию KSS"),
                    listOf("diagnostics"),
                    "Запишите полный текст сообщения и перезагрузите."
                )
            s.contains("porosity") || s.contains("порист") || s.contains("газ") ->
                DiagnosisResult(
                    "medium",
                    listOf("Недостаток защитного газа", "Загрязнение, влага", "Сквозняк", "Неправильный stick-out"),
                    listOf("Проверить расход газа", "Очистить поверхность", "Увеличить stick-out при необходимости"),
                    listOf("welding-defects"),
                    "Проверьте газ первым делом."
                )
            s.contains("undercut") || s.contains("подрез") ->
                DiagnosisResult(
                    "low",
                    listOf("Слишком высокая скорость", "Неправильный угол", "Высокий ток"),
                    listOf("Снизить ток или скорость", "Скорректировать угол горелки"),
                    emptyList(),
                    "Снизьте ток на 10-15% или скорость перемещения."
                )
            s.contains("crack") || s.contains("трещ") || s.contains("hot crack") ->
                DiagnosisResult(
                    "high",
                    listOf("Высокий тепловой ввод", "Неподходящий присадочный материал", "Высокое содержание примесей"),
                    listOf("Снизить ток/скорость", "Проверить материал присадки", "Контролировать межпроходную температуру"),
                    emptyList(),
                    "Снизьте тепловой ввод и проверьте соответствие присадки."
                )
            s.contains("lack of fusion") || s.contains("непровар") || s.contains("fusion") ->
                DiagnosisResult(
                    "medium",
                    listOf("Низкий ток", "Высокая скорость", "Неправильный угол", "Загрязнение"),
                    listOf("Повысить ток", "Снизить скорость", "Очистить кромки"),
                    emptyList(),
                    "Повысьте ток или снизьте скорость перемещения."
                )
            else ->
                DiagnosisResult(
                    "low",
                    listOf("Требуется дополнительная диагностика", "Проверьте сообщения на пульте"),
                    listOf("Записать точный код/текст сообщения", "Проверить логи", "Обратиться к руководству KSS"),
                    listOf("diagnostics"),
                    "Уточните код сообщения для более точной диагностики."
                )
        }
    }
}
