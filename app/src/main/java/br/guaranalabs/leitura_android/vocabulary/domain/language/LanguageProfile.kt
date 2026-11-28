package br.guaranalabs.leitura_android.vocabulary.domain.language

import br.guaranalabs.leitura_android.core.domain.model.BookLanguage
import br.guaranalabs.leitura_android.dictionary.domain.PartOfSpeech

/** A piece of text: a word (tappable, tracked) or the gap between two words. */
data class Token(
    val text: String,
    val isWord: Boolean,
)

/**
 * The rules of one language for words: how to find them in a text and the key each one is saved
 * under. Languages differ here: English ignores capitals, German can't (nouns are capitalised),
 * Chinese and Japanese don't put spaces between words… Each language gets its own profile.
 */
interface LanguageProfile {
    val language: BookLanguage

    /** Splits [text] into words and the gaps between them. Joined back, the tokens give [text] again. */
    fun tokenize(text: String): List<Token>

    /** The key a word is saved under, so that "Don't," on one page and "don't" on another match. */
    fun normalize(word: String): String

    /**
     * The list of inflected forms and their base words ("went" → go), as a path in the app's
     * assets, read line by line with [parseWordForms]. null when the language has none.
     */
    val wordFormsAsset: String?
        get() = null

    /** The forms in one line of [wordFormsAsset]. */
    fun parseWordForms(line: String): List<WordForm> = emptyList()

    /**
     * Guesses at the base word of [word] by spelling rules, for words the form list doesn't know
     * ("blogged" → blog, blogge, blogg). Most guesses aren't words: the dictionary keeps the real ones.
     */
    fun baseFormCandidates(word: String): List<String> = emptyList()
}

/**
 * An inflected form and the base word a dictionary lists it under: "saw" → see (verb),
 * "children" → child (noun). [form] is a word key (lowercase for English).
 */
data class WordForm(
    val form: String,
    val base: String,
    /** The base word's part of speech in this pairing: "leaves" is leaf (noun) and leave (verb). */
    val partOfSpeech: PartOfSpeech,
)

/**
 * The profile for a book's language, or null when its words can't be studied yet (only English
 * for now): the reader then shows plain text.
 */
fun languageProfileFor(language: BookLanguage): LanguageProfile? = when (language) {
    BookLanguage.EN -> EnglishProfile
    BookLanguage.PT_BR, BookLanguage.DE, BookLanguage.OTHER -> null
}
