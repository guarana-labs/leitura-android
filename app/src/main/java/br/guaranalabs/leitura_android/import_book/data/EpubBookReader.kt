package br.guaranalabs.leitura_android.import_book.data

import android.content.Context
import android.util.Log
import androidx.core.net.toUri
import br.guaranalabs.leitura_android.core.domain.model.BookLanguage
import br.guaranalabs.leitura_android.core.domain.util.Result
import br.guaranalabs.leitura_android.import_book.data.epub.EpubArchive
import br.guaranalabs.leitura_android.import_book.data.epub.EpubException
import br.guaranalabs.leitura_android.import_book.data.epub.EpubParser
import br.guaranalabs.leitura_android.import_book.domain.BookFileReader
import br.guaranalabs.leitura_android.import_book.domain.ExtractedBook
import br.guaranalabs.leitura_android.import_book.domain.ImportError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import java.util.zip.ZipFile

private const val TAG = "EpubBookReader"
private const val COVER_PREFIX = "import_cover_"

/**
 * Reads an EPUB picked by the user. The file is copied to the cache (a zip needs random access),
 * read, and deleted again: only the text and the cover are kept.
 */
class EpubBookReader(
    private val context: Context,
) : BookFileReader {

    override suspend fun read(uri: String, onProgress: (Float) -> Unit): Result<ExtractedBook, ImportError> {
        return withContext(Dispatchers.IO) {
            val cacheDir = context.cacheDir
            // Covers of earlier imports that were never saved.
            cacheDir.listFiles { file -> file.name.startsWith(COVER_PREFIX) }?.forEach { it.delete() }
            val copy = File(cacheDir, "import_${UUID.randomUUID()}.epub")

            try {
                val input = context.contentResolver.openInputStream(uri.toUri())
                    ?: return@withContext Result.Error(ImportError.UNREADABLE)
                input.use { stream -> copy.outputStream().use { stream.copyTo(it) } }

                ZipFile(copy).use { zip ->
                    val archive = EpubArchive { path -> zip.getEntry(path)?.let { zip.getInputStream(it).use { s -> s.readBytes() } } }
                    val epub = EpubParser.parse(archive) { progress ->
                        ensureActive() // Stops reading when the user closes the import.
                        onProgress(progress)
                    }

                    val cover = epub.coverPath?.let(archive::read)?.let { bytes ->
                        File(cacheDir, "$COVER_PREFIX${UUID.randomUUID()}.webp")
                            .takeIf { CoverProcessor.prepare(bytes, it) }
                            ?.absolutePath
                    }
                    Log.d(TAG, "read | ${epub.sections.size} sections, cover: ${cover != null}, fixed layout: ${epub.isFixedLayout}")

                    Result.Success(
                        ExtractedBook(
                            title = epub.title,
                            author = epub.authors.joinToString(", ").ifEmpty { null },
                            description = epub.description,
                            language = BookLanguage.fromTag(epub.languageTag),
                            sections = epub.sections,
                            coverPath = cover,
                            isFixedLayout = epub.isFixedLayout,
                        ),
                    )
                }
            } catch (e: EpubException) {
                Log.d(TAG, "read | ${e.error}: ${e.message}")
                Result.Error(e.error)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Not a zip, damaged file, unreadable picker source…
                Log.d(TAG, "read | Unreadable: $e")
                Result.Error(ImportError.UNREADABLE)
            } finally {
                copy.delete()
            }
        }
    }
}
