package me.magnum.melonds.ui.theme

import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import me.magnum.melonds.R

val uncheckedThumbColor: Color @Composable get() = colorResource(id = R.color.switchThumbUnselected)
val gameMasteryColor: Color get() = Color(0xFFFFD700)

// PixelDs theme: Midnight Lime — navy #0A0F16 + lime #A3E635.
// Values mirror res/values/colors.xml (light) and res/values-night/colors.xml (dark).
// Light secondary uses the darker lime #65A30D (melonDark) instead of #A3E635:
// bright lime on a near-white surface is unreadable as text/button accent (~1.8:1),
// while #65A30D keeps navy-on-lime buttons at ~5.3:1 and accent text at ~3.1:1.
val LightMelonColors @Composable get() = lightColors(
    primary = Color(0xFF0A0F16),          // R.color.colorPrimary
    primaryVariant = Color(0xFF060A10),   // R.color.colorPrimaryDark
    secondary = Color(0xFF65A30D),        // R.color.melonDark
    secondaryVariant = Color(0xFF65A30D), // R.color.melonDark
    background = Color(0xFFFAFAFA),       // R.color.colorBackground
    surface = Color(0xFFFAFAFA),          // R.color.colorSurface
    onPrimary = Color(0xFFFFFFFF),        // R.color.colorOnPrimary
    onSecondary = Color(0xFF0A0F16),      // navy text on lime
    onSurface = Color(0xFF222222),        // R.color.textColorPrimary
    onBackground = Color(0xFF767676),     // R.color.textColorSecondary
)

val DarkMelonColors @Composable get() = darkColors(
    primary = Color(0xFF0A0F16),          // R.color.colorPrimary
    primaryVariant = Color(0xFF060A10),   // R.color.colorPrimaryDark
    secondary = Color(0xFFA3E635),        // R.color.melonMain
    secondaryVariant = Color(0xFF65A30D), // R.color.melonDark
    background = Color(0xFF0A0F16),       // R.color.colorBackground
    surface = Color(0xFF111827),          // R.color.colorSurface
    onPrimary = Color(0xFFFFFFFF),        // R.color.colorOnPrimary
    onSecondary = Color(0xFF0A0F16),      // navy text on lime
    onSurface = Color(0xFFFFFFFF),        // R.color.textColorPrimary
    onBackground = Color(0xFFC1C1C1),     // R.color.textColorSecondary
)
