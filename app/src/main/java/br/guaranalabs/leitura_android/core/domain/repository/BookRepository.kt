package br.guaranalabs.leitura_android.core.domain.repository

import br.guaranalabs.leitura_android.core.domain.model.Book
import br.guaranalabs.leitura_android.core.domain.model.BookLanguage
import br.guaranalabs.leitura_android.core.domain.model.BookPage
import br.guaranalabs.leitura_android.core.domain.model.PageSummary
import kotlinx.coroutines.flow.Flow

interface BookRepository {
    fun getBooks(): Flow<List<Book>>

    fun getBook(bookId: String): Flow<Book?>

    suspend fun getPageSummaries(bookId: String): List<PageSummary>

    suspend fun getPages(bookId: String): List<BookPage>

    suspend fun saveProgress(bookId: String, pageNumber: Int)

    suspend fun updateBook(
        bookId: String,
        title: String,
        author: String?,
        description: String?,
        language: BookLanguage,
    )

    suspend fun deleteBook(bookId: String)

    /** Saves an imported book and returns its id. */
    suspend fun addBook(
        title: String,
        author: String?,
        description: String?,
        language: BookLanguage,
        pages: List<List<String>>,
    ): String
}
