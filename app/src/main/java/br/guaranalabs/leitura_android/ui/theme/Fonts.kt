@file:OptIn(ExperimentalTextApi::class)

package br.guaranalabs.leitura_android.ui.theme

import androidx.annotation.FontRes
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import br.guaranalabs.leitura_android.R

/*
 * Fonts are bundled (res/font) because the app works offline. Each file is a variable font,
 * so one file covers every weight. All of them are under the SIL Open Font License, from Google Fonts.
 */

private val weights = listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold)

private fun variableFontFamily(@FontRes resId: Int): FontFamily = FontFamily(
    weights.map { weight ->
        Font(
            resId = resId,
            weight = weight,
            variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
        )
    },
)

/** The interface font, as on the website. Not used for book text. */
val Geist = variableFontFamily(R.font.geist)

/** Reading font: a serif designed for long reading on screens. The reader's default. */
val Literata = variableFontFamily(R.font.literata)

/** Reading font: a classic book serif; the fastest on average in Wallace et al. (2022). */
val EbGaramond = variableFontFamily(R.font.eb_garamond)

/** Reading font: maximum legibility, very distinct letters. */
val AtkinsonHyperlegible = variableFontFamily(R.font.atkinson_hyperlegible_next)
