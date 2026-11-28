package br.guaranalabs.leitura_android.reader.domain.model

/**
 * Fonts the reader can use. Names are proper names, never translated.
 * [sizeScale] evens out x-height differences, so each size step looks about the same in every font.
 */
enum class ReaderFont(val displayName: String, val sizeScale: Float = 1f) {
    // Literata was designed for long reading on screens.
    SERIF("Literata"),
    // Garamond's small x-height makes it look smaller than Literata at the same size.
    CLASSIC("EB Garamond", sizeScale = 1.1f),
    LEGIBLE("Atkinson Hyperlegible"),
}

/** Colour themes for the reader only. Softer than pure black-on-white for long sessions. */
enum class ReaderTheme(val isDark: Boolean) {
    PAPER(isDark = false),
    SEPIA(isDark = false),
    NIGHT(isDark = true),
}

/** The theme the user picked: follow the phone (Papel by day, Noite at night) or a fixed one. */
enum class ReaderThemeMode {
    SYSTEM,
    PAPER,
    SEPIA,
    NIGHT;

    fun resolve(isSystemDark: Boolean): ReaderTheme = when (this) {
        SYSTEM -> if (isSystemDark) ReaderTheme.NIGHT else ReaderTheme.PAPER
        PAPER -> ReaderTheme.PAPER
        SEPIA -> ReaderTheme.SEPIA
        NIGHT -> ReaderTheme.NIGHT
    }
}

/** Space between lines, as a multiple of the font size. */
enum class ReaderLineSpacing(val multiplier: Float) {
    COMPACT(1.4f),
    NORMAL(1.65f),
    RELAXED(1.9f),
}

/** Space on the left and right of the text, in dp. */
enum class ReaderMargin(val horizontalDp: Int) {
    NARROW(12),
    NORMAL(24),
    WIDE(40),
}

/** Reader font sizes in sp, smallest to largest. */
val READER_FONT_SIZES = listOf(16, 18, 20, 22, 24)
const val DEFAULT_FONT_SIZE_INDEX = 1

/** How the reader looks. Saved on the device and shared by every book. */
data class ReaderSettings(
    /** Index into [READER_FONT_SIZES]. */
    val fontSizeIndex: Int = DEFAULT_FONT_SIZE_INDEX,
    val font: ReaderFont = ReaderFont.SERIF,
    val themeMode: ReaderThemeMode = ReaderThemeMode.SYSTEM,
    val lineSpacing: ReaderLineSpacing = ReaderLineSpacing.NORMAL,
    val margin: ReaderMargin = ReaderMargin.NORMAL,
)
