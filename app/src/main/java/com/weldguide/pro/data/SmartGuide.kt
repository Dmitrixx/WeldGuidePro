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
        current = (current * (1.0 + (wireDiaMm - 1.2) * 0.12)).roundToInt()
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
        if (current > 250) travelMmMin *= 0.92

        val hi = (voltage * current * 60.0) / (travelMmMin * 1000.0)

        // Improved multi-factor riskScore
        var risk = 18
        if (thicknessMm > 15 && material.lowercase() in listOf("steel", "hsla", "carbon", "maraging", "high_strength")) risk += 35
        if (material.lowercase() in listOf("aluminum", "titanium", "magnesium", "al")) risk += 22
        if (material.lowercase() in listOf("invar", "superalloy", "inconel", "hastelloy")) risk += 28
        if (hi > 2.2) risk += 30 else if (hi > 1.8) risk += 18 else if (hi > 1.5) risk += 8
        if (position.lowercase() in listOf("overhead", "vertical")) risk += 15
        if (jointType.lowercase() == "fillet" && thicknessMm > 8) risk += 8
        if (process.uppercase() == "FCAW" && position.lowercase() != "flat") risk += 6
        risk = max(10, min(95, risk))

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
            if (jointType.lowercase() == "fillet") append("Угловой шов: следите за равномерным катетом и проплавлением корня. ")
            if (risk > 55) append("Повышенный riskScore — рассмотрите multi-pass или pulse. ")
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
        val cur = base.currentA.filter { it.isDigit() }.toIntOrNull() ?: 100
        return when (goal.lowercase()) {
            "min_hi" -> base.copy(
                currentA = "${(cur * 0.82).toInt()} A",
                goalApplied = "min_HI: ток -18% для минимального тепловложения",
                optimizationTips = "Ниже ток + выше скорость + импульс. Контроль искажений.",
                riskScore = max(10, base.riskScore - 12)
            )
            "max_speed" -> base.copy(
                goalApplied = "max_speed: акцент на скорость при стабильной дуги",
                optimizationTips = "+15-25% скорости, следите за проплавлением и подрезом.",
                riskScore = min(95, base.riskScore + 5)
            )
            "min_spatter" -> base.copy(
                goalApplied = "min_spatter: чистый газ + короткий вылет",
                optimizationTips = "Сухой газ, вылет 10-12 мм, правильная полярность, чистая проволока.",
                riskScore = max(10, base.riskScore - 8)
            )
            "root_pass" -> base.copy(
                currentA = "${(cur * 0.72).toInt()} A",
                goalApplied = "root_pass: ток -28% для корневого прохода",
                multiPassNote = "Корень отдельно с низким током, затем заполняющие на базе.",
                riskScore = max(10, base.riskScore - 10)
            )
            "min_distortion" -> base.copy(
                goalApplied = "min_distortion: низкий HI + последовательность",
                optimizationTips = "Симметричная сварка, зажимы, низкий HI, импульс.",
                riskScore = max(10, base.riskScore - 15)
            )
            "min_porosity" -> base.copy(
                goalApplied = "min_porosity: максимальная чистота и защита газом",
                optimizationTips = "Очистка, сухой газ, защита от сквозняка, проверка сопла.",
                riskScore = max(10, base.riskScore - 6)
            )
            "min_crack" -> base.copy(
                goalApplied = "min_crack: преднагрев + низкий HI + контроль водорода",
                preheatNote = base.preheatNote.ifBlank { "Преднагрев 150°C+, медленное охлаждение, низководородные материалы." },
                optimizationTips = "Избегайте водорода, преднагрев, низкий HI, контроль скорости охлаждения.",
                riskScore = max(10, base.riskScore - 10)
            )
            "max_penetration" -> base.copy(
                currentA = "${(cur * 1.15).toInt()} A",
                goalApplied = "max_penetration: ток +15% для глубины",
                optimizationTips = "Выше ток, ниже скорость, короткий вылет. Следите за прожогом.",
                riskScore = min(95, base.riskScore + 12)
            )
            "min_hydrogen" -> base.copy(
                goalApplied = "min_hydrogen: низководородные материалы + сухость",
                optimizationTips = "Низководородные электроды/проволока, сухая поверхность, преднагрев.",
                riskScore = max(10, base.riskScore - 8)
            )
            "min_undercut" -> base.copy(
                goalApplied = "min_undercut: контроль скорости и угла",
                optimizationTips = "Снизить скорость на 10-15%, угол горелки 10-15° от вертикали, короткий вылет.",
                riskScore = max(10, base.riskScore - 7)
            )
            "max_quality" -> base.copy(
                goalApplied = "max_quality: баланс параметров + чистота",
                optimizationTips = "Чистая поверхность, стабильный газ, импульс при возможности, контроль HI <1.8.",
                riskScore = max(10, base.riskScore - 10)
            )
            "pulse_optimized" -> base.copy(
                goalApplied = "pulse_optimized: импульс для контроля",
                pulseNote = "Импульсный режим: peak/background для снижения HI и брызг. Рекомендуется для Al, тонкого, вертикали.",
                optimizationTips = "Настройте pulse frequency и peak current для стабильной ванны.",
                riskScore = max(10, base.riskScore - 9)
            )
            "min_burnthrough" -> base.copy(
                currentA = "${(cur * 0.78).toInt()} A",
                goalApplied = "min_burnthrough: ток -22% + выше скорость для тонкого/риска прожога",
                optimizationTips = "Снизить ток, увеличить скорость, короткий вылет, импульс. Критично для <3 мм и Al.",
                riskScore = max(10, base.riskScore - 14),
                predictiveTips = base.predictiveTips + " Цель min_burnthrough активна — контролируйте ванну."
            )
            "max_efficiency" -> base.copy(
                goalApplied = "max_efficiency: оптимальный баланс deposition rate и HI",
                optimizationTips = "Выбрать правильный диаметр проволоки, стабильный WFS, минимальный excess stick-out, pulse при возможности.",
                efficiencyNote = "Цель max_efficiency: стремиться к 85-92% арковой эффективности при стабильной ванне.",
                riskScore = max(10, base.riskScore - 5)
            )
            "adaptive_risk" -> {
                val adj = when {
                    base.riskScore > 60 -> 0.80
                    base.riskScore > 40 -> 0.90
                    else -> 1.05
                }
                base.copy(
                    currentA = "${(cur * adj).toInt()} A",
                    goalApplied = "adaptive_risk: ток скорректирован по riskScore (${base.riskScore})",
                    optimizationTips = if (base.riskScore > 50) "Снижен ток из-за высокого риска. Рассмотрите multi-pass/pulse." else "Риск умеренный — можно слегка повысить deposition.",
                    riskScore = max(10, (base.riskScore * 0.85).toInt())
                )
            }
            "clean_weld" -> base.copy(
                goalApplied = "clean_weld: минимальные брызги + пористость + подрез",
                optimizationTips = "Чистая поверхность, сухой газ 18-22 л/мин, вылет 10-12 мм, стабильный угол, импульс, правильная полярность.",
                riskScore = max(10, base.riskScore - 11),
                pulseNote = base.pulseNote.ifBlank { "Импульс рекомендуется для clean_weld." }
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
            s.contains("wire") || s.contains("проволок") || s.contains("feed") || s.contains("birdnest") || s.contains("burnback") -> DiagnosisResult(
                "Средняя", 86, listOf("Неправильный вылет", "Засорение сопла", "Неверный WFS", "Проблема с приводом"),
                listOf("Вылет", "Сопло", "Ролики подачи", "Натяжение"),
                "Проверить вылет 10-15 мм, очистить сопло, настроить натяжение и WFS.",
                listOf("wire-feed")
            )
            s.contains("lack of fusion") || s.contains("непровар") || s.contains("lof") || s.contains("непроплав") -> DiagnosisResult(
                "Высокая", 90, listOf("Низкий ток", "Высокая скорость", "Неправильный угол", "Загрязнение"),
                listOf("Ток", "Скорость", "Угол", "Очистка"),
                "Повысить ток, снизить скорость, правильный угол, очистить кромки.",
                listOf("weld-params", "surface-prep")
            )
            s.contains("spatter") || s.contains("брызг") -> DiagnosisResult(
                "Низкая", 82, listOf("Высокий ток/напряжение", "Длинный вылет", "Влажный газ", "Неправильная полярность"),
                listOf("Параметры", "Вылет", "Газ", "Полярность"),
                "Скорректировать параметры, короткий вылет, сухой газ, DCEP.",
                emptyList()
            )
            s.contains("distortion") || s.contains("искаж") || s.contains("warpage") || s.contains("деформ") -> DiagnosisResult(
                "Средняя", 85, listOf("Высокий HI", "Несимметричная сварка", "Отсутствие зажимов"),
                listOf("HI", "Последовательность", "Зажимы", "Multi-pass"),
                "Снизить HI, симметричная сварка, зажимы, multi-pass, импульс.",
                listOf("weld-params")
            )
            s.contains("burn-through") || s.contains("burn through") || s.contains("прожог") || s.contains("melt-through") -> DiagnosisResult(
                "Высокая", 91, listOf("Слишком высокий ток", "Низкая скорость", "Тонкий металл"),
                listOf("Ток", "Скорость", "Толщина", "Вылет"),
                "Снизить ток, увеличить скорость, импульс, короткий вылет. Цель min_burnthrough.",
                listOf("weld-params")
            )
            s.contains("slag") || s.contains("шлак") -> DiagnosisResult(
                "Средняя", 83, listOf("Неправильная техника", "Высокая скорость", "Недостаточная очистка между проходами"),
                listOf("Техника", "Очистка", "Скорость"),
                "Правильный угол, очистка между проходами, контроль скорости.",
                emptyList()
            )
            s.contains("unstable arc") || s.contains("erratic") || s.contains("нестабиль") -> DiagnosisResult(
                "Средняя", 80, listOf("Проблема с газом", "Вылет", "Контактный наконечник", "Загрязнение"),
                listOf("Газ", "Вылет", "Наконечник", "Поверхность"),
                "Проверить расход газа, вылет, заменить наконечник, очистить.",
                listOf("gas-setup")
            )
            s.contains("overlap") || s.contains("перекрыт") -> DiagnosisResult(
                "Средняя", 81, listOf("Низкий ток", "Высокая скорость", "Неправильный угол"),
                listOf("Ток", "Скорость", "Угол"),
                "Повысить ток, снизить скорость, правильный угол горелки.",
                emptyList()
            )
            s.contains("284") || s.contains("285") || s.contains("286") || s.contains("encoder") || s.contains("battery") -> DiagnosisResult(
                "Высокая", 87, listOf("Разряженная батарея энкодера", "Обрыв кабеля", "Проблема mastering"),
                listOf("Батарея", "Кабель", "Mastering"),
                "Заменить батарею энкодера, проверить кабель, выполнить mastering.",
                listOf("mastering", "safety")
            )
            s.contains("314") || s.contains("safety") || s.contains("безопасность") -> DiagnosisResult(
                "Критическая", 95, listOf("Разрыв safety circuit", "Кнопка E-Stop", "Проблема с дверями/замками"),
                listOf("E-Stop", "Safety circuit", "Двери", "Перезапуск"),
                "Проверить все safety-цепи, E-Stop, двери. Не игнорировать.",
                listOf("safety")
            )
            s.contains("collision") || s.contains("столкнов") -> DiagnosisResult(
                "Высокая", 89, listOf("Неправильная программа", "TCP", "Рабочая зона"),
                listOf("Программа", "TCP", "Зоны"),
                "Проверить траекторию, TCP, working areas, soft limits.",
                listOf("tcp-calibration", "program")
            )
            s.contains("black screen") || s.contains("чёрный") || s.contains("black") -> DiagnosisResult(
                "Средняя", 75, listOf("Питание", "Кабель", "Перезагрузка KCP"),
                listOf("Питание", "Кабель", "Перезагрузка"),
                "Проверить питание и кабель KCP, перезагрузить.",
                emptyList()
            )
            s.contains("arc blow") || s.contains("дуговое") -> DiagnosisResult(
                "Средняя", 79, listOf("Магнитные поля", "Заземление", "Позиция"),
                listOf("Заземление", "Позиция", "Полярность"),
                "Изменить положение заземления, угол, иногда полярность.",
                emptyList()
            )
            else -> DiagnosisResult(
                "Неизвестно", 40, listOf("Недостаточно данных"),
                listOf("Уточнить симптом или код", "Проверить логи"),
                "Опишите симптом подробнее или укажите код ошибки KUKA.",
                emptyList()
            )
        }
    }

    fun search(query: String): List<Procedure> {
        if (query.isBlank()) return emptyList()
        val q = query.lowercase().trim()
        val expanded = synonyms.flatMap { (k, v) -> if (q.contains(k) || v.any { q.contains(it) }) v + k else emptyList() }.toSet() + q
        return allProcedures
            .map { proc ->
                val score = when {
                    proc.id.contains(q) || proc.title.lowercase().contains(q) -> 100
                    proc.subtitle.lowercase().contains(q) -> 70
                    proc.steps.any { it.lowercase().contains(q) } -> 50
                    expanded.any { e -> proc.title.lowercase().contains(e) || proc.subtitle.lowercase().contains(e) || proc.steps.any { it.lowercase().contains(e) } } -> 40
                    else -> 0
                }
                proc to score
            }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .map { it.first }
    }

    fun nextBestAction(
        completed: Set<String>,
        weak: Set<String>,
        lastReviewed: Map<String, Long>,
        streak: Int,
        ease: Map<String, Double>,
        quizHistory: List<Pair<Int, Int>>
    ): String {
        val due = allProcedures.filter { p ->
            val last = lastReviewed[p.id] ?: 0L
            val ef = ease[p.id] ?: 2.5
            val interval = (ef * 1.5).roundToInt().coerceAtLeast(1)
            val today = java.time.LocalDate.now().toEpochDay()
            today - last >= interval || p.id !in completed
        }.take(3)
        if (weak.isNotEmpty()) return "Слабые категории: ${weak.joinToString()}. Рекомендуется квиз или повтор: ${due.firstOrNull()?.title ?: "любая процедура"}."
        if (due.isNotEmpty()) return "Следующее действие: ${due.joinToString { it.title }}. Серия $streak дней."
        if (quizHistory.isNotEmpty() && quizHistory.last().first < quizHistory.last().second * 0.7) return "Последний квиз слабый — повторите слабые темы."
        return "Отличный прогресс! Продолжайте серию ($streak). Выберите любую процедуру или квиз."
    }

    fun dailyTip(streak: Int, weak: Set<String>): String {
        val tips = listOf(
            "Всегда проверяйте TCP перед ответственной программой.",
            "Короткий вылет снижает брызги и улучшает стабильность дуги.",
            "Для тонкого металла (<3 мм) используйте импульс и цель min_burnthrough.",
            "Преднагрев критичен для HSLA и толстого углеродистого.",
            "Симметричная последовательность сварки минимизирует искажения.",
            "Очистка кромок — половина успеха против пористости.",
            "На KCP2 всегда проверяйте safety status перед Start.",
            "Mastering после замены батареи энкодера обязателен.",
            "Для Al — 100% Ar и чистая поверхность (оксид мешает).",
            "Multi-pass: корень на 65-75% тока.",
            "RiskScore >60 — снизьте HI или перейдите на multi-pass.",
            "Цель clean_weld: сухой газ + короткий вылет + импульс."
        )
        if (weak.isNotEmpty()) return "Фокус на слабых: ${weak.first()}. ${tips.random()}"
        return if (streak > 5) "Серия $streak! ${tips.random()}" else tips.random()
    }

    fun updateSm2(ease: Double, quality: Int): Pair<Double, Int> {
        // quality 0-5 (SM-2 style)
        val q = quality.coerceIn(0, 5)
        var ef = ease
        ef = ef + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))
        ef = ef.coerceIn(1.3, 2.8)
        val interval = when {
            q < 3 -> 1
            else -> (ef * (if (q == 5) 2.2 else 1.6)).roundToInt().coerceAtLeast(1)
        }
        return ef to interval
    }

    fun generateQuiz(count: Int = 5, weak: Set<String> = emptySet()): List<QuizQuestion> {
        val pool = allProcedures.shuffled()
        val focused = if (weak.isNotEmpty()) pool.filter { it.category in weak || it.id in weak } + pool else pool
        return focused.take(count * 2).mapNotNull { proc ->
            if (proc.steps.isEmpty()) return@mapNotNull null
            val correct = proc.steps.random()
            val wrongs = allProcedures.flatMap { it.steps }.filter { it != correct }.shuffled().take(3)
            if (wrongs.size < 3) return@mapNotNull null
            val opts = (wrongs + correct).shuffled()
            QuizQuestion(
                question = "Какой шаг относится к «${proc.title}»?",
                options = opts,
                correctIndex = opts.indexOf(correct),
                procedureId = proc.id
            )
        }.take(count)
    }
}
