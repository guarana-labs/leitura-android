package br.guaranalabs.leitura_android.dictionary.data

import android.content.Context
import android.database.DatabaseErrorHandler
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.util.Log
import androidx.core.net.toUri
import br.guaranalabs.leitura_android.core.domain.model.BookLanguage
import br.guaranalabs.leitura_android.core.domain.util.EmptyResult
import br.guaranalabs.leitura_android.core.domain.util.Result
import br.guaranalabs.leitura_android.dictionary.domain.DictionaryError
import br.guaranalabs.leitura_android.dictionary.domain.DictionaryLookup
import br.guaranalabs.leitura_android.dictionary.domain.DictionaryRepository
import br.guaranalabs.leitura_android.dictionary.domain.DictionarySource
import br.guaranalabs.leitura_android.dictionary.domain.InstalledDictionary
import br.guaranalabs.leitura_android.dictionary.domain.PartOfSpeech
import br.guaranalabs.leitura_android.dictionary.domain.lookUpWord
import br.guaranalabs.leitura_android.vocabulary.domain.language.EnglishProfile
import br.guaranalabs.leitura_android.vocabulary.domain.language.LanguageProfile
import br.guaranalabs.leitura_android.vocabulary.domain.language.WordForm
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

private const val TAG = "WikDictRepository"

/**
 * A WikDict SQLite file (download.wikdict.com, e.g. `en-pt.sqlite3`), copied into the app's private
 * storage. WikDict files come without indexes, so one is added on import: without it every lookup
 * would read all ~95,000 rows. Our own tables go inside the copy too: `word_forms` (inflected
 * form → base word, see [lookUpWord]) and `leitura_meta` (bookkeeping).
 */
class WikDictRepository(
    private val context: Context,
) : DictionaryRepository {

    private val directory = File(context.filesDir, "dictionaries")
    private val file = File(directory, "en.sqlite3")
    private val mutex = Mutex()
    private var lookupDb: SQLiteDatabase? = null

    /** The dictionary's words are English (checked on import), so English rules find their base forms. */
    private val profile: LanguageProfile = EnglishProfile

    /** null until read from disk the first time; then whether a dictionary is installed. */
    private val state = MutableStateFlow<Loaded?>(null)

    private data class Loaded(val dictionary: InstalledDictionary?)

    override val installed: Flow<InstalledDictionary?> = state
        .onStart { if (state.value == null) mutex.withLock { state.value = Loaded(readInstalled()) } }
        .filterNotNull()
        .map { it.dictionary }
        .flowOn(Dispatchers.IO)

    override suspend fun install(fileUri: String): EmptyResult<DictionaryError> = withContext(Dispatchers.IO) {
        mutex.withLock {
            directory.mkdirs()
            val temp = File(directory, "import.sqlite3")
            try {
                val input = context.contentResolver.openInputStream(fileUri.toUri())
                    ?: return@withLock Result.Error(DictionaryError.COPY_FAILED)
                input.use { stream -> temp.outputStream().use { stream.copyTo(it) } }

                val error = prepare(temp)
                if (error != null) {
                    temp.delete()
                    return@withLock Result.Error(error)
                }
                closeLookupDatabase()
                if (!temp.renameTo(file)) {
                    file.delete()
                    if (!temp.renameTo(file)) throw IOException("Couldn't move the dictionary into place")
                }
                state.value = Loaded(readInstalled())
                Log.d(TAG, "install | Installed, ${state.value?.dictionary?.wordCount} words")
                Result.Success(Unit)
            } catch (e: IOException) {
                Log.d(TAG, "install | Copy failed: ${e.message}")
                temp.delete()
                Result.Error(DictionaryError.COPY_FAILED)
            } catch (e: SecurityException) {
                Log.d(TAG, "install | No access to the file: ${e.message}")
                temp.delete()
                Result.Error(DictionaryError.COPY_FAILED)
            }
        }
    }

    override suspend fun lookUp(language: BookLanguage, word: String): DictionaryLookup = withContext(Dispatchers.IO) {
        if (language != BookLanguage.EN) return@withContext DictionaryLookup.Unsupported
        mutex.withLock {
            val db = lookupDatabase() ?: return@withLock DictionaryLookup.NotInstalled
            val source = object : DictionarySource {
                override fun entries(word: String) = try {
                    entriesOf(word, rowsFor(db, word))
                } catch (e: SQLiteException) {
                    Log.d(TAG, "lookUp | Entries query failed for \"$word\": ${e.message}")
                    emptyList()
                }

                override fun basesOf(form: String) = try {
                    wordFormsFor(db, form)
                } catch (e: SQLiteException) {
                    Log.d(TAG, "lookUp | Forms query failed for \"$form\": ${e.message}")
                    emptyList()
                }
            }
            DictionaryLookup.Found(lookUpWord(word, source, profile::baseFormCandidates))
        }
    }

    private fun wordFormsFor(db: SQLiteDatabase, form: String): List<WordForm> = db.rawQuery(
        "SELECT base, part_of_speech FROM word_forms WHERE form = ?",
        arrayOf(form),
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                val partOfSpeech = PartOfSpeech.entries.find { it.name == cursor.getString(1) } ?: continue
                add(WordForm(form = form, base = cursor.getString(0), partOfSpeech = partOfSpeech))
            }
        }
    }

    /** Every row for [word], ignoring capitals, strongest sense first. */
    private fun rowsFor(db: SQLiteDatabase, word: String): List<WikDictRow> = db.rawQuery(
        "SELECT written_rep, lexentry, sense, trans_list FROM translation " +
            "WHERE written_rep = ? COLLATE NOCASE ORDER BY score DESC",
        arrayOf(word),
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                add(
                    WikDictRow(
                        writtenRep = cursor.getString(0).orEmpty(),
                        lexentry = cursor.getString(1).orEmpty(),
                        sense = cursor.getString(2).orEmpty(),
                        transList = cursor.getString(3).orEmpty(),
                    ),
                )
            }
        }
    }

    /** The installed file, opened once and kept open for lookups; null when there is none. Call under [mutex]. */
    private fun lookupDatabase(): SQLiteDatabase? {
        lookupDb?.let { return it }
        if (!file.exists()) return null
        return try {
            open(file, writable = false).also { lookupDb = it }
        } catch (e: SQLiteException) {
            Log.d(TAG, "lookupDatabase | Unreadable dictionary: ${e.message}")
            null
        }
    }

    /** Call under [mutex], before the file is replaced or deleted. */
    private fun closeLookupDatabase() {
        lookupDb?.close()
        lookupDb = null
    }

    override suspend fun remove(): Unit = withContext(Dispatchers.IO) {
        mutex.withLock {
            closeLookupDatabase()
            file.delete()
            state.value = Loaded(null)
            Log.d(TAG, "remove | Dictionary removed")
        }
    }

    /**
     * Checks that [candidate] is an English WikDict file and gets it ready for lookups (index,
     * word count). Returns why it can't be used, or null when it's ready.
     */
    private fun prepare(candidate: File): DictionaryError? {
        val database = try {
            open(candidate, writable = true)
        } catch (e: SQLiteException) {
            Log.d(TAG, "prepare | Not a SQLite file: ${e.message}")
            return DictionaryError.NOT_A_DICTIONARY
        }
        return database.use { db ->
            try {
                // Every column the lookups read must be there.
                db.rawQuery("SELECT written_rep, lexentry, sense, trans_list, score FROM translation LIMIT 1", null).close()
            } catch (e: SQLiteException) {
                Log.d(TAG, "prepare | No WikDict translation table: ${e.message}")
                return@use DictionaryError.NOT_A_DICTIONARY
            }
            // WikDict's lexentry starts with the language of the words: "eng/work__Noun__1".
            val isEnglish = db.rawQuery("SELECT 1 FROM translation WHERE lexentry LIKE 'eng/%' LIMIT 1", null)
                .use { it.moveToFirst() }
            if (!isEnglish) return@use DictionaryError.NOT_ENGLISH

            // Words are looked up by their key (lowercase), while WikDict keeps capitals ("English").
            db.execSQL("CREATE INDEX IF NOT EXISTS translation_written_rep ON translation(written_rep COLLATE NOCASE)")
            val wordCount = db.rawQuery("SELECT count(DISTINCT written_rep) FROM translation", null)
                .use { if (it.moveToFirst()) it.getInt(0) else 0 }
            db.execSQL("CREATE TABLE IF NOT EXISTS leitura_meta (key TEXT PRIMARY KEY, value TEXT NOT NULL)")
            db.execSQL("INSERT OR REPLACE INTO leitura_meta (key, value) VALUES ('word_count', ?)", arrayOf(wordCount.toString()))
            buildWordForms(db)
            null
        }
    }

    /**
     * Fills `word_forms` (form → base word) from the language's form list, so "children" finds
     * child. Only pairs whose base word is in this dictionary are kept: the others could never
     * show anything. Takes a few seconds (AGID has 112,000 lines).
     */
    private fun buildWordForms(db: SQLiteDatabase) {
        val asset = profile.wordFormsAsset ?: return
        db.execSQL("DROP TABLE IF EXISTS word_forms")
        db.execSQL(
            "CREATE TABLE word_forms (form TEXT NOT NULL, base TEXT NOT NULL, part_of_speech TEXT NOT NULL, " +
                "PRIMARY KEY (form, base, part_of_speech)) WITHOUT ROWID",
        )
        db.beginTransaction()
        try {
            val insert = db.compileStatement("INSERT OR IGNORE INTO word_forms (form, base, part_of_speech) VALUES (?, ?, ?)")
            context.assets.open(asset).bufferedReader().useLines { lines ->
                lines.flatMap { profile.parseWordForms(it) }.forEach { form ->
                    insert.bindString(1, form.form)
                    insert.bindString(2, form.base)
                    insert.bindString(3, form.partOfSpeech.name)
                    insert.executeInsert()
                }
            }
            db.execSQL(
                "DELETE FROM word_forms WHERE NOT EXISTS " +
                    "(SELECT 1 FROM translation WHERE written_rep = word_forms.base COLLATE NOCASE)",
            )
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        val count = db.rawQuery("SELECT count(*) FROM word_forms", null).use { if (it.moveToFirst()) it.getInt(0) else 0 }
        Log.d(TAG, "buildWordForms | $count forms")
    }

    private fun readInstalled(): InstalledDictionary? {
        if (!file.exists()) return null
        return try {
            open(file, writable = false).use { db ->
                val wordCount = db.rawQuery("SELECT value FROM leitura_meta WHERE key = 'word_count'", null)
                    .use { if (it.moveToFirst()) it.getString(0).toIntOrNull() ?: 0 else 0 }
                InstalledDictionary(wordCount)
            }
        } catch (e: SQLiteException) {
            Log.d(TAG, "readInstalled | Unreadable dictionary: ${e.message}")
            null
        }
    }

    /**
     * Opens a dictionary file. The error handler does nothing on purpose: Android's default one
     * deletes a file it thinks is corrupt, and a wrong file the user picked shouldn't vanish.
     */
    private fun open(file: File, writable: Boolean): SQLiteDatabase = SQLiteDatabase.openDatabase(
        file.path,
        null,
        if (writable) SQLiteDatabase.OPEN_READWRITE else SQLiteDatabase.OPEN_READONLY,
        DatabaseErrorHandler { },
    )
}
