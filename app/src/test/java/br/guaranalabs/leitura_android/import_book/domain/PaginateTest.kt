package br.guaranalabs.leitura_android.import_book.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class PaginateTest {

    private fun words(count: Int) = List(count) { "w" }.joinToString(" ")

    @Test
    fun `fills pages up to the limit`() {
        val pages = paginate(listOf(words(3), words(3), words(3)), wordsPerPage = 6)
        assertEquals(listOf(2, 1), pages.map { it.size })
    }

    @Test
    fun `never cuts a paragraph longer than a page`() {
        val pages = paginate(listOf(words(2), words(10), words(2)), wordsPerPage = 5)
        assertEquals(listOf(listOf(words(2)), listOf(words(10)), listOf(words(2))), pages)
    }

    @Test
    fun `skips empty paragraphs`() {
        val pages = paginate(listOf("", "   ", words(1)), wordsPerPage = 5)
        assertEquals(listOf(listOf(words(1))), pages)
    }

    @Test
    fun `no paragraphs means no pages`() {
        assertEquals(emptyList<List<String>>(), paginate(emptyList(), wordsPerPage = 5))
    }
}
