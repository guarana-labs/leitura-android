package br.guaranalabs.leitura_android.core.data.local

import android.content.Context
import android.util.Log
import java.io.File

private const val TAG = "CoverStorage"
private const val COVERS_FOLDER = "covers"

/** Book covers, kept as files in the app's private storage (never in the database). */
class CoverStorage(context: Context) {

    private val filesDir = context.filesDir

    /** Copies a prepared cover into place and returns its path relative to the files folder. */
    fun save(bookId: String, sourcePath: String): String? {
        return try {
            val relativePath = "$COVERS_FOLDER/$bookId.webp"
            File(sourcePath).copyTo(File(filesDir, relativePath), overwrite = true)
            relativePath
        } catch (e: Exception) {
            // A book without a cover is fine: the generated one is shown instead.
            Log.d(TAG, "save | Cover of \"$bookId\" not saved: ${e.message}")
            null
        }
    }

    fun delete(relativePath: String) {
        File(filesDir, relativePath).delete()
    }

    fun absolutePath(relativePath: String): String = File(filesDir, relativePath).absolutePath
}
