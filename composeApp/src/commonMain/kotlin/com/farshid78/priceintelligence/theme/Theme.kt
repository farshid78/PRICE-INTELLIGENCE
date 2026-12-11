package com.farshid78.priceintelligence.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = PiPrimary,
    onPrimary = Color.White,
    primaryContainer = PiPrimaryContainer,
    secondary = PiSecondary,
    secondaryContainer = PiSecondaryContainer,
    background = PiBackground,
    surface = PiSurface,
    error = PiError,
)

private val DarkColors = darkColorScheme(
    primary = PiPrimaryDark,
    onPrimary = Color.Black,
    background = PiBackgroundDark,
    surface = PiSurfaceDark,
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