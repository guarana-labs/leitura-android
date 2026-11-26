package br.guaranalabs.leitura_android.import_book.data.epub

import br.guaranalabs.leitura_android.import_book.domain.ImportError
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import org.jsoup.nodes.Node
import org.jsoup.nodes.TextNode
import org.jsoup.parser.Parser
import java.io.ByteArrayOutputStream

/** The files inside an EPUB (a zip), by their path in the archive. */
fun interface EpubArchive {
    /** The file's bytes, or null when the archive has no such file. */
    fun read(path: String): ByteArray?
}

/** Thrown when the file can't become a book; [error] says why. */
class EpubException(val error: ImportError, message: String) : Exception(message)

data class ParsedEpub(
    val title: String?,
    val authors: List<String>,
    val languageTag: String?,
    val description: String?,
    /** Paragraphs per spine document, in reading order. Documents without text are left out. */
    val sections: List<List<String>>,
    /** Path of the cover image inside the archive. */
    val coverPath: String?,
    val isFixedLayout: Boolean,
)

/**
 * Reads the text of an EPUB 2 or 3, following the website's reader (`readEpubBook.ts`),
 * with a few gaps fixed:
 * - text loose inside a container (`<div>Text<p>…</p></div>`) is kept, as its own paragraph;
 * - `<script>`, `<style>` and other non-text elements are ignored;
 * - the EPUB 3 navigation document (the table of contents) is not imported as text.
 *
 * Images inside the text are not imported yet; only the cover is.
 */
object EpubParser {

    private const val MAX_DESCRIPTION_LENGTH = 5000

    // Elements that start and end a paragraph. Inline elements (em, span, a…) just add their text.
    private val BLOCK_TAGS = setOf(
        "p", "h1", "h2", "h3", "h4", "h5", "h6", "li", "blockquote", "pre", "div", "dd", "dt",
        "figcaption", "td", "th", "caption", "section", "article", "header", "footer", "aside",
        "main", "nav", "figure", "table", "tr", "ul", "ol", "dl", "hr", "address", "body",
    )

    // Elements whose content is never reading text.
    private val SKIPPED_TAGS = setOf("head", "title", "script", "style", "noscript", "template", "svg")

    // Fonts are the only files a normal (DRM-free) EPUB may encrypt (font obfuscation).
    private val FONT_EXTENSIONS = listOf(".otf", ".ttf", ".woff", ".woff2")

    private val INVISIBLE = Regex("[\\u00AD\\u200B\\u2060\\uFEFF]")
    private val CONTROL = Regex("[\\p{Cntrl}&&[^\\s]]")
    private val SPACES = Regex("[\\s\\u00A0\\u1680\\u2000-\\u200A\\u2028\\u2029\\u202F\\u205F\\u3000]+")

    private data class ManifestItem(
        val id: String,
        val path: String,
        val mediaType: String,
        val properties: Set<String>,
    )

    /**
     * @param onProgress Called with 0..1 after each chapter file. May throw to cancel.
     * @throws EpubException When the file is protected, damaged or has no text.
     */
    fun parse(archive: EpubArchive, onProgress: (Float) -> Unit = {}): ParsedEpub {
        if (isDrmProtected(archive)) throw EpubException(ImportError.PROTECTED, "The EPUB is protected with DRM")

        val packagePath = findPackagePath(archive)
            ?: throw EpubException(ImportError.UNREADABLE, "Package file not found")
        val packageText = archive.read(packagePath)?.decodeToString()
            ?: throw EpubException(ImportError.UNREADABLE, "Package file \"$packagePath\" is missing")
        val opf = Jsoup.parse(packageText, "", Parser.xmlParser())

        val manifest = readManifest(opf, packagePath)
        val spine = readSpine(opf, manifest)

        val sections = mutableListOf<List<String>>()
        spine.forEachIndexed { index, item ->
            archive.read(item.path)?.let { bytes ->
                val paragraphs = extractParagraphs(bytes, isXhtml = item.mediaType.contains("xhtml"))
                if (paragraphs.isNotEmpty()) sections += paragraphs
            }
            onProgress((index + 1f) / spine.size)
        }
        if (sections.isEmpty()) throw EpubException(ImportError.NO_TEXT, "No text in ${spine.size} documents")

        val metadata = opf.elements("metadata").firstOrNull() ?: opf
        return ParsedEpub(
            title = metadata.elements("title").map { normalizeSpace(it.text()) }.firstOrNull { it.isNotEmpty() },
            authors = metadata.elements("creator").map { displayName(normalizeSpace(it.text())) }
                .filter { it.isNotEmpty() }
                .distinct(),
            languageTag = metadata.elements("language").map { it.text().trim() }.firstOrNull { it.isNotEmpty() },
            description = metadata.elements("description").firstOrNull()?.let(::readDescription),
            sections = sections,
            coverPath = findCover(opf, manifest),
            // Any fixed-layout declaration, for the whole book or for some pages.
            isFixedLayout = packageText.contains("pre-paginated"),
        )
    }

    /** Paragraphs of one XHTML/HTML document, in reading order. */
    fun extractParagraphs(bytes: ByteArray, isXhtml: Boolean): List<String> {
        val document = parseDocument(bytes, isXhtml)
        val root = document.elements("body").firstOrNull() ?: document

        val paragraphs = mutableListOf<String>()
        val buffer = StringBuilder()
        fun flush() {
            val text = normalizeSpace(buffer.toString())
            if (text.isNotEmpty()) paragraphs += text
            buffer.clear()
        }
        fun walk(node: Node) {
            when (node) {
                is TextNode -> buffer.append(node.wholeText)
                is Element -> {
                    val name = node.localName()
                    when {
                        name in SKIPPED_TAGS -> Unit
                        name == "br" -> buffer.append(' ')
                        name in BLOCK_TAGS -> {
                            flush()
                            node.childNodes().forEach(::walk)
                            flush()
                        }
                        else -> node.childNodes().forEach(::walk)
                    }
                }
            }
        }
        walk(root)
        flush()
        return paragraphs
    }

    /** Collapses every kind of space into one, drops invisible characters and trims. */
    fun normalizeSpace(text: String): String {
        return text
            .replace(INVISIBLE, "")
            .replace(CONTROL, "")
            .replace(SPACES, " ")
            .trim()
    }

    /** "Carroll, Lewis" → "Lewis Carroll". Names with more than one comma are left alone. */
    internal fun displayName(name: String): String {
        val parts = name.split(',')
        if (parts.size != 2) return name
        val (last, first) = parts.map { it.trim() }
        return if (first.isEmpty() || last.isEmpty()) name else "$first $last"
    }

    /** Resolves [href] against the folder of [basePath], like a browser resolves a URL. */
    internal fun resolvePath(basePath: String, href: String): String {
        val decoded = percentDecode(href.substringBefore('#').substringBefore('?'))
        val folder = basePath.substringBeforeLast('/', missingDelimiterValue = "")
        val joined = when {
            decoded.startsWith('/') -> decoded
            folder.isEmpty() -> decoded
            else -> "$folder/$decoded"
        }
        val segments = ArrayDeque<String>()
        for (segment in joined.split('/')) {
            when (segment) {
                "", "." -> Unit
                ".." -> segments.removeLastOrNull()
                else -> segments.addLast(segment)
            }
        }
        return segments.joinToString("/")
    }

    private fun isDrmProtected(archive: EpubArchive): Boolean {
        val rights = archive.read("META-INF/rights.xml")?.decodeToString()
        if (!rights.isNullOrBlank()) return true

        val encryption = archive.read("META-INF/encryption.xml")?.decodeToString() ?: return false
        return Jsoup.parse(encryption, "", Parser.xmlParser())
            .elements("cipherreference")
            .map { it.attr("URI") }
            .any { uri -> FONT_EXTENSIONS.none { uri.lowercase().endsWith(it) } }
    }

    private fun findPackagePath(archive: EpubArchive): String? {
        val container = archive.read("META-INF/container.xml")?.decodeToString() ?: return null
        return Jsoup.parse(container, "", Parser.xmlParser())
            .elements("rootfile")
            .map { it.attr("full-path") }
            .firstOrNull { it.isNotBlank() }
    }

    private fun readManifest(opf: Document, packagePath: String): Map<String, ManifestItem> {
        return opf.elements("item")
            .filter { it.hasAttr("id") && it.hasAttr("href") }
            .associate { item ->
                val id = item.attr("id")
                id to ManifestItem(
                    id = id,
                    path = resolvePath(packagePath, item.attr("href")),
                    mediaType = item.attr("media-type").lowercase(),
                    properties = item.attr("properties").split(' ').filter { it.isNotBlank() }.toSet(),
                )
            }
    }

    private fun readSpine(opf: Document, manifest: Map<String, ManifestItem>): List<ManifestItem> {
        return opf.elements("itemref")
            .filter { it.attr("linear") != "no" }
            .mapNotNull { manifest[it.attr("idref")] }
            .filter { it.mediaType.contains("html") }
            // The EPUB 3 table of contents: navigation, not reading text.
            .filterNot { "nav" in it.properties }
    }

    /** The cover image: EPUB 3 `properties="cover-image"`, or EPUB 2 `<meta name="cover">`. */
    private fun findCover(opf: Document, manifest: Map<String, ManifestItem>): String? {
        val cover = manifest.values.firstOrNull { "cover-image" in it.properties }
            ?: opf.elements("meta")
                .firstOrNull { it.attr("name") == "cover" }
                ?.let { manifest[it.attr("content")] }
        return cover?.takeIf { it.mediaType.startsWith("image/") }?.path
    }

    /** Descriptions are often HTML (sometimes escaped): keep only the text. */
    private fun readDescription(element: Element): String? {
        val text = normalizeSpace(Jsoup.parse(element.text()).text())
        return text.take(MAX_DESCRIPTION_LENGTH).ifEmpty { null }
    }

    private fun parseDocument(bytes: ByteArray, isXhtml: Boolean): Document {
        // XHTML is XML: parsed as HTML, a self-closing <title/> would swallow the whole page.
        val parser = if (isXhtml) Parser.xmlParser() else Parser.htmlParser()
        return Jsoup.parse(bytes.inputStream(), null, "", parser)
    }

    /** Decodes %XX sequences as UTF-8 (unlike URLDecoder, a "+" stays a "+"). */
    private fun percentDecode(value: String): String {
        if ('%' !in value) return value
        val bytes = ByteArrayOutputStream()
        var index = 0
        while (index < value.length) {
            val char = value[index]
            if (char == '%' && index + 2 <= value.lastIndex) {
                val byte = value.substring(index + 1, index + 3).toIntOrNull(16)
                if (byte != null) {
                    bytes.write(byte)
                    index += 3
                    continue
                }
            }
            bytes.write(char.toString().toByteArray())
            index++
        }
        return bytes.toString(Charsets.UTF_8.name())
    }

    /** Elements by local name, ignoring namespace prefixes ("dc:title" matches "title"). */
    private fun Element.elements(localName: String): List<Element> {
        return getAllElements().filter { it.localName() == localName }
    }

    private fun Element.localName(): String = tagName().substringAfter(':').lowercase()
}
