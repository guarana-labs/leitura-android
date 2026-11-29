package br.guaranalabs.leitura_android.reader.presentation.reader

import br.guaranalabs.leitura_android.core.domain.model.BookPage
import br.guaranalabs.leitura_android.core.domain.model.PageSummary
import br.guaranalabs.leitura_android.dictionary.domain.DictionaryLookup
import br.guaranalabs.leitura_android.highlights.domain.model.Highlight
import br.guaranalabs.leitura_android.highlights.domain.model.PassageLocation
import br.guaranalabs.leitura_android.reader.domain.model.DEFAULT_FONT_SIZE_INDEX
import br.guaranalabs.leitura_android.reader.domain.model.READER_FONT_SIZES
import br.guaranalabs.leitura_android.reader.domain.model.ReaderFont
import br.guaranalabs.leitura_android.reader.domain.model.ReaderLineSpacing
import br.guaranalabs.leitura_android.reader.domain.model.ReaderMargin
import br.guaranalabs.leitura_android.reader.domain.model.ReaderThemeMode
import br.guaranalabs.leitura_android.vocabulary.domain.language.LanguageProfile
import br.guaranalabs.leitura_android.vocabulary.domain.model.SavedWord
import br.guaranalabs.leitura_android.vocabulary.domain.model.WordStatus
import kotlin.math.roundToInt

data class ReaderState(
    val isLoading: Boolean = true,
    val bookTitle: String = "",
    /** Signs quotes of the book's highlights. */
    val bookAuthor: String? = null,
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

    /** Word rules for the book's language; null when its words can't be studied yet (plain text). */
    val wordProfile: LanguageProfile? = null,
    /** The user's marked words in the book's language, by key. Words not here are new. */
    val words: Map<String, SavedWord> = emptyMap(),
    /** The word whose sheet is open. */
    val selectedWord: SelectedWord? = null,
    /** What the dictionary has for [selectedWord]; null while looking it up. */
    val dictionaryLookup: DictionaryLookup? = null,

    /** The book's highlighted passages, in reading order. */
    val highlights: List<Highlight> = emptyList(),
    /** The passage being selected (green handles and the Copiar | Destacar menu), not saved yet. */
    val selection: PassageSelection? = null,
    /** "Destacar" was tapped: the selection shows as a quote card to confirm before saving. */
    val showHighlightPreview: Boolean = false,
    /** The saved highlight whose sheet is open. */
    val openHighlight: Highlight? = null,
) {
    /** Highlights by page number, so each page only gets its own. */
    val highlightsByPage: Map<Int, List<Highlight>>
        get() = highlights.groupBy { it.location.pageNumber }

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

    /** The saved status and meaning of the open word (a word never saved is new, without meaning). */
    val selectedSavedWord: SavedWord
        get() = selectedWord?.let { words[it.key] } ?: SavedWord(WordStatus.NEW, meaning = null)
}

/** A selected passage: where it is and its text. */
data class PassageSelection(
    val location: PassageLocation,
    val text: String,
)

/** A tapped word: as written on the page, and the key it's saved under. */
data class SelectedWord(
    val text: String,
    val key: String,
)
