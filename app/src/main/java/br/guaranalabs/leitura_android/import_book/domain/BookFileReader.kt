package br.guaranalabs.leitura_android.import_book.domain

import br.guaranalabs.leitura_android.core.domain.model.BookLanguage
import br.guaranalabs.leitura_android.core.domain.util.Result

/** What could be read from a book file, before the user reviews it. */
data class ExtractedBook(
    val title: String?,
    val author: String?,
    val description: String?,
    val language: BookLanguage,
    /**
     * The content, one list of blocks per section (chapter file). Each section starts a new page.
     * Image paths point to prepared files in the cache.
     */
    val sections: List<List<SourceBlock>>,
    /** Temporary file with the cover, already cropped and resized. Null when the book has no cover. */
    val coverPath: String?,
    /** Comics and picture books: their text may not split well into paragraphs. */
    val isFixedLayout: Boolean,
)

/** Reads a book file chosen by the user. The original file is never kept. */
interface BookFileReader {
    /**
     * @param uri The file picked with the system file picker.
     * @param onProgress Called with 0..1 while the chapters are read.
     */
    suspend fun read(uri: String, onProgress: (Float) -> Unit): Result<ExtractedBook, ImportError>
}

/** "Alice_in_Wonderland.epub" → "Alice in Wonderland", for books without a title. */
fun titleFromFileName(fileName: String): String {
    return fileName
        .replace(Regex("\\.(epub|pdf)$", RegexOption.IGNORE_CASE), "")
        .replace('_', ' ')
        .trim()
}
