package br.guaranalabs.leitura_android.vocabulary.domain.language

import br.guaranalabs.leitura_android.core.domain.model.BookLanguage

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
}

/**
 * The profile for a book's language, or null when its words can't be studied yet (only English
 * for now): the reader then shows plain text.
 */
fun languageProfileFor(language: BookLanguage): LanguageProfile? = when (language) {
    BookLanguage.EN -> EnglishProfile
    BookLanguage.PT_BR, BookLanguage.DE, BookLanguage.OTHER -> null
}
