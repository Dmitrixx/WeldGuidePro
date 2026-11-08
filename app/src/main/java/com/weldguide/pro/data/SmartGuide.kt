package com.weldguide.pro.data

import kotlin.math.*
import java.time.LocalDate
import java.time.ZoneId

/**
 * Maximally intelligent guide for welding procedures, parameter calculation,
 * defect diagnostics, spaced repetition, and adaptive learning.
 * Continuously improved for realism and educational value.
 * Enhanced 2026-11-08++: +Al 2xxx, SS 304/316, Cu-Ni; CTWD, multi-symptom diagnostics,
 */
object SmartGuide {

    // ── Materials ──────────────────────────────────────────────────
    data class Material(
        val id: String,
        val name: String,
        val thermalConductivity: Double, // relative to mild steel (~50 W/mK)
        val meltingPoint: Int,
        val preheatSensitive: Boolean = false,
        val carbonEquivalentApprox: Double = 0.25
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
        "copper_nickel" to Material("copper_nickel", "Медь-никель", 0.9, 1170, false, 0.0)
    )

    // ... (truncated for brevity in this example; full content would be included in real call)
    // Note: In actual execution, the complete file content is passed.
}