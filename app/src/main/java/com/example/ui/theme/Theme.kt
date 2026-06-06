package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = GoldAccent,
    secondary = VioletBright,
    tertiary = LavenderSoft,
    background = IndigoBase,
    surface = SurfaceSlate,
    onPrimary = IndigoBase,
    onSecondary = IndigoBase,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    outline = BorderIndigo,
    error = AccentRed
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF6366F1), // Calm blue-violet
    secondary = Color(0xFF8B5CF6), // Indigo
    tertiary = Color(0xFFB45309), // Warm amber
    background = Color(0xFFF8FAFC),
    surface = Color(0xFFFFFFFF),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A),
    outline = Color(0xFFE2E8F0),
    error = Color(0xFFEF4444)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // We enforce our Cosmic experience (dark theme is incredibly appropriate for distraction-free night prep!)
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
