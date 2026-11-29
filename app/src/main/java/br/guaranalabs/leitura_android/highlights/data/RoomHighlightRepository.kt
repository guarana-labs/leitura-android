package br.guaranalabs.leitura_android.highlights.data

import android.util.Log
import br.guaranalabs.leitura_android.core.data.local.HighlightDao
import br.guaranalabs.leitura_android.core.data.local.HighlightEntity
import br.guaranalabs.leitura_android.highlights.domain.model.Highlight
import br.guaranalabs.leitura_android.highlights.domain.model.PassageLocation
import br.guaranalabs.leitura_android.highlights.domain.repository.HighlightRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val TAG = "RoomHighlightRepository"

class RoomHighlightRepository(
    private val highlightDao: HighlightDao,
) : HighlightRepository {

    override fun observeHighlights(bookId: String): Flow<List<Highlight>> {
        return highlightDao.observeHighlights(bookId).map { rows ->
            rows.map {
                Highlight(
                    id = it.id,
                    location = PassageLocation(it.pageNumber, it.paragraphIndex, it.start, it.end),
                    text = it.text,
                    createdAt = it.createdAt,
                )
            }
        }
    }

    override suspend fun addHighlight(bookId: String, location: PassageLocation, text: String) {
        Log.d(TAG, "addHighlight | Book $bookId, page ${location.pageNumber}, ${text.length} chars")
        highlightDao.insert(
            HighlightEntity(
                bookId = bookId,
                pageNumber = location.pageNumber,
                paragraphIndex = location.paragraphIndex,
                start = location.start,
                end = location.end,
                text = text,
                createdAt = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun deleteHighlight(id: Long) {
        Log.d(TAG, "deleteHighlight | $id")
        highlightDao.delete(id)
    }
}
