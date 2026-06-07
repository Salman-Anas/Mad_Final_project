package com.example.caltrack

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

val PrimaryGreen = Color(0xFF00C853)
val AccentOrange = Color(0xFFFF6D00)
val AccentPink = Color(0xFFE91E63)
val AccentBlue = Color(0xFF2979FF)
val BgDark = Color(0xFF0D1117)
val BgCard = Color(0xFF161B22)
val BgCardAlt = Color(0xFF1C2128)
val TextPrimary = Color(0xFFF0F6FC)
val TextSecondary = Color(0xFF8B949E)

fun appColorScheme() = darkColorScheme(
    primary = PrimaryGreen,
    primaryContainer = Color(0xFF003822),
    secondary = AccentOrange,
    background = BgDark,
    surface = BgCard,
    onPrimary = Color.Black,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)
