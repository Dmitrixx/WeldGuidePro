package com.weldguide.pro.data

import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.math.*
import kotlin.random.Random

/**
 * SmartGuide — максимально умный экспертный модуль для WeldGuide Pro.
 * Все расчёты ориентировочные, учебные. Всегда проверяйте по WPS / AWS / ISO.
 * Непрерывно улучшается AI.
 */
object SmartGuide {

    data class Material(
        val id: String,
        val name: String,
        val density: Double, // g/cm3
        val thermalConductivity: Double, // W/mK approx
        val typicalCE: Double, // IIW
        val typicalPcm: Double,
        val recommendedGas: String,
        val polarity: String,
        val maxInterpass: Int, // °C
        val typicalWireDiameter: Double, // mm
        val notes: String = ""
    )

    val materials = listOf(
        Material("cs_low", "Углеродистая низколегированная (S235/S275)", 7.85, 50.0, 0.35, 0.22, "Ar+CO2 80/20 или CO2", "DC+", 250, 1.0),
        Material("hsla", "HSLA / высокопрочная (S355 и выше)", 7.85, 45.0, 0.42, 0.28, "Ar+CO2 82/18", "DC+", 200, 1.0),
        Material("ss304", "Нержавеющая 304/304L", 7.93, 16.0, 0.0, 0.0, "Ar+2-3% CO2 или Ar+He", "DC+", 150, 1.0),
        Material("ss316", "Нержавеющая 316/316L", 7.98, 15.0, 0.0, 0.0, "Ar+2% CO2", "DC+", 150, 1.0),
        Material("duplex", "Дуплекс 2205", 7.80, 15.0, 0.0, 0.0, "Ar+2% N2 или Ar+He", "DC+", 150, 1.0, "Контроль interpass строго"),
        Material("superduplex", "Супердуплекс 2507", 7.80, 14.0, 0.0, 0.0, "Ar+2% N2", "DC+", 100, 1.0),
        Material("al_general", "Алюминий общий (5xxx/6xxx)", 2.70, 200.0, 0.0, 0.0, "Чистый Ar или Ar+He", "AC", 80, 1.2),
        Material("al5083", "Алюминий 5083", 2.66, 120.0, 0.0, 0.0, "Ar", "AC", 80, 1.2),
        Material("al6061", "Алюминий 6061", 2.70, 170.0, 0.0, 0.0, "Ar или Ar+He", "AC", 80, 1.2),
        Material("cast_iron", "Чугун", 7.20, 50.0, 0.0, 0.0, "CO2 или Ar+CO2", "DC+", 150, 1.0, "Особый подогрев, никелевый присадочный"),
        Material("titanium", "Титан Gr2/Gr5", 4.50, 17.0, 0.0, 0.0, "Чистый Ar (защита корня)", "DC-", 150, 1.0),
        Material("copper", "Медь", 8.96, 400.0, 0.0, 0.0, "Ar или Ar+He", "DC-", 200, 1.2),
        Material("inconel", "Inconel 625/718", 8.44, 12.0, 0.0, 0.0, "Ar+He или Ar", "DC+", 150, 1.0),
        Material("ni200", "Никель 200", 8.89, 70.0, 0.0, 0.0, "Ar", "DC+", 150, 1.0),
        Material("ni9", "9% Ni криогенная", 7.90, 15.0, 0.0, 0.0, "Ar+He", "DC+", 100, 1.0),
        Material("magnesium", "Магний", 1.74, 160.0, 0.0, 0.0, "Ar или Ar+He", "AC", 100, 1.2),
        Material("corten", "Corten / атмосферостойкая", 7.85, 45.0, 0.40, 0.25, "Ar+CO2", "DC+", 200, 1.0),
        Material("tool_steel", "Инструментальная сталь", 7.80, 30.0, 0.60, 0.40, "Ar+CO2 или спец. газ", "DC+", 150, 1.0, "Строгий подогрев и контроль"),
        Material("hsla_s690", "HSLA S690 / высокопрочная", 7.85, 40.0, 0.48, 0.32, "Ar+CO2 82/18", "DC+", 180, 1.0, "Строгий контроль CE и подогрева"),
        Material("al7075", "Алюминий 7075", 2.81, 130.0, 0.0, 0.0, "Ar или Ar+He", "AC", 60, 1.2, "Высокопрочный, чувствителен к трещинам"),
        Material("ss321", "Нержавеющая 321", 7.93, 16.0, 0.0, 0.0, "Ar+2% CO2", "DC+", 150, 1.0),
        Material("ni_alloy", "Никелевые сплавы (общий)", 8.50, 15.0, 0.0, 0.0, "Ar+He", "DC+", 150, 1.0)
    )

    fun findMaterial(id: String) = materials.find { it.id == id } ?: materials.first()

    // === История расчётов (сессионная + поддержка персистентности) ===
    data class CalcEntry(
        val timestamp: LocalDateTime,
        val materialId: String,
        val thickness: Double,
        val process: String,
        val hi: Double,
        val risk: Int,
        val note: String
    )

    private val history = mutableListOf<CalcEntry>()

    fun addToHistory(entry: CalcEntry) {
        history.add(0, entry)
        if (history.size > 20) history.removeAt(history.size - 1)
    }

    fun recentHistory(limit: Int = 5) = history.take(limit)

    fun clearSessionHistory() { history.clear() }

    // === Расчёты ===

    fun carbonEquivalent(c: Double, mn: Double, si: Double = 0.0, cr: Double = 0.0, mo: Double = 0.0, v: Double = 0.0, ni: Double = 0.0, cu: Double = 0.0, b: Double = 0.0): Double {
        return c + mn/6.0 + (cr + mo + v)/5.0 + (ni + cu)/15.0 + b*10
    }

    fun carbonEquivalentPcm(c: Double, si: Double, mn: Double, cu: Double, ni: Double, cr: Double, mo: Double, v: Double, b: Double): Double {
        return c + si/30.0 + (mn + cu + cr)/20.0 + ni/60.0 + mo/15.0 + v/10.0 + 5*b
    }

    fun recommendedPreheat(ce: Double, thickness: Double, hydrogenLow: Boolean = true, jointRestraint: String = "medium", position: String = "1G"): Int {
        var base = when {
            ce < 0.35 -> 0
            ce < 0.45 -> if (thickness > 25) 100 else 50
            ce < 0.55 -> if (thickness > 20) 150 else 100
            else -> if (thickness > 15) 200 else 150
        }
        if (!hydrogenLow) base += 50
        if (jointRestraint == "high") base += 50
        if (position in listOf("3G", "4G", "overhead")) base += 25
        return base.coerceIn(0, 300)
    }

    fun processEfficiency(process: String): Double = when (process.lowercase()) {
        "tig" -> 0.6
        "mig", "mag" -> 0.8
        "fcaw" -> 0.85
        else -> 0.75
    }

    fun heatInput(voltage: Double, current: Double, speedMmPerMin: Double, process: String = "mig", efficiency: Double? = null): Double {
        if (speedMmPerMin <= 0) return 0.0
        val eff = efficiency ?: processEfficiency(process)
        return (voltage * current * 60 * eff) / (speedMmPerMin * 1000)
    }

    fun suggestOptimalHeatInput(materialId: String, thickness: Double, process: String): Pair<Double, String> {
        val mat = findMaterial(materialId)
        val base = when {
            mat.typicalCE > 0.4 -> 0.8 + thickness * 0.03
            materialId.contains("ss") || materialId.contains("duplex") -> 0.6 + thickness * 0.02
            materialId.startsWith("al") -> 0.4 + thickness * 0.015
            else -> 1.0 + thickness * 0.04
        }
        val note = when {
            base > 2.5 -> "Высокое HI — риск разупрочнения, контролируй interpass"
            base < 0.5 -> "Низкое HI — риск непровара/закалки"
            else -> "Оптимальный диапазон для данного материала"
        }
        return base.coerceIn(0.3, 4.0) to note
    }

    fun suggestVoltageCurrentForTargetHI(targetHi: Double, speedMmPerMin: Double, process: String, preferredVoltage: Double? = null): Pair<Double, Double> {
        if (speedMmPerMin <= 0 || targetHi <= 0) return 20.0 to 150.0
        val eff = processEfficiency(process)
        val product = targetHi * speedMmPerMin * 1000.0 / (60.0 * eff)
        val v = preferredVoltage ?: when (process.lowercase()) {
            "mig", "mag" -> 22.0
            "tig" -> 12.0
            "fcaw" -> 24.0
            else -> 20.0
        }
        val i = (product / v).coerceIn(40.0, 450.0)
        return v to i
    }

    fun estimateCoolingTime(heatInput: Double, thickness: Double, preheat: Int, materialId: String, position: String = "1G"): Pair<Double, String> {
        val mat = findMaterial(materialId)
        val factor = when (position) {
            "1G", "2G" -> 1.0
            "3G" -> 1.15
            "4G" -> 1.3
            else -> 1.1
        }
        val t85 = (heatInput * thickness * factor / (mat.thermalConductivity / 10 + 1)) * (1 + preheat / 200.0)
        val note = when {
            t85 > 30 -> "Долгое охлаждение — риск разупрочнения HAZ, контроль твёрдости"
            t85 > 15 -> "Среднее t8/5 — норма для большинства сталей"
            else -> "Быстрое охлаждение — риск закалки, повысьте тепловложение"
        }
        return t85.coerceIn(2.0, 60.0) to note
    }

    fun wireFeedSpeed(amperage: Double, diameter: Double, process: String): Double {
        val factor = when (process.lowercase()) {
            "mig", "mag" -> 0.05
            "fcaw" -> 0.04
            else -> 0.03
        }
        return (amperage * factor / (diameter * diameter)).coerceIn(2.0, 25.0)
    }

    fun depositionRate(wfs: Double, diameter: Double): Double {
        val area = Math.PI * (diameter / 2).pow(2)
        return wfs * 60 * area * 7.85 / 1000 * 0.95 // приблизительно кг/ч
    }

    fun estimatePasses(thickness: Double, process: String, jointType: String): Int {
        val base = (thickness / when (process.lowercase()) {
            "tig" -> 3.0
            "mig", "mag" -> 4.0
            else -> 3.5
        }).toInt().coerceAtLeast(1)
        return if (jointType == "fillet") base else base + 1
    }

    fun gasFlow(process: String, materialId: String, thickness: Double): String {
        val base = when (process.lowercase()) {
            "tig" -> 8
            "mig", "mag" -> 15
            "fcaw" -> 18
            else -> 12
        }
        val adj = if (materialId.startsWith("al") || materialId.contains("ti")) +3 else 0
        return "${base + adj} л/мин"
    }

    fun stickOutNote(diameter: Double, process: String): String {
        val so = when (process.lowercase()) {
            "mig", "mag" -> if (diameter <= 1.0) "10-15 мм" else "15-20 мм"
            "fcaw" -> "20-25 мм"
            else -> "5-10 мм"
        }
        return "Рекомендуемый stick-out: $so"
    }

    fun calculateOverallRisk(ce: Double, thickness: Double, hydrogenLow: Boolean, position: String, materialId: String): Pair<Int, String> {
        var score = 0
        score += (ce * 80).toInt()
        score += (thickness / 5).toInt()
        if (!hydrogenLow) score += 20
        if (position in listOf("3G", "4G")) score += 15
        if (materialId.contains("hsla") || materialId.contains("tool")) score += 10
        score = score.coerceIn(0, 100)
        val text = when {
            score > 70 -> "Высокий риск — строгий контроль WPS, подогрев, водород, положение"
            score > 40 -> "Средний риск — следуйте рекомендациям по подогреву и параметрам"
            else -> "Низкий риск — стандартные меры предосторожности"
        }
        return score to text
    }

    fun diagnoseDefect(text: String): String {
        val lower = text.lowercase()
        val issues = mutableListOf<String>()
        if (lower.contains("пор") || lower.contains("pore") || lower.contains("gas")) issues.add("Поры: проверь газ, очистку, влажность, ток/скорость")
        if (lower.contains("трещ") || lower.contains("crack")) issues.add("Трещины: подогрев, CE, водород, скованность, interpass")
        if (lower.contains("непровар") || lower.contains("lack") || lower.contains("incomplete")) issues.add("Непровар: ток, скорость, угол, подготовка кромок")
        if (lower.contains("шлак") || lower.contains("slag")) issues.add("Шлак: очистка между проходами, угол, техника")
        if (lower.contains("подрез") || lower.contains("undercut")) issues.add("Подрез: скорость, ток, угол горелки")
        if (issues.isEmpty()) return "Не удалось распознать типичные дефекты. Уточните описание (поры, трещины, непровар, шлак, подрез...)."
        val severity = if (issues.size > 2) "Высокая" else if (issues.size > 1) "Средняя" else "Низкая"
        return "Диагностика ($severity серьёзность):\n" + issues.joinToString("\n") + "\n\nВсегда сверяйте с WPS и проводите испытания."
    }

    fun recommendParameters(materialId: String, thickness: Double, process: String, jointType: String = "butt", position: String = "1G"): String {
        val mat = findMaterial(materialId)
        val (optHi, optNote) = suggestOptimalHeatInput(materialId, thickness, process)
        val preheat = recommendedPreheat(mat.typicalCE, thickness, true, "medium", position)
        val passes = estimatePasses(thickness, process, jointType)
        val gas = gasFlow(process, materialId, thickness)
        val so = stickOutNote(mat.typicalWireDiameter, process)
        val (risk, riskText) = calculateOverallRisk(mat.typicalCE, thickness, true, position, materialId)
        return buildString {
            appendLine("Материал: ${mat.name}")
            appendLine("Процесс: $process | Положение: $position | Соединение: $jointType")
            appendLine("Оптимальный HI ≈ ${"%.2f".format(optHi)} кДж/мм ($optNote)")
            appendLine("Подогрев: $preheat °C | Interpass ≤ ${mat.maxInterpass} °C")
            appendLine("Газ: ${mat.recommendedGas} | Расход: $gas")
            appendLine("Полярность: ${mat.polarity} | Диаметр проволоки: ${mat.typicalWireDiameter} мм")
            appendLine("Ориентир проходов: $passes")
            appendLine(so)
            appendLine("Риск-score: $risk — $riskText")
            if (mat.notes.isNotBlank()) appendLine("Заметка: ${mat.notes}")
            appendLine("\nВсе значения ориентировочные. Проверяйте по официальному WPS.")
        }
    }

    fun estimateFillerConsumption(lengthMm: Double, thickness: Double, jointType: String, process: String): Double {
        val area = when (jointType) {
            "fillet" -> thickness * thickness / 2
            else -> thickness * 3.0 // упрощённо
        }
        val volume = area * lengthMm / 1000 // cm3 approx
        val density = 7.85
        val efficiency = when (process.lowercase()) { "tig" -> 0.9; else -> 0.95 }
        return volume * density * efficiency
    }

    // === Адаптивные функции ===

    fun dailyTip(): String {
        val tips = listOf(
            "Проверяйте enabling и режим T1 перед любым движением на KCP.",
            "Для высокопрочных сталей строго контролируйте CE и подогрев.",
            "В положении 3G/4G снижайте ток и увеличивайте скорость для лучшего контроля ванны.",
            "Используйте SM-2 для повторения слабых тем из квиза.",
            "Stick-out влияет на проплавление и стабильность дуги — следите рекомендациям.",
            "Для алюминия и титана обязательна защита корня шва.",
            "Перед мастерингом проверьте калибровку осей и отсутствие помех."
        )
        return tips[LocalDate.now().dayOfYear % tips.size]
    }

    fun nextAction(completedIds: Set<String>, weakCategories: Set<String>): String {
        if (weakCategories.isNotEmpty()) {
            return "Рекомендуем повторить квиз по слабым темам: ${weakCategories.joinToString()}"
        }
        if (completedIds.size < 5) return "Пройдите базовые процедуры по KCP и безопасности."
        return "Попробуйте симулятор или расширенные расчёты в калькуляторе."
    }

    fun updateSm2(quality: Int, ease: Double, interval: Int): Pair<Double, Int> {
        val newEase = (ease + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02))).coerceAtLeast(1.3)
        val newInterval = when {
            quality < 3 -> 1
            interval == 1 -> 6
            else -> (interval * newEase).toInt()
        }
        return newEase to newInterval
    }

    // Дополнительные заглушки для совместимости с квизом (если вызываются)
    fun generateQuizQuestions(count: Int = 5): List<String> = List(count) { "Вопрос по сварке/роботу #${it + 1}" }
    fun adaptiveQuizCount(ease: Double) = if (ease < 2.0) 10 else 5
    fun generateCertificateText(score: Int, total: Int) = "Сертификат: $score/$total — учебный результат"
}
