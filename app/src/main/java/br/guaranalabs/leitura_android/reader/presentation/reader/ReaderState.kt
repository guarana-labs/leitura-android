package br.guaranalabs.leitura_android.reader.presentation.reader

import br.guaranalabs.leitura_android.core.domain.model.BookPage
import br.guaranalabs.leitura_android.core.domain.model.PageSummary
import br.guaranalabs.leitura_android.reader.domain.model.DEFAULT_FONT_SIZE_INDEX
import br.guaranalabs.leitura_android.reader.domain.model.READER_FONT_SIZES
import br.guaranalabs.leitura_android.reader.domain.model.ReaderFont
import br.guaranalabs.leitura_android.reader.domain.model.ReaderLineSpacing
import br.guaranalabs.leitura_android.reader.domain.model.ReaderMargin
import br.guaranalabs.leitura_android.reader.domain.model.ReaderThemeMode
import kotlin.math.roundToInt

data class ReaderState(
    val isLoading: Boolean = true,
    val bookTitle: String = "",
    val pages: List<BookPage> = emptyList(),
    val pageSummaries: List<PageSummary> = emptyList(),
    /** 1-based, like the page numbers shown to the user. */
    val currentPage: Int = 1,

    /** Top and bottom bars (and the system bars). Hidden when the reader opens, toggled by tapping the page. */
    val isOverlayVisible: Boolean = false,

    val fontSizeIndex: Int = DEFAULT_FONT_SIZE_INDEX,
    val font: ReaderFont = ReaderFont.SERIF,
    val themeMode: ReaderThemeMode = ReaderThemeMode.SYSTEM,
    val lineSpacing: ReaderLineSpacing = ReaderLineSpacing.NORMAL,
    val margin: ReaderMargin = ReaderMargin.NORMAL,

    val showSettingsSheet: Boolean = false,
    val showIndexSheet: Boolean = false,
) {
    val totalPages: Int
        get() = pages.size

    val fontSize: Int
        get() = READER_FONT_SIZES[fontSizeIndex]

    val canDecreaseFont: Boolean
        get() = fontSizeIndex > 0

    val canIncreaseFont: Boolean
        get() = fontSizeIndex < READER_FONT_SIZES.lastIndex

    val progressPercent: Int
        get() = if (totalPages == 0) 0 else (currentPage * 100f / totalPages).roundToInt()
}
