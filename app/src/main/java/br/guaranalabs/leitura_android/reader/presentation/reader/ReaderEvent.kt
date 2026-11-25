package br.guaranalabs.leitura_android.reader.presentation.reader

sealed interface ReaderEvent {
    data object NavigateBack : ReaderEvent
}
