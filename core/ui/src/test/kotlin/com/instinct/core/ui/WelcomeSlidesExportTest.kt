package com.instinct.core.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.instinct.core.ui.screens.WelcomeScreen
import com.instinct.core.ui.theme.AppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * صور سلايدات الافتتاح بحجمها الكامل من التطبيق نفسه، مش من فيديو ولا سكرين شوت.
 * Three full-resolution slides exported straight from the running screen.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-rSA-w393dp-h852dp-xxhdpi")
class WelcomeSlidesExportTest {

    @get:Rule
    val compose = createComposeRule()

    private fun slide(number: Int, name: String) {
        compose.setContent { AppTheme { WelcomeScreen(onStart = {}, initialSlide = number - 1, motion = false) } }
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("src/test/snapshots/export/slide$name.png")
    }

    @Test fun one() = slide(1, "1")
    @Test fun two() = slide(2, "2")
    @Test fun three() = slide(3, "3")
}
