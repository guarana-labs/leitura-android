package br.guaranalabs.leitura_android.library.di

import br.guaranalabs.leitura_android.library.presentation.book_detail.BookDetailViewModel
import br.guaranalabs.leitura_android.library.presentation.edit_book.EditBookViewModel
import br.guaranalabs.leitura_android.library.presentation.library.LibraryViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val libraryModule = module {
    viewModelOf(::LibraryViewModel)
    viewModelOf(::BookDetailViewModel)
    viewModelOf(::EditBookViewModel)
}
