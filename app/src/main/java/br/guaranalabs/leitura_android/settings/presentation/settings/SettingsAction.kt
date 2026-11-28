package br.guaranalabs.leitura_android.settings.presentation.settings

sealed interface SettingsAction {
    /** Opens the system file picker (handled by the screen). */
    data object OnImportDictionaryClicked : SettingsAction
    data class OnDictionaryFileSelected(val uri: String) : SettingsAction
    data object OnRemoveDictionaryClicked : SettingsAction
    data object OnRemoveDictionaryConfirmed : SettingsAction
    data object OnDismissRemoveDictionary : SettingsAction
}
