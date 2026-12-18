package com.instinct.core.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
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
 * يسجّل الفلو بإطارات حقيقية من نفس التطبيق: المكتبة، التابات، فتح كتاب، القارئ،
 * شريط الاستماع، إعدادات القراءة، والرجوع. الإطارات بتتجمع MP4 على ٣٠ فريم.
 *
 * الساعة متجمّدة، فكل إطار بنقدّم الوقت ٣٣ مللي وبنصوّره.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-rEG-w393dp-h852dp-xhdpi")
class FlowFramesTest {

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

    @Test
    fun welcome() {
        dir = File("src/test/snapshots/welcome").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }

        compose.mainClock.autoAdvance = false
        compose.setContent { AppTheme(darkTheme = false) { RawiRoot() } }
        compose.mainClock.advanceTimeBy(16)
        roll(3000)

        tapDescription("التالي"); roll(3000)
        tapDescription("التالي"); roll(2000)
        runCatching {
            compose.onAllNodes(androidx.compose.ui.test.hasSetTextAction())[0]
                .performTextInput("عبد الرحمن")
        }
        roll(2000)
        println("welcome frames: $index")
    }

    @Test
    fun flow() {
        dir = File("src/test/snapshots/flow").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }

        compose.mainClock.autoAdvance = false
        compose.setContent { AppTheme(darkTheme = false) { RawiRoot(screen = "library") } }
        compose.mainClock.advanceTimeBy(16)
        roll(1200)

        // فتح كتاب، وبعدها القارئ
        tap("طوق الحمامة في الألفة والألاف"); roll(1500)
        tap("اقرأ"); roll(1800)

        // إعدادات القراءة، وبعدها نقفلها ونرجع
        tapDescription("إعدادات القراءة"); roll(1500)
        tap("تم"); roll(1200)
        tapDescription("رجوع"); roll(1200)

        // تاب مفضلة والرجوع للمكتبة
        tap("مفضلة"); roll(1500)
        tap("أقرؤها"); roll(1500)

        println("flow frames: $index")
    }
}
