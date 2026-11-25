package br.guaranalabs.leitura_android.library.presentation.edit_book

import br.guaranalabs.leitura_android.core.domain.model.BookLanguage

sealed interface EditBookAction {
    data class OnTitleChanged(val title: String) : EditBookAction
    data class OnAuthorChanged(val author: String) : EditBookAction
    data class OnLanguageChanged(val language: BookLanguage) : EditBookAction
    data class OnDescriptionChanged(val description: String) : EditBookAction
    data object OnSaveClicked : EditBookAction
    data object OnBackClicked : EditBookAction
}
