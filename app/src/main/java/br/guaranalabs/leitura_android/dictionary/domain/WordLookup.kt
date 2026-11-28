package br.guaranalabs.leitura_android.dictionary.domain

import br.guaranalabs.leitura_android.vocabulary.domain.language.WordForm

/** What a lookup asks the dictionary file. */
interface DictionarySource {
    /** The entries for [word] exactly as written (ignoring capitals), one per spelling. */
    fun entries(word: String): List<DictionaryEntry>

    /** The base words [form] is an inflection of ("saw" → see, verb). */
    fun basesOf(form: String): List<WordForm>
}

/**
 * The lookup behind the word sheet (explained in docs/dictionary.md). Dictionaries list base
 * words: "children" and "been" have no entry, "saw" only has the tool. So, for a word [key]:
 *
 * 1. the entries for the word as written;
 * 2. the entries for its base words (from the language's form list), keeping only the senses of
 *    the right part of speech: "saw" is a form of the *verb* see, so the noun "diocese" is left out;
 * 3. only when both found nothing: spelling-rule guesses ([baseFormCandidates]) that the dictionary
 *    has ("blogged" → blog). Never earlier, because rules can be wrong in ways the dictionary can't
 *    catch: "news" minus "s" is "new", a real word.
 *
 * Base forms come first: for an inflected word that's usually the meaning in the sentence.
 */
fun lookUpWord(
    key: String,
    source: DictionarySource,
    baseFormCandidates: (String) -> List<String> = { emptyList() },
): List<DictionaryEntry> {
    val exact = source.entries(key)
    val baseEntries = source.basesOf(key)
        // "leaves" → leave as a verb and as a noun: one entry with both kinds of senses.
        .groupBy({ it.base }, { it.partOfSpeech })
        .flatMap { (base, partsOfSpeech) ->
            source.entries(base).mapNotNull { entry ->
                val senses = entry.senses.filter { it.partOfSpeech.matchesAny(partsOfSpeech) }
                if (senses.isEmpty()) null else entry.copy(baseOf = key, senses = senses)
            }
        }
    if (exact.isNotEmpty() || baseEntries.isNotEmpty()) return baseEntries + exact

    return baseFormCandidates(key).flatMap { candidate ->
        source.entries(candidate).map { it.copy(baseOf = key) }
    }
}

/** Form lists say "adjective" for adjectives and adverbs alike ("well" → better). */
private fun PartOfSpeech?.matchesAny(partsOfSpeech: List<PartOfSpeech>): Boolean = this != null &&
    partsOfSpeech.any { it == this || (it == PartOfSpeech.ADJECTIVE && this == PartOfSpeech.ADVERB) }
