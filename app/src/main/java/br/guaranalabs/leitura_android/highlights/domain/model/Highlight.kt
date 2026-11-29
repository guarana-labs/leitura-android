package br.guaranalabs.leitura_android.highlights.domain.model

/** Where a passage sits in a book: a paragraph of a page, and its character range in it. */
data class PassageLocation(
    val pageNumber: Int,
    val paragraphIndex: Int,
    /** Character offsets in the paragraph: [start, end). */
    val start: Int,
    val end: Int,
)

/** A passage the user highlighted while reading. */
data class Highlight(
    val id: Long,
    val location: PassageLocation,
    val text: String,
    val createdAt: Long,
)
