package br.guaranalabs.leitura_android.library.presentation.book_detail

sealed interface BookDetailEvent {
    data object NavigateBack : BookDetailEvent
    data class Navigate2Reader(val bookId: String, val pageNumber: Int) : BookDetailEvent
    data class Navigate2EditBook(val bookId: String) : BookDetailEvent
}
