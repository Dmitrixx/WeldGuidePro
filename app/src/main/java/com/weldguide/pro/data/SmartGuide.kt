package com.weldguide.pro.data

import kotlin.math.*
import java.time.LocalDate
import java.time.ZoneId

/**
 * Maximally intelligent guide for welding procedures, parameter calculation,
 * defect diagnostics, spaced repetition, and adaptive learning.
 * Continuously improved by AI agent (Grok) for realism and educational value.
 * v2.25.0: Restored full implementation, added materials (Al 2xxx, Duplex 2205, X65),
 * synonym-aware Russian diagnostics, polarity & gas recommendations, richer shop brief.
 */
object SmartGuide {

    // ── Materials ──────────────────────────────────────────────────────────────────────
    data class Material(
        val id: String,
        val name: String,
        val thermalConductivity: Double, // relative to mild steel (~50 W/mK)
        val meltingPoint: Int,
        val preheatSensitive: Boolean = false,
        val carbonEquivalentApprox: Double = 0.25,
        val density: Double = 7.85, // g/cm3
        val recommendedFiller: String = "ER70S-6"
    )

    val materials = mapOf(
        "mild_steel" to Material("mild_steel", "Углеродистая сталь", 1.0, 1500, false, 0.25, 7.85, "ER70S-6 / E7018"),
        "stainless" to Material("stainless", "Нержавеющая", 0.4, 1400, true, 0.1, 8.0, "ER308L / E308L"),
        "aluminum" to Material("aluminum", "Алюминий", 4.0, 660, false, 0.0, 2.7, "ER4043 / ER5356"),
        "cast_iron" to Material("cast_iron", "Чугун", 1.2, 1200, true, 0.8, 7.2, "Никелевый электрод / бронза"),
        "copper" to Material("copper", "Медь", 6.0, 1085, false, 0.0, 8.96, "ERCu"),
        "titanium" to Material("titanium", "Титан", 0.3, 1668, true, 0.0, 4.5, "ERTi-2"),
        "galvanized" to Material("galvanized", "Оцинкованная сталь", 1.0, 1500, false, 0.25, 7.85, "ER70S-6"),
        "high_strength" to Material("high_strength", "Высокопрочная сталь", 0.9, 1520, true, 0.45, 7.85, "E11018 / ER100S"),
        "duplex" to Material("duplex", "Дуплекс нерж", 0.35, 1450, true, 0.15, 7.8, "ER2209"),
        "nickel" to Material("nickel", "Никелевые сплавы", 0.25, 1450, true, 0.05, 8.4, "ERNiCrMo-3"),
        "magnesium" to Material("magnesium", "Магний", 2.5, 650, false, 0.0, 1.7, "AZ61A"),
        "hsla" to Material("hsla", "HSLA сталь", 0.95, 1510, true, 0.38, 7.85, "ER70S-6"),
        "inconel" to Material("inconel", "Inconel (Ni-Cr)", 0.22, 1390, true, 0.05, 8.4, "ERNiCrMo-3"),
        "tool_steel" to Material("tool_steel", "Инструментальная сталь", 0.85, 1450, true, 0.55, 7.8, "Спец. присадка"),
        "bronze" to Material("bronze", "Бронза", 1.5, 950, false, 0.0, 8.7, "Бронзовая проволока"),
        "hastelloy" to Material("hastelloy", "Hastelloy (Ni-Mo-Cr)", 0.18, 1370, true, 0.04, 8.9, "ERNiCrMo-4"),
        "monel" to Material("monel", "Monel (Ni-Cu)", 0.28, 1300, true, 0.05, 8.8, "ERNiCu-7"),
        "super_duplex" to Material("super_duplex", "Super Duplex", 0.32, 1460, true, 0.18, 7.8, "ER2594"),
        "aluminum_5xxx" to Material("aluminum_5xxx", "Алюминий 5xxx (Mg)", 3.8, 640, false, 0.0, 2.66, "ER5356"),
        "aluminum_6xxx" to Material("aluminum_6xxx", "Алюминий 6xxx (Mg-Si)", 3.9, 650, false, 0.0, 2.7, "ER4043"),
        "stainless_304" to Material("stainless_304", "Нерж. 304", 0.42, 1400, true, 0.08, 8.0, "ER308L"),
        "stainless_316" to Material("stainless_316", "Нерж. 316", 0.38, 1375, true, 0.07, 8.0, "ER316L"),
        "chromoly_4130" to Material("chromoly_4130", "Chromoly 4130", 0.92, 1480, true, 0.55, 7.85, "ER70S-2 / ER80S"),
        "9ni_steel" to Material("9ni_steel", "9% Ni сталь", 0.85, 1450, true, 0.40, 7.9, "Ni-based"),
        "hardfacing" to Material("hardfacing", "Наплавка (hardfacing)", 0.9, 1400, true, 0.40, 7.8, "Hardfacing wire"),
        "aluminum_2xxx" to Material("aluminum_2xxx", "Алюминий 2xxx (Cu)", 3.7, 640, false, 0.0, 2.78, "ER2319 / ER4043"),
        "stainless_duplex_2205" to Material("stainless_duplex_2205", "Duplex 2205", 0.35, 1450, true, 0.15, 7.8, "ER2209"),
        "pipeline_x65" to Material("pipeline_x65", "Pipeline X65", 0.9, 1510, true, 0.42, 7.85, "ER70S-6 / low-H"),
        "aluminum_7xxx" to Material("aluminum_7xxx", "Алюминий 7xxx (Zn)", 3.5, 630, false, 0.0, 2.8, "ER5356 / ER4043"),
        "stainless_321" to Material("stainless_321", "Нерж. 321 (Ti)", 0.40, 1400, true, 0.09, 8.0, "ER321")
    )

    data class WeldParams(
        val process: String, // MIG, TIG, MMA, SAW, FCAW
        val materialId: String,
        val thicknessMm: Double,
        val jointType: String = "butt", // butt, fillet, lap, corner
        val position: String = "1G", // 1G, 2F, 3G, 4G, 5G, 6G
        val wireDiamMm: Double = 1.2,
        val shieldingGas: String = "Ar/CO2"
    )

    data class CalcResult(
        val currentA: Double,
        val voltageV: Double,
        val wfsMmin: Double,
        val travelSpeedMmMin: Double,
        val heatInputKJmm: Double,
        val preheatC: Int?,
        val interpassC: Int?,
        val riskScore: Double, // 0-100
        val tips: List<String>,
        val estimatedTimeMin: Double,
        val estimatedCostEur: Double,
        val fillerSuggestion: String,
        val estimatedPasses: Int
    )

    fun calculate(params: WeldParams): CalcResult {
        val mat = materials[params.materialId] ?: materials["mild_steel"]!!
        val baseAperMm = when (params.process) {
            "TIG" -> 28.0
            "MMA" -> 32.0
            "SAW" -> 48.0
            "FCAW" -> 42.0
            else -> 38.0 // MIG
        }
        // High conductivity (Al, Cu) sinks heat — raise current. The old 1/sqrt(k) did the opposite.
        val sink = mat.thermalConductivity.pow(0.28)
        var current = (baseAperMm * params.thicknessMm.coerceIn(1.0, 25.0) + params.wireDiamMm * 22) * sink
        // Joint factor
        current *= when (params.jointType) {
            "fillet" -> 1.18
            "lap" -> 1.12
            "corner" -> 1.08
            else -> 1.0
        }
        // Position factor
        current *= when {
            params.position.contains("3") || params.position.contains("4") -> 0.82
            params.position.contains("5") || params.position.contains("6") -> 0.72
            else -> 1.0
        }
        // Gas factor
        if (params.shieldingGas.contains("CO2", ignoreCase = true) && !params.shieldingGas.contains("Ar")) current *= 1.06
        if (params.process == "MIG" && params.wireDiamMm > 1.4) current *= 1.08
        // Polarity / pulse educational factors (not a machine recipe)
        val isPulse = params.shieldingGas.contains("pulse", ignoreCase = true) || params.process.contains("pulse", ignoreCase = true)
        if (isPulse && params.process == "MIG") current *= 0.92  // pulsed often runs slightly lower average
        if (params.process == "TIG" && mat.id.startsWith("aluminum")) current *= 1.15  // AC TIG cleaning needs more

        val voltage = when (params.process) {
            "TIG" -> 10 + current * 0.042
            "SAW" -> 24 + current * 0.032
            "MMA" -> 20 + current * 0.038
            else -> 14 + current * 0.048
        }
        val wfs = current * 0.105 * (1.2 / params.wireDiamMm)
        val travel = (160.0 + current * 0.45) * (if (params.position.contains("3") || params.position.contains("4")) 0.62 else if (params.position.contains("5") || params.position.contains("6")) 0.52 else 1.0)
        val efficiency = when (params.process) {
            "TIG" -> 0.52
            "MMA" -> 0.72
            "SAW" -> 0.94
            "FCAW" -> 0.82
            else -> 0.78
        }
        val heatInput = (current * voltage * efficiency * 60) / (travel * 1000) // kJ/mm

        val preheat = if (mat.preheatSensitive && (mat.carbonEquivalentApprox > 0.35 || params.thicknessMm > 12)) {
            (45 + mat.carbonEquivalentApprox * 170 + params.thicknessMm * 1.4).toInt().coerceIn(50, 280)
        } else null
        val interpass = if (preheat != null) (preheat + 40).coerceAtMost(230) else null

        val risk = (mat.carbonEquivalentApprox * 42 +
                (if (params.position.contains("6") || params.position.contains("5")) 28 else if (params.position.contains("3") || params.position.contains("4")) 16 else 0) +
                (params.thicknessMm * 1.1) +
                (if (mat.thermalConductivity > 3) 12 else 0) +
                (if (mat.preheatSensitive) 8 else 0)).coerceIn(0.0, 100.0)

        val estimatedPasses = when {
            params.thicknessMm <= 4 -> 1
            params.thicknessMm <= 8 -> 2
            params.thicknessMm <= 15 -> 3
            else -> (params.thicknessMm / 4.5).toInt().coerceAtLeast(3)
        }

        val tips = mutableListOf<String>()
        if (preheat != null) tips.add("Рекомендуемый преднагрев: ~$preheat°C")
        if (interpass != null) tips.add("Interpass: не выше ~$interpass°C")
        if (risk > 60) tips.add("Высокий риск трещин — контролируйте CE, водород и скорость охлаждения")
        if (mat.thermalConductivity > 3) tips.add("Высокая теплопроводность уже учтена в токе: ванна всё равно узкая, не спешите")
        val cool = estimateCooling(heatInput, preheat ?: 20, params.jointType)
        tips.add("t8/5 ≈ ${"%.1f".format(cool.t85Sec)} с (${cool.regime}). ${cool.note}")
        tips.add("Heat input ≈ ${"%.2f".format(heatInput)} кДж/мм")
        tips.add("Присадка: ${mat.recommendedFiller}")
        tips.add("Оценка проходов: ~$estimatedPasses (зависит от подготовки)")
        if (params.jointType == "butt" && params.thicknessMm > 6) tips.add("Для butt >6мм рекомендуется V-groove или double-V")
        // Material + process specific intelligence
        when {
            mat.id.startsWith("aluminum") && params.process == "TIG" -> tips.add("Алюминий TIG: AC для очистки оксида, чистая проволока, высокий расход Ar.")
            mat.id.startsWith("aluminum") && params.process == "MIG" -> tips.add("Алюминий MIG: push-technique, чистый аргон, не давайте ванне остыть.")
            mat.id.contains("stainless") || mat.id == "duplex" || mat.id == "super_duplex" -> tips.add("Нержавеющая: низкий interpass (~150°C), чистые кромки, избегайте науглероживания.")
            mat.id == "high_strength" || mat.id == "hsla" || mat.id == "chromoly_4130" -> tips.add("Высокопрочная: строго контролируйте преднагрев/interpass и низкий водород.")
            params.process == "MMA" && mat.carbonEquivalentApprox > 0.4 -> tips.add("MMA на высоком CE: только низководородные электроды, прогрев обязателен.")
        }
        if (isPulse) tips.add("Пульс: средний ток ниже, пики помогают провару на тонких или позиции.")

        val lengthM = 0.5
        val time = (lengthM * 1000 / travel) * 1.8 * estimatedPasses * 0.85
        val cost = (current * voltage / 1000 * time / 60 * 0.12) + (wfs * time * 0.015)

        return CalcResult(current, voltage, wfs, travel, heatInput, preheat, interpass, risk, tips, time, cost, mat.recommendedFiller, estimatedPasses)
    }

    // Defect diagnostics
    data class Defect(val name: String, val causes: List<String>, val fixes: List<String>, val kukaRelated: List<String> = emptyList())

    val defectDb = mapOf(
        "porosity" to Defect("Пористость", listOf("Влага", "Грязь", "Сквозняк", "Неправильный газ", "Недостаточный поток"), listOf("Очистить поверхность", "Проверить газ и поток", "Увеличить расход"), listOf("310")),
        "undercut" to Defect("Подрез", listOf("Высокая скорость", "Неправильный угол", "Высокий ток"), listOf("Снизить скорость", "Корректировать угол и ток"), emptyList()),
        "crack" to Defect("Трещина", listOf("Высокий CE", "Быстрое охлаждение", "Водород", "Жёсткое закрепление"), listOf("Преднагрев", "Медленное охлаждение", "Низководородные электроды", "Снизить жёсткость"), listOf("100")),
        "cold_crack" to Defect("Холодная трещина", listOf("Водород", "Высокий CE", "Быстрое охлаждение"), listOf("Низководородные материалы", "Преднагрев", "Медленное охлаждение"), emptyList()),
        "hot_crack" to Defect("Горячая трещина", listOf("Высокий S/P", "Неправильная геометрия ванны"), listOf("Низкосернистые материалы", "Контроль формы шва"), emptyList()),
        "lof" to Defect("Непровар (LOF)", listOf("Низкий ток", "Высокая скорость", "Грязь", "Неправильный угол"), listOf("Увеличить ток", "Снизить скорость", "Очистить", "Проверить угол"), emptyList()),
        "incomplete_fusion" to Defect("Неполное сплавление", listOf("Низкий ток", "Высокая скорость", "Оксиды"), listOf("Увеличить ток", "Снизить скорость", "Очистить кромки"), emptyList()),
        "incomplete_penetration" to Defect("Неполный провар", listOf("Низкий ток", "Высокая скорость", "Малый зазор"), listOf("Увеличить ток/уменьшить скорость", "Правильная подготовка кромок"), emptyList()),
        "slag" to Defect("Шлаковые включения", listOf("Плохая очистка", "Неправильная техника", "Низкий ток"), listOf("Тщательная очистка между проходами", "Увеличить ток"), emptyList()),
        "distortion" to Defect("Деформация", listOf("Высокий heat input", "Неправильная последовательность", "Недостаток прихваток"), listOf("Снизить HI", "Прихватки", "Сбалансированная последовательность", "Зажимы"), emptyList()),
        "wire_stick" to Defect("Прилипание проволоки", listOf("Низкое напряжение", "Короткое замыкание", "Изношенный наконечник"), listOf("Увеличить V", "Проверить/заменить наконечник"), listOf("106")),
        "arc_blow" to Defect("Магнитное дутьё", listOf("Магнитное поле", "DC полярность"), listOf("Изменить полярность", "AC", "Шунт", "Изменить направление"), emptyList()),
        "underfill" to Defect("Недозаполнение", listOf("Низкая скорость подачи", "Высокая скорость"), listOf("Увеличить WFS", "Снизить скорость"), emptyList()),
        "overlap" to Defect("Наплыв", listOf("Низкая скорость", "Высокий ток", "Неправильный угол"), listOf("Увеличить скорость", "Снизить ток", "Корректировать угол"), emptyList()),
        "burn_through" to Defect("Прожог", listOf("Высокий ток", "Низкая скорость", "Тонкий материал"), listOf("Снизить ток", "Увеличить скорость", "Подкладка"), emptyList()),
        "spatter" to Defect("Брызги", listOf("Высокое напряжение", "Плохой газ", "Грязная проволока"), listOf("Снизить V", "Проверить газ", "Очистить проволоку"), emptyList())
    )

    // Synonyms for better Russian/English search
    private val synonyms = mapOf(
        "поры" to listOf("porosity", "pores", "gas pores"),
        "пора" to listOf("porosity", "pore"),
        "трещин" to listOf("crack", "cracking", "трещина"),
        "трещина" to listOf("crack"),
        "подрез" to listOf("undercut"),
        "непровар" to listOf("lack of fusion", "incomplete fusion", "непровар"),
        "шлак" to listOf("slag", "slag inclusion"),
        "брызг" to listOf("spatter"),
        "прожог" to listOf("burn through", "burn-through"),
        "оксид" to listOf("oxide", "oxidation"),
        "холодная трещина" to listOf("cold crack", "hydrogen crack"),
        "горячая трещина" to listOf("hot crack")
    )

    fun diagnose(query: String): List<Pair<String, Defect>> {
        val q = query.lowercase().trim()
        if (q.isEmpty()) return emptyList()
        val expanded = synonyms.entries.filter { (key, _) -> q.contains(key) }.flatMap { it.value } + q
        return defectDb.map { (k, d) ->
            var score = 0
            expanded.forEach { term ->
                if (k.contains(term) || d.name.lowercase().contains(term)) score += 10
                score += d.causes.count { it.lowercase().contains(term) } * 3
                score += d.fixes.count { it.lowercase().contains(term) } * 2
            }
            if (q.length > 3 && (d.name.lowercase().contains(q) || k.contains(q))) score += 5
            k to d to score
        }.filter { it.second > 0 }.sortedByDescending { it.second }.map { it.first }
    }

    // KUKA codes (educational)
    val kukaCodes = mapOf(
        "310" to "Safety circuit for drives not ready (X11, ESC, E-Stop, enabling switch)",
        "314" to "Encoder battery fault / RDW cable issues",
        "100" to "Общая ошибка",
        "1" to "Mastering required",
        "10" to "Safety circuit open",
        "106" to "Wire stick / short circuit",
        "150" to "Collision detected",
        "200" to "Axis / drive error",
        "250" to "Incorrect servo parameters",
        "320" to "Gas flow / welding process fault"
    )

    fun explainKukaCode(code: String): String = kukaCodes[code] ?: "Код $code — проверьте документацию KUKA и диагностику"

    fun related(procedureId: String): List<String> = when (procedureId) {
        "kcp-overview" -> listOf("mode-switch", "keypad-numpad", "hmi-keys")
        "mode-switch" -> listOf("kcp-overview", "statusbar")
        "cables" -> listOf("kcp-connect", "optics")
        else -> emptyList()
    }

    fun dailyTip(): String {
        val tips = listOf(
            "Всегда проверяйте enabling switch в центральном положении в T1/T2.",
            "Для алюминия используйте пульсирующий режим или AC TIG для очистки оксида.",
            "Heat input = (U * I * 60 * η) / (скорость * 1000) кДж/мм.",
            "Перед AUT всегда тестируйте программу в T1.",
            "E-STOP — последняя линия защиты. Код 310 часто связан с X11 и safety circuit.",
            "Для высокопрочных сталей контролируйте преднагрев и interpass temperature.",
            "Присадочный материал должен соответствовать основному и процессу (ER70S-6 для mild steel MIG).",
            "В позициях 3G/4G снижайте ток и скорость для контроля ванны.",
            "Мультипасс: первый проход — провар, последующие — заполнение с контролем interpass.",
            "Для толщины >10 мм проверяйте необходимость double-sided или backing.",
            "t8/5 — время остывания с 800 до 500 °C. Короткий t8/5 на стали с CE опаснее, чем «мало тепла».",
            "Алюминий и медь требуют больше тока: тепло уходит в деталь, старая формула 1/√k это занижала.",
            "Код 310: сначала E-STOP, enabling в среднем положении и двери, и только потом ACK.",
            "На нержавеющей держите interpass около 150 °C, даже если преднагрев не нужен."
        )
        return tips[(LocalDate.now(ZoneId.systemDefault()).dayOfYear % tips.size)]
    }

    // SM-2 improved
    fun updateSm2(quality: Int, ease: Double, interval: Int): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        val newEase = (ease + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))).coerceAtLeast(1.3)
        val newInterval = when (q) {
            5 -> (interval * newEase).toInt().coerceAtLeast(1)
            4 -> (interval * 1.2).toInt().coerceAtLeast(1)
            3 -> interval.coerceAtLeast(1)
            else -> 1
        }
        return newEase to newInterval
    }

    fun nextAction(completedIds: Set<String>): String {
        val allIds = allProcedures.map { it.id }
        val missing = allIds - completedIds
        return if (missing.isEmpty()) "Все процедуры пройдены! Повторите сложные или пройдите квиз." else "Следующая: ${allProcedures.find { it.id == missing.first() }?.title ?: missing.first()}"
    }

    fun recommendJointPrep(thicknessMm: Double, jointType: String): String = when {
        thicknessMm < 3 && jointType == "butt" -> "Тонкий лист: без разделки или минимальный зазор"
        thicknessMm in 3.0..6.0 && jointType == "butt" -> "V-разделка 60° или с небольшим притуплением"
        thicknessMm > 6 && jointType == "butt" -> "V или X-разделка, зазор 1-3 мм, притупление по толщине"
        jointType == "fillet" -> "Угловой шов: катет по требованию, без разделки или лёгкая"
        else -> "Стандартная подготовка по AWS/ISO"
    }

    data class CoolingEstimate(val t85Sec: Double, val regime: String, val note: String)

    /** Учебная t8/5 по упрощённой 3D-формуле EN 1011-2. Не заменяет расчёт WPS. */
    fun estimateCooling(heatInputKJmm: Double, preheatC: Int, jointType: String): CoolingEstimate {
        val t0 = preheatC.coerceIn(20, 280).toDouble()
        val f3 = when (jointType) {
            "fillet" -> 0.67
            "lap" -> 0.80
            "corner" -> 0.75
            else -> 0.90
        }
        val q = heatInputKJmm.coerceAtLeast(0.05)
        val raw = (6700.0 - 5.0 * t0) * q * ((1.0 / (500.0 - t0)) - (1.0 / (800.0 - t0))) * f3
        val t85 = raw.coerceIn(0.4, 80.0)
        val regime = when {
            t85 < 6.0 -> "быстрое"
            t85 > 20.0 -> "медленное"
            else -> "умеренное"
        }
        val note = when (regime) {
            "быстрое" -> "Короткий t8/5: на сталях с CE выше риск холодной трещины."
            "медленное" -> "Длинный t8/5 укрупняет зерно ЗТВ; на нержавеющих следите за сенсибилизацией."
            else -> "Охлаждение в типичном учебном окне для конструкционной стали."
        }
        return CoolingEstimate(t85, regime, note)
    }

    data class KukaPlay(val code: String, val title: String, val meaning: String, val checks: List<String>)

    val kukaPlaybook = listOf(
        KukaPlay("310", "Приводы не готовы", "Цепь безопасности разомкнута.", listOf(
            "E-STOP на пульте и шкафу отжаты",
            "Enabling switch в среднем положении, не до упора",
            "Двери ячейки закрыты, X11 замкнут",
            "ACK, затем снова Drives ON"
        )),
        KukaPlay("1", "Нужен mastering", "Ось потеряла соответствие энкодера и машинных данных.", listOf(
            "Не пускать программу до отметок",
            "Вывести ось на метку в T1",
            "Если рядом 314 — проверить батарею и RDW",
            "После mastering тестовый HOME в T1"
        )),
        KukaPlay("314", "Батарея энкодера", "Память положения под вопросом после долгого простоя.", listOf(
            "Батарея по процедуре контроллера",
            "Кабель RDC/RDW",
            "Повторный mastering обязателен"
        )),
        KukaPlay("150", "Столкновение", "Момент или слежение вышли за допуск.", listOf(
            "Осмотреть инструмент, не продолжать AUT",
            "Увести в T1 короткими шагами",
            "Сверить load data, если удар ложный",
            "ACK только на свободном пути"
        )),
        KukaPlay("106", "КЗ горелки", "Источник видит залипшую проволоку.", listOf(
            "Срезать шарик на проволоке",
            "Наконечник и сопло",
            "Поднять напряжение на полвольта",
            "Проверить массу изделия"
        )),
        KukaPlay("320", "Процесс сварки", "Нет дуги, газа или ответа источника.", listOf(
            "Газ открыт до поджига",
            "Источник в режиме робота",
            "Arc On приходит в окно ожидания"
        )),
        KukaPlay("200", "Ошибка оси/привода", "Серво или энкодер сообщает о проблеме.", listOf(
            "Проверить нагрузку и load data",
            "Осмотреть кабели моторов",
            "Не форсировать движение",
            "Если после столкновения — mastering"
        )),
        KukaPlay("250", "Параметры серво", "Неверные machine data или конфигурация.", listOf(
            "Сверить с backup",
            "Не менять без документации",
            "После изменения — тест в T1"
        ))
    )

    fun kukaGuide(code: String): KukaPlay? = kukaPlaybook.find { it.code == code.trim() }

    fun recommendPolarity(process: String, materialId: String): String {
        val mat = materials[materialId] ?: materials["mild_steel"]!!
        return when {
            process == "TIG" && mat.id.startsWith("aluminum") -> "AC (переменный) для очистки оксида"
            process == "TIG" && mat.id.contains("stainless") || mat.id.contains("titanium") -> "DCEN (прямая полярность)"
            process == "MIG" || process == "FCAW" -> "DCEP (обратная полярность) обычно"
            process == "MMA" && mat.id.contains("aluminum") -> "AC или DC+"
            process == "SAW" -> "AC или DC+ в зависимости от флюса"
            else -> "Проверьте инструкцию к источнику и WPS"
        }
    }

    fun recommendGas(process: String, materialId: String): String {
        val mat = materials[materialId] ?: materials["mild_steel"]!!
        return when {
            process == "MIG" && mat.id.contains("steel") && !mat.id.contains("stainless") -> "Ar + 15-20% CO2 или C25"
            process == "MIG" && mat.id.contains("stainless") -> "Ar + 2% CO2 или Ar + 2% O2"
            process == "MIG" && mat.id.startsWith("aluminum") -> "Чистый Ar или Ar/He"
            process == "TIG" && mat.id.startsWith("aluminum") -> "Чистый Ar"
            process == "TIG" -> "Ar или Ar/He"
            process == "FCAW" -> "CO2 или Ar/CO2"
            else -> "Согласно процессу и материалу"
        }
    }

    fun shopBrief(params: WeldParams): String {
        val calc = calculate(params)
        val cool = estimateCooling(calc.heatInputKJmm, calc.preheatC ?: 20, params.jointType)
        val play = if (calc.riskScore > 60) "Высокий риск: сверьте CE, водород и t8/5 до боевого шва." else "Явных красных флагов мало, но это всё ещё учебная оценка."
        val processNote = when (params.process) {
            "TIG" -> "TIG: высокая чистота, медленная скорость для контроля."
            "MIG" -> "MIG: следите за stick-out и газом."
            "MMA" -> "MMA: техника и очистка между проходами критичны."
            else -> "Процесс: проверяйте оборудование перед стартом."
        }
        val polarity = recommendPolarity(params.process, params.materialId)
        val gas = recommendGas(params.process, params.materialId)
        return buildString {
            append("Ток ${calc.currentA.toInt()} А, ${"%.1f".format(calc.voltageV)} В, HI ${"%.2f".format(calc.heatInputKJmm)} кДж/мм\n")
            append("t8/5 ${"%.1f".format(cool.t85Sec)} с (${cool.regime}). ${cool.note}\n")
            append("Полярность (учебно): $polarity\n")
            append("Газ (учебно): $gas\n")
            append(processNote + "\n")
            append(play)
            append("\n")
            append(recommendJointPrep(params.thicknessMm, params.jointType))
        }
    }


}
