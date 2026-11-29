package br.guaranalabs.leitura_android

import android.app.Application
import br.guaranalabs.leitura_android.core.di.coreModule
import br.guaranalabs.leitura_android.dictionary.di.dictionaryModule
import br.guaranalabs.leitura_android.highlights.di.highlightsModule
import br.guaranalabs.leitura_android.import_book.di.importBookModule
import br.guaranalabs.leitura_android.library.di.libraryModule
import br.guaranalabs.leitura_android.reader.di.readerModule
import br.guaranalabs.leitura_android.settings.di.settingsModule
import br.guaranalabs.leitura_android.vocabulary.di.vocabularyModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class LeituraApp : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@LeituraApp)
            modules(
                coreModule,
                libraryModule,
                importBookModule,
                readerModule,
                vocabularyModule,
                dictionaryModule,
                highlightsModule,
                settingsModule,
            )
        }
    }
}
