package com.weldguide.pro.data

import kotlin.math.*
import java.util.Calendar
import java.time.LocalDate
import java.time.ZoneId

/**
 * WeldGuide Pro — Smart layer (v1.87)
 * Offline educational recommendations for welding parameters, defect diagnosis,
 * KUKA error codes, spaced repetition and adaptive learning.
 * Does NOT replace WPS or manufacturer docs.
 */
object SmartGuide {

    // ─── Materials ───────────────────────────────────────────────────────────

    data class Material(
        val id: String,
        val name: String,
        val density: Double = 7.85,
        val thermalConductivity: Double = 50.0,
        val preferredProcess: String = "MIG",
        val ampPerMm: Double = 40.0,
        val preheatNote: String? = null
    )

    val materials: Map<String, Material> = listOf(
        Material("mild_steel", "Сталь (низкоуглеродистая)", 7.85, 50.0, "MIG", 40.0),
        Material("stainless", "Нержавеющая сталь", 8.0, 15.0, "TIG", 35.0, "Контроль interpass ≤150°C"),
        Material("aluminum", "Алюминий", 2.7, 200.0, "MIG", 45.0, "Preheat 100–150°C при >6 мм"),
        Material("duplex", "Дуплекс", 7.8, 15.0, "TIG", 32.0, "Interpass ≤150°C, контроль феррита"),
        Material("cast_iron", "Чугун", 7.2, 45.0, "MMA", 30.0, "Preheat 200–400°C, медленное охлаждение"),
        Material("nickel", "Никель / Inconel", 8.4, 15.0, "TIG", 28.0, "Чистая зона, низкий HI"),
        Material("titanium", "Титан", 4.5, 22.0, "TIG", 30.0, "Полная защита аргоном, trail shield"),
        Material("copper", "Медь", 8.9, 400.0, "TIG", 50.0, "Сильный preheat 300–500°C"),
        Material("magnesium", "Магний", 1.7, 100.0, "TIG", 35.0, "Осторожно с горючестью"),
        Material("high_strength", "Высокопрочная сталь", 7.85, 40.0, "MIG", 38.0, "Контроль HI и preheat")
    ).associateBy { it.id }

    // ─── Joint & Position ────────────────────────────────────────────────────

    enum class JointType { BUTT, FILLET, LAP, EDGE, CORNER }

    enum class WeldPosition(val factor: Double, val description: String) {
        PA(1.00, "Нижнее (1G/1F)"),
        PB(0.95, "Горизонтальное угловое (2F)"),
        PC(0.90, "Горизонтальное (2G)"),
        PD(0.85, "Горизонтально-потолочное"),
        PE(0.80, "Потолочное (4G/4F)"),
        PF(0.85, "Вертикальное снизу-вверх"),
        PG(0.75, "Вертикальное сверху-вниз")
    }

    // ─── Result types ────────────────────────────────────────────────────────

    data class WeldParams(
        val process: String,
        val current: Int,
        val voltage: Double,
        val wfs: String,
        val travelSpeed: Double,
        val arcEnergy: Double,
        val heatInput: Double,
        val depositionRate: Double,
        val wireDiameter: Double,
        val riskScore: Int,
        val passesEstimate: Int,
        val polarity: String,
        val gas: String,
        val filler: String,
        val stickout: Int,
        val multiPass: Boolean,
        val pulsed: Boolean,
        val tips: List<String>
    )

    data class Diagnosis(
        val defect: String,
        val probability: Int,
        val causes: List<String>,
        val fixes: List<String>,
        val relatedProcedureIds: List<String> = emptyList()
    )

    data class QuizQuestion(
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val procedureId: String
    )

    // ─── Core calculator ─────────────────────────────────────────────────────

    fun calculate(
        materialId: String,
        thicknessMm: Double,
        processOverride: String? = null,
        goal: String = "balanced",
        joint: JointType = JointType.BUTT,
        position: WeldPosition = WeldPosition.PA
    ): WeldParams {
        val mat = materials[materialId] ?: materials["mild_steel"]!!
        val t = thicknessMm.coerceIn(0.5, 50.0)

        val process = processOverride ?: suggestProcess(mat, t, goal, joint)
        val pulsed = goal == "pulsed" || (process == "MIG" && t < 3.0 && goal != "max_speed")

        val ampFactor = when (process) {
            "TIG" -> 0.85
            "FCAW" -> 1.05
            "MMA" -> 0.90
            else -> 1.0
        }
        var current = (mat.ampPerMm * t * ampFactor * position.factor).roundToInt()

        current = when (goal) {
            "max_speed" -> (current * 1.12).roundToInt()
            "min_hi", "low_spatter" -> (current * 0.90).roundToInt()
            "penetration" -> (current * 1.08).roundToInt()
            else -> current
        }.coerceIn(30, 450)

        val voltage = when (process) {
            "TIG" -> 10.0 + current * 0.04
            "MMA" -> 20.0 + current * 0.04
            "FCAW" -> 22.0 + current * 0.045
            else -> 16.0 + current * 0.05
        }.let { if (pulsed) it * 0.95 else it }.coerceIn(12.0, 40.0)

        var speed = when (process) {
            "TIG" -> 2.5 + t * 0.15
            "MMA" -> 2.0 + t * 0.12
            else -> 4.0 + t * 0.35
        }
        speed *= position.factor
        speed = when (goal) {
            "max_speed" -> speed * 1.25
            "min_hi" -> speed * 1.15
            "penetration" -> speed * 0.85
            else -> speed
        }.coerceIn(1.5, 20.0)

        val wireDia = when {
            t < 1.5 -> 0.8
            t < 3.0 -> 1.0
            t < 8.0 -> 1.2
            else -> 1.6
        }

        val wfsVal = when (process) {
            "MIG", "FCAW" -> (current * 0.04 + 2.0) * (1.2 / wireDia)
            else -> 0.0
        }
        val wfs = if (wfsVal > 0) "${"%.1f".format(wfsVal)} м/мин" else "—"

        val eta = when (process) {
            "MIG" -> if (pulsed) 0.80 else 0.85
            "FCAW" -> 0.80
            "TIG" -> 0.60
            "MMA" -> 0.80
            else -> 0.80
        }
        val arcEnergy = (current * voltage) / (speed * 1000.0)
        val heatInput = arcEnergy * eta

        val deposition = when (process) {
            "MIG", "FCAW" -> (wfsVal * PI * (wireDia / 2).pow(2) * mat.density / 1000.0) * 60 * 0.9
            "MMA" -> current * 0.015
            else -> current * 0.008
        }

        val maxSinglePass = when (process) {
            "TIG" -> 3.0
            "MMA" -> 6.0
            else -> 8.0
        }
        val multiPass = t > maxSinglePass
        val passes = if (multiPass) ceil(t / (maxSinglePass * 0.7)).toInt().coerceAtLeast(2) else 1

        val polarity = when (process) {
            "TIG" -> if (mat.id == "aluminum" || mat.id == "magnesium") "AC" else "DCEN"
            "MMA" -> "DCEP"
            else -> "DCEP"
        }

        val gas = when (process) {
            "TIG" -> when (mat.id) {
                "aluminum", "magnesium" -> "Ar 100%"
                "titanium" -> "Ar 100% + trail"
                else -> "Ar 100%"
            }
            "MIG" -> when (mat.id) {
                "aluminum" -> "Ar 100% или Ar+He"
                "stainless", "duplex" -> "Ar + 2% CO₂ / Ar + He"
                else -> "Ar + 15–20% CO₂"
            }
            "FCAW" -> "CO₂ или Ar+CO₂"
            else -> "—"
        }

        val filler = when (mat.id) {
            "mild_steel" -> "ER70S-6 / G3Si1"
            "stainless" -> "ER308L / ER316L"
            "aluminum" -> "ER4043 / ER5356"
            "duplex" -> "ER2209"
            "cast_iron" -> "NiFe / Ni99"
            "nickel" -> "ERNiCr-3"
            "titanium" -> "ERTi-2"
            "copper" -> "ERCu"
            else -> "по WPS"
        }

        val stickout = when (process) {
            "MIG", "FCAW" -> if (wireDia <= 1.0) 10 else 15
            else -> 0
        }

        var risk = 25
        if (t > 12) risk += 15
        if (position in listOf(WeldPosition.PE, WeldPosition.PG)) risk += 20
        if (mat.id in listOf("cast_iron", "titanium", "copper")) risk += 15
        if (heatInput > 2.5) risk += 10
        if (goal == "max_speed") risk += 10
        risk = risk.coerceIn(5, 95)

        val tips = mutableListOf<String>()
        mat.preheatNote?.let { tips += it }
        if (multiPass) tips += "Рекомендуется multi-pass ($passes прохода). Контроль interpass temperature."
        if (position == WeldPosition.PG) tips += "Вертикаль сверху-вниз: уменьшите ток и скорость, короткий stickout."
        if (position == WeldPosition.PE) tips += "Потолок: короткая дуга, стабильная рука, возможно pulsed."
        if (process == "MIG" && t < 2.0) tips += "Тонкий металл: pulsed MIG или короткий цикл, следите за прожогом."
        if (goal == "min_hi") tips += "Низкий HI: увеличьте скорость, рассмотрите pulsed или меньший ток."
        if (mat.id == "aluminum") tips += "Алюминий: чистая поверхность, правильный push-angle, достаточный газ."
        tips += "Учебные ориентиры. Всегда сверяйте с WPS и документацией производителя."

        return WeldParams(
            process = process,
            current = current,
            voltage = (voltage * 10).roundToInt() / 10.0,
            wfs = wfs,
            travelSpeed = (speed * 10).roundToInt() / 10.0,
            arcEnergy = (arcEnergy * 100).roundToInt() / 100.0,
            heatInput = (heatInput * 100).roundToInt() / 100.0,
            depositionRate = (deposition * 100).roundToInt() / 100.0,
            wireDiameter = wireDia,
            riskScore = risk,
            passesEstimate = passes,
            polarity = polarity,
            gas = gas,
            filler = filler,
            stickout = stickout,
            multiPass = multiPass,
            pulsed = pulsed,
            tips = tips
        )
    }

    private fun suggestProcess(mat: Material, t: Double, goal: String, joint: JointType): String {
        return when {
            mat.id == "cast_iron" -> "MMA"
            mat.id in listOf("titanium", "nickel") -> "TIG"
            mat.id == "aluminum" && t < 3.0 -> "TIG"
            mat.id == "aluminum" -> "MIG"
            goal == "low_spatter" || goal == "pulsed" -> "MIG"
            t < 1.5 -> "TIG"
            t > 12 && joint == JointType.FILLET -> "FCAW"
            mat.preferredProcess == "TIG" && t < 6.0 -> "TIG"
            else -> "MIG"
        }
    }

    // ─── Diagnostics (defects + KUKA codes) ───────────────────────────────────

    private data class DefectRule(
        val keywords: List<String>,
        val defect: String,
        val causes: List<String>,
        val fixes: List<String>,
        val related: List<String> = emptyList()
    )

    private val defectRules = listOf(
        DefectRule(
            listOf("пор", "porosit", "газ", "пузыр", "свищ"),
            "Пористость",
            listOf("Влажный флюс/проволока", "Недостаточная защита газом", "Грязная поверхность", "Слишком длинный stickout", "Сквозняк"),
            listOf("Просушить присадку", "Увеличить расход газа / проверить шланг", "Очистить зону сварки", "Укоротить stickout", "Защитить от сквозняка"),
            listOf("welding-basics")
        ),
        DefectRule(
            listOf("подрез", "undercut"),
            "Подрез",
            listOf("Слишком высокий ток", "Высокая скорость", "Неправильный угол горелки", "Длинная дуга"),
            listOf("Снизить ток", "Уменьшить скорость", "Выровнять угол (push/drag)", "Короткая дуга")
        ),
        DefectRule(
            listOf("брызг", "spatter", "разбрызг"),
            "Брызги",
            listOf("Неверное напряжение", "Длинная дуга", "Грязная проволока", "Неправильная полярность"),
            listOf("Настроить U под ток", "Короткая дуга", "Чистая проволока", "Проверить DCEP/AC")
        ),
        DefectRule(
            listOf("непровар", "lack of fusion", "incomplete fusion", "непровар корн", "incomplete penetration"),
            "Непровар / Incomplete fusion",
            listOf("Низкий ток", "Высокая скорость", "Большой угол разделки", "Грязь / окалина", "Неправильная подготовка"),
            listOf("Увеличить ток / HI", "Снизить скорость", "Проверить разделку", "Очистить кромки", "Правильное притупление")
        ),
        DefectRule(
            listOf("шлак", "slag"),
            "Шлаковые включения",
            listOf("Плохая очистка между проходами", "Неправильный угол", "Слишком холодный шов", "Затекание шлака"),
            listOf("Тщательная зачистка", "Правильный угол электрода", "Достаточный HI", "Контроль направления шлака")
        ),
        DefectRule(
            listOf("прожог", "burn-through", "burn through", "прожёг"),
            "Прожог",
            listOf("Слишком высокий ток", "Малая толщина", "Низкая скорость", "Большой зазор"),
            listOf("Снизить ток", "Pulsed / короткий цикл", "Увеличить скорость", "Уменьшить зазор / притупление")
        ),
        DefectRule(
            listOf("трещин", "crack", "горяч", "холодн"),
            "Трещины",
            listOf("Высокий HI / жёсткая заделка", "Низкий preheat", "Неподходящий присадочный", "Высокое содержание серы/фосфора"),
            listOf("Контроль HI и interpass", "Preheat / postheat по материалу", "Правильный filler", "Проверить химсостав")
        ),
        DefectRule(
            listOf("искажен", "деформац", "distort", "короблен"),
            "Искажения / деформация",
            listOf("Высокий HI", "Несимметричная сварка", "Отсутствие прихваток", "Жёсткое закрепление"),
            listOf("Снизить HI / multi-pass", "Симметричная последовательность", "Прихватки", "Правильная фиксация")
        ),
        DefectRule(
            listOf("underfill", "недозаполн", "утяжин", "усадк"),
            "Underfill / недозаполнение",
            listOf("Недостаток присадки", "Высокая скорость", "Неправильная техника"),
            listOf("Больше присадки / ниже скорость", "Правильный weave", "Дополнительный проход")
        ),
        DefectRule(
            listOf("усилен", "reinforcement", "высокий валик", "избыточн"),
            "Избыточное усиление",
            listOf("Избыток присадки", "Низкая скорость", "Неправильный угол"),
            listOf("Меньше присадки", "Выше скорость", "Контроль угла и weave")
        ),
        DefectRule(
            listOf("overlap", "нахлёст", "наплыв"),
            "Overlap / наплыв",
            listOf("Низкий ток", "Избыток присадки", "Неправильный угол"),
            listOf("Поднять ток", "Меньше присадки", "Правильный угол горелки")
        ),
        DefectRule(
            listOf("дуга", "arc blow", "отклон"),
            "Отклонение дуги (arc blow)",
            listOf("Магнитное поле", "Неправильное расположение заземления", "DC на ферромагнетике"),
            listOf("Перенести массу", "AC если возможно", "Изменить направление сварки", "Дополнительные заземлители")
        ),
        DefectRule(
            listOf("прилип", "stick", "залип"),
            "Прилипание электрода / проволоки",
            listOf("Низкий ток", "Влажный электрод", "Длинная дуга в начале"),
            listOf("Поднять ток", "Сухие электроды", "Правильный поджиг")
        ),
        // KUKA / robot codes
        DefectRule(
            listOf("310", "safety circuit", "safety stop", "контур безопасности", "safety"),
            "KUKA 310 — Safety circuit / контур безопасности",
            listOf("Разомкнут safety circuit", "E-STOP", "Открыта дверь ограждения", "Enabling не в центре (T1/T2)", "Проблема X11 / safety PLC"),
            listOf("Проверить E-STOP (сброс)", "Закрыть ограждения", "Enabling в среднее положение", "Проверить safety wiring / X11", "Сброс сообщений на KCP"),
            listOf("mode-switch", "kcp-overview")
        ),
        DefectRule(
            listOf("106", "mastering", "мастеринг", "master"),
            "KUKA 106 — Mastering required",
            listOf("Оси не отмастерины", "Сбой батареи encoder", "Потеря позиции после выключения", "Механическое вмешательство"),
            listOf("Выполнить mastering по осям (EMT / dial)", "Проверить батарею RDC / encoder", "Следовать процедуре mastering в документации", "После mastering — проверка контрольных точек"),
            listOf("mastering", "kcp-overview")
        ),
        DefectRule(
            listOf("314", "encoder", "батаре", "battery", "rdc"),
            "KUKA 314 — Encoder battery / cable",
            listOf("Разряжена батарея encoder/RDC", "Обрыв кабеля encoder", "Плохой контакт разъёма", "Повреждение после обслуживания"),
            listOf("Заменить батарею RDC/encoder (при питании!)", "Проверить кабели и разъёмы", "После замены — mastering", "Диагностика через Diagnosis → Robot"),
            listOf("mastering", "cables")
        ),
        DefectRule(
            listOf("drives", "привод", "drives off", "servo"),
            "Drives / приводы",
            listOf("Drives OFF", "Перегрев", "Ошибка серво", "Нет enabling в T1/T2"),
            listOf("Drives ON на KCP", "Проверить enabling", "Дождаться остывания", "Смотреть сообщения Diagnosis"),
            listOf("kcp-overview", "mode-switch")
        ),
        DefectRule(
            listOf("collision", "столкновен", "impact"),
            "Collision / столкновение",
            listOf("Механический удар", "Неверная программа", "Смещение оснастки"),
            listOf("Остановить", "Проверить механику и инструмент", "Проверить программу и базы", "При необходимости mastering"),
            listOf("recovery", "program")
        )
    )

    fun diagnose(symptoms: String): List<Diagnosis> {
        val lower = symptoms.lowercase().trim()
        if (lower.isEmpty()) return emptyList()
        val results = mutableListOf<Diagnosis>()
        for (rule in defectRules) {
            val hits = rule.keywords.count { lower.contains(it) }
            if (hits > 0) {
                // Exact code match gets high confidence
                val exactCode = rule.keywords.any { it.length <= 4 && lower.contains(Regex("\\b$it\\b")) }
                val prob = if (exactCode) 92 else (55 + hits * 15).coerceAtMost(95)
                results += Diagnosis(rule.defect, prob, rule.causes, rule.fixes, rule.related)
            }
        }
        return results.sortedByDescending { it.probability }.take(6)
    }

    // ─── Learning / SM-2 / Quiz ───────────────────────────────────────────────

    fun updateSm2(ease: Double, quality: Int): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        var ef = ease
        ef = ef + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))
        ef = ef.coerceIn(1.3, 2.5)
        val interval = when {
            q < 3 -> 1
            else -> max(1, (ef * 2).roundToInt())
        }
        return ef to interval
    }

    /**
     * Returns procedure IDs that are due for review based on lastReviewed + ease factor.
     * Simple SM-2 style: interval days ≈ ease * 2 (min 1).
     */
    fun dueReviews(
        completedIds: Set<String>,
        lastReviewed: Map<String, Long>,
        easeFactors: Map<String, Double>
    ): List<String> {
        val today = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
        return completedIds.filter { id ->
            val last = lastReviewed[id] ?: 0L
            val ease = easeFactors[id] ?: 2.5
            val interval = max(1, (ease * 2).roundToInt()).toLong()
            (today - last) >= interval
        }.sortedBy { lastReviewed[it] ?: 0L }
    }

    fun adaptiveQuizCount(completed: Set<String>, weak: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = when {
            completed.size < 3 -> 3
            completed.size < 8 -> 5
            else -> 7
        }
        val ratio = if (lastTotal > 0) lastScore.toDouble() / lastTotal else 0.7
        return when {
            ratio < 0.5 || weak.isNotEmpty() -> (base + 2).coerceAtMost(10)
            ratio > 0.85 -> (base - 1).coerceAtLeast(3)
            else -> base
        }
    }

    fun generateQuizQuestions(completedIds: Set<String>, count: Int, weakCategories: Set<String>): List<QuizQuestion> {
        if (completedIds.isEmpty()) return emptyList()
        val pool = allProcedures.filter { it.id in completedIds }
        val prioritized = pool.sortedByDescending { p ->
            if (p.category in weakCategories) 2 else 0
        }
        val questions = mutableListOf<QuizQuestion>()
        val used = mutableSetOf<String>()

        for (proc in prioritized) {
            if (questions.size >= count) break
            if (proc.id in used) continue
            val q = makeQuestionFromProcedure(proc)
            if (q != null) {
                questions += q
                used += proc.id
            }
        }
        if (questions.size < count) {
            for (proc in pool.shuffled()) {
                if (questions.size >= count) break
                if (proc.id in used) continue
                val q = makeQuestionFromProcedure(proc)
                if (q != null) {
                    questions += q
                    used += proc.id
                }
            }
        }
        return questions.take(count)
    }

    private fun makeQuestionFromProcedure(proc: Procedure): QuizQuestion? {
        val step = proc.steps.firstOrNull { it.text.length > 40 } ?: proc.steps.firstOrNull() ?: return null
        val correct = step.title.ifBlank { proc.title }
        val distractors = allProcedures
            .filter { it.id != proc.id && it.category == proc.category }
            .map { it.title }
            .distinct()
            .shuffled()
            .take(3)
        if (distractors.size < 2) return null
        val options = (distractors + correct).shuffled()
        val correctIndex = options.indexOf(correct)
        return QuizQuestion(
            question = "Какой этап/процедура связана с: «${step.text.take(80).trim()}…»?",
            options = options,
            correctIndex = correctIndex,
            procedureId = proc.id
        )
    }

    fun generateCertificateText(completed: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) (score * 100 / total) else 0
        return "Пройдено процедур: ${completed.size}. Серия дней: $streak. Квиз: $score/$total ($pct%). Продолжайте практику!"
    }

    // ─── Navigation helpers ──────────────────────────────────────────────────

    fun related(procedureId: String): List<String> {
        val proc = allProcedures.find { it.id == procedureId } ?: return emptyList()
        return allProcedures
            .filter { it.id != procedureId && (it.category == proc.category || sharesKeywords(proc, it) > 0) }
            .sortedByDescending { sharesKeywords(proc, it) }
            .take(4)
            .map { it.id }
    }

    private fun sharesKeywords(a: Procedure, b: Procedure): Int {
        val ka = (a.title + " " + a.subtitle).lowercase().split(Regex("\\W+")).filter { it.length > 2 }.toSet()
        val kb = (b.title + " " + b.subtitle).lowercase().split(Regex("\\W+")).filter { it.length > 2 }.toSet()
        return ka.intersect(kb).size
    }

    fun nextAction(completed: Set<String>, lastOpened: String?): String? {
        if (lastOpened != null && lastOpened !in completed) return lastOpened
        val remaining = allProcedures.filter { it.id !in completed }
        if (remaining.isEmpty()) return null
        val lastCat = allProcedures.find { it.id == lastOpened }?.category
        return remaining.firstOrNull { it.category == lastCat }?.id ?: remaining.first().id
    }

    fun fuzzyMatch(query: String, text: String): Boolean {
        if (query.isBlank()) return true
        val q = query.lowercase().trim()
        val t = text.lowercase()
        if (t.contains(q)) return true
        val tokens = q.split(Regex("\\s+"))
        return tokens.all { t.contains(it) }
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Перед сваркой всегда проверяйте заземление и состояние кабелей.",
            "Для тонкого металла предпочитайте pulsed MIG или TIG — меньше прожогов.",
            "Контролируйте interpass temperature на нержавейке и дуплексе (обычно ≤150°C).",
            "Короткая дуга = меньше брызг и лучше проплавление при MIG.",
            "После каждого прохода удаляйте шлак — это снижает риск включений.",
            "Preheat чугуна и толстой стали снижает риск трещин.",
            "Stickout 10–15 мм для проволоки 1.0–1.2 мм — хороший старт.",
            "Вертикаль снизу-вверх (PF) обычно даёт лучшее проплавление, чем сверху-вниз.",
            "Чистая кромка важнее «мощного» тока — грязь вызывает поры и непровар.",
            "Учебный калькулятор даёт ориентиры. Реальные параметры — только по WPS.",
            "На потолке держите короткую дугу и стабильную скорость — помогает pulsed.",
            "Проверяйте расход газа: сквозняк и длинный шланг часто виноваты в пористости.",
            "Код 310: проверьте E-STOP, ограждения и enabling перед сбросом.",
            "Код 106/314: батарея encoder и mastering — связанные темы, не игнорируйте."
        )
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return tips[day % tips.size]
    }
}
