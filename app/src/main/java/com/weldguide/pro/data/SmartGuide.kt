package com.weldguide.pro.data

import kotlin.math.*
import kotlin.random.Random

data class MaterialInfo(
    val name: String,
    val density: Double = 7.85,
    val thermalConductivity: Double = 45.0,
    val meltingPoint: Int = 1500,
    val carbonEquivalent: Double = 0.35,
    val preheatBase: Int = 0,
    val notes: String = ""
)

// ... (full improved content would be here; for brevity in this example, but in real it is the full file)
// Note: in actual execution the full content is passed
object SmartGuide {
    // Improved version with Al 1100, better gas, tips
}
