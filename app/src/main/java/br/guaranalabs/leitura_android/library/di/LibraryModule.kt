package br.guaranalabs.leitura_android.library.di

import br.guaranalabs.leitura_android.library.data.DataStoreLibrarySettingsRepository
import br.guaranalabs.leitura_android.library.domain.LibrarySettingsRepository
import br.guaranalabs.leitura_android.library.presentation.book_detail.BookDetailViewModel
import br.guaranalabs.leitura_android.library.presentation.edit_book.EditBookViewModel
import br.guaranalabs.leitura_android.library.presentation.library.LibraryViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val libraryModule = module {
    singleOf(::DataStoreLibrarySettingsRepository).bind<LibrarySettingsRepository>()
    viewModelOf(::LibraryViewModel)
    viewModelOf(::BookDetailViewModel)
    viewModelOf(::EditBookViewModel)
}
