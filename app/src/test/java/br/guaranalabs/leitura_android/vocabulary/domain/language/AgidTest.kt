package br.guaranalabs.leitura_android.vocabulary.domain.language

import br.guaranalabs.leitura_android.dictionary.domain.PartOfSpeech
import org.junit.Assert.assertEquals
import org.junit.Test

class AgidTest {

    private fun forms(line: String) = Agid.parseLine(line).map { it.form }

    @Test
    fun `every form points to the line's base word`() {
        val parsed = Agid.parseLine("go V: went | gone | going | goes")

        assertEquals(listOf("went", "gone", "going", "goes"), parsed.map { it.form })
        assertEquals(setOf("go"), parsed.map { it.base }.toSet())
        assertEquals(setOf(PartOfSpeech.VERB), parsed.map { it.partOfSpeech }.toSet())
    }

    @Test
    fun `archaic forms are left out`() {
        assertEquals(
            listOf("was", "were", "been", "being", "am", "are", "is"),
            forms("be V: was, wast 2 | were | been | being | am | are, art 2 | is | are"),
        )
    }

    @Test
    fun `notes are ignored and the base word itself isn't a form`() {
        assertEquals(
            listOf("could", "canned", "canning", "cans"),
            forms("can V: could {be_able}, canned {preserve} | canning | can {be_able}, canst 2 {be_able}, cans {preserve}"),
        )
    }

    @Test
    fun `doubtful forms and unsure lines are left out`() {
        assertEquals(listOf("leaves"), forms("leaf N: leaves, leafs 2"))
        assertEquals(listOf("goer"), forms("go A: goer | goest?"))
        assertEquals(emptyList<String>(), forms("child V?: childed | childing | childes!"))
    }

    @Test
    fun `nouns and adjectives get their part of speech`() {
        assertEquals(PartOfSpeech.NOUN, Agid.parseLine("child N: children").single().partOfSpeech)
        assertEquals(PartOfSpeech.ADJECTIVE, Agid.parseLine("good A: better | best").first().partOfSpeech)
    }

    @Test
    fun `forms are lowercase keys`() {
        assertEquals(listOf("swedes"), forms("Swede N: Swedes"))
    }

    @Test
    fun `lines that aren't entries give nothing`() {
        assertEquals(emptyList<String>(), forms(""))
        assertEquals(emptyList<String>(), forms("not an entry"))
    }
}
