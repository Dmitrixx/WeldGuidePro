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
            notes = "Криогенные применения. Низкое HI, чистый Ar или Ar/He. Контроль феррита. Специальные электроды.", recommendedGas = "Ar или Ar/He", polarity = "DC+", maxInterpass = 100, typicalWireDia = "1.0-1.2 мм")
    )

    private val tips = listOf(
        "Перед сваркой высокопрочных сталей рассчитайте углеродный эквивалент (CE IIW и Pcm) и необходимый подогрев по толщине и скованности.",
        "Для TIG алюминия используйте переменный ток (AC) с балансом 60-70% EN и тщательно очищайте поверхность от оксидной плёнки (ацетон + щётка).",
        "В режиме T1 всегда держите enabling switch в среднем положении и непрерывно наблюдайте за роботом и зоной. Reduced velocity обязательна.",
        "Heat Input (кДж/мм) = (U × I × η × 60) / (v × 1000). Для нержавейки 0.5-1.5, для дуплекса 0.5-2.5, для S690 <2.0-2.5 кДж/мм.",
        "После сварки проверяйте кратеры на горячие трещины. Используйте crater fill: уменьшите ток и заполните.",
        "В KRL: PTP для холостых, LIN/CIRC для сварки. \\$APO.CVEL для плавности, \\$VEL.CP для скорости.",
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
        "t8/5 — ключевой показатель: короткий (<5 с) → высокая твёрдость HAZ, длинный (>15 с) → риск трещин/низкой прочности."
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
            " Слабые темы: ${weakCategories.take(3).joinToString(\", \")}. Повторите в квизе и симуляторе по SM-2."
        } else ""

        val adaptive = if (weakCategories.any { it.contains(\"calc\") || it.contains(\"параметр\") }) {
            " Рекомендуем углубиться в калькулятор параметров."
        } else if (weakCategories.any { it.contains(\"krl\") || it.contains(\"program\") }) {
            " Практикуйте KRL и teach-in в симуляторе."
        } else ""

        return when {
            done == 0 -> "Начните с обзора пульта KCP и базовых элементов управления. Безопасность — приоритет."
            percent < 20 -> "Отличный старт! Продолжайте уроки по интерфейсу, режимам T1/T2/AUT и enabling. Выполнено $done/$total ($percent%).$weakHint$adaptive"
            percent < 40 -> "Хороший прогресс. Изучите режимы работы, enabling и базовое программирование KRL.$weakHint$adaptive"
            percent < 60 -> "Переходите к программированию KRL, сварочным процедурам и практике в симуляторе. Практикуйте teach-in.$adaptive"
            percent < 80 -> "Углубляйтесь в сварочные сценарии, диагностику и продвинутые параметры. Используйте умный калькулятор.$adaptive"
            completedIds.none { it.contains(\"program\") || it.contains(\"welding\") || it.contains(\"krl\") } -> "Рекомендуем изучить программирование и сварочные сценарии для полной картины."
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

    fun recommendedPreheat(ce: Double, thicknessMm: Double, hydrogenLow: Boolean = true, jointRestraint: String = \"normal\", position: String = \"flat\"): Int {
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
        if (jointRestraint == \"high\") base += 50
        if (position in listOf(\"vertical\", \"overhead\")) base += 25
        return base.coerceAtMost(300)
    }

    fun heatInput(voltage: Double, amperage: Double, travelSpeedMmPerMin: Double, efficiency: Double = 0.8): Double {
        if (travelSpeedMmPerMin <= 0.0) return 0.0
        return (voltage * amperage * efficiency * 60.0) / (travelSpeedMmPerMin * 1000.0)
    }

    fun estimateCoolingTime(heatInputKjMm: Double, thicknessMm: Double, preheatC: Double = 20.0): String {
        val t0 = preheatC + 273.15
        val factor = if (thicknessMm > 25) 1.0 else 1.0 + (25 - thicknessMm) / 50.0
        val t85 = (heatInputKjMm * 4500.0 / (500.0 - preheatC.coerceAtMost(400.0))) * factor * (1.0 + (preheatC - 20.0) / 200.0)
        val hardnessHint = when {
            t85 > 15 -> \" (риск низкой твёрдости / трещин)\"
            t85 < 5 -> \" (риск высокой твёрдости HAZ / мартенсита)\"
            else -> \" (оптимально для многих сталей)\"
        }
        return \"Ориентировочное t8/5: ~${\"%.1f\".format(t85.coerceIn(1.0, 60.0))} с$hardnessHint (учебная оценка, сверяйте с WPS)\"
    }

    fun wireFeedSpeed(amperage: Double, wireDiameterMm: Double = 1.2, process: String = \"MIG\"): String {
        val factor = when (process.uppercase()) {
            \"MIG\", \"GMAW\" -> 0.038
            \"TIG\" -> 0.0
            \"FLUX\", \"FCAW\" -> 0.032
            else -> 0.035
        }
        if (factor == 0.0) return \"Для TIG скорость подачи не применяется (ручная присадка).\"
        val wfs = amperage * factor / (wireDiameterMm * wireDiameterMm)
        return \"Ориентир WFS: ~${\"%.1f\".format(wfs)} м/мин (для Ø${wireDiameterMm} мм, $process)\"
    }

    fun depositionRate(amperage: Double, wireDiameterMm: Double, process: String = \"MIG\"): String {
        val eff = when (process.uppercase()) {
            \"MIG\", \"GMAW\" -> 0.95
            \"FLUX\", \"FCAW\" -> 0.85
            else -> 0.9
        }
        val density = 7.85
        val area = Math.PI * (wireDiameterMm / 2).pow(2)
        val wfs = amperage * 0.038 / (wireDiameterMm * wireDiameterMm)
        val rate = wfs * 1000 * area * density * eff / 1000 / 1000
        return \"Ориентир deposition rate: ~${\"%.1f\".format(rate)} кг/ч\"
    }

    fun estimatePasses(thicknessMm: Double, process: String = \"MIG\", jointType: String = \"butt\"): String {
        val basePasses = when {
            thicknessMm <= 3 -> 1
            thicknessMm <= 6 -> 2
            thicknessMm <= 12 -> 3
            thicknessMm <= 20 -> 4
            else -> (thicknessMm / 4.5).toInt().coerceAtLeast(5)
        }
        val adjusted = when (jointType.lowercase()) {
            \"fillet\" -> (basePasses * 0.7).toInt().coerceAtLeast(1)
            else -> basePasses
        }
        return \"Ориентир проходов: ~$adjusted (для $thicknessMm мм, $process, $jointType). Root + fill + cap.\"
    }

    fun diagnoseDefect(defect: String): String {
        val d = defect.lowercase().trim()
        val diagnoses = mutableListOf<String>()
        var score = 0

        if (d.contains(\"порист\") || d.contains(\"porosity\") || d.contains(\"gas\") || d.contains(\"blow\")) {
            diagnoses.add(\"Пористость: чистота кромок (удалить масло, ржавчину, краску), расход газа 15-20 л/мин, влажность (<40% RH), сквозняки, оксиды (Al — щётка). Увеличьте ток или уменьшите скорость. Проверьте сопло на засорение. Для Al — trailing.\")
            score += 2
        }
        if (d.contains(\"трещин\") || d.contains(\"crack\") || d.contains(\"кратер\") || d.contains(\"hot\") || d.contains(\"cold\")) {
            diagnoses.add(\"Трещины: снизьте HI, обеспечьте подогрев по CE, низководородные материалы (H4), правильное заполнение кратера (crater fill), контроль скорости охлаждения (t8/5). Для холодных — водород + скованность. Для горячих — низкий S/P.\")
            score += 3
        }
        if (d.contains(\"непровар\") || d.contains(\"lack\") || d.contains(\"fusion\") || d.contains(\"penetration\") || d.contains(\"incomplete\")) {
            diagnoses.add(\"Непровар: увеличьте ток/напряжение, уменьшите скорость, улучшите подготовку (угол 60-70°, зазор 1-3 мм, root face 1-2 мм), положение горелки (push/pull), вылет 10-15 мм. Для root — меньший ток + backing.\")
            score += 2
        }
        if (d.contains(\"брызг\") || d.contains(\"spatter\")) {
            diagnoses.add(\"Брызги: оптимизируйте U/I (короткая дуга для short-circuit), полярность DC+, вылет, газ (меньше CO2), наконечник. Anti-spatter spray. Pulse mode снижает брызги на 50-70%.\")
            score += 1
        }
        if (d.contains(\"подрез\") || d.contains(\"undercut\")) {
            diagnoses.add(\"Подрез: уменьшите ток/скорость, улучшите угол горелки (5-15° push), больше присадки или weaving с паузами на краях. Для fillet — 45°.\")
            score += 1
        }
        if (d.contains(\"деформац\") || d.contains(\"distort\") || d.contains(\"warp\") || d.contains(\"shrink\")) {
            diagnoses.add(\"Деформации: снизьте HI, прихватки каждые 100-200 мм, последовательность (backstep, balanced, skip), зажимы/фиксаторы, контролируемое охлаждение. Симметричная сварка с двух сторон.\")
            score += 2
        }
        if (d.contains(\"прожог\") || d.contains(\"burn\") || d.contains(\"melt\") || d.contains(\"through\")) {
            diagnoses.add(\"Прожог: снизьте ток, увеличьте скорость, pulse mode, backing bar (copper), thinner settings. Для тонких <2 мм — TIG или pulse MIG. Вылет больше.\")
            score += 2
        }
        if (d.contains(\"сенсиб\") || d.contains(\"sensit\")) {
            diagnoses.add(\"Сенсибилизация (нержавейка): контролируйте межпроходную T <150°C, низкое HI <1.5 кДж/мм, правильный присадочный (308L/316L или Nb/Ti стабилизированный).\")
            score += 2
        }
        if (d.contains(\"шлак\") || d.contains(\"slag\") || d.contains(\"inclusion\")) {
            diagnoses.add(\"Шлаковые включения: лучше очистка между проходами (щётка, шлифовка), правильный угол, достаточный ток для всплытия шлака. Для FCAW — правильный вылет.\")
            score += 1
        }
        if (d.contains(\"наплыв\") || d.contains(\"overlap\") || d.contains(\"reinforcement\")) {
            diagnoses.add(\"Наплыв / избыточное усиление: уменьшите скорость подачи присадки или увеличьте скорость сварки. Лучший контроль ванны. Оптимальный профиль — 1-2 мм reinforcement.\")
            score += 1
        }
        if (d.contains(\"underfill\") || d.contains(\"незаполн\") || d.contains(\"concave\")) {
            diagnoses.add(\"Незаполнение / вогнутость: увеличьте присадку или уменьшите скорость. Проверьте подготовку кромок.\")
            score += 1
        }

        val severity = when {
            score >= 5 -> \"Высокий приоритет исправления.\"
            score >= 3 -> \"Средний приоритет.\"
            else -> \"\"
        }
        return if (diagnoses.isNotEmpty()) (diagnoses.joinToString(\"\\n\\n\") + if (severity.isNotEmpty()) \"\\n\\n$severity\" else \"\") else
            \"Опишите дефект точнее (пористость, трещина, непровар, брызги, подрез, шлак, прожог...). Проверьте параметры, подготовку кромок, газ, соответствие WPS. Для сложных случаев используйте NDT (VT, PT, UT, RT, MT).\"
    }

    fun recommendParameters(materialId: String, thicknessMm: Double, process: String = \"MIG\", position: String = \"flat\"): String {
        val mat = materials.find { it.id == materialId } ?: materials.first()
        var baseAmps = when (process.uppercase()) {
            \"MIG\", \"GMAW\" -> (thicknessMm * 35 + 80).coerceIn(60.0, 350.0)
            \"TIG\", \"GTAW\" -> (thicknessMm * 25 + 45).coerceIn(35.0, 250.0)
            \"STICK\", \"SMAW\" -> (thicknessMm * 28 + 65).coerceIn(50.0, 300.0)
            \"FLUX\", \"FCAW\" -> (thicknessMm * 37 + 90).coerceIn(70.0, 400.0)
            else -> thicknessMm * 32 + 90
        }
        if (position in listOf(\"vertical\", \"overhead\")) baseAmps *= 0.85
        val voltage = when (process.uppercase()) {
            \"MIG\", \"GMAW\" -> 16.5 + baseAmps / 30
            \"TIG\", \"GTAW\" -> 10 + baseAmps / 40
            else -> 18 + baseAmps / 35
        }
        val preheat = recommendedPreheat(mat.typicalCE, thicknessMm, position = position)
        val hiEstimate = heatInput(voltage, baseAmps, 250.0)
        val gas = mat.recommendedGas
        val polarity = mat.polarity
        val interpass = mat.maxInterpass
        val wire = mat.typicalWireDia
        val passes = estimatePasses(thicknessMm, process)

        return \"\"\"
            Материал: ${mat.name}
            Процесс: $process | Толщина: ${thicknessMm} мм | Положение: $position
            Ориентир тока: ~${baseAmps.toInt()} А
            Напряжение: ~${\"%.1f\".format(voltage)} В
            Подогрев: ~${preheat}°C
            Макс. межпроходная: ~${interpass}°C
            Ориентир HI: ~${\"%.2f\".format(hiEstimate)} кДж/мм (при ~250 мм/мин)
            Газ: $gas | Полярность: $polarity
            Диаметр проволоки/электрода: $wire
            $passes
            ${mat.notes}
            Примечание: значения учебные. Всегда сверяйте с WPS, AWS D1.1 / ISO 9606 и тестируйте на образцах.
        \"\"\".trimIndent()
    }

    fun smartRecommendation(materialId: String, thickness: Double, process: String, jointType: String = \"butt\", position: String = \"flat\"): String {
        val base = recommendParameters(materialId, thickness, process, position)
        val extra = when (jointType.lowercase()) {
            \"fillet\" -> \"Для углового шва: угол горелки 40-50°, weaving или multi-pass для толстых. Контроль катета (equal leg). Push technique.\"
            \"lap\" -> \"Нахлёсточный: контролируйте проплавление нижней детали, возможны подрезы на верхней. Достаточный вылет, угол 60-70°.\"
            \"t\" -> \"Т-образное: хорошая подготовка, multi-pass для толстых, контроль проплавления root. Weaving.\"
            else -> \"Стыковой: хорошая подготовка кромок (V 60°, U для толстых), root pass с меньшим током (70-80% fill). Backing или поддув при необходимости. Cap с хорошим профилем.\"
        }
        val posNote = when (position.lowercase()) {
            \"vertical\", \"overhead\" -> \" В вертикали/потолочном: сниженный ток, weaving, контроль ванны.\"
            else -> \"\"
        }
        return \"$base\\n\\nТип соединения: $extra$posNote\"
    }
}
