package br.guaranalabs.leitura_android.core.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {

    @Query("SELECT * FROM books ORDER BY createdAt DESC")
    fun observeBooks(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE id = :bookId")
    fun observeBook(bookId: String): Flow<BookEntity?>

    @Query("SELECT * FROM books WHERE id = :bookId")
    suspend fun getBook(bookId: String): BookEntity?

    @Query("SELECT pageNumber, wordCount FROM pages WHERE bookId = :bookId ORDER BY pageNumber")
    suspend fun getPageSummaries(bookId: String): List<PageSummaryRow>

    @Query("SELECT * FROM pages WHERE bookId = :bookId ORDER BY pageNumber")
    suspend fun getPages(bookId: String): List<PageEntity>

    @Query("SELECT * FROM page_images WHERE bookId = :bookId ORDER BY pageNumber, position")
    suspend fun getPageImages(bookId: String): List<PageImageEntity>

    @Insert
    suspend fun insertBook(book: BookEntity)

    @Insert
    suspend fun insertPages(pages: List<PageEntity>)

    @Insert
    suspend fun insertPageImages(images: List<PageImageEntity>)

    /** The book, its pages and their images are saved together, or not at all. */
    @Transaction
    suspend fun insertBookWithPages(book: BookEntity, pages: List<PageEntity>, images: List<PageImageEntity>) {
        insertBook(book)
        insertPages(pages)
        insertPageImages(images)
    }

    @Query("UPDATE books SET currentPage = :pageNumber, lastReadAt = :readAt WHERE id = :bookId")
    suspend fun updateProgress(bookId: String, pageNumber: Int, readAt: Long)

    @Query(
        """
        UPDATE books
        SET title = :title, author = :author, description = :description, language = :language, updatedAt = :updatedAt
        WHERE id = :bookId
        """,
    )
    suspend fun updateDetails(
        bookId: String,
        title: String,
        author: String?,
        description: String?,
        language: String,
        updatedAt: Long,
    )

    /** Its pages and their images go too (foreign keys with cascade). */
    @Query("DELETE FROM books WHERE id = :bookId")
    suspend fun deleteBook(bookId: String)
}
