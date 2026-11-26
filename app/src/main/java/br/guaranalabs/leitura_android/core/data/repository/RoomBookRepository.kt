package br.guaranalabs.leitura_android.core.data.repository

import android.util.Log
import br.guaranalabs.leitura_android.core.data.local.BookDao
import br.guaranalabs.leitura_android.core.data.local.BookEntity
import br.guaranalabs.leitura_android.core.data.local.CoverStorage
import br.guaranalabs.leitura_android.core.data.local.PageEntity
import br.guaranalabs.leitura_android.core.domain.model.Book
import br.guaranalabs.leitura_android.core.domain.model.BookLanguage
import br.guaranalabs.leitura_android.core.domain.model.BookPage
import br.guaranalabs.leitura_android.core.domain.model.NewBook
import br.guaranalabs.leitura_android.core.domain.model.PageSummary
import br.guaranalabs.leitura_android.core.domain.repository.BookRepository
import br.guaranalabs.leitura_android.core.domain.util.countWords
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

private const val TAG = "RoomBookRepository"

/** The library, stored on this device with Room. Covers are files next to the database. */
class RoomBookRepository(
    private val bookDao: BookDao,
    private val coverStorage: CoverStorage,
) : BookRepository {

    override fun getBooks(): Flow<List<Book>> {
        return bookDao.observeBooks().map { books -> books.map { it.toBook() } }
    }

    override fun getBook(bookId: String): Flow<Book?> {
        return bookDao.observeBook(bookId).map { it?.toBook() }
    }

    override suspend fun getPageSummaries(bookId: String): List<PageSummary> {
        return bookDao.getPageSummaries(bookId).map { PageSummary(it.pageNumber, it.wordCount) }
    }

    override suspend fun getPages(bookId: String): List<BookPage> {
        return bookDao.getPages(bookId).map { BookPage(it.pageNumber, it.paragraphs) }
    }

    override suspend fun saveProgress(bookId: String, pageNumber: Int) {
        Log.d(TAG, "saveProgress | Book \"$bookId\" at page $pageNumber")
        bookDao.updateProgress(bookId, pageNumber, readAt = System.currentTimeMillis())
    }

    override suspend fun updateBook(
        bookId: String,
        title: String,
        author: String?,
        description: String?,
        language: BookLanguage,
    ) {
        Log.d(TAG, "updateBook | Book \"$bookId\"")
        bookDao.updateDetails(bookId, title, author, description, language.code, updatedAt = System.currentTimeMillis())
    }

    override suspend fun deleteBook(bookId: String) {
        Log.d(TAG, "deleteBook | Book \"$bookId\"")
        val coverPath = bookDao.getCoverPath(bookId)
        bookDao.deleteBook(bookId)
        if (coverPath != null) withContext(Dispatchers.IO) { coverStorage.delete(coverPath) }
    }

    override suspend fun addBook(book: NewBook): String {
        val id = UUID.randomUUID().toString()
        Log.d(TAG, "addBook | \"${book.title}\" with ${book.pages.size} pages as \"$id\"")

        val pages = book.pages.mapIndexed { index, paragraphs ->
            PageEntity(
                bookId = id,
                pageNumber = index + 1,
                paragraphs = paragraphs,
                wordCount = paragraphs.sumOf(::countWords),
            )
        }
        val coverPath = book.coverPath?.let { withContext(Dispatchers.IO) { coverStorage.save(id, it) } }
        val now = System.currentTimeMillis()

        bookDao.insertBookWithPages(
            book = BookEntity(
                id = id,
                title = book.title,
                author = book.author,
                description = book.description,
                language = book.language.code,
                coverPath = coverPath,
                wordsPerPage = book.wordsPerPage,
                totalWords = pages.sumOf { it.wordCount },
                totalPages = pages.size,
                currentPage = null,
                lastReadAt = null,
                createdAt = now,
                updatedAt = now,
            ),
            pages = pages,
        )
        return id
    }

    private fun BookEntity.toBook() = Book(
        id = id,
        title = title,
        author = author,
        description = description,
        language = BookLanguage.fromCode(language),
        coverPath = coverPath?.let(coverStorage::absolutePath),
        totalPages = totalPages,
        totalWords = totalWords,
        currentPage = currentPage,
        lastReadAt = lastReadAt,
        createdAt = createdAt,
    )
}
