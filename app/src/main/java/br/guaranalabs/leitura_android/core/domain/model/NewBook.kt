package br.guaranalabs.leitura_android.core.domain.model

/** A book being imported, as reviewed by the user. */
data class NewBook(
    val title: String,
    val author: String?,
    val description: String?,
    val language: BookLanguage,
    val wordsPerPage: Int,
    /** The pages in order. Image paths point to prepared files in the cache. */
    val pages: List<BookPage>,
    /** Temporary file with the prepared cover; copied into the app's storage when saved. */
    val coverPath: String?,
)
