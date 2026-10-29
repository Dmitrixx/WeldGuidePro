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
        val adjustmentHint: String = "",
        val preheatNote: String = "",
        val interpassNote: String = ""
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

    // --- SM-2-like spaced repetition (improved ease + interval scaling) ---
    fun updateSm2(ease: Double, quality: Int): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        // Classic SM-2 ease update with slight damping for stability
        val newEase = max(1.3, ease + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)))
        val intervalDays = when {
            q < 3 -> 1
            q == 3 -> max(1, (newEase * 1.8).toInt())
            q == 4 -> max(2, (newEase * 2.6).toInt())
            else -> max(3, (newEase * 3.4).toInt()) // quality 5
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

        // Prefer truly due reviews first (SM-2 interval)
        val due = allProcedures.filter { proc ->
            val last = lastReviewed[proc.id] ?: 0L
            val ease = easeFactors[proc.id] ?: 2.5
            val interval = max(1, (ease * 2.4).toInt())
            (today - last) >= interval && proc.id !in completedIds
        }.sortedBy { lastReviewed[it.id] ?: 0L }

        if (due.isNotEmpty()) {
            val next = due.first()
            return "Пора повторить: ${next.title} (due review, SM-2+)"
        }

        // Weak categories take priority
        if (weakCategories.isNotEmpty()) {
            val weakProc = allProcedures
                .filter { it.category in weakCategories && it.id !in completedIds }
                .minByOrNull { lastReviewed[it.id] ?: 0L }
            if (weakProc != null) {
                return "Слабая тема: ${weakProc.title} (${weakProc.category}) — приоритет"
            }
        }

        // Unfinished procedures, prefer those started (have review) then pure new
        val unfinished = allProcedures
            .filter { it.id !in completedIds }
            .sortedWith(compareBy(
                { lastReviewed[it.id] == null }, // started first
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

        if (streak >= 5) return "Отличная серия $streak дней! Пройдите квиз или симулятор пульта."
        if (streak >= 3) return "Серия $streak дней — поддержите её квизом или практикой на пульте."
        return "Все процедуры пройдены. Практикуйтесь на пульте KCP2 или рассчитывайте параметры."
    }

    fun dailyTip(weakCategories: Set<String>): String {
        val tips = listOf(
            "Тепловой ввод: HI = (V × I × k) / v × 0.06 (кДж/мм). k≈0.8 для MIG, 0.6 для TIG.",
            "Для алюминия TIG часто используется AC с balance ~70-80% EN.",
            "Stick-out 10-15 мм для MIG снижает риск подрезов и улучшает стабильность дуги.",
            "Всегда проверяйте enabling в центральном положении в T1/T2.",
            "Код 314 часто связан с разрядом батареи энкодера — после замены обязателен mastering.",
            "Перед AUT убедитесь, что программа протестирована в T1 и зона свободна.",
            "Полярность DCEP стандарт для стали MIG; DCEN для некоторых флюсов и TIG на стали.",
            "Расход газа ~12-18 л/мин для MIG, зависит от диаметра сопла и сквозняков.",
            "Слабые категории: ${weakCategories.joinToString(", ").ifEmpty { "нет" }} — сфокусируйтесь на них.",
            "Используйте калькулятор параметров как стартовую точку, затем подстройте по внешнему виду шва.",
            "Диаметр проволоки сильно влияет на ток: для 1.0 мм MIG ~150-250 A, для 1.2 мм выше.",
            "При пористости сначала проверьте газ и чистоту, потом ток/скорость.",
            "Код 310 (safety) — никогда не сбрасывайте цепь, пока не устранена причина.",
            "В потолочной позиции снижайте ток на 15-20% и контролируйте размер ванны.",
            "Для нержавейки следите за межпроходной температурой — перегрев портит коррозионную стойкость.",
            "Arc blow часто решается сменой направления сварки или заземления.",
            "После сбоя батареи энкодера (314) mastering обязателен для всех осей.",
            "В T1 скорость ограничена — это учебный и безопасный режим для отладки траекторий."
        )
        return tips.random()
    }

    fun searchProcedures(query: String): List<Procedure> {
        if (query.isBlank()) return allProcedures
        val q = query.lowercase().trim()
        return allProcedures.filter { proc ->
            proc.title.lowercase().contains(q) ||
            proc.subtitle.lowercase().contains(q) ||
            proc.category.lowercase().contains(q) ||
            proc.id.lowercase().contains(q) ||
            proc.steps.any { step ->
                step.title.lowercase().contains(q) ||
                step.text.lowercase().contains(q) ||
                step.checks.any { it.lowercase().contains(q) } ||
                step.legend.any { it.title.lowercase().contains(q) || it.desc.lowercase().contains(q) } ||
                (step.msgText?.lowercase()?.contains(q) == true)
            }
        }.sortedByDescending { proc ->
            var score = 0
            val titleL = proc.title.lowercase()
            val subL = proc.subtitle.lowercase()
            if (titleL == q) score += 30
            else if (titleL.startsWith(q)) score += 20
            else if (titleL.contains(q)) score += 12
            if (subL.contains(q)) score += 6
            if (proc.category.lowercase().contains(q)) score += 4
            if (proc.id.lowercase().contains(q)) score += 3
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
            if (lastScore * 100 / lastTotal < 70) 3 else if (lastScore * 100 / lastTotal < 85) 1 else 0
        } else 0
        return (base + weakBonus + performance).coerceIn(5, 15)
    }

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        val pool = allProcedures.filter { it.id in completedIds || it.category in weakCategories }
            .ifEmpty { allProcedures }
        if (pool.isEmpty()) return emptyList()

        val questions = mutableListOf<QuizQuestion>()
        val used = mutableSetOf<String>()

        // Prefer questions that use real checks / legend items as options
        repeat(count * 3) { // oversample then distinct
            if (questions.size >= count) return@repeat
            val proc = pool.random()
            val step = proc.steps.randomOrNull() ?: return@repeat

            val correctCandidates = buildList {
                addAll(step.checks)
                addAll(step.legend.map { "${it.title}: ${it.desc}".take(80) })
                if (step.title.isNotBlank()) add(step.title)
            }.filter { it.isNotBlank() }.distinct()

            if (correctCandidates.isEmpty()) return@repeat
            val correct = correctCandidates.random()

            // Build distractors from other steps / procedures
            val distractors = mutableListOf<String>()
            val otherSteps = proc.steps.filter { it != step }
            otherSteps.forEach { s ->
                s.checks.take(1).forEach { distractors.add(it) }
                s.legend.take(1).forEach { distractors.add("${it.title}: ${it.desc}".take(80)) }
            }
            // Fallback generic distractors
            distractors.addAll(listOf(
                "Игнорировать предупреждение на экране",
                "Пропустить проверку enabling",
                "Сразу перейти в AUT без теста в T1",
                "Не проверять зону перед движением"
            ))

            val options = (listOf(correct) + distractors.filter { it != correct }.distinct().shuffled().take(3))
                .shuffled()
            if (options.size < 2) return@repeat

            val key = "${proc.id}|${step.title}|$correct"
            if (key in used) return@repeat
            used.add(key)

            questions.add(
                QuizQuestion(
                    question = "Что важно в процедуре «${proc.title}»: ${step.title}?",
                    options = options,
                    correctIndex = options.indexOf(correct).coerceAtLeast(0),
                    procedureId = proc.id,
                    explanation = (step.text.take(140) + if (step.text.length > 140) "…" else "")
                )
            )
        }
        return questions.take(count)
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
        val so = stickOutMm.coerceIn(6.0, 25.0)
        val procUp = process.uppercase()
        val mat = material.lowercase()
        val pos = position.lowercase()
        val joint = jointType.lowercase()

        val isAlu = mat.contains("alu") || mat.contains("aluminum") || mat.contains("алюм")
        val isSs = mat.contains("stainless") || mat.contains("нерж") || mat.contains("ss")
        val isSteel = !isAlu && !isSs

        // Wire diameter factor (empirical, stronger effect for larger wires)
        val diaFactor = (wd / 1.0).pow(1.55)

        // Base current by process + material
        var baseCurrent = when (procUp) {
            "MIG", "GMAW" -> when {
                isAlu -> (t * 38 + 50) * diaFactor
                isSs -> (t * 33 + 35) * diaFactor
                else -> (t * 36 + 40) * diaFactor
            }
            "TIG", "GTAW" -> when {
                isAlu -> t * 32 + 20
                isSs -> t * 26 + 12
                else -> t * 28 + 15
            }
            "FCAW" -> (t * 37 + 35) * diaFactor
            else -> (t * 33) * diaFactor
        }

        // Position derate
        val posFactor = when {
            pos.contains("overhead") || pos.contains("потолоч") -> 0.78
            pos.contains("vertical") || pos.contains("вертик") -> 0.85
            pos.contains("horizontal") || pos.contains("горизонт") -> 0.92
            else -> 1.0 // flat
        }
        baseCurrent *= posFactor

        // Joint type slight boost for fillet (more heat sink)
        if (joint.contains("fillet") || joint.contains("угл")) {
            baseCurrent *= 1.06
        }

        val current = baseCurrent.roundToInt().coerceIn(40, 420)

        // Voltage
        val voltage = when (procUp) {
            "MIG", "GMAW" -> 14.0 + current / 27.5 + (wd - 1.0) * 1.6 + if (isAlu) 1.5 else 0.0
            "TIG", "GTAW" -> 10.0 + current / 34.0 + if (isAlu) 1.0 else 0.0
            "FCAW" -> 16.0 + current / 29.0
            else -> 15.0 + current / 30.0
        }

        // Wire feed (m/min)
        val wireSpeedMmin = when (procUp) {
            "MIG", "GMAW", "FCAW" -> (current * 0.115 / wd.pow(0.55)).roundToInt().coerceIn(2, 22)
            else -> 0
        }
        val wireSpeed = if (wireSpeedMmin > 0) "$wireSpeedMmin м/мин" else "—"

        // Gas
        val gas = when {
            isAlu -> "Ar 100% или Ar/He (для толстого)"
            isSs -> "Ar + 2% CO₂ или Ar/O₂ (1-2%)"
            procUp == "FCAW" -> "CO₂ или Ar/CO₂ по типу проволоки"
            else -> "Ar + 8-18% CO₂"
        }

        // Polarity
        val polarity = when {
            procUp == "TIG" && isAlu -> "AC (balance ~70-80% EN)"
            procUp == "TIG" -> "DCEN (электрод −)"
            procUp in listOf("MIG", "GMAW", "FCAW") -> "DCEP (электрод +)"
            else -> "По рекомендации производителя"
        }

        // k-factor for heat input (EN 1011 style)
        val k = when (procUp) {
            "TIG", "GTAW" -> 0.6
            "MIG", "GMAW" -> 0.8
            "FCAW" -> 0.8
            else -> 0.75
        }

        // Travel speed cm/min (rough)
        val travelSpeed = when {
            pos.contains("overhead") || pos.contains("потолоч") -> 10.0 + t * 0.4
            pos.contains("vertical") || pos.contains("вертик") -> 14.0 + t * 0.5
            else -> 20.0 + t * 0.75
        }.coerceIn(7.0, 45.0)

        // Heat input kJ/mm (approx)
        val heatInput = (voltage * current * k) / (travelSpeed * 10.0) * 0.06

        val gasFlow = when (procUp) {
            "TIG", "GTAW" -> if (isAlu) "8-12 л/мин" else "6-10 л/мин"
            else -> when {
                wd >= 1.2 -> "15-20 л/мин"
                else -> "12-18 л/мин"
            }
        }

        // Deposition rate g/min (rough steel density)
        val depRate = if (procUp in listOf("MIG", "GMAW", "FCAW") && wireSpeedMmin > 0) {
            val areaMm2 = Math.PI * (wd / 2).pow(2)
            // density ~7.85 g/cm³, efficiency ~0.92-0.95
            (areaMm2 * wireSpeedMmin * 7.85 * 0.93 / 100.0).roundToInt()
        } else 0

        // Stick-out guidance
        val soAdvice = when {
            so < 8 -> "Stick-out мал — риск перегрева сопла и нестабильности"
            so > 18 && procUp in listOf("MIG", "GMAW") -> "Большой stick-out — снизьте ток или увеличьте напряжение"
            else -> "Stick-out в рабочем диапазоне"
        }

        // Adjustment hints
        val adjustment = when {
            joint.contains("fillet") || joint.contains("угл") ->
                "Для углового шва можно чуть повысить ток; следите за равномерностью катетов."
            pos.contains("overhead") || pos.contains("потолоч") ->
                "В потолочной позиции снижайте ток и размер ванны; короткие валики."
            pos.contains("vertical") || pos.contains("вертик") ->
                "Вертикаль: предпочтительна техника снизу вверх с контролем ванны."
            isAlu ->
                "Алюминий: чистая поверхность критична; предварительный прогрев помогает на толстом."
            isSs ->
                "Нержавейка: контролируйте межпроходную температуру, избегайте перегрева."
            else ->
                "Наблюдайте за ванной: при избытке металла снизьте скорость проволоки или ток."
        }

        // Preheat / interpass rough guidance
        val preheat = when {
            isSteel && t >= 12 -> "Для стали ≥12 мм рассмотрите предварительный подогрев (по WPS/стандарту)."
            isSs && t >= 8 -> "Для нержавейки толще 8 мм следите за межпроходной температурой."
            isAlu && t >= 6 -> "Алюминий ≥6 мм: предварительный прогрев часто полезен."
            else -> ""
        }
        val interpass = when {
            isSs -> "Межпроходная температура для нержавейки обычно ограничивают (часто ≤150-180°C — уточняйте по WPS)."
            isSteel && t >= 10 -> "Контролируйте межпроходную температуру по требованиям процедуры."
            else -> ""
        }

        return WeldParams(
            process = process,
            currentA = "$current A",
            voltageV = "%.1f V".format(voltage),
            wireSpeed = wireSpeed,
            gas = gas,
            notes = "Стартовые параметры для $material, толщина ${"%.1f".format(t)} мм, ø${"%.1f".format(wd)} мм, соединение $jointType, позиция $position. Подстройте по внешнему виду шва и WPS.",
            heatInputNote = "Ориентир HI ≈ %.2f кДж/мм (k=$k)".format(heatInput),
            travelSpeedNote = "Скорость ≈ %.0f см/мин".format(travelSpeed),
            stickOutNote = "Stick-out ≈ ${"%.0f".format(so)} мм — $soAdvice",
            gasFlowNote = "Расход газа: $gasFlow",
            polarityNote = "Полярность: $polarity",
            depositionRateNote = if (depRate > 0) "Ориентир наплавки ≈ $depRate г/мин" else "",
            adjustmentHint = adjustment,
            preheatNote = preheat,
            interpassNote = interpass
        )
    }

    fun diagnose(symptom: String): DiagnosisResult {
        val s = symptom.lowercase().trim()
        return when {
            // Encoder / battery / mastering family
            s.contains("314") || s.contains("батаре") || s.contains("encoder") || s.contains("энкодер") || s.contains("battery") ->
                DiagnosisResult(
                    "medium",
                    listOf("Разряд батареи энкодера", "Потеря mastering", "Проблема с кабелем X11 / разъёмом энкодера"),
                    listOf("Проверить напряжение батареи", "Выполнить mastering всех осей", "Проверить разъёмы и кабели энкодеров"),
                    listOf("mastering", "diagnostics"),
                    "После замены батареи обязательно выполните mastering."
                )
            s.contains("106") || (s.contains("master") && !s.contains("параметр")) || s.contains("мастер") ->
                DiagnosisResult(
                    "medium",
                    listOf("Требуется mastering", "Потеря позиции после выключения или сбоя батареи"),
                    listOf("Выполнить mastering всех осей", "Проверить батарею энкодера"),
                    listOf("mastering"),
                    "Mastering обязателен после сбоя батареи или механического вмешательства."
                )

            // Safety circuit
            s.contains("310") || s.contains("safety") || s.contains("безопас") || s.contains("e-stop") || s.contains("естоп") || s.contains("авар") ->
                DiagnosisResult(
                    "high",
                    listOf("Разомкнута цепь безопасности", "E-STOP нажат", "Ограждение открыто", "Проблема SSB / safety board"),
                    listOf("Проверить все E-STOP", "Закрыть ограждения", "Сбросить safety circuit только после устранения причины"),
                    listOf("safety", "estop"),
                    "Никогда не сбрасывайте safety, пока причина не устранена."
                )

            // Software / KSS
            s.contains("144") || s.contains("soft") || s.contains("софт") || s.contains("kss") && s.contains("ошиб") ->
                DiagnosisResult(
                    "medium",
                    listOf("Ошибка программного обеспечения", "Проблема с KSS / конфигурацией"),
                    listOf("Перезагрузить контроллер", "Проверить версию KSS и логи", "Записать полный текст сообщения"),
                    listOf("diagnostics"),
                    "Запишите полный текст сообщения и перезагрузите контроллер."
                )

            // Drives / power
            s.contains("drive") || s.contains("привод") || s.contains("drives off") || s.contains("нет привод") ->
                DiagnosisResult(
                    "medium",
                    listOf("Приводы выключены", "Проблема питания / Drives ON", "Срабатывание защиты"),
                    listOf("Проверить Drives ON", "Проверить сообщения на пульте", "Проверить питание и предохранители"),
                    listOf("drives", "diagnostics"),
                    "Включите приводы только после устранения причины отключения."
                )

            // Collision / overload
            s.contains("collision") || s.contains("столкн") || s.contains("overload") || s.contains("перегруз") || s.contains("torque") ->
                DiagnosisResult(
                    "high",
                    listOf("Столкновение / превышение момента", "Механическое препятствие", "Некорректная траектория"),
                    listOf("Осмотреть робота и зону", "Проверить программу и позиции", "Сбросить сообщение и аккуратно отъехать"),
                    listOf("recovery", "diagnostics"),
                    "Не продолжайте движение до осмотра зоны и устранения препятствия."
                )

            // Welding defects
            s.contains("porosity") || s.contains("порист") || s.contains("поры") ->
                DiagnosisResult(
                    "medium",
                    listOf("Недостаток защитного газа", "Загрязнение / влага на кромках", "Сквозняк", "Неправильный stick-out или сопло"),
                    listOf("Проверить расход и качество газа", "Очистить поверхность", "Проверить сопло и stick-out", "Устранить сквозняки"),
                    listOf("welding-defects"),
                    "Сначала газ и чистота — потом ток/скорость."
                )
            s.contains("undercut") || s.contains("подрез") ->
                DiagnosisResult(
                    "low",
                    listOf("Слишком высокая скорость перемещения", "Неправильный угол горелки", "Избыточный ток"),
                    listOf("Снизить ток или скорость", "Скорректировать угол и колебания"),
                    emptyList(),
                    "Снизьте ток на 10-15% или скорость перемещения."
                )
            s.contains("spatter") || s.contains("брызг") ->
                DiagnosisResult(
                    "low",
                    listOf("Неоптимальное напряжение / индуктивность", "Грязная поверхность", "Неправильный газ или расход"),
                    listOf("Подстроить напряжение и индуктивность", "Очистить кромки", "Проверить газ"),
                    emptyList(),
                    "Часто помогает небольшое повышение напряжения или чистка."
                )
            s.contains("arc blow") || s.contains("магнит") || s.contains("отклон дуг") ->
                DiagnosisResult(
                    "medium",
                    listOf("Магнитное дутьё", "Неправильное расположение заземления", "Намагниченность детали"),
                    listOf("Изменить точку заземления", "Сменить направление сварки", "Размагнитить деталь при необходимости"),
                    emptyList(),
                    "Переставьте заземление ближе к шву и/или измените направление."
                )
            s.contains("stick") && (s.contains("wire") || s.contains("проволо") || s.contains("залип")) || s.contains("wire stick") || s.contains("залипание") ->
                DiagnosisResult(
                    "medium",
                    listOf("Низкое напряжение / ток", "Большой stick-out", "Проблема с подачей проволоки"),
                    listOf("Повысить напряжение", "Проверить подающий механизм и направляющие", "Уменьшить stick-out"),
                    emptyList(),
                    "Проверьте подачу проволоки и поднимите напряжение."
                )
            s.contains("burn") && (s.contains("through") || s.contains("прожог") || s.contains("прож")) || s.contains("прожог") ->
                DiagnosisResult(
                    "medium",
                    listOf("Избыточный ток", "Слишком малая скорость", "Тонкий металл / большой зазор"),
                    listOf("Снизить ток", "Увеличить скорость перемещения", "Проверить подготовку кромок"),
                    emptyList(),
                    "Снизьте ток и/или увеличьте скорость."
                )
            s.contains("crack") || s.contains("трещ") || s.contains("hot crack") || s.contains("холодн") ->
                DiagnosisResult(
                    "high",
                    listOf("Высокий тепловой ввод", "Неподходящий присадочный материал", "Высокое содержание примесей / серы", "Недостаточный подогрев"),
                    listOf("Снизить ток/скорость или HI", "Проверить материал присадки", "Контролировать межпроходную температуру", "Рассмотреть подогрев"),
                    emptyList(),
                    "Снизьте тепловой ввод и проверьте соответствие присадки и подогрева."
                )
            s.contains("lack of fusion") || s.contains("непровар") || s.contains("fusion") || s.contains("incomplete") ->
                DiagnosisResult(
                    "medium",
                    listOf("Низкий ток", "Высокая скорость", "Неправильный угол / колебания", "Загрязнение кромок"),
                    listOf("Повысить ток", "Снизить скорость", "Очистить кромки", "Скорректировать технику"),
                    emptyList(),
                    "Повысьте ток или снизьте скорость перемещения."
                )
            s.contains("overlap") || s.contains("наплыв") ->
                DiagnosisResult(
                    "low",
                    listOf("Низкая скорость перемещения", "Избыток присадочного металла", "Неправильный угол"),
                    listOf("Увеличить скорость", "Снизить скорость подачи проволоки", "Скорректировать угол"),
                    emptyList(),
                    "Увеличьте скорость перемещения или снизьте подачу проволоки."
                )

            // Generic fallback
            else ->
                DiagnosisResult(
                    "low",
                    listOf("Требуется дополнительная диагностика", "Проверьте сообщения на пульте"),
                    listOf("Записать точный код и полный текст сообщения", "Проверить логи", "Обратиться к руководству KSS / WPS"),
                    listOf("diagnostics"),
                    "Уточните код сообщения или симптом для более точной диагностики."
                )
        }
    }
}
