package br.guaranalabs.leitura_android.vocabulary.domain.repository

import br.guaranalabs.leitura_android.core.domain.model.BookLanguage
import br.guaranalabs.leitura_android.vocabulary.domain.model.SavedWord
import br.guaranalabs.leitura_android.vocabulary.domain.model.WordEntry
import kotlinx.coroutines.flow.Flow

/** The user's words, per language: a word marked in one book is marked in every book of that language. */
interface WordRepository {
    /** Every marked word of [language], by its normalized key. Words not in the map are new. */
    fun observeWords(language: BookLanguage): Flow<Map<String, SavedWord>>

    /** Every saved word, in every language, most recently changed first. */
    fun observeAllWords(): Flow<List<WordEntry>>

    /** Saves the status and meaning of a word ([key] already normalized by the language's profile). */
    suspend fun saveWord(language: BookLanguage, key: String, word: SavedWord)
}
