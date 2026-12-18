package com.instinct.core.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureRoboImage
import com.instinct.core.ui.books.RawiImporter
import com.instinct.core.ui.theme.AppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileInputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * فيديو شريط الاستماع: كتاب مستورد معاه تسجيل، فالشريط بيظهر بكل أزراره —
 * تشغيل، الصوت، المؤقت، والفصول. الحركة من التطبيق نفسه بإطارات حقيقية.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-rEG-w393dp-h852dp-xhdpi")
class BarFramesTest {

    @get:Rule
    val compose = createComposeRule()

    private lateinit var dir: File
    private var index = 0

    private fun shot() {
        compose.onRoot().captureRoboImage(File(dir, "f" + index++.toString().padStart(4, '0') + ".png").path)
    }

    private fun roll(millis: Int) {
        var left = millis
        while (left > 0) {
            compose.mainClock.advanceTimeBy(33)
            left -= 33
            shot()
        }
    }

    private fun tap(text: String) {
        if (compose.onAllNodesWithText(text).fetchSemanticsNodes().isEmpty()) return
        compose.onAllNodesWithText(text)[0].performClick()
    }

    private fun tapDescription(description: String) {
        if (compose.onAllNodesWithContentDescription(description).fetchSemanticsNodes().isEmpty()) return
        compose.onAllNodesWithContentDescription(description)[0].performClick()
    }

    /** حزمة فيها تسجيل حقيقي (ملفات صوت في مكانها) ونص لصفحتين. */
    private fun packageWithAudio(): File {
        val file = File(File(System.getProperty("java.io.tmpdir")), "bar-demo.rawi")
        ZipOutputStream(file.outputStream()).use { zip ->
            zip.putNextEntry(ZipEntry("book.json"))
            zip.write(
                """
                {
                  "id": "bar-demo",
                  "title": "كتاب فيه تسجيل",
                  "author": "مؤلف",
                  "cover": "cover.jpg",
                  "chapters": ["المقدمة", "الباب الأول"],
                  "pages": [{"part": 1, "start_ms": 0, "page": 1}, {"part": 2, "start_ms": 0, "page": 2}]
                }
                """.trimIndent().toByteArray(),
            )
            zip.closeEntry()
            zip.putNextEntry(ZipEntry("cover.jpg"))
            zip.write(byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte()))
            zip.closeEntry()
            listOf("audio/01.ogg", "audio/02.ogg").forEach { entry ->
                zip.putNextEntry(ZipEntry(entry))
                zip.write(ByteArray(2048) { 1 })
                zip.closeEntry()
            }
            mapOf(
                "text/01.txt" to "الصفحة الأولى من الكتاب المسموع، والسرد شغال عليها.",
                "text/02.txt" to "الصفحة التانية، والسرد بيكمّل عليها.",
            ).forEach { (entry, body) ->
                zip.putNextEntry(ZipEntry(entry))
                zip.write(body.toByteArray())
                zip.closeEntry()
            }
        }
        return file
    }

    @Test
    fun listeningBar() {
        dir = File("src/test/snapshots/bar").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        index = 0

        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val file = packageWithAudio()
        runCatching { RawiImporter(context).install { FileInputStream(file) } }

        compose.mainClock.autoAdvance = false
        compose.setContent { AppTheme(darkTheme = false) { RawiRoot(screen = "library") } }
        compose.mainClock.advanceTimeBy(16)
        roll(1200)

        // الكتاب المستورد، وبعده القارئ من الفصول
        tap("كتاب فيه تسجيل"); roll(1400)
        tap("الفصول"); roll(1000)
        tap("المقدمة"); roll(1400)

        // تشغيل، الصوت، المؤقت
        tapDescription("تشغيل"); roll(1600)
        tap("الصوت"); roll(1800)
        tap("الصوت"); roll(800)
        tap("النوم"); roll(1400)
        println("bar frames: $index")
    }
}
