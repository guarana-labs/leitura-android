package br.guaranalabs.leitura_android.import_book.data.epub

import br.guaranalabs.leitura_android.import_book.domain.ImportError
import br.guaranalabs.leitura_android.import_book.domain.SourceBlock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class EpubParserTest {

    private val container = """
        <?xml version="1.0"?>
        <container version="1.0" xmlns="urn:oasis:names:tc:opendocument:xmlns:container">
          <rootfiles><rootfile full-path="OEBPS/content.opf" media-type="application/oebps-package+xml"/></rootfiles>
        </container>
    """.trimIndent()

    private fun opf(
        metadata: String = """
            <dc:title>Alice's Adventures in Wonderland</dc:title>
            <dc:creator>Carroll, Lewis</dc:creator>
            <dc:language>en-GB</dc:language>
        """,
        manifest: String = """
            <item id="nav" href="nav.xhtml" media-type="application/xhtml+xml" properties="nav"/>
            <item id="c1" href="text/chapter%201.xhtml" media-type="application/xhtml+xml"/>
            <item id="c2" href="text/chapter2.xhtml" media-type="application/xhtml+xml"/>
            <item id="cover" href="images/cover.jpg" media-type="image/jpeg" properties="cover-image"/>
        """,
        spine: String = """
            <itemref idref="nav"/>
            <itemref idref="c1"/>
            <itemref idref="c2"/>
        """,
        extra: String = "",
    ) = """
        <?xml version="1.0" encoding="UTF-8"?>
        <package xmlns="http://www.idpf.org/2007/opf" version="3.0" $extra>
          <metadata xmlns:dc="http://purl.org/dc/elements/1.1/">$metadata</metadata>
          <manifest>$manifest</manifest>
          <spine>$spine</spine>
        </package>
    """.trimIndent()

    private fun xhtml(body: String) = """
        <?xml version="1.0" encoding="UTF-8"?>
        <html xmlns="http://www.w3.org/1999/xhtml"><head><title/><style>p { color: red }</style></head>
        <body>$body</body></html>
    """.trimIndent()

    private fun archive(vararg files: Pair<String, String>): EpubArchive {
        val map = files.toMap()
        return EpubArchive { path -> map[path]?.toByteArray() }
    }

    private fun book(
        opf: String = opf(),
        chapter1: String = xhtml("<h1>Chapter 1</h1><p>Alice was <em>beginning</em> to get very tired.</p>"),
        chapter2: String = xhtml("<p>Down the rabbit-hole.</p>"),
        vararg extra: Pair<String, String>,
    ) = archive(
        "META-INF/container.xml" to container,
        "OEBPS/content.opf" to opf,
        "OEBPS/nav.xhtml" to xhtml("<nav><ol><li>Chapter 1</li><li>Chapter 2</li></ol></nav>"),
        "OEBPS/text/chapter 1.xhtml" to chapter1,
        "OEBPS/text/chapter2.xhtml" to chapter2,
        *extra,
    )

    @Test
    fun `reads metadata, sections and cover`() {
        val book = EpubParser.parse(book())

        assertEquals("Alice's Adventures in Wonderland", book.title)
        assertEquals(listOf("Lewis Carroll"), book.authors)
        assertEquals("en-GB", book.languageTag)
        assertEquals("OEBPS/images/cover.jpg", book.coverPath)
        assertFalse(book.isFixedLayout)
        // The navigation document is skipped; each chapter is a section.
        assertEquals(
            listOf(
                listOf("Chapter 1", "Alice was beginning to get very tired."),
                listOf("Down the rabbit-hole."),
            ),
            book.sections.readable(),
        )
    }

    @Test
    fun `keeps loose text and ignores scripts`() {
        val chapter = xhtml(
            """
            <div>Loose text<p>First   paragraph<br/>with a break</p>
              <script>alert('x')</script>More loose text</div>
            <p>&#160;</p>
            <ul><li>One</li><li>Two</li></ul>
            """,
        )
        val sections = EpubParser.parse(book(chapter1 = chapter)).sections.readable()

        assertEquals(
            listOf("Loose text", "First paragraph with a break", "More loose text", "One", "Two"),
            sections.first(),
        )
    }

    @Test
    fun `reads images in reading order, without repeating the cover`() {
        val chapter = xhtml(
            """
            <p>Before.</p>
            <figure><img src="../images/map.png" alt="Map of Wonderland"/><figcaption>The map.</figcaption></figure>
            <p>A <img src="../images/star.png" alt="image 3"/> star inside a paragraph.</p>
            <svg xmlns:xlink="http://www.w3.org/1999/xlink"><image xlink:href="../images/map.png"/></svg>
            <p><img src="../images/cover.jpg"/><img src="../images/missing.png"/><img src="data:image/png;base64,AAAA"/></p>
            """,
        )
        val sections = EpubParser.parse(
            book(
                chapter1 = chapter,
                extra = arrayOf("OEBPS/images/map.png" to "png", "OEBPS/images/star.png" to "png", "OEBPS/images/cover.jpg" to "jpg"),
            ),
        ).sections

        assertEquals(
            listOf(
                "Before.",
                "[OEBPS/images/map.png]",
                "The map.",
                // An image inside a paragraph goes before it, like on the website.
                "[OEBPS/images/star.png]",
                "A star inside a paragraph.",
                "[OEBPS/images/map.png]",
            ),
            sections.readable().first(),
        )
        val images = sections.first().filterIsInstance<SourceBlock.Image>()
        assertEquals(listOf("Map of Wonderland", null, null), images.map { it.alt })
    }

    @Test
    fun `keeps only useful alt texts`() {
        assertEquals("A white rabbit", EpubParser.usefulAlt(" A white  rabbit "))
        assertNull(EpubParser.usefulAlt("Imagem 12"))
        assertNull(EpubParser.usefulAlt("cover"))
        assertNull(EpubParser.usefulAlt("fig_03.JPG"))
        assertNull(EpubParser.usefulAlt(""))
    }

    /** Text as is, images as "[path]", to compare sections easily. */
    private fun List<List<SourceBlock>>.readable(): List<List<String>> = map { section ->
        section.map { block ->
            when (block) {
                is SourceBlock.Text -> block.text
                is SourceBlock.Image -> "[${block.path}]"
            }
        }
    }

    @Test
    fun `normalizes spaces and invisible characters`() {
        assertEquals("a b c", EpubParser.normalizeSpace(" a  b\n\tc­​ "))
    }

    @Test
    fun `finds the EPUB 2 cover through meta`() {
        val opf = opf(
            metadata = "<dc:title>T</dc:title><meta name=\"cover\" content=\"img\"/>",
            manifest = """
                <item id="c1" href="text/chapter%201.xhtml" media-type="application/xhtml+xml"/>
                <item id="img" href="../cover.png" media-type="image/png"/>
            """,
            spine = "<itemref idref=\"c1\"/>",
        )
        assertEquals("cover.png", EpubParser.parse(book(opf = opf)).coverPath)
    }

    @Test
    fun `skips non-linear documents`() {
        val opf = opf(spine = "<itemref idref=\"c1\" linear=\"no\"/><itemref idref=\"c2\"/>")
        assertEquals(listOf(listOf("Down the rabbit-hole.")), EpubParser.parse(book(opf = opf)).sections.readable())
    }

    @Test
    fun `detects fixed layout`() {
        val opf = opf(metadata = "<dc:title>T</dc:title><meta property=\"rendition:layout\">pre-paginated</meta>")
        assertTrue(EpubParser.parse(book(opf = opf)).isFixedLayout)
    }

    @Test
    fun `book without text fails with NO_TEXT`() {
        val empty = xhtml("<div><img src=\"a.jpg\"/></div>")
        assertError(ImportError.NO_TEXT) { EpubParser.parse(book(chapter1 = empty, chapter2 = empty)) }
    }

    @Test
    fun `encrypted text fails with PROTECTED, obfuscated fonts are fine`() {
        fun encryption(uri: String) = "META-INF/encryption.xml" to """
            <encryption xmlns="urn:oasis:names:tc:opendocument:xmlns:container"
                        xmlns:enc="http://www.w3.org/2001/04/xmlenc#">
              <enc:EncryptedData><enc:CipherData><enc:CipherReference URI="$uri"/></enc:CipherData></enc:EncryptedData>
            </encryption>
        """.trimIndent()

        assertError(ImportError.PROTECTED) {
            EpubParser.parse(book(extra = arrayOf(encryption("OEBPS/text/chapter2.xhtml"))))
        }
        EpubParser.parse(book(extra = arrayOf(encryption("OEBPS/fonts/Font.otf"))))
    }

    @Test
    fun `missing package fails with UNREADABLE`() {
        assertError(ImportError.UNREADABLE) { EpubParser.parse(archive("mimetype" to "application/epub+zip")) }
    }

    @Test
    fun `strips HTML from the description`() {
        val opf = opf(
            metadata = "<dc:title>T</dc:title><dc:description>&lt;p&gt;A &lt;b&gt;great&lt;/b&gt; book.&lt;/p&gt;</dc:description>",
        )
        assertEquals("A great book.", EpubParser.parse(book(opf = opf)).description)
    }

    @Test
    fun `book without title gives null`() {
        assertNull(EpubParser.parse(book(opf = opf(metadata = "<dc:language>pt</dc:language>"))).title)
    }

    @Test
    fun `resolves paths like a browser`() {
        assertEquals("OEBPS/a b.xhtml", EpubParser.resolvePath("OEBPS/content.opf", "a%20b.xhtml#top"))
        assertEquals("img/c.jpg", EpubParser.resolvePath("OEBPS/content.opf", "../img/c.jpg"))
        assertEquals("x.xhtml", EpubParser.resolvePath("content.opf", "./x.xhtml"))
        assertEquals("OEBPS/c+d.xhtml", EpubParser.resolvePath("OEBPS/content.opf", "c+d.xhtml"))
    }

    @Test
    fun `swaps last-first author names`() {
        assertEquals("Lewis Carroll", EpubParser.displayName("Carroll, Lewis"))
        assertEquals("Machado de Assis", EpubParser.displayName("Machado de Assis"))
        assertEquals("A, B, C", EpubParser.displayName("A, B, C"))
    }

    private fun assertError(expected: ImportError, block: () -> Unit) {
        try {
            block()
            fail("Expected $expected")
        } catch (e: EpubException) {
            assertEquals(expected, e.error)
        }
    }
}
