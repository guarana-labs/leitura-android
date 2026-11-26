package br.guaranalabs.leitura_android.import_book.presentation.import_book

sealed interface ImportBookEvent {
    data object NavigateBack : ImportBookEvent
    data class Navigate2BookDetail(val bookId: String) : ImportBookEvent
}
