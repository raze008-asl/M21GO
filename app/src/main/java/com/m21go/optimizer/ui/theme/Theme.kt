package com.m21go.optimizer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val M21ColorScheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = Background,
    secondary = NeonGreen,
    background = Background,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    error = DangerRed
)

@Composable
fun M21GoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = M21ColorScheme,
        content = content
    )
}
