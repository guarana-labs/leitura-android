package br.guaranalabs.leitura_android.core.di

import androidx.room.Room
import br.guaranalabs.leitura_android.core.data.local.BookFileStorage
import br.guaranalabs.leitura_android.core.data.local.LeituraDatabase
import br.guaranalabs.leitura_android.core.data.local.createSettingsDataStore
import br.guaranalabs.leitura_android.core.data.repository.RoomBookRepository
import br.guaranalabs.leitura_android.core.domain.repository.BookRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val coreModule = module {
    single {
        Room.databaseBuilder(androidContext(), LeituraDatabase::class.java, LeituraDatabase.NAME).build()
    }
    single { get<LeituraDatabase>().bookDao }
    single { createSettingsDataStore(androidContext()) }
    singleOf(::BookFileStorage)
    singleOf(::RoomBookRepository).bind<BookRepository>()
}
