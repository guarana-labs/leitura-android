package br.guaranalabs.leitura_android

import android.app.Application
import br.guaranalabs.leitura_android.library.di.libraryModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class LeituraApp : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@LeituraApp)
            modules(libraryModule)
        }
    }
}
