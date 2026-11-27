package br.guaranalabs.leitura_android.library.domain

import kotlinx.coroutines.flow.Flow

/** How the library shows its books. */
enum class LibraryViewMode { GRID, LIST }

/** The library's layout, remembered between sessions. */
interface LibrarySettingsRepository {
    val viewMode: Flow<LibraryViewMode>

    suspend fun setViewMode(viewMode: LibraryViewMode)
}
