package br.guaranalabs.leitura_android.reader.domain.repository

import br.guaranalabs.leitura_android.reader.domain.model.ReaderSettings
import kotlinx.coroutines.flow.Flow

/** The reader's look (text size, font, theme, spacing, margins), remembered between sessions. */
interface ReaderSettingsRepository {
    val settings: Flow<ReaderSettings>

    /** Changes some settings, keeping the others as they are. */
    suspend fun update(transform: (ReaderSettings) -> ReaderSettings)
}
