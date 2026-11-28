package br.guaranalabs.leitura_android.dictionary.domain

import br.guaranalabs.leitura_android.vocabulary.domain.language.WordForm
import org.junit.Assert.assertEquals
import org.junit.Test

class WordLookupTest {

    /** A tiny dictionary with the real WikDict senses for these words. */
    private val source = object : DictionarySource {
        val dictionary = mapOf(
            "see" to entry(
                "see",
                sense(PartOfSpeech.VERB, "perceive with the eyes", "ver", "enxergar"),
                sense(PartOfSpeech.NOUN, "diocese", "sé", "diocese"),
            ),
            "saw" to entry("saw", sense(PartOfSpeech.NOUN, "tool", "serra", "serrote")),
            "child" to entry("child", sense(PartOfSpeech.NOUN, "a minor", "criança")),
            "leaf" to entry("leaf", sense(PartOfSpeech.NOUN, "part of a plant", "folha")),
            "leave" to entry(
                "leave",
                sense(PartOfSpeech.VERB, "to depart", "partir"),
                sense(PartOfSpeech.NOUN, "permission to be absent", "licença"),
            ),
            "leaves" to entry("leaves", sense(null, "", "folhagem")),
            "work" to entry("work", sense(PartOfSpeech.VERB, "to do a task", "trabalhar")),
            "well" to entry("well", sense(PartOfSpeech.ADVERB, "competently", "bem")),
        )
        val forms = mapOf(
            "saw" to listOf(WordForm("saw", "see", PartOfSpeech.VERB)),
            "children" to listOf(WordForm("children", "child", PartOfSpeech.NOUN)),
            "leaves" to listOf(
                WordForm("leaves", "leaf", PartOfSpeech.NOUN),
                WordForm("leaves", "leave", PartOfSpeech.VERB),
                WordForm("leaves", "leave", PartOfSpeech.NOUN),
            ),
            "worker" to listOf(WordForm("worker", "work", PartOfSpeech.ADJECTIVE)),
            "better" to listOf(WordForm("better", "well", PartOfSpeech.ADJECTIVE)),
        )

        override fun entries(word: String) = listOfNotNull(dictionary[word])
        override fun basesOf(form: String) = forms[form].orEmpty()
    }

    @Test
    fun `a base word is found as itself`() {
        val entries = lookUpWord("child", source)

        assertEquals(listOf("child"), entries.map { it.headword })
        assertEquals(null, entries.single().baseOf)
    }

    @Test
    fun `a form missing from the dictionary shows its base word`() {
        val entries = lookUpWord("children", source)

        assertEquals(listOf("child"), entries.map { it.headword })
        assertEquals("children", entries.single().baseOf)
    }

    @Test
    fun `base forms come first, with only the senses of the right part of speech`() {
        val entries = lookUpWord("saw", source)

        assertEquals(listOf("see", "saw"), entries.map { it.headword })
        assertEquals(listOf("perceive with the eyes"), entries[0].senses.map { it.gloss }) // not "diocese"
        assertEquals(null, entries[1].baseOf)
    }

    @Test
    fun `a form of several base words shows each once`() {
        val entries = lookUpWord("leaves", source)

        assertEquals(listOf("leaf", "leave", "leaves"), entries.map { it.headword })
        assertEquals(listOf("to depart", "permission to be absent"), entries[1].senses.map { it.gloss })
    }

    @Test
    fun `a base without senses of that part of speech is dropped`() {
        // AGID lists "worker" as an adjective form of work; WikDict's work has no adjective senses.
        assertEquals(emptyList<DictionaryEntry>(), lookUpWord("worker", source))
    }

    @Test
    fun `adjective forms match adverbs`() {
        assertEquals(listOf("well"), lookUpWord("better", source).map { it.headword })
    }

    @Test
    fun `an unknown word finds nothing`() {
        assertEquals(emptyList<DictionaryEntry>(), lookUpWord("alice", source))
    }

    private fun entry(headword: String, vararg senses: DictionarySense) = DictionaryEntry(headword, senses = senses.toList())

    private fun sense(partOfSpeech: PartOfSpeech?, gloss: String, vararg translations: String) =
        DictionarySense(partOfSpeech, gloss, translations.toList())
}
