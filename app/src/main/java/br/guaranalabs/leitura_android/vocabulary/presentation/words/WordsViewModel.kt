package br.guaranalabs.leitura_android.vocabulary.presentation.words

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.guaranalabs.leitura_android.dictionary.domain.DictionaryRepository
import br.guaranalabs.leitura_android.vocabulary.domain.model.SavedWord
import br.guaranalabs.leitura_android.vocabulary.domain.repository.WordRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "WordsViewModel"

/** "Minhas palavras": every saved word, to filter, search and edit (same sheet as in the reader). */
class WordsViewModel(
    private val wordRepository: WordRepository,
    private val dictionaryRepository: DictionaryRepository,
) : ViewModel() {

    /** The open word's dictionary search; opening another word cancels it. */
    private var lookupJob: Job? = null

    private val _state = MutableStateFlow(WordsState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            wordRepository.observeAllWords().collect { words ->
                _state.update { it.copy(words = words, isLoading = false) }
            }
        }
    }

    fun onAction(action: WordsAction) {
        when (action) {
            is WordsAction.OnStatusFilterSelected -> _state.update { it.copy(statusFilter = action.status) }
            is WordsAction.OnSearchQueryChanged -> _state.update { it.copy(searchQuery = action.query) }

            is WordsAction.OnWordClicked -> {
                _state.update { it.copy(selectedWord = action.word, dictionaryLookup = null) }
                lookupJob?.cancel()
                lookupJob = viewModelScope.launch {
                    val lookup = dictionaryRepository.lookUp(action.word.language, action.word.word)
                    _state.update { it.copy(dictionaryLookup = lookup) }
                }
            }
            is WordsAction.OnWordStatusSelected -> {
                val saved = _state.value.selectedSavedWord ?: return
                saveWord(saved.copy(status = action.status))
            }
            is WordsAction.OnWordMeaningSaved -> {
                val saved = _state.value.selectedSavedWord ?: return
                saveWord(saved.copy(meaning = action.meaning.trim().ifEmpty { null }))
                _state.update { it.copy(selectedWord = null) }
            }
            WordsAction.OnDismissWord -> _state.update { it.copy(selectedWord = null) }
        }
    }

    /** The list updates when the saved words come back from the database. */
    private fun saveWord(word: SavedWord) {
        val selected = _state.value.selectedWord ?: return
        Log.d(TAG, "saveWord | \"${selected.word}\" → ${word.status.code}")
        viewModelScope.launch { wordRepository.saveWord(selected.language, selected.word, word) }
    }
}
