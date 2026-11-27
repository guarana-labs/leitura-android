package br.guaranalabs.leitura_android.core.data.local

import android.content.Context
import android.util.Log
import java.io.File

private const val TAG = "BookFileStorage"

/**
 * A book's files (cover and images), kept in the app's private storage, never in the database:
 * `books/<id>/cover.webp` and `books/<id>/images/<n>.<ext>`.
 * Paths given out are relative to the files folder, so they survive a backup restore.
 */
class BookFileStorage(context: Context) {

    private val filesDir = context.filesDir

    /** Copies a prepared cover into place. Null when it couldn't be copied (the generated cover is used). */
    fun saveCover(bookId: String, sourcePath: String): String? {
        return copy(sourcePath, "${folder(bookId)}/cover.webp")
    }

    /** Copies a prepared image into place, keeping its extension. Null when it couldn't be copied. */
    fun saveImage(bookId: String, number: Int, sourcePath: String): String? {
        val extension = sourcePath.substringAfterLast('.', missingDelimiterValue = "webp")
        return copy(sourcePath, "${folder(bookId)}/images/$number.$extension")
    }

    /** Removes every file of the book. [coverPath] covers books imported before covers moved into its folder. */
    fun deleteBook(bookId: String, coverPath: String?) {
        coverPath?.let { File(filesDir, it).delete() }
        File(filesDir, folder(bookId)).deleteRecursively()
    }

    fun absolutePath(relativePath: String): String = File(filesDir, relativePath).absolutePath

    private fun folder(bookId: String) = "books/$bookId"

    private fun copy(sourcePath: String, relativePath: String): String? {
        return try {
            File(sourcePath).copyTo(File(filesDir, relativePath), overwrite = true)
            relativePath
        } catch (e: Exception) {
            Log.d(TAG, "copy | \"$relativePath\" not saved: ${e.message}")
            null
        }
    }
}
