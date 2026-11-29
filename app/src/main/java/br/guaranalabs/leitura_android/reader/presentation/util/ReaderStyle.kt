package br.guaranalabs.leitura_android.reader.presentation.util

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import br.guaranalabs.leitura_android.R
import br.guaranalabs.leitura_android.reader.domain.model.ReaderFont
import br.guaranalabs.leitura_android.reader.domain.model.ReaderLineSpacing
import br.guaranalabs.leitura_android.reader.domain.model.ReaderMargin
import br.guaranalabs.leitura_android.reader.domain.model.ReaderTheme
import br.guaranalabs.leitura_android.reader.domain.model.ReaderThemeMode
import br.guaranalabs.leitura_android.ui.theme.AtkinsonHyperlegible
import br.guaranalabs.leitura_android.ui.theme.EbGaramond
import br.guaranalabs.leitura_android.ui.theme.Literata

/** Same palettes as the web reader. Body text stays well above WCAG AA in all three. */
data class ReaderPalette(
    val background: Color,
    val foreground: Color,
    val muted: Color,
    val mutedForeground: Color,
    val border: Color,
    val popover: Color,
)

val ReaderTheme.palette: ReaderPalette
    get() = when (this) {
        ReaderTheme.PAPER -> ReaderPalette(
            background = Color(0xFFFBF8F1),
            foreground = Color(0xFF2B2A27),
            muted = Color(0xFFF1EDE3),
            mutedForeground = Color(0xFF6B675E),
            border = Color(0xFFE6E0D2),
            popover = Color(0xFFFDFBF6),
        )
        ReaderTheme.SEPIA -> ReaderPalette(
            background = Color(0xFFF4ECD8),
            foreground = Color(0xFF433422),
            muted = Color(0xFFEBE1C8),
            mutedForeground = Color(0xFF6E5F48),
            border = Color(0xFFDFD2B3),
            popover = Color(0xFFF8F2E3),
        )
        ReaderTheme.NIGHT -> ReaderPalette(
            background = Color(0xFF1C1B19),
            foreground = Color(0xFFD6D2C9),
            muted = Color(0xFF262522),
            mutedForeground = Color(0xFF9A958B),
            border = Color(0xFF33312D),
            popover = Color(0xFF232220),
        )
    }

/** Backgrounds of the word statuses on the page. Learned and ignored words have none. */
data class WordHighlightColors(
    val new: Color,
    val familiar: Color,
    /**
     * Highlighted passages: green, so they never read as a word's blue or amber. The passage being
     * selected uses it stronger.
     */
    val passage: Color,
)

/**
 * Word colours tuned for each theme, so blue still reads as blue and amber as amber:
 * - "Nova" is by far the most common status, so it is the quietest;
 * - "Familiar" (the words being learned) stands out more;
 * - on Sépia a plain sky blue turns grey-green over the beige, so it gets a deeper blue, and the
 *   amber leans orange so it isn't lost in the yellowish paper.
 */
val ReaderTheme.wordColors: WordHighlightColors
    get() = when (this) {
        ReaderTheme.PAPER -> WordHighlightColors(
            new = Color(0xFF0EA5E9).copy(alpha = 0.11f),
            familiar = Color(0xFFF59E0B).copy(alpha = 0.28f),
            passage = Color(0xFF22C55E).copy(alpha = 0.18f),
        )
        ReaderTheme.SEPIA -> WordHighlightColors(
            // Over beige, a sky blue cancels out into grey; a violet-leaning blue stays blue.
            new = Color(0xFF2563EB).copy(alpha = 0.20f),
            familiar = Color(0xFFE08A1E).copy(alpha = 0.30f),
            passage = Color(0xFF16A34A).copy(alpha = 0.22f),
        )
        ReaderTheme.NIGHT -> WordHighlightColors(
            new = Color(0xFF38BDF8).copy(alpha = 0.13f),
            familiar = Color(0xFFFCD34D).copy(alpha = 0.22f),
            // Stronger than the other themes: at low strength, green and the blue of new words
            // both fade into the same dark teal on the night background.
            passage = Color(0xFF4ADE80).copy(alpha = 0.30f),
        )
    }

val ReaderThemeMode.labelRes: Int
    get() = when (this) {
        ReaderThemeMode.SYSTEM -> R.string.reader_theme_system
        ReaderThemeMode.PAPER -> R.string.reader_theme_paper
        ReaderThemeMode.SEPIA -> R.string.reader_theme_sepia
        ReaderThemeMode.NIGHT -> R.string.reader_theme_night
    }

val ReaderLineSpacing.labelRes: Int
    get() = when (this) {
        ReaderLineSpacing.COMPACT -> R.string.reader_line_spacing_compact
        ReaderLineSpacing.NORMAL -> R.string.reader_line_spacing_normal
        ReaderLineSpacing.RELAXED -> R.string.reader_line_spacing_relaxed
    }

val ReaderMargin.labelRes: Int
    get() = when (this) {
        ReaderMargin.NARROW -> R.string.reader_margin_narrow
        ReaderMargin.NORMAL -> R.string.reader_margin_normal
        ReaderMargin.WIDE -> R.string.reader_margin_wide
    }

/** The whole reader (bars and sheets too) takes the theme's colours, like the web's `html.reader-*`. */
fun ReaderTheme.colorScheme(): ColorScheme {
    val p = palette
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = p.foreground,
        onPrimary = p.background,
        primaryContainer = p.muted,
        onPrimaryContainer = p.foreground,
        secondaryContainer = p.muted,
        onSecondaryContainer = p.foreground,
        background = p.background,
        onBackground = p.foreground,
        surface = p.background,
        onSurface = p.foreground,
        surfaceVariant = p.muted,
        onSurfaceVariant = p.mutedForeground,
        surfaceContainerLowest = p.background,
        surfaceContainerLow = p.popover,
        surfaceContainer = p.popover,
        surfaceContainerHigh = p.muted,
        surfaceContainerHighest = p.border,
        outline = p.mutedForeground,
        outlineVariant = p.border,
        tertiary = if (isDark) Color(0xFF8AB4E8) else Color(0xFF0068D6),
    )
}

/** The reading fonts. Only the reader uses them; the rest of the app is set in Geist. */
val ReaderFont.fontFamily: FontFamily
    get() = when (this) {
        ReaderFont.SERIF -> Literata
        ReaderFont.CLASSIC -> EbGaramond
        ReaderFont.LEGIBLE -> AtkinsonHyperlegible
    }

val ReaderFont.hintRes: Int
    get() = when (this) {
        ReaderFont.SERIF -> R.string.reader_font_serif_hint
        ReaderFont.CLASSIC -> R.string.reader_font_classic_hint
        ReaderFont.LEGIBLE -> R.string.reader_font_legible_hint
    }
