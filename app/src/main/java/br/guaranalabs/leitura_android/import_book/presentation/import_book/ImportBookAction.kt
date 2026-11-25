package br.guaranalabs.leitura_android.import_book.presentation.import_book

import br.guaranalabs.leitura_android.core.domain.model.BookLanguage

sealed interface ImportBookAction {
    /** Handled by the screen, which opens the system file picker. */
    data object OnChooseFileClicked : ImportBookAction
    data class OnFileSelected(val uri: String, val fileName: String) : ImportBookAction

    data class OnTitleChanged(val title: String) : ImportBookAction
    data class OnAuthorChanged(val author: String) : ImportBookAction
    data class OnLanguageChanged(val language: BookLanguage) : ImportBookAction
    data class OnDescriptionChanged(val description: String) : ImportBookAction
    data object OnWordsPerPageDecreased : ImportBookAction
    data object OnWordsPerPageIncreased : ImportBookAction

    data object OnSaveClicked : ImportBookAction
    data object OnCloseClicked : ImportBookAction
}
