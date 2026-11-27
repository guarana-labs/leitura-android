package br.guaranalabs.leitura_android.import_book.domain

/** A piece of a book as read from the file, before it is split into pages. */
sealed interface SourceBlock {
    data class Text(val text: String) : SourceBlock

    /**
     * @param path Inside the archive while parsing; the prepared file once the images are processed.
     * @param width Pixels, when known (it changes the image's weight on a page).
     */
    data class Image(
        val path: String,
        val alt: String?,
        val width: Int? = null,
        val height: Int? = null,
    ) : SourceBlock
}
