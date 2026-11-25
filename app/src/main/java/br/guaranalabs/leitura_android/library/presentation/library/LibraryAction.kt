package br.guaranalabs.leitura_android.library.presentation.library

sealed interface LibraryAction {
    data object OnImportBookClicked : LibraryAction
}
