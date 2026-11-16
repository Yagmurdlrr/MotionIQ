package com.yagmurdlr.motioniq.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val MotionIQColors = lightColorScheme(
    primary = Indigo,
    onPrimary = Surface,
    background = Background,
    onBackground = Ink,
    surface = Surface,
    onSurface = Ink,
    onSurfaceVariant = InkSoft,
    outline = Border,
)

@Composable
fun MotionIQTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MotionIQColors,
        typography = Typography,
        content = content
    )
}