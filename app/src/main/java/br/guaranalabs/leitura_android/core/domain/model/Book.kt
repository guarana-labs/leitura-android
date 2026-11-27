package br.guaranalabs.leitura_android.core.domain.model

import kotlin.math.roundToInt

data class Book(
    val id: String,
    val title: String,
    val author: String?,
    val description: String?,
    val language: BookLanguage,
    /** Absolute path of the cover image; null shows a generated cover. */
    val coverPath: String?,
    val totalPages: Int,
    val totalWords: Int,
    /** Last page read, or null when the book was never opened. */
    val currentPage: Int?,
    val lastReadAt: Long?,
    val createdAt: Long,
) {
    val isStarted: Boolean
        get() = currentPage != null

    val progressPercent: Int
        get() = if (currentPage == null || totalPages == 0) 0 else (currentPage * 100f / totalPages).roundToInt()
}
