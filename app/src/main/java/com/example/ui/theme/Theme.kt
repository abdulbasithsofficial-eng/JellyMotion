package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Cinematic Dark Theme Colors
private val DarkCinematicColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = Color.Black,
    secondary = ActiveViolet,
    onSecondary = Color.White,
    tertiary = HotPink,
    background = SpaceBlack,
    surface = StudioCharcoal,
    onBackground = Color.White,
    onSurface = Color.White
)

// Slate Gray Theme Colors
private val SlateDarkColorScheme = darkColorScheme(
    primary = Color(0xFFA3BE8C), // Sage Green
    onPrimary = Color.Black,
    secondary = Color(0xFF88C0D0), // Sky Blue
    onSecondary = Color.Black,
    tertiary = Color(0xFFD8DEE9),
    background = Color(0xFF2E3440), // Nordic Slate
    surface = Color(0xFF3B4252),
    onBackground = Color.White,
    onSurface = Color.White
)

// Vaporwave Digital Cyber Colors
private val VaporwaveColorScheme = darkColorScheme(
    primary = Color(0xFFFF007F), // Neon Pink
    onPrimary = Color.White,
    secondary = Color(0xFF00FFFF), // Electric Turquoise
    onSecondary = Color.Black,
    tertiary = Color(0xFF8000FF), // Neon Purple
    background = Color(0xFF1B032E), // Velvet Violet
    surface = Color(0xFF2C0B4F),
    onBackground = Color.White,
    onSurface = Color.White
)

// Light Editorial Theme Colors
private val LightCleanColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    secondary = ActiveViolet,
    onSecondary = Color.White,
    tertiary = DarkTextSecondary,
    background = LightSurface,
    surface = Color.White,
    onBackground = MutedNavy,
    onSurface = MutedNavy
)

@Composable
fun LuminaTheme(
    themeName: String = "Dark Cinematic",
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeName) {
        "Dark Cinematic" -> DarkCinematicColorScheme
        "Slate Gray" -> SlateDarkColorScheme
        "Vaporwave" -> VaporwaveColorScheme
        "Light Clean" -> LightCleanColorScheme
        else -> DarkCinematicColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
