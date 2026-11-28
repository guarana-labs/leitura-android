package br.guaranalabs.leitura_android.core.data.local

import androidx.room.Entity

/**
 * A word the user marked, per language (like the website's `user_words`). Words without a row
 * are new, so untouched words are never stored.
 */
@Entity(tableName = "words", primaryKeys = ["language", "word"])
data class WordEntity(
    /** [br.guaranalabs.leitura_android.core.domain.model.BookLanguage.code]. */
    val language: String,
    /** Normalized by the language's profile (for English: lowercase, straight apostrophes). */
    val word: String,
    /** "new", "familiar", "learned" or "ignored". */
    val status: String,
    val meaning: String?,
    val createdAt: Long,
    val updatedAt: Long,
)
