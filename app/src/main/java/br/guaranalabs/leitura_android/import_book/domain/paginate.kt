package br.guaranalabs.leitura_android.import_book.domain

import br.guaranalabs.leitura_android.core.domain.model.BookPage
import br.guaranalabs.leitura_android.core.domain.model.PageImage
import br.guaranalabs.leitura_android.core.domain.util.countWords

const val MIN_WORDS_PER_PAGE = 50
const val MAX_WORDS_PER_PAGE = 2000
const val DEFAULT_WORDS_PER_PAGE = 400

/** Paragraphs longer than this many pages are cut at sentence ends, so one page isn't endless. */
private const val LONG_PARAGRAPH_PAGES = 1.5

// The end of a sentence: punctuation, closing quotes or brackets, then spaces.
private val SENTENCE_END = Regex("[.!?…]+[\"'»”’)\\]]*\\s+")

/**
 * Splits a book into pages of about [wordsPerPage] words, the same way as the website:
 * - every section (chapter file) starts on a new page;
 * - a paragraph is never cut, unless it is longer than 1.5 pages: then it is cut between sentences;
 * - a paragraph (or sentence) longer than a page gets a page of its own;
 * - images don't count as words: they stay where they are, between the paragraphs around them.
 */
fun paginate(sections: List<List<SourceBlock>>, wordsPerPage: Int): List<BookPage> {
    val pages = sections.flatMap { blocks ->
        val split = blocks.flatMap { block ->
            if (block is SourceBlock.Text) splitLongParagraph(block.text, wordsPerPage).map(SourceBlock::Text) else listOf(block)
        }
        paginateSection(split, wordsPerPage)
    }
    return pages.mapIndexed { index, page -> page.copy(pageNumber = index + 1) }
}

/** Only text, for previews and tests: one list of paragraphs per section. */
@JvmName("paginateParagraphs")
fun paginate(sections: List<List<String>>, wordsPerPage: Int): List<BookPage> {
    return paginate(sections.map { paragraphs -> paragraphs.map(SourceBlock::Text) }, wordsPerPage)
}

private fun paginateSection(blocks: List<SourceBlock>, wordsPerPage: Int): List<BookPage> {
    val pages = mutableListOf<BookPage>()
    var paragraphs = mutableListOf<String>()
    var images = mutableListOf<PageImage>()
    var currentWords = 0

    fun newPage() {
        pages += BookPage(pageNumber = 0, paragraphs = paragraphs, images = images)
        paragraphs = mutableListOf()
        images = mutableListOf()
        currentWords = 0
    }

    for (block in blocks) {
        when (block) {
            is SourceBlock.Text -> {
                val words = countWords(block.text)
                if (words == 0) continue
                if (paragraphs.isNotEmpty() && currentWords + words > wordsPerPage) {
                    // Images right before this paragraph (a figure and its caption) move with it.
                    val leading = images.filter { it.before == paragraphs.size }
                    images.removeAll(leading)
                    newPage()
                    images += leading.map { it.copy(before = 0) }
                }
                paragraphs += block.text
                currentWords += words
            }

            is SourceBlock.Image -> images += PageImage(
                path = block.path,
                alt = block.alt,
                width = block.width,
                height = block.height,
                before = paragraphs.size,
            )
        }
    }
    if (paragraphs.isNotEmpty() || images.isNotEmpty()) newPage()

    return pages
}

/** Cuts a very long paragraph into parts of up to a page each, always between sentences. */
internal fun splitLongParagraph(paragraph: String, wordsPerPage: Int): List<String> {
    if (countWords(paragraph) <= wordsPerPage * LONG_PARAGRAPH_PAGES) return listOf(paragraph)

    val parts = mutableListOf<String>()
    val part = StringBuilder()
    var partWords = 0
    for (sentence in sentences(paragraph)) {
        val words = countWords(sentence)
        if (partWords > 0 && partWords + words > wordsPerPage) {
            parts += part.toString().trim()
            part.clear()
            partWords = 0
        }
        part.append(sentence)
        partWords += words
    }
    if (partWords > 0) parts += part.toString().trim()
    return parts
}

/** The paragraph cut after each sentence end. Joined back together they give the paragraph again. */
private fun sentences(paragraph: String): List<String> {
    val sentences = mutableListOf<String>()
    var start = 0
    for (match in SENTENCE_END.findAll(paragraph)) {
        sentences += paragraph.substring(start, match.range.last + 1)
        start = match.range.last + 1
    }
    if (start < paragraph.length) sentences += paragraph.substring(start)
    return sentences
}
