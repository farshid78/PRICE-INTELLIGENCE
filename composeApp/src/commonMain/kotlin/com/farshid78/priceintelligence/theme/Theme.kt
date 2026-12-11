package com.farshid78.priceintelligence.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = PiElectricBlue,
    onPrimary = Color.White,
    primaryContainer = PiElectricBlueContainer,
    secondary = PiTeal,
    secondaryContainer = PiTealContainer,
    background = PiBackgroundLight,
    surface = PiSurfaceLight,
    onSurface = PiOnSurfaceLight,
    error = PiError,
)

private val DarkColors = darkColorScheme(
    primary = PiTeal,
    onPrimary = Color.Black,
    primaryContainer = PiNavyLight,
    secondary = PiElectricBlue,
    secondaryContainer = PiNavy,
    background = PiBackgroundDark,
    surface = PiSurfaceDark,
    onSurface = PiOnSurfaceDark,
    error = PiError,
)

@Composable
fun PriceIntelligenceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = PriceIntelligenceTypography,
        content = content,
    )
}