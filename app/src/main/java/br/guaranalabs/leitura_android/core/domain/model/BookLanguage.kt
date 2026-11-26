package br.guaranalabs.leitura_android.core.domain.model

/**
 * Languages a book can be in. Each one is shown by its own name ("Deutsch", not "Alemão"),
 * so the list reads the same whatever the UI language is. [OTHER] has no native name:
 * its label is a UI string ("Outros").
 */
enum class BookLanguage(val code: String, val nativeName: String?) {
    PT_BR("pt-BR", "Brasileiro"),
    EN("en", "English"),
    DE("de", "Deutsch"),
    OTHER("other", null);

    companion object {
        val DEFAULT = EN

        /** The language saved as [code]; [OTHER] for codes this version doesn't know. */
        fun fromCode(code: String): BookLanguage = entries.find { it.code == code } ?: OTHER

        /** Maps a language tag from a file ("pt", "pt-BR", "de-DE", "fr") to a book language. */
        fun fromTag(tag: String?): BookLanguage {
            if (tag.isNullOrBlank()) return DEFAULT
            val primary = tag.trim().lowercase().split('-', '_').first()
            return when (primary) {
                // Any "pt" tag ("pt", "pt-BR", "pt-PT") counts as Brazilian.
                "pt" -> PT_BR
                "en" -> EN
                "de" -> DE
                else -> OTHER
            }
        }
    }
}
