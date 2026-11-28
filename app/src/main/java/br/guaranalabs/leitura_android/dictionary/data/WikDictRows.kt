package br.guaranalabs.leitura_android.dictionary.data

import br.guaranalabs.leitura_android.dictionary.domain.DictionaryEntry
import br.guaranalabs.leitura_android.dictionary.domain.DictionarySense
import br.guaranalabs.leitura_android.dictionary.domain.PartOfSpeech

/**
 * How WikDict's `translation` rows become entries. Plain Kotlin, unit-tested.
 *
 * A row: written_rep "see", lexentry "eng/see__Verb__1", sense "perceive with the eyes",
 * trans_list "ver | enxergar | olhar". Rows come strongest first (ORDER BY score DESC).
 */
internal data class WikDictRow(
    val writtenRep: String,
    val lexentry: String,
    val sense: String,
    val transList: String,
)

/** The part of speech hidden in a lexentry: "eng/see__Verb__1" → VERB. Unknown or missing → null. */
internal fun partOfSpeechOf(lexentry: String): PartOfSpeech? {
    val name = lexentry.split("__").getOrNull(1) ?: return null
    return when (name) {
        "Noun" -> PartOfSpeech.NOUN
        "Proper_noun" -> PartOfSpeech.PROPER_NOUN
        "Verb" -> PartOfSpeech.VERB
        "Adjective" -> PartOfSpeech.ADJECTIVE
        "Adverb" -> PartOfSpeech.ADVERB
        "Pronoun" -> PartOfSpeech.PRONOUN
        "Preposition", "Postposition" -> PartOfSpeech.PREPOSITION
        "Conjunction" -> PartOfSpeech.CONJUNCTION
        "Interjection" -> PartOfSpeech.INTERJECTION
        "Determiner" -> PartOfSpeech.DETERMINER
        "Article" -> PartOfSpeech.ARTICLE
        "Numeral", "Number" -> PartOfSpeech.NUMERAL
        "Particle" -> PartOfSpeech.PARTICLE
        "Phrase", "Prepositional_phrase" -> PartOfSpeech.PHRASE
        "Proverb" -> PartOfSpeech.PROVERB
        "Prefix" -> PartOfSpeech.PREFIX
        "Suffix" -> PartOfSpeech.SUFFIX
        else -> null
    }
}

/** "ver | enxergar | olhar" → [ver, enxergar, olhar]. */
internal fun translationsOf(transList: String): List<String> =
    transList.split('|').map { it.trim() }.filter { it.isNotEmpty() }.distinct()

/**
 * Groups rows into one entry per spelling: "polish" (polir) and "Polish" (polonês) are different
 * words. The spelling that matches [key] exactly comes first; repeated senses are dropped.
 */
internal fun entriesOf(key: String, rows: List<WikDictRow>): List<DictionaryEntry> =
    rows.groupBy { it.writtenRep }
        .map { (headword, group) ->
            val senses = group
                .map { DictionarySense(partOfSpeechOf(it.lexentry), it.sense.trim(), translationsOf(it.transList)) }
                .filter { it.translations.isNotEmpty() }
                .distinct()
            DictionaryEntry(headword = headword, senses = senses)
        }
        .filter { it.senses.isNotEmpty() }
        .sortedBy { if (it.headword == key) 0 else 1 }
