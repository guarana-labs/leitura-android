package br.guaranalabs.leitura_android.library.di

import br.guaranalabs.leitura_android.library.presentation.library.LibraryViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val libraryModule = module {
    viewModelOf(::LibraryViewModel)
}
