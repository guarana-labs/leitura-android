package br.guaranalabs.leitura_android.vocabulary.data

import android.util.Log
import br.guaranalabs.leitura_android.core.data.local.WordDao
import br.guaranalabs.leitura_android.core.data.local.WordEntity
import br.guaranalabs.leitura_android.core.domain.model.BookLanguage
import br.guaranalabs.leitura_android.vocabulary.domain.model.SavedWord
import br.guaranalabs.leitura_android.vocabulary.domain.model.WordEntry
import br.guaranalabs.leitura_android.vocabulary.domain.model.WordStatus
import br.guaranalabs.leitura_android.vocabulary.domain.repository.WordRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val TAG = "RoomWordRepository"
private const val MAX_MEANING_LENGTH = 2000

class RoomWordRepository(
    private val wordDao: WordDao,
) : WordRepository {

    override fun observeWords(language: BookLanguage): Flow<Map<String, SavedWord>> {
        return wordDao.observeWords(language.code).map { words ->
            words.associate { it.word to SavedWord(WordStatus.fromCode(it.status), it.meaning) }
        }
    }

    override fun observeAllWords(): Flow<List<WordEntry>> {
        return wordDao.observeAllWords().map { words ->
            words.map {
                WordEntry(
                    language = BookLanguage.fromCode(it.language),
                    word = it.word,
                    saved = SavedWord(WordStatus.fromCode(it.status), it.meaning),
                    updatedAt = it.updatedAt,
                )
            }
        }
    }

    override suspend fun saveWord(language: BookLanguage, key: String, word: SavedWord) {
        Log.d(TAG, "saveWord | \"$key\" (${language.code}) → ${word.status.code}")
        val now = System.currentTimeMillis()
        val createdAt = wordDao.getWord(language.code, key)?.createdAt ?: now
        wordDao.upsert(
            WordEntity(
                language = language.code,
                word = key,
                status = word.status.code,
                meaning = word.meaning?.trim()?.take(MAX_MEANING_LENGTH)?.ifEmpty { null },
                createdAt = createdAt,
                updatedAt = now,
            ),
        )
    }
}
