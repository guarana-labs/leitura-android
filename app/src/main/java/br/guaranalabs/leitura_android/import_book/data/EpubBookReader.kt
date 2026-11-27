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
import br.guaranalabs.leitura_android.import_book.domain.SourceBlock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.util.zip.ZipFile

private const val TAG = "EpubBookReader"

// Reading the chapters is quick; preparing the images takes the rest of the progress bar.
private const val TEXT_PROGRESS = 0.4f

/**
 * Reads an EPUB picked by the user. The file is copied to the cache (a zip needs random access),
 * read, and deleted again: only the text, the images and the cover are kept, prepared in a cache
 * folder until the book is saved.
 */
class EpubBookReader(
    private val context: Context,
) : BookFileReader {

    override suspend fun read(uri: String, onProgress: (Float) -> Unit): Result<ExtractedBook, ImportError> {
        return withContext(Dispatchers.IO) {
            // One import at a time: whatever an earlier import left behind goes. Each import gets
            // its own folder, so images cached on screen are never mistaken for the new ones.
            val imports = File(context.cacheDir, "import").apply { deleteRecursively() }
            val folder = File(imports, System.currentTimeMillis().toString()).apply { mkdirs() }
            val copy = File(folder, "book.epub")

            try {
                val input = context.contentResolver.openInputStream(uri.toUri())
                    ?: return@withContext Result.Error(ImportError.UNREADABLE)
                input.use { stream -> copy.outputStream().use { stream.copyTo(it) } }

                ZipFile(copy).use { zip ->
                    val archive = object : EpubArchive {
                        override fun read(path: String) = zip.getEntry(path)?.let { zip.getInputStream(it).use { s -> s.readBytes() } }
                        override fun exists(path: String) = zip.getEntry(path) != null
                    }
                    val epub = EpubParser.parse(archive) { progress ->
                        ensureActive() // Stops reading when the user closes the import.
                        onProgress(progress * TEXT_PROGRESS)
                    }

                    val cover = epub.coverPath?.let(archive::read)?.let { bytes ->
                        File(folder, "cover.webp").takeIf { CoverProcessor.prepare(bytes, it) }?.absolutePath
                    }
                    val sections = prepareImages(epub.sections, archive, folder, onProgress)
                    Log.d(
                        TAG,
                        "read | ${sections.size} sections, ${sections.sumOf { s -> s.count { it is SourceBlock.Image } }} images, " +
                            "cover: ${cover != null}, fixed layout: ${epub.isFixedLayout}",
                    )

                    Result.Success(
                        ExtractedBook(
                            title = epub.title,
                            author = epub.authors.joinToString(", ").ifEmpty { null },
                            description = epub.description,
                            language = BookLanguage.fromTag(epub.languageTag),
                            sections = sections,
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

    /**
     * Replaces each image's archive path with a prepared file (each picture is prepared once,
     * even when used several times). Images Android can't decode are left out, and so are the
     * sections left empty without them.
     */
    private suspend fun prepareImages(
        sections: List<List<SourceBlock>>,
        archive: EpubArchive,
        folder: File,
        onProgress: (Float) -> Unit,
    ): List<List<SourceBlock>> {
        val paths = sections.flatten().filterIsInstance<SourceBlock.Image>().map { it.path }.distinct()
        val prepared = mutableMapOf<String, PreparedImage>()
        val imagesFolder = File(folder, "images").apply { mkdirs() }

        paths.forEachIndexed { index, path ->
            currentCoroutineContext().ensureActive()
            archive.read(path)
                ?.let { bytes -> runCatching { ImageProcessor.prepare(bytes, imagesFolder, name = "${index + 1}") }.getOrNull() }
                ?.let { prepared[path] = it }
            onProgress(TEXT_PROGRESS + (1 - TEXT_PROGRESS) * (index + 1) / paths.size)
        }
        if (paths.size > prepared.size) Log.d(TAG, "prepareImages | ${paths.size - prepared.size} of ${paths.size} images left out")

        return sections
            .map { section ->
                section.mapNotNull { block ->
                    when (block) {
                        is SourceBlock.Text -> block
                        is SourceBlock.Image -> prepared[block.path]?.let {
                            block.copy(path = it.path, width = it.width, height = it.height)
                        }
                    }
                }
            }
            .filter { it.isNotEmpty() }
    }
}
