package com.mythica.creatures.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NightSky = Color(0xFF1B1036)
private val Twilight = Color(0xFF3A2A6B)
private val Aurora = Color(0xFF8B7CF6)
private val Star = Color(0xFFFFD86B)
private val Mist = Color(0xFFEDE9FB)

private val DarkColors = darkColorScheme(
    primary = Aurora,
    onPrimary = Color.White,
    secondary = Star,
    background = NightSky,
    onBackground = Mist,
    surface = Twilight,
    onSurface = Mist,
    surfaceVariant = Color(0xFF2A1E52),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF6750A4),
    onPrimary = Color.White,
    secondary = Color(0xFFD8A800),
    background = Color(0xFFFCFAFF),
    onBackground = Color(0xFF1B1036),
    surface = Color(0xFFF3EFFB),
    onSurface = Color(0xFF1B1036),
)

@Composable
fun MythicaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = MythicaTypography,
        content = content,
    )
}
