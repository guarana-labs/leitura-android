package br.guaranalabs.leitura_android.library.presentation.edit_book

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

private const val TAG = "EditBookViewModel"

class EditBookViewModel(
    savedStateHandle: SavedStateHandle,
    private val bookRepository: BookRepository,
) : ViewModel() {

    private val bookId = savedStateHandle.toRoute<Route.EditBook>().bookId

    private val _state = MutableStateFlow(EditBookState())
    val state = _state.asStateFlow()

    private val _events = Channel<EditBookEvent>()
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            val book = bookRepository.getBook(bookId).firstOrNull()
            if (book == null) {
                Log.d(TAG, "init | Book \"$bookId\" not found")
                _events.send(EditBookEvent.NavigateBack)
                return@launch
            }
            _state.update {
                it.copy(
                    isLoading = false,
                    title = book.title,
                    author = book.author.orEmpty(),
                    language = book.language,
                    description = book.description.orEmpty(),
                )
            }
        }
    }

    fun onAction(action: EditBookAction) {
        when (action) {
            is EditBookAction.OnTitleChanged -> _state.update { it.copy(title = action.title) }
            is EditBookAction.OnAuthorChanged -> _state.update { it.copy(author = action.author) }
            is EditBookAction.OnLanguageChanged -> _state.update { it.copy(language = action.language) }
            is EditBookAction.OnDescriptionChanged -> _state.update { it.copy(description = action.description) }

            EditBookAction.OnSaveClicked -> {
                val state = _state.value
                if (state.title.isBlank()) {
                    _state.update { it.copy(showErrors = true) }
                    return
                }
                Log.d(TAG, "OnSaveClicked | Saving \"${state.title}\"")
                _state.update { it.copy(isSaving = true) }
                viewModelScope.launch {
                    bookRepository.updateBook(
                        bookId = bookId,
                        title = state.title.trim(),
                        author = state.author.trim().ifEmpty { null },
                        description = state.description.trim().ifEmpty { null },
                        language = state.language,
                    )
                    _events.send(EditBookEvent.NavigateBack)
                }
            }

            EditBookAction.OnBackClicked -> {
                viewModelScope.launch { _events.send(EditBookEvent.NavigateBack) }
            }
        }
    }
}
