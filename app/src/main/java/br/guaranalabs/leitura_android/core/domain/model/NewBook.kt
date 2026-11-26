package br.guaranalabs.leitura_android.core.domain.model

/** A book being imported, as reviewed by the user. */
data class NewBook(
    val title: String,
    val author: String?,
    val description: String?,
    val language: BookLanguage,
    val wordsPerPage: Int,
    /** Paragraphs of each page, in order. */
    val pages: List<List<String>>,
    /** Temporary file with the prepared cover; copied into the app's storage when saved. */
    val coverPath: String?,
)
