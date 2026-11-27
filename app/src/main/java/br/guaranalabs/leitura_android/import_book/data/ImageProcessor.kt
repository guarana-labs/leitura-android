package br.guaranalabs.leitura_android.import_book.data

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.roundToInt

private const val TAG = "ImageProcessor"

// Same limits as the website: wide enough for any phone or tablet column.
private const val MAX_WIDTH = 1200
private const val QUALITY = 85

// Formats that can be kept as they are, when already small enough.
private val KEEPABLE_TYPES = setOf("image/jpeg", "image/png", "image/webp")

/** A book image ready to be shown: its file and size in pixels. */
data class PreparedImage(val path: String, val width: Int, val height: Int)

/** Prepares the images inside a book: at most 1200 px wide, as WebP unless the original is smaller. */
object ImageProcessor {

    /**
     * Writes the image to [folder] as "[name].<extension>".
     * Returns null when Android can't decode it (SVG, for example): such images are left out.
     */
    fun prepare(bytes: ByteArray, folder: File, name: String): PreparedImage? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val width = bounds.outWidth
        val height = bounds.outHeight
        if (width <= 0 || height <= 0) {
            Log.d(TAG, "prepare | \"$name\" is not a decodable image")
            return null
        }

        val targetWidth = minOf(width, MAX_WIDTH)
        val targetHeight = (height * targetWidth.toFloat() / width).roundToInt().coerceAtLeast(1)

        // Decode at a reduced size (powers of two) that is still at least as big as the target.
        var sampleSize = 1
        while (width / (sampleSize * 2) >= targetWidth) sampleSize *= 2
        val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sampleSize })
            ?: return null
        val scaled = if (decoded.width == targetWidth) decoded else Bitmap.createScaledBitmap(decoded, targetWidth, targetHeight, true)
        val webp = ByteArrayOutputStream().also { scaled.compress(Bitmap.CompressFormat.WEBP_LOSSY, QUALITY, it) }.toByteArray()
        if (scaled !== decoded) scaled.recycle()
        decoded.recycle()

        // A small JPEG or PNG is often lighter (and sharper) as it is.
        val keepOriginal = bounds.outMimeType in KEEPABLE_TYPES && width <= MAX_WIDTH && bytes.size <= webp.size
        val extension = if (keepOriginal) extensionOf(bounds.outMimeType) else "webp"
        val file = File(folder, "$name.$extension")
        file.writeBytes(if (keepOriginal) bytes else webp)

        return PreparedImage(path = file.absolutePath, width = targetWidth, height = targetHeight)
    }

    private fun extensionOf(mimeType: String?): String = when (mimeType) {
        "image/png" -> "png"
        "image/webp" -> "webp"
        else -> "jpg"
    }
}
