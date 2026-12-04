package com.commit451.bitmapji.sample

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Ink = Color(0xFF142232)
private val Paper = Color(0xFFF7F9FC)
private val Gold = Color(0xFFFFD05A)

private val LightColors = lightColorScheme(
    primary = Ink,
    onPrimary = Color.White,
    primaryContainer = Gold,
    onPrimaryContainer = Ink,
    secondary = Color(0xFF22695E),
    onSecondary = Color.White,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Color(0xFFE3E8EE),
    onSurfaceVariant = Color(0xFF4B5D70),
    surfaceTint = Ink,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF1F4F8),
    surfaceContainer = Color(0xFFEBEFF4),
    surfaceContainerHigh = Color(0xFFE5EAF0),
    surfaceContainerHighest = Color(0xFFDFE5EC),
)

private val DarkColors = darkColorScheme(
    primary = Gold,
    onPrimary = Ink,
    primaryContainer = Color(0xFF35485B),
    onPrimaryContainer = Color(0xFFFFE4A5),
    secondary = Color(0xFF92D9C8),
    onSecondary = Color(0xFF093C32),
    background = Ink,
    onBackground = Color(0xFFE6ECF2),
    surface = Ink,
    onSurface = Color(0xFFE6ECF2),
    surfaceVariant = Color(0xFF35485B),
    onSurfaceVariant = Color(0xFFBAC8D6),
    surfaceTint = Gold,
    surfaceContainerLowest = Color(0xFF0D1927),
    surfaceContainerLow = Color(0xFF192A3D),
    surfaceContainer = Color(0xFF1F3145),
    surfaceContainerHigh = Color(0xFF283B50),
    surfaceContainerHighest = Color(0xFF31465D),
)

@Composable
internal fun BitmapjiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
