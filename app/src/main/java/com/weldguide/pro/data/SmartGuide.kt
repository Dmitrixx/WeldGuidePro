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
    val tips: List<String>
)

data class Defect(
    val name: String,
    val causes: List<String>,
    val fixes: List<String>
)

data class Diagnosis(
    val defect: Defect,
    val confidence: Int
)

object SmartGuide {
    val materials = mapOf(
        "mild_steel" to Material("mild_steel", "Углеродистая сталь", carbonEquivalent = 0.25, preheatBase = 0),
        "stainless" to Material("stainless", "Нерж. 304/316", density = 8.0, specificHeat = 0.5, thermalConductivity = 15.0, carbonEquivalent = 0.1, preheatBase = 0, notes = "Низкая теплопроводность"),
        "aluminum" to Material("aluminum", "Алюминий", density = 2.7, specificHeat = 0.9, thermalConductivity = 200.0, carbonEquivalent = 0.0, preheatBase = 50),
        "high_strength" to Material("high_strength", "Высокопрочная", carbonEquivalent = 0.45, preheatBase = 100),
        "duplex" to Material("duplex", "Дуплекс", carbonEquivalent = 0.3, preheatBase = 50),
        "s355" to Material("s355", "S355", carbonEquivalent = 0.4, preheatBase = 50),
        "pipeline_x65" to Material("pipeline_x65", "X65 трубная", carbonEquivalent = 0.42, preheatBase = 100),
        "chromoly_4130" to Material("chromoly_4130", "4130 хромолибден", carbonEquivalent = 0.5, preheatBase = 150),
        "s460" to Material("s460", "S460", carbonEquivalent = 0.45, preheatBase = 80),
        "hardox" to Material("hardox", "Hardox", carbonEquivalent = 0.55, preheatBase = 150),
        "p91" to Material("p91", "P91", carbonEquivalent = 0.6, preheatBase = 200),
        "titanium" to Material("titanium", "Титан", density = 4.5, specificHeat = 0.52, thermalConductivity = 17.0, preheatBase = 0),
        "nickel_alloy" to Material("nickel_alloy", "Inconel 625", density = 8.4, specificHeat = 0.43, thermalConductivity = 10.0, preheatBase = 0),
        "cast_iron" to Material("cast_iron", "Чугун", carbonEquivalent = 0.8, preheatBase = 200),
        "copper" to Material("copper", "Медь", density = 8.9, specificHeat = 0.385, thermalConductivity = 400.0, preheatBase = 100),
        "magnesium" to Material("magnesium", "Магний", density = 1.74, specificHeat = 1.0, thermalConductivity = 150.0, preheatBase = 50),
        "ah36" to Material("ah36", "AH36 судосталь", carbonEquivalent = 0.38, preheatBase = 50)
    )

    private val defects = listOf(
        Defect("Пористость", listOf("Влага", "Грязь на кромках", "Низкий расход газа", "Высокая скорость"), listOf("Очистить кромки", "Увеличить газ", "Снизить скорость", "Просушить проволоку")),
        Defect("Трещина", listOf("Высокий CE", "Недостаточный подогрев", "Водород", "Быстрое охлаждение"), listOf("Подогрев", "Медленное охлаждение", "Низководородные материалы", "Отпуск")),
        Defect("Непровар", listOf("Низкий ток", "Высокая скорость", "Большой зазор", "Неправильный угол"), listOf("Увеличить ток", "Снизить скорость", "Уменьшить зазор", "Корректный угол")),
        Defect("Подрез", listOf("Высокий ток", "Длинная дуга", "Неправильный угол", "Высокая скорость"), listOf("Снизить ток", "Укоротить дугу", "Правильный угол", "Контроль скорости")),
        Defect("Шлаковые включения", listOf("Грязь", "Неправильный газ", "Низкая температура ванны"), listOf("Очистка", "Правильный газ", "Выше ток"))
    )

    fun calculate(params: WeldParams): CalcResult {
        val mat = materials[params.materialId] ?: materials["mild_steel"]!!
        val processFactor = when (params.process) {
            "MIG" -> 1.0
            "TIG" -> 0.8
            "MMA" -> 0.9
            "FCAW" -> 1.1
            "SAW" -> 1.2
            else -> 1.0
        }
        val posFactor = when (params.position) {
            "1G", "2F" -> 1.0
            "3G", "3F" -> 0.85
            "4G", "4F" -> 0.75
            "5G", "6G" -> 0.7
            else -> 0.9
        }
        val baseCurrent = (params.thicknessMm * 25 + params.wireDiamMm * 80) * processFactor * posFactor
        val current = baseCurrent.coerceIn(50.0, 400.0)
        val voltage = when (params.process) {
            "MIG" -> 18.0 + params.wireDiamMm * 4
            "TIG" -> 12.0 + params.thicknessMm * 0.5
            else -> 20.0 + params.wireDiamMm * 3
        }
        val efficiency = when (params.process) {
            "MIG" -> 0.8
            "TIG" -> 0.6
            "MMA" -> 0.75
            "SAW" -> 0.9
            else -> 0.7
        }
        val travel = (current * 0.8 / params.thicknessMm).coerceIn(100.0, 600.0)
        val hi = (current * voltage * efficiency * 60) / (travel * 1000) // kJ/mm
        val t85 = (mat.specificHeat * mat.density * params.thicknessMm * params.thicknessMm) / (hi * mat.thermalConductivity * 10).coerceAtLeast(0.1)
        val passes = max(1, (params.thicknessMm / (params.wireDiamMm * 2.5)).toInt())
        val risk = (mat.carbonEquivalent * 100 + (if (params.thicknessMm > 12) 20 else 0) + (if (hi > 2.5) 15 else 0)).coerceIn(0.0, 100.0)
        val preheat = if (risk > 40 || mat.preheatBase > 0) "${mat.preheatBase + (risk / 5).toInt()}°C" else "Не требуется"
        val tips = mutableListOf<String>()
        if (risk > 50) tips.add("Высокий риск трещин: подогрев и контроль HI")
        if (params.position.contains("G") && params.position != "1G") tips.add("В вертикальных позициях снизьте ток на 10-15%")
        tips.add("Учебные расчёты. Всегда проверяйте WPS.")
        return CalcResult(current, voltage, current * 0.05, travel, hi, efficiency, t85, passes, risk, preheat, tips)
    }

    fun shopBrief(params: WeldParams): String {
        val calc = calculate(params)
        val mat = materials[params.materialId]!!
        return """Материал: ${mat.name} (CE≈${mat.carbonEquivalent})
Процесс: ${params.process}, газ: ${params.gas}
Рекомендуемый подогрев: ${calc.preheatSuggestion}
Interpass: не выше 250°C для большинства сталей
Советы: ${calc.tips.joinToString("; ")}"""
    }

    fun diagnoseWithConfidence(query: String): List<Diagnosis> {
        val q = query.lowercase()
        return defects.mapNotNull { d ->
            val score = d.name.lowercase().let { if (q.contains(it)) 80 else 0 } +
                d.causes.count { q.contains(it.lowercase().take(5)) } * 15
            if (score > 10) Diagnosis(d, score.coerceAtMost(95)) else null
        }.sortedByDescending { it.confidence }
    }

    fun suggestAdjustments(diag: Diagnosis): String =
        "Попробуйте: ${diag.defect.fixes.take(2).joinToString(", ")}"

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
            "Опасность высокого CE?" to listOf("Трещины", "Поры", "Подрез")
            // ещё 20+ в реальной версии можно расширить
        )
        return pool.shuffled().take(count.coerceAtLeast(5))
    }

    fun adaptiveQuizCount(completed: Set<String>, weak: Set<String>, lastScore: Int, lastTotal: Int): Int =
        when {
            weak.isNotEmpty() -> 15
            lastScore.toDouble() / lastTotal.coerceAtLeast(1) < 0.7 -> 12
            else -> 8
        }

    fun related(procedureId: String): List<String> = when (procedureId) {
        "kcp-overview" -> listOf("mode-switch", "keypad-numpad")
        "mode-switch" -> listOf("kcp-overview", "hmi-keys")
        else -> emptyList()
    }

    fun dailyTip(): String = listOf(
        "Всегда проверяйте зону перед движением робота.",
        "Enabling в T1 — только центральное положение.",
        "Контролируйте тепловложение для снижения риска трещин.",
        "Очистка кромок — лучшая профилактика пористости."
    ).random()
}
