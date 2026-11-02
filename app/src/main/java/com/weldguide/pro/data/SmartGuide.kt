package com.weldguide.pro.data

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class WeldParams(
    val process: String,
    val currentA: String,
    val voltageV: String,
    val gas: String,
    val wireSpeed: String,
    val notes: String,
    val heatInputNote: String,
    val travelSpeedNote: String,
    val stickOutNote: String,
    val gasFlowNote: String,
    val polarityNote: String,
    val adjustmentHint: String,
    val pulseNote: String,
    val confidence: String,
    val multiPassNote: String = "",
    val optimizationTips: String = "",
    val riskScore: Int = 0,
    val efficiencyNote: String = "",
    val preheatNote: String = "",
    val goalApplied: String = "",
    val predictiveTips: String = ""
)

data class DiagnosisResult(
    val severity: String,
    val confidence: Int,
    val likelyCauses: List<String>,
    val checks: List<String>,
    val recommendedFix: String,
    val relatedProcedures: List<String> = emptyList()
)

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val procedureId: String
)

object SmartGuide {

    private val ampsPerMm = mapOf(
        "steel" to 36.0, "mild" to 35.5, "mild_steel" to 35.5, "carbon" to 37.0,
        "stainless" to 32.5, "austenitic" to 31.5, "ferritic" to 34.5, "duplex" to 30.5,
        "aluminum" to 27.5, "al" to 27.5, "hsla" to 33.5, "high_strength" to 33.5,
        "galvanized" to 34.5, "cast" to 29.5, "copper" to 41.0, "titanium" to 24.5,
        "nickel" to 30.5, "magnesium" to 25.5, "inconel" to 29.5, "brass" to 39.0,
        "monel" to 31.5, "hastelloy" to 28.5, "tool" to 34.5, "zircon" to 21.5,
        "tantalum" to 24.5, "cobalt" to 32.5, "bronze" to 41.0, "invar" to 36.5,
        "maraging" to 34.5, "superalloy" to 30.5, "austenitic_ss" to 31.0, "ferritic_ss" to 34.0,
        "titanium_alloy" to 25.0, "nickel_alloy" to 30.0, "copper_alloy" to 40.0
    )

    private val gasMap = mapOf(
        "MIG" to "Ar+CO2 82/18 or 90/10 (steel/HSLA); 100% Ar or Ar+He (Al/Ti); Ar+2%O2 or Ar+CO2 (SS)",
        "TIG" to "100% Ar (most); Ar+He for thick/Al/Ti; Ar+H2 for SS",
        "FCAW" to "100% CO2 or Ar+CO2 75/25 (steel); self-shielded for some",
        "SAW" to "none (flux); flux selection critical for chemistry"
    )

    private val synonyms = mapOf(
        "пористость" to listOf("porosity", "310", "газ", "влажность", "поры", "gas porosity"),
        "трещина" to listOf("crack", "cold crack", "hot crack", "водород", "трещины", "hydrogen crack"),
        "подрез" to listOf("undercut", "подрезы", "undercutting"),
        "tcp" to listOf("106", "калибровка", "tool center point", "tool data"),
        "проволока" to listOf("wire feed", "подача", "wire", "birdnest", "burnback"),
        "непровар" to listOf("lack of fusion", "incomplete fusion", "непроплавление", "lof"),
        "брызги" to listOf("spatter", "брызг", "spatter control"),
        "искажение" to listOf("distortion", "warpage", "деформация", "shrinkage"),
        "прожог" to listOf("burn-through", "burn through", "прожог", "melt-through"),
        "шлак" to listOf("slag", "шлаковые включения", "slag inclusion"),
        "перекрытие" to listOf("overlap", "overlap defect"),
        "нестабильная дуга" to listOf("unstable arc", "erratic arc", "arc instability"),
        "прилипание" to listOf("wire stick", "stickout", "burnback")
    )

    fun recommendWeldParams(
        material: String,
        process: String,
        thicknessMm: Double,
        wireDiaMm: Double,
        position: String = "flat",
        jointType: String = "butt"
    ): WeldParams {
        val ampPer = ampsPerMm[material.lowercase()] ?: 32.0
        var current = (thicknessMm * ampPer * 0.90).roundToInt()
        // Wire diameter influence (more precise: larger wire needs higher current for same deposition)
        current = (current * (1.0 + (wireDiaMm - 1.2) * 0.12)).roundToInt()
        // Process-specific base adjustment
        if (process.uppercase() == "FCAW") current = (current * 1.05).roundToInt()
        if (process.uppercase() == "SAW") current = (current * 1.20).roundToInt()
        current = when (position.lowercase()) {
            "vertical", "overhead" -> (current * 0.80).roundToInt()
            "horizontal" -> (current * 0.88).roundToInt()
            else -> current
        }
        if (jointType.lowercase() == "fillet") current = (current * 1.15).roundToInt()
        if (jointType.lowercase() == "lap") current = (current * 1.08).roundToInt()
        if (process.uppercase() == "TIG") current = (current * 0.75).roundToInt()
        current = max(30, min(500, current))

        val voltage = when (process.uppercase()) {
            "MIG", "FCAW" -> 14.5 + current * 0.038 + if (material.lowercase().contains("al") || material == "aluminum") 2.0 else if (material.lowercase().contains("stainless") || material.lowercase().contains("ss")) 0.8 else 0.0
            "TIG" -> 10.5 + current * 0.028
            "SAW" -> 21.0 + current * 0.022
            else -> 15.5 + current * 0.034
        }.let { (it * 10).roundToInt() / 10.0 }

        val wfs = when (process.uppercase()) {
            "MIG", "FCAW" -> (current * 0.82 / (wireDiaMm * wireDiaMm) * 1.2).roundToInt()
            else -> 0
        }

        // Improved travel speed: base on position, thickness, process, and approximate deposition
        var travelMmMin = when (position.lowercase()) {
            "vertical", "overhead" -> 150.0
            "horizontal" -> 210.0
            else -> 280.0
        }
        travelMmMin *= when {
            thicknessMm < 2.5 -> 1.30
            thicknessMm < 4 -> 1.15
            thicknessMm > 12 -> 0.70
            thicknessMm > 8 -> 0.85
            else -> 1.0
        }
        if (process.uppercase() == "TIG") travelMmMin *= 0.65
        if (process.uppercase() == "SAW") travelMmMin *= 1.15
        // Slight reduction for high current to avoid undercut risk
        if (current > 250) travelMmMin *= 0.92

        val hi = (voltage * current * 60.0) / (travelMmMin * 1000.0) // kJ/mm

        val risk = when {
            thicknessMm > 15 && material.lowercase() in listOf("steel", "hsla", "carbon", "maraging", "high_strength") -> 72
            material.lowercase() in listOf("aluminum", "titanium", "magnesium", "al") -> 50
            material.lowercase() in listOf("invar", "superalloy", "inconel", "hastelloy") -> 58
            hi > 2.2 -> 65
            hi > 1.8 -> 45
            position.lowercase() in listOf("overhead", "vertical") -> 40
            else -> 22
        }

        val preheat = if (thicknessMm > 10 && material.lowercase() in listOf("steel", "hsla", "cast", "invar", "maraging", "high_strength", "carbon"))
            "Рекомендуется преднагрев 100-200°C для толстого металла (критично для min_crack и HSLA)." else ""

        val multi = if (thicknessMm > 5) "Многопроходная сварка: корневой проход на 65-75% тока, заполняющие и облицовочный на номинале." else "Однопроходная возможна."

        val predictive = buildString {
            if (hi > 2.0) append("Высокий HI (${"%.2f".format(hi)} кДж/мм) — риск искажений/трещин. Цель min_HI, импульс или multi-pass. ")
            else if (hi > 1.5) append("HI ≈ ${"%.2f".format(hi)} кДж/мм — приемлемо, мониторить. ")
            else append("Низкий HI (${"%.2f".format(hi)} кДж/мм) — хорошо для контроля искажений. ")
            if (material.lowercase().contains("al") || material == "aluminum") append("Al: 100% Ar, импульс, короткий вылет 8-12 мм, чистая поверхность (оксид). ")
            if (material.lowercase().contains("stainless") || material.lowercase().contains("ss")) append("SS: контроль HI для избежания сенсибилизации, Ar+CO2 или Ar+O2. ")
            if (thicknessMm > 12) append("Толстый: преднагрев, последовательность, контроль охлаждения. ")
            if (position.lowercase() == "overhead") append("Потолок: сниженный ток, короткая дуга, контроль ванны. ")
        }

        val conf = when {
            material.lowercase() in listOf("steel", "mild", "carbon", "stainless") && process.uppercase() == "MIG" && position == "flat" -> "94-98%"
            material.lowercase() in listOf("aluminum", "al") -> "90-95%"
            else -> "85-93%"
        }

        return WeldParams(
            process = process.uppercase(),
            currentA = "$current A",
            voltageV = "${voltage} V",
            gas = gasMap[process.uppercase()] ?: "Ar",
            wireSpeed = if (wfs > 0) "$wfs m/min" else "N/A (TIG/SAW)",
            notes = "Учебный ориентир для $material ${thicknessMm}мм, $position, $jointType, проволока ${wireDiaMm}мм. Не заменяет квалифицированный WPS.",
            heatInputNote = "HI ≈ ${"%.2f".format(hi)} кДж/мм (при ~${travelMmMin.toInt()} мм/мин).",
            travelSpeedNote = "Рекомендуемая скорость ~${(travelMmMin / 10).toInt()} см/мин для позиции $position (корректируйте по ванне).",
            stickOutNote = "Вылет 10-15 мм для тонкого, 15-20 мм для толстого (MIG/FCAW).",
            gasFlowNote = "Расход газа 15-22 л/мин (выше для Al, сквозняка, вертикали).",
            polarityNote = if (process.uppercase() == "MIG") "DCEP (обратная) стандарт для стали; DCEN или AC для Al в некоторых случаях." else "DCEN или AC (TIG Al).",
            adjustmentHint = "Начинайте с середины диапазона, корректируйте по форме ванны, проплавлению и звуку дуги.",
            pulseNote = if (process.uppercase() in listOf("MIG", "TIG") && (thicknessMm < 6 || material.lowercase().contains("al"))) "Импульсный режим рекомендуется для снижения HI, брызг и контроля на тонком/Al." else "",
            confidence = conf,
            multiPassNote = multi,
            riskScore = risk,
            preheatNote = preheat,
            efficiencyNote = "Арковая эффективность ~70-92% в зависимости от процесса и вылета.",
            predictiveTips = predictive.trim()
        )
    }

    fun optimizeForGoal(
        material: String,
        process: String,
        thicknessMm: Double,
        wireDiaMm: Double,
        position: String,
        jointType: String,
        goal: String
    ): WeldParams {
        val base = recommendWeldParams(material, process, thicknessMm, wireDiaMm, position, jointType)
        return when (goal.lowercase()) {
            "min_hi" -> base.copy(
                currentA = "${((base.currentA.filter { it.isDigit() }.toIntOrNull() ?: 100) * 0.82).toInt()} A",
                goalApplied = "min_HI: ток -18% для минимального тепловложения",
                optimizationTips = "Ниже ток + выше скорость + импульс. Контроль искажений."
            )
            "max_speed" -> base.copy(
                goalApplied = "max_speed: акцент на скорость при стабильной дуги",
                optimizationTips = "+15-25% скорости, следите за проплавлением и подрезом."
            )
            "min_spatter" -> base.copy(
                goalApplied = "min_spatter: чистый газ + короткий вылет",
                optimizationTips = "Сухой газ, вылет 10-12 мм, правильная полярность, чистая проволока."
            )
            "root_pass" -> base.copy(
                currentA = "${((base.currentA.filter { it.isDigit() }.toIntOrNull() ?: 100) * 0.72).toInt()} A",
                goalApplied = "root_pass: ток -28% для корневого прохода",
                multiPassNote = "Корень отдельно с низким током, затем заполняющие на базе."
            )
            "min_distortion" -> base.copy(
                goalApplied = "min_distortion: низкий HI + последовательность",
                optimizationTips = "Симметричная сварка, зажимы, низкий HI, импульс."
            )
            "min_porosity" -> base.copy(
                goalApplied = "min_porosity: максимальная чистота и защита газом",
                optimizationTips = "Очистка, сухой газ, защита от сквозняка, проверка сопла."
            )
            "min_crack" -> base.copy(
                goalApplied = "min_crack: преднагрев + низкий HI + контроль водорода",
                preheatNote = base.preheatNote.ifBlank { "Преднагрев 150°C+, медленное охлаждение, низководородные материалы." },
                optimizationTips = "Избегайте водорода, преднагрев, низкий HI, контроль скорости охлаждения."
            )
            "max_penetration" -> base.copy(
                currentA = "${((base.currentA.filter { it.isDigit() }.toIntOrNull() ?: 100) * 1.15).toInt()} A",
                goalApplied = "max_penetration: ток +15% для глубины",
                optimizationTips = "Выше ток, ниже скорость, короткий вылет. Следите за прожогом."
            )
            "min_hydrogen" -> base.copy(
                goalApplied = "min_hydrogen: низководородные материалы + сухость",
                optimizationTips = "Низководородные электроды/проволока, сухая поверхность, преднагрев."
            )
            "min_undercut" -> base.copy(
                goalApplied = "min_undercut: контроль скорости и угла",
                optimizationTips = "Снизить скорость на 10-15%, угол горелки 10-15° от вертикали, короткий вылет."
            )
            "max_quality" -> base.copy(
                goalApplied = "max_quality: баланс параметров + чистота",
                optimizationTips = "Чистая поверхность, стабильный газ, импульс при возможности, контроль HI <1.8."
            )
            "pulse_optimized" -> base.copy(
                goalApplied = "pulse_optimized: импульс для контроля",
                pulseNote = "Импульсный режим: peak/background для снижения HI и брызг. Рекомендуется для Al, тонкого, вертикали.",
                optimizationTips = "Настройте pulse frequency и peak current для стабильной ванны."
            )
            else -> base.copy(goalApplied = "none")
        }
    }

    fun diagnose(symptom: String): DiagnosisResult {
        val s = symptom.lowercase()
        return when {
            s.contains("310") || s.contains("порист") || s.contains("porosity") -> DiagnosisResult(
                "Средняя", 88, listOf("Загрязнение поверхности", "Недостаток газа", "Влажность в проволоке"),
                listOf("Расход газа", "Очистка детали", "Сопло", "Сухость проволоки"),
                "Увеличить расход газа, тщательно очистить зону, проверить качество газа и проволоки.",
                listOf("gas-setup", "surface-prep")
            )
            s.contains("crack") || s.contains("трещ") || s.contains("cold crack") || s.contains("hot crack") -> DiagnosisResult(
                "Высокая", 92, listOf("Высокий HI", "Водород", "Быстрое охлаждение", "Высокопрочная сталь"),
                listOf("Преднагрев", "Содержание водорода", "Толщина", "Материал"),
                "Преднагрев, низководородные материалы, медленное охлаждение, контроль HI.",
                listOf("preheat", "weld-params")
            )
            s.contains("undercut") || s.contains("подрез") -> DiagnosisResult(
                "Средняя", 84, listOf("Высокая скорость", "Неправильный угол", "Высокий ток"),
                listOf("Угол горелки", "Скорость", "Ток"),
                "Снизить скорость или ток, угол 10-15°, короткий вылет.",
                emptyList()
            )
            s.contains("106") || s.contains("tcp") -> DiagnosisResult(
                "Низкая", 78, listOf("Неправильный TCP", "Калибровка инструмента"),
                listOf("TCP calibration", "Tool data", "Mastering"),
                "Выполните калибровку TCP на KCP (процедура tcp-calibration).",
                listOf("tcp-calibration")
            )
            s.contains("wire") || s.contains("проволок") || s.contains("feed") -> DiagnosisResult(
                "Средняя", 86, listOf("Заедание подачи", "Неправильный вылет", "Износ роликов"),
                listOf("Подающий механизм", "Давление роликов", "Направляющие"),
                "Проверить подачу, очистить канал, настроить давление роликов.",
                listOf("wire-feed")
            )
            s.contains("284") || s.contains("285") || s.contains("black screen") || s.contains("чёрный экран") -> DiagnosisResult(
                "Средняя", 80, listOf("Проблемы с KCP экраном", "Питание", "Кабель"),
                listOf("Перезагрузка KCP", "Кабели X11", "Питание контроллера"),
                "Проверьте кабели и перезагрузите систему. См. процедуры по пульту.",
                listOf("kcp-basics")
            )
            s.contains("collision") || s.contains("столкновение") -> DiagnosisResult(
                "Высокая", 90, listOf("Неправильная траектория", "Ошибка TCP", "Препятствие"),
                listOf("Программа", "TCP", "Безопасность"),
                "Остановите, проверьте программу и TCP. Используйте T1 режим.",
                listOf("safety", "tcp-calibration")
            )
            s.contains("lack of fusion") || s.contains("непровар") || s.contains("incomplete") -> DiagnosisResult(
                "Средняя", 83, listOf("Низкий ток", "Высокая скорость", "Неправильный угол", "Плохая подготовка"),
                listOf("Ток", "Скорость", "Подготовка кромок", "Угол"),
                "Увеличьте ток или снизьте скорость, правильный угол горелки, чистые кромки.",
                listOf("weld-params", "surface-prep")
            )
            s.contains("burn") || s.contains("прожог") || s.contains("burn-through") -> DiagnosisResult(
                "Средняя", 85, listOf("Высокий ток", "Низкая скорость", "Тонкий металл", "Большой вылет"),
                listOf("Ток", "Скорость", "Толщина", "Вылет"),
                "Снизьте ток или увеличьте скорость. Для тонкого используйте импульс и меньший вылет.",
                listOf("weld-params")
            )
            s.contains("arc blow") || s.contains("магнитное") -> DiagnosisResult(
                "Средняя", 82, listOf("Магнитное поле", "DC на толстом", "Заземление"),
                listOf("Полярность", "Заземление", "Позиция кабеля"),
                "Попробуйте AC или измените расположение кабеля массы. Для SAW особенно актуально.",
                emptyList()
            )
            s.contains("slag") || s.contains("шлак") -> DiagnosisResult(
                "Низкая", 80, listOf("Неправильный угол", "Высокая скорость", "FCAW параметры"),
                listOf("Угол", "Скорость", "Ток"),
                "Оптимизируйте угол горелки и скорость для лучшего выхода шлака.",
                emptyList()
            )
            s.contains("spatter") || s.contains("брызг") -> DiagnosisResult(
                "Низкая", 82, listOf("Неправильный вылет", "Грязный газ", "Высокий ток", "Неправильная полярность"),
                listOf("Вылет", "Газ", "Полярность", "Проволока"),
                "Короткий вылет 10-15 мм, чистый газ, DCEP для стали, импульс.",
                listOf("gas-setup", "weld-params")
            )
            s.contains("overlap") || s.contains("перекрыт") -> DiagnosisResult(
                "Средняя", 78, listOf("Низкая скорость", "Высокий ток", "Неправильный угол"),
                listOf("Скорость", "Ток", "Угол"),
                "Увеличьте скорость или снизьте ток, правильный угол.",
                emptyList()
            )
            s.contains("unstable") || s.contains("нестабильн") || s.contains("erratic") -> DiagnosisResult(
                "Средняя", 85, listOf("Плохая подача", "Загрязнение", "Неправильный вылет", "Износ контактного наконечника"),
                listOf("Подача", "Наконечник", "Вылет", "Чистота"),
                "Проверьте подачу, замените наконечник, очистите зону.",
                listOf("wire-feed")
            )
            else -> DiagnosisResult(
                "Неизвестно", 55, listOf("Общие проблемы дуги, подачи или контроллера"),
                listOf("Параметры", "Газ", "Чистота", "Логи контроллера"),
                "Проверьте основные параметры, чистоту и логи. Уточните симптом или код.",
                emptyList()
            )
        }
    }

    fun search(query: String): List<Procedure> {
        if (query.isBlank()) return emptyList()
        val q = query.lowercase()
        val expanded = synonyms.entries.filter { it.key in q || it.value.any { syn -> syn in q } }
            .flatMap { it.value + it.key }.distinct()
        val terms = (listOf(q) + expanded).distinct()
        return allProcedures.filter { proc ->
            val text = "${proc.title} ${proc.subtitle} ${proc.steps.joinToString { it.title + " " + it.text }}".lowercase()
            terms.any { term -> text.contains(term) }
        }.distinctBy { it.id }.take(25)
    }

    fun nextBestAction(
        completedIds: Set<String>,
        weakCategories: Set<String>,
        lastReviewed: Map<String, Long>,
        streak: Int,
        easeFactors: Map<String, Double>,
        quizHistory: String
    ): String {
        // Priority: weak unfinished, then overdue low-ease, then next new
        val weakProc = allProcedures.firstOrNull { it.category in weakCategories && it.id !in completedIds }
        if (weakProc != null) return "Приоритет: слабая тема — ${weakProc.title}"

        val now = System.currentTimeMillis()
        val overdue = lastReviewed.entries.filter { (id, time) ->
            val ease = easeFactors[id] ?: 2.5
            val intervalDays = (ease * 2).toLong()
            (now - time) > intervalDays * 24 * 60 * 60 * 1000
        }.minByOrNull { lastReviewed[it.key] ?: 0L }
        if (overdue != null) {
            val p = allProcedures.find { it.id == overdue.key }
            if (p != null) return "Повторение по SM-2: ${p.title} (ease ${"%.1f".format(easeFactors[overdue.key] ?: 2.5)})"
        }

        val lowEase = easeFactors.entries.filter { it.value < 2.2 && it.key in completedIds }.minByOrNull { it.value }
        if (lowEase != null) {
            val p = allProcedures.find { it.id == lowEase.key }
            if (p != null) return "Укрепить: низкий ease у ${p.title}"
        }

        val next = allProcedures.firstOrNull { it.id !in completedIds }
        return next?.let { "Следующая новая: ${it.title}" } ?: "Отлично! Все процедуры пройдены. Поддерживайте серию $streak дней и повторяйте слабые."
    }

    fun dailyTip(streak: Int, weakCategories: Set<String>): String {
        val tips = listOf(
            "Для алюминия — импульсный MIG + 100% Ar, короткий вылет 8-12 мм, чистая поверхность без оксида.",
            "Преднагрев критичен для толстой стали, HSLA, invar, maraging и high-strength при цели min_crack или толщине >10-12 мм.",
            "TCP калибровка — основа точности робота. Делайте её перед сменой инструмента, после столкновений и периодически.",
            "Контролируйте HI (обычно <1.5-2.0 кДж/мм) для минимизации искажений, трещин и сенсибилизации в SS.",
            "Для max_penetration: выше ток + ниже скорость + короткий вылет, но риск прожога на тонком металле.",
            "Вертикальная/потолочная: снижайте ток на 15-25%, контролируйте ванну, используйте импульс.",
            "Всегда проверяйте газ, чистоту и вылет перед началом — большинство дефектов от этого.",
            "Для тонкого металла (<3мм) используйте импульс, меньший диаметр проволоки и низкий HI.",
            "Для SS: избегайте чрезмерного HI, используйте подходящий газ (Ar+CO2/O2), контроль коррозии.",
            "Multi-pass: корневой на 65-75% тока, заполняющие на номинале, облицовочный с контролем HI."
        )
        return if (weakCategories.isNotEmpty()) "Совет по слабой теме (${weakCategories.first()}): ${tips.random()}" else tips.random()
    }

    fun related(procedureId: String): List<String> {
        val proc = allProcedures.find { it.id == procedureId } ?: return emptyList()
        return allProcedures.filter { it.category == proc.category && it.id != procedureId }.map { it.id }.take(3)
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weakCategories: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = 5 + completedIds.size / 5
        val boost = if (weakCategories.isNotEmpty()) 2 else 0
        val adjust = if (lastTotal > 0 && lastScore.toDouble() / lastTotal < 0.7) 2 else 0
        return min(12, base + boost + adjust)
    }

    fun generateQuizQuestions(
        completedIds: Set<String>,
        count: Int,
        weakCategories: Set<String>
    ): List<QuizQuestion> {
        val candidates = allProcedures.filter { it.id in completedIds || it.category in weakCategories }.ifEmpty { allProcedures }
        val questions = mutableListOf<QuizQuestion>()
        candidates.shuffled().take(count).forEach { proc ->
            val correct = proc.steps.firstOrNull()?.title ?: "Проверьте процедуру"
            questions.add(
                QuizQuestion(
                    question = "Что является ключевым шагом в «${proc.title}»?",
                    options = listOf(correct, "Игнорировать безопасность", "Сразу AUT без T1", "Пропустить enabling"),
                    correctIndex = 0,
                    procedureId = proc.id
                )
            )
        }
        if (questions.size < count) {
            questions.add(
                QuizQuestion(
                    "Для min_crack на толстой стали рекомендуется?",
                    listOf("Преднагрев + низкий HI", "Максимальный ток", "Без газа", "Высокая скорость"),
                    0,
                    "weld-params"
                )
            )
        }
        return questions.take(count)
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val pct = if (total > 0) (score * 100 / total) else 0
        return "Учебный сертификат WeldGuide Pro\nПройдено процедур: ${completedIds.size}\nСерия: $streak дней\nКвиз: $score/$total ($pct%)\nПродолжайте обучение!"
    }

    fun updateSm2(currentEase: Double, quality: Int): Pair<Double, Double> {
        val q = quality.coerceIn(0, 5)
        val newEase = max(1.3, currentEase + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)))
        return newEase to 1.0
    }
}
