package br.guaranalabs.leitura_android.library.presentation.book_detail

import br.guaranalabs.leitura_android.core.domain.model.Book
import br.guaranalabs.leitura_android.core.domain.model.PageSummary
import br.guaranalabs.leitura_android.highlights.domain.model.Highlight

enum class BookDetailTab { ABOUT, INDEX, HIGHLIGHTS }

data class BookDetailState(
    val book: Book? = null,
    val pages: List<PageSummary> = emptyList(),
    /** The book's highlighted passages, in reading order. */
    val highlights: List<Highlight> = emptyList(),
    val isLoading: Boolean = true,
    val selectedTab: BookDetailTab = BookDetailTab.ABOUT,
    val showDeleteDialog: Boolean = false,
)
