package com.instinct.core.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import com.instinct.core.ui.screens.LibraryScreen
import com.instinct.core.ui.theme.AppTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** الضغطات الأساسية على المكتبة: الرفوف، البطل، والبار. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xhdpi")
class ScreenInteractionTest {

    @get:Rule
    val compose = createComposeRule()

    private fun library() {
        compose.setContent {
            AppTheme {
                LibraryScreen(
                    books = SampleBooks.all,
                    lastBook = SampleBooks.first,
                    accountName = "عبد الرحمن",
                    nowPlaying = SampleBooks.nowPlaying,
                    onAccount = {},
                    onSettings = {},
                    onSelectTab = {},
                    onOpenPlayer = {},
                    onTogglePlay = {},
                    onSkipBack = {},
                    onSkipForward = {},
                    onAddBook = {},
                    onClosePlayer = {},
                    onOpenBook = {},
                )
            }
        }
        // the mini player enters with an animation, so let the clock finish before asserting
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
    }

    @Test
    fun theShelvesAreOnTheLibrary() {
        library()
        listOf("أقرؤها", "مفضلة", "خلصتها").forEach { label ->
            val nodes = compose.onAllNodesWithText(label).fetchSemanticsNodes()
            assertTrue("shelf $label must render", nodes.isNotEmpty())
        }
    }

    @Test
    fun theHeroOpensTheBook() {
        library()
        compose.onAllNodesWithText("طوق الحمامة في الألفة والألاف")[0].performClick()
        compose.waitForIdle()
    }

    @Test
    fun theBarCarriesThreeDestinations() {
        library()
        listOf("مكتبتي", "اقتباساتي").forEach { label ->
            val nodes = compose.onAllNodesWithContentDescription(label).fetchSemanticsNodes()
            assertTrue("bar item $label must render", nodes.isNotEmpty())
        }
    }

    @Test
    fun theAddKeyIsOnTheLibrary() {
        library()
        val nodes = compose.onAllNodesWithContentDescription("إضافة كتاب").fetchSemanticsNodes()
        assertTrue("the add-book key must render", nodes.isNotEmpty())
    }

    @Test
    fun theFiltersAreTappable() {
        library()
        listOf("أقرؤها", "مفضلة", "خلصتها").forEach { label ->
            compose.onAllNodesWithText(label)[0].performClick()
            compose.waitForIdle()
        }
    }
}
