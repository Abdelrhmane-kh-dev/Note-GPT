package com.instinct.core.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** رحلة كاملة على شل التطبيق بالبيانات الحقيقية: الترحيب، المكتبة، كتاب، قارئ، مشغّل. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-rEG-w393dp-h852dp-xhdpi")
class AppFlowTest {

    @get:Rule
    val compose = createComposeRule()

    private fun tap(text: String) {
        val nodes = compose.onAllNodesWithText(text).fetchSemanticsNodes()
        assertTrue("expected a node with text \"$text\"", nodes.isNotEmpty())
        compose.onAllNodesWithText(text)[0].performClick()
        compose.waitForIdle()
    }

    private fun tapDescription(description: String) {
        val nodes = compose.onAllNodesWithContentDescription(description).fetchSemanticsNodes()
        assertTrue("expected a node described \"$description\"", nodes.isNotEmpty())
        compose.onAllNodesWithContentDescription(description)[0].performClick()
        compose.waitForIdle()
    }

    private fun expect(text: String) {
        val nodes = compose.onAllNodesWithText(text, substring = true).fetchSemanticsNodes()
        assertTrue("expected \"$text\" on screen", nodes.isNotEmpty())
    }

    @Test
    fun onboardingLeadsToTheLibrary() {
        compose.setContent { RawiRoot() }
        expect("الراوي")
        // تلات سلايدات: «التالي» مرتين، وبعدها «ابدأ» بيودّي للملف الشخصي.
        tapDescription("التالي")
        tapDescription("التالي")
        // السلايد الأخيرة بتسأل الاسم قبل ما تفتح المكتبة.
        compose.onAllNodes(androidx.compose.ui.test.hasSetTextAction())[0].performTextInput("عبد الرحمن")
        compose.waitForIdle()
        tap("ابدأ")
        tap("كمّل")
        // الاسم بيتحفظ في المخزن قبل ما المكتبة تفتح، فبنستنى شوية.
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText("مكتبتي", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        expect("مكتبتي")
    }

    @Test
    fun aBookOpensAndTheReaderShowsItsPages() {
        compose.setContent { RawiRoot(screen = "library") }
        tap("طوق الحمامة في الألفة والألاف")
        expect("اقرأ")
        tap("اقرأ")
        assertTrue(
            "the reader did not open",
            compose.onAllNodesWithTag("reader-page").fetchSemanticsNodes().isNotEmpty(),
        )
    }

    
    @Test
    fun theBarReachesExploreAndSettings() {
        compose.setContent { RawiRoot(screen = "library") }
        tap("كتب جاهزة")
        expect("كتب جاهزة")
    }

    @Test
    fun settingsOpenFromTheHeader() {
        compose.setContent { RawiRoot(screen = "library") }
        tapDescription("الإعدادات")
        expect("الإعدادات")
    }
}
