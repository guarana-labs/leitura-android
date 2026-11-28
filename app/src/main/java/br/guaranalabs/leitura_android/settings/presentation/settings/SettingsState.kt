package br.guaranalabs.leitura_android.settings.presentation.settings

import br.guaranalabs.leitura_android.dictionary.domain.InstalledDictionary

data class SettingsState(
    val isLoading: Boolean = true,
    /** The installed dictionary; null when there is none. */
    val dictionary: InstalledDictionary? = null,
    /** A dictionary file is being copied and indexed (takes a few seconds). */
    val isInstallingDictionary: Boolean = false,
    val showRemoveDictionaryDialog: Boolean = false,
)
