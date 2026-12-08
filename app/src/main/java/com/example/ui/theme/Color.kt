package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Brand Rainbow Palette
val RainbowRed = Color(0xFFFF2A5F)
val RainbowOrange = Color(0xFFFF7A00)
val RainbowYellow = Color(0xFFFFD000)
val RainbowGreen = Color(0xFF16DB65)
val RainbowCyan = Color(0xFF00C2FF)
val RainbowIndigo = Color(0xFF4F46E5)
val RainbowPurple = Color(0xFFB5179E)

val RainbowGradientList = listOf(
    RainbowRed,
    RainbowOrange,
    RainbowYellow,
    RainbowGreen,
    RainbowCyan,
    RainbowIndigo,
    RainbowPurple
)

val RainbowBrush = Brush.horizontalGradient(RainbowGradientList)

// Dark Theme Colors
val DarkBg = Color(0xFF070B16)
val DarkSurface = Color(0xFF10172A)
val DarkSurface2 = Color(0xFF172038)
val DarkText = Color(0xFFF8FAFC)
val DarkMuted = Color(0xFF94A3B8)
val DarkBorder = Color(0x2EFFFFFF)

// Light Theme Colors
val LightBg = Color(0xFFF4F7FB)
val LightSurface = Color(0xFFFFFFFF)
val LightSurface2 = Color(0xFFEEF2F8)
val LightText = Color(0xFF0F172A)
val LightMuted = Color(0xFF475569)
val LightBorder = Color(0x1F0F172A)
