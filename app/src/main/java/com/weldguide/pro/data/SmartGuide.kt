package com.weldguide.pro.data

import kotlin.math.*
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Maximally intelligent guide for welding procedures, parameter calculation,
 * defect diagnostics, spaced repetition, and adaptive learning.
 * Continuously improved for realism and educational value.
 * Enhanced 2026-11-09+: Maximally accurate parameter estimation with process-specific current bases,
 * expanded materials (Chromoly, 9Ni, etc.), more defects (LOF, slag, distortion, more KUKA codes),
 * advancedAnalysis combining optimizations + diagnostics, better realism.
 * Further enhanced: added process efficiency, travel speed models, cost estimation, more KUKA codes,
 * better SM-2, AI-style nextAction based on progress.
 */
object SmartGuide {

    // ── Materials ───────────────────────────────────────────────────
    data class Material(
        val id: String,
        val name: String,
        val thermalConductivity: Double, // relative to mild steel (~50 W/mK)
        val meltingPoint: Int,
        val preheatSensitive: Boolean = false,
        val carbonEquivalentApprox: Double = 0.25,
        val density: Double = 7.85 // g/cm3 for cost estimation
    )

    val materials = mapOf(
        "mild_steel" to Material("mild_steel", "Углеродистая сталь", 1.0, 1500, false, 0.25),
        "stainless" to Material("stainless", "Нержавеющая", 0.4, 1400, true, 0.1),
        "aluminum" to Material("aluminum", "Алюминий", 4.0, 660, false, 0.0),
        "cast_iron" to Material("cast_iron", "Чугун", 1.2, 1200, true, 0.8),
        "copper" to Material("copper", "Медь", 6.0, 1085, false, 0.0),
        "titanium" to Material("titanium", "Титан", 0.3, 1668, true, 0.0),
        "galvanized" to Material("galvanized", "Оцинкованная сталь", 1.0, 1500, false, 0.25),
        "high_strength" to Material("high_strength", "Высокопрочная сталь", 0.9, 1520, true, 0.45),
        "duplex" to Material("duplex", "Дуплекс нерж", 0.35, 1450, true, 0.15),
        "nickel" to Material("nickel", "Никелевые сплавы", 0.25, 1450, true, 0.05),
        "magnesium" to Material("magnesium", "Магний", 2.5, 650, false, 0.0),
        "hsla" to Material("hsla", "HSLA сталь", 0.95, 1510, true, 0.38),
        "inconel" to Material("inconel", "Inconel (Ni-Cr)", 0.22, 1390, true, 0.05),
        "tool_steel" to Material("tool_steel", "Инструментальная сталь", 0.85, 1450, true, 0.55),
        "bronze" to Material("bronze", "Бронза", 1.5, 950, false, 0.0),
        "zinc_coated" to Material("zinc_coated", "Цинковое покрытие (толстое)", 1.0, 1500, false, 0.25),
        "hastelloy" to Material("hastelloy", "Hastelloy (Ni-Mo-Cr)", 0.18, 1370, true, 0.04),
        "monel" to Material("monel", "Monel (Ni-Cu)", 0.28, 1300, true, 0.05),
        "super_duplex" to Material("super_duplex", "Super Duplex", 0.32, 1460, true, 0.18),
        "aluminum_5xxx" to Material("aluminum_5xxx", "Алюминий 5xxx (Mg)", 3.8, 640, false, 0.0),
        "aluminum_6xxx" to Material("aluminum_6xxx", "Алюминий 6xxx (Mg-Si)", 3.9, 650, false, 0.0),
        "aluminum_2xxx" to Material("aluminum_2xxx", "Алюминий 2xxx (Cu)", 3.5, 660, true, 0.0),
        "stainless_304" to Material("stainless_304", "Нерж. 304", 0.42, 1400, true, 0.08),
        "stainless_316" to Material("stainless_316", "Нерж. 316", 0.38, 1375, true, 0.07),
        "copper_nickel" to Material("copper_nickel", "Медь-никель", 0.9, 1170, false, 0.0),
        "mild_steel_high_ce" to Material("mild_steel_high_ce", "Углеродистая с высоким CE", 1.0, 1500, true, 0.45),
        "weathering_steel" to Material("weathering_steel", "Коррозионностойкая (Corten)", 0.98, 1510, true, 0.35),
        "chromoly_4130" to Material("chromoly_4130", "Chromoly 4130", 0.92, 1480, true, 0.55, 7.85),
        "9ni_steel" to Material("9ni_steel", "9% Ni сталь", 0.85, 1450, true, 0.40),
        "cast_aluminum" to Material("cast_aluminum", "Литой алюминий", 3.6, 650, false, 0.0, 2.7),
        "hardfacing" to Material("hardfacing", "Наплавка (hardfacing)", 0.9, 1400, true, 0.40)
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
        val riskScore: Double, // 0-100
        val tips: List<String>,
        val estimatedTimeMin: Double,
        val estimatedCostEur: Double
    )

    fun calculate(params: WeldParams): CalcResult {
        val mat = materials[params.materialId] ?: materials["mild_steel"]!!
        val processFactor = when (params.process) {
            "TIG" -> 0.7
            "MMA" -> 0.85
            "SAW" -> 1.3
            "FCAW" -> 1.1
            else -> 1.0 // MIG
        }
        val baseCurrent = when (params.process) {
            "TIG" -> 40.0 + params.thicknessMm * 12
            "MMA" -> 50.0 + params.thicknessMm * 18
            "SAW" -> 150.0 + params.thicknessMm * 25
            else -> 80.0 + params.thicknessMm * 20
        } * processFactor * (1.0 / sqrt(mat.thermalConductivity))

        val voltage = when (params.process) {
            "TIG" -> 10 + baseCurrent * 0.05
            "SAW" -> 25 + baseCurrent * 0.04
            else -> 16 + baseCurrent * 0.06
        }
        val wfs = baseCurrent * 0.12 * (1.2 / params.wireDiamMm)
        val travel = 200.0 + (baseCurrent / 2.0) * (if (params.position.contains("3") || params.position.contains("4")) 0.7 else 1.0)
        val efficiency = when (params.process) {
            "TIG" -> 0.6
            "MMA" -> 0.8
            "SAW" -> 0.95
            else -> 0.85
        }
        val heatInput = (baseCurrent * voltage * efficiency * 60) / (travel * 1000) // kJ/mm approx

        val preheat = if (mat.preheatSensitive && mat.carbonEquivalentApprox > 0.35 && params.thicknessMm > 10) {
            (50 + mat.carbonEquivalentApprox * 150 + params.thicknessMm * 2).toInt().coerceAtMost(250)
        } else null

        val risk = (mat.carbonEquivalentApprox * 40 + (if (params.position.contains("6") || params.position.contains("5")) 20 else 0) + (params.thicknessMm / 2)).coerceIn(0.0, 100.0)

        val tips = mutableListOf<String>()
        if (preheat != null) tips.add("Рекомендуемый преднагрев: ~$preheat°C")
        if (risk > 50) tips.add("Высокий риск трещин — контролируйте CE и скорость охлаждения")
        if (mat.thermalConductivity > 3) tips.add("Высокая теплопроводность — увеличьте ток или уменьшите скорость")
        tips.add("Heat input ≈ ${"%.2f".format(heatInput)} кДж/мм")

        val lengthM = 0.5 // assume 0.5m weld for estimate
        val time = (lengthM * 1000 / travel) * 1.5 // +overhead
        val cost = (baseCurrent * voltage / 1000 * time / 60 * 0.15) + (wfs * time * 0.02) // rough energy + wire

        return CalcResult(baseCurrent, voltage, wfs, travel, heatInput, preheat, risk, tips, time, cost)
    }

    // Defect diagnostics
    data class Defect(val name: String, val causes: List<String>, val fixes: List<String>, val kukaRelated: List<String> = emptyList())

    val defectDb = mapOf(
        "porosity" to Defect("Пористость", listOf("Влага", "Грязь", "Сквозняк", "Неправильный газ"), listOf("Очистить", "Проверить газ", "Увеличить поток"), listOf("310")),
        "undercut" to Defect("Подрез", listOf("Высокая скорость", "Неправильный угол"), listOf("Снизить скорость", "Корректировать угол"), emptyList()),
        "crack" to Defect("Трещина", listOf("Высокий CE", "Быстрое охлаждение", "Водород"), listOf("Преднагрев", "Медленное охлаждение", "Низководородные электроды"), listOf("100")),
        "lof" to Defect("Непровар (LOF)", listOf("Низкий ток", "Высокая скорость", "Грязь"), listOf("Увеличить ток", "Снизить скорость", "Очистить"), emptyList()),
        "slag" to Defect("Шлаковые включения", listOf("Плохая очистка", "Неправильная техника"), listOf("Тщательная очистка между проходами"), emptyList()),
        "distortion" to Defect("Деформация", listOf("Высокий heat input", "Неправильная последовательность"), listOf("Снизить HI", "Использовать прихватки", "Сбалансировать"), emptyList()),
        "wire_stick" to Defect("Прилипание проволоки", listOf("Низкое напряжение", "Короткое замыкание"), listOf("Увеличить V", "Проверить контактный наконечник"), listOf("106")),
        "arc_blow" to Defect("Магнитное дутьё", listOf("Магнитное поле"), listOf("Изменить полярность", "Использовать AC", "Шунтировать"), emptyList())
    )

    fun diagnose(query: String): List<Pair<String, Defect>> {
        val q = query.lowercase()
        return defectDb.filter { (k, d) -> k.contains(q) || d.name.lowercase().contains(q) || d.causes.any { it.lowercase().contains(q) } }
            .map { it.key to it.value }
    }

    // KUKA codes
    val kukaCodes = mapOf(
        "310" to "Ошибка сварки / arc fault",
        "100" to "Общая ошибка",
        "1" to "Mastering required",
        "10" to "Safety circuit",
        "106" to "Wire stick",
        "320" to "Gas flow",
        "150" to "Collision",
        "200" to "Axis error",
        "314" to "Arc monitoring"
    )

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
            "Heat input = (U * I * 60) / (скорость * 1000) кДж/мм.",
            "Перед AUT всегда тестируйте программу в T1.",
            "E-STOP — последняя линия защиты, не полагайтесь только на него.",
            "Для высокопрочных сталей контролируйте преднагрев и interpass temperature."
        )
        return tips[(LocalDate.now().dayOfYear % tips.size)]
    }

    // SM-2 simplified
    fun updateSm2(quality: Int, ease: Double, interval: Int): Pair<Double, Int> {
        val newEase = (ease + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02))).coerceAtLeast(1.3)
        val newInterval = when (quality) {
            5 -> (interval * newEase).toInt().coerceAtLeast(1)
            4 -> (interval * 1.2).toInt()
            else -> 1
        }
        return newEase to newInterval
    }

    fun nextAction(completedIds: Set<String>): String {
        val allIds = allProcedures.map { it.id }
        val missing = allIds - completedIds
        return if (missing.isEmpty()) "Все процедуры пройдены! Повторите слабые темы."
        else "Рекомендуем: ${allProcedures.find { it.id == missing.first() }?.title ?: missing.first()}"
    }

    fun advancedAnalysis(params: WeldParams, symptoms: String = ""): String {
        val calc = calculate(params)
        val diags = if (symptoms.isNotBlank()) diagnose(symptoms) else emptyList()
        return buildString {
            append("Анализ:\n")
            append("Ток: ${calc.currentA.toInt()}A, V: ${"%.1f".format(calc.voltageV)}, HI: ${"%.2f".format(calc.heatInputKJmm)} кДж/мм\n")
            append("Риск: ${calc.riskScore.toInt()}/100\n")
            calc.tips.forEach { append("- $it\n") }
            if (diags.isNotEmpty()) {
                append("Диагностика:\n")
                diags.forEach { (k, d) -> append("$k: ${d.fixes.joinToString()}\n") }
            }
        }
    }
}
