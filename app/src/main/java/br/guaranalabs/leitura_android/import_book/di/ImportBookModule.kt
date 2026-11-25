package br.guaranalabs.leitura_android.import_book.di

import br.guaranalabs.leitura_android.import_book.presentation.import_book.ImportBookViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val importBookModule = module {
    viewModelOf(::ImportBookViewModel)
}
