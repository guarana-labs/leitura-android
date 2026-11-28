package br.guaranalabs.leitura_android.vocabulary.domain.language

import br.guaranalabs.leitura_android.core.domain.model.BookLanguage
import java.text.Normalizer
import java.util.Locale

/**
 * English, with the website's rules (`lib/language/default.ts`):
 * - a word is letters (with accents, for "café"), optionally joined by an inner apostrophe or
 *   hyphen, so "don't", "rabbit-hole" and "Alice's" stay whole; numbers aren't words;
 * - capitals don't matter ("The" at the start of a sentence is "the"), and a curly apostrophe
 *   counts as a straight one.
 */
object EnglishProfile : LanguageProfile {

    private val WORD = Regex("[\\p{L}\\p{M}]+(?:['’-][\\p{L}\\p{M}]+)*")

    override val language = BookLanguage.EN

    override fun tokenize(text: String): List<Token> = tokenizeWords(text, WORD)

    override fun normalize(word: String): String {
        return Normalizer.normalize(word, Normalizer.Form.NFC)
            .replace('’', '\'')
            .lowercase(Locale.ENGLISH)
    }

    /** AGID: every English base word with its inflected forms (see [Agid]). */
    override val wordFormsAsset = "agid/infl.txt"

    override fun parseWordForms(line: String): List<WordForm> = Agid.parseLine(line)
}

/** Words are the matches of [word]; everything between them is a gap. Shared by the profiles. */
internal fun tokenizeWords(text: String, word: Regex): List<Token> {
    val tokens = mutableListOf<Token>()
    var last = 0
    for (match in word.findAll(text)) {
        if (match.range.first > last) tokens += Token(text.substring(last, match.range.first), isWord = false)
        tokens += Token(match.value, isWord = true)
        last = match.range.last + 1
    }
    if (last < text.length) tokens += Token(text.substring(last), isWord = false)
    return tokens
}
