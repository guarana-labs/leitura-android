package br.guaranalabs.leitura_android.reader.di

import br.guaranalabs.leitura_android.reader.presentation.reader.ReaderViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val readerModule = module {
    viewModelOf(::ReaderViewModel)
}
