package br.guaranalabs.leitura_android.reader.presentation.reader

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import br.guaranalabs.leitura_android.core.domain.repository.BookRepository
import br.guaranalabs.leitura_android.core.navigation.Route
import br.guaranalabs.leitura_android.dictionary.domain.DictionaryRepository
import br.guaranalabs.leitura_android.highlights.domain.model.PassageLocation
import br.guaranalabs.leitura_android.highlights.domain.repository.HighlightRepository
import br.guaranalabs.leitura_android.reader.domain.model.READER_FONT_SIZES
import br.guaranalabs.leitura_android.reader.domain.model.ReaderSettings
import br.guaranalabs.leitura_android.reader.domain.repository.ReaderSettingsRepository
import br.guaranalabs.leitura_android.vocabulary.domain.language.languageProfileFor
import br.guaranalabs.leitura_android.vocabulary.domain.model.SavedWord
import br.guaranalabs.leitura_android.vocabulary.domain.repository.WordRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "ReaderViewModel"

class ReaderViewModel(
    savedStateHandle: SavedStateHandle,
    private val bookRepository: BookRepository,
    private val settingsRepository: ReaderSettingsRepository,
    private val wordRepository: WordRepository,
    private val dictionaryRepository: DictionaryRepository,
    private val highlightRepository: HighlightRepository,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Route.Reader>()

    /** The open word's dictionary search; tapping another word cancels it. */
    private var lookupJob: Job? = null

    private val _state = MutableStateFlow(ReaderState())
    val state = _state.asStateFlow()

    private val _events = Channel<ReaderEvent>()
    val events = _events.receiveAsFlow()

    init {
        // The saved look (size, font, theme…) is applied before the page shows, and kept in sync.
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                _state.update {
                    it.copy(
                        fontSizeIndex = settings.fontSizeIndex,
                        font = settings.font,
                        themeMode = settings.themeMode,
                        lineSpacing = settings.lineSpacing,
                        margin = settings.margin,
                    )
                }
            }
        }
        viewModelScope.launch {
            highlightRepository.observeHighlights(route.bookId).collect { highlights ->
                _state.update { it.copy(highlights = highlights) }
            }
        }
        viewModelScope.launch {
            settingsRepository.settings.first()
            val book = bookRepository.getBook(route.bookId).firstOrNull()
            if (book == null) {
                Log.d(TAG, "init | Book \"${route.bookId}\" not found")
                _events.send(ReaderEvent.NavigateBack)
                return@launch
            }
            // TODO: Load pages one at a time (plus neighbours) once they come from Room.
            val pages = bookRepository.getPages(book.id)
            val summaries = bookRepository.getPageSummaries(book.id)
            // Out-of-range page numbers go to the nearest valid page.
            val startPage = route.pageNumber.coerceIn(1, pages.size.coerceAtLeast(1))

            // Words can be studied only in languages with a profile (English for now).
            val profile = languageProfileFor(book.language)
            // Loaded before the page shows, so the words don't flash from "new" to their colour.
            val words = if (profile != null) wordRepository.observeWords(book.language).first() else emptyMap()

            _state.update {
                it.copy(
                    isLoading = false,
                    bookTitle = book.title,
                    bookAuthor = book.author,
                    pages = pages,
                    pageSummaries = summaries,
                    currentPage = startPage,
                    wordProfile = profile,
                    words = words,
                )
            }
            bookRepository.saveProgress(book.id, startPage)

            if (profile != null) {
                wordRepository.observeWords(book.language).collect { saved -> _state.update { it.copy(words = saved) } }
            }
        }
    }

    fun onAction(action: ReaderAction) {
        when (action) {
            // With a passage selected, a tap anywhere just drops the selection, like in any Android app.
            ReaderAction.OnPageTapped -> _state.update {
                if (it.selection != null) it.copy(selection = null) else it.copy(isOverlayVisible = !it.isOverlayVisible)
            }

            is ReaderAction.OnPageSettled -> {
                if (action.pageNumber == _state.value.currentPage) return
                Log.d(TAG, "OnPageSettled | Page ${action.pageNumber}")
                // Turning the page means the user is reading: get the bars out of the way.
                _state.update { it.copy(currentPage = action.pageNumber, isOverlayVisible = false, selection = null) }
                saveProgress(action.pageNumber)
            }

            is ReaderAction.OnJumpToPage -> {
                Log.d(TAG, "OnJumpToPage | Page ${action.pageNumber}")
                _state.update { it.copy(currentPage = action.pageNumber, showIndexSheet = false) }
                saveProgress(action.pageNumber)
            }

            ReaderAction.OnBackClicked -> viewModelScope.launch { _events.send(ReaderEvent.NavigateBack) }

            ReaderAction.OnSettingsClicked -> _state.update { it.copy(showSettingsSheet = true) }
            ReaderAction.OnDismissSettings -> _state.update { it.copy(showSettingsSheet = false) }
            // Settings are saved; the screen updates when the saved value comes back.
            ReaderAction.OnFontSizeDecreased -> saveSettings {
                it.copy(fontSizeIndex = (it.fontSizeIndex - 1).coerceAtLeast(0))
            }
            ReaderAction.OnFontSizeIncreased -> saveSettings {
                it.copy(fontSizeIndex = (it.fontSizeIndex + 1).coerceAtMost(READER_FONT_SIZES.lastIndex))
            }
            is ReaderAction.OnFontSelected -> saveSettings { it.copy(font = action.font) }
            is ReaderAction.OnThemeSelected -> saveSettings { it.copy(themeMode = action.mode) }
            is ReaderAction.OnLineSpacingSelected -> saveSettings { it.copy(lineSpacing = action.lineSpacing) }
            is ReaderAction.OnMarginSelected -> saveSettings { it.copy(margin = action.margin) }

            ReaderAction.OnIndexClicked -> _state.update { it.copy(showIndexSheet = true) }
            ReaderAction.OnDismissIndex -> _state.update { it.copy(showIndexSheet = false) }

            is ReaderAction.OnWordClicked -> {
                if (_state.value.selection != null) {
                    _state.update { it.copy(selection = null) }
                    return
                }
                val profile = _state.value.wordProfile ?: return
                val key = profile.normalize(action.text)
                _state.update { it.copy(selectedWord = SelectedWord(text = action.text, key = key), dictionaryLookup = null) }
                lookupJob?.cancel()
                lookupJob = viewModelScope.launch {
                    val lookup = dictionaryRepository.lookUp(profile.language, key)
                    _state.update { it.copy(dictionaryLookup = lookup) }
                }
            }
            is ReaderAction.OnWordStatusSelected -> {
                val current = _state.value
                saveWord(current.selectedSavedWord.copy(status = action.status))
            }
            is ReaderAction.OnWordMeaningSaved -> {
                val current = _state.value
                saveWord(current.selectedSavedWord.copy(meaning = action.meaning.trim().ifEmpty { null }))
                _state.update { it.copy(selectedWord = null) }
            }
            ReaderAction.OnDismissWord -> _state.update { it.copy(selectedWord = null) }

            is ReaderAction.OnSelectionChanged -> {
                val page = _state.value.pages.firstOrNull { it.pageNumber == action.pageNumber } ?: return
                val paragraph = page.paragraphs.getOrNull(action.paragraphIndex) ?: return
                if (action.range.isEmpty() || action.range.last >= paragraph.length) return
                val location = PassageLocation(
                    pageNumber = action.pageNumber,
                    paragraphIndex = action.paragraphIndex,
                    start = action.range.first,
                    end = action.range.last + 1,
                )
                _state.update {
                    it.copy(selection = PassageSelection(location, paragraph.substring(action.range)), selectedWord = null)
                }
            }
            ReaderAction.OnHighlightSelectionClicked -> _state.update {
                if (it.selection != null) it.copy(showHighlightPreview = true) else it
            }
            ReaderAction.OnDismissHighlightPreview -> _state.update { it.copy(showHighlightPreview = false) }
            ReaderAction.OnSaveSelection -> {
                val selection = _state.value.selection ?: return
                _state.update { it.copy(selection = null, showHighlightPreview = false) }
                viewModelScope.launch { highlightRepository.addHighlight(route.bookId, selection.location, selection.text) }
            }
            ReaderAction.OnClearSelection -> _state.update { it.copy(selection = null) }

            is ReaderAction.OnHighlightPressed -> _state.update {
                it.copy(openHighlight = action.highlight, selection = null, selectedWord = null)
            }
            ReaderAction.OnDeleteHighlight -> {
                val highlight = _state.value.openHighlight ?: return
                _state.update { it.copy(openHighlight = null) }
                viewModelScope.launch { highlightRepository.deleteHighlight(highlight.id) }
            }
            ReaderAction.OnDismissHighlight -> _state.update { it.copy(openHighlight = null) }
        }
    }

    /** Saves the open word; the page recolours when the saved words come back from the database. */
    private fun saveWord(word: SavedWord) {
        val state = _state.value
        val selected = state.selectedWord ?: return
        val language = state.wordProfile?.language ?: return
        viewModelScope.launch { wordRepository.saveWord(language, selected.key, word) }
    }

    private fun saveSettings(transform: (ReaderSettings) -> ReaderSettings) {
        viewModelScope.launch { settingsRepository.update(transform) }
    }

    private fun saveProgress(pageNumber: Int) {
        viewModelScope.launch { bookRepository.saveProgress(route.bookId, pageNumber) }
    }
}
