package br.guaranalabs.leitura_android.core.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile

/**
 * The app's small settings (reader look, library layout), in one DataStore file. There must be a
 * single instance per file, so it is created once, in Koin.
 */
fun createSettingsDataStore(context: Context): DataStore<Preferences> {
    return PreferenceDataStoreFactory.create(produceFile = { context.preferencesDataStoreFile("settings") })
}

/** The enum constant saved as [name], or [default] when it's missing or unknown to this version. */
inline fun <reified T : Enum<T>> enumOrDefault(name: String?, default: T): T {
    return enumValues<T>().firstOrNull { it.name == name } ?: default
}
