package br.guaranalabs.leitura_android.library.presentation.edit_book

import br.guaranalabs.leitura_android.core.domain.model.BookLanguage

data class EditBookState(
    val isLoading: Boolean = true,
    val title: String = "",
    val author: String = "",
    val language: BookLanguage = BookLanguage.DEFAULT,
    val description: String = "",
    val showErrors: Boolean = false,
    val isSaving: Boolean = false,
)
