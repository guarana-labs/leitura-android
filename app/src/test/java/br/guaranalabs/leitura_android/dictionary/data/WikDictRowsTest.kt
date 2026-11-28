package br.guaranalabs.leitura_android.dictionary.data

import br.guaranalabs.leitura_android.dictionary.domain.PartOfSpeech
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WikDictRowsTest {

    @Test
    fun `part of speech comes from the lexentry`() {
        assertEquals(PartOfSpeech.VERB, partOfSpeechOf("eng/see__Verb__1"))
        assertEquals(PartOfSpeech.NOUN, partOfSpeechOf("eng/saw__Noun__2"))
        assertEquals(PartOfSpeech.PROPER_NOUN, partOfSpeechOf("eng/Alice__Proper_noun__1"))
    }

    @Test
    fun `unknown or missing part of speech is null`() {
        assertNull(partOfSpeechOf(""))
        assertNull(partOfSpeechOf("eng/x__Interfix__1"))
    }

    @Test
    fun `translations are split, trimmed and deduplicated`() {
        assertEquals(listOf("ver", "enxergar", "olhar"), translationsOf("ver | enxergar | olhar"))
        assertEquals(listOf("à esquerda"), translationsOf("à esquerda | | à esquerda"))
    }

    @Test
    fun `rows group into one entry per spelling, exact spelling first`() {
        val rows = listOf(
            WikDictRow("Polish", "eng/Polish__Adjective__1", "of Poland", "polonês"),
            WikDictRow("polish", "eng/polish__Verb__1", "to make shiny", "polir | lustrar"),
            WikDictRow("polish", "eng/polish__Verb__1", "to make shiny", "polir | lustrar"),
        )

        val entries = entriesOf("polish", rows)

        assertEquals(listOf("polish", "Polish"), entries.map { it.headword })
        assertEquals(1, entries[0].senses.size) // the repeated sense is dropped
        assertEquals(listOf("polir", "lustrar"), entries[0].senses[0].translations)
    }

    @Test
    fun `senses without translations are dropped, and so are entries left empty`() {
        val rows = listOf(WikDictRow("leaves", "", "", " | "))

        assertEquals(emptyList<Any>(), entriesOf("leaves", rows))
    }
}
