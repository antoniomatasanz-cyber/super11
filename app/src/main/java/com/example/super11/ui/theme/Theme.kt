package com.example.super11.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF145C3A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8F26A),
    onPrimaryContainer = Color(0xFF103F2B),
    secondary = Color(0xFFE5824C),
    onSecondary = Color.White,
    tertiary = Color(0xFF6488C2),
    background = Color(0xFFF4F6F0),
    onBackground = Color(0xFF17251D),
    surface = Color.White,
    onSurface = Color(0xFF17251D),
    surfaceVariant = Color(0xFFE9EEE8),
    onSurfaceVariant = Color(0xFF69766D),
    outline = Color(0xFFB7C4B9)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFD8F26A),
    onPrimary = Color(0xFF103F2B),
    secondary = Color(0xFFFFB27F),
    tertiary = Color(0xFFA8C5FB),
    background = Color(0xFF10251B),
    surface = Color(0xFF183629),
    onSurface = Color(0xFFF2F5EF)
)

@Composable
fun Super11Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
