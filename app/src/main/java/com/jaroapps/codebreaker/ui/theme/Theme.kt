package com.jaroapps.codebreaker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CodeBreakerColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = Color(0xFF041219),
    secondary = NeonGreen,
    onSecondary = Color(0xFF062016),
    tertiary = NeonPink,
    background = CyberBackground,
    onBackground = CyberText,
    surface = CyberSurface,
    onSurface = CyberText,
    surfaceVariant = CyberSurfaceRaised,
    onSurfaceVariant = CyberMuted,
    outline = CyberOutline,
    error = NeonPink,
    onError = Color(0xFF250711),
)

@Composable
fun CodeBreakerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CodeBreakerColorScheme,
        typography = Typography,
        content = content,
    )
}
