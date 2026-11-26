package br.guaranalabs.leitura_android.reader.domain.model

/** Fonts the reader can use. Names are proper names, never translated. */
enum class ReaderFont(val displayName: String) {
    SANS("Geist"),
    // Literata was designed for long reading on screens.
    SERIF("Literata"),
    LEGIBLE("Atkinson Hyperlegible"),
}

/** Colour themes for the reader only. Softer than pure black-on-white for long sessions. */
enum class ReaderTheme(val isDark: Boolean) {
    PAPER(isDark = false),
    SEPIA(isDark = false),
    NIGHT(isDark = true),
}

/** Reader font sizes in sp, smallest to largest. */
val READER_FONT_SIZES = listOf(16, 18, 20, 22, 24)
const val DEFAULT_FONT_SIZE_INDEX = 1
