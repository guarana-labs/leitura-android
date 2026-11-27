package br.guaranalabs.leitura_android.library.presentation.library

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.guaranalabs.leitura_android.core.domain.repository.BookRepository
import br.guaranalabs.leitura_android.library.domain.LibrarySettingsRepository
import br.guaranalabs.leitura_android.library.domain.LibraryViewMode
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "LibraryViewModel"

class LibraryViewModel(
    private val bookRepository: BookRepository,
    private val settingsRepository: LibrarySettingsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(LibraryState())
    val state = _state.asStateFlow()

    private val _events = Channel<LibraryEvent>()
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            settingsRepository.viewMode.collect { viewMode -> _state.update { it.copy(viewMode = viewMode) } }
        }
        viewModelScope.launch {
            bookRepository.getBooks().collect { books ->
                // Most recently added first, like the web library.
                _state.update { it.copy(books = books.sortedByDescending { book -> book.createdAt }, isLoading = false) }
            }
        }
    }

    fun onAction(action: LibraryAction) {
        when (action) {
            is LibraryAction.OnBookClicked -> {
                Log.d(TAG, "OnBookClicked | \"${action.book.title}\"")
                send(LibraryEvent.Navigate2BookDetail(action.book.id))
            }

            is LibraryAction.OnBookLongPressed -> {
                _state.update { it.copy(selectedBook = action.book) }
            }
            LibraryAction.OnDismissBookActions -> {
                _state.update { it.copy(selectedBook = null) }
            }

            is LibraryAction.OnReadClicked -> {
                Log.d(TAG, "OnReadClicked | \"${action.book.title}\" at page ${action.book.currentPage}")
                _state.update { it.copy(selectedBook = null) }
                send(LibraryEvent.Navigate2Reader(action.book.id, action.book.currentPage ?: 1))
            }

            is LibraryAction.OnEditClicked -> {
                _state.update { it.copy(selectedBook = null) }
                send(LibraryEvent.Navigate2EditBook(action.book.id))
            }

            is LibraryAction.OnDeleteClicked -> {
                _state.update { it.copy(selectedBook = null, bookToDelete = action.book) }
            }
            LibraryAction.OnConfirmDelete -> {
                val book = _state.value.bookToDelete ?: return
                Log.d(TAG, "OnConfirmDelete | \"${book.title}\"")
                _state.update { it.copy(bookToDelete = null) }
                viewModelScope.launch {
                    bookRepository.deleteBook(book.id)
                    _events.send(LibraryEvent.ShowBookDeleted(book.title))
                }
            }
            LibraryAction.OnDismissDelete -> {
                _state.update { it.copy(bookToDelete = null) }
            }

            LibraryAction.OnViewModeToggled -> {
                val next = if (_state.value.viewMode == LibraryViewMode.GRID) LibraryViewMode.LIST else LibraryViewMode.GRID
                // Saved; the screen switches when the saved value comes back.
                viewModelScope.launch { settingsRepository.setViewMode(next) }
            }

            is LibraryAction.OnSearchQueryChanged -> {
                _state.update { it.copy(searchQuery = action.query) }
            }

            LibraryAction.OnImportClicked -> send(LibraryEvent.Navigate2ImportBook)
        }
    }

    private fun send(event: LibraryEvent) {
        viewModelScope.launch { _events.send(event) }
    }
}
