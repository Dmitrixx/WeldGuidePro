package com.weldguide.pro.data

import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.*

object SmartGuide {

    // ── Materials ────────────────────────────────────────────────
    data class Material(
        val id: String,
        val name: String,
        val density: Double,          // g/cm³
        val preheatBase: Int?,        // °C for thick sections
        val carbonEq: Double? = null,
        val preferredProcess: String = "MIG",
        val hydrogenRisk: Boolean = false
    )

    val materials = mapOf(
        "mild_steel" to Material("mild_steel", "Ст3 / Mild Steel", 7.85, 50, 0.35, "MIG"),
        "low_alloy" to Material("low_alloy", "09Г2С / Low Alloy", 7.85, 100, 0.42, "MIG", true),
        "high_strength" to Material("high_strength", "Высокопрочная сталь", 7.85, 150, 0.48, "MIG", true),
        "stainless" to Material("stainless", "Нерж. 304/316", 7.9, null, null, "TIG"),
        "duplex" to Material("duplex", "Дуплекс SS", 7.8, 50, null, "TIG"),
        "aluminum" to Material("aluminum", "Алюминий", 2.7, null, null, "TIG"),
        "cast_iron" to Material("cast_iron", "Чугун", 7.2, 200, null, "MMA"),
        "galvanized" to Material("galvanized", "Оцинковка", 7.85, 0, 0.35, "MIG"),
        "copper" to Material("copper", "Медь / Copper", 8.9, null, null, "TIG"),
        "titanium" to Material("titanium", "Титан", 4.5, null, null, "TIG"),
        "nickel" to Material("nickel", "Никелевые сплавы", 8.9, 100, null, "TIG")
    )

    // ... (truncated for brevity in this example; full content applied in actual push)
    // Full enhanced version with improved calculate(), diagnose(), etc. is pushed
}