package br.guaranalabs.leitura_android.core.domain.model

/** An image on a page. Shown right before paragraph number [before] (or at the end of the page). */
data class PageImage(
    /** Absolute path of the image file. */
    val path: String,
    /** Text describing the image, when the book has a useful one. */
    val alt: String?,
    /** Size in pixels, used to reserve the space before the image loads. */
    val width: Int?,
    val height: Int?,
    val before: Int,
)

/** The content of one page: its paragraphs and the images between them. */
data class BookPage(
    val pageNumber: Int,
    val paragraphs: List<String>,
    val images: List<PageImage> = emptyList(),
)

/** One piece of a page, in reading order. */
sealed interface PageBlock {
    data class Paragraph(val text: String) : PageBlock
    data class Image(val image: PageImage) : PageBlock
}

/** Paragraphs and images in reading order (each image goes before paragraph [PageImage.before]). */
fun BookPage.blocks(): List<PageBlock> {
    val imagesByPosition = images.groupBy { it.before.coerceAtMost(paragraphs.size) }
    return buildList {
        for (index in 0..paragraphs.size) {
            imagesByPosition[index]?.forEach { add(PageBlock.Image(it)) }
            paragraphs.getOrNull(index)?.let { add(PageBlock.Paragraph(it)) }
        }
    }
}

/** What the index needs to know about a page, without loading its text. */
data class PageSummary(
    val pageNumber: Int,
    val wordCount: Int,
)
