package br.guaranalabs.leitura_android.import_book.domain

import br.guaranalabs.leitura_android.core.domain.util.countWords

const val MIN_WORDS_PER_PAGE = 50
const val MAX_WORDS_PER_PAGE = 5000
const val DEFAULT_WORDS_PER_PAGE = 400

/**
 * Splits paragraphs into pages of about [wordsPerPage] words. A paragraph is never cut:
 * it goes to the next page when it doesn't fit, and a paragraph longer than a page gets
 * a page of its own.
 */
fun paginate(paragraphs: List<String>, wordsPerPage: Int): List<List<String>> {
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
