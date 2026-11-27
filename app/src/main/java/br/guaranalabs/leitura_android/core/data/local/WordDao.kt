package br.guaranalabs.leitura_android.core.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {

    @Query("SELECT * FROM words WHERE language = :language")
    fun observeWords(language: String): Flow<List<WordEntity>>

    @Query("SELECT * FROM words ORDER BY updatedAt DESC")
    fun observeAllWords(): Flow<List<WordEntity>>

    @Query("SELECT * FROM words WHERE language = :language AND word = :word")
    suspend fun getWord(language: String, word: String): WordEntity?

    @Upsert
    suspend fun upsert(word: WordEntity)
}
