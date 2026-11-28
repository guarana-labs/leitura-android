package br.guaranalabs.leitura_android.vocabulary.di

import br.guaranalabs.leitura_android.core.data.local.LeituraDatabase
import br.guaranalabs.leitura_android.vocabulary.data.RoomWordRepository
import br.guaranalabs.leitura_android.vocabulary.domain.repository.WordRepository
import br.guaranalabs.leitura_android.vocabulary.presentation.words.WordsViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val vocabularyModule = module {
    single { get<LeituraDatabase>().wordDao }
    singleOf(::RoomWordRepository).bind<WordRepository>()
    viewModelOf(::WordsViewModel)
}
