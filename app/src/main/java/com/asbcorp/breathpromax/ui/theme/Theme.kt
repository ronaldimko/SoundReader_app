package com.asbcorp.breathpromax.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF5CE1E6),
    secondary = Color(0xFF7C8DFF),
    tertiary = Color(0xFF3AFF9B),
    background = Color(0xFF070B14),
    surface = Color(0xFF0F1726),
    surfaceContainerLow = Color(0xFF132037),
    onPrimary = Color.Black,
    onBackground = Color(0xFFE9F1FF),
    onSurface = Color(0xFFE9F1FF)
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFF005F73),
    secondary = Color(0xFF3D5A80)
)

@Composable
fun BreathProMaxTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkScheme else LightScheme,
        typography = Typography,
        content = content
    )
}
