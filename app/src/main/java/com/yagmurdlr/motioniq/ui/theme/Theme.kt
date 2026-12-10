package com.yagmurdlr.motioniq.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MotionIQColors = darkColorScheme(
    primary = Indigo,
    onPrimary = Color.White,
    background = Background,
    onBackground = Ink,
    surface = Surface,
    onSurface = Ink,
    surfaceVariant = SurfaceStrong,
    onSurfaceVariant = InkSoft,
    outline = Border,
    error = Color(0xFFF87171),
)

@Composable
fun MotionIQTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MotionIQColors,
        typography = Typography,
        content = content
    )
}
