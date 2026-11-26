package br.guaranalabs.leitura_android.import_book.presentation.import_book

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.guaranalabs.leitura_android.core.domain.model.NewBook
import br.guaranalabs.leitura_android.core.domain.repository.BookRepository
import br.guaranalabs.leitura_android.core.domain.util.Result
import br.guaranalabs.leitura_android.import_book.domain.BookFileReader
import br.guaranalabs.leitura_android.import_book.domain.DEFAULT_WORDS_PER_PAGE
import br.guaranalabs.leitura_android.import_book.domain.ImportError
import br.guaranalabs.leitura_android.import_book.domain.MAX_WORDS_PER_PAGE
import br.guaranalabs.leitura_android.import_book.domain.MIN_WORDS_PER_PAGE
import br.guaranalabs.leitura_android.import_book.domain.paginate
import br.guaranalabs.leitura_android.import_book.domain.titleFromFileName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "ImportBookViewModel"
private const val WORDS_PER_PAGE_STEP = 50

class ImportBookViewModel(
    private val bookRepository: BookRepository,
    private val bookFileReader: BookFileReader,
) : ViewModel() {

    private val _state = MutableStateFlow(ImportBookState())
    val state = _state.asStateFlow()

    private val _events = Channel<ImportBookEvent>()
    val events = _events.receiveAsFlow()

    private var extractionJob: Job? = null
    private var paginationJob: Job? = null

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
                extract(action.uri, action.fileName)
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

    private fun extract(uri: String, fileName: String) {
        extractionJob?.cancel()
        _state.update { it.copy(step = ImportStep.Extracting(fileName, progress = 0f)) }

        extractionJob = viewModelScope.launch {
            val result = bookFileReader.read(uri) { progress ->
                _state.update { state ->
                    val extracting = state.step as? ImportStep.Extracting ?: return@update state
                    state.copy(step = extracting.copy(progress = progress))
                }
            }
            when (result) {
                is Result.Error -> {
                    Log.d(TAG, "extract | \"$fileName\" failed: ${result.error}")
                    _state.update { it.copy(step = ImportStep.Select(result.error)) }
                }

                is Result.Success -> {
                    val book = result.data
                    val pages = withContext(Dispatchers.Default) { paginate(book.sections, DEFAULT_WORDS_PER_PAGE) }
                    Log.d(TAG, "extract | \"$fileName\" → ${pages.size} pages")
                    _state.update {
                        it.copy(
                            step = ImportStep.Review(
                                draft = ImportDraft(
                                    fileName = fileName,
                                    title = book.title ?: titleFromFileName(fileName),
                                    author = book.author.orEmpty(),
                                    description = book.description.orEmpty(),
                                    language = book.language,
                                    wordsPerPage = DEFAULT_WORDS_PER_PAGE,
                                    sections = book.sections,
                                    coverPath = book.coverPath,
                                    // TODO: Import the images inside the text (next step).
                                    imageCount = 0,
                                    isFixedLayout = book.isFixedLayout,
                                    pages = pages,
                                ),
                            ),
                        )
                    }
                }
            }
        }
    }

    private fun changeWordsPerPage(delta: Int) {
        val draft = (_state.value.step as? ImportStep.Review)?.draft ?: return
        val wordsPerPage = (draft.wordsPerPage + delta).coerceIn(MIN_WORDS_PER_PAGE, MAX_WORDS_PER_PAGE)
        if (wordsPerPage == draft.wordsPerPage) return

        updateDraft { it.copy(wordsPerPage = wordsPerPage) }
        // Long books take a moment to paginate: do it off the main thread, keeping only the latest tap.
        paginationJob?.cancel()
        paginationJob = viewModelScope.launch {
            val pages = withContext(Dispatchers.Default) { paginate(draft.sections, wordsPerPage) }
            updateDraft { if (it.wordsPerPage == wordsPerPage) it.copy(pages = pages) else it }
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
            paginationJob?.join() // The pages must match the chosen words per page.
            val pages = (_state.value.step as? ImportStep.Review)?.draft?.pages ?: draft.pages
            val bookId = bookRepository.addBook(
                NewBook(
                    title = draft.title.trim(),
                    author = draft.author.trim().ifEmpty { null },
                    description = draft.description.trim().ifEmpty { null },
                    language = draft.language,
                    wordsPerPage = draft.wordsPerPage,
                    pages = pages,
                    coverPath = draft.coverPath,
                ),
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
