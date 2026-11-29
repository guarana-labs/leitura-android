package br.guaranalabs.leitura_android.core.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HighlightDao {

    /** In reading order. */
    @Query("SELECT * FROM highlights WHERE bookId = :bookId ORDER BY pageNumber, paragraphIndex, start")
    fun observeHighlights(bookId: String): Flow<List<HighlightEntity>>

    @Insert
    suspend fun insert(highlight: HighlightEntity): Long

    @Query("DELETE FROM highlights WHERE id = :id")
    suspend fun delete(id: Long)
}
