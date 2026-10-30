package com.weldguide.pro.data

import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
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
        val adjustmentHint: String = "",
        val preheatNote: String = "",
        val interpassNote: String = "",
        val pulseNote: String = "",
        val confidence: String = "учебный ориентир ~70%"
    )

    data class DiagnosisResult(
        val severity: String, // low | medium | high
        val likelyCauses: List<String>,
        val checks: List<String>,
        val relatedProcedureIds: List<String>,
        val recommendedFix: String = "",
        val confidence: Int = 65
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
            q == 3 -> max(1, (newEase * 1.8).toInt())
            q == 4 -> max(2, (newEase * 2.6).toInt())
            else -> max(3, (newEase * 3.4).toInt())
        }
        return newEase to intervalDays
    }

    fun nextBestAction(
        completedIds: Set<String>,
        weakCategories: Set<String>,
        lastReviewed: Map<String, Long>,
        streak: Int,
        easeFactors: Map<String, Double>,
        quizHistory: List<Pair<Int, Int>> = emptyList()
    ): String {
        val today = LocalDate.now(ZoneId.systemDefault()).toEpochDay()

        val recentPoor = quizHistory.takeLast(5).any { (score, total) ->
            total > 0 && score * 100 / total < 75
        }

        val due = allProcedures.filter { proc ->
            val last = lastReviewed[proc.id] ?: 0L
            val ease = easeFactors[proc.id] ?: 2.5
            val interval = max(1, (ease * 2.4).toInt())
            (today - last) >= interval && proc.id !in completedIds
        }.sortedBy { lastReviewed[it.id] ?: 0L }

        if (due.isNotEmpty()) {
            val next = due.first()
            return "Пора повторить (SM-2+): ${next.title}"
        }

        if (weakCategories.isNotEmpty() || recentPoor) {
            val weakProc = allProcedures
                .filter { (it.category in weakCategories || recentPoor) && it.id !in completedIds }
                .minByOrNull { lastReviewed[it.id] ?: 0L }
            if (weakProc != null) {
                return "Приоритет слабой/ошибки: ${weakProc.title} (${weakProc.category})"
            }
        }

        val unfinished = allProcedures
            .filter { it.id !in completedIds }
            .sortedWith(compareBy(
                { lastReviewed[it.id] == null },
                { lastReviewed[it.id] ?: Long.MAX_VALUE }
            ))
        if (unfinished.isNotEmpty()) {
            val next = unfinished.first()
            return if (lastReviewed[next.id] != null) {
                "Продолжить: ${next.title}"
            } else {
                "Начать новую: ${next.title}"
            }
        }

        if (streak >= 7) return "Отличная серия $streak дней! Практикуйтесь на симуляторе или сложных квизах."
        if (streak >= 3) return "Серия $streak дней — закрепите знания квизом или диагностикой."
        return "Все процедуры пройдены. Используйте калькулятор, диагностику или симулятор пульта."
    }

    fun dailyTip(streak: Int, weakCategories: Set<String>): String {
        val tips = listOf(
            "Перед AUT всегда проверяйте программу в T1 и зону безопасности + ограждения.",
            "Enabling switch: три положения — отпущено / центр / паника. В AUT не используется.",
            "Мастеринг: идите от A1 к A6; сброс A4 сбрасывает A5/A6. Проверяйте статус.",
            "TCP калибровка критична для точности шва. Используйте 4-point или XYZ-4point.",
            "При сварке MIG: stick-out 10-15 мм обычно оптимален для стабильности дуги.",
            "Пористость часто от недостатка газа, влаги, загрязнения или сквозняка.",
            "Для алюминия MIG часто предпочтителен pulse-режим + 100% Ar.",
            "Тепловой ввод (HI) ≈ (U × I × 60) / (v × 1000) кДж/см — контролируйте для тонкого металла и нержавейки.",
            "При вертикальной сварке снижайте ток на 10-15% и увеличивайте travel speed.",
            "Перед запуском в AUT EXT проверьте сигналы PLC и safety chain.",
            "При ошибке 310 (drives) проверьте кабели X11, enabling и статус mastering.",
            "Для тонкого металла (<2 мм) используйте pulse и короткие швы для контроля HI."
        )
        val weakTip = if (weakCategories.isNotEmpty()) " Обратите внимание на: ${weakCategories.joinToString(", ")}." else ""
        return (tips.random() + weakTip).trim()
    }

    fun search(query: String): List<Procedure> {
        if (query.isBlank()) return emptyList()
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
            if (proc.title.lowercase().contains(q)) score += 15
            if (proc.subtitle.lowercase().contains(q)) score += 8
            if (proc.category.lowercase().contains(q)) score += 6
            proc.steps.forEach { step ->
                if (step.title.lowercase().contains(q)) score += 4
                if (step.text.lowercase().contains(q)) score += 2
            }
            score
        }
    }

    fun related(procedureId: String): List<String> {
        val proc = allProcedures.find { it.id == procedureId } ?: return emptyList()
        return allProcedures.filter { it.category == proc.category && it.id != procedureId }
            .take(5)
            .map { it.id }
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weakCategories: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = min(12, max(5, completedIds.size / 2))
        val boost = if (weakCategories.isNotEmpty() || (lastTotal > 0 && lastScore * 100 / lastTotal < 75)) 4 else 0
        return min(18, base + boost)
    }

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        val relevant = allProcedures.filter { it.id in completedIds || it.category in weakCategories }
        val questions = mutableListOf<QuizQuestion>()
        relevant.shuffled().forEach { proc ->
            proc.steps.forEach { step ->
                if (step.checks.isNotEmpty() && questions.size < count) {
                    val check = step.checks.random()
                    val options = (step.checks + listOf("Неизвестно", "Другое", "Не требуется")).shuffled().take(4)
                    val correct = options.indexOf(check).coerceAtLeast(0)
                    questions.add(
                        QuizQuestion(
                            question = "В «${proc.title}»: что важно проверить? (${step.title})",
                            options = options,
                            correctIndex = correct,
                            procedureId = proc.id,
                            explanation = step.text.take(150) + "..."
                        )
                    )
                }
                if (step.legend.isNotEmpty() && questions.size < count) {
                    val item = step.legend.random()
                    val options = (step.legend.map { it.title } + listOf("Другое", "Неизвестно")).shuffled().take(4)
                    val correct = options.indexOf(item.title).coerceAtLeast(0)
                    questions.add(
                        QuizQuestion(
                            question = "Что означает ${item.num} в «${proc.title}»?",
                            options = options,
                            correctIndex = correct,
                            procedureId = proc.id,
                            explanation = item.desc
                        )
                    )
                }
            }
        }
        return questions.take(count)
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) score * 100 / total else 0
        return "Учебный сертификат: пройдено ${completedIds.size} процедур. Квиз: $score/$total ($pct%). Серия: $streak дней. Не является официальной квалификацией KUKA или сварщика."
    }

    fun recommendWeldParams(
        material: String, // steel, stainless, aluminum
        process: String, // MIG, TIG, FCAW
        thicknessMm: Double,
        wireDiameter: Double = 1.0,
        position: String = "flat",
        jointType: String = "butt"
    ): WeldParams {
        val mat = material.lowercase()
        val proc = process.uppercase()

        // Empirical starting points based on common charts (steel ~30-35 A/mm, aluminum higher, stainless similar or slightly less)
        var baseCurrent = when (mat) {
            "aluminum" -> (thicknessMm * 45 + 50).roundToInt()
            "stainless" -> (thicknessMm * 32 + 45).roundToInt()
            else -> (thicknessMm * 35 + 40).roundToInt() // mild steel
        }
        // Position adjustment
        val posFactor = when (position.lowercase()) {
            "vertical", "overhead" -> 0.85
            "horizontal" -> 0.95
            else -> 1.0
        }
        baseCurrent = (baseCurrent * posFactor).roundToInt()
        // Wire diameter influence
        if (wireDiameter > 1.2) baseCurrent = (baseCurrent * 1.1).roundToInt()
        if (wireDiameter < 0.8) baseCurrent = (baseCurrent * 0.85).roundToInt()

        val current = max(40, min(300, baseCurrent))

        val voltage = when (proc) {
            "MIG" -> when (mat) {
                "aluminum" -> (16 + thicknessMm * 1.5).roundToInt()
                "stainless" -> (17 + thicknessMm * 1.1).roundToInt()
                else -> (16 + thicknessMm * 1.3).roundToInt()
            }
            "TIG" -> (11 + thicknessMm * 0.9).roundToInt()
            else -> (19 + thicknessMm * 1.0).roundToInt() // FCAW
        }.coerceIn(10, 34)

        val wireSpeed = if (proc == "MIG" || proc == "FCAW") {
            val wfs = when (mat) {
                "aluminum" -> (current / 3.5).coerceIn(3, 18)
                else -> (current / 4.5).coerceIn(2, 16)
            }
            "${wfs.roundToInt()} м/мин"
        } else "н/д"

        val gas = when {
            mat == "aluminum" && proc == "MIG" -> "100% Ar (или Ar/He для толстого)"
            mat == "stainless" -> "Ar/CO2 98/2 или Tri-mix (He/Ar/CO2)"
            proc == "FCAW" -> "CO2 или Ar/CO2 75/25"
            else -> "Ar/CO2 82/18 или 75/25"
        }

        val pulse = when {
            mat == "aluminum" || thicknessMm < 2.5 || position != "flat" -> "Рекомендуется pulse-режим для контроля тепловвода, стабильности и снижения брызг."
            else -> "Стандартный режим (short-circuit/spray) обычно достаточен для flat/horizontal."
        }

        val travel = if (thicknessMm < 2) 25 else 35
        val hi = ((voltage * current * 0.06) / (travel * 0.1)).roundToInt() // rough kJ/cm

        val conf = if (thicknessMm in 1.0..12.0 && wireDiameter in 0.6..1.6) "учебный ориентир 70-80%" else "учебный ориентир 55-70% (проверьте на образце)"

        return WeldParams(
            process = process,
            currentA = "$current A (±10-15%)",
            voltageV = "$voltage V",
            wireSpeed = wireSpeed,
            gas = gas,
            notes = "Стартовые параметры для $material $thicknessMm мм, $jointType, позиция $position. Проволока ~$wireDiameter мм. Всегда тестируйте на образце и корректируйте по ванне/звуку дуги.",
            heatInputNote = "Ориентир HI ~$hi кДж/см (учебный). Для тонкого/нержавейки держите низким.",
            travelSpeedNote = "Типично 20-45 см/мин; вертикаль быстрее, flat медленнее.",
            stickOutNote = "10-15 мм для MIG (короче для тонкого).",
            gasFlowNote = "12-20 л/мин (больше для Al или на сквозняке).",
            polarityNote = if (proc == "FCAW") "Обычно DCEN для самозащитной FCAW." else "DCEP для большинства MIG/TIG.",
            depositionRateNote = "Зависит от тока и WFS; pulse снижает для контроля.",
            adjustmentHint = "Пористость → газ↑ / чистота. Подрезы → ток↓ или скорость↑. Брызги → voltage/stick-out. Несплавление → ток↑ или угол.",
            preheatNote = if (thicknessMm > 12 && mat == "steel") "Рассмотрите подогрев 80-150°C для толстой стали." else "Обычно не требуется для тонкого.",
            interpassNote = "Макс. interpass ~150°C для стали, ниже для нержавейки.",
            pulseNote = pulse,
            confidence = conf
        )
    }

    fun diagnose(symptomOrCode: String): DiagnosisResult {
        val s = symptomOrCode.lowercase()
        return when {
            s.contains("310") || s.contains("drives") || s.contains("привод") -> DiagnosisResult(
                severity = "high",
                likelyCauses = listOf("Ошибка приводов", "Перегрузка", "Проблема с кабелями X11", "Мастеринг не выполнен", "Enabling"),
                checks = listOf("Сообщения в Messages", "Drives ON/OFF", "Кабели X11", "Mastering status", "Enabling switch"),
                relatedProcedureIds = listOf("mode-switch", "kcp-overview"),
                recommendedFix = "Сбросить ошибки, проверить enabling и приводы. При необходимости перемастерить оси.",
                confidence = 75
            )
            s.contains("porosity") || s.contains("порист") -> DiagnosisResult(
                severity = "medium",
                likelyCauses = listOf("Недостаток защитного газа", "Влага / загрязнение поверхности", "Неправильный stick-out", "Сквозняк", "Неправильный газ"),
                checks = listOf("Расход газа", "Чистота поверхности", "Сопло и контактный наконечник", "Stick-out", "Тип газа"),
                relatedProcedureIds = emptyList(),
                recommendedFix = "Увеличить расход газа, очистить зону, проверить сопло/проволоку, устранить сквозняк.",
                confidence = 80
            )
            s.contains("undercut") || s.contains("подрез") -> DiagnosisResult(
                severity = "medium",
                likelyCauses = listOf("Слишком высокий ток", "Слишком высокая скорость", "Неправильный угол горелки", "Длинный stick-out"),
                checks = listOf("Ток / напряжение", "Скорость сварки", "Угол и stick-out"),
                relatedProcedureIds = emptyList(),
                recommendedFix = "Снизить ток или скорость, скорректировать угол горелки, укоротить stick-out.",
                confidence = 75
            )
            s.contains("spatter") || s.contains("брызг") -> DiagnosisResult(
                severity = "low",
                likelyCauses = listOf("Неправильные параметры (voltage/current)", "Полярность", "Длинный stick-out", "Загрязнение", "Не pulse"),
                checks = listOf("Параметры", "Полярность", "Stick-out", "Поверхность", "Режим pulse"),
                relatedProcedureIds = emptyList(),
                recommendedFix = "Оптимизировать ток/напряжение, укоротить stick-out, проверить полярность, рассмотреть pulse.",
                confidence = 70
            )
            s.contains("collision") || s.contains("столкнов") -> DiagnosisResult(
                severity = "high",
                likelyCauses = listOf("Коллизия", "Перегрузка по моменту", "Неправильная программа", "Препятствие в зоне"),
                checks = listOf("Сообщения", "Положение робота", "Программа и TCP", "Зона работы"),
                relatedProcedureIds = listOf("kcp-overview"),
                recommendedFix = "Jog в безопасное положение, сбросить ошибку, проверить программу и TCP.",
                confidence = 85
            )
            s.contains("burn") || s.contains("прожог") || s.contains("burn-through") -> DiagnosisResult(
                severity = "medium",
                likelyCauses = listOf("Слишком высокий ток", "Медленная скорость", "Тонкий металл", "Высокий HI"),
                checks = listOf("Ток", "Скорость", "Толщина", "Pulse"),
                relatedProcedureIds = emptyList(),
                recommendedFix = "Снизить ток, увеличить скорость, использовать pulse, короткие швы.",
                confidence = 75
            )
            s.contains("fusion") || s.contains("несплав") || s.contains("lack of fusion") -> DiagnosisResult(
                severity = "medium",
                likelyCauses = listOf("Низкий ток", "Быстрая скорость", "Неправильный угол", "Загрязнение"),
                checks = listOf("Ток/напряжение", "Скорость", "Угол", "Подготовка кромок"),
                relatedProcedureIds = emptyList(),
                recommendedFix = "Увеличить ток или снизить скорость, скорректировать угол, очистить кромки.",
                confidence = 70
            )
            s.contains("mastering") || s.contains("мастер") -> DiagnosisResult(
                severity = "high",
                likelyCauses = listOf("Оси не смастерены", "Сброс mastering", "Ошибка после коллизии"),
                checks = listOf("Статус mastering", "Положение осей", "Процедура mastering"),
                relatedProcedureIds = listOf("kcp-overview"),
                recommendedFix = "Выполнить mastering от A1 к A6. Не запускать программу без mastering.",
                confidence = 80
            )
            s.contains("safety") || s.contains("безопас") -> DiagnosisResult(
                severity = "high",
                likelyCauses = listOf("Safety chain разомкнута", "Ограждения", "E-STOP", "Enabling"),
                checks = listOf("E-STOP", "Ограждения", "Safety signals", "Режим"),
                relatedProcedureIds = listOf("mode-switch"),
                recommendedFix = "Проверить все цепи безопасности, сбросить E-STOP, закрыть ограждения.",
                confidence = 80
            )
            else -> DiagnosisResult(
                severity = "low",
                likelyCauses = listOf("Общая ошибка или симптом"),
                checks = listOf("Проверить окно Messages", "Статус приводов", "Режим", "Кабели"),
                relatedProcedureIds = listOf("kcp-overview"),
                recommendedFix = "Сверьте с руководством KSS 5.5 и сообщениями на пульте. Используйте поиск по процедурам или детальную диагностику.",
                confidence = 55
            )
        }
    }
}
