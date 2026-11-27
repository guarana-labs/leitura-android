package br.guaranalabs.leitura_android.reader.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import br.guaranalabs.leitura_android.core.data.local.enumOrDefault
import br.guaranalabs.leitura_android.reader.domain.model.READER_FONT_SIZES
import br.guaranalabs.leitura_android.reader.domain.model.ReaderSettings
import br.guaranalabs.leitura_android.reader.domain.repository.ReaderSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val FONT_SIZE = intPreferencesKey("reader_font_size_index")
private val FONT = stringPreferencesKey("reader_font")
private val THEME = stringPreferencesKey("reader_theme")
private val LINE_SPACING = stringPreferencesKey("reader_line_spacing")
private val MARGIN = stringPreferencesKey("reader_margin")

private val DEFAULTS = ReaderSettings()

/**
 * Reader settings in the app's DataStore. Enums are saved by name; a value this version doesn't
 * know (or one never changed) falls back to the default.
 */
class DataStoreReaderSettingsRepository(
    private val dataStore: DataStore<Preferences>,
) : ReaderSettingsRepository {

    override val settings: Flow<ReaderSettings> = dataStore.data
        .map { it.toReaderSettings() }
        .distinctUntilChanged()

    override suspend fun update(transform: (ReaderSettings) -> ReaderSettings) {
        dataStore.edit { preferences ->
            val updated = transform(preferences.toReaderSettings())
            preferences[FONT_SIZE] = updated.fontSizeIndex
            preferences[FONT] = updated.font.name
            preferences[THEME] = updated.themeMode.name
            preferences[LINE_SPACING] = updated.lineSpacing.name
            preferences[MARGIN] = updated.margin.name
        }
    }

    private fun Preferences.toReaderSettings() = ReaderSettings(
        fontSizeIndex = (this[FONT_SIZE] ?: DEFAULTS.fontSizeIndex).coerceIn(READER_FONT_SIZES.indices),
        font = enumOrDefault(this[FONT], DEFAULTS.font),
        themeMode = enumOrDefault(this[THEME], DEFAULTS.themeMode),
        lineSpacing = enumOrDefault(this[LINE_SPACING], DEFAULTS.lineSpacing),
        margin = enumOrDefault(this[MARGIN], DEFAULTS.margin),
    )
}
