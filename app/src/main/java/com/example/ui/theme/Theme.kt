package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NeonColorScheme = darkColorScheme(
    primary = NeonPink,
    onPrimary = Color.White,
    primaryContainer = NeonPurpleDeep,
    onPrimaryContainer = Color.White,
    secondary = NeonPurple,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF201A3F),
    onSecondaryContainer = NeonCyan,
    tertiary = NeonCyan,
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF072A38),
    onTertiaryContainer = NeonCyanLight,
    background = NeonDarkBg,
    onBackground = TextPrimary,
    surface = NeonDarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFF141324),
    onSurfaceVariant = TextSecondary,
    outline = NeonGlassBorder,
    outlineVariant = Color(0xFF222038)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    // Neon Music is designed with a striking, atmospheric dark neon canvas
    MaterialTheme(
        colorScheme = NeonColorScheme,
        typography = Typography,
        content = content
    )
}
