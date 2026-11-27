package br.guaranalabs.leitura_android.library.presentation.library

import br.guaranalabs.leitura_android.core.domain.model.Book
import br.guaranalabs.leitura_android.library.domain.LibraryViewMode
import java.text.Normalizer

data class LibraryState(
    val books: List<Book> = emptyList(),
    val isLoading: Boolean = true,
    val viewMode: LibraryViewMode = LibraryViewMode.GRID,
    val searchQuery: String = "",
    /** Book whose actions sheet is open (after a long press or the ⋮ button). */
    val selectedBook: Book? = null,
    val bookToDelete: Book? = null,
) {
    val isSearching: Boolean
        get() = searchQuery.isNotBlank()

    /** Books matching the search by title or author, ignoring case and accents. All books when not searching. */
    val visibleBooks: List<Book>
        get() {
            if (!isSearching) return books
            val query = searchQuery.trim().normalizedForSearch()
            return books.filter { book ->
                book.title.normalizedForSearch().contains(query) ||
                    book.author.orEmpty().normalizedForSearch().contains(query)
            }
        }

    /** The book read most recently, if it isn't finished yet. */
    val continueReading: Book?
        get() = books
            .filter { it.lastReadAt != null && it.currentPage != it.totalPages }
            .maxByOrNull { it.lastReadAt!! }
}

private val diacritics = "\\p{Mn}+".toRegex()

private fun String.normalizedForSearch(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD).replace(diacritics, "").lowercase()
