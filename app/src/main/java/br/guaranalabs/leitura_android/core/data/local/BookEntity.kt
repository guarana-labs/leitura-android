package br.guaranalabs.leitura_android.core.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String?,
    val description: String?,
    /** [br.guaranalabs.leitura_android.core.domain.model.BookLanguage.code]. */
    val language: String,
    /** Relative to the app's files folder ("covers/<id>.webp"), so it survives a backup restore. */
    val coverPath: String?,
    val wordsPerPage: Int,
    val totalWords: Int,
    val totalPages: Int,
    /** Last page read; null until the book is opened. */
    val currentPage: Int?,
    val lastReadAt: Long?,
    val createdAt: Long,
    val updatedAt: Long,
)
