package com.instinct.core.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import com.github.takahirom.roborazzi.captureRoboImage
import com.instinct.core.ui.theme.AppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * فيديو لكل حاجة بتتحرك: المكتبة، صفحة الكتاب، القارئ، والمشغل.
 * كل إطار بيتصوّر من التطبيق الحقيقي والساعة متجمّدة، فالحركة اللي في الفيديو هي حركة التطبيق.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-rEG-w393dp-h852dp-xhdpi")
class MotionFramesTest {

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

    private fun start(name: String) {
        dir = File("src/test/snapshots/$name").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        index = 0
        compose.mainClock.autoAdvance = false
        compose.setContent { AppTheme(darkTheme = false) { RawiRoot(screen = "library") } }
        compose.mainClock.advanceTimeBy(16)
        roll(1200)
    }

    /** المكتبة: تاب مفضلة، رجوع، وتزحلق على الرفوف. */
    @Test
    fun library() {
        start("motion-library")
        tap("مفضلة"); roll(1400)
        tap("أقرؤها"); roll(900)
        runCatching {
            compose.onAllNodesWithTag("shelf-list")[0].performTouchInput { swipeUp() }
        }
        roll(1600)
        println("library frames: $index")
    }

    /** صفحة الكتاب: الفصول بتتفتح، واسم الفصل بيبان. */
    @Test
    fun bookPage() {
        start("motion-book")
        tap("طوق الحمامة في الألفة والألاف"); roll(1600)
        tap("الفصول"); roll(1400)
        tap("المقدمة"); roll(1600)
        println("book frames: $index")
    }

    /** القارئ: تقليب الصفحات، وبعدها إعدادات القراءة. */
    @Test
    fun reader() {
        start("motion-reader")
        tap("طوق الحمامة في الألفة والألاف"); roll(1200)
        tap("الفصول"); roll(900)
        tap("المقدمة"); roll(1200)
        tapDescription("التالي"); roll(1100)
        tapDescription("التالي"); roll(1100)
        tapDescription("إعدادات القراءة"); roll(1500)
        tap("تم"); roll(1200)
        println("reader frames: $index")
    }

    /** المشغل: شريط الاستماع ومستوى الصوت بيتفتح ويقفل. */
    @Test
    fun player() {
        start("motion-player")
        tap("طوق الحمامة في الألفة والألاف"); roll(1200)
        tap("الفصول"); roll(900)
        tap("المقدمة"); roll(1200)
        tap("الصوت"); roll(1500)
        tap("الصوت"); roll(1200)
        tap("النوم"); roll(1200)
        println("player frames: $index")
    }
}
