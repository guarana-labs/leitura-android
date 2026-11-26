package br.guaranalabs.leitura_android.import_book.domain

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
 * - a paragraph (or sentence) longer than a page gets a page of its own.
 */
fun paginate(sections: List<List<String>>, wordsPerPage: Int): List<List<String>> {
    return sections.flatMap { paragraphs ->
        paginateSection(paragraphs.flatMap { splitLongParagraph(it, wordsPerPage) }, wordsPerPage)
    }
}

private fun paginateSection(paragraphs: List<String>, wordsPerPage: Int): List<List<String>> {
    val pages = mutableListOf<List<String>>()
    var current = mutableListOf<String>()
    var currentWords = 0

    for (paragraph in paragraphs) {
        val words = countWords(paragraph)
        if (words == 0) continue

        if (current.isNotEmpty() && currentWords + words > wordsPerPage) {
            pages += current
            current = mutableListOf()
            currentWords = 0
        }
        current += paragraph
        currentWords += words
    }
    if (current.isNotEmpty()) pages += current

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
