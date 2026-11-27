package br.guaranalabs.leitura_android.library.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import br.guaranalabs.leitura_android.core.data.local.enumOrDefault
import br.guaranalabs.leitura_android.library.domain.LibrarySettingsRepository
import br.guaranalabs.leitura_android.library.domain.LibraryViewMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val VIEW_MODE = stringPreferencesKey("library_view_mode")

class DataStoreLibrarySettingsRepository(
    private val dataStore: DataStore<Preferences>,
) : LibrarySettingsRepository {

    override val viewMode: Flow<LibraryViewMode> = dataStore.data
        .map { enumOrDefault(it[VIEW_MODE], LibraryViewMode.GRID) }
        .distinctUntilChanged()

    override suspend fun setViewMode(viewMode: LibraryViewMode) {
        dataStore.edit { it[VIEW_MODE] = viewMode.name }
    }
}
