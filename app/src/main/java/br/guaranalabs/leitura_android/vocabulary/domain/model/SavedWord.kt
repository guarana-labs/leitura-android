package br.guaranalabs.leitura_android.vocabulary.domain.model

import br.guaranalabs.leitura_android.core.domain.model.BookLanguage

/**
 * How well the user knows a word. Every word starts as [NEW]: words never marked aren't stored.
 * [code] is what is saved (in English, like the website's `user_words.status`).
 */
enum class WordStatus(val code: String) {
    NEW("new"),
    FAMILIAR("familiar"),
    LEARNED("learned"),
    IGNORED("ignored");

    companion object {
        fun fromCode(code: String): WordStatus = entries.find { it.code == code } ?: NEW
    }
}

/** A word the user has marked: its status and, optionally, their own meaning. */
data class SavedWord(
    val status: WordStatus,
    val meaning: String?,
)

/** A saved word as listed in "Minhas palavras": which language, its key and when it last changed. */
data class WordEntry(
    val language: BookLanguage,
    /** The normalized word ("don't"), as saved. */
    val word: String,
    val saved: SavedWord,
    val updatedAt: Long,
)
