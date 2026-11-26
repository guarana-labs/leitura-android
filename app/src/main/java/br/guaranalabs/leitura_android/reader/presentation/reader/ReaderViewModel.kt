package br.guaranalabs.leitura_android.reader.presentation.reader

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import br.guaranalabs.leitura_android.core.domain.repository.BookRepository
import br.guaranalabs.leitura_android.core.navigation.Route
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "ReaderViewModel"

class ReaderViewModel(
    savedStateHandle: SavedStateHandle,
    private val bookRepository: BookRepository,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Route.Reader>()

    // TODO: Persist font, size, theme, spacing and margins with DataStore (they are per device, like on the web).
    private val _state = MutableStateFlow(ReaderState())
    val state = _state.asStateFlow()

    private val _events = Channel<ReaderEvent>()
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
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

            _state.update {
                it.copy(
                    isLoading = false,
                    bookTitle = book.title,
                    pages = pages,
                    pageSummaries = summaries,
                    currentPage = startPage,
                )
            }
            bookRepository.saveProgress(book.id, startPage)
        }
    }

    fun onAction(action: ReaderAction) {
        when (action) {
            ReaderAction.OnPageTapped -> _state.update { it.copy(isOverlayVisible = !it.isOverlayVisible) }

            is ReaderAction.OnPageSettled -> {
                if (action.pageNumber == _state.value.currentPage) return
                Log.d(TAG, "OnPageSettled | Page ${action.pageNumber}")
                // Turning the page means the user is reading: get the bars out of the way.
                _state.update { it.copy(currentPage = action.pageNumber, isOverlayVisible = false) }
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
            ReaderAction.OnFontSizeDecreased -> _state.update {
                if (it.canDecreaseFont) it.copy(fontSizeIndex = it.fontSizeIndex - 1) else it
            }
            ReaderAction.OnFontSizeIncreased -> _state.update {
                if (it.canIncreaseFont) it.copy(fontSizeIndex = it.fontSizeIndex + 1) else it
            }
            is ReaderAction.OnFontSelected -> _state.update { it.copy(font = action.font) }
            is ReaderAction.OnThemeSelected -> _state.update { it.copy(themeMode = action.mode) }
            is ReaderAction.OnLineSpacingSelected -> _state.update { it.copy(lineSpacing = action.lineSpacing) }
            is ReaderAction.OnMarginSelected -> _state.update { it.copy(margin = action.margin) }

            ReaderAction.OnIndexClicked -> _state.update { it.copy(showIndexSheet = true) }
            ReaderAction.OnDismissIndex -> _state.update { it.copy(showIndexSheet = false) }
        }
    }

    private fun saveProgress(pageNumber: Int) {
        viewModelScope.launch { bookRepository.saveProgress(route.bookId, pageNumber) }
    }
}
