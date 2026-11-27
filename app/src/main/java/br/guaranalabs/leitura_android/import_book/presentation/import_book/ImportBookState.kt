package br.guaranalabs.leitura_android.import_book.presentation.import_book

import br.guaranalabs.leitura_android.core.domain.model.BookLanguage
import br.guaranalabs.leitura_android.core.domain.model.BookPage
import br.guaranalabs.leitura_android.import_book.domain.SourceBlock
import br.guaranalabs.leitura_android.core.domain.util.countWords
import br.guaranalabs.leitura_android.import_book.domain.ImportError
import br.guaranalabs.leitura_android.import_book.domain.MAX_WORDS_PER_PAGE
import br.guaranalabs.leitura_android.import_book.domain.MIN_WORDS_PER_PAGE

/** What was extracted from the file, plus the details the user can still change. */
data class ImportDraft(
    val fileName: String,
    val title: String,
    val author: String,
    val description: String,
    val language: BookLanguage,
    val wordsPerPage: Int,
    /** The content, one list of blocks per section (chapter file). */
    val sections: List<List<SourceBlock>>,
    /** Prepared cover in the cache; null shows a generated cover. */
    val coverPath: String?,
    /** Comics and picture books: their text may not split well into paragraphs. */
    val isFixedLayout: Boolean,
    /** [sections] split by [wordsPerPage]. */
    val pages: List<BookPage>,
) {
    val totalWords: Int = sections.sumOf { section ->
        section.sumOf { block -> if (block is SourceBlock.Text) countWords(block.text) else 0 }
    }

    /** Different pictures in the book (one shown on several pages counts once). */
    val imageCount: Int = sections.flatten().filterIsInstance<SourceBlock.Image>().distinctBy { it.path }.size

    val canDecreaseWordsPerPage: Boolean
        get() = wordsPerPage > MIN_WORDS_PER_PAGE

    val canIncreaseWordsPerPage: Boolean
        get() = wordsPerPage < MAX_WORDS_PER_PAGE
}

/** Import flow: choose a file → extract its text → review → save. */
sealed interface ImportStep {
    data class Select(val error: ImportError? = null) : ImportStep

    data class Extracting(val fileName: String, val progress: Float) : ImportStep

    data class Review(
        val draft: ImportDraft,
        val showErrors: Boolean = false,
        val isSaving: Boolean = false,
    ) : ImportStep
}

data class ImportBookState(
    val step: ImportStep = ImportStep.Select(),
)
