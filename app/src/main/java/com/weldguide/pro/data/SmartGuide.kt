package com.weldguide.pro.data

import kotlin.math.*
import kotlin.random.Random

data class Material(
    val id: String,
    val name: String,
    val density: Double = 7.85,
    val specificHeat: Double = 0.49,
    val thermalConductivity: Double = 50.0,
    val carbonEquivalent: Double = 0.3,
    val preheatBase: Int = 0,
    val notes: String = ""
)

data class WeldParams(
    val process: String,
    val materialId: String,
    val thicknessMm: Double,
    val jointType: String,
    val position: String,
    val wireDiamMm: Double,
    val gas: String
)

data class CalcResult(
    val currentA: Double,
    val voltageV: Double,
    val wfsMmin: Double,
    val travelSpeedMmMin: Double,
    val heatInputKJmm: Double,
    val efficiency: Double,
    val t85Approx: Double,
    val estimatedPasses: Int,
    val riskScore: Double,
    val preheatSuggestion: String,
    val tips: List<String>,
    val edgePrep: String = "",
    val optimization: String = "",
    val polarity: String = "",
    val gasFlowLmin: Double = 0.0,
    val stickOutMm: String = "",
    val fillerSuggestion: String = ""
)

data class Defect(
    val name: String,
    val causes: List<String>,
    val fixes: List<String>,
    val keywords: List<String> = emptyList()
)

data class Diagnosis(
    val defect: Defect,
    val confidence: Int
)

object SmartGuide {
    val materials = mapOf(
        "mild_steel" to Material("mild_steel", "Углеродистая сталь", carbonEquivalent = 0.25, preheatBase = 0, notes = "Универсальная, лучшая свариваемость"),
        "stainless" to Material("stainless", "Нерж. 304/316", density = 8.0, specificHeat = 0.5, thermalConductivity = 15.0, carbonEquivalent = 0.1, preheatBase = 0, notes = "Низкая теплопроводность, риск сенсибилизации, контроль тепла"),
        "aluminum" to Material("aluminum", "Алюминий", density = 2.7, specificHeat = 0.9, thermalConductivity = 200.0, carbonEquivalent = 0.0, preheatBase = 50, notes = "Высокая теплопроводность, очистка оксидов, AC для TIG"),
        "high_strength" to Material("high_strength", "Высокопрочная", carbonEquivalent = 0.45, preheatBase = 100),
        "duplex" to Material("duplex", "Дуплекс", carbonEquivalent = 0.3, preheatBase = 50, notes = "Контроль фазы феррит/аустенит"),
        "s355" to Material("s355", "S355", carbonEquivalent = 0.4, preheatBase = 50),
        "pipeline_x65" to Material("pipeline_x65", "X65 трубная", carbonEquivalent = 0.42, preheatBase = 100),
        "chromoly_4130" to Material("chromoly_4130", "4130 хромолибден", carbonEquivalent = 0.5, preheatBase = 150),
        "s460" to Material("s460", "S460", carbonEquivalent = 0.45, preheatBase = 80),
        "hardox" to Material("hardox", "Hardox", carbonEquivalent = 0.55, preheatBase = 150),
        "p91" to Material("p91", "P91", carbonEquivalent = 0.6, preheatBase = 200),
        "titanium" to Material("titanium", "Титан", density = 4.5, specificHeat = 0.52, thermalConductivity = 17.0, preheatBase = 0, notes = "Инертный газ обязателен, защита от загрязнения"),
        "nickel_alloy" to Material("nickel_alloy", "Inconel 625", density = 8.4, specificHeat = 0.43, thermalConductivity = 10.0, preheatBase = 0),
        "cast_iron" to Material("cast_iron", "Чугун", carbonEquivalent = 0.8, preheatBase = 200, notes = "Низкая свариваемость, никелевые электроды"),
        "copper" to Material("copper", "Медь", density = 8.9, specificHeat = 0.385, thermalConductivity = 400.0, preheatBase = 100),
        "magnesium" to Material("magnesium", "Магний", density = 1.74, specificHeat = 1.0, thermalConductivity = 150.0, preheatBase = 50),
        "ah36" to Material("ah36", "AH36 судосталь", carbonEquivalent = 0.38, preheatBase = 50),
        "inconel_718" to Material("inconel_718", "Inconel 718", density = 8.2, thermalConductivity = 11.0, preheatBase = 0),
        "tool_steel" to Material("tool_steel", "Инструментальная", carbonEquivalent = 0.7, preheatBase = 200),
        "ss_316l" to Material("ss_316l", "316L", density = 8.0, thermalConductivity = 14.0, carbonEquivalent = 0.05, notes = "Низкий углерод, устойчивость к межкристаллитной коррозии"),
        "duplex_2205" to Material("duplex_2205", "Duplex 2205", carbonEquivalent = 0.35, preheatBase = 40, notes = "Баланс фаз, контроль тепла"),
        "x70" to Material("x70", "X70 трубная", carbonEquivalent = 0.45, preheatBase = 120),
        "cast_iron_ni" to Material("cast_iron_ni", "Чугун (Ni)", carbonEquivalent = 0.75, preheatBase = 150, notes = "Никелевые электроды, медленное охлаждение"),
        "s690" to Material("s690", "S690QL", carbonEquivalent = 0.55, preheatBase = 150, notes = "Высокопрочная, строгий контроль HI и подогрева"),
        "al_5083" to Material("al_5083", "Al 5083", density = 2.66, specificHeat = 0.9, thermalConductivity = 120.0, preheatBase = 30, notes = "Морской алюминий, чувствителен к горячим трещинам"),
        "al_6061" to Material("al_6061", "Al 6061", density = 2.7, specificHeat = 0.9, thermalConductivity = 160.0, preheatBase = 40, notes = "Конструкционный, потеря прочности в ЗТВ"),
        "al_5052" to Material("al_5052", "Al 5052", density = 2.68, specificHeat = 0.9, thermalConductivity = 140.0, preheatBase = 20, notes = "Хорошая коррозионная стойкость, морской"),
        "s275" to Material("s275", "S275", carbonEquivalent = 0.35, preheatBase = 20, notes = "Конструкционная сталь"),
        "s420" to Material("s420", "S420", carbonEquivalent = 0.42, preheatBase = 60),
        "9ni" to Material("9ni", "9% Ni сталь", carbonEquivalent = 0.15, preheatBase = 0, notes = "Криогенная, специальная присадка"),
        "hastelloy" to Material("hastelloy", "Hastelloy C-276", density = 8.9, thermalConductivity = 10.0, preheatBase = 0, notes = "Коррозионностойкий никелевый сплав")
    )

    private val defects = listOf(
        Defect("Пористость", listOf("Влага", "Грязь на кромках", "Низкий расход газа", "Высокая скорость", "Неправильный газ", "Длинная дуга", "Сквозняк"), listOf("Очистить кромки", "Увеличить газ", "Снизить скорость", "Просушить проволоку", "Проверить смеситель", "Укоротить дугу", "Защитить зону"), listOf("поры", "пористость", "пузыри", "gas", "porosity")),
        Defect("Трещина", listOf("Высокий CE", "Недостаточный подогрев", "Водород", "Быстрое охлаждение", "Высокий HI", "Жёсткие зажимы"), listOf("Подогрев", "Медленное охлаждение", "Низководородные материалы", "Отпуск", "Контроль HI", "Правильная последовательность"), listOf("трещина", "crack", "разрыв", "треснула")),
        Defect("Непровар", listOf("Низкий ток", "Высокая скорость", "Большой зазор", "Неправильный угол", "Загрязнение", "Тупая кромка"), listOf("Увеличить ток", "Снизить скорость", "Уменьшить зазор", "Корректный угол", "Очистка", "Правильная разделка"), listOf("непровар", "lack of fusion", "непроплавление", "lof")),
        Defect("Подрез", listOf("Высокий ток", "Длинная дуга", "Неправильный угол", "Высокая скорость", "Неправильный угол горелки"), listOf("Снизить ток", "Укоротить дугу", "Правильный угол", "Контроль скорости", "Корректная позиция горелки"), listOf("подрез", "undercut")),
        Defect("Шлаковые включения", listOf("Грязь", "Неправильный газ", "Низкая температура ванны", "Плохая очистка между проходами"), listOf("Очистка", "Правильный газ", "Выше ток", "Межпроходная очистка", "Правильный угол"), listOf("шлак", "включения", "slag")),
        Defect("Прожог", listOf("Высокий ток", "Низкая скорость", "Тонкий материал", "Большой зазор", "Длинная дуга"), listOf("Снизить ток", "Увеличить скорость", "Подкладка", "Импульсный режим", "Укоротить дугу"), listOf("прожог", "burn through", "прожиг")),
        Defect("Деформация", listOf("Высокий HI", "Несимметричная сварка", "Отсутствие прихваток", "Большой объём сварки"), listOf("Снизить HI", "Последовательность сварки", "Прихватки", "Зажимы", "Баланс тепла"), listOf("деформация", "коробление", "distortion")),
        Defect("Недостаток проплавления", listOf("Низкий ток", "Высокая скорость", "Толстый материал", "Неправильный угол"), listOf("Увеличить ток", "Снизить скорость", "Правильный угол", "Многопроходная сварка"), listOf("недостаток", "incomplete", "непроплав")),
        Defect("Кратерная трещина", listOf("Быстрая остановка дуги", "Высокий HI", "Неправильный заполнитель"), listOf("Заполнить кратер", "Медленное гашение", "Контроль остановки"), listOf("кратер", "crater crack")),
        Defect("Брызги", listOf("Высокий ток", "Длинная дуга", "Неправильный газ", "Грязная поверхность", "Неправильная полярность"), listOf("Снизить ток", "Укоротить дугу", "Правильный газ", "Очистка", "Проверить полярность"), listOf("брызги", "spatter", "разбрызгивание")),
        Defect("Наплыв", listOf("Низкая скорость", "Высокий ток", "Неправильный угол", "Большой объём наплавки"), listOf("Увеличить скорость", "Снизить ток", "Правильный угол", "Меньше наплавки за проход"), listOf("наплыв", "overlap", "избыток")),
        Defect("Магнитное дутьё", listOf("Остаточный магнетизм", "Ток через деталь", "Близко к краю", "Постоянный ток"), listOf("Размагничивание", "Изменить путь тока", "AC если возможно", "Отвести от края"), listOf("дутьё", "arc blow", "отклонение дуги")),
        Defect("Избыточное усиление", listOf("Низкая скорость", "Высокий ток", "Большой диаметр проволоки"), listOf("Увеличить скорость", "Снизить ток", "Меньше WFS"), listOf("усиление", "reinforcement", "высокий валик")),
        Defect("Неполное сплавление", listOf("Низкий ток", "Высокая скорость", "Загрязнение", "Неправильный угол"), listOf("Увеличить ток", "Снизить скорость", "Очистка", "Корректный угол"), listOf("неполное сплавление", "incomplete fusion", "cold lap")),
        Defect("Червоточины", listOf("Влага в флюсе/проволоке", "Загрязнение", "Высокая скорость"), listOf("Просушить материалы", "Очистка", "Снизить скорость"), listOf("червоточины", "wormholes", "elongated pores")),
        Defect("Прожог корня", listOf("Высокий ток в корне", "Большой зазор", "Тонкая подкладка"), listOf("Снизить ток", "Контроль зазора", "Подкладка"), listOf("прожог корня", "root burn"))
    )

    fun calculate(params: WeldParams): CalcResult {
        val mat = materials[params.materialId] ?: materials["mild_steel"]!!
        val processFactor = when (params.process) {
            "MIG" -> 1.0
            "TIG" -> 0.72
            "MMA" -> 0.88
            "FCAW" -> 1.12
            "SAW" -> 1.28
            else -> 1.0
        }
        val posFactor = when (params.position) {
            "1G", "2F" -> 1.0
            "3G", "3F" -> 0.80
            "4G", "4F" -> 0.70
            "5G", "6G" -> 0.62
            else -> 0.85
        }
        val jointFactor = when (params.jointType) {
            "fillet" -> 0.92
            "lap" -> 0.88
            else -> 1.0
        }
        val gasFactor = when {
            params.gas.contains("He", true) -> 1.12
            params.gas.contains("CO2", true) && !params.gas.contains("Ar", true) -> 1.08
            params.gas.contains("Ar", true) && params.gas.contains("CO2", true) -> 1.02
            else -> 1.0
        }
        // Ток одного прохода: толще ~8 мм не раздувает амперы, а увеличивает число проходов.
        val perPass = kotlin.math.min(params.thicknessMm, if (params.jointType == "fillet") 6.0 else 8.0)
        val wireBoost = 0.86 + kotlin.math.max(0.0, params.wireDiamMm - 0.8) * 0.32
        var baseCurrent = (52.0 + perPass * 17.0) * processFactor * posFactor * jointFactor * gasFactor * wireBoost
        if (params.position in listOf("1G", "2F") && params.thicknessMm >= 6 && params.process in listOf("MIG", "SAW", "FCAW")) {
            baseCurrent *= 1.14
        }
        if (params.thicknessMm <= 2.2) baseCurrent *= 0.86
        val current = baseCurrent.coerceIn(40.0, 460.0)
        val voltage = when (params.process) {
            "MIG" -> 17.0 + params.wireDiamMm * 4.0 + if (params.gas.contains("CO2", true)) 1.2 else 0.0
            "TIG" -> 10.0 + params.thicknessMm * 0.5
            "MMA" -> 19.0 + params.wireDiamMm * 2.2
            "FCAW" -> 20.0 + params.wireDiamMm * 3.0
            else -> 20.0 + params.wireDiamMm * 3.2
        }.coerceIn(10.0, 42.0)
        val efficiency = when (params.process) {
            "MIG" -> 0.78
            "TIG" -> 0.52
            "MMA" -> 0.68
            "SAW" -> 0.96
            "FCAW" -> 0.82
            else -> 0.72
        }
        val travel = (current * 0.68 / (params.thicknessMm.coerceAtLeast(1.2) * 0.75)).coerceIn(90.0, 650.0)
        val hi = (current * voltage * efficiency * 60) / (travel * 1000)
        val t85 = ((mat.specificHeat * mat.density * params.thicknessMm.pow(1.7) * 12) / (hi * mat.thermalConductivity * 6.5 + 1.0)).coerceIn(0.8, 80.0)
        val passes = max(1, ceil(params.thicknessMm / (params.wireDiamMm * 2.0 + 1.5)).toInt())
        val ceRisk = mat.carbonEquivalent * 110
        val thickRisk = when {
            params.thicknessMm > 25 -> 35
            params.thicknessMm > 15 -> 22
            params.thicknessMm > 10 -> 12
            else -> 0
        }
        val hiRisk = when {
            hi > 3.2 -> 25
            hi > 2.5 -> 15
            hi > 1.8 -> 6
            else -> 0
        }
        val posRisk = if (params.position in listOf("5G", "6G", "4G")) 8 else 0
        val matRisk = when {
            mat.carbonEquivalent >= 0.55 -> 12
            mat.carbonEquivalent >= 0.45 -> 6
            else -> 0
        }
        val risk = (ceRisk + thickRisk + hiRisk + posRisk + matRisk).coerceIn(0.0, 100.0)
        val preheatTemp = mat.preheatBase + (risk / 3.5).toInt()
        val preheat = if (risk > 32 || mat.preheatBase > 0) "$preheatTemp°C (учебно)" else "Не требуется"

        val polarity = when {
            params.process == "TIG" && (params.materialId.contains("al") || params.materialId == "aluminum" || params.materialId == "magnesium") -> "AC (для очистки оксидов)"
            params.process == "TIG" -> "DCEN (прямая)"
            params.process == "MIG" || params.process == "FCAW" -> "DCEP (обратная)"
            params.process == "MMA" -> "DCEP или AC (по электроду)"
            else -> "DCEP"
        }

        val gasFlow = when (params.process) {
            "TIG" -> (8.0 + params.thicknessMm * 0.6).coerceIn(6.0, 18.0)
            "MIG", "FCAW" -> (12.0 + params.wireDiamMm * 4.0).coerceIn(10.0, 25.0)
            else -> 15.0
        }

        val stickOut = when (params.process) {
            "MIG", "FCAW" -> when {
                params.wireDiamMm <= 0.9 -> "8–12 мм"
                params.wireDiamMm <= 1.2 -> "12–18 мм"
                else -> "15–25 мм"
            }
            "TIG" -> "2–4 мм (вольфрам)"
            else -> "—"
        }

        val filler = suggestFiller(params.materialId, params.process)

        val interpassMax = when {
            params.materialId.contains("stainless") || params.materialId == "ss_316l" -> 150
            params.materialId.contains("duplex") -> 150
            params.materialId.contains("al") || params.materialId == "aluminum" -> 120
            mat.carbonEquivalent > 0.4 -> 200
            else -> 250
        }

        val pulseSuggest = if (params.thicknessMm < 4.0 && params.process in listOf("MIG", "TIG")) "Рекомендуется импульсный режим для контроля ванны и снижения прожога" else ""

        val workAngle = when (params.jointType) {
            "fillet" -> "45° к обоим поверхностям"
            "lap" -> "60-70° к нижней пластине"
            else -> "90° к шву (перпендикуляр)"
        }
        val travelAngle = if (params.position in listOf("1G", "2F")) "10-15° push или drag" else "5-10°"

        val tips = mutableListOf<String>()
        if (risk > 60) tips.add("Высокий риск трещин: обязательный подогрев, HI < 1.8 кДж/мм, низководородные материалы, контроль interpass")
        if (params.position in listOf("3G", "4G", "5G", "6G")) tips.add("В сложных позициях: снизьте ток на 15-20%, короткая дуга, контроль ванны")
        if (mat.thermalConductivity > 120) tips.add("Высокая теплопроводность: увеличьте ток или подогрев для стабильной ванны")
        if (params.thicknessMm < 3.0) tips.add("Тонкий металл: импульсный режим или сниженный ток, избегать прожога")
        if (pulseSuggest.isNotBlank()) tips.add(pulseSuggest)
        tips.add("Угол работы: $workAngle; угол хода: $travelAngle")
        tips.add("Interpass max ≈ $interpassMax°C")
        if (params.process == "MIG" || params.process == "FCAW") tips.add("Stick-out: $stickOut; газ ≈ ${gasFlow.toInt()} л/мин")
        if (filler.isNotBlank()) tips.add("Присадка: $filler")
        tips.add("Учебные расчёты. Всегда проверяйте реальную WPS и квалифицируйте сварщика.")

        val edgePrep = when {
            params.thicknessMm > 20 -> "X-образная или U-образная разделка, угол 60°, притупление 1.5-2 мм, многопроходная"
            params.thicknessMm > 12 -> "V-образная или X-образная, угол 60°, притупление 1-2 мм"
            params.thicknessMm > 6 -> "V-образная разделка 60-70°, зазор 1-2 мм"
            else -> "Без разделки или небольшая фаска 45°"
        }
        val optimization = if (risk > 45) "Для снижения риска: уменьшите HI, добавьте подогрев, многопроходная сварка с очисткой, контроль interpass" else "Оптимально для скорости: можно увеличить ток и скорость при контроле HI и качества шва"
        val wfs = when (params.process) {
            "MIG", "FCAW" -> current * 0.042 + params.wireDiamMm * 0.8
            else -> current * 0.035
        }
        return CalcResult(
            current, voltage, wfs, travel, hi, efficiency, t85, passes, risk, preheat, tips,
            edgePrep, optimization, polarity, gasFlow, stickOut, filler
        )
    }

    fun suggestFiller(materialId: String, process: String): String {
        return when {
            materialId.contains("stainless") || materialId == "ss_316l" -> if (process == "TIG") "ER316L / ER308L" else "ER316LSi"
            materialId.contains("duplex") -> "ER2209 / ER2594"
            materialId.contains("aluminum") || materialId.startsWith("al_") -> if (materialId == "al_5083") "ER5356 (предпочтительно)" else "ER4043 / ER5356 (по сплаву)"
            materialId.contains("titanium") -> "ERTi-2 / ERTi-5"
            materialId.contains("nickel") || materialId.contains("inconel") || materialId.contains("hastelloy") -> "ERNiCrMo-3 / соответствующий никелевый"
            materialId == "9ni" -> "Специальная Ni-присадка (ERNiCrMo или по WPS)"
            materialId.contains("cast_iron") -> "NiFe / чистый Ni"
            materialId.contains("p91") -> "ER90S-B9 / E9015-B9"
            materialId.contains("hardox") || materialId == "s690" -> "низководородный высокопрочный (по WPS)"
            materialId.contains("chromoly") -> "ER80S-D2 / ER70S-2"
            else -> "ER70S-6 / E7018 (типовые для углеродистой)"
        }
    }

    fun shopBrief(params: WeldParams): String {
        val calc = calculate(params)
        val mat = materials[params.materialId] ?: materials["mild_steel"]!!
        return """Материал: ${mat.name} (CE≈${mat.carbonEquivalent}, λ=${mat.thermalConductivity} Вт/м·K)
Процесс: ${params.process}, газ: ${params.gas}, соединение: ${params.jointType}
Полярность: ${calc.polarity}
Газ (ориентир): ${calc.gasFlowLmin.toInt()} л/мин
Stick-out: ${calc.stickOutMm}
Присадка: ${calc.fillerSuggestion}
Рекомендуемый подогрев: ${calc.preheatSuggestion}
Interpass max: ~${if (params.materialId.contains("stainless") || params.materialId.contains("duplex")) 150 else if (params.materialId.contains("al")) 120 else 250}°C
Подготовка кромок: ${calc.edgePrep}
Оптимизация: ${calc.optimization}
Советы: ${calc.tips.joinToString("; ")}
Учебный черновик. Сверяйте с реальной WPS и квалификацией."""
    }

    fun diagnoseWithConfidence(query: String): List<Diagnosis> {
        val q = query.lowercase()
        return defects.mapNotNull { d ->
            var score = 0
            if (q.contains(d.name.lowercase())) score += 75
            score += d.keywords.count { q.contains(it) } * 28
            score += d.causes.count { cause -> cause.lowercase().split(" ").any { q.contains(it.take(4)) } } * 10
            if (score > 12) Diagnosis(d, score.coerceAtMost(99)) else null
        }.sortedByDescending { it.confidence }
    }

    fun suggestAdjustments(diag: Diagnosis): String =
        "Рекомендации: ${diag.defect.fixes.take(4).joinToString(", ")}. Проверьте параметры, подготовку и газ."

    fun updateSm2(quality: Int, ease: Double, interval: Int): Pair<Double, Int> {
        val newEase = (ease + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02))).coerceAtLeast(1.3)
        val newInt = if (quality < 3) 1 else (interval * newEase).toInt().coerceAtLeast(1)
        return newEase to newInt
    }

    fun generateQuizQuestions(completed: Set<String>, count: Int, weak: Set<String>): List<Pair<String, List<String>>> {
        val pool = listOf(
            "Что такое T1?" to listOf("Ручной режим с enabling", "Автомат", "Внешний"),
            "Позиция enabling в T1?" to listOf("Центральная", "Полностью нажата", "Отпущена"),
            "Что такое HI?" to listOf("Тепловложение кДж/мм", "Скорость проволоки", "Диаметр"),
            "Опасность высокого CE?" to listOf("Трещины", "Поры", "Подрез"),
            "Для чего подогрев?" to listOf("Снижение скорости охлаждения", "Увеличение тока", "Очистка"),
            "t8/5 — это?" to listOf("Время охлаждения 800-500°C", "Время дуги", "Скорость подачи"),
            "Пористость чаще от?" to listOf("Загрязнений и влаги", "Высокого тока", "Низкой скорости"),
            "В позиции 3G ток?" to listOf("Снижают", "Повышают", "Не меняют"),
            "Эффективность MIG примерно?" to listOf("0.7-0.8", "0.4", "1.0"),
            "Для алюминия важно?" to listOf("Очистка оксидов и AC/TIG", "Высокий CO2", "Без газа"),
            "Interpass температура?" to listOf("Обычно <250°C", "Любая", "Только подогрев"),
            "KRL — это?" to listOf("Язык программирования KUKA", "Тип сварки", "Газ"),
            "Enabling switch?" to listOf("Разрешение движения в T1", "Аварийная остановка", "Переключение режима"),
            "Для тонкого металла?" to listOf("Импульсный режим или низкий ток", "Максимальный ток", "Без газа"),
            "Шлаковые включения устраняют?" to listOf("Очисткой между проходами", "Увеличением скорости", "Снижением газа"),
            "Что такое углеродный эквивалент?" to listOf("Показатель склонности к закалке", "Тип газа", "Диаметр проволоки"),
            "Для SAW характерно?" to listOf("Высокая производительность и КПД", "Только ручная", "Низкий ток"),
            "Полярность для MIG стали обычно?" to listOf("DCEP", "DCEN", "Только AC"),
            "Stick-out для 1.2 мм проволоки?" to listOf("12–18 мм", "2–4 мм", "30–40 мм"),
            "Газ для нержавейки TIG?" to listOf("Чистый Ar", "100% CO2", "Ar/CO2 80/20"),
            "Что делать при кратерной трещине?" to listOf("Заполнить кратер, медленное гашение", "Резко оборвать", "Увеличить ток"),
            "Магнитное дутьё чаще при?" to listOf("DC и остаточном магнетизме", "AC", "Высоком газе"),
            "Для дуплекса важна?" to listOf("Контроль тепла и баланс фаз", "Максимальный HI", "Без подогрева"),
            "Ошибка 310 на KUKA часто?" to listOf("Цепь безопасности", "Нет программы", "Низкий ток"),
            "Ошибка 106 означает?" to listOf("Требуется mastering", "Перегрев", "Нет газа"),
            "Для Al 5083 предпочтительна присадка?" to listOf("ER5356", "ER4043", "ER70S"),
            "Что такое stick-out?" to listOf("Длина проволоки от контактного наконечника до дуги", "Угол горелки", "Расход газа"),
            "При высоком HI на дуплексе?" to listOf("Нарушается баланс фаз", "Улучшается пластичность", "Нет влияния"),
            "Для криогенной 9% Ni?" to listOf("Специальные никелевые присадки, контроль тепла", "Обычная ER70S", "Без газа"),
            "Угол хода при push технике?" to listOf("Горелка наклонена вперёд по ходу", "Назад", "Вертикально 90°"),
            "Ошибка 1404 на KUKA?" to listOf("Проблема с осью/приводом", "Нет программы", "Перегрев горелки")
        )
        val preferred = if (weak.isNotEmpty()) pool.filter { q -> weak.any { w -> w.lowercase() in q.first.lowercase() } } else emptyList()
        val base = (preferred + pool.shuffled()).distinct().take(count.coerceAtLeast(5))
        return base
    }

    fun adaptiveQuizCount(completedCount: Int, weakCount: Int): Int =
        (6 + weakCount.coerceAtMost(4) + if (completedCount < 5) 2 else 0).coerceIn(5, 12)

    fun dailyTip(): String = listOf(
        "Всегда проверяйте зону перед движением робота.",
        "Короткая дуга снижает брызги и подрез.",
        "Контролируйте interpass температуру для высокопрочных сталей.",
        "Перед TIG на алюминии — тщательная очистка оксидов.",
        "Enabling в центральном положении для безопасного JOG.",
        "Низководородные электроды требуют сушки.",
        "При высоком CE — подогрев и контроль t8/5.",
        "Многопроходная сварка: очищайте шлак между проходами.",
        "Stick-out влияет на ток и стабильность дуги.",
        "Для дуплекса избегайте слишком высокого HI.",
        "После аварии всегда проверяйте mastering.",
        "Защитный газ: правильный расход и отсутствие сквозняков.",
        "Для алюминия используйте AC TIG или специальную MIG проволоку с правильной полярностью.",
        "Перед сваркой высокопрочных сталей проверяйте CE и план подогрева.",
        "В T1 режиме всегда держите enabling в центральном положении для безопасного JOG.",
        "Многопроходная сварка: контролируйте interpass и очищайте каждый слой."
    ).random()

    fun nextAction(completed: Set<String>): String {
        val priorities = listOf(
            "kcp-overview" to "Начните с обзора пульта KCP",
            "mode-switch" to "Изучите переключатель режимов T1/T2/AUT",
            "enabling" to "Разберитесь с enabling switch",
            "jog" to "Практикуйте JOG в T1",
            "program-run" to "Научитесь запускать программу",
            "welding-params" to "Изучите параметры сварки",
            "diagnostics" to "Освойте диагностику ошибок",
            "safety" to "Повторите правила безопасности",
            "krl-basics" to "Основы KRL",
            "recovery" to "Процедуры восстановления после аварии"
        )
        val next = priorities.firstOrNull { it.first !in completed }
        return if (next != null) "Следующий шаг: ${next.second}"
        else if (completed.size < 8) "Продолжайте изучать процедуры и проходите квизы"
        else "Отлично! Повторяйте слабые темы и используйте калькулятор"
    }
}
