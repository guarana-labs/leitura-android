package br.guaranalabs.leitura_android.library.presentation.book_detail

sealed interface BookDetailAction {
    data object OnBackClicked : BookDetailAction
    data object OnReadClicked : BookDetailAction
    data class OnPageClicked(val pageNumber: Int) : BookDetailAction
    data object OnEditClicked : BookDetailAction
    data class OnTabSelected(val tab: BookDetailTab) : BookDetailAction

    data object OnDeleteClicked : BookDetailAction
    data object OnConfirmDelete : BookDetailAction
    data object OnDismissDelete : BookDetailAction
}
