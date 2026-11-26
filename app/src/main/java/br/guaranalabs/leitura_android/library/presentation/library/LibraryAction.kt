package br.guaranalabs.leitura_android.library.presentation.library

import br.guaranalabs.leitura_android.core.domain.model.Book

sealed interface LibraryAction {
    data class OnBookClicked(val book: Book) : LibraryAction
    data class OnBookLongPressed(val book: Book) : LibraryAction
    data object OnDismissBookActions : LibraryAction

    data class OnReadClicked(val book: Book) : LibraryAction
    data class OnEditClicked(val book: Book) : LibraryAction

    data class OnDeleteClicked(val book: Book) : LibraryAction
    data object OnConfirmDelete : LibraryAction
    data object OnDismissDelete : LibraryAction

    data object OnViewModeToggled : LibraryAction
    data class OnSearchQueryChanged(val query: String) : LibraryAction
    data object OnImportClicked : LibraryAction
}
