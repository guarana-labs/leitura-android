package br.guaranalabs.leitura_android.dictionary.domain

import br.guaranalabs.leitura_android.core.domain.model.BookLanguage
import br.guaranalabs.leitura_android.core.domain.util.EmptyResult
import br.guaranalabs.leitura_android.core.domain.util.Error
import kotlinx.coroutines.flow.Flow

/**
 * The offline dictionary: a WikDict file (English → another language) the user imports once.
 * There is one dictionary at a time; importing another replaces it.
 */
interface DictionaryRepository {
    /** The installed dictionary, or null when there is none. */
    val installed: Flow<InstalledDictionary?>

    /** Copies the file at [fileUri] (a content:// URI from the file picker) and makes it the dictionary. */
    suspend fun install(fileUri: String): EmptyResult<DictionaryError>

    suspend fun remove()

    /** What the dictionary has for [word], a word key in [language] ("saw", already lowercase). */
    suspend fun lookUp(language: BookLanguage, word: String): DictionaryLookup
}

data class InstalledDictionary(
    /** How many different headwords it has, shown in Ajustes. */
    val wordCount: Int,
)

enum class DictionaryError : Error {
    /** Not a SQLite file, or one without WikDict's `translation` table. */
    NOT_A_DICTIONARY,

    /** A WikDict file, but its words aren't English (e.g. pt-en instead of en-pt). */
    NOT_ENGLISH,

    /** Couldn't read the file or write the copy (storage full, file gone…). */
    COPY_FAILED,
}
