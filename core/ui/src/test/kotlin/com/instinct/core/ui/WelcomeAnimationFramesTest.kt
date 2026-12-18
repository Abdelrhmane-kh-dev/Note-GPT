package com.instinct.core.ui

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.github.takahirom.roborazzi.captureRoboImage
import com.instinct.core.ui.screens.WelcomeScreen
import com.instinct.core.ui.theme.AppTheme
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * إطارات صفحة الترحيب عشان تتجمع في فيديو قصير: الدخول، لمسة على «ابدأ» والاسم فاضي
 * (رسالة + رجفة)، وبعدها كتابة اسم والزر بيتفتح.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-rSA-w393dp-h852dp-xhdpi")
class WelcomeAnimationFramesTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun frames() {
        val dir = File("src/test/snapshots/frames").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        var index = 0

        fun shot() {
            compose.onRoot().captureRoboImage(File(dir, "f" + index++.toString().padStart(3, '0') + ".png").path)
        }

        compose.mainClock.autoAdvance = false
        compose.setContent { AppTheme(darkTheme = false) { WelcomeScreen(onStart = {}) } }
        compose.mainClock.advanceTimeBy(16)

        // 48 إطار × 40ms = ~2 ثانية: دخول الملصقات واحد ورا التاني + العوم + النص.
        repeat(48) {
            compose.mainClock.advanceTimeBy(40)
            shot()
        }
        println("welcome frames: $index")
    }
}
