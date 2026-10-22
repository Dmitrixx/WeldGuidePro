package com.weldguide.pro.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NormalScheme = darkColorScheme(
    primary = KukaOrange,
    onPrimary = Color.White,
    secondary = KukaOrangeDark,
    background = BgMain,
    surface = BgPanel,
    surfaceVariant = BgCard,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,
    outline = Border,
    error = Danger
)

private val HighContrastScheme = darkColorScheme(
    primary = HcOrange,
    onPrimary = Color.Black,
    secondary = HcOrange,
    background = HcBgMain,
    surface = HcBgCard,
    surfaceVariant = HcBgCard,
    onBackground = HcTextPrimary,
    onSurface = HcTextPrimary,
    onSurfaceVariant = HcTextSecondary,
    outline = HcBorder,
    error = Danger
)

@Composable
fun WeldGuideTheme(
    highContrast: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (highContrast) HighContrastScheme else NormalScheme,
        typography = AppTypography,
        content = content
    )
}
