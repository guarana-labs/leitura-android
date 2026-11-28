package br.guaranalabs.leitura_android.vocabulary.presentation.words

import br.guaranalabs.leitura_android.dictionary.domain.DictionaryLookup
import br.guaranalabs.leitura_android.vocabulary.domain.model.SavedWord
import br.guaranalabs.leitura_android.vocabulary.domain.model.WordEntry
import br.guaranalabs.leitura_android.vocabulary.domain.model.WordStatus
import java.text.Normalizer

data class WordsState(
    val isLoading: Boolean = true,
    /** Every saved word, most recently changed first. */
    val words: List<WordEntry> = emptyList(),
    /** Only words with this status; null shows them all. */
    val statusFilter: WordStatus? = null,
    val searchQuery: String = "",
    /** The word whose sheet is open (its latest status and meaning come from [words]). */
    val selectedWord: WordEntry? = null,
    /** What the dictionary has for [selectedWord]; null while looking it up. */
    val dictionaryLookup: DictionaryLookup? = null,
) {
    /** How many words have each status (for the filter chips). */
    val countByStatus: Map<WordStatus, Int> = words.groupingBy { it.saved.status }.eachCount()

    /** Several languages: each row shows its language (the flag). */
    val showsLanguages: Boolean = words.map { it.language }.distinct().size > 1

    val isSearching: Boolean
        get() = searchQuery.isNotBlank()

    /** Words matching the status filter and the search (word or meaning, ignoring case and accents). */
    val visibleWords: List<WordEntry>
        get() {
            val query = searchQuery.trim().normalizedForSearch()
            return words.filter { entry ->
                (statusFilter == null || entry.saved.status == statusFilter) &&
                    (query.isEmpty() ||
                        entry.word.normalizedForSearch().contains(query) ||
                        entry.saved.meaning.orEmpty().normalizedForSearch().contains(query))
            }
        }

    /** The open word as saved now (it changes while the sheet is open). */
    val selectedSavedWord: SavedWord?
        get() = selectedWord?.let { selected ->
            words.find { it.language == selected.language && it.word == selected.word }?.saved ?: selected.saved
        }
}

private val diacritics = "\\p{Mn}+".toRegex()

private fun String.normalizedForSearch(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD).replace(diacritics, "").lowercase()
