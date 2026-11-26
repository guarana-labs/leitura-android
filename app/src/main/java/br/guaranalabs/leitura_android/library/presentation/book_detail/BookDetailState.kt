package br.guaranalabs.leitura_android.library.presentation.book_detail

import br.guaranalabs.leitura_android.core.domain.model.Book
import br.guaranalabs.leitura_android.core.domain.model.PageSummary

enum class BookDetailTab { ABOUT, INDEX }

data class BookDetailState(
    val book: Book? = null,
    val pages: List<PageSummary> = emptyList(),
    val isLoading: Boolean = true,
    val selectedTab: BookDetailTab = BookDetailTab.ABOUT,
    val showDeleteDialog: Boolean = false,
)
