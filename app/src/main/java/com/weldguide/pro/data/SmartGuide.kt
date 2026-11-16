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
        Material("tool_steel", "Инструментальная сталь", 7.80, 30.0, 0.60, 0.40, "Ar+CO2 или спец. газ", "DC+", 150, 1.0, "Строгий подогрев и контроль")
    )

    fun findMaterial(id: String) = materials.find { it.id == id } ?: materials.first()

    // === История расчётов (сессионная) ===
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

    // === Расчёты ===

    fun carbonEquivalent(c: Double, mn: Double, si: Double = 0.0, cr: Double = 0.0, mo: Double = 0.0, v: Double = 0.0, ni: Double = 0.0, cu: Double = 0.0, b: Double = 0.0): Double {
        return c + mn/6.0 + (cr + mo + v)/5.0 + (ni + cu)/15.0 + b*10 // упрощённый IIW + extras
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
        val base = when (process.lowercase()) {
            "mig", "mag" -> amperage / (diameter * 15)
            "fcaw" -> amperage / (diameter * 12)
            else -> amperage / (diameter * 18)
        }
        return base.coerceIn(2.0, 25.0)
    }

    fun depositionRate(wfs: Double, diameter: Double, efficiency: Double = 0.95): Double {
        val area = Math.PI * (diameter / 2).pow(2)
        return area * wfs * 60 * 7.85 * efficiency / 1000 / 1000
    }

    fun estimatePasses(thickness: Double, process: String, jointType: String): Int {
        val base = (thickness / when (process.lowercase()) {
            "tig" -> 3.0
            "mig", "mag" -> 4.0
            "fcaw" -> 5.0
            else -> 4.0
        }).toInt() + 1
        return when (jointType.lowercase()) {
            "butt", "groove" -> base
            "fillet" -> (base * 0.7).toInt().coerceAtLeast(1)
            else -> base
        }.coerceIn(1, 20)
    }

    fun gasFlow(process: String, materialId: String, thickness: Double): String {
        val mat = findMaterial(materialId)
        val flow = when (process.lowercase()) {
            "mig", "mag", "fcaw" -> if (thickness > 10) "15-20 л/мин" else "12-16 л/мин"
            "tig" -> "8-12 л/мин"
            else -> "12-18 л/мин"
        }
        return "$flow (${mat.recommendedGas})"
    }

    fun stickOutNote(diameter: Double, process: String): String {
        return when (process.lowercase()) {
            "mig", "mag" -> "Вылет ${(diameter * 10).toInt()}-${(diameter * 15).toInt()} мм"
            "fcaw" -> "Вылет 15-25 мм"
            else -> "Вылет 10-20 мм"
        }
    }

    fun estimateFillerConsumption(lengthMm: Double, thickness: Double, jointType: String, process: String, efficiency: Double = 0.95): Double {
        val crossSection = when (jointType.lowercase()) {
            "fillet" -> thickness * thickness / 2
            else -> thickness * 3.0
        }
        val density = 7.85
        return (crossSection * lengthMm * density * efficiency) / 1000.0 / 1000.0
    }

    fun calculateOverallRisk(ce: Double, thickness: Double, hydrogenLow: Boolean, position: String, materialId: String): Pair<Int, String> {
        var risk = 0
        risk += when {
            ce > 0.5 -> 40
            ce > 0.4 -> 25
            ce > 0.3 -> 10
            else -> 0
        }
        risk += (thickness / 5).toInt().coerceAtMost(30)
        if (!hydrogenLow) risk += 20
        if (position in listOf("3G", "4G")) risk += 15
        if (materialId in listOf("duplex", "superduplex", "titanium", "ni9")) risk += 10
        val level = when {
            risk > 70 -> "Высокий"
            risk > 40 -> "Средний"
            else -> "Низкий"
        }
        return risk.coerceIn(0, 100) to "Риск $level ($risk/100). Приоритет контроля: подогрев, interpass, водород."
    }

    fun diagnoseDefect(text: String): String {
        val lower = text.lowercase()
        var severity = 0
        val issues = mutableListOf<String>()
        if ("поры" in lower || "porosity" in lower) { issues.add("Поры: проверь газ, загрязнения, вылет, скорость"); severity += 40 }
        if ("трещин" in lower || "crack" in lower) { issues.add("Трещины: подогрев, CE, водород, скованность — ОСТАНОВИТЬ!"); severity += 90 }
        if ("непровар" in lower || "lack of fusion" in lower) { issues.add("Непровар: ток, скорость, угол, подготовка"); severity += 70 }
        if ("подрез" in lower || "undercut" in lower) { issues.add("Подрез: ток высокий, скорость, угол"); severity += 50 }
        if ("наплыв" in lower || "overlap" in lower) { issues.add("Наплыв: скорость низкая, ток"); severity += 30 }
        if ("шлак" in lower || "slag" in lower) { issues.add("Шлаковые включения: очистка между проходами, угол"); severity += 45 }
        if (issues.isEmpty()) return "Опишите симптомы подробнее (поры, трещины, непровар...). Общая рекомендация: проверь параметры, подготовку, газ."
        val level = when { severity > 70 -> "ВЫСОКАЯ"; severity > 40 -> "СРЕДНЯЯ"; else -> "НИЗКАЯ" }
        return "${issues.joinToString(" | ")}\nСерьёзность: $level ($severity/100). Рекомендуется повторный контроль."
    }

    fun recommendParameters(
        materialId: String,
        thickness: Double,
        process: String,
        jointType: String = "butt",
        position: String = "1G"
    ): String {
        val mat = findMaterial(materialId)
        val ce = mat.typicalCE
        val preheat = recommendedPreheat(ce, thickness, true, "medium", position)
        val passes = estimatePasses(thickness, process, jointType)
        val current = when (process.lowercase()) {
            "mig", "mag" -> (thickness * 25 + 80).coerceIn(80.0, 350.0)
            "tig" -> (thickness * 15 + 50).coerceIn(40.0, 200.0)
            "fcaw" -> (thickness * 30 + 100).coerceIn(100.0, 400.0)
            else -> 150.0
        }
        val voltage = when (process.lowercase()) {
            "mig", "mag" -> 18 + thickness * 0.3
            else -> 12 + thickness * 0.2
        }
        val (optHi, optNote) = suggestOptimalHeatInput(materialId, thickness, process)
        val risk = calculateOverallRisk(ce, thickness, true, position, materialId)
        return """
            Материал: ${mat.name}
            Процесс: $process, толщина: ${thickness} мм, соединение: $jointType, положение: $position
            Рекомендуемый ток: ~${current.toInt()} А
            Напряжение: ~${"%.1f".format(voltage)} В
            Оптимальный HI: ~${"%.2f".format(optHi)} кДж/мм ($optNote)
            Подогрев: $preheat °C
            Число проходов: ~$passes
            Диаметр проволоки: ${mat.typicalWireDiameter} мм
            Газ: ${gasFlow(process, materialId, thickness)}
            ${stickOutNote(mat.typicalWireDiameter, process)}
            Max interpass: ${mat.maxInterpass} °C
            ${risk.second}
            ${mat.notes}
        """.trimIndent()
    }

    fun smartRecommendation(
        materialId: String,
        thickness: Double,
        process: String,
        jointType: String = "butt",
        position: String = "1G",
        completedIds: Set<String> = emptySet(),
        weakCategories: Set<String> = emptySet()
    ): String {
        var rec = recommendParameters(materialId, thickness, process, jointType, position)
        if (weakCategories.isNotEmpty()) {
            rec += "\nПерсонализация: слабые темы ${weakCategories.joinToString()} — повтори соответствующие процедуры."
        }
        if (completedIds.size < 5) {
            rec += "\nНачальный уровень — сначала отработай базовые процедуры и симулятор."
        }
        return rec
    }

    // === SM-2 ===
    fun updateSm2(quality: Int, ease: Double, interval: Int): Pair<Double, Int> {
        val newEase = (ease + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02))).coerceAtLeast(1.3)
        val newInterval = when {
            quality < 3 -> 1
            interval == 1 -> 6
            else -> (interval * newEase).toInt()
        }
        return newEase to newInterval
    }

    // === Адаптивные советы ===
    fun dailyTip(): String {
        val tips = listOf(
            "В T1 всегда держи enabling в центральном положении — это твоя зона безопасности.",
            "Проверь зону перед каждым движением робота. Взгляд на робота, рука на enabling.",
            "t8/5 > 25 с — следи за твёрдостью HAZ. Контролируй тепловложение.",
            "Для дуплекса interpass строго ниже 150 °C — иначе фазовый баланс нарушается.",
            "SM-2: повторяй слабые темы через интервалы, а не всё подряд.",
            "В положении 3G/4G снижай ток на 10-15% и контролируй скорость.",
            "Stick-out влияет на стабильность дуги и поры. Держи постоянным.",
            "Перед AUT всегда прогони программу в T1 на малой скорости.",
            "Оптимальный HI зависит от материала — используй калькулятор для ориентира.",
            "История расчётов помогает сравнивать параметры между сменами."
        )
        val day = LocalDate.now().dayOfYear
        return tips[day % tips.size]
    }

    fun nextAction(completedIds: Set<String>, weakCategories: Set<String>): String {
        if (weakCategories.isNotEmpty()) {
            return "Повтори слабые темы: ${weakCategories.joinToString(", ")}. Начни с соответствующих процедур."
        }
        val remaining = allProcedures.filter { it.id !in completedIds }
        return if (remaining.isNotEmpty()) {
            "Следующий шаг: ${remaining.first().title} (${remaining.first().category})"
        } else {
            "Все процедуры пройдены! Повтори квиз или отработай симулятор. Используй калькулятор для отработки параметров."
        }
    }

    // === Квиз ===
    data class QuizQuestion(
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val procedureId: String
    )

    fun generateQuizQuestions(
        completedIds: Set<String>,
        count: Int,
        weakCategories: Set<String> = emptySet()
    ): List<QuizQuestion> {
        val relevant = allProcedures.filter { it.id in completedIds || it.category in weakCategories }
        if (relevant.isEmpty()) return emptyList()

        val questions = mutableListOf<QuizQuestion>()
        val rnd = Random(System.currentTimeMillis())

        relevant.shuffled(rnd).take(count * 2).forEach { proc ->
            if (questions.size >= count) return@forEach
            val step = proc.steps.random(rnd)
            if (step.checks.isNotEmpty()) {
                val correct = step.checks.random(rnd)
                val wrongs = listOf("Не проверять", "Игнорировать", "Сделать наоборот").shuffled(rnd)
                val options = (listOf(correct) + wrongs).shuffled(rnd)
                questions.add(
                    QuizQuestion(
                        question = "По процедуре «${proc.title}»: ${step.title}. Что важно проверить?",
                        options = options,
                        correctIndex = options.indexOf(correct),
                        procedureId = proc.id
                    )
                )
            } else {
                questions.add(
                    QuizQuestion(
                        question = "К какой категории относится процедура «${proc.title}»?",
                        options = listOf(proc.category, "безопасность", "калькулятор", "симулятор").distinct().take(4),
                        correctIndex = 0,
                        procedureId = proc.id
                    )
                )
            }
        }
        return questions.take(count)
    }

    fun adaptiveQuizCount(completedIds: Set<String>, weakCategories: Set<String>, lastScore: Int, lastTotal: Int): Int {
        val base = when {
            completedIds.size < 3 -> 3
            completedIds.size < 10 -> 5
            else -> 8
        }
        val weakBonus = weakCategories.size * 2
        val performance = if (lastTotal > 0) lastScore.toDouble() / lastTotal else 1.0
        return (base + weakBonus + if (performance < 0.6) 3 else 0).coerceIn(3, 15)
    }

    fun generateCertificateText(completedIds: Set<String>, streak: Int, score: Int, total: Int): String {
        val percent = if (total > 0) (score * 100 / total) else 0
        return "Сертификат учебный: пройдено ${completedIds.size} процедур, стрик $streak дней, квиз $percent%. Продолжай учиться!"
    }
}
