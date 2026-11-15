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
    val polarity: String = "DC+"
)

object SmartGuide {
    val materials = listOf(
        Material("mild", "Углеродистая сталь (S235/S275)", density = 7.85, thermalCond = 50.0, preheatBase = 0, carbonEqBase = 0.30, typicalCE = 0.32,
            notes = "Общий конструкционный. CE обычно <0.40. Хорошая свариваемость.", recommendedGas = "Ar+18%CO2", polarity = "DC+"),
        Material("highstrength", "Высокопрочная сталь (S355, S460)", density = 7.85, thermalCond = 45.0, preheatBase = 50, carbonEqBase = 0.45, typicalCE = 0.48,
            notes = "Контроль водорода, подогрев по толщине и CE. Низководородные материалы.", recommendedGas = "Ar+18%CO2", polarity = "DC+"),
        Material("stainless304", "Нержавейка 304/308/316", density = 7.9, thermalCond = 16.0, preheatBase = 0, carbonEqBase = 0.05, typicalCE = 0.08,
            notes = "Низкий CE, избегайте перегрева и сенсибилизации. Контроль межпроходной температуры.", recommendedGas = "Ar+2%O2 или Ar+2%CO2", polarity = "DC+"),
        Material("duplex", "Дуплексная нержавейка (2205)", density = 7.8, thermalCond = 15.0, preheatBase = 0, carbonEqBase = 0.35, typicalCE = 0.38,
            notes = "Контроль фазового баланса. Ограничить тепловложение 0.5-2.5 кДж/мм.", recommendedGas = "Ar+2%N2", polarity = "DC+"),
        Material("aluminum", "Алюминий (5083, 6061, 6082)", density = 2.7, thermalCond = 160.0, preheatBase = 50, carbonEqBase = 0.0, typicalCE = 0.0,
            notes = "Высокая теплопроводность. Обязательная очистка оксидов. AC для TIG.", recommendedGas = "Чистый Ar", polarity = "AC (TIG) / DC+ (MIG)"),
        Material("castiron", "Чугун", density = 7.2, thermalCond = 50.0, preheatBase = 200, carbonEqBase = 3.5, typicalCE = 3.8,
            notes = "Специальные электроды Ni, медленное охлаждение, высокий подогрев.", recommendedGas = "Специальный", polarity = "DC+ или AC"),
        Material("titanium", "Титан (Grade 2/5)", density = 4.5, thermalCond = 17.0, preheatBase = 0, carbonEqBase = 0.0, typicalCE = 0.0,
            notes = "Критична защита газом (trailing shield). Чистота. Избегать загрязнения.", recommendedGas = "Чистый Ar (99.999%)", polarity = "DC-"),
        Material("copper", "Медь / бронза", density = 8.9, thermalCond = 400.0, preheatBase = 100, carbonEqBase = 0.0, typicalCE = 0.0,
            notes = "Очень высокая теплопроводность. Высокий ток, подогрев.", recommendedGas = "Ar или He", polarity = "DC+")
    )

    private val tips = listOf(
        "Перед сваркой высокопрочных сталей рассчитайте углеродный эквивалент (CE) и необходимый подогрев по толщине.",
        "Для TIG алюминия используйте переменный ток (AC) и тщательно очищайте поверхность от оксидной плёнки.",
        "В режиме T1 всегда держите enabling switch в среднем положении и непрерывно наблюдайте за роботом и зоной.",
        "Heat Input (кДж/мм) = (U × I × η × 60) / (v × 1000). Контролируйте для предотвращения трещин и деформаций. Для нержавейки обычно 0.5-1.5 кДж/мм.",
        "После сварки проверяйте кратеры на горячие трещины, особенно на высоколегированных и высокопрочных сталях. Заполняйте кратер правильно (crater fill).",
        "В KRL: PTP — для быстрых холостых перемещений, LIN/CIRC — для точных сварочных траекторий. Используйте $APO.CVEL для плавности.",
        "Всегда проверяйте зону безопасности перед Jog. Enabling + взгляд на робота = безопасность. Используйте reduced velocity.",
        "Для тонких листов снижайте ток и повышайте скорость сварки, чтобы избежать прожогов и деформаций. Используйте pulse для контроля.",
        "Низководородные электроды и проволока критичны для высокопрочных сталей — храните в сухом месте (печь 150°C).",
        "При сварке нержавейки контролируйте межпроходную температуру <150°C, чтобы избежать сенсибилизации и потери коррозионной стойкости.",
        "Для алюминия используйте чистый аргон и правильный диаметр сопла для хорошей защиты. Trailing shield желателен.",
        "В симуляторе практикуйте последовательности: T1 → Drives ON → Enabling → Jog на малой скорости → teach points.",
        "Для дуплексных сталей ограничивайте тепловложение 0.5–2.5 кДж/мм и контролируйте фазовый баланс (феррит 30-70%).",
        "При роботизированной сварке всегда калибруйте TCP и проверяйте weaving patterns для равномерного проплавления.",
        "Используйте adaptive welding если доступно (ArcSense, Through-Arc Seam Tracking) для компенсации отклонений."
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
            " Слабые темы: ${weakCategories.take(3).joinToString(", ")}. Повторите их в квизе."
        } else ""

        return when {
            done == 0 -> "Начните с обзора пульта KCP и базовых элементов управления. Безопасность — приоритет."
            percent < 20 -> "Отличный старт! Продолжайте уроки по интерфейсу, режимам T1/T2/AUT и enabling. Выполнено $done/$total ($percent%).$weakHint"
            percent < 40 -> "Хороший прогресс. Изучите режимы работы, enabling и базовое программирование KRL."
            percent < 60 -> "Переходите к программированию KRL, сварочным процедурам и практике в симуляторе. Практикуйте teach-in."
            percent < 80 -> "Углубляйтесь в сварочные сценарии, диагностику и продвинутые параметры. Используйте калькулятор."
            completedIds.none { it.contains("program") || it.contains("welding") || it.contains("krl") } -> "Рекомендуем изучить программирование и сварочные сценарии для полной картины."
            else -> "Превосходно! Повторите слабые темы, попрактикуйтесь в симуляторе или изучите продвинутые параметры в калькуляторе.$weakHint"
        }
    }

    fun carbonEquivalent(c: Double, mn: Double, si: Double = 0.0, cr: Double = 0.0, ni: Double = 0.0, mo: Double = 0.0, cu: Double = 0.0, v: Double = 0.0, b: Double = 0.0): Double {
        // IIW formula with boron if present
        val base = c + mn / 6.0 + (cr + mo + v) / 5.0 + (ni + cu) / 15.0 + si / 24.0
        return if (b > 0) base + b * 5.0 else base
    }

    fun recommendedPreheat(ce: Double, thicknessMm: Double, hydrogenLow: Boolean = true, jointRestraint: String = "normal"): Int {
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
        if (jointRestraint == "high") base += 50
        return base.coerceAtMost(300)
    }

    fun heatInput(voltage: Double, amperage: Double, travelSpeedMmPerMin: Double, efficiency: Double = 0.8): Double {
        if (travelSpeedMmPerMin <= 0.0) return 0.0
        return (voltage * amperage * efficiency * 60.0) / (travelSpeedMmPerMin * 1000.0)
    }

    fun estimateCoolingTime(heatInputKjMm: Double, thicknessMm: Double, preheatC: Double = 20.0): String {
        // Rough estimation of t8/5
        val t85 = (heatInputKjMm * 1000) / (thicknessMm * 0.5 + 1) * (1 + (preheatC - 20) / 100)
        return "Ориентировочное t8/5: ~${"%.1f".format(t85)} с (учебная оценка)"
    }

    fun wireFeedSpeed(amperage: Double, wireDiameterMm: Double = 1.2, process: String = "MIG"): String {
        val factor = when (process.uppercase()) {
            "MIG", "GMAW" -> 0.04
            "TIG" -> 0.0
            else -> 0.035
        }
        if (factor == 0.0) return "Для TIG скорость подачи не применяется (ручная присадка)."
        val wfs = amperage * factor / (wireDiameterMm * wireDiameterMm)
        return "Ориентир WFS: ~${"%.1f".format(wfs)} м/мин (для Ø${wireDiameterMm} мм)"
    }

    fun diagnoseDefect(defect: String): String {
        val d = defect.lowercase().trim()
        val diagnoses = mutableListOf<String>()

        if (d.contains("порист") || d.contains("porosity") || d.contains("gas") || d.contains("blow"))
            diagnoses.add("Пористость: чистота кромок, расход газа (15-20 л/мин), влажность, сквозняки, оксиды (Al). Увеличьте ток или уменьшите скорость.")
        if (d.contains("трещин") || d.contains("crack") || d.contains("кратер") || d.contains("hot") || d.contains("cold"))
            diagnoses.add("Трещины: снизьте HI, обеспечьте подогрев по CE, низководородные материалы, правильное заполнение кратера, контроль скорости охлаждения.")
        if (d.contains("непровар") || d.contains("lack") || d.contains("fusion") || d.contains("penetration") || d.contains("incomplete"))
            diagnoses.add("Непровар: увеличьте ток/напряжение, уменьшите скорость, улучшите подготовку (угол, зазор, root face), положение горелки, вылет.")
        if (d.contains("брызг") || d.contains("spatter"))
            diagnoses.add("Брызги: оптимизируйте U/I соотношение (короткая дуга), полярность, вылет, газ, наконечник. Anti-spatter.")
        if (d.contains("подрез") || d.contains("undercut"))
            diagnoses.add("Подрез: уменьшите ток/скорость, улучшите угол горелки (5-15°), больше присадки.")
        if (d.contains("деформац") || d.contains("distort") || d.contains("warp") || d.contains("shrink"))
            diagnoses.add("Деформации: снизьте HI, прихватки, последовательность (backstep, balanced), зажимы, контролируемое охлаждение.")
        if (d.contains("прожог") || d.contains("burn") || d.contains("melt"))
            diagnoses.add("Прожог: снизьте ток, увеличьте скорость, pulse mode, backing, thinner settings.")
        if (d.contains("сенсиб") || d.contains("sensit"))
            diagnoses.add("Сенсибилизация (нержавейка): контролируйте межпроходную T <150°C, низкое HI, правильный присадочный.")

        return if (diagnoses.isNotEmpty()) diagnoses.joinToString("\n\n") else
            "Опишите дефект точнее. Проверьте параметры, подготовку кромок, газ, соответствие WPS. Для сложных случаев используйте NDT."
    }

    fun recommendParameters(materialId: String, thicknessMm: Double, process: String = "MIG"): String {
        val mat = materials.find { it.id == materialId } ?: materials.first()
        val baseAmps = when (process.uppercase()) {
            "MIG", "GMAW" -> (thicknessMm * 38 + 90).coerceIn(70.0, 320.0)
            "TIG", "GTAW" -> (thicknessMm * 28 + 55).coerceIn(40.0, 220.0)
            "STICK", "SMAW" -> (thicknessMm * 32 + 75).coerceIn(60.0, 260.0)
            "FLUX", "FCAW" -> (thicknessMm * 40 + 100).coerceIn(80.0, 350.0)
            else -> thicknessMm * 35 + 100
        }
        val voltage = when (process.uppercase()) {
            "MIG", "GMAW" -> 18 + baseAmps / 30
            "TIG", "GTAW" -> 12 + baseAmps / 40
            else -> 20 + baseAmps / 35
        }
        val preheat = recommendedPreheat(mat.typicalCE, thicknessMm)
        val hiEstimate = heatInput(voltage, baseAmps, 250.0) // assume 250 mm/min
        val gas = mat.recommendedGas
        val polarity = mat.polarity

        return """
            Материал: ${mat.name}
            Процесс: $process | Толщина: ${thicknessMm} мм
            Ориентир тока: ~${baseAmps.toInt()} А
            Напряжение: ~${"%.1f".format(voltage)} В
            Подогрев: ~${preheat}°C
            Ориентир HI: ~${"%.2f".format(hiEstimate)} кДж/мм
            Газ: $gas | Полярность: $polarity
            ${mat.notes}
            Примечание: значения учебные. Всегда сверяйте с WPS и тестируйте.
        """.trimIndent()
    }

    fun smartRecommendation(materialId: String, thickness: Double, process: String, jointType: String = "butt"): String {
        val base = recommendParameters(materialId, thickness, process)
        val extra = when (jointType.lowercase()) {
            "fillet" -> "Для углового шва: угол горелки 45°, weaving или multi-pass для толстых."
            "lap" -> "Нахлёсточный: контролируйте проплавление нижней детали, возможны подрезы."
            else -> "Стыковой: хорошая подготовка кромок (V или U), root pass с меньшим током."
        }
        return "$base\n\nТип соединения: $extra"
    }
}
