package br.guaranalabs.leitura_android.import_book.domain

import br.guaranalabs.leitura_android.core.domain.util.countWords
import org.junit.Assert.assertEquals
import org.junit.Test

class PaginateTest {

    private fun words(count: Int) = List(count) { "w" }.joinToString(" ")

    @Test
    fun `fills pages up to the limit`() {
        val pages = paginate(listOf(listOf(words(3), words(3), words(3))), wordsPerPage = 6)
        assertEquals(listOf(2, 1), pages.map { it.size })
    }

    @Test
    fun `never cuts a paragraph without sentence ends`() {
        val pages = paginate(listOf(listOf(words(2), words(10), words(2))), wordsPerPage = 5)
        assertEquals(listOf(listOf(words(2)), listOf(words(10)), listOf(words(2))), pages)
    }

    @Test
    fun `every section starts a new page`() {
        val pages = paginate(listOf(listOf(words(1)), listOf(words(1))), wordsPerPage = 100)
        assertEquals(listOf(listOf(words(1)), listOf(words(1))), pages)
    }

    @Test
    fun `cuts very long paragraphs between sentences`() {
        val sentence = "${words(3)}. "
        val paragraph = sentence.repeat(6).trim() // 18 words, more than 1.5 pages of 10
        val pages = paginate(listOf(listOf(paragraph)), wordsPerPage = 10)

        assertEquals(listOf(9, 9), pages.map { page -> page.sumOf(::countWords) })
        // Nothing is lost: the parts put together give the paragraph back.
        assertEquals(paragraph, pages.flatten().joinToString(" "))
    }

    @Test
    fun `keeps a paragraph up to 1,5 pages whole`() {
        val paragraph = "${words(7)}. ${words(7)}."
        assertEquals(listOf(paragraph), splitLongParagraph(paragraph, wordsPerPage = 10))
    }

    @Test
    fun `skips empty paragraphs`() {
        val pages = paginate(listOf(listOf("", "   ", words(1))), wordsPerPage = 5)
        assertEquals(listOf(listOf(words(1))), pages)
    }

    @Test
    fun `no paragraphs means no pages`() {
        assertEquals(emptyList<List<String>>(), paginate(emptyList(), wordsPerPage = 5))
        assertEquals(emptyList<List<String>>(), paginate(listOf(emptyList()), wordsPerPage = 5))
    }
}
