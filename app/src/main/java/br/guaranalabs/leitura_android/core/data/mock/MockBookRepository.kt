package br.guaranalabs.leitura_android.core.data.mock

import android.util.Log
import br.guaranalabs.leitura_android.core.domain.model.Book
import br.guaranalabs.leitura_android.core.domain.model.BookLanguage
import br.guaranalabs.leitura_android.core.domain.model.BookPage
import br.guaranalabs.leitura_android.core.domain.model.PageSummary
import br.guaranalabs.leitura_android.core.domain.repository.BookRepository
import br.guaranalabs.leitura_android.core.domain.util.countWords
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.UUID

private const val TAG = "MockBookRepository"

/**
 * In-memory library, so every screen works end to end before Room is added.
 * Changes are lost when the app is closed.
 */
class MockBookRepository : BookRepository {

    private val books = MutableStateFlow(MockBooks.books)

    // Pages of imported books (the sample books generate theirs).
    private val importedPages = mutableMapOf<String, List<BookPage>>()

    override fun getBooks(): Flow<List<Book>> = books

    override fun getBook(bookId: String): Flow<Book?> {
        return books.map { list -> list.find { it.id == bookId } }
    }

    override suspend fun getPageSummaries(bookId: String): List<PageSummary> {
        return getPages(bookId).map { page ->
            PageSummary(pageNumber = page.pageNumber, wordCount = page.paragraphs.sumOf(::countWords))
        }
    }

    override suspend fun getPages(bookId: String): List<BookPage> {
        importedPages[bookId]?.let { return it }
        val book = books.value.find { it.id == bookId } ?: return emptyList()
        return MockBooks.pagesFor(book)
    }

    override suspend fun saveProgress(bookId: String, pageNumber: Int) {
        Log.d(TAG, "saveProgress | Book \"$bookId\" at page $pageNumber")
        updateWhere(bookId) { it.copy(currentPage = pageNumber, lastReadAt = System.currentTimeMillis()) }
    }

    override suspend fun updateBook(
        bookId: String,
        title: String,
        author: String?,
        description: String?,
        language: BookLanguage,
    ) {
        Log.d(TAG, "updateBook | Book \"$bookId\"")
        updateWhere(bookId) {
            it.copy(title = title, author = author, description = description, language = language)
        }
    }

    override suspend fun deleteBook(bookId: String) {
        Log.d(TAG, "deleteBook | Book \"$bookId\"")
        books.update { list -> list.filterNot { it.id == bookId } }
        importedPages.remove(bookId)
    }

    override suspend fun addBook(
        title: String,
        author: String?,
        description: String?,
        language: BookLanguage,
        pages: List<List<String>>,
    ): String {
        val id = UUID.randomUUID().toString()
        Log.d(TAG, "addBook | \"$title\" with ${pages.size} pages as \"$id\"")

        importedPages[id] = pages.mapIndexed { index, paragraphs -> BookPage(index + 1, paragraphs) }
        val book = Book(
            id = id,
            title = title,
            author = author,
            description = description,
            language = language,
            coverPath = null,
            totalPages = pages.size,
            totalWords = pages.sumOf { page -> page.sumOf(::countWords) },
            currentPage = null,
            lastReadAt = null,
            createdAt = System.currentTimeMillis(),
        )
        books.update { list -> listOf(book) + list }
        return id
    }

    private fun updateWhere(bookId: String, transform: (Book) -> Book) {
        books.update { list -> list.map { if (it.id == bookId) transform(it) else it } }
    }
}
