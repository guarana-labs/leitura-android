package br.guaranalabs.leitura_android.reader.presentation.reader

import br.guaranalabs.leitura_android.reader.domain.model.ReaderFont
import br.guaranalabs.leitura_android.reader.domain.model.ReaderLineSpacing
import br.guaranalabs.leitura_android.reader.domain.model.ReaderMargin
import br.guaranalabs.leitura_android.reader.domain.model.ReaderThemeMode

sealed interface ReaderAction {
    data object OnPageTapped : ReaderAction
    /** The pager came to rest on a page (after a swipe or a tap on the edges). */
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
}
