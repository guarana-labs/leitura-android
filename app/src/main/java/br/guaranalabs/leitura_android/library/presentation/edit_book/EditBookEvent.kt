package br.guaranalabs.leitura_android.library.presentation.edit_book

sealed interface EditBookEvent {
    data object NavigateBack : EditBookEvent
}
