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

    /**
     * English endings, undone every way they could have been added: "-ed" can be plain (worked),
     * after an e (liked), with a doubled consonant (stopped) or from a y (tried).
     */
    override fun baseFormCandidates(word: String): List<String> {
        val candidates = mutableListOf<String>()
        fun stem(suffix: String) = word.removeSuffix(suffix)
        fun undoubled(stem: String) =
            if (stem.length >= 3 && stem.last() == stem[stem.length - 2] && stem.last() !in "aeiou") stem.dropLast(1) else null

        if (word.endsWith("'s")) candidates += stem("'s") // Alice's ("girls'" never gets here: edge apostrophes aren't part of words)
        for (suffix in listOf("ed", "ing", "er", "est")) {
            if (!word.endsWith(suffix)) continue
            val stem = stem(suffix)
            candidates += stem // worked, working, taller
            candidates += stem + "e" // liked, making, later
            undoubled(stem)?.let { candidates += it } // stopped, running, bigger
            if (stem.endsWith("i")) candidates += stem.dropLast(1) + "y" // tried, happier, happiest
            if (suffix == "ing" && stem.endsWith("y")) candidates += stem.dropLast(1) + "ie" // lying
        }
        if (word.endsWith("ies")) candidates += listOf(stem("ies") + "y", stem("s")) // studies, ties
        if (word.endsWith("ves")) candidates += listOf(stem("ves") + "f", stem("ves") + "fe") // leaves, knives
        if (word.endsWith("es")) candidates += stem("es") // boxes
        if (word.endsWith("s") && !word.endsWith("ss")) candidates += stem("s") // books, not glass
        if (word.endsWith("ly")) candidates += stem("ly") // quickly
        if (word.endsWith("ily")) candidates += stem("ily") + "y" // happily

        return candidates.filter { it.length >= 2 && it != word }.distinct()
    }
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
