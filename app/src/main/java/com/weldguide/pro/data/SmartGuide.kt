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

        val recentPoor = quizHistory.takeLast(3).any { (score, total) ->
            total > 0 && score * 100 / total < 70
        }

        val due = allProcedures.filter { proc ->
            val last = lastReviewed[proc.id] ?: 0L
            val ease = easeFactors[proc.id] ?: 2.5
            val interval = max(1, (ease * 2.4).toInt())
            (today - last) >= interval && proc.id !in completedIds
        }.sortedBy { lastReviewed[it.id] ?: 0L }

        if (due.isNotEmpty()) {
            val next = due.first()
            return "Пора повторить: ${next.title} (интервал SM-2+)"
        }

        if (weakCategories.isNotEmpty() || recentPoor) {
            val weakProc = allProcedures
                .filter { (it.category in weakCategories || recentPoor) && it.id !in completedIds }
                .minByOrNull { lastReviewed[it.id] ?: 0L }
            if (weakProc != null) {
                return "Приоритет слабой темы: ${weakProc.title} (${weakProc.category})"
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
                "Начать: ${next.title}"
            }
        }

        if (streak >= 5) return "Отличная серия $streak дней! Практикуйтесь на симуляторе пульта или квизе."
        if (streak >= 3) return "Серия $streak дней — закрепите квизом."
        return "Все процедуры пройдены. Используйте калькулятор параметров или диагностику."
    }

    fun dailyTip(streak: Int, weakCategories: Set<String>): String {
        val tips = listOf(
            "Перед AUT всегда проверяйте программу в T1 и зону безопасности.",
            "Enabling switch: три положения — отпущено / центр / паника. В AUT не используется.",
            "Мастеринг: идите от A1 к A6; сброс A4 сбрасывает A5/A6.",
            "TCP калибровка критична для точности шва. Используйте 4-point или XYZ.",
            "При сварке MIG: stick-out 10-15 мм обычно оптимален для стабильности дуги.",
            "Пористость часто от недостатка газа, влаги или загрязнения поверхности.",
            "Для алюминия MIG часто предпочтителен pulse-режим.",
            "Тепловой ввод (HI) = (U × I × 60) / (v × 1000) кДж/см — контролируйте для тонкого металла."
        )
        val weakTip = if (weakCategories.isNotEmpty()) "Обратите внимание на слабые категории: ${weakCategories.joinToString()}" else ""
        return (tips.random() + if (weakTip.isNotEmpty()) " $weakTip" else "").trim()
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
            if (proc.title.lowercase().contains(q)) score += 10
            if (proc.subtitle.lowercase().contains(q)) score += 5
            score
        }
    }

    fun related(procedureId: String): List<String> {
        val proc = allProcedures.find { it.id == procedureId } ?: return emptyList()
        return allProcedures.filter { it.category == proc.category && it.id != procedureId }
            .take(4)
            .map { it.id }
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weakCategories: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = min(10, max(5, completedIds.size / 2))
        val boost = if (weakCategories.isNotEmpty() || (lastTotal > 0 && lastScore * 100 / lastTotal < 70)) 3 else 0
        return min(15, base + boost)
    }

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        val relevant = allProcedures.filter { it.id in completedIds || it.category in weakCategories }
        val questions = mutableListOf<QuizQuestion>()
        relevant.shuffled().forEach { proc ->
            proc.steps.forEach { step ->
                if (step.checks.isNotEmpty() && questions.size < count) {
                    val check = step.checks.random()
                    val options = (step.checks + listOf("Неизвестно", "Другое")).shuffled().take(4)
                    val correct = options.indexOf(check).coerceAtLeast(0)
                    questions.add(
                        QuizQuestion(
                            question = "В процедуре «${proc.title}»: что важно проверить? (${step.title})",
                            options = options,
                            correctIndex = correct,
                            procedureId = proc.id,
                            explanation = step.text.take(120) + "..."
                        )
                    )
                }
                if (step.legend.isNotEmpty() && questions.size < count) {
                    val item = step.legend.random()
                    val options = (step.legend.map { it.title } + listOf("Другое")).shuffled().take(4)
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
        return "Учебный сертификат: пройдено ${completedIds.size} процедур. Квиз: $score/$total ($pct%). Серия: $streak дней. Не является официальной квалификацией KUKA."
    }

    fun recommendWeldParams(
        material: String, // steel, stainless, aluminum
        process: String, // MIG, TIG, FCAW
        thicknessMm: Double,
        wireDiameter: Double = 1.0,
        position: String = "flat",
        jointType: String = "butt"
    ): WeldParams {
        val baseCurrent = when (material.lowercase()) {
            "aluminum" -> (thicknessMm * 40 + 60).roundToInt()
            "stainless" -> (thicknessMm * 35 + 50).roundToInt()
            else -> (thicknessMm * 30 + 40).roundToInt() // steel
        }
        val current = max(40, min(250, baseCurrent))
        val voltage = when (process.uppercase()) {
            "MIG" -> (18 + thicknessMm * 1.2).roundToInt()
            "TIG" -> (12 + thicknessMm * 0.8).roundToInt()
            else -> (20 + thicknessMm * 1.0).roundToInt()
        }.coerceIn(10, 32)
        val wireSpeed = if (process.uppercase() == "MIG" || process.uppercase() == "FCAW") "${(current / 4).coerceIn(2, 15)} м/мин" else "н/д"
        val gas = when {
            material.lowercase() == "aluminum" && process.uppercase() == "MIG" -> "Ar или Ar/He"
            material.lowercase() == "stainless" -> "Ar/CO2 98/2 или Ar"
            process.uppercase() == "FCAW" -> "CO2 или Ar/CO2"
            else -> "Ar/CO2 82/18"
        }
        val pulse = if (material.lowercase() == "aluminum" || thicknessMm < 2.0 || position != "flat") "Рекомендуется pulse-режим для контроля тепловвода и стабильности." else "Стандартный режим обычно достаточен."
        val hi = (voltage * current * 0.06 / (thicknessMm * 2 + 5)).roundToInt() // rough
        return WeldParams(
            process = process,
            currentA = "$current A (±15%)",
            voltageV = "$voltage V",
            wireSpeed = wireSpeed,
            gas = gas,
            notes = "Стартовые параметры для $material $thicknessMm мм, $jointType, позиция $position. Проволока ~$wireDiameter мм. Всегда тестируйте на образце.",
            heatInputNote = "Ориентир HI ~$hi кДж/см (учебный). Контролируйте для тонкого металла.",
            travelSpeedNote = "Скорость 20-40 см/мин типично; корректируйте по ванне.",
            stickOutNote = "10-15 мм для MIG.",
            gasFlowNote = "12-18 л/мин.",
            polarityNote = if (process.uppercase() == "FCAW") "Обычно DCEN для самозащитной." else "DCEP для большинства MIG.",
            depositionRateNote = "Зависит от тока и скорости проволоки.",
            adjustmentHint = "Если пористость — больше газ / чище поверхность. Подрезы — меньше ток или быстрее.",
            preheatNote = if (thicknessMm > 10 && material.lowercase() == "steel") "Рассмотрите подогрев 50-100°C." else "Обычно не требуется.",
            interpassNote = "Макс. interpass ~150-200°C для стали.",
            pulseNote = pulse,
            confidence = "учебный ориентир 60-75% (не заменяет WPS)"
        )
    }

    fun diagnose(symptomOrCode: String): DiagnosisResult {
        val s = symptomOrCode.lowercase()
        return when {
            s.contains("310") || s.contains("drives") || s.contains("привод") -> DiagnosisResult(
                severity = "high",
                likelyCauses = listOf("Ошибка приводов", "Перегрузка", "Проблема с кабелями X11", "Мастеринг"),
                checks = listOf("Проверить сообщения в окне Messages", "Drives ON/OFF", "Кабели", "Mastering status"),
                relatedProcedureIds = listOf("mode-switch", "kcp-overview"),
                recommendedFix = "Сбросить ошибки, проверить enabling и приводы. При необходимости перемастерить.",
                confidence = 70
            )
            s.contains("porosity") || s.contains("порист") -> DiagnosisResult(
                severity = "medium",
                likelyCauses = listOf("Недостаток защитного газа", "Влага / загрязнение", "Неправильный stick-out", "Сквозняк"),
                checks = listOf("Расход газа", "Чистота поверхности", "Сопло", "Stick-out"),
                relatedProcedureIds = emptyList(),
                recommendedFix = "Увеличить расход газа, очистить зону, проверить сопло и проволоку.",
                confidence = 75
            )
            s.contains("undercut") || s.contains("подрез") -> DiagnosisResult(
                severity = "medium",
                likelyCauses = listOf("Слишком высокий ток", "Слишком высокая скорость", "Неправильный угол горелки"),
                checks = listOf("Ток / напряжение", "Скорость сварки", "Угол"),
                relatedProcedureIds = emptyList(),
                recommendedFix = "Снизить ток или скорость, скорректировать угол.",
                confidence = 70
            )
            s.contains("spatter") || s.contains("брызг") -> DiagnosisResult(
                severity = "low",
                likelyCauses = listOf("Неправильные параметры", "Полярность", "Длинный stick-out", "Загрязнение"),
                checks = listOf("Параметры", "Полярность", "Stick-out", "Поверхность"),
                relatedProcedureIds = emptyList(),
                recommendedFix = "Оптимизировать ток/напряжение, укоротить stick-out, проверить полярность.",
                confidence = 65
            )
            s.contains("collision") || s.contains("столкнов") -> DiagnosisResult(
                severity = "high",
                likelyCauses = listOf("Коллизия", "Перегрузка по моменту", "Неправильная программа"),
                checks = listOf("Сообщения", "Положение робота", "Программа"),
                relatedProcedureIds = listOf("kcp-overview"),
                recommendedFix = "Jog в безопасное положение, сбросить ошибку, проверить программу.",
                confidence = 80
            )
            else -> DiagnosisResult(
                severity = "low",
                likelyCauses = listOf("Общая ошибка или симптом"),
                checks = listOf("Проверить окно Messages", "Статус приводов", "Режим"),
                relatedProcedureIds = listOf("kcp-overview"),
                recommendedFix = "Сверьте с руководством KSS 5.5 и сообщениями на пульте. Используйте поиск по процедурам.",
                confidence = 50
            )
        }
    }
}
