package br.guaranalabs.leitura_android.highlights.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class PassageRangeTest {

    private val text = "“Well,” said Alice, “I never saw anything like it.” She smiled."
    private val words = plainWords(text)

    private fun passage(anchor: Int, focus: Int): String = text.substring(passageRange(text, words, anchor, focus))

    @Test
    fun `plain words split on spaces`() {
        assertEquals(listOf("“Well,”", "said", "Alice,"), words.take(3).map { text.substring(it) })
    }

    @Test
    fun `one word keeps its punctuation`() {
        assertEquals("Alice,", passage(2, 2))
    }

    @Test
    fun `dragging backwards gives the same passage`() {
        assertEquals(passage(3, 8), passage(8, 3))
    }

    @Test
    fun `a sentence keeps its opening quote and full stop`() {
        assertEquals("“I never saw anything like it.”", passage(3, 8))
    }

    @Test
    fun `snaps to word boundaries from tokens without punctuation`() {
        // Word tokens as a language profile gives them: letters only.
        val tokens = listOf(1 until 5, 13 until 18)
        assertEquals("“Well,” said Alice,", text.substring(passageRange(text, tokens, 0, 1)))
    }
}
