package br.guaranalabs.leitura_android.vocabulary.presentation.words

import br.guaranalabs.leitura_android.vocabulary.domain.model.WordEntry
import br.guaranalabs.leitura_android.vocabulary.domain.model.WordStatus

sealed interface WordsAction {
    /** null shows every status. */
    data class OnStatusFilterSelected(val status: WordStatus?) : WordsAction
    data class OnSearchQueryChanged(val query: String) : WordsAction

    data class OnWordClicked(val word: WordEntry) : WordsAction
    /** Saved right away; the sheet stays open. */
    data class OnWordStatusSelected(val status: WordStatus) : WordsAction
    /** Saves the meaning (empty clears it) and closes the sheet. */
    data class OnWordMeaningSaved(val meaning: String) : WordsAction
    data object OnDismissWord : WordsAction
}
