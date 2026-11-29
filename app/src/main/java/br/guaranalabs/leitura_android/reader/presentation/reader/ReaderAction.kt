package br.guaranalabs.leitura_android.reader.presentation.reader

import br.guaranalabs.leitura_android.highlights.domain.model.Highlight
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

    /**
     * A long press started a selection, or a drag or a handle moved it (character range in that
     * paragraph, already snapped to whole words).
     */
    data class OnSelectionChanged(val pageNumber: Int, val paragraphIndex: Int, val range: IntRange) : ReaderAction
    /** "Destacar" in the menu: shows the selection as a quote card to confirm. */
    data object OnHighlightSelectionClicked : ReaderAction
    /** "Cancelar" (or closing the card): back to the selection, to adjust it. */
    data object OnDismissHighlightPreview : ReaderAction
    /** "Salvar" on the card: saves the selection as a highlight. */
    data object OnSaveSelection : ReaderAction
    /** Drops the selection (after "Copiar", or a tap elsewhere). */
    data object OnClearSelection : ReaderAction

    /** A long press on a saved highlight, without dragging: opens its sheet. */
    data class OnHighlightPressed(val highlight: Highlight) : ReaderAction
    /** Removes the open highlight and closes its sheet. */
    data object OnDeleteHighlight : ReaderAction
    data object OnDismissHighlight : ReaderAction
}
