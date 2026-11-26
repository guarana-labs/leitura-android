package br.guaranalabs.leitura_android.import_book.presentation.import_book

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.guaranalabs.leitura_android.core.data.mock.MockBooks
import br.guaranalabs.leitura_android.core.domain.model.BookLanguage
import br.guaranalabs.leitura_android.core.domain.repository.BookRepository
import br.guaranalabs.leitura_android.import_book.domain.DEFAULT_WORDS_PER_PAGE
import br.guaranalabs.leitura_android.import_book.domain.MAX_WORDS_PER_PAGE
import br.guaranalabs.leitura_android.import_book.domain.MIN_WORDS_PER_PAGE
import br.guaranalabs.leitura_android.import_book.domain.paginate
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "ImportBookViewModel"
private const val WORDS_PER_PAGE_STEP = 50

class ImportBookViewModel(
    private val bookRepository: BookRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ImportBookState())
    val state = _state.asStateFlow()

    private val _events = Channel<ImportBookEvent>()
    val events = _events.receiveAsFlow()

    private var extractionJob: Job? = null

    fun onAction(action: ImportBookAction) {
        when (action) {
            // Opened by the screen (it owns the file picker launcher).
            ImportBookAction.OnChooseFileClicked -> Unit

            is ImportBookAction.OnFileSelected -> {
                Log.d(TAG, "OnFileSelected | \"${action.fileName}\" (${action.uri})")
                if (!action.fileName.endsWith(".epub", ignoreCase = true)) {
                    _state.update { it.copy(step = ImportStep.Select(ImportError.UNSUPPORTED)) }
                    return
                }
                extract(action.fileName)
            }

            is ImportBookAction.OnTitleChanged -> updateDraft { it.copy(title = action.title) }
            is ImportBookAction.OnAuthorChanged -> updateDraft { it.copy(author = action.author) }
            is ImportBookAction.OnLanguageChanged -> updateDraft { it.copy(language = action.language) }
            is ImportBookAction.OnDescriptionChanged -> updateDraft { it.copy(description = action.description) }
            ImportBookAction.OnWordsPerPageDecreased -> changeWordsPerPage(-WORDS_PER_PAGE_STEP)
            ImportBookAction.OnWordsPerPageIncreased -> changeWordsPerPage(WORDS_PER_PAGE_STEP)

            ImportBookAction.OnSaveClicked -> save()

            ImportBookAction.OnCloseClicked -> {
                extractionJob?.cancel()
                // Closing the review goes back to choosing a file; closing the first step leaves.
                when (_state.value.step) {
                    is ImportStep.Select -> viewModelScope.launch { _events.send(ImportBookEvent.NavigateBack) }
                    else -> _state.update { it.copy(step = ImportStep.Select()) }
                }
            }
        }
    }

    // TODO: Read the real EPUB. For now it pretends to extract a sample book.
    private fun extract(fileName: String) {
        extractionJob?.cancel()
        extractionJob = viewModelScope.launch {
            for (step in 0..20) {
                _state.update { it.copy(step = ImportStep.Extracting(fileName, step / 20f)) }
                delay(60)
            }

            val paragraphs = List(40) { MockBooks.englishParagraphs }.flatten()
            _state.update {
                it.copy(
                    step = ImportStep.Review(
                        draft = ImportDraft(
                            fileName = fileName,
                            title = "Alice's Adventures in Wonderland",
                            author = "Lewis Carroll",
                            description = "",
                            language = BookLanguage.fromTag("en-GB"),
                            wordsPerPage = DEFAULT_WORDS_PER_PAGE,
                            paragraphs = paragraphs,
                            imageCount = 0,
                            isFixedLayout = false,
                            pages = paginate(paragraphs, DEFAULT_WORDS_PER_PAGE),
                        ),
                    ),
                )
            }
        }
    }

    private fun changeWordsPerPage(delta: Int) {
        updateDraft { draft ->
            val wordsPerPage = (draft.wordsPerPage + delta).coerceIn(MIN_WORDS_PER_PAGE, MAX_WORDS_PER_PAGE)
            draft.copy(wordsPerPage = wordsPerPage, pages = paginate(draft.paragraphs, wordsPerPage))
        }
    }

    private fun save() {
        val review = _state.value.step as? ImportStep.Review ?: return
        val draft = review.draft
        if (draft.title.isBlank()) {
            _state.update { it.copy(step = review.copy(showErrors = true)) }
            return
        }

        Log.d(TAG, "save | \"${draft.title}\" with ${draft.pages.size} pages")
        _state.update { it.copy(step = review.copy(isSaving = true)) }
        viewModelScope.launch {
            val bookId = bookRepository.addBook(
                title = draft.title.trim(),
                author = draft.author.trim().ifEmpty { null },
                description = draft.description.trim().ifEmpty { null },
                language = draft.language,
                pages = draft.pages,
            )
            _events.send(ImportBookEvent.Navigate2BookDetail(bookId))
        }
    }

    private fun updateDraft(transform: (ImportDraft) -> ImportDraft) {
        _state.update { state ->
            val review = state.step as? ImportStep.Review ?: return@update state
            state.copy(step = review.copy(draft = transform(review.draft)))
        }
    }
}
