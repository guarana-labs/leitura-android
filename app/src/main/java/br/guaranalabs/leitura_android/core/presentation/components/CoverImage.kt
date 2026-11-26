package br.guaranalabs.leitura_android.core.presentation.components

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

// Covers are 600×900 (about 2 MB decoded): a few dozen cover the library grid while scrolling.
private val cache = object : LruCache<String, ImageBitmap>(64 * 1024 * 1024) {
    override fun sizeOf(key: String, value: ImageBitmap): Int = value.width * value.height * 4
}

/**
 * The cover image at [path], decoded off the main thread and cached. Null while loading,
 * when there is no path, or when the file can't be read.
 */
@Composable
fun rememberCoverImage(path: String?): State<ImageBitmap?> {
    val cached = path?.let { cache.get(it) }
    return produceState(initialValue = cached, path) {
        if (path == null || value != null) return@produceState
        value = withContext(Dispatchers.IO) {
            val file = File(path)
            if (!file.exists()) return@withContext null
            BitmapFactory.decodeFile(path)?.asImageBitmap()?.also { cache.put(path, it) }
        }
    }
}
