package br.guaranalabs.leitura_android.highlights.di

import br.guaranalabs.leitura_android.core.data.local.LeituraDatabase
import br.guaranalabs.leitura_android.highlights.data.RoomHighlightRepository
import br.guaranalabs.leitura_android.highlights.domain.repository.HighlightRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val highlightsModule = module {
    single { get<LeituraDatabase>().highlightDao }
    singleOf(::RoomHighlightRepository).bind<HighlightRepository>()
}
