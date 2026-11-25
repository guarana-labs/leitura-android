package br.guaranalabs.leitura_android.library.presentation.library

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

private const val TAG = "LibraryViewModel"

class LibraryViewModel : ViewModel() {

    private val _state = MutableStateFlow(LibraryState())
    val state = _state.asStateFlow()

    private val _events = Channel<LibraryEvent>()
    val events = _events.receiveAsFlow()

    fun onAction(action: LibraryAction) {
        when (action) {
            LibraryAction.OnImportBookClicked -> {
                Log.d(TAG, "OnImportBookClicked")
                viewModelScope.launch {
                    _events.send(LibraryEvent.Navigate2ImportBook)
                }
            }
        }
    }
}
