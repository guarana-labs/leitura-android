package br.guaranalabs.leitura_android.dictionary.domain

/** One dictionary headword and its senses, e.g. "see" with "perceive with the eyes" → ver, enxergar. */
data class DictionaryEntry(
    /** As the dictionary writes it ("see", "English"). */
    val headword: String,
    /** The tapped word when this entry is its base form ("saw" for "see"); null for the word itself. */
    val baseOf: String? = null,
    /** Strongest first (WikDict's score). Never empty. */
    val senses: List<DictionarySense>,
)

data class DictionarySense(
    /** null when the dictionary doesn't say. */
    val partOfSpeech: PartOfSpeech?,
    /** A short English hint of which meaning this is ("perceive with the eyes"); may be empty. */
    val gloss: String,
    /** Translations, best first. Never empty. */
    val translations: List<String>,
)

/** The parts of speech WikDict uses (from Wiktionary's headings). */
enum class PartOfSpeech {
    NOUN, PROPER_NOUN, VERB, ADJECTIVE, ADVERB, PRONOUN, PREPOSITION, CONJUNCTION, INTERJECTION,
    DETERMINER, ARTICLE, NUMERAL, PARTICLE, PHRASE, PROVERB, PREFIX, SUFFIX,
}

/** What the dictionary has for a tapped word. */
sealed interface DictionaryLookup {
    /** No dictionary imported yet. */
    data object NotInstalled : DictionaryLookup

    /** The word's language has no dictionary (only English for now). */
    data object Unsupported : DictionaryLookup

    /** The entries found, base forms first; empty when nothing matched. */
    data class Found(val entries: List<DictionaryEntry>) : DictionaryLookup
}
