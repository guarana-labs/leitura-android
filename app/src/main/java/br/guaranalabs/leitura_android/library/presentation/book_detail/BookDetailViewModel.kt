package br.guaranalabs.leitura_android.library.presentation.book_detail

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import br.guaranalabs.leitura_android.core.domain.repository.BookRepository
import br.guaranalabs.leitura_android.core.navigation.Route
import br.guaranalabs.leitura_android.highlights.domain.repository.HighlightRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "BookDetailViewModel"

class BookDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val bookRepository: BookRepository,
    private val highlightRepository: HighlightRepository,
) : ViewModel() {

    private val bookId = savedStateHandle.toRoute<Route.BookDetail>().bookId

    private val _state = MutableStateFlow(BookDetailState())
    val state = _state.asStateFlow()

    private val _events = Channel<BookDetailEvent>()
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            val pages = bookRepository.getPageSummaries(bookId)
            _state.update { it.copy(pages = pages) }
        }
        viewModelScope.launch {
            // Keeps the progress and details up to date when coming back from the reader or the edit screen.
            bookRepository.getBook(bookId).collect { book ->
                _state.update { it.copy(book = book, isLoading = false) }
            }
        }
        viewModelScope.launch {
            highlightRepository.observeHighlights(bookId).collect { highlights ->
                _state.update { it.copy(highlights = highlights) }
            }
        }
    }

    fun onAction(action: BookDetailAction) {
        when (action) {
            BookDetailAction.OnBackClicked -> send(BookDetailEvent.NavigateBack)

            BookDetailAction.OnReadClicked -> {
                val book = _state.value.book ?: return
                Log.d(TAG, "OnReadClicked | \"${book.title}\" at page ${book.currentPage}")
                send(BookDetailEvent.Navigate2Reader(book.id, book.currentPage ?: 1))
            }

            is BookDetailAction.OnPageClicked -> {
                Log.d(TAG, "OnPageClicked | Page ${action.pageNumber}")
                send(BookDetailEvent.Navigate2Reader(bookId, action.pageNumber))
            }

            BookDetailAction.OnEditClicked -> send(BookDetailEvent.Navigate2EditBook(bookId))

            is BookDetailAction.OnTabSelected -> _state.update { it.copy(selectedTab = action.tab) }

            is BookDetailAction.OnHighlightClicked -> {
                Log.d(TAG, "OnHighlightClicked | Page ${action.pageNumber}")
                send(BookDetailEvent.Navigate2Reader(bookId, action.pageNumber))
            }
            // The list updates when the highlights come back from the database.
            is BookDetailAction.OnDeleteHighlight -> viewModelScope.launch {
                highlightRepository.deleteHighlight(action.id)
            }

            BookDetailAction.OnDeleteClicked -> _state.update { it.copy(showDeleteDialog = true) }
            BookDetailAction.OnDismissDelete -> _state.update { it.copy(showDeleteDialog = false) }
            BookDetailAction.OnConfirmDelete -> {
                Log.d(TAG, "OnConfirmDelete | Book \"$bookId\"")
                _state.update { it.copy(showDeleteDialog = false) }
                viewModelScope.launch {
                    // Leave first, so the screen never shows "book not found" for a split second.
                    _events.send(BookDetailEvent.NavigateBack)
                    bookRepository.deleteBook(bookId)
                }
            }
        }
    }

    private fun send(event: BookDetailEvent) {
        viewModelScope.launch { _events.send(event) }
    }
}
