package com.weldguide.pro.data

import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.math.*
import kotlin.random.Random

/**
 * SmartGuide — максимально умный экспертный модуль WeldGuide Pro.
 * Все расчёты ориентировочные / учебные. Сверяйте с WPS / AWS D1.1 / ISO 15614 / EN 1011.
 * Непрерывно улучшается AI (v2026.11.17 — adaptive HI, t8/5 estimate, expanded materials & diagnostics, real quiz gen).
 */
object SmartGuide {

    data class Material(
        val id: String, val nameRu: String, val nameEn: String, val group: String,
        val ceBase: Double = 0.0, val preheatNote: String = "",
        val ampFactorMig: Double = 40.0, val ampFactorTig: Double = 30.0, val ampFactorFcaw: Double = 38.0,
        val densityGcm3: Double = 7.85, val thermalConductivity: Double = 50.0 // relative for t8/5
    )
    data class ProcessInfo(val id: String, val name: String, val efficiency: Double, val polarity: String, val typicalGas: String)
    data class WeldRecommendation(
        val currentA: Int, val voltageV: Double, val wireFeedMpm: Double? = null,
        val travelSpeedCmMin: Int, val heatInputKjMm: Double, val gasFlowLpm: Int,
        val stickOutMm: String, val polarity: String, val notes: List<String>,
        val riskScore: Int, val confidence: Int, val preheatNote: String,
        val optimalHiRange: String, val multiPassAdvice: String,
        val suggestedPasses: Int = 1, val preheatTempC: Int = 0,
        val estimatedT85s: Double = 0.0, // estimated cooling time t8/5 in seconds
        val interpassMaxC: Int = 150
    )
    data class DiagnosisResult(
        val defect: String, val severity: String, val probableCauses: List<String>,
        val checklist: List<String>, val relatedProcedureIds: List<String>, val tip: String
    )
    data class QuizQuestion(val procedureId: String, val question: String, val options: List<String>, val correctIndex: Int)
    data class CalcEntry(
        val timestamp: LocalDateTime, val materialId: String, val thickness: Double,
        val process: String, val hi: Double, val risk: Int, val note: String = ""
    )

    val materials = listOf(
        Material("s235", "S235 / Ст3", "Mild steel", "carbon", 0.35, "Обычно без подогрева при t < 20 мм", densityGcm3 = 7.85),
        Material("s355", "S355", "Structural steel", "carbon", 0.42, "Подогрев 50–100 °C при t > 20 мм или CE > 0.4"),
        Material("s460", "S460", "High-strength", "carbon", 0.48, "Подогрев 100–150 °C, контроль t8/5"),
        Material("s690", "S690QL", "High-strength QT", "carbon", 0.55, "Строгий контроль t8/5 5–20 с, подогрев по CE", 38.0, 28.0, 36.0),
        Material("304", "AISI 304 / 08Х18Н10", "Austenitic SS", "stainless", 0.0, "Без подогрева, низкий HI, межслой ≤ 150 °C", 35.0, 28.0, 36.0, 8.0, 15.0),
        Material("316", "AISI 316", "Mo stainless", "stainless", 0.0, "Низкий HI, контроль межслойной температуры", 35.0, 28.0, 36.0, 8.0, 15.0),
        Material("duplex", "2205 / S32205", "Duplex", "duplex", 0.0, "Строгий контроль t8/5 5–15 с, без перегрева", 38.0, 30.0, 37.0, 7.8, 20.0),
        Material("cast", "Чугун (серый)", "Cast iron", "cast", 0.0, "Обязательный подогрев 200–400 °C, никелевые прутки", 25.0, 22.0, 28.0, 7.2, 40.0),
        Material("nickel", "Inconel / Ni-сплавы", "Nickel alloy", "nickel", 0.0, "Низкий HI, чистая зона", 30.0, 25.0, 32.0, 8.4, 12.0),
        Material("al", "Алюминий 5xxx/6xxx", "Aluminum", "aluminum", 0.0, "Предварительная очистка, AC TIG или MIG-пульc", 45.0, 35.0, 0.0, 2.7, 200.0),
        Material("al5083", "Al 5083", "Marine aluminum", "aluminum", 0.0, "Особая очистка, импульс обязателен", 48.0, 36.0, 0.0, 2.66, 120.0),
        Material("mg", "Магний", "Magnesium", "magnesium", 0.0, "Очень низкий HI, специальный газ", 28.0, 22.0, 0.0, 1.8, 150.0),
        Material("ti", "Титан Grade 2/5", "Titanium", "titanium", 0.0, "Полная газовая защита, низкий HI", 32.0, 25.0, 0.0, 4.5, 20.0)
    )
    val processes = listOf(
        ProcessInfo("mig", "MIG / GMAW", 0.8, "DCEP", "Ar + 15–25% CO₂"),
        ProcessInfo("tig", "TIG / GTAW", 0.6, "DCEN (сталь) / AC (Al)", "Ar 99.99%"),
        ProcessInfo("fcaw", "FCAW", 0.8, "DCEP", "Самозащитная или CO₂"),
        ProcessInfo("mma", "MMA / SMAW", 0.8, "DCEP / AC", "—")
    )

    private fun calculatePreheatTemp(mat: Material, thickness: Double, hi: Double): Int {
        if (mat.group in listOf("stainless", "duplex", "aluminum", "magnesium", "titanium")) return 0
        if (mat.group == "cast") return if (thickness > 10) 250 else 150
        val ce = mat.ceBase
        var temp = 0
        if (ce > 0.40 && thickness > 12) temp = 50
        if (ce > 0.45 && thickness > 15) temp = 100
        if (ce > 0.50 || thickness > 25) temp = 150
        if (ce > 0.55) temp = maxOf(temp, 100)
        if (hi > 2.5) temp += 25
        if (hi > 3.0) temp += 25
        return temp.coerceIn(0, 250)
    }

    private fun suggestPassCount(thickness: Double, processId: String, multiPass: Boolean): Int {
        if (!multiPass && thickness <= 6) return 1
        val base = when {
            thickness <= 8 -> 2
            thickness <= 12 -> 3
            thickness <= 20 -> 4
            else -> (thickness / 4.5).roundToInt().coerceIn(4, 10)
        }
        return if (processId == "tig") (base * 1.2).roundToInt() else base
    }

    /** Rough estimate of t8/5 (s) based on HI, thickness, material conductivity. Educational only. */
    private fun estimateT85(hi: Double, thickness: Double, mat: Material): Double {
        val conductivityFactor = (mat.thermalConductivity / 50.0).coerceIn(0.3, 4.0)
        val base = (hi * 12.0 / conductivityFactor) * (thickness / 10.0).pow(0.5)
        return base.coerceIn(1.0, 60.0).let { (it * 10).roundToInt() / 10.0 }
    }

    fun recommendParameters(
        thicknessMm: Double, processId: String = "mig", materialId: String = "s235",
        position: String = "PA", jointType: String = "butt", wireDiaMm: Double = 1.2, multiPass: Boolean = false
    ): WeldRecommendation {
        val mat = materials.find { it.id == materialId } ?: materials.first()
        val proc = processes.find { it.id == processId } ?: processes.first()
        val ampFactor = when (processId) {
            "tig" -> mat.ampFactorTig; "fcaw" -> mat.ampFactorFcaw; "mma" -> mat.ampFactorMig * 0.9; else -> mat.ampFactorMig
        }
        var current = (thicknessMm * ampFactor).roundToInt()
        when (position) {
            "PF", "PG" -> current = (current * 0.82).roundToInt()
            "PE", "PD" -> current = (current * 0.78).roundToInt()
            "PC" -> current = (current * 0.88).roundToInt()
        }
        if (jointType == "fillet") current = (current * 0.93).roundToInt()
        if (jointType == "lap") current = (current * 0.90).roundToInt()
        if (mat.group == "aluminum" && processId == "mig") current = (current * 1.12).roundToInt()
        if (mat.group == "titanium") current = (current * 0.85).roundToInt()
        current = current.coerceIn(40, 480)
        val voltage = when {
            processId == "tig" -> 11.5 + current * 0.035
            processId == "mma" -> 19.5 + current * 0.038
            mat.group == "aluminum" -> 17.5 + current * 0.038
            else -> 15.5 + current * 0.048 + (wireDiaMm - 1.0) * 1.8
        }.let { (it * 10).roundToInt() / 10.0 }
        var travel = when { thicknessMm < 3 -> 38; thicknessMm < 6 -> 30; thicknessMm < 12 -> 24; else -> 20 }
        if (position in listOf("PF", "PG", "PE")) travel = (travel * 0.72).roundToInt()
        if (multiPass) travel = (travel * 1.08).roundToInt()
        if (mat.group == "duplex" || mat.group == "titanium") travel = (travel * 1.15).roundToInt() // lower HI
        val k = proc.efficiency
        val hi = (voltage * current * 60.0 * k) / (travel * 10.0 * 1000.0)
        val gasFlow = when (processId) {
            "tig" -> if (thicknessMm < 4) 8 else 12
            "mig", "fcaw" -> if (wireDiaMm <= 1.0) 12 else if (mat.group == "aluminum") 18 else 15
            else -> 0
        }
        val stickOut = when (processId) {
            "mig", "fcaw" -> when { wireDiaMm <= 1.0 -> "10–15 мм"; wireDiaMm <= 1.2 -> "12–18 мм"; else -> "15–22 мм" }
            "tig" -> "электрод 2–4 мм, дуга 1–3 мм"; else -> "—"
        }
        val notes = mutableListOf("Ориентировочные стартовые параметры. Корректируйте по реальному шву и WPS.")
        if (mat.group == "stainless" || mat.group == "duplex") notes += "Нержавейка/дуплекс: минимизируйте HI, контролируйте межслой ≤ ${if (mat.group == "duplex") 150 else 150} °C."
        if (mat.group == "cast") notes += "Чугун: никелевые прутки, медленное охлаждение, песочная подушка."
        if (mat.group == "aluminum") notes += "Алюминий: используйте импульсный MIG или AC TIG, тщательная очистка оксида, чистый газ."
        if (mat.group == "titanium") notes += "Титан: trailing shield обязателен, полная защита от воздуха."
        if (position in listOf("PF", "PG", "PE", "PD")) notes += "Положение $position: снижены ток и скорость, короткие валики."
        if (multiPass) notes += "Многопроходная: очищайте между проходами, контролируйте межслойную температуру."
        notes += "Полярность: ${proc.polarity}. Газ: ${proc.typicalGas}."
        val risk = calculateOverallRisk(mat, thicknessMm, hi, position, multiPass)
        val confidence = when {
            thicknessMm in 2.0..20.0 && processId in listOf("mig", "tig") && mat.group != "titanium" -> 92
            thicknessMm in 1.0..30.0 -> 82; else -> 68
        }.coerceAtMost(96)
        val optimalHi = when (mat.group) {
            "duplex" -> "0.5–1.5 кДж/мм (жёсткий t8/5)"
            "stainless" -> "0.6–1.8 кДж/мм"
            "aluminum" -> "0.4–1.2 кДж/мм"
            "titanium" -> "0.3–1.0 кДж/мм"
            "s690" -> "0.7–1.6 кДж/мм"
            else -> "0.8–2.5 кДж/мм"
        }
        val passes = suggestPassCount(thicknessMm, processId, multiPass)
        val multiAdvice = if (passes > 1)
            "Рекомендуется $passes проходов. Корень — меньший ток (–15–20%), заполнение — номинал, облицовка — чуть выше. Контроль межслой."
        else "Однопроходная возможна при хорошем доступе и правильной разделке."
        val preheatT = calculatePreheatTemp(mat, thicknessMm, hi)
        val preheatNote = if (preheatT > 0) "Рекомендуемый подогрев ≈ $preheatT °C. ${mat.preheatNote}" else mat.preheatNote.ifBlank { "См. EN 1011 / паспорт материала" }
        val t85 = estimateT85(hi, thicknessMm, mat)
        val interpass = when (mat.group) {
            "stainless", "duplex" -> 150
            "titanium" -> 100
            "aluminum" -> 80
            else -> 250
        }
        if (t85 > 15 && mat.group in listOf("duplex", "s690")) notes += "t8/5 ≈ $t85 с — может быть высоким для этого материала."
        return WeldRecommendation(
            currentA = current, voltageV = voltage,
            wireFeedMpm = if (processId in listOf("mig", "fcaw")) wireFeedSpeed(current, wireDiaMm) else null,
            travelSpeedCmMin = travel, heatInputKjMm = (hi * 100).roundToInt() / 100.0,
            gasFlowLpm = gasFlow, stickOutMm = stickOut, polarity = proc.polarity,
            notes = notes, riskScore = risk, confidence = confidence,
            preheatNote = preheatNote,
            optimalHiRange = optimalHi, multiPassAdvice = multiAdvice,
            suggestedPasses = passes, preheatTempC = preheatT,
            estimatedT85s = t85, interpassMaxC = interpass
        )
    }

    fun wireFeedSpeed(currentA: Int, wireDiaMm: Double): Double {
        val factor = when { wireDiaMm <= 0.8 -> 0.072; wireDiaMm <= 1.0 -> 0.056; wireDiaMm <= 1.2 -> 0.046; else -> 0.036 }
        return ((currentA * factor) * 10).roundToInt() / 10.0
    }
    fun depositionRate(currentA: Int, wireDiaMm: Double, efficiency: Double = 0.95): Double {
        val area = PI * (wireDiaMm / 2).pow(2)
        val wfs = wireFeedSpeed(currentA, wireDiaMm) * 1000 / 60
        return (area * wfs * 0.00785 * 3.6 * efficiency * 10).roundToInt() / 10.0
    }
    fun estimateFillerConsumption(lengthM: Double, throatMm: Double, jointType: String = "fillet", passes: Int = 1, density: Double = 7.85): Double {
        val areaMm2 = if (jointType == "fillet") 0.5 * throatMm * throatMm else throatMm * throatMm * 0.65
        val volCm3 = areaMm2 * lengthM * 10 * passes / 1000.0
        return (volCm3 * density * 1.12 * 10).roundToInt() / 10.0
    }
    fun calculateOverallRisk(mat: Material, thickness: Double, hi: Double, position: String, multiPass: Boolean): Int {
        var score = 18
        if (mat.ceBase > 0.4) score += 14; if (mat.ceBase > 0.45) score += 9; if (mat.ceBase > 0.5) score += 8
        if (thickness > 25) score += 14 else if (thickness > 15) score += 7
        if (hi > 2.5) score += 11 else if (hi > 2.0) score += 5
        if (hi < 0.5 && mat.group != "aluminum") score += 7
        if (position in listOf("PE", "PD", "PG")) score += 11
        if (mat.group in listOf("cast", "duplex", "magnesium", "titanium")) score += 16
        if (multiPass && mat.group == "duplex") score += 4
        if (mat.group == "aluminum" && hi > 1.5) score += 9
        if (mat.group == "s690" && hi > 1.8) score += 10
        return score.coerceIn(5, 95)
    }

    private val defectDb = listOf(
        Triple(listOf("пористость", "поры", "porosity"), DiagnosisResult("Пористость", "medium",
            listOf("Загрязнение / масла", "Недостаточный газ или сквозняк", "Влажные электроды", "Длинный stick-out", "Загрязнённая проволока"),
            listOf("Очистить зону", "Проверить расход и шланг", "Увеличить расход при сквозняке", "Укоротить вылет", "Проверить чистоту газа"),
            listOf("welding", "diagnostics"), "Чаще всего — газ или загрязнение.")),
        Triple(listOf("подрез", "undercut"), DiagnosisResult("Подрез (undercut)", "medium",
            listOf("Высокая скорость", "Избыточный ток", "Неправильный угол", "Длинная дуга", "Плохое позиционирование"),
            listOf("Снизить ток 5–10%", "Уменьшить скорость", "Угол 5–15°", "Укоротить дугу"),
            listOf("welding"), "Концентратор напряжений — исправляйте.")),
        Triple(listOf("брызги", "spatter"), DiagnosisResult("Брызги", "low",
            listOf("Неправильные U/I", "Грязная проволока", "Неподходящий газ", "Большой stick-out", "Нестабильная дуга"),
            listOf("Подстроить напряжение", "Очистить", "Проверить газ", "Оптимизировать вылет"),
            listOf("welding"), "На MIG помогает коррекция U и чистота.")),
        Triple(listOf("непровар", "incomplete fusion", "fusion"), DiagnosisResult("Непровар", "high",
            listOf("Низкий ток", "Высокая скорость", "Плохая разделка", "Смещение электрода", "Неправильный угол"),
            listOf("Увеличить ток / снизить скорость", "Проверить разделку", "Держать дугу в центре", "Улучшить доступ"),
            listOf("welding", "program"), "Критический дефект — вырубка и переварка.")),
        Triple(listOf("шлак", "slag"), DiagnosisResult("Шлаковые включения", "medium",
            listOf("Плохая очистка между проходами", "Неправильный угол", "Вязкий шлак", "Слишком высокая скорость"),
            listOf("Тщательно удалять шлак", "Правильный угол", "Подходящий электрод", "Снизить скорость на корне"),
            listOf("welding"), "Дисциплина очистки.")),
        Triple(listOf("деформация", "distortion", "коробление"), DiagnosisResult("Деформация", "medium",
            listOf("Избыточный HI", "Несимметричная последовательность", "Нет прихваток", "Свободное охлаждение"),
            listOf("Снизить HI", "Симметричная сварка", "Жёсткая фиксация", "Прихватки каждые 100–150 мм"),
            listOf("welding"), "Профилактика важнее правки.")),
        Triple(listOf("дуга", "arc blow"), DiagnosisResult("Магнитное дутьё", "medium",
            listOf("Намагниченность", "Положение обратного кабеля", "Узкое пространство", "DC на намагниченной детали"),
            listOf("Переставить массу", "Размагнитить", "Изменить направление", "AC при возможности"),
            listOf("welding", "diagnostics"), "Часто решается перестановкой массы.")),
        Triple(listOf("прилипание", "wire stick", "залипание", "stick"), DiagnosisResult("Залипание", "low",
            listOf("Низкое напряжение", "Медленный старт", "Грязный наконечник", "Неправильный stick-out"),
            listOf("Поднять U", "Проверить soft start", "Заменить наконечник", "Оптимизировать вылет"),
            listOf("welding"), "На MIG: +1–2 В или чистый наконечник.")),
        Triple(listOf("трещина", "crack", "холодная", "hot crack"), DiagnosisResult("Трещины", "high",
            listOf("Высокий CE / HI", "Быстрое охлаждение", "Высокие напряжения", "Неправильный присадочный", "Загрязнения"),
            listOf("Подогрев и медленное охлаждение", "Снизить HI", "Правильный filler", "Контроль межслой"),
            listOf("welding", "diagnostics"), "Для высокопрочных — строгий контроль теплового цикла.")),
        Triple(listOf("прожог", "burn through", "проплавление"), DiagnosisResult("Прожог", "medium",
            listOf("Слишком высокий ток", "Медленная скорость", "Тонкий материал", "Плохой зазор"),
            listOf("Снизить ток", "Увеличить скорость", "Использовать backing", "Уменьшить зазор"),
            listOf("welding"), "На тонком металле — импульс или TIG.")),
        Triple(listOf("310", "safety"), DiagnosisResult("Ошибка 310 — Safety circuit", "critical",
            listOf("Разомкнута цепь безопасности", "E-STOP", "Ограждения", "Enabling"),
            listOf("Проверить E-STOP", "Концевики ограждений", "Enabling", "Сбросить и проверить цепь"),
            listOf("diagnostics", "recovery"), "Не обходите защиту.")),
        Triple(listOf("106", "mastering"), DiagnosisResult("106 — Mastering required", "high",
            listOf("Потеряна привязка осей", "Замена двигателя", "Сбой батареи энкодера"),
            listOf("Выполнить mastering", "Проверить батареи", "Проверить TCP после"),
            listOf("diagnostics", "orientation", "position"), "Обязательная процедура.")),
        Triple(listOf("314", "encoder", "батарея", "battery"), DiagnosisResult("314 — Encoder battery / cable", "high",
            listOf("Разряжена батарея энкодера", "Обрыв кабеля", "Повреждение разъёма"),
            listOf("Заменить батарею по инструкции", "Проверить кабель", "Возможен mastering"),
            listOf("diagnostics", "drives"), "Меняйте батареи планово.")),
        Triple(listOf("101", "drive", "привод"), DiagnosisResult("101 — Drive fault", "high",
            listOf("Перегрузка привода", "Ошибка тормоза", "Проблема с кабелем"),
            listOf("Проверить сообщения привода", "Сбросить ошибку", "Проверить механику"),
            listOf("diagnostics", "drives"), "Смотрите детальный код привода."))
    )

    fun diagnose(input: String): List<DiagnosisResult> {
        val q = input.lowercase().trim()
        if (q.isBlank()) return emptyList()
        val results = defectDb.filter { (kw, _) -> kw.any { q.contains(it) } }.map { it.second }
        return if (results.isEmpty()) listOf(DiagnosisResult("Неоднозначный симптом", "low",
            listOf("Недостаточно данных"), listOf("Уточните код KUKA или вид дефекта"),
            listOf("diagnostics"), "Опишите код или внешний вид шва подробнее.")) else results.take(4)
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Перед AUT всегда проверяйте зону и ограждения. Enabling в AUT не работает.",
            "t8/5 критичен для дуплекса и высокопрочных сталей — контролируйте тепловой цикл.",
            "На MIG подрез чаще всего лечится снижением скорости или тока на 5–10%.",
            "После замены батареи энкодера почти всегда нужен mastering.",
            "Межслойная температура для аустенитных нержавеек обычно ≤ 150 °C.",
            "При вертикальной сварке снижайте ток и используйте короткие валики.",
            "Чистота кромок и проволоки — 80% успеха против пористости.",
            "Space Mouse + enabling в центре = безопасный ручной ход в T1.",
            "HI = (U × I × 60 × k) / (v × 1000). k ≈ 0.6 TIG, 0.8 MIG/MMA.",
            "Для алюминия всегда используйте импульсный режим или AC TIG.",
            "Титан требует trailing shield — даже короткое воздействие воздуха губительно.",
            "Прихватки на длинных швах каждые 100–150 мм снижают деформацию.",
            "Проверяйте расход газа перед каждым швом — особенно на сквозняке.",
            "После mastering обязательно проверяйте TCP и tool load data.",
            "Высокопрочные стали (S690+) чувствительны к t8/5 — не превышайте рекомендуемый HI."
        )
        return tips[Random.nextInt(tips.size)]
    }

    fun nextAction(completedIds: Set<String>, weakCategories: Set<String>): String {
        val total = 20 // approximate number of procedures
        val done = completedIds.size
        return when {
            done == 0 -> "Начните с обзора пульта KCP — база для всего остального."
            done < 3 -> "Пройдите ещё несколько процедур интерфейса, затем к сварке."
            weakCategories.isNotEmpty() -> "Обратите внимание на слабые категории: ${weakCategories.joinToString()}. Пройдите связанные процедуры и квиз."
            done < total / 2 -> "Хороший прогресс. Рекомендуем диагностику и восстановление."
            done < total -> "Почти всё пройдено. Закройте оставшиеся темы и пройдите квиз."
            else -> "Все процедуры пройдены. Поддерживайте знания регулярными квизами и ежедневными советами."
        }
    }

    fun updateSm2(quality: Int, ease: Double, interval: Int): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        var newEase = ease + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))
        if (newEase < 1.3) newEase = 1.3
        val newInterval = when {
            q < 3 -> 1; interval <= 1 -> 1; interval == 2 -> 6
            else -> (interval * newEase).roundToInt().coerceAtLeast(1)
        }
        return newEase to newInterval
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weakCategories: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = when { completedIds.size < 3 -> 5; completedIds.size < 8 -> 8; else -> 10 }
        val ratio = if (lastTotal > 0) lastScore.toDouble() / lastTotal else 0.7
        return when {
            ratio < 0.5 || weakCategories.size >= 2 -> (base + 2).coerceAtMost(12)
            ratio > 0.85 -> (base - 1).coerceAtLeast(5)
            else -> base
        }
    }

    private val quizBank = listOf(
        QuizQuestion("kcp-overview", "Что означает положение enabling в центре?", listOf("Полное отключение", "Разрешение на движение в T1/T2", "Автоматический режим", "Аварийный останов"), 1),
        QuizQuestion("mode-switch", "В каком режиме enabling не работает?", listOf("T1", "T2", "AUT", "Всех"), 2),
        QuizQuestion("keypad-numpad", "Для чего используется клавиша NUM?", listOf("Переключение между цифрами и управлением", "Включение CAPS", "Смена языка", "Сброс ошибок"), 0),
        QuizQuestion("welding", "Какой параметр больше всего влияет на HI?", listOf("Только ток", "Ток, напряжение и скорость", "Только газ", "Диаметр проволоки"), 1),
        QuizQuestion("diagnostics", "Ошибка 106 обычно требует:", listOf("Замены батареи", "Mastering", "Перезагрузки HMI", "Смены режима"), 1),
        QuizQuestion("recovery", "Что делать при ошибке 310?", listOf("Обойти защиту", "Проверить цепь безопасности и E-STOP", "Сразу стартовать", "Игнорировать"), 1),
        QuizQuestion("drives", "После замены батареи энкодера обычно нужно:", listOf("Ничего", "Mastering", "Смена TCP", "Перепрошивка"), 1),
        QuizQuestion("orientation", "Space Mouse используется для:", listOf("Ввода текста", "Ручного 6D-перемещения", "Смены режима", "Диагностики"), 1)
    )

    fun generateQuizQuestions(completedIds: Set<String>, count: Int = 5): List<QuizQuestion> {
        val available = if (completedIds.isEmpty()) quizBank else quizBank.filter { it.procedureId in completedIds || completedIds.size > 5 }
        val pool = if (available.isEmpty()) quizBank else available
        return pool.shuffled().take(count.coerceAtMost(pool.size))
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, quizScore: Int, quizTotal: Int): String {
        val pct = if (quizTotal > 0) (quizScore * 100 / quizTotal) else 0
        val level = when {
            completedIds.size >= 15 && pct >= 80 -> "Продвинутый"
            completedIds.size >= 8 && pct >= 60 -> "Средний"
            else -> "Начальный"
        }
        return "Пройдено процедур: ${completedIds.size}. Серия дней: $streak. Квиз: $quizScore/$quizTotal ($pct%). Уровень: $level. Учебный результат, не сертификат KUKA."
    }

    fun materialNames() = materials.map { it.id to it.nameRu }
    fun processNames() = processes.map { it.id to it.name }
    fun positionNames() = listOf("PA" to "PA (нижнее)", "PB" to "PB (гориз. тавр)", "PC" to "PC (горизонтальное)", "PD" to "PD (потолочный тавр)", "PE" to "PE (потолочное)", "PF" to "PF (верт. снизу вверх)", "PG" to "PG (верт. сверху вниз)")
    fun jointNames() = listOf("butt" to "Стыковой", "fillet" to "Тавровый / угловой", "lap" to "Нахлёсточный")
}
