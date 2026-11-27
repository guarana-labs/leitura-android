package br.guaranalabs.leitura_android.import_book.di

import br.guaranalabs.leitura_android.import_book.data.EpubBookReader
import br.guaranalabs.leitura_android.import_book.domain.BookFileReader
import br.guaranalabs.leitura_android.import_book.presentation.import_book.ImportBookViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val importBookModule = module {
    singleOf(::EpubBookReader).bind<BookFileReader>()
    viewModelOf(::ImportBookViewModel)
}
