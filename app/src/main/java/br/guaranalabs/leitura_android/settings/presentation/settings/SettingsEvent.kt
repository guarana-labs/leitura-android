package br.guaranalabs.leitura_android.settings.presentation.settings

import br.guaranalabs.leitura_android.dictionary.domain.DictionaryError

sealed interface SettingsEvent {
    data object ShowDictionaryInstalled : SettingsEvent
    data class ShowDictionaryError(val error: DictionaryError) : SettingsEvent
}
