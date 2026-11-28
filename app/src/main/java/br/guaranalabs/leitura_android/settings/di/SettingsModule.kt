package br.guaranalabs.leitura_android.settings.di

import br.guaranalabs.leitura_android.settings.presentation.settings.SettingsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val settingsModule = module {
    viewModelOf(::SettingsViewModel)
}
