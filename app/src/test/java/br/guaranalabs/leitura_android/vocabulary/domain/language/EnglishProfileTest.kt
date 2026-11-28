package br.guaranalabs.leitura_android.vocabulary.domain.language

import org.junit.Assert.assertEquals
import org.junit.Test

class EnglishProfileTest {

    private fun words(text: String) = EnglishProfile.tokenize(text).filter { it.isWord }.map { it.text }

    @Test
    fun `keeps contractions, possessives and hyphenated words whole`() {
        assertEquals(
            listOf("Don't", "go", "down", "Alice’s", "rabbit-hole"),
            words("“Don't go down Alice’s rabbit-hole!”"),
        )
    }

    @Test
    fun `numbers and punctuation are not words`() {
        assertEquals(listOf("Chapter", "café"), words("Chapter 12 — café… 1865."))
    }

    @Test
    fun `tokens put back together give the text`() {
        val text = "  “Curiouser and curiouser!” cried Alice (she was so much surprised…)."
        assertEquals(text, EnglishProfile.tokenize(text).joinToString("") { it.text })
    }

    @Test
    fun `apostrophes and quotes at the edges are not part of the word`() {
        assertEquals(listOf("tis", "the", "rabbits", "den"), words("'tis the rabbits' den"))
    }

    @Test
    fun `normalizes case and apostrophes`() {
        assertEquals("don't", EnglishProfile.normalize("Don’t"))
        assertEquals("the", EnglishProfile.normalize("THE"))
        assertEquals(EnglishProfile.normalize("Alice’s"), EnglishProfile.normalize("alice's"))
    }

    @Test
    fun `base form guesses undo English endings`() {
        val expected = mapOf(
            "blogged" to "blog",
            "worked" to "work",
            "liked" to "like",
            "stopped" to "stop",
            "tried" to "try",
            "making" to "make",
            "running" to "run",
            "lying" to "lie",
            "taller" to "tall",
            "happier" to "happy",
            "biggest" to "big",
            "studies" to "study",
            "knives" to "knife",
            "boxes" to "box",
            "books" to "book",
            "quickly" to "quick",
            "happily" to "happy",
            "alice's" to "alice",
        )
        expected.forEach { (word, base) ->
            val candidates = EnglishProfile.baseFormCandidates(word)
            assert(base in candidates) { "\"$word\" should guess \"$base\", got $candidates" }
        }
    }

    @Test
    fun `base form guesses never include the word itself or a lone letter`() {
        assertEquals(emptyList<String>(), EnglishProfile.baseFormCandidates("glass"))
        assertEquals(false, "s" in EnglishProfile.baseFormCandidates("ss"))
        assertEquals(false, "a" in EnglishProfile.baseFormCandidates("as"))
    }

    @Test
    fun `only English has a profile for now`() {
        br.guaranalabs.leitura_android.core.domain.model.BookLanguage.entries.forEach { language ->
            val profile = languageProfileFor(language)
            if (language == br.guaranalabs.leitura_android.core.domain.model.BookLanguage.EN) {
                assertEquals(EnglishProfile, profile)
            } else {
                assertEquals(null, profile)
            }
        }
    }
}
