package br.guaranalabs.leitura_android.dictionary.di

import br.guaranalabs.leitura_android.dictionary.data.WikDictRepository
import br.guaranalabs.leitura_android.dictionary.domain.DictionaryRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val dictionaryModule = module {
    singleOf(::WikDictRepository).bind<DictionaryRepository>()
}
