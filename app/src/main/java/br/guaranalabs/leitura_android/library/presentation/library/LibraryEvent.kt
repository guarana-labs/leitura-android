package br.guaranalabs.leitura_android.library.presentation.library

sealed interface LibraryEvent {
    data object Navigate2ImportBook : LibraryEvent
}
