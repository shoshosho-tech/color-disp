package com.example.colordisp

import androidx.compose.ui.graphics.Color

data class ColorPreset(
    val name: String,
    val color: Color,
)

val DefaultColorPresets = listOf(
    ColorPreset("White", Color(0xFFFFFFFF)),
    ColorPreset("Black", Color(0xFF000000)),
    ColorPreset("Red", Color(0xFFFF0000)),
    ColorPreset("Green", Color(0xFF00FF00)),
    ColorPreset("Blue", Color(0xFF0000FF)),
    ColorPreset("Cyan", Color(0xFF00FFFF)),
    ColorPreset("Magenta", Color(0xFFFF00FF)),
    ColorPreset("Yellow", Color(0xFFFFFF00)),
    ColorPreset("Warm Light", Color(0xFFFFD699)),
    ColorPreset("Soft Pink", Color(0xFFFFB3C6)),
)
