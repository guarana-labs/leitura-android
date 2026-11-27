package br.guaranalabs.leitura_android.reader.di

import br.guaranalabs.leitura_android.reader.data.DataStoreReaderSettingsRepository
import br.guaranalabs.leitura_android.reader.domain.repository.ReaderSettingsRepository
import br.guaranalabs.leitura_android.reader.presentation.reader.ReaderViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val readerModule = module {
    singleOf(::DataStoreReaderSettingsRepository).bind<ReaderSettingsRepository>()
    viewModelOf(::ReaderViewModel)
}
