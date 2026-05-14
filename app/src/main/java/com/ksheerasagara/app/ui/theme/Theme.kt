package com.ksheerasagara.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF1F7A4D),
    secondary = Color(0xFF5B6F3A),
    tertiary = Color(0xFF9A5B22),
    background = Color(0xFFF8FAF6),
    surface = Color(0xFFFFFFFF)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8FD6A7),
    secondary = Color(0xFFC2D18D),
    tertiary = Color(0xFFE0B37C),
    background = Color(0xFF111511),
    surface = Color(0xFF1A1F1A)
)

@Composable
fun KsheeraTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
