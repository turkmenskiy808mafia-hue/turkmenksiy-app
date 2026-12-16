package com.turkmenksiy.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = CoralPrimary,
    onPrimary = WarmSurface,
    secondary = AccentGold,
    onSecondary = DeepInk,
    background = WarmBackground,
    onBackground = DeepInk,
    surface = WarmSurface,
    onSurface = DeepInk
)

@Composable
fun TurkmenksiyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        content = content
    )
}
