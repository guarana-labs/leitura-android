package br.guaranalabs.leitura_android.settings.presentation.settings

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.guaranalabs.leitura_android.core.domain.util.onError
import br.guaranalabs.leitura_android.core.domain.util.onSuccess
import br.guaranalabs.leitura_android.dictionary.domain.DictionaryRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "SettingsViewModel"

class SettingsViewModel(
    private val dictionaryRepository: DictionaryRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state = _state.asStateFlow()

    private val _events = Channel<SettingsEvent>()
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            dictionaryRepository.installed.collect { dictionary ->
                _state.update { it.copy(isLoading = false, dictionary = dictionary) }
            }
        }
    }

    fun onAction(action: SettingsAction) {
        when (action) {
            SettingsAction.OnImportDictionaryClicked -> Unit // The screen opens the file picker.

            is SettingsAction.OnDictionaryFileSelected -> {
                if (_state.value.isInstallingDictionary) return
                Log.d(TAG, "OnDictionaryFileSelected | Installing")
                _state.update { it.copy(isInstallingDictionary = true) }
                viewModelScope.launch {
                    dictionaryRepository.install(action.uri)
                        .onSuccess { _events.send(SettingsEvent.ShowDictionaryInstalled) }
                        .onError { _events.send(SettingsEvent.ShowDictionaryError(it)) }
                    _state.update { it.copy(isInstallingDictionary = false) }
                }
            }

            SettingsAction.OnRemoveDictionaryClicked -> _state.update { it.copy(showRemoveDictionaryDialog = true) }
            SettingsAction.OnDismissRemoveDictionary -> _state.update { it.copy(showRemoveDictionaryDialog = false) }
            SettingsAction.OnRemoveDictionaryConfirmed -> {
                _state.update { it.copy(showRemoveDictionaryDialog = false) }
                viewModelScope.launch { dictionaryRepository.remove() }
            }
        }
    }
}
