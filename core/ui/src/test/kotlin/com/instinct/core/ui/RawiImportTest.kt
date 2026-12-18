package com.instinct.core.ui

import androidx.test.core.app.ApplicationProvider
import com.instinct.core.ui.books.InstallOutcome
import com.instinct.core.ui.books.RawiImporter
import com.instinct.core.ui.books.toSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.FileInputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * A `.rawi` package imports for real: it unpacks, it lands on the shelf once, and it does not
 * duplicate when the owner opens the same file again. The packages here are built in the test,
 * so the reader is exercised on both the documented keys and the older spellings.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RawiImportTest {

    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    private fun packageFile(
        name: String,
        book: String,
        sync: String?,
        textFiles: Map<String, String> = emptyMap(),
    ): File {
        val file = File(context.cacheDir, name)
        ZipOutputStream(file.outputStream()).use { zip ->
            zip.putNextEntry(ZipEntry("book.json"))
            zip.write(book.toByteArray())
            zip.closeEntry()
            zip.putNextEntry(ZipEntry("cover.jpg"))
            zip.write(byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte()))
            zip.closeEntry()
            listOf("audio/01.ogg", "audio/02.ogg").forEach { entry ->
                zip.putNextEntry(ZipEntry(entry))
                zip.write(byteArrayOf(1, 2, 3, 4))
                zip.closeEntry()
            }
            textFiles.forEach { (entry, body) ->
                zip.putNextEntry(ZipEntry(entry))
                zip.write(body.toByteArray())
                zip.closeEntry()
            }
            if (sync != null) {
                zip.putNextEntry(ZipEntry("sync.json"))
                zip.write(sync.toByteArray())
                zip.closeEntry()
            }
        }
        return file
    }

    private fun importer() = RawiImporter(context)

    @Test
    fun anImportedPackageKeepsItsNarrationOnDisk() {
        val file = packageFile(
            "with-audio.rawi",
            """
            {
              "id": "with-audio",
              "title": "كتاب بصوت",
              "author": "مؤلف",
              "cover": "cover.jpg",
              "chapters": ["المقدمة"],
              "pages": [{"part": 1, "start_ms": 0, "page": 1}, {"part": 2, "start_ms": 0, "page": 2}]
            }
            """.trimIndent(),
            null,
            mapOf("text/01.txt" to "صفحة أولى", "text/02.txt" to "صفحة تانية"),
        )
        val book = importer().install { FileInputStream(file) }
        assertNotNull(book)
        val dir = File(importer().libraryDir(), book!!.id)
        // الأجزاء الصوتية موجودة على الجهاز، فالمشغّل بيلاقي اللي يشغّله.
        assertEquals(2, book.audio.size)
        book.audio.forEach { part -> assertTrue("missing $part", File(dir, part).isFile) }
    }

    @Test
    fun anImportedPackageOpensItsOwnText() {
        val file = packageFile(
            "with-text.rawi",
            """
            {
              "id": "with-text",
              "title": "كتاب فيه نص",
              "author": "مؤلف",
              "cover": "cover.jpg",
              "chapters": ["المقدمة"],
              "pages": [{"part": 1, "start_ms": 0, "page": 1}]
            }
            """.trimIndent(),
            null,
            mapOf(
                "text/01.txt" to "هذه أول صفحة من الكتاب.",
                "text/02.txt" to "وهذه الصفحة الثانية.",
            ),
        )

        val book = importer().install { FileInputStream(file) }
        assertNotNull(book)
        val source = book!!.toSource(File(importer().libraryDir(), book.id))
        assertTrue("the imported book carries no text", source.asset.isNotBlank())

        val text = com.instinct.core.ui.books.BookLoader.load(context, source)
        assertEquals(2, text.pageCount)
        assertEquals("هذه أول صفحة من الكتاب.", text.pages.first().text.trim())
    }

    @Test
    fun aPackageInstallsOnceAndKeepsItsPages() {
        val file = packageFile(
            "tawq.rawi",
            """
            {
              "id": "tawq-demo",
              "title": "طوق الحمامة",
              "author": "ابن حزم الأندلسي",
              "narrator": "قارئ",
              "language": "ar",
              "cover": "cover.jpg",
              "chapters": ["المقدمة", "علامات الحب"],
              "pages": [{"part": 1, "start_ms": 0, "page": 1}, {"part": 1, "start_ms": 12000, "page": 2}]
            }
            """.trimIndent(),
            null,
        )

        val book = importer().install { FileInputStream(file) }
        assertNotNull("the package did not import", book)
        assertEquals("tawq-demo", book!!.id)
        assertEquals("ابن حزم الأندلسي", book.author)
        assertEquals(listOf("audio/01.ogg", "audio/02.ogg"), book.audio)
        assertEquals(2, book.pages.size)
        assertTrue(importer().isInstalled("tawq-demo"))

        // Opening the same file again must not create a second copy.
        importer().install { FileInputStream(file) }
        assertEquals(1, importer().installed().count { it.id == "tawq-demo" })
    }

    @Test
    fun anOlderPackageWithSyncJsonAndDifferentKeysStillImports() {
        val file = packageFile(
            "hayy.rawi",
            """
            {
              "title": "حي بن يقظان",
              "writer": "ابن طفيل",
              "voice": "راوي الكتاب",
              "lang": "ar",
              "chapter_list": [{"title": "المقدمة", "start_page": 1}]
            }
            """.trimIndent(),
            """[{"paragraph_id": 1, "word_index": 0, "start_ms": 0, "page": 1},
                {"paragraph_id": 2, "word_index": 0, "start_ms": 9500, "page": 2}]""",
        )

        val book = importer().install { FileInputStream(file) }
        assertNotNull(book)
        assertEquals("حي بن يقظان", book!!.title)
        assertEquals("ابن طفيل", book.author)
        assertEquals("راوي الكتاب", book.narrator)
        assertEquals("المقدمة", book.chapters.first().title)
        assertEquals(2, book.pages.size)
        assertEquals(9500L, book.pages[1].startMs)
    }

    @Test
    fun aFileThatIsNotAPackageIsRefused() {
        val file = File(context.cacheDir, "notes.rawi")
        file.writeText("not a zip at all")
        assertEquals(null, importer().install { FileInputStream(file) })
    }

    /** A package with no cover, which the format does not allow. */
    private fun packageWithoutCover(name: String, title: String): File {
        val file = File(context.cacheDir, name)
        ZipOutputStream(file.outputStream()).use { zip ->
            zip.putNextEntry(ZipEntry("book.json"))
            zip.write(
                """
                {"id": "$title-id", "title": "$title", "author": "كاتب", "chapters": ["الباب الأول"]}
                """.trimIndent().toByteArray(),
            )
            zip.closeEntry()
            zip.putNextEntry(ZipEntry("audio/01.ogg"))
            zip.write(byteArrayOf(1, 2, 3, 4))
            zip.closeEntry()
        }
        return file
    }

    @Test
    fun aPackageWithNoCoverIsRefusedAtImport() {
        val file = packageWithoutCover("nocover.rawi", "بلا غلاف")
        val outcome = importer().installChecked(android.net.Uri.fromFile(file), "nocover.rawi")
        assertEquals(InstallOutcome.NoCover, outcome)
        assertTrue(importer().installed().none { it.title == "بلا غلاف" })
    }

    @Test
    fun aFileWithTheWrongExtensionIsRefusedBeforeItIsRead() {
        val file = File(context.cacheDir, "notes.zip")
        file.writeText("whatever")
        assertEquals(InstallOutcome.NotRawiFile, importer().installChecked(android.net.Uri.fromFile(file), "notes.zip"))
    }

    @Test
    fun aRealPackageLandsOnTheShelfThroughTheImportPath() {
        val file = packageFile(
            "ghufran.rawi",
            """
            {
              "id": "ghufran-import",
              "title": "رسالة الغفران",
              "author": "أبو العلاء المعري",
              "cover": "cover.jpg",
              "chapters": ["الباب الأول"]
            }
            """.trimIndent(),
            null,
        )
        val outcome = importer().installChecked(android.net.Uri.fromFile(file), "ghufran.rawi")
        assertTrue(outcome is InstallOutcome.Installed)
        assertEquals("رسالة الغفران", (outcome as InstallOutcome.Installed).book.title)
        assertTrue(importer().installed().any { it.title == "رسالة الغفران" })
    }
}
