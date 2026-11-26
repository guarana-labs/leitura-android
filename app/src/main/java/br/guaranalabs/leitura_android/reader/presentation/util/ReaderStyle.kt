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
import br.guaranalabs.leitura_android.ui.theme.Geist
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
        ReaderFont.SANS -> Geist
        ReaderFont.SERIF -> Literata
        ReaderFont.LEGIBLE -> AtkinsonHyperlegible
    }

val ReaderFont.hintRes: Int
    get() = when (this) {
        ReaderFont.SANS -> R.string.reader_font_sans_hint
        ReaderFont.SERIF -> R.string.reader_font_serif_hint
        ReaderFont.LEGIBLE -> R.string.reader_font_legible_hint
    }
