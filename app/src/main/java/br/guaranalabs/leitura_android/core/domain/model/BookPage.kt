package br.guaranalabs.leitura_android.core.domain.model

/** The text of one page. Pages never cut a paragraph. */
data class BookPage(
    val pageNumber: Int,
    val paragraphs: List<String>,
)

/** What the index needs to know about a page, without loading its text. */
data class PageSummary(
    val pageNumber: Int,
    val wordCount: Int,
)
