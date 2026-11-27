package br.guaranalabs.leitura_android.import_book.domain

import br.guaranalabs.leitura_android.core.domain.model.PageBlock
import br.guaranalabs.leitura_android.core.domain.model.blocks
import br.guaranalabs.leitura_android.core.domain.util.countWords
import org.junit.Assert.assertEquals
import org.junit.Test

class PaginateTest {

    private fun words(count: Int) = List(count) { "w" }.joinToString(" ")
    private fun text(count: Int) = SourceBlock.Text(words(count))
    private fun image(name: String, width: Int? = null, height: Int? = null) =
        SourceBlock.Image(path = name, alt = null, width = width, height = height)

    private fun paragraphsOf(sections: List<List<String>>, wordsPerPage: Int) =
        paginate(sections, wordsPerPage).map { it.paragraphs }

    @Test
    fun `fills pages up to the limit`() {
        val pages = paragraphsOf(listOf(listOf(words(3), words(3), words(3))), wordsPerPage = 6)
        assertEquals(listOf(2, 1), pages.map { it.size })
    }

    @Test
    fun `numbers pages from 1`() {
        val pages = paginate(listOf(listOf(words(3), words(3)), listOf(words(1))), wordsPerPage = 3)
        assertEquals(listOf(1, 2, 3), pages.map { it.pageNumber })
    }

    @Test
    fun `never cuts a paragraph without sentence ends`() {
        val pages = paragraphsOf(listOf(listOf(words(2), words(10), words(2))), wordsPerPage = 5)
        assertEquals(listOf(listOf(words(2)), listOf(words(10)), listOf(words(2))), pages)
    }

    @Test
    fun `every section starts a new page`() {
        val pages = paragraphsOf(listOf(listOf(words(1)), listOf(words(1))), wordsPerPage = 100)
        assertEquals(listOf(listOf(words(1)), listOf(words(1))), pages)
    }

    @Test
    fun `cuts very long paragraphs between sentences`() {
        val sentence = "${words(3)}. "
        val paragraph = sentence.repeat(6).trim() // 18 words, more than 1.5 pages of 10
        val pages = paragraphsOf(listOf(listOf(paragraph)), wordsPerPage = 10)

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
        val pages = paragraphsOf(listOf(listOf("", "   ", words(1))), wordsPerPage = 5)
        assertEquals(listOf(listOf(words(1))), pages)
    }

    @Test
    fun `no paragraphs means no pages`() {
        assertEquals(emptyList<Any>(), paginate(emptyList<List<String>>(), wordsPerPage = 5))
        assertEquals(emptyList<Any>(), paginate(listOf(emptyList<String>()), wordsPerPage = 5))
    }

    @Test
    fun `images don't count as words`() {
        val pages = paginate(listOf(listOf(text(3), image("a"), image("b"), text(3))), wordsPerPage = 6)
        assertEquals(1, pages.size)
        assertEquals(2, pages.single().images.size)
    }

    @Test
    fun `places images before the paragraph that follows them`() {
        val pages = paginate(listOf(listOf(text(2), image("a"), text(2))), wordsPerPage = 1000)
        val blocks = pages.single().blocks()

        assertEquals(
            listOf(PageBlock.Paragraph(words(2)), "a", PageBlock.Paragraph(words(2))),
            blocks.map { if (it is PageBlock.Image) it.image.path else it },
        )
        assertEquals(1, pages.single().images.single().before)
    }

    @Test
    fun `an image moves to the next page with the paragraph after it`() {
        val pages = paginate(listOf(listOf(text(300), image("a"), text(200))), wordsPerPage = 400)
        assertEquals(listOf(listOf(words(300)), listOf(words(200))), pages.map { it.paragraphs })
        // The figure stays with its caption, at the top of the new page.
        assertEquals(listOf(0, 1), pages.map { it.images.size })
        assertEquals(0, pages[1].images.single().before)
    }

    @Test
    fun `a section with only images still makes pages`() {
        val pages = paginate(listOf(listOf(image("a")), listOf(text(1))), wordsPerPage = 400)
        assertEquals(2, pages.size)
        assertEquals("a", pages.first().images.single().path)
    }
}
