package br.guaranalabs.leitura_android.reader.presentation.reader

import br.guaranalabs.leitura_android.reader.domain.model.ReaderFont
import br.guaranalabs.leitura_android.reader.domain.model.ReaderLineSpacing
import br.guaranalabs.leitura_android.reader.domain.model.ReaderMargin
import br.guaranalabs.leitura_android.reader.domain.model.ReaderThemeMode
import br.guaranalabs.leitura_android.vocabulary.domain.model.WordStatus

sealed interface ReaderAction {
    /** A tap outside the words: shows or hides the bars. */
    data object OnPageTapped : ReaderAction
    /** The pager came to rest on a page (after a swipe). */
    data class OnPageSettled(val pageNumber: Int) : ReaderAction
    /** Jump from the slider or the index. */
    data class OnJumpToPage(val pageNumber: Int) : ReaderAction

    data object OnBackClicked : ReaderAction

    data object OnSettingsClicked : ReaderAction
    data object OnDismissSettings : ReaderAction
    data object OnFontSizeDecreased : ReaderAction
    data object OnFontSizeIncreased : ReaderAction
    data class OnFontSelected(val font: ReaderFont) : ReaderAction
    data class OnThemeSelected(val mode: ReaderThemeMode) : ReaderAction
    data class OnLineSpacingSelected(val lineSpacing: ReaderLineSpacing) : ReaderAction
    data class OnMarginSelected(val margin: ReaderMargin) : ReaderAction

    data object OnIndexClicked : ReaderAction
    data object OnDismissIndex : ReaderAction

    /** A word was tapped, as written on the page ("Don't,"→ the token "Don't"). */
    data class OnWordClicked(val text: String) : ReaderAction
    /** Saved right away; the sheet stays open. */
    data class OnWordStatusSelected(val status: WordStatus) : ReaderAction
    /** Saves the meaning (empty clears it) and closes the sheet. */
    data class OnWordMeaningSaved(val meaning: String) : ReaderAction
    data object OnDismissWord : ReaderAction
}
