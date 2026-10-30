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

        if (streak >= 7) return "Отличная серия $streak дней! Практикуйтесь на симуляторе, калькуляторе параметров или сложных квизах."
        if (streak >= 3) return "Серия $streak дней — закрепите знания квизом, диагностикой или расчётом параметров."
        return "Все процедуры пройдены. Используйте калькулятор параметров, диагностику дефектов/ошибок или симулятор пульта для практики."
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
            "Для FCAW самозащитной: DCEN, stick-out длиннее, нет газа — следите за ветром.",
            "Используйте калькулятор параметров перед настройкой реальной сварки — стартовые ориентиры, всегда тестируйте.",
            "Диагностика по симптомам помогает быстро найти likely causes для пористости, подрезов, following error и др.",
            "Неполное проплавление: увеличьте ток, снизьте скорость, проверьте подготовку кромок и угол.",
            "Трещины: контролируйте HI, подогрев, interpass, чистоту и последовательность швов.",
            "Брызги: оптимизируйте voltage, stick-out, pulse, чистоту сопла и полярность.",
            "После коллизии всегда проверяйте mastering и TCP перед продолжением работы.",
            "Undercut часто от слишком высокого тока или угла горелки — снизьте ток, корректируйте угол и скорость.",
            "Нестабильная дуга: проверьте stick-out, чистоту сопла, gas flow, полярность и voltage.",
            "Ошибка 114 / Soft PLC: часто связана с конфигурацией или external signals.",
            "После смены инструмента всегда проверяйте TCP и load data перед работой.",
            "Для нержавейки контролируйте interpass <120°C чтобы избежать сенсибилизации.",
            "Используйте симулятор для отработки enabling switch, modes (T1/AUT) и recovery после ошибок.",
            "Шлаковые включения: всегда полностью удаляйте шлак между проходами и контролируйте угол.",
            "Деформации: балансируйте последовательность швов, используйте прихватки и контролируйте HI.",
            "Crater cracks: используйте crater fill или технику заполнения кратера.",
            "Прилипание проволоки: слегка увеличьте voltage или проверьте stick-out и чистоту.",
            "Для thick sections (>10мм) рассмотрите multi-pass с контролем interpass температуры.",
            "Pulse mode особенно полезен для Al, тонкого металла и вертикальной сварки для снижения HI.",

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

        // Refined empirical: mild steel ~35-40 A/mm, Al ~45-55, SS ~28-32 A/mm for short-circuit/spray transition
        var baseCurrent = when (mat) {
            "aluminum" -> (thicknessMm * 48 + 40).roundToInt()
            "stainless" -> (thicknessMm * 30 + 50).roundToInt()
            else -> (thicknessMm * 35 + 40).roundToInt()
        }
        // Position adjustment (more precise)
        val posFactor = when (position.lowercase()) {
            "vertical", "overhead" -> 0.78
            "horizontal" -> 0.90
            else -> 1.0
        }
        baseCurrent = (baseCurrent * posFactor).roundToInt()
        // Wire diameter influence
        val wireFactor = when {
            wireDiameter > 1.4 -> 1.20
            wireDiameter > 1.2 -> 1.12
            wireDiameter < 0.8 -> 0.75
            wireDiameter < 0.9 -> 0.85
            else -> 1.0
        }
        baseCurrent = (baseCurrent * wireFactor).roundToInt()
        // Joint type adjustment
        val jointFactor = when {
            jointType.lowercase().contains("fillet") || jointType.lowercase().contains("угловой") -> 0.90
            jointType.lowercase().contains("lap") || jointType.lowercase().contains("нахлест") -> 0.88
            jointType.lowercase().contains("tee") -> 0.93
            else -> 1.0
        }
        baseCurrent = (baseCurrent * jointFactor).roundToInt()

        val current = max(40, min(400, baseCurrent))

        val voltage = when (proc) {
            "MIG" -> when (mat) {
                "aluminum" -> (14 + thicknessMm * 1.5).roundToInt()
                "stainless" -> (15 + thicknessMm * 0.9).roundToInt()
                else -> (14 + thicknessMm * 1.1).roundToInt()
            }
            "TIG" -> (9 + thicknessMm * 0.7).roundToInt()
            else -> (17 + thicknessMm * 0.85).roundToInt() // FCAW
        }.coerceIn(10, 38)

        val wireSpeed = if (proc == "MIG" || proc == "FCAW") {
            val wfsBase = when (mat) {
                "aluminum" -> current / 3.0
                else -> current / 4.0
            }
            val wfs = wfsBase.coerceIn(2.0, 22.0)
            "${wfs.roundToInt()} м/мин"
        } else "н/д (ручная подача)"

        val gas = when {
            mat == "aluminum" && proc == "MIG" -> "100% Ar (Ar/He для >6мм или высокой скорости)"
            mat == "stainless" -> "Ar/CO2 98/2, Ar/O2 98/2 или Tri-mix (He/Ar/CO2)"
            proc == "FCAW" -> "CO2 100% или Ar/CO2 75/25 (для самозащитной газ не нужен)"
            else -> "Ar/CO2 82/18 или 75/25 (оптимум для стали MIG)"
        }

        val pulse = when {
            mat == "aluminum" || thicknessMm < 2.0 || position.lowercase() in listOf("vertical", "overhead") -> "Настоятельно рекомендуется pulse-режим для контроля HI, стабильности дуги и снижения брызг."
            thicknessMm < 3.0 -> "Pulse желателен для лучшего контроля на тонком металле."
            else -> "Стандартный режим (short-circuit для тонкого, spray для толстого) обычно достаточен."
        }

        val travel = when {
            thicknessMm < 1.5 -> 40
            thicknessMm < 3 -> 35
            thicknessMm > 10 -> 20
            else -> 28
        }
        // Better HI approx: (V * A * 0.06) / (travel_cm/min) in kJ/cm, adjusted for efficiency ~0.8
        val hi = ((voltage * current * 0.048) / travel).roundToInt()

        val conf = when {
            thicknessMm in 1.5..10.0 && wireDiameter in 0.8..1.2 && position == "flat" -> "учебный ориентир 80-90%"
            thicknessMm in 1.0..12.0 -> "учебный ориентир 70-85%"
            else -> "учебный ориентир 55-75% (обязательно проверьте на образце)"
        }

        return WeldParams(
            process = process,
            currentA = "$current A (±10-15%)",
            voltageV = "$voltage V",
            wireSpeed = wireSpeed,
            gas = gas,
            notes = "Стартовые параметры для $material $thicknessMm мм, соединение $jointType, позиция $position. Проволока ~$wireDiameter мм. Всегда тестируйте на образце, корректируйте по звуку дуги, форме ванны и качеству шва. Это учебный ориентир, не заменяет WPS.",
            heatInputNote = "Ориентир HI ~$hi кДж/см (учебный). Для тонкого/нержавейки держите низким (<1.0-1.5 кДж/см). Контролируйте interpass.",
            travelSpeedNote = "Типично $travel см/мин; вертикаль/overhead быстрее для контроля ванны, flat медленнее для проплавления.",
            stickOutNote = "10-15 мм для MIG (8-12 для тонкого, 15-20 для spray/толстого).",
            gasFlowNote = "12-20 л/мин (15-25 для Al или на сквозняке). Проверяйте расход и чистоту сопла.",
            polarityNote = if (proc == "FCAW") "Обычно DCEN для самозащитной FCAW; DCEP для газозащитной." else "DCEP для большинства MIG; TIG обычно DCEN (для Al AC).",
            depositionRateNote = "Зависит от тока и WFS; pulse снижает deposition для лучшего контроля ванны.",
            adjustmentHint = "Пористость → газ↑ / чистота / stick-out. Подрезы → ток↓ или скорость↑. Брызги → voltage/stick-out/pulse. Несплавление → ток↑ или угол/скорость. Прожог → ток↓ / pulse / скорость↑.",
            preheatNote = if (thicknessMm > 12 && mat == "steel") "Рассмотрите подогрев 80-150°C для толстой стали (зависит от марки и кода)." else if (thicknessMm > 6 && mat == "stainless") "Минимальный подогрев или контроль для нержавейки." else "Обычно не требуется для тонкого.",
            interpassNote = "Макс. interpass ~150°C для стали, 100-120°C для нержавейки (избегайте сенсибилизации).",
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
                recommendedFix = "Скорректировать voltage/stick-out, включить pulse, очистить сопло, проверить полярность.",
                confidence = 80
            )
            s.contains("cold") || s.contains("несплав") || s.contains("incomplete fusion") || s.contains("непровар") -> DiagnosisResult(
                severity = "medium",
                likelyCauses = listOf("Недостаточный ток", "Слишком высокая скорость", "Плохая подготовка кромок", "Неправильный угол"),
                checks = listOf("Ток", "Скорость", "Подготовка", "Угол горелки"),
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
            s.contains("battery") || s.contains("батаре") || s.contains("mastering loss") || (s.contains("потер") && s.contains("master")) -> DiagnosisResult(
                severity = "high",
                likelyCauses = listOf("Села батарея RDC/KPC или supercap", "Потеря mastering после power-off", "Проблема с encoder"),
                checks = listOf("Status mastering", "Батарея / питание", "Сообщения после включения", "Mastering procedure"),
                relatedProcedureIds = listOf("kcp-overview"),
                recommendedFix = "Проверить и при необходимости заменить батарею, выполнить полный mastering от A1 до A6.",
                confidence = 85
            )
            s.contains("tcp") || s.contains("tool center") -> DiagnosisResult(
                severity = "medium",
                likelyCauses = listOf("TCP error", "Неправильный $TOOL_DATA", "Mastering A4/A6", "MADA не соответствует"),
                checks = listOf("TCP measurement error", "Mastering", "MADA / $robcor.dat", "$TOOL_DATA Z"),
                relatedProcedureIds = listOf("kcp-overview"),
                recommendedFix = "Проверить и перекалибровать TCP (4-point), проверить mastering A4/A6 и MADA.",
                confidence = 82
            )
            s.contains("crack") || s.contains("трещин") -> DiagnosisResult(
                severity = "high",
                likelyCauses = listOf("Высокий HI", "Неправильный подогрев/interpass", "Загрязнение", "Плохая последовательность"),
                checks = listOf("HI", "Preheat/interpass", "Чистота", "Последовательность швов"),
                relatedProcedureIds = emptyList(),
                recommendedFix = "Контролировать HI, подогрев и interpass, улучшить чистоту и последовательность.",
                confidence = 75
            )
            s.contains("incomplete") && s.contains("penetr") || s.contains("неполное проплав") -> DiagnosisResult(
                severity = "medium",
                likelyCauses = listOf("Недостаточный ток", "Слишком высокая скорость", "Плохая подготовка", "Неправильный угол"),
                checks = listOf("Ток", "Скорость", "Подготовка кромок", "Угол"),
                relatedProcedureIds = emptyList(),
                recommendedFix = "Увеличить ток, снизить скорость, улучшить подготовку кромок и угол.",
                confidence = 80
            )
            s.contains("arc") && (s.contains("unstable") || s.contains("нестабил") || s.contains("erratic")) -> DiagnosisResult(
                severity = "medium",
                likelyCauses = listOf("Неправильный stick-out", "Загрязнённое сопло", "Недостаточный gas flow", "Неправильная полярность", "Voltage слишком высокий/низкий"),
                checks = listOf("Stick-out 10-15мм", "Чистота сопла", "Gas flow", "Полярность", "Параметры"),
                relatedProcedureIds = emptyList(),
                recommendedFix = "Очистить сопло, проверить gas, оптимизировать stick-out и voltage, включить pulse при необходимости.",
                confidence = 80
            )
            s.contains("114") || s.contains("soft plc") || s.contains("softplc") -> DiagnosisResult(
                severity = "medium",
                likelyCauses = listOf("Проблема Soft PLC / external signals", "Конфигурация I/O", "PLC communication"),
                checks = listOf("Сообщения", "I/O status", "External axes", "Safety"),
                relatedProcedureIds = emptyList(),
                recommendedFix = "Проверить конфигурацию Soft PLC, external signals и документацию по I/O.",
                confidence = 70
            )
            s.contains("slag") || s.contains("шлак") || s.contains("inclusion") -> DiagnosisResult(
                severity = "medium",
                likelyCauses = listOf("Недостаточная очистка между проходами", "Неправильный угол", "Слишком высокая скорость", "Загрязнение"),
                checks = listOf("Очистка шлака", "Угол горелки", "Скорость", "Подготовка"),
                relatedProcedureIds = emptyList(),
                recommendedFix = "Тщательно удалять шлак, корректировать угол и скорость, улучшать подготовку кромок.",
                confidence = 78
            )
            s.contains("distortion") || s.contains("деформац") || s.contains("warping") -> DiagnosisResult(
                severity = "medium",
                likelyCauses = listOf("Высокий тепловой ввод", "Неправильная последовательность", "Отсутствие прихваток", "Тонкий металл"),
                checks = listOf("HI", "Последовательность швов", "Прихватки", "Зажимы"),
                relatedProcedureIds = emptyList(),
                recommendedFix = "Снизить HI, использовать balanced sequence, больше прихваток, зажимы, backstep.",
                confidence = 75
            )
            s.contains("crater") || s.contains("кратер") -> DiagnosisResult(
                severity = "low",
                likelyCauses = listOf("Резкое окончание дуги", "Недостаточный crater fill"),
                checks = listOf("Техника окончания", "Crater fill функция"),
                relatedProcedureIds = emptyList(),
                recommendedFix = "Использовать crater fill или медленное окончание с заполнением.",
                confidence = 80
            )
            s.contains("stick") || s.contains("прилип") || s.contains("wire stick") -> DiagnosisResult(
                severity = "low",
                likelyCauses = listOf("Слишком низкий voltage", "Короткий stick-out", "Загрязнение"),
                checks = listOf("Voltage", "Stick-out", "Сопло"),
                relatedProcedureIds = emptyList(),
                recommendedFix = "Повысить voltage немного, проверить stick-out, очистить.",
                confidence = 77
            )
            else -> DiagnosisResult(
                severity = "low",
                likelyCauses = listOf("Общая ошибка или симптом"),
                checks = listOf("Проверить окно Messages", "Статус приводов", "Режим", "Кабели", "Mastering"),
                relatedProcedureIds = listOf("kcp-overview"),
                recommendedFix = "Сверьте с руководством KSS 5.5 и сообщениями на пульте. Используйте поиск по процедурам или детальную диагностику. Попробуйте более конкретный симптом (пористость, undercut, following, TCP, battery, arc).",
                confidence = 55
            )
        }
    }

    /**
     * Умная рекомендация по корректировке параметров на основе симптома.
     * Учебный ориентир.
     */
    fun suggestAdjustment(base: WeldParams, symptom: String): String {
        val s = symptom.lowercase()
        return when {
            s.contains("porosity") || s.contains("порист") -> "Увеличьте gas flow на 20-30%, проверьте stick-out (укоротите до 10-12мм), убедитесь в чистоте и отсутствии сквозняка."
            s.contains("undercut") || s.contains("подрез") -> "Снизьте ток на 10-15% или увеличьте travel speed. Скорректируйте угол горелки ближе к 45-60°."
            s.contains("spatter") || s.contains("брызг") -> "Оптимизируйте voltage (±1-2V), укоротите stick-out, включите pulse. Проверьте полярность и чистоту сопла."
            s.contains("cold") || s.contains("несплав") -> "Увеличьте ток на 10-15% или снизьте скорость. Улучшите подготовку кромок и угол."
            s.contains("burn") || s.contains("прожог") -> "Снизьте ток на 15-20%, используйте pulse, увеличьте скорость, короткие швы с охлаждением."
            s.contains("slag") -> "Полностью удаляйте шлак, снизьте скорость немного, улучшите угол."
            else -> "Используйте диагностику для детального анализа. Всегда тестируйте корректировки на образце."
        } + "\nБазовые: ${base.currentA}, ${base.voltageV}. Confidence базы: ${base.confidence}."
    }

}
