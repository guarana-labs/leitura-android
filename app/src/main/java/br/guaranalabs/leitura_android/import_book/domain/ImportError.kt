package br.guaranalabs.leitura_android.import_book.domain

import br.guaranalabs.leitura_android.core.domain.util.Error

/** Why a file could not be turned into a book. Each one has its own message on the import screen. */
enum class ImportError : Error {
    /** Not an EPUB. */
    UNSUPPORTED,

    /** Protected with DRM: its text is encrypted. */
    PROTECTED,

    /** Opened fine, but nothing readable was found (only images, or empty). */
    NO_TEXT,

    /** Damaged, not really an EPUB inside, or could not be opened. */
    UNREADABLE,
}
