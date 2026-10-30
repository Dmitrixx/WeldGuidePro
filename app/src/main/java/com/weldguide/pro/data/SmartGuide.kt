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
            "Мастеринг: идите от A1 к A6; сброс A4 сбрасывает A5/A6. Проверяйте статус после коллизии или power-off.",
            "TCP калибровка критична для точности шва. Используйте 4-point или XYZ-4point. Проверяйте measurement error.",
            "При сварке MIG: stick-out 10-15 мм обычно оптимален для стабильности дуги.",
            "Пористость часто от недостатка газа, влаги, загрязнения или сквозняка.",
            "Для алюминия MIG часто предпочтителен pulse-режим + 100% Ar.",
            "Тепловой ввод (HI) ≈ (U × I × 60) / (v × 1000) кДж/см — контролируйте для тонкого металла и нержавейки.",
            "При вертикальной сварке снижайте ток на 10-15% и увеличивайте travel speed.",
            "Перед запуском в AUT EXT проверьте сигналы PLC и safety chain (X11).",
            "Ошибка 310 (drives disabled extern) почти всегда X11 safety connector или jumpers.",
            "Для тонкого металла (<2 мм) используйте pulse и короткие швы для контроля HI.",
            "Потеря mastering после power-off часто из-за севшей батареи RDC/KPC (KRC2) или supercap.",
            "При TCP error >5мм проверьте MADA/$robcor.dat соответствие роботу, mastering A4/A6 и $TOOL_DATA Z.",
            "Cold joint / несплавление: увеличьте ток или уменьшите скорость, улучшите подготовку кромок.",
            "Burn-through на тонком: снизьте ток, используйте pulse, короткие швы с охлаждением.",
            "Following error: проверьте load data, mastering, скорость, препятствия в траектории.",
            "Ошибка 1445/2000+: часто связана с mastering, батареей или MADA. Проверьте status mastering.",
            "Для FCAW самозащитной: DCEN, stick-out длиннее, нет газа — следите за ветром."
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

        // Empirical starting points (improved: closer to common MIG charts ~30-40 A/mm for steel)
        var baseCurrent = when (mat) {
            "aluminum" -> (thicknessMm * 50 + 40).roundToInt()
            "stainless" -> (thicknessMm * 30 + 50).roundToInt()
            else -> (thicknessMm * 35 + 40).roundToInt() // mild steel typical ~30-40 A/mm
        }
        // Position adjustment
        val posFactor = when (position.lowercase()) {
            "vertical", "overhead" -> 0.82
            "horizontal" -> 0.92
            else -> 1.0
        }
        baseCurrent = (baseCurrent * posFactor).roundToInt()
        // Wire diameter influence
        if (wireDiameter > 1.2) baseCurrent = (baseCurrent * 1.15).roundToInt()
        if (wireDiameter < 0.8) baseCurrent = (baseCurrent * 0.80).roundToInt()
        // Joint type slight adjustment
        if (jointType.lowercase().contains("fillet") || jointType.lowercase().contains("угловой")) {
            baseCurrent = (baseCurrent * 0.95).roundToInt()
        }

        val current = max(40, min(350, baseCurrent))

        val voltage = when (proc) {
            "MIG" -> when (mat) {
                "aluminum" -> (15 + thicknessMm * 1.6).roundToInt()
                "stainless" -> (16 + thicknessMm * 1.0).roundToInt()
                else -> (15 + thicknessMm * 1.2).roundToInt()
            }
            "TIG" -> (10 + thicknessMm * 0.8).roundToInt()
            else -> (18 + thicknessMm * 0.9).roundToInt() // FCAW
        }.coerceIn(10, 36)

        val wireSpeed = if (proc == "MIG" || proc == "FCAW") {
            val wfs = when (mat) {
                "aluminum" -> (current / 3.2).coerceIn(3, 20)
                else -> (current / 4.2).coerceIn(2, 18)
            }
            "${wfs.roundToInt()} м/мин"
        } else "н/д"

        val gas = when {
            mat == "aluminum" && proc == "MIG" -> "100% Ar (или Ar/He для толстого >6мм)"
            mat == "stainless" -> "Ar/CO2 98/2 или Tri-mix (He/Ar/CO2)"
            proc == "FCAW" -> "CO2 или Ar/CO2 75/25"
            else -> "Ar/CO2 82/18 или 75/25 (для стали)"
        }

        val pulse = when {
            mat == "aluminum" || thicknessMm < 2.5 || position != "flat" -> "Рекомендуется pulse-режим для контроля тепловвода, стабильности и снижения брызг."
            else -> "Стандартный режим (short-circuit/spray) обычно достаточен для flat/horizontal."
        }

        val travel = if (thicknessMm < 2) 30 else if (thicknessMm > 8) 25 else 35
        val hi = ((voltage * current * 0.06) / (travel * 0.1)).roundToInt() // rough kJ/cm

        val conf = if (thicknessMm in 1.0..12.0 && wireDiameter in 0.6..1.6) "учебный ориентир 75-85%" else "учебный ориентир 60-75% (проверьте на образце)"

        return WeldParams(
            process = process,
            currentA = "$current A (±10-15%)",
            voltageV = "$voltage V",
            wireSpeed = wireSpeed,
            gas = gas,
            notes = "Стартовые параметры для $material $thicknessMm мм, $jointType, позиция $position. Проволока ~$wireDiameter мм. Всегда тестируйте на образце и корректируйте по ванне/звуку дуги.",
            heatInputNote = "Ориентир HI ~$hi кДж/см (учебный). Для тонкого/нержавейки держите низким (<1.0-1.5).",
            travelSpeedNote = "Типично 20-50 см/мин; вертикаль быстрее, flat медленнее.",
            stickOutNote = "10-15 мм для MIG (короче для тонкого, длиннее для spray).",
            gasFlowNote = "12-20 л/мин (больше для Al или на сквозняке).",
            polarityNote = if (proc == "FCAW") "Обычно DCEN для самозащитной FCAW." else "DCEP для большинства MIG/TIG.",
            depositionRateNote = "Зависит от тока и WFS; pulse снижает для контроля.",
            adjustmentHint = "Пористость → газ↑ / чистота. Подрезы → ток↓ или скорость↑. Брызги → voltage/stick-out. Несплавление → ток↑ или угол.",
            preheatNote = if (thicknessMm > 12 && mat == "steel") "Рассмотрите подогрев 80-150°C для толстой стали." else "Обычно не требуется для тонкого.",
            interpassNote = "Макс. interpass ~150°C для стали, ниже для нержавейки (чтобы избежать сенсибилизации).",
            pulseNote = pulse,
            confidence = conf
        )
    }

    fun diagnose(symptomOrCode: String): DiagnosisResult {
        val s = symptomOrCode.lowercase()
        return when {
            s.contains("310") || s.contains("drives") || s.contains("привод") || s.contains("extern") -> DiagnosisResult(
                severity = "high",
                likelyCauses = listOf("Ошибка приводов / X11 safety", "Safety chain разомкнута", "Проблема с кабелями X11", "Мастеринг не выполнен", "Enabling", "Jumpers на X11"),
                checks = listOf("Сообщения в Messages", "Drives ON/OFF", "Кабели и jumpers X11 (pins 41-42 etc.)", "Mastering status", "Enabling switch", "Ограждения"),
                relatedProcedureIds = listOf("mode-switch", "kcp-overview"),
                recommendedFix = "Сбросить ошибки, проверить enabling, приводы и X11 safety connector. При необходимости перемастерить оси.",
                confidence = 88
            )
            s.contains("porosity") || s.contains("порист") -> DiagnosisResult(
                severity = "medium",
                likelyCauses = listOf("Недостаток защитного газа", "Влага / загрязнение поверхности", "Неправильный stick-out", "Сквозняк", "Неправильный газ", "Загрязнённая проволока"),
                checks = listOf("Расход газа", "Чистота поверхности", "Сопло и контактный наконечник", "Stick-out", "Тип газа", "Проволока"),
                relatedProcedureIds = emptyList(),
                recommendedFix = "Увеличить расход газа, очистить зону, проверить сопло/проволоку, устранить сквозняк.",
                confidence = 88
            )
            s.contains("undercut") || s.contains("подрез") -> DiagnosisResult(
                severity = "medium",
                likelyCauses = listOf("Слишком высокий ток", "Слишком высокая скорость", "Неправильный угол горелки", "Длинный stick-out"),
                checks = listOf("Ток / напряжение", "Скорость сварки", "Угол и stick-out"),
                relatedProcedureIds = emptyList(),
                recommendedFix = "Снизить ток или скорость, скорректировать угол горелки, укоротить stick-out.",
                confidence = 82
            )
            s.contains("spatter") || s.contains("брызг") -> DiagnosisResult(
                severity = "low",
                likelyCauses = listOf("Неправильные параметры (voltage/current)", "Полярность", "Длинный stick-out", "Загрязнение", "Не pulse"),
                checks = listOf("Параметры", "Полярность", "Stick-out", "Сопло", "Pulse"),
                relatedProcedureIds = emptyList(),
                recommendedFix = "Скорректировать voltage/stick-out, включить pulse, очистить.",
                confidence = 80
            )
            s.contains("battery") || s.contains("батаре") || s.contains("mastering loss") || s.contains("потеря мастер") -> DiagnosisResult(
                severity = "high",
                likelyCauses = listOf("Оси не смастерены", "Сброс mastering после power-off/коллизии", "Села батарея RDC/KPC (KRC2) или supercap", "Ошибка после коллизии"),
                checks = listOf("Статус mastering всех осей", "Положение осей", "Батарея/supercap", "Процедура mastering (EMT или dial)"),
                relatedProcedureIds = listOf("kcp-overview"),
                recommendedFix = "Проверить/заменить батарею, выполнить mastering от A1 к A6. Не запускать программу без mastering.",
                confidence = 88
            )
            s.contains("safety") || s.contains("безопас") || s.contains("estop") || s.contains("e-stop") -> DiagnosisResult(
                severity = "high",
                likelyCauses = listOf("Safety chain разомкнута", "Ограждения открыты", "E-STOP нажат", "Enabling", "X11"),
                checks = listOf("E-STOP", "Ограждения", "Safety signals", "Режим", "X11"),
                relatedProcedureIds = listOf("mode-switch"),
                recommendedFix = "Проверить все цепи безопасности, сбросить E-STOP, закрыть ограждения, проверить X11.",
                confidence = 88
            )
            s.contains("tcp") || s.contains("measurement error") || s.contains("tool") -> DiagnosisResult(
                severity = "medium",
                likelyCauses = listOf("Ошибка калибровки TCP", "Measurement error too big", "Неправильный $TOOL_DATA (особенно Z)", "Mastering A4/A6", "MADA не соответствует роботу"),
                checks = listOf("TCP calibration (4-point)", "Measurement error", "$TOOL_DATA", "Mastering status", "MADA/$robcor.dat"),
                relatedProcedureIds = emptyList(),
                recommendedFix = "Повторить TCP калибровку, проверить measurement error, скорректировать Z в $TOOL_DATA, перемастерить при необходимости.",
                confidence = 82
            )
            s.contains("cold") || s.contains("несплав") || s.contains("lack of fusion") || s.contains("непровар") -> DiagnosisResult(
                severity = "medium",
                likelyCauses = listOf("Недостаточный ток", "Слишком высокая скорость", "Плохая подготовка кромок", "Неправильный угол", "Загрязнение"),
                checks = listOf("Ток и скорость", "Подготовка шва", "Угол горелки", "Чистота"),
                relatedProcedureIds = emptyList(),
                recommendedFix = "Увеличить ток или снизить скорость, улучшить подготовку, скорректировать угол.",
                confidence = 80
            )
            s.contains("burn") || s.contains("прожог") || s.contains("burn-through") -> DiagnosisResult(
                severity = "medium",
                likelyCauses = listOf("Слишком высокий ток", "Слишком медленная скорость", "Тонкий металл", "Длинный stick-out"),
                checks = listOf("Ток", "Скорость", "Толщина", "Pulse режим"),
                relatedProcedureIds = emptyList(),
                recommendedFix = "Снизить ток, увеличить скорость, использовать pulse, короткие швы.",
                confidence = 80
            )
            s.contains("following") || s.contains("фолловин") || s.contains("1445") || s.contains("2000") -> DiagnosisResult(
                severity = "high",
                likelyCauses = listOf("Following error", "Превышение нагрузки", "Проблема mastering", "Неправильный load data", "Препятствие"),
                checks = listOf("Сообщения", "Mastering", "Load data / MADA", "Траектория", "Скорость"),
                relatedProcedureIds = listOf("kcp-overview"),
                recommendedFix = "Проверить mastering, load data, снизить скорость, убедиться в свободной траектории.",
                confidence = 78
            )
            s.contains("collision") || s.contains("коллиз") || s.contains("столкнов") -> DiagnosisResult(
                severity = "high",
                likelyCauses = listOf("Столкновение", "Препятствие", "Неправильная программа", "Mastering сбит"),
                checks = listOf("Положение робота", "Программа", "Mastering", "Зона"),
                relatedProcedureIds = emptyList(),
                recommendedFix = "Остановить, проверить зону, перемастерить при необходимости, скорректировать программу.",
                confidence = 88
            )
            else -> DiagnosisResult(
                severity = "low",
                likelyCauses = listOf("Общая ошибка или симптом"),
                checks = listOf("Проверить окно Messages", "Статус приводов", "Режим", "Кабели", "Mastering"),
                relatedProcedureIds = listOf("kcp-overview"),
                recommendedFix = "Сверьте с руководством KSS 5.5 и сообщениями на пульте. Используйте поиск по процедурам или детальную диагностику.",
                confidence = 55
            )
        }
    }
}
