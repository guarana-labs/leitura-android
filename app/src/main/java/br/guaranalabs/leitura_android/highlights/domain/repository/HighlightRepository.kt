package br.guaranalabs.leitura_android.highlights.domain.repository

import br.guaranalabs.leitura_android.highlights.domain.model.Highlight
import br.guaranalabs.leitura_android.highlights.domain.model.PassageLocation
import kotlinx.coroutines.flow.Flow

interface HighlightRepository {
    /** The book's highlights in reading order. */
    fun observeHighlights(bookId: String): Flow<List<Highlight>>

    suspend fun addHighlight(bookId: String, location: PassageLocation, text: String)

    suspend fun deleteHighlight(id: Long)
}
