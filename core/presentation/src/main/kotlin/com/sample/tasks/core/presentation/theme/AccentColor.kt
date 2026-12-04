package com.sample.tasks.core.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class AccentColor(private val light: Color, private val dark: Color) {
    RED(light = Color(0xFFC62828), dark = Color(0xFFEF9A9A)),
    ORANGE(light = Color(0xFFE65100), dark = Color(0xFFFFB74D)),
    YELLOW(light = Color(0xFF9E7700), dark = Color(0xFFFFE082)),
    GREEN(light = Color(0xFF2E7D32), dark = Color(0xFFA5D6A7)),
    TEAL(light = Color(0xFF00796B), dark = Color(0xFF80CBC4)),
    BLUE(light = Color(0xFF1565C0), dark = Color(0xFF90CAF9)),
    PURPLE(light = Color(0xFF6A1B9A), dark = Color(0xFFCE93D8)),
    PINK(light = Color(0xFFAD1457), dark = Color(0xFFF48FB1)),
    ;

    @Composable
    fun color(): Color = if (LocalDarkTheme.current) dark else light
}
