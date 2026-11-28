package br.guaranalabs.leitura_android.core.presentation.components

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

// Covers (600×900, about 2 MB decoded) and book images (up to 1200 px wide): enough for the
// library grid and the pages around the one being read.
private val cache = object : LruCache<String, ImageBitmap>(64 * 1024 * 1024) {
    override fun sizeOf(key: String, value: ImageBitmap): Int = value.width * value.height * 4
}

/** Where an image file stands: still decoding, ready, or not there at all. */
sealed interface LocalImage {
    data object Loading : LocalImage
    data class Loaded(val bitmap: ImageBitmap) : LocalImage
    /** No path, or a file that is missing or can't be read. */
    data object Unavailable : LocalImage
}

/**
 * The image file at [path] (a cover or a book image), decoded off the main thread and cached.
 * Callers can tell "still loading" (show a placeholder) from "there is no image" (show a fallback).
 */
@Composable
fun rememberLocalImageState(path: String?): State<LocalImage> {
    val cached = path?.let { cache.get(it) }
    val initial = when {
        path == null -> LocalImage.Unavailable
        cached != null -> LocalImage.Loaded(cached)
        else -> LocalImage.Loading
    }
    return produceState(initialValue = initial, path) {
        if (path == null) {
            value = LocalImage.Unavailable
            return@produceState
        }
        cache.get(path)?.let {
            value = LocalImage.Loaded(it)
            return@produceState
        }
        value = LocalImage.Loading
        val bitmap = withContext(Dispatchers.IO) {
            if (!File(path).exists()) return@withContext null
            BitmapFactory.decodeFile(path)?.asImageBitmap()?.also { cache.put(path, it) }
        }
        value = bitmap?.let { LocalImage.Loaded(it) } ?: LocalImage.Unavailable
    }
}

/**
 * The image file at [path], or null while loading, when there is no path, or when the file can't
 * be read. Use [rememberLocalImageState] to tell those apart.
 */
@Composable
fun rememberLocalImage(path: String?): State<ImageBitmap?> {
    val state = rememberLocalImageState(path)
    return remember(state) { derivedStateOf { (state.value as? LocalImage.Loaded)?.bitmap } }
}
