package br.guaranalabs.leitura_android.library.presentation.library

sealed interface LibraryEvent {
    data class Navigate2BookDetail(val bookId: String) : LibraryEvent
    data class Navigate2Reader(val bookId: String, val pageNumber: Int) : LibraryEvent
    data class Navigate2EditBook(val bookId: String) : LibraryEvent
    data object Navigate2ImportBook : LibraryEvent
    data class ShowBookDeleted(val title: String) : LibraryEvent
}
