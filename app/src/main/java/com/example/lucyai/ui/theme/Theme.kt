package com.example.lucyai.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = LucyPrimary,
    onPrimary = Color.White,
    primaryContainer = LucyPrimaryLight,
    onPrimaryContainer = LucyPrimaryDark,
    secondary = LucySkyBlue,
    onSecondary = Color.White,
    secondaryContainer = LucySkyBlueLight,
    onSecondaryContainer = LucySkyBlueHover,
    background = LucyBackground,
    onBackground = LucyTextPrimary,
    surface = LucySurface,
    onSurface = LucyTextPrimary,
    surfaceVariant = LucyBackground,
    onSurfaceVariant = LucyTextSecondary,
    outline = LucyBorder,
    error = LucyError,
    onError = Color.White
)

private val DarkColorScheme = lightColorScheme(
    primary = LucyPrimary,
    onPrimary = Color.White,
    primaryContainer = LucyPrimaryLight,
    onPrimaryContainer = LucyPrimaryDark,
    secondary = LucySkyBlue,
    onSecondary = Color.White,
    secondaryContainer = LucySkyBlueLight,
    onSecondaryContainer = LucySkyBlueHover,
    background = LucyBackground,
    onBackground = LucyTextPrimary,
    surface = LucySurface,
    onSurface = LucyTextPrimary,
    surfaceVariant = LucyBackground,
    onSurfaceVariant = LucyTextSecondary,
    outline = LucyBorder,
    error = LucyError,
    onError = Color.White
)

@Composable
fun LUCYAITheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
