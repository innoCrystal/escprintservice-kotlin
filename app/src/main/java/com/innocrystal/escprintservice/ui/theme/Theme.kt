package com.innocrystal.escprintservice.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable

private val AppDarkColorScheme =
    darkColorScheme(
        primary = Color(0xFF8BB7FF),
        onPrimary = Color(0xFF08234D),
        secondary = Color(0xFFB6C8E8),
        background = Color(0xFF080F20),
        surface = Color(0xFF111A2E),
        surfaceVariant = Color(0xFF1B2740),
        onBackground = Color(0xFFE8EEF9),
        onSurface = Color(0xFFE8EEF9),
        onSurfaceVariant = Color(0xFFAAB8D0),
        outline = Color(0xFF435474),
        error = Color(0xFFFFA8A8),
    )

private val AppLightColorScheme =
    lightColorScheme(
        primary = Color(0xFF1769D1),
        secondary = Color(0xFF4A5E7B),
    )

@Composable
fun OpenESCPOSPrintServiceTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme =
        if (darkTheme) {
            AppDarkColorScheme
        } else {
            AppLightColorScheme
        }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content,
    )
}
