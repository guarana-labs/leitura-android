package br.guaranalabs.leitura_android.vocabulary.domain.language

import br.guaranalabs.leitura_android.dictionary.domain.PartOfSpeech

/**
 * Reads AGID, the "Automatically Generated Inflection Database" (wordlist.aspell.net/agid-readme,
 * shipped as `assets/agid/infl.txt` with its licence). Same rules as the website's
 * `src/lib/dictionary/agid.ts`.
 *
 * One line per base word and part of speech (V verb, N noun, A adjective/adverb):
 *   go V: went | gone | going | goes
 *   be V: was, wast 2 | were | been | being | am | are, art 2 | is | are
 *   can V: could {be_able}, canned {preserve} | canning | can {be_able}, ...
 * Slots are separated by " | ", alternatives by ", ". After a form may come markers
 * (< likely, ~ unlikely, ! probably another word's form, ? not in the word list), a variant level
 * (1 less preferred, 2 archaic/obscure) and a {note}.
 */
internal object Agid {

    private val LINE = Regex("""^(\S+) ([VNA])(\?)?: (.+)$""")
    private val FORM = Regex("""^([A-Za-z']+)([<~!?]*)(?: (\d+(?:\.\d+)?))?(?: \{[^}]*\})?$""")

    /**
     * The forms in one line, each pointing to the line's base word. Left out: lines whose part of
     * speech AGID wasn't sure of ("child V?: childed"), doubtful or unverified forms (~ ! ?) and
     * archaic ones ("wast", "thou art").
     */
    fun parseLine(line: String): List<WordForm> {
        val match = LINE.matchEntire(line.trim()) ?: return emptyList()
        val (base, partOfSpeechCode, unsure, rest) = match.destructured
        if (unsure.isNotEmpty()) return emptyList()
        val partOfSpeech = when (partOfSpeechCode) {
            "V" -> PartOfSpeech.VERB
            "N" -> PartOfSpeech.NOUN
            else -> PartOfSpeech.ADJECTIVE
        }

        return rest.split(" | ")
            .flatMap { slot -> slot.split(", ") }
            .mapNotNull { item ->
                val form = FORM.matchEntire(item.trim()) ?: return@mapNotNull null
                val (word, markers, level) = form.destructured
                when {
                    markers.any { it in "~!?" } -> null
                    level.isNotEmpty() && level.toDouble() >= 2 -> null
                    word.equals(base, ignoreCase = true) -> null // "can V: … | can" isn't a different word
                    else -> WordForm(form = word.lowercase(), base = base, partOfSpeech = partOfSpeech)
                }
            }
            .distinct()
    }
}
