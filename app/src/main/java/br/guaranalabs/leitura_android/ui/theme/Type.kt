package br.guaranalabs.leitura_android.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val defaults = Typography()

/*
 * Material's type scale set in Geist. Geist is designed with tight spacing, so Material's
 * extra letter spacing (made for Roboto) is removed, and headings get the slightly
 * negative tracking and semibold weight they have on the website.
 */

private fun TextStyle.geist(
    weight: FontWeight,
    letterSpacing: Float = 0f,
): TextStyle = copy(fontFamily = Geist, fontWeight = weight, letterSpacing = letterSpacing.sp)

val Typography = Typography(
    displayLarge = defaults.displayLarge.geist(FontWeight.SemiBold, letterSpacing = -1.5f),
    displayMedium = defaults.displayMedium.geist(FontWeight.SemiBold, letterSpacing = -1f),
    displaySmall = defaults.displaySmall.geist(FontWeight.SemiBold, letterSpacing = -0.75f),
    headlineLarge = defaults.headlineLarge.geist(FontWeight.SemiBold, letterSpacing = -0.75f),
    headlineMedium = defaults.headlineMedium.geist(FontWeight.SemiBold, letterSpacing = -0.5f),
    headlineSmall = defaults.headlineSmall.geist(FontWeight.SemiBold, letterSpacing = -0.4f),
    titleLarge = defaults.titleLarge.geist(FontWeight.SemiBold, letterSpacing = -0.3f),
    titleMedium = defaults.titleMedium.geist(FontWeight.Medium, letterSpacing = -0.1f),
    titleSmall = defaults.titleSmall.geist(FontWeight.Medium),
    bodyLarge = defaults.bodyLarge.geist(FontWeight.Normal),
    bodyMedium = defaults.bodyMedium.geist(FontWeight.Normal),
    bodySmall = defaults.bodySmall.geist(FontWeight.Normal, letterSpacing = 0.1f),
    labelLarge = defaults.labelLarge.geist(FontWeight.Medium),
    labelMedium = defaults.labelMedium.geist(FontWeight.Medium, letterSpacing = 0.1f),
    labelSmall = defaults.labelSmall.geist(FontWeight.Medium, letterSpacing = 0.2f),
)
