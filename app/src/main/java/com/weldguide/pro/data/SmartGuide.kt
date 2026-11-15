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
    val notes: String = ""
)

object SmartGuide {
    val materials = listOf(
        Material("mild", "Углеродистая сталь (S235/S275)", density = 7.85, thermalCond = 50.0, preheatBase = 0, carbonEqBase = 0.30, notes = "Общий конструкционный. CE обычно <0.40"),
        Material("highstrength", "Высокопрочная сталь (S355, S460)", density = 7.85, thermalCond = 45.0, preheatBase = 50, carbonEqBase = 0.45, notes = "Контроль водорода, подогрев по толщине и CE"),
        Material("stainless304", "Нержавейка 304/308/316", density = 7.9, thermalCond = 16.0, preheatBase = 0, carbonEqBase = 0.05, notes = "Низкий CE, избегайте перегрева и сенсибилизации"),
        Material("aluminum", "Алюминий (5083, 6061, 6082)", density = 2.7, thermalCond = 160.0, preheatBase = 50, carbonEqBase = 0.0, notes = "Высокая теплопроводность. Обязательная очистка оксидов. AC для TIG"),
        Material("castiron", "Чугун", density = 7.2, thermalCond = 50.0, preheatBase = 200, carbonEqBase = 3.5, notes = "Специальные электроды, медленное охлаждение")
    )

    private val tips = listOf(
        "Перед сваркой высокопрочных сталей рассчитайте углеродный эквивалент (CE) и необходимый подогрев по толщине.",
        "Для TIG алюминия используйте переменный ток (AC) и тщательно очищайте поверхность от оксидной плёнки.",
        "В режиме T1 всегда держите enabling switch в среднем положении и непрерывно наблюдайте за роботом и зоной.",
        "Heat Input (кДж/мм) = (U × I × η × 60) / (v × 1000). Контролируйте для предотвращения трещин и деформаций.",
        "После сварки проверяйте кратеры на горячие трещины, особенно на высоколегированных и высокопрочных сталях. Заполняйте кратер правильно.",
        "В KRL: PTP — для быстрых холостых перемещений, LIN/CIRC — для точных сварочных траекторий.",
        "Всегда проверяйте зону безопасности перед Jog. Enabling + взгляд на робота = безопасность.",
        "Для тонких листов снижайте ток и повышайте скорость сварки, чтобы избежать прожогов и деформаций.",
        "Низководородные электроды и проволока критичны для высокопрочных сталей — храните в сухом месте.",
        "При сварке нержавейки контролируйте межпроходную температуру, чтобы избежать сенсибилизации.",
        "Для алюминия используйте чистый аргон и правильный диаметр сопла для хорошей защиты.",
        "В симуляторе практикуйте последовательности: T1 → Drives ON → Enabling → Jog на малой скорости."
    )

    fun dailyTip(): String {
        val day = LocalDate.now().toEpochDay().toInt()
        return tips[day % tips.size]
    }

    fun nextAction(completedIds: Set<String>): String {
        val total = allProcedures.size
        val done = completedIds.size
        val percent = if (total > 0) (done * 100 / total) else 0

        return when {
            done == 0 -> "Начните с обзора пульта KCP и базовых элементов управления. Безопасность — приоритет."
            percent < 30 -> "Отличный старт! Продолжайте уроки по интерфейсу, режимам T1/T2/AUT и enabling. Выполнено $done/$total ($percent%)."
            percent < 60 -> "Хороший прогресс. Переходите к программированию KRL, сварочным процедурам и практике в симуляторе."
            completedIds.none { it.contains("program") || it.contains("welding") || it.contains("krl") } -> "Рекомендуем изучить программирование и сварочные сценарии для полной картины."
            else -> "Превосходно! Повторите слабые темы в квизе, попрактикуйтесь в симуляторе или изучите продвинутые параметры сварки в калькуляторе."
        }
    }

    fun carbonEquivalent(c: Double, mn: Double, si: Double = 0.0, cr: Double = 0.0, ni: Double = 0.0, mo: Double = 0.0, cu: Double = 0.0, v: Double = 0.0): Double {
        return c + mn / 6.0 + (cr + mo + v) / 5.0 + (ni + cu) / 15.0
    }

    fun recommendedPreheat(ce: Double, thicknessMm: Double, hydrogenLow: Boolean = true): Int {
        val base = when {
            ce < 0.40 && thicknessMm <= 20 -> 0
            ce < 0.45 -> if (thicknessMm > 25) 50 else 0
            ce < 0.55 -> if (thicknessMm > 15) 100 else 50
            ce < 0.65 -> if (thicknessMm > 10) 150 else 100
            else -> 200
        }
        return if (hydrogenLow) base else base + 50
    }

    fun heatInput(voltage: Double, amperage: Double, travelSpeedMmPerMin: Double, efficiency: Double = 0.8): Double {
        if (travelSpeedMmPerMin <= 0.0) return 0.0
        return (voltage * amperage * efficiency * 60.0) / (travelSpeedMmPerMin * 1000.0)
    }

    fun diagnoseDefect(defect: String): String {
        val d = defect.lowercase().trim()
        return when {
            d.contains("порист") || d.contains("porosity") || d.contains("gas") ->
                "Пористость: проверьте чистоту кромок и поверхности, расход защитного газа, влажность электродов/проволоки, сквозняки. Увеличьте ток или уменьшите скорость. Для алюминия — тщательная очистка оксидов."
            d.contains("трещин") || d.contains("crack") || d.contains("кратер") || d.contains("hot") ->
                "Трещины (в т.ч. кратерные): снизьте тепловложение, обеспечьте подогрев по CE и толщине, используйте низководородные материалы. Заполняйте кратер техникой reverse или crater fill. Контролируйте скорость охлаждения."
            d.contains("непровар") || d.contains("lack") || d.contains("fusion") || d.contains("penetration") ->
                "Непровар: увеличьте ток/напряжение, уменьшите скорость, улучшите подготовку кромок (угол, зазор), проверьте положение горелки и вылет проволоки."
            d.contains("брызг") || d.contains("spatter") ->
                "Брызги: оптимизируйте соотношение напряжения и тока, проверьте полярность, длину вылета, тип газа и контактного наконечника. Используйте anti-spatter."
            d.contains("подрез") || d.contains("undercut") ->
                "Подрез: уменьшите ток или скорость, улучшите технику (угол горелки), увеличьте присадочный материал."
            d.contains("деформац") || d.contains("distort") || d.contains("warp") ->
                "Деформации: снизьте тепловложение, используйте прихватки, последовательность сварки, зажимы и подогрев/охлаждение контролируемо."
            else -> "Опишите дефект точнее (пористость, трещина, непровар, брызги, подрез...). Также проверьте параметры, подготовку и соответствие WPS."
        }
    }

    fun recommendParameters(materialId: String, thicknessMm: Double, process: String = "MIG"): String {
        val mat = materials.find { it.id == materialId } ?: materials.first()
        val baseAmps = when (process.uppercase()) {
            "MIG", "GMAW" -> (thicknessMm * 40 + 80).coerceIn(80.0, 300.0)
            "TIG", "GTAW" -> (thicknessMm * 30 + 50).coerceIn(50.0, 200.0)
            "STICK", "SMAW" -> (thicknessMm * 35 + 70).coerceIn(70.0, 250.0)
            else -> thicknessMm * 35 + 100
        }
        val preheat = recommendedPreheat(mat.carbonEqBase, thicknessMm)
        return "Для ${mat.name} (${thicknessMm} мм, $process): ориентир тока ~${baseAmps.toInt()} А. Подогрев ~${preheat}°C. ${mat.notes}"
    }
}
