package br.guaranalabs.leitura_android.vocabulary.domain.model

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
