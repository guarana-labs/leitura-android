package br.guaranalabs.leitura_android.core.data.repository

import android.util.Log
import br.guaranalabs.leitura_android.core.data.local.BookDao
import br.guaranalabs.leitura_android.core.data.local.BookEntity
import br.guaranalabs.leitura_android.core.data.local.BookFileStorage
import br.guaranalabs.leitura_android.core.data.local.PageEntity
import br.guaranalabs.leitura_android.core.data.local.PageImageEntity
import br.guaranalabs.leitura_android.core.domain.model.Book
import br.guaranalabs.leitura_android.core.domain.model.BookLanguage
import br.guaranalabs.leitura_android.core.domain.model.BookPage
import br.guaranalabs.leitura_android.core.domain.model.NewBook
import br.guaranalabs.leitura_android.core.domain.model.PageImage
import br.guaranalabs.leitura_android.core.domain.model.PageSummary
import br.guaranalabs.leitura_android.core.domain.repository.BookRepository
import br.guaranalabs.leitura_android.core.domain.util.countWords
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

private const val TAG = "RoomBookRepository"

/** The library, stored on this device with Room. Covers and images are files next to the database. */
class RoomBookRepository(
    private val bookDao: BookDao,
    private val fileStorage: BookFileStorage,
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
        val images = bookDao.getPageImages(bookId).groupBy { it.pageNumber }
        return bookDao.getPages(bookId).map { page ->
            BookPage(
                pageNumber = page.pageNumber,
                paragraphs = page.paragraphs,
                images = images[page.pageNumber].orEmpty().map { image ->
                    PageImage(
                        path = fileStorage.absolutePath(image.path),
                        alt = image.alt,
                        width = image.width,
                        height = image.height,
                        before = image.before,
                    )
                },
            )
        }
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
        val coverPath = bookDao.getBook(bookId)?.coverPath
        bookDao.deleteBook(bookId)
        withContext(Dispatchers.IO) { fileStorage.deleteBook(bookId, coverPath) }
    }

    override suspend fun addBook(book: NewBook): String {
        val id = UUID.randomUUID().toString()
        Log.d(TAG, "addBook | \"${book.title}\" with ${book.pages.size} pages as \"$id\"")

        val (coverPath, imagePaths) = withContext(Dispatchers.IO) {
            val cover = book.coverPath?.let { fileStorage.saveCover(id, it) }
            // Each picture is stored once, even when several pages show it.
            val images = book.pages.flatMap { it.images }.map { it.path }.distinct()
                .withIndex()
                .mapNotNull { (index, source) -> fileStorage.saveImage(id, index + 1, source)?.let { source to it } }
                .toMap()
            cover to images
        }

        val pages = book.pages.map { page ->
            PageEntity(
                bookId = id,
                pageNumber = page.pageNumber,
                paragraphs = page.paragraphs,
                wordCount = page.paragraphs.sumOf(::countWords),
            )
        }
        val images = book.pages.flatMap { page ->
            page.images
                .mapNotNull { image -> imagePaths[image.path]?.let { image to it } }
                .mapIndexed { position, (image, path) ->
                    PageImageEntity(
                        bookId = id,
                        pageNumber = page.pageNumber,
                        position = position,
                        path = path,
                        alt = image.alt,
                        width = image.width,
                        height = image.height,
                        before = image.before,
                    )
                }
        }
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
            images = images,
        )
        return id
    }

    private fun BookEntity.toBook() = Book(
        id = id,
        title = title,
        author = author,
        description = description,
        language = BookLanguage.fromCode(language),
        coverPath = coverPath?.let(fileStorage::absolutePath),
        totalPages = totalPages,
        totalWords = totalWords,
        currentPage = currentPage,
        lastReadAt = lastReadAt,
        createdAt = createdAt,
    )
}
