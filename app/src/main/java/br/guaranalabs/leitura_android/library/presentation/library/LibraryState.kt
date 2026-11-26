package br.guaranalabs.leitura_android.library.presentation.library

import br.guaranalabs.leitura_android.core.domain.model.Book

enum class LibraryViewMode { GRID, LIST }

data class LibraryState(
    val books: List<Book> = emptyList(),
    val isLoading: Boolean = true,
    val viewMode: LibraryViewMode = LibraryViewMode.GRID,
    /** Book whose actions sheet is open (after a long press or the ⋮ button). */
    val selectedBook: Book? = null,
    val bookToDelete: Book? = null,
) {
    /** The book read most recently, if it isn't finished yet. */
    val continueReading: Book?
        get() = books
            .filter { it.lastReadAt != null && it.currentPage != it.totalPages }
            .maxByOrNull { it.lastReadAt!! }
}
