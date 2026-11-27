package br.guaranalabs.leitura_android.import_book.data

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Rect
import android.util.Log
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

private const val TAG = "CoverProcessor"

// Same size and quality as the website's covers.
private const val COVER_WIDTH = 600
private const val COVER_HEIGHT = 900
private const val COVER_QUALITY = 85

/** Turns a cover image into the app's format: the largest centred 2:3 area, 600×900, WebP. */
object CoverProcessor {

    /** Writes the prepared cover to [target]. Returns false when the image can't be decoded. */
    fun prepare(bytes: ByteArray, target: File): Boolean {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            Log.d(TAG, "prepare | Not a decodable image")
            return false
        }

        // Decode at a reduced size (powers of two) that is still at least as big as the cover.
        var sampleSize = 1
        while (bounds.outWidth / (sampleSize * 2) >= COVER_WIDTH && bounds.outHeight / (sampleSize * 2) >= COVER_HEIGHT) {
            sampleSize *= 2
        }
        val source = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sampleSize })
            ?: return false

        val crop = centeredCrop(source.width, source.height)
        val cover = Bitmap.createBitmap(COVER_WIDTH, COVER_HEIGHT, Bitmap.Config.ARGB_8888)
        android.graphics.Canvas(cover).drawBitmap(
            source,
            crop,
            Rect(0, 0, COVER_WIDTH, COVER_HEIGHT),
            android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG),
        )
        source.recycle()

        return try {
            target.outputStream().use { cover.compress(Bitmap.CompressFormat.WEBP_LOSSY, COVER_QUALITY, it) }
        } finally {
            cover.recycle()
        }
    }

    /** The largest 2:3 rectangle in the middle of the image. */
    private fun centeredCrop(width: Int, height: Int): Rect {
        val targetRatio = COVER_WIDTH.toFloat() / COVER_HEIGHT
        return if (width.toFloat() / height > targetRatio) {
            val cropWidth = max(1, (height * targetRatio).roundToInt())
            val left = (width - cropWidth) / 2
            Rect(left, 0, left + cropWidth, height)
        } else {
            val cropHeight = max(1, (width / targetRatio).roundToInt())
            val top = (height - cropHeight) / 2
            Rect(0, top, width, top + cropHeight)
        }
    }
}
