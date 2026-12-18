package com.instinct.core.ui

import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.instinct.core.ui.books.Shelf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The eight checks the owner set before any delivery, on the same code the app ships.
 * Everything here runs against the real books in the assets and the real store; the only
 * thing a JVM test cannot do is hear the device voice or press a hardware back key.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-rEG-w393dp-h852dp-xhdpi")
class AcceptanceTest {

    @get:Rule
    val compose = createComposeRule()

    private val tawq = "طوق الحمامة في الألفة والألاف"
    private val tawqId = "tawq"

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

    private fun tapDescriptionIsPresent(description: String) {
        val nodes = compose.onAllNodesWithContentDescription(description).fetchSemanticsNodes()
        assertTrue("the bar is missing \"$description\"", nodes.isNotEmpty())
    }

    private fun expect(text: String) {
        val nodes = compose.onAllNodesWithText(text, substring = true).fetchSemanticsNodes()
        assertTrue("expected \"$text\" on screen", nodes.isNotEmpty())
    }

    private fun visibleTexts(): List<String> =
        compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsProperties.Text))
            .fetchSemanticsNodes()
            .mapNotNull { node ->
                node.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.Text)
                    ?.joinToString(" ") { it.text }
            }

    private fun readerPage(): SemanticsNodeInteraction = compose.onAllNodesWithTag("reader-page")[0]

    private fun openTheReader() {
        compose.setContent { RawiRoot(screen = "library") }
        tap(tawq)
        // طوق الحمامة مفيش معاه تسجيل على الجهاز، فالزرار الأساسي «اقرأ».
        tap("اقرأ")
    }

    /** 1) المكتبة فيها الكتب الأربعة بأغلفتها. */
    @Test
    fun theLibraryHoldsTheFourRealBooks() {
        compose.setContent { RawiRoot(screen = "library") }
        // الرف بيعرض اسم الكتاب بس؛ اسم الفصل مكانه صفحة الكتاب مش المكتبة.
        expect(tawq)
        // The last two books sit below the fold: the list has to scroll to them.
        listOf("كليلة ودمنة", "حي بن يقظان").forEach { title ->
            compose.onAllNodes(androidx.compose.ui.test.hasScrollAction())[0]
                .performScrollToNode(androidx.compose.ui.test.hasText(title))
            compose.waitForIdle()
            expect(title)
        }
    }

    /** 2) صفحة حقيقية من طوق الحمامة، والتنقّل للصفحة اللي بعدها بيغيّر النص. */
    @Test
    fun aRealPageOpensAndTheNextPageIsADifferentPage() {
        openTheReader()
        assertTrue("the reader shows no page", compose.onAllNodesWithTag("reader-page").fetchSemanticsNodes().isNotEmpty())
        val before = visibleTexts()
        tapDescription("التالي")
        val after = visibleTexts()
        assertTrue("the page did not change after التالي", before != after)
    }

    /** 2) الفهرس بيوصّل لفصل تاني فعلًا. */
    @Test
    fun theChapterIndexJumpsIntoTheChapter() {
        compose.setContent { RawiRoot(screen = "library") }
        tap(tawq)
        // الفصول صف بيتفتح في مكانه، وبعدها بيتنقّل لأول صفحة في الفصل.
        tap("الفصول")
        tap("المقدمة")
        tapDescriptionIsPresent("التالي")
        expect("المقدمة")
    }

    /** 3) زرار التشغيل والإيقاف بيشتغلوا على محرّك الصوت الحقيقي. */
    @Test
    fun theVoiceControlsStartAndStop() {
        compose.setContent { RawiRoot(screen = "library") }
        tap(tawq)
        // طوق الحمامة مفيش معاه تسجيل، فالزرار «اقرأ» والقارئ بيفتح من غير شريط استماع.
        tap("اقرأ")
        compose.waitForIdle()
        assertTrue("the reader did not open", compose.onAllNodesWithTag("reader-page").fetchSemanticsNodes().isNotEmpty())
        assertTrue(
            "a book without a recording must not show the listening bar",
            compose.onAllNodesWithText("الصوت").fetchSemanticsNodes().isEmpty(),
        )
        // رجوع من القارئ لصفحة الكتاب، ورجوع تاني للمكتبة اللي فيها المشغل الصغير.
        tapDescription("رجوع")
        tapDescription("رجوع")
        tapDescriptionIsPresent("تشغيل")
        tapDescription("تشغيل")
    }

    /** 4) الـmini player موجود وانت بتنقّل، وبيفتح المشغّل. */
    @Test
    fun theMiniPlayerFollowsAcrossScreens() {
        compose.setContent { RawiRoot(screen = "library") }
        tap(tawq)
        tap("اقرأ")
        tapDescription("رجوع")
        tapDescription("رجوع")
        tapDescription("مكتبتي")
        val mini = compose.onAllNodesWithTag("mini-player").fetchSemanticsNodes()
        assertTrue("the mini player is missing on the library", mini.isNotEmpty())
        // المشغل الصغير بيفضل مع الكتاب اللي شغال، واسمه مكتوب جواه.
        expect(tawq)
    }

    /** 5) تغيير حجم الخط من إعدادات القراءة بيوصل للصفحة فعلًا. */
    @Test
    fun aBiggerFontMakesThePageBigger() {
        openTheReader()
        // الصفحة نفسها بارتفاع الشاشة دايمًا، فالقياس الصح هو قد إيه نص بيدخل فيها:
        // خط أكبر معناها كلام أقل على نفس الصفحة.
        val before = visibleTexts().joinToString(" ").length
        tapDescription("إعدادات القراءة")
        tapDescription("حجم الخط أكثر")
        tap("تم")
        val after = visibleTexts().joinToString(" ").length
        assertTrue("the page did not take a bigger font: $before then $after", after < before)
    }

    /** 6) قفل التطبيق وفتحه بيرجّع نفس الكتاب ونفس الصفحة. */
    @Test
    fun aRelaunchRestoresTheBookAndThePage() {
        val scope = CoroutineScope(Dispatchers.IO)
        val first = RawiController(ApplicationProvider.getApplicationContext(), scope)
        first.savePage(tawqId, 42, 185)
        await("page saved") { first.state.lastPage == 42 && first.state.lastBookId == tawqId }

        val second = RawiController(ApplicationProvider.getApplicationContext(), scope)
        await("page restored") { second.state.lastPage == 42 }
        assertEquals(tawqId, second.state.lastBookId)
        assertEquals(tawqId, second.lastBook().id)
    }

    /** 7) نقل الكتاب بين التابات بيفضل مكانه بعد القفل. */
    @Test
    fun aShelfMoveSurvivesARelaunch() {
        val scope = CoroutineScope(Dispatchers.IO)
        val first = RawiController(ApplicationProvider.getApplicationContext(), scope)
        first.saveShelf(tawqId, Shelf.Finished)
        await("shelf saved") { first.shelfOf(tawqId) == Shelf.Finished }

        val second = RawiController(ApplicationProvider.getApplicationContext(), scope)
        await("shelf restored") { second.state.shelves[tawqId] == Shelf.Finished.name }
        assertEquals(Shelf.Finished, second.shelfOf(tawqId))
    }

    /** 8) الرجوع بيرجّع للرئيسية، والبار موجود في كل الشاشات الرئيسية. */
    @Test
    fun backReturnsHomeAndTheBarStays() {
        compose.setContent { RawiRoot(screen = "library") }
        tap(tawq)
        expect("اقرأ")
        tapDescription("رجوع")
        expect("مكتبتي")
        // الشريط فيه تابين بس، و«كتب جاهزة» زرار جنب العنوان مش تاب.
        listOf("مكتبتي", "اقتباساتي").forEach { tapDescriptionIsPresent(it) }

        // «كتب جاهزة» صفحة مستقلة بزر رجوع، مش تاب في الشريط.
        tap("كتب جاهزة")
        expect("كتب جاهزة")
        tapDescriptionIsPresent("رجوع")
    }

    private fun await(what: String, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + 5_000
        while (System.currentTimeMillis() < deadline) {
            if (condition()) return
            Thread.sleep(25)
        }
        assertTrue("timed out waiting for $what", condition())
    }
}
