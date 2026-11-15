package com.weldguide.pro.data

import kotlin.math.*
import java.time.LocalDate

data class Material(
    val id: String,
    val name: String,
    val density: Double = 7.8,
    val thermalCond: Double = 40.0,
    val preheatBase: Int = 0,
    val carbonEqBase: Double = 0.25,
    val notes: String = "",
    val typicalCE: Double = 0.30,
    val recommendedGas: String = "Ar/CO2",
    val polarity: String = "DC+",
    val maxInterpass: Int = 150,
    val typicalWireDia: String = "1.0-1.2 мм"
)

object SmartGuide {
    val materials = listOf(
        Material("mild", "Углеродистая сталь (S235/S275)", density = 7.85, thermalCond = 50.0, preheatBase = 0, carbonEqBase = 0.30, typicalCE = 0.32,
            notes = "Общий конструкционный. CE обычно <0.40. Хорошая свариваемость. Подходит для большинства процессов.", recommendedGas = "Ar+15-20%CO2", polarity = "DC+", maxInterpass = 250, typicalWireDia = "0.8-1.2 мм"),
        Material("highstrength", "Высокопрочная сталь (S355, S460, S690)", density = 7.85, thermalCond = 45.0, preheatBase = 50, carbonEqBase = 0.45, typicalCE = 0.48,
            notes = "Контроль водорода, подогрев по толщине и CE. Низководородные материалы. Ограничить HI <2.5 кДж/мм для S690.", recommendedGas = "Ar+15-18%CO2", polarity = "DC+", maxInterpass = 200, typicalWireDia = "1.0-1.2 мм"),
        Material("stainless304", "Нержавейка 304/308/316", density = 7.9, thermalCond = 16.0, preheatBase = 0, carbonEqBase = 0.05, typicalCE = 0.08,
            notes = "Низкий CE, избегайте перегрева и сенсибилизации. Контроль межпроходной температуры <150°C. Используйте L-grade присадку.", recommendedGas = "Ar+2%O2 или Ar+2%CO2", polarity = "DC+", maxInterpass = 150, typicalWireDia = "0.8-1.2 мм"),
        Material("duplex", "Дуплексная нержавейка (2205)", density = 7.8, thermalCond = 15.0, preheatBase = 0, carbonEqBase = 0.35, typicalCE = 0.38,
            notes = "Контроль фазового баланса (феррит 30-70%). Ограничить тепловложение 0.5-2.5 кДж/мм. Ar+N2 газ.", recommendedGas = "Ar+2%N2", polarity = "DC+", maxInterpass = 150, typicalWireDia = "1.0-1.2 мм"),
        Material("superduplex", "Супердуплекс (2507)", density = 7.8, thermalCond = 14.0, preheatBase = 0, carbonEqBase = 0.40, typicalCE = 0.42,
            notes = "Строгий контроль HI 0.5-1.5 кДж/мм. Высокий риск интерметаллидов. Чистый Ar+N2.", recommendedGas = "Ar+2-3%N2", polarity = "DC+", maxInterpass = 100, typicalWireDia = "1.0 мм"),
        Material("aluminum", "Алюминий (5083, 6061, 6082)", density = 2.7, thermalCond = 160.0, preheatBase = 50, carbonEqBase = 0.0, typicalCE = 0.0,
            notes = "Высокая теплопроводность. Обязательная очистка оксидов. AC для TIG, DC+ для MIG. Pulse рекомендуется.", recommendedGas = "Чистый Ar", polarity = "AC (TIG) / DC+ (MIG)", maxInterpass = 120, typicalWireDia = "1.0-1.6 мм"),
        Material("castiron", "Чугун", density = 7.2, thermalCond = 50.0, preheatBase = 200, carbonEqBase = 3.5, typicalCE = 3.8,
            notes = "Специальные электроды Ni, медленное охлаждение, высокий подогрев. Избегать быстрого охлаждения.", recommendedGas = "Специальный", polarity = "DC+ или AC", maxInterpass = 300, typicalWireDia = "Спец."),
        Material("titanium", "Титан (Grade 2/5)", density = 4.5, thermalCond = 17.0, preheatBase = 0, carbonEqBase = 0.0, typicalCE = 0.0,
            notes = "Критична защита газом (trailing shield + purge). Чистота. Избегать загрязнения. DC-.", recommendedGas = "Чистый Ar (99.999%)", polarity = "DC-", maxInterpass = 100, typicalWireDia = "1.0-1.6 мм"),
        Material("copper", "Медь / бронза", density = 8.9, thermalCond = 400.0, preheatBase = 100, carbonEqBase = 0.0, typicalCE = 0.0,
            notes = "Очень высокая теплопроводность. Высокий ток, подогрев. He или Ar/He для TIG.", recommendedGas = "Ar или He", polarity = "DC+", maxInterpass = 200, typicalWireDia = "1.2-1.6 мм"),
        Material("inconel", "Никелевые сплавы (Inconel 625/718)", density = 8.4, thermalCond = 12.0, preheatBase = 0, carbonEqBase = 0.1, typicalCE = 0.15,
            notes = "Низкое HI, контроль горячих трещин. Чистый Ar. Медленное охлаждение не всегда нужно. Pulse.", recommendedGas = "Чистый Ar", polarity = "DC+", maxInterpass = 150, typicalWireDia = "1.0-1.2 мм"),
        Material("hsla", "HSLA стали (S420, S500)", density = 7.85, thermalCond = 42.0, preheatBase = 75, carbonEqBase = 0.42, typicalCE = 0.45,
            notes = "Баланс прочности и вязкости. Контроль HI и водорода. Низководородные.", recommendedGas = "Ar+15-20%CO2", polarity = "DC+", maxInterpass = 180, typicalWireDia = "1.0-1.2 мм"),
        Material("9ni", "9% Ni сталь (криогенная)", density = 7.9, thermalCond = 20.0, preheatBase = 0, carbonEqBase = 0.25, typicalCE = 0.28,
            notes = "Криогенные применения. Низкое HI, чистый Ar или Ar/He. Контроль феррита. Специальные электроды.", recommendedGas = "Ar или Ar/He", polarity = "DC+", maxInterpass = 100, typicalWireDia = "1.0-1.2 мм"),
        Material("magnesium", "Магний и сплавы (AZ31, AZ91)", density = 1.8, thermalCond = 100.0, preheatBase = 150, carbonEqBase = 0.0, typicalCE = 0.0,
            notes = "Очень низкая плотность, высокая теплопроводность. Высокий риск возгорания/пористости. Чистый Ar, низкий HI, тщательная очистка. Специальные присадки.", recommendedGas = "Чистый Ar", polarity = "AC (TIG) / DC+ (MIG)", maxInterpass = 100, typicalWireDia = "1.2-1.6 мм"),
        Material("weathering", "Атмосферостойкая сталь (Corten / S355J2W)", density = 7.85, thermalCond = 45.0, preheatBase = 50, carbonEqBase = 0.42, typicalCE = 0.45,
            notes = "Патина защищает. Контроль HI и водорода. Совместимые присадки (matching Cu/Cr/Ni). Избегать чрезмерного перемешивания.", recommendedGas = "Ar+15-20%CO2", polarity = "DC+", maxInterpass = 200, typicalWireDia = "1.0-1.2 мм"),
        Material("toolsteel", "Инструментальная сталь (H13, D2, O1)", density = 7.8, thermalCond = 25.0, preheatBase = 200, carbonEqBase = 0.8, typicalCE = 0.9,
            notes = "Высокий CE, обязательный подогрев и пост-термообработка. Низководородные. Медленное охлаждение. Риск трещин высокий.", recommendedGas = "Ar+CO2 или спец.", polarity = "DC+", maxInterpass = 300, typicalWireDia = "1.0-1.2 мм")
    )

    private val tips = listOf(
        "Перед сваркой высокопрочных сталей рассчитайте углеродный эквивалент (CE IIW и Pcm) и необходимый подогрев по толщине и скованности.",
        "Для TIG алюминия используйте переменный ток (AC) с балансом 60-70% EN и тщательно очищайте поверхность от оксидной плёнки (ацетон + щётка).",
        "В режиме T1 всегда держите enabling switch в среднем положении и непрерывно наблюдайте за роботом и зоной. Reduced velocity обязательна.",
        "Heat Input (кДж/мм) = (U × I × η × 60) / (v × 1000). Для нержавейки 0.5-1.5, для дуплекса 0.5-2.5, для S690 <2.0-2.5 кДж/мм.",
        "После сварки проверяйте кратеры на горячие трещины. Используйте crater fill: уменьшите ток и заполните.",
        "В KRL: PTP для холостых, LIN/CIRC для сварки. $APO.CVEL для плавности, $VEL.CP для скорости.",
        "Всегда проверяйте зону безопасности перед Jog. Enabling + взгляд = безопасность.",
        "Для тонких листов (<3 мм) используйте pulse mode, снижайте ток, повышайте скорость.",
        "Низководородные материалы (H4/H5) критичны для CE>0.40. Храните в печи 150°C, используйте сразу.",
        "При сварке нержавейки контролируйте межпроходную T <150°C (для дуплекса <100-150°C).",
        "Для алюминия: чистый Ar, сопло Ø12-16 мм, trailing shield желателен для толстых.",
        "В симуляторе практикуйте: T1 → Drives ON → Enabling → Jog low speed → teach → test run.",
        "Для дуплексных сталей ограничивайте HI и контролируйте феррит (ферритоскоп или расчёт).",
        "При роботизированной сварке калибруйте TCP регулярно, используйте weaving (triangle, trapezoid) для толстых.",
        "Adaptive welding (seam tracking, ArcSense) компенсирует отклонения до 2-5 мм.",
        "SM-2: quality 4-5 = ease↑ interval↑; <3 = reset interval=1. Повторяйте слабые чаще.",
        "Для никелевых сплавов: низкий HI, избегать S/P загрязнений, чистый Ar, pulse.",
        "Многопроходная сварка: root с меньшим током, fill с оптимальным HI, cap с хорошим профилем.",
        "Газовый расход: 12-20 л/мин для MIG, больше для TIG с trailing. Проверяйте на утечки.",
        "Для прожога на тонких: backing bar или copper chill, pulse, высокая скорость.",
        "Положение сварки влияет на параметры: в вертикали/потолочном снижайте ток на 10-15% и используйте weaving.",
        "t8/5 — ключевой показатель: короткий (<5 с) → высокая твёрдость HAZ, длинный (>15 с) → риск трещин/низкой прочности.",
        "Stick-out (вылет): 10-15 мм для MIG 1.0-1.2 мм. Слишком большой → нестабильная дуга и пористость; слишком малый → перегрев сопла.",
        "Для магния: чистый Ar, низкий HI, тщательная очистка, избегать контакта с водой/маслом (риск возгорания).",
        "Corten: matching присадка с Cu/Cr/Ni, контроль перемешивания, чтобы патина формировалась равномерно.",
        "Инструментальные стали: высокий подогрев + PWHT обязательны. Не охлаждайте на воздухе без контроля.",
        "В вертикали вверх (PF) снижайте ток и используйте weaving; вниз (PG) — ещё осторожнее с прожогом."
    )

    fun dailyTip(): String {
        val day = LocalDate.now().toEpochDay().toInt()
        return tips[day % tips.size]
    }

    fun nextAction(completedIds: Set<String>, weakCategories: Set<String> = emptySet()): String {
        val total = allProcedures.size
        val done = completedIds.size
        val percent = if (total > 0) (done * 100 / total) else 0

        val weakHint = if (weakCategories.isNotEmpty()) {
            " Слабые темы: ${weakCategories.take(3).joinToString(", ")}. Повторите в квизе и симуляторе по SM-2."
        } else ""

        val adaptive = when {
            weakCategories.any { it.contains("calc", ignoreCase = true) || it.contains("параметр", ignoreCase = true) || it.contains("hi", ignoreCase = true) } ->
                " Рекомендуем углубиться в калькулятор параметров и t8/5."
            weakCategories.any { it.contains("krl", ignoreCase = true) || it.contains("program", ignoreCase = true) || it.contains("teach", ignoreCase = true) } ->
                " Практикуйте KRL и teach-in в симуляторе."
            weakCategories.any { it.contains("defect", ignoreCase = true) || it.contains("дефект", ignoreCase = true) || it.contains("диагност", ignoreCase = true) } ->
                " Потренируйте диагностику дефектов в калькуляторе."
            weakCategories.any { it.contains("safety", ignoreCase = true) || it.contains("безопас", ignoreCase = true) || it.contains("enabling", ignoreCase = true) } ->
                " Повторите процедуры безопасности и enabling."
            else -> ""
        }

        return when {
            done == 0 -> "Начните с обзора пульта KCP и базовых элементов управления. Безопасность — приоритет."
            percent < 20 -> "Отличный старт! Продолжайте уроки по интерфейсу, режимам T1/T2/AUT и enabling. Выполнено $done/$total ($percent%).$weakHint$adaptive"
            percent < 40 -> "Хороший прогресс. Изучите режимы работы, enabling и базовое программирование KRL.$weakHint$adaptive"
            percent < 60 -> "Переходите к программированию KRL, сварочным процедурам и практике в симуляторе. Практикуйте teach-in.$adaptive"
            percent < 80 -> "Углубляйтесь в сварочные сценарии, диагностику и продвинутые параметры. Используйте умный калькулятор.$adaptive"
            completedIds.none { it.contains("program") || it.contains("welding") || it.contains("krl") } ->
                "Рекомендуем изучить программирование и сварочные сценарии для полной картины."
            else -> "Превосходно! Повторите слабые темы по SM-2, попрактикуйтесь в симуляторе или изучите продвинутые параметры в калькуляторе.$weakHint$adaptive"
        }
    }

    fun updateSm2(quality: Int, ease: Double, interval: Int): Pair<Double, Int> {
        val q = quality.coerceIn(0, 5)
        val newEase = (ease + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))).coerceAtLeast(1.3)
        val newInterval = when {
            q < 3 -> 1
            interval == 1 -> 6
            else -> (interval * newEase).toInt().coerceAtLeast(1)
        }
        return newEase to newInterval
    }

    fun carbonEquivalent(c: Double, mn: Double, si: Double = 0.0, cr: Double = 0.0, ni: Double = 0.0, mo: Double = 0.0, cu: Double = 0.0, v: Double = 0.0, b: Double = 0.0): Double {
        val base = c + mn / 6.0 + (cr + mo + v) / 5.0 + (ni + cu) / 15.0 + si / 24.0
        return if (b > 0) base + b * 5.0 else base
    }

    fun carbonEquivalentPcm(c: Double, si: Double, mn: Double, cu: Double, ni: Double, cr: Double, mo: Double, v: Double, b: Double): Double {
        return c + si / 30.0 + (mn + cu + cr) / 20.0 + ni / 60.0 + mo / 15.0 + v / 10.0 + 5 * b
    }

    fun recommendedPreheat(ce: Double, thicknessMm: Double, hydrogenLow: Boolean = true, jointRestraint: String = "normal", position: String = "flat"): Int {
        var base = when {
            ce < 0.35 && thicknessMm <= 25 -> 0
            ce < 0.40 -> if (thicknessMm > 30) 50 else 0
            ce < 0.45 -> if (thicknessMm > 20) 75 else 50
            ce < 0.50 -> if (thicknessMm > 15) 100 else 75
            ce < 0.60 -> if (thicknessMm > 12) 150 else 100
            ce < 0.70 -> if (thicknessMm > 10) 200 else 150
            else -> 250
        }
        if (!hydrogenLow) base += 50
        if (jointRestraint.equals("high", ignoreCase = true)) base += 50
        if (position.lowercase() in listOf("vertical", "overhead", "pf", "pe", "pd")) base += 25
        return base.coerceAtMost(350)
    }

    fun heatInput(voltage: Double, amperage: Double, travelSpeedMmPerMin: Double, efficiency: Double = 0.8): Double {
        if (travelSpeedMmPerMin <= 0.0) return 0.0
        return (voltage * amperage * efficiency * 60.0) / (travelSpeedMmPerMin * 1000.0)
    }

    fun estimateCoolingTime(heatInputKjMm: Double, thicknessMm: Double, preheatC: Double = 20.0, position: String = "flat"): String {
        val factor = if (thicknessMm > 25) 1.0 else 1.0 + (25 - thicknessMm) / 50.0
        val posFactor = when (position.lowercase()) {
            "vertical", "overhead", "pf", "pe" -> 0.9
            else -> 1.0
        }
        val t85 = (heatInputKjMm * 4500.0 / (500.0 - preheatC.coerceAtMost(400.0))) * factor * (1.0 + (preheatC - 20.0) / 200.0) * posFactor
        val hardnessHint = when {
            t85 > 15 -> " (риск низкой твёрдости / трещин / крупного зерна)"
            t85 < 5 -> " (риск высокой твёрдости HAZ / мартенсита)"
            else -> " (оптимально для многих конструкционных сталей)"
        }
        return "Ориентировочное t8/5: ~${"%.1f".format(t85.coerceIn(1.0, 60.0))} с$hardnessHint (учебная оценка, сверяйте с WPS / EN 1011)"
    }

    fun wireFeedSpeed(amperage: Double, wireDiameterMm: Double = 1.2, process: String = "MIG"): String {
        val factor = when (process.uppercase()) {
            "MIG", "GMAW" -> 0.038
            "TIG" -> 0.0
            "FLUX", "FCAW" -> 0.032
            else -> 0.035
        }
        if (factor == 0.0) return "Для TIG скорость подачи не применяется (ручная присадка)."
        val wfs = amperage * factor / (wireDiameterMm * wireDiameterMm)
        return "Ориентир WFS: ~${"%.1f".format(wfs)} м/мин (для Ø${wireDiameterMm} мм, $process)"
    }

    fun depositionRate(amperage: Double, wireDiameterMm: Double, process: String = "MIG"): String {
        val eff = when (process.uppercase()) {
            "MIG", "GMAW" -> 0.95
            "FLUX", "FCAW" -> 0.85
            else -> 0.9
        }
        val density = 7.85
        val area = Math.PI * (wireDiameterMm / 2).pow(2)
        val wfs = amperage * 0.038 / (wireDiameterMm * wireDiameterMm)
        val rate = wfs * 1000 * area * density * eff / 1000 / 1000
        return "Ориентир deposition rate: ~${"%.1f".format(rate)} кг/ч"
    }

    fun estimatePasses(thicknessMm: Double, process: String = "MIG", jointType: String = "butt"): String {
        val basePasses = when {
            thicknessMm <= 3 -> 1
            thicknessMm <= 6 -> 2
            thicknessMm <= 12 -> 3
            thicknessMm <= 20 -> 4
            else -> (thicknessMm / 4.5).toInt().coerceAtLeast(5)
        }
        val adjusted = when (jointType.lowercase()) {
            "fillet", "угловой" -> (basePasses * 0.7).toInt().coerceAtLeast(1)
            "lap", "нахлёст" -> (basePasses * 0.8).toInt().coerceAtLeast(1)
            else -> basePasses
        }
        return "Ориентир проходов: ~$adjusted (для $thicknessMm мм, $process, $jointType). Root + fill + cap."
    }

    fun gasFlow(process: String = "MIG", materialId: String = "mild", thicknessMm: Double = 10.0): String {
        val base = when (process.uppercase()) {
            "TIG", "GTAW" -> 8 to 15
            "MIG", "GMAW" -> 12 to 20
            "FLUX", "FCAW" -> 15 to 25
            else -> 12 to 18
        }
        val extra = when {
            materialId in listOf("aluminum", "titanium", "magnesium") -> " + trailing shield / purge для критичных зон"
            thicknessMm > 15 -> " (увеличьте при толстых и сквозняках)"
            else -> ""
        }
        return "Расход газа: ${base.first}-${base.second} л/мин$extra. Проверяйте утечки и чистоту сопла."
    }

    fun stickOutNote(wireDiameterMm: Double = 1.2, process: String = "MIG"): String {
        if (process.uppercase() == "TIG") return "Для TIG stick-out не применяется (вольфрамовый электрод)."
        val recommended = when {
            wireDiameterMm <= 0.9 -> "8-12 мм"
            wireDiameterMm <= 1.2 -> "10-15 мм"
            else -> "12-20 мм"
        }
        return "Рекомендуемый stick-out (вылет): $recommended. Слишком большой → нестабильная дуга/пористость; слишком малый → перегрев контактного наконечника."
    }

    fun diagnoseDefect(defect: String): String {
        val d = defect.lowercase().trim()
        val diagnoses = mutableListOf<String>()
        var score = 0

        if (d.contains("порист") || d.contains("porosity") || d.contains("gas") || d.contains("blowhole") || d.contains("пузыр")) {
            diagnoses.add("Пористость: чистота кромок (масло, ржавчина, краска), расход газа 15-20 л/мин, влажность, сквозняки, оксиды (Al — щётка). Увеличьте ток или уменьшите скорость. Проверьте сопло. Для Al — trailing.")
            score += 2
        }
        if (d.contains("трещин") || d.contains("crack") || d.contains("кратер") || d.contains("hot") || d.contains("cold") || d.contains("горяч") || d.contains("холодн")) {
            diagnoses.add("Трещины: снизьте HI, подогрев по CE, низководородные (H4), crater fill, контроль t8/5. Холодные — водород + скованность. Горячие — низкий S/P, правильная присадка.")
            score += 3
        }
        if (d.contains("непровар") || d.contains("lack") || d.contains("fusion") || d.contains("penetration") || d.contains("incomplete") || d.contains("непровар") || d.contains("несплавлен")) {
            diagnoses.add("Непровар / incomplete fusion: увеличьте ток/напряжение, снизьте скорость, правильный угол и stick-out, очистка, достаточный зазор. Для root — меньший диаметр/ток + backing.")
            score += 3
        }
        if (d.contains("подрез") || d.contains("undercut") || d.contains("подрезан")) {
            diagnoses.add("Подрез (undercut): снизьте ток/напряжение, уменьшите скорость, правильный угол горелки, weaving. В вертикали/потолочном — особенно осторожно.")
            score += 2
        }
        if (d.contains("брызг") || d.contains("spatter") || d.contains("разбрызг")) {
            diagnoses.add("Брызги: оптимизируйте напряжение (короткая дуга), газ (больше Ar), ток, stick-out, очистка. Pulse mode снижает брызги. Антипригарный спрей.")
            score += 1
        }
        if (d.contains("шлак") || d.contains("slag") || d.contains("включ")) {
            diagnoses.add("Шлаковые включения: правильный угол, достаточный ток, очистка предыдущего прохода, правильная техника (не "толкать" шлак). Для FCAW/SMAW — удаляйте шлак между проходами.")
            score += 2
        }
        if (d.contains("наплыв") || d.contains("overlap") || d.contains("наплыв") || d.contains("подтёк")) {
            diagnoses.add("Наплыв / overlap: снизьте ток, увеличьте скорость, правильный угол, weaving. Избегайте избыточного наплавления.")
            score += 1
        }
        if (d.contains("underfill") || d.contains("недозаполн") || d.contains("недостаточн") || d.contains("вогнут")) {
            diagnoses.add("Underfill / недостаточное заполнение: добавьте проходы, увеличьте ток/скорость подачи, правильный профиль канавки. Cap должен быть слегка выпуклым.")
            score += 2
        }
        if (d.contains("прожог") || d.contains("burn") || d.contains("through") || d.contains("прожег") || d.contains("проплав")) {
            diagnoses.add("Прожог: снизьте ток, увеличьте скорость, pulse, backing bar / copper chill, меньший зазор. Для тонких — короткий stick-out и контроль дуги.")
            score += 3
        }
        if (d.contains("деформ") || d.contains("distort") || d.contains("короблен") || d.contains("усадк")) {
            diagnoses.add("Деформации: снизьте HI, симметричная сварка, прихваты, правильная последовательность проходов, зажимы, предварительный изгиб. Многопроход с контролем interpass.")
            score += 2
        }
        if (d.contains("сенсибил") || d.contains("sensitiz") || d.contains("межкристал")) {
            diagnoses.add("Сенсибилизация (нержавейка): низкий HI, interpass <150°C, L-grade / стабилизированные присадки, быстрое охлаждение в критическом диапазоне.")
            score += 2
        }
        if (d.contains("arc blow") || d.contains("магнит") || d.contains("дугов") || d.contains("отклон")) {
            diagnoses.add("Arc blow: измените полярность/заземление, уменьшите ток, используйте AC если возможно, правильное расположение массы, demagnetize.")
            score += 2
        }
        if (d.contains("wire stick") || d.contains("залип") || d.contains("прилип") || d.contains("stub")) {
            diagnoses.add("Залипание проволоки: проверьте tip, stick-out, ток/напряжение, подачу. Очистите наконечник, проверьте liner и drive rolls.")
            score += 1
        }

        if (diagnoses.isEmpty()) {
            return "Не удалось распознать конкретный дефект. Опишите подробнее (пористость, трещина, непровар, подрез, брызги, шлак, прожог, деформация...). Или укажите код/симптом."
        }

        val severity = when {
            score >= 5 -> "ВЫСОКАЯ"
            score >= 3 -> "СРЕДНЯЯ"
            else -> "НИЗКАЯ/СРЕДНЯЯ"
        }
        val header = "Диагностика (серьёзность: $severity, score=$score):\n"
        return header + diagnoses.joinToString("\n\n") + "\n\nВсегда сверяйте с WPS и при необходимости проводите NDT."
    }

    fun recommendParameters(materialId: String, thicknessMm: Double, process: String = "MIG", position: String = "flat"): String {
        val mat = materials.find { it.id == materialId } ?: materials.first()
        val pos = position.lowercase()
        val posFactor = when {
            pos in listOf("vertical", "overhead", "pf", "pe", "pd") -> 0.85 to 0.90
            else -> 1.0 to 1.0
        }

        val baseAmps = when (process.uppercase()) {
            "MIG", "GMAW" -> thicknessMm * 35.0 to thicknessMm * 45.0
            "TIG", "GTAW" -> thicknessMm * 30.0 to thicknessMm * 40.0
            "STICK", "SMAW" -> thicknessMm * 30.0 to thicknessMm * 40.0
            "FLUX", "FCAW" -> thicknessMm * 32.0 to thicknessMm * 42.0
            else -> thicknessMm * 35.0 to thicknessMm * 45.0
        }
        val ampsLow = (baseAmps.first * posFactor.first).toInt().coerceAtLeast(40)
        val ampsHigh = (baseAmps.second * posFactor.second).toInt()

        val volts = when (process.uppercase()) {
            "MIG", "GMAW" -> 18.0 + thicknessMm * 0.4 to 22.0 + thicknessMm * 0.5
            "TIG" -> 10.0 to 16.0
            else -> 20.0 to 28.0
        }

        val preheat = recommendedPreheat(mat.typicalCE, thicknessMm, true, "normal", position)
        val passes = estimatePasses(thicknessMm, process, "butt")
        val gas = gasFlow(process, materialId, thicknessMm)
        val stick = stickOutNote(1.2, process)

        return buildString {
            appendLine("Материал: ${mat.name}")
            appendLine("Процесс: $process | Положение: $position")
            appendLine("Ток: $ampsLow–$ampsHigh А (скорректировано по положению)")
            appendLine("Напряжение (ориентир): ${"%.1f".format(volts.first)}–${"%.1f".format(volts.second)} В")
            appendLine("Полярность: ${mat.polarity}")
            appendLine("Газ: ${mat.recommendedGas}")
            appendLine(gas)
            appendLine("Подогрев (ориентир): ${preheat}°C (по typical CE=${mat.typicalCE})")
            appendLine("Max interpass: ${mat.maxInterpass}°C")
            appendLine("Типичный диаметр проволоки/электрода: ${mat.typicalWireDia}")
            appendLine(passes)
            appendLine(stick)
            appendLine("Примечания: ${mat.notes}")
            if (pos in listOf("vertical", "overhead", "pf", "pe")) {
                appendLine("Положение: снижен ток, рекомендуется weaving, контроль провисания.")
            }
        }.trim()
    }

    fun smartRecommendation(materialId: String, thickness: Double, process: String, jointType: String = "butt", position: String = "flat"): String {
        val base = recommendParameters(materialId, thickness, process, position)
        val mat = materials.find { it.id == materialId } ?: materials.first()
        val riskNotes = mutableListOf<String>()

        if (mat.typicalCE > 0.45) riskNotes.add("Высокий CE → контроль водорода и подогрева критичен.")
        if (thickness > 20) riskNotes.add("Толстый металл → многопроход, контроль interpass и деформаций.")
        if (position.lowercase() in listOf("vertical", "overhead", "pf", "pe")) riskNotes.add("Сложное положение → сниженный ток, weaving, опытный оператор.")
        if (materialId in listOf("duplex", "superduplex")) riskNotes.add("Дуплекс/супердуплекс → жёсткий контроль HI и феррита.")
        if (materialId == "aluminum" || materialId == "magnesium") riskNotes.add("Высокая теплопроводность → очистка оксидов обязательна, pulse рекомендуется.")
        if (materialId == "toolsteel") riskNotes.add("Инструментальная сталь → PWHT почти всегда требуется.")

        val jointNote = when (jointType.lowercase()) {
            "fillet", "угловой" -> "Угловой шов: обычно меньше проходов, следите за катетом и вогнутостью."
            "lap", "нахлёст" -> "Нахлёст: контроль overlap и полного проплавления кромки."
            "t", "тавровый" -> "Тавровый: root access важен, возможны подрезы на стенке."
            else -> "Стыковой: root + fill + cap, контроль усиления."
        }

        return buildString {
            appendLine(base)
            appendLine()
            appendLine("Тип соединения: $jointType — $jointNote")
            if (riskNotes.isNotEmpty()) {
                appendLine()
                appendLine("Риски / внимание:")
                riskNotes.forEach { appendLine("• $it") }
            }
            appendLine()
            appendLine("Учебная рекомендация. Обязательно сверяйте с утверждённым WPS, AWS D1.1 / ISO и реальными испытаниями.")
        }.trim()
    }
}
