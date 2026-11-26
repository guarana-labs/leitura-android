package br.guaranalabs.leitura_android.core.di

import br.guaranalabs.leitura_android.core.data.mock.MockBookRepository
import br.guaranalabs.leitura_android.core.domain.repository.BookRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val coreModule = module {
    // TODO: Replace with the Room implementation once books are stored on the device.
    singleOf(::MockBookRepository).bind<BookRepository>()
}
