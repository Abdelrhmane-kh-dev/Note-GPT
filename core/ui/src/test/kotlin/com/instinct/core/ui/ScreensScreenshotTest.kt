package com.instinct.core.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performTextInput
import com.github.takahirom.roborazzi.captureRoboImage
import com.instinct.core.ui.books.Shelf
import com.instinct.core.ui.screens.BookDetailScreen
import com.instinct.core.ui.screens.FreeBooksScreen
import com.instinct.core.ui.screens.LibraryBook
import com.instinct.core.ui.screens.LibraryScreen
import com.instinct.core.ui.screens.NotesScreen
import com.instinct.core.ui.screens.ProfileScreen
import com.instinct.core.ui.screens.ReaderSettingsScreen
import com.instinct.core.ui.screens.SettingsScreen
import com.instinct.core.ui.screens.WelcomeScreen
import com.instinct.core.ui.theme.AppTheme
import kotlinx.coroutines.flow.first
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import com.instinct.core.ui.screens.toLibraryBook

/** One capture per screen at the same size, RTL. These PNGs are the delivery screenshots. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-rSA-w393dp-h852dp-xxhdpi")
class ScreensScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    private fun shoot(name: String, content: @androidx.compose.runtime.Composable () -> Unit) {
        compose.setContent { AppTheme(darkTheme = false) { content() } }
        compose.onRoot().captureRoboImage("src/test/snapshots/$name.png")
    }

    @Test
    fun reader() {
        // The real shipped book, so the still shows a real page and a real page count.
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val real = com.instinct.core.ui.books.BookLoader.load(context, com.instinct.core.ui.books.shippedBooks.first())
        val book = real ?: SampleBooks.text
        shoot("06_reader") {
        com.instinct.core.ui.components.ReadingSurface(
            book = book,
            startPage = 1,
            fontStep = 2,
            lineStep = 1,
            justify = true,
            onPageChanged = {},
            onListen = {},
            onBack = {},
            onSettings = {},
        )
        }
    }

    @Test
    fun readerHighlight() {
        // نفس صفحة الكتاب الحقيقي، وعليها سطر متظلل بلون من لوحة التطبيق.
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val book = com.instinct.core.ui.books.BookLoader.load(context, com.instinct.core.ui.books.shippedBooks.first())
            ?: SampleBooks.text
        val firstLine = book.flow.firstOrNull()?.second?.text.orEmpty()
        shoot("06b_reader_highlight") {
            com.instinct.core.ui.components.ReadingSurface(
                book = book,
                startPage = 0,
                fontStep = 2,
                lineStep = 1,
                justify = true,
                onPageChanged = {},
                onListen = {},
                onBack = {},
                onSettings = {},
                highlights = listOf(
                    com.instinct.core.ui.data.Highlight(
                        bookId = book.id,
                        page = 1,
                        chapter = book.chapters.firstOrNull()?.title.orEmpty(),
                        text = firstLine,
                        savedAt = 0L,
                        color = 1,
                    ),
                ),
            )
        }
    }

    @Test
    fun readerSelectionMenu() {
        // ضغطة طويلة على سطر: لازم قائمة التحديد تفتح فعلاً، مش بس تبان في الكود.
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val book = com.instinct.core.ui.books.BookLoader.load(context, com.instinct.core.ui.books.shippedBooks.first())
            ?: SampleBooks.text
        val firstLine = book.flow.firstOrNull()?.second?.text.orEmpty()
        compose.setContent {
            AppTheme(darkTheme = false) {
                com.instinct.core.ui.components.ReadingSurface(
                    book = book,
                    startPage = 0,
                    fontStep = 2,
                    lineStep = 1,
                    justify = true,
                    onPageChanged = {},
                    onListen = {},
                    onBack = {},
                    onSettings = {},
                )
            }
        }
        compose.onNode(androidx.compose.ui.test.hasText(firstLine, substring = true))
            .performTouchInput { longClick() }
        compose.waitForIdle()
        compose.onNode(androidx.compose.ui.test.isDialog())
            .captureRoboImage("src/test/snapshots/06c_reader_selection.png")
    }

    @Test
    fun notes() = shoot("11_notes") {
        // The app as he opens it: nothing saved yet, so the screen shows its own empty state.
        NotesScreen(
            highlights = emptyList(),
            titles = emptyMap(),
            accountName = "عبد الرحمن",
            nowPlaying = null,
            onAccount = {},
            onSettings = {},
            onSelectTab = {},
            onOpenPlayer = {},
            onTogglePlay = {},
            onOpenQuote = {},
            onRemove = {},
        )
    }

    @Test
    fun voiceMissing() {
        // The real reader page with the voice-off banner above it, exactly the stack RawiRoot builds.
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val book = com.instinct.core.ui.books.BookLoader.load(context, com.instinct.core.ui.books.shippedBooks.first()) ?: SampleBooks.text
        shoot("16_voice_missing") {
            Column(Modifier.fillMaxSize()) {
                com.instinct.core.ui.components.VoiceMissingNote(onDismiss = {})
                com.instinct.core.ui.components.ReadingSurface(
                    book = book,
                    startPage = 1,
                    fontStep = 2,
                    lineStep = 1,
                    justify = true,
                    onPageChanged = {},
                    onListen = {},
                    onBack = {},
                    onSettings = {},
                )
            }
        }
    }

    @Test
    fun bookDetailSingleChapter() = shoot("05c_book_detail_single") {
        val single = SampleBooks.all.first { it.id == "hayy" }
        BookDetailScreen(
            info = com.instinct.core.ui.screens.BookInfo(
                book = single,
                chapters = listOf("حي بن يقظان"),
                chapterMinutes = listOf(122),
                pageCount = 96,
                words = 18_308,
                minutes = single.minutes,
                highlights = emptyList(),
                activeChapter = 0,
                review = com.instinct.core.ui.data.Review(0, ""),
            ),
            actions = com.instinct.core.ui.screens.BookActions(
                onBack = {},
                onRead = {},
                onListen = {},
                onShelf = {},
                onChapter = {},
                onQuote = {},
                onReview = {},
            ),
            nowPlaying = null,
            onOpenPlayer = {},
            onTogglePlay = {},
            selectedTab = 0,
            onSelectTab = {},
        )
    }

    /** طوق الحمامة scrolled to its very end: the last chapter must end cleanly above the player. */
    @Test
    fun bookDetailBottom() = shoot("05e_book_detail_bottom") {
        BookDetailScreen(
            info = com.instinct.core.ui.screens.BookInfo(
                book = SampleBooks.first,
                chapters = SampleBooks.realChapters,
                chapterMinutes = SampleBooks.realChapterMinutes,
                pageCount = SampleBooks.realPageCount,
                words = SampleBooks.realWords,
                minutes = SampleBooks.realMinutes,
                highlights = SampleBooks.quotes,
                activeChapter = 0,
                review = com.instinct.core.ui.data.Review(0, ""),
            ),
            actions = com.instinct.core.ui.screens.BookActions(
                onBack = {}, onRead = {}, onListen = {}, onShelf = {},
                onChapter = {}, onQuote = {}, onReview = {},
            ),
            nowPlaying = SampleBooks.nowPlaying,
            onOpenPlayer = {},
            onTogglePlay = {},
            initialScroll = 40000,
        )
    }

    /** The bottom of a one-chapter book's page: no chapters section, and no half-faded text. */
    @Test
    fun bookDetailSingleLower() = shoot("05d_book_detail_single_lower") {
        val single = SampleBooks.all.first { it.id == "hayy" }
        BookDetailScreen(
            info = com.instinct.core.ui.screens.BookInfo(
                book = single,
                chapters = listOf("حي بن يقظان"),
                chapterMinutes = listOf(122),
                pageCount = 96,
                words = 18_308,
                minutes = single.minutes,
                highlights = emptyList(),
                activeChapter = 0,
                review = com.instinct.core.ui.data.Review(0, ""),
            ),
            actions = com.instinct.core.ui.screens.BookActions(
                onBack = {},
                onRead = {},
                onListen = {},
                onShelf = {},
                onChapter = {},
                onQuote = {},
                onReview = {},
            ),
            nowPlaying = SampleBooks.nowPlaying,
            onOpenPlayer = {},
            onTogglePlay = {},
            selectedTab = 0,
            onSelectTab = {},
            initialScroll = 1400,
        )
    }

    @Test
    fun bookDetailLower() = shoot("05b_book_detail_lower") {
        BookDetailScreen(
            info = com.instinct.core.ui.screens.BookInfo(
                book = SampleBooks.first,
                chapters = SampleBooks.realChapters,
                chapterMinutes = SampleBooks.realChapterMinutes,
                pageCount = SampleBooks.realPageCount,
                words = SampleBooks.realWords,
                minutes = SampleBooks.realMinutes,
                highlights = SampleBooks.quotes,
                activeChapter = 0,
                review = com.instinct.core.ui.data.Review(0, ""),
            ),
            actions = com.instinct.core.ui.screens.BookActions(
                onBack = {},
                onRead = {},
                onListen = {},
                onShelf = {},
                onChapter = {},
                onQuote = {},
                onReview = {},
            ),
            nowPlaying = SampleBooks.nowPlaying,
            onOpenPlayer = {},
            onTogglePlay = {},
            initialScroll = 900,
        )
    }

    /** نفس شاشة المكتبة بثلاث معالجات بصرية مختلفة، عشان المستخدم يختار. */
    @Test
    fun libraryDark() = shoot("03a_library_dark") { library(com.instinct.core.ui.screens.LibraryStyle.Dark) }

    @Test
    fun libraryPaper() = shoot("03b_library_paper") { library(com.instinct.core.ui.screens.LibraryStyle.Paper) }

    @Test
    fun libraryCover() = shoot("03c_library_cover") { library(com.instinct.core.ui.screens.LibraryStyle.Cover) }

    @androidx.compose.runtime.Composable
    private fun library(style: com.instinct.core.ui.screens.LibraryStyle) {
        LibraryScreen(
            // twelve books so the shelves read as shelves, not as one row over empty paper
            books = List(12) { index ->
                SampleBooks.all[index % SampleBooks.all.size].copy(
                    id = SampleBooks.all[index % SampleBooks.all.size].id + "-" + index,
                    shelf = Shelf.Reading,
                )
            },
            lastBook = SampleBooks.first,
            accountName = "عبد الرحمن",
            nowPlaying = null,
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
            style = style,
        )
    }

    /** التلات سلايدات بالاتجاه الجديد: عاجي سادة، وردمارك بخط الرقعة. */
    @Test
    fun welcomeOne() = shoot("01a_welcome_one") { WelcomeScreen(onStart = {}, motion = false) }

    @Test
    fun welcomeTwo() = shoot("01b_welcome_two") { WelcomeScreen(onStart = {}, initialSlide = 1, motion = false) }

    @Test
    fun welcomeThree() {
        compose.setContent { AppTheme(darkTheme = false) { WelcomeScreen(onStart = {}, initialSlide = 2, motion = false) } }
        compose.onNode(hasSetTextAction()).performTextInput("عبد الرحمن")
        compose.onRoot().captureRoboImage("src/test/snapshots/01c_welcome_three.png")
    }

    @Test
    fun profile() = shoot("02_profile") { ProfileScreen() }

    @Test
    fun library() = shoot("03_library") {
        LibraryScreen(
            // الرفوف بتعرض اختيارات مان العشرة والكتب التلاتة، كل كتاب مرة واحدة.
            books = SampleBooks.shelf,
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
    /** نفس المكتبة بس على آخر الرفوف، عشان يبان إن آخر رف بيخلص قبل المشغل الصغير. */
    @Test
    fun libraryEnd() = shoot("03b_library_end") {
        LibraryScreen(
            books = SampleBooks.shelf,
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
            onContinue = {},
            onFreeBooks = {},
            scrollToEnd = true,
        )
    }


    @Test
    fun bookDetail() = shoot("05_book_detail") {
        BookDetailScreen(
            info = com.instinct.core.ui.screens.BookInfo(
                book = SampleBooks.first,
                chapters = SampleBooks.realChapters,
                chapterMinutes = SampleBooks.realChapterMinutes,
                pageCount = SampleBooks.realPageCount,
                words = SampleBooks.realWords,
                minutes = SampleBooks.realMinutes,
                highlights = emptyList(),
                activeChapter = 0,
                review = com.instinct.core.ui.data.Review(0, ""),
            ),
            actions = com.instinct.core.ui.screens.BookActions(
                onBack = {},
                onRead = {},
                onListen = {},
                onShelf = {},
                onChapter = {},
                onQuote = {},
                onReview = {},
            ),
            nowPlaying = SampleBooks.nowPlaying,
            onOpenPlayer = {},
            onTogglePlay = {},
        )
    }

    /** A book that came from an imported package: its cover is a real image file on the device. */
    @Test
    fun importedBook() {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val cover = packageCover(context)
        shoot("12_imported_book") {
            BookDetailScreen(
                info = com.instinct.core.ui.screens.BookInfo(
                    book = SampleBooks.first.copy(
                        id = "ghufran",
                        title = "رسالة الغفران",
                        author = "أبو العلاء المعري",
                        cover = com.instinct.core.ui.books.Cover.Path(cover.absolutePath),
                    ),
                    chapters = listOf("الباب الأول"),
                    chapterMinutes = listOf(42),
                    pageCount = 322,
                    minutes = 252,
                    highlights = SampleBooks.quotes,
                    activeChapter = 0,
                    review = com.instinct.core.ui.data.Review(5, "وصل كملف واحد وفتح على طول."),
                ),
                actions = com.instinct.core.ui.screens.BookActions(
                    onBack = {},
                    onRead = {},
                    onListen = {},
                    onShelf = {},
                    onChapter = {},
                    onQuote = {},
                    onReview = {},
                ),
                nowPlaying = null,
                onOpenPlayer = {},
                onTogglePlay = {},
                selectedTab = 0,
                onSelectTab = {},
            )
        }
    }

    /** The import screen while the package is being unpacked. */
    @Test
    fun importUnpacking() = shoot("13_import_unpacking") {
        com.instinct.core.ui.screens.ImportScreen(
            state = com.instinct.core.ui.screens.ImportState.Unpacking("كتاب.rawi"),
            onPickAnother = {},
            onOpenBook = {},
            onClose = {},
        )
    }

    /** The import screen when the file is refused: it says plainly what was wrong. */
    @Test
    fun importRefused() = shoot("14_import_refused") {
        com.instinct.core.ui.screens.ImportScreen(
            state = com.instinct.core.ui.screens.ImportState.Failed(
                reason = "الحزمة وصلت من غير غلاف. الغلاف إلزامي في صيغة راوي، فمش هيتحط على الرف من غيره.",
                fileName = "رسالة الغفران.rawi",
            ),
            onPickAnother = {},
            onOpenBook = {},
            onClose = {},
        )
    }

    /** The import screen once the book is on the shelf. */
    @Test
    fun importLanded() {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val cover = packageCover(context)
        shoot("15_import_landed") {
            com.instinct.core.ui.screens.ImportScreen(
                state = com.instinct.core.ui.screens.ImportState.Landed(
                    bookId = "ghufran",
                    title = "رسالة الغفران",
                    author = "أبو العلاء المعري",
                    cover = com.instinct.core.ui.books.Cover.Path(cover.absolutePath),
                ),
                onPickAnother = {},
                onOpenBook = {},
                onClose = {},
            )
        }
    }

    /**
     * A cover that exists only inside the package: drawn here, in the app's own cream and
     * terracotta language, so an import still shows a book of its own instead of another
     * shipped book's art or a debug block.
     */
    private fun packageCover(context: android.content.Context): java.io.File {
        val file = java.io.File(context.cacheDir, "imported-cover.png")
        if (file.exists()) return file
        val w = 640
        val h = 960
        val bitmap = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        canvas.drawColor(android.graphics.Color.parseColor("#F7EFE6"))
        fun paint(color: String, stroke: Float = 0f) = android.graphics.Paint().apply {
            isAntiAlias = true
            this.color = android.graphics.Color.parseColor(color)
            if (stroke > 0f) {
                style = android.graphics.Paint.Style.STROKE
                strokeWidth = stroke
            }
        }
        canvas.drawRect(30f, 30f, w - 30f, h - 30f, paint("#B4552A", 10f))
        canvas.drawRect(52f, 52f, w - 52f, h - 52f, paint("#C98A5E", 3f))
        // A pointed arch, the same shape the shipped covers carry.
        val arch = android.graphics.Path().apply {
            moveTo(96f, h - 96f)
            lineTo(96f, 300f)
            quadTo(w / 2f, 90f, w - 96f, 300f)
            lineTo(w - 96f, h - 96f)
            close()
        }
        canvas.drawPath(arch, paint("#C98A5E", 4f))
        val amiri = androidx.core.content.res.ResourcesCompat.getFont(context, com.instinct.core.ui.R.font.amiri_bold)
        val title = paint("#1E1A16").apply {
            typeface = amiri
            textSize = 78f
            textAlign = android.graphics.Paint.Align.CENTER
        }
        val author = paint("#6F6660").apply {
            typeface = amiri
            textSize = 40f
            textAlign = android.graphics.Paint.Align.CENTER
        }
        val ornament = paint("#D8550D")
        canvas.drawText("رسالة", w / 2f, 430f, title)
        canvas.drawText("الغفران", w / 2f, 520f, title)
        canvas.drawText("أبو العلاء المعري", w / 2f, 596f, author)
        for (i in 0..2) {
            val x = w / 2f + (i - 1) * 54f
            canvas.drawCircle(x, 700f, 5f, ornament)
        }
        canvas.drawLine(200f, 760f, w - 200f, 760f, paint("#C98A5E", 3f))
        file.outputStream().use { out -> bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out) }
        return file
    }

    @Test
    fun freeBooks() = shoot("09_free_books") {
        FreeBooksScreen(
            books = SampleBooks.all,
            accountName = "عبد الرحمن",
            nowPlaying = null,
            onAccount = {},
            onSettings = {},
            onSelectTab = {},
            onOpenPlayer = {},
            onTogglePlay = {},
            onAdd = {},
            onOpenBook = {},
        )
    }

    @Test
    fun settings() = shoot("10_settings") {
        SettingsScreen(
            accountName = "عبد الرحمن",
            fontStep = 2,
            lineStep = 1,
            justify = true,
            speechRate = 1f,
            onSelectTab = {},
            onFontStep = {},
            onLineStep = {},
            onJustify = {},
            onSpeechRate = {},
            onBack = {},
        )
    }

    @Test
    fun readerSettings() = shoot("07_reader_settings") {
        ReaderSettingsScreen(fontStep = 2, lineStep = 1, justify = true, onFontStep = {}, onLineStep = {}, onJustify = {}, onBack = {})
    }
}

/** The sample data the screenshot tests draw, kept in one place. */
object SampleBooks {
    private fun context(): android.content.Context =
        androidx.test.core.app.ApplicationProvider.getApplicationContext()

    /** The books the app actually ships, read from their real files, so a still cannot lie. */
    private val texts: List<com.instinct.core.ui.books.BookText> by lazy {
        com.instinct.core.ui.books.shippedBooks.map { com.instinct.core.ui.books.BookLoader.load(context(), it) }
    }

    private val real: com.instinct.core.ui.books.BookText get() = texts.first()

    val first: LibraryBook by lazy {
        com.instinct.core.ui.books.shippedBooks.first().toLibraryBook(
            real,
            com.instinct.core.ui.data.ReadingState(lastBookId = "tawq", lastPage = 0),
            Shelf.Reading,
        )
    }

    /** كل كتاب مرة واحدة: التلاتة اللي بنصهم، واختيارات مان العشرة. */
    val shelf: List<LibraryBook> by lazy {
        val shipped = com.instinct.core.ui.books.shippedBooks.mapIndexed { index, source ->
            source.toLibraryBook(
                texts.getOrNull(index),
                com.instinct.core.ui.data.ReadingState(lastBookId = "tawq", lastPage = 0),
                Shelf.Reading,
            )
        }
        val owner = com.instinct.core.ui.books.ownerBooks.map { source ->
            source.toLibraryBook(
                null,
                com.instinct.core.ui.data.ReadingState(),
                Shelf.Reading,
            )
        }
        shipped + owner
    }

    val realChapters: List<String> by lazy { real.chapters.map { it.title } }

    val realChapterMinutes: List<Int> by lazy { real.chapters.map { it.minutes } }

    val realPageCount: Int get() = real.pageCount

    val realWords: Int get() = real.words

    val realMinutes: Int get() = real.minutes

    val all: List<LibraryBook> by lazy {
        com.instinct.core.ui.books.shippedBooks.mapIndexed { index, source ->
            source.toLibraryBook(
                texts[index],
                com.instinct.core.ui.data.ReadingState(lastBookId = source.id, lastPage = 0),
                source.shelf,
            )
        }
    }

    val chapters = listOf("المقدمة", "تقسيم الرسالة", "الكلام في ماهية الحب", "علامات الحب")

    val text = com.instinct.core.ui.books.BookText(
        id = "tawq",
        title = "طوق الحمامة في الألفة والألاف",
        author = "ابن حزم الأندلسي",
        sourceUrl = "https://ar.wikisource.org/",
        license = "ملك عام",
        chapters = listOf(
            com.instinct.core.ui.books.BookChapter(
                title = "باب علامات الحب",
                pages = listOf(
                    com.instinct.core.ui.books.BookPage(
                        chapterIndex = 0,
                        chapterTitle = "باب علامات الحب",
                        number = 1,
                        text = "قال أبا محمد عفا الله عنه: أفضل ما أبتدئ به حمد الله عز وج"
                            + "ل بما هو أهله، ثم الصلاة على محمد عبده ورسوله خاصة، وعلى ج"
                            + "ميع أنبيائه عامة، وبعد. عصمنا الله واياك من الحيرة، ولا حم"
                            + "لنا مالا طاقة لنا به، وقيض لنا من جميل عونه دليلا هادياً إ"
                            + "لى طاعته، ووهبنا من توفيقه أدباً صارفاً عن معاصيه ولا وكلن"
                            + "ا إلى ضعف عزائمنا وخور قوانا و وهاء بنيتنا وتلدد آرابنا وس"
                            + "وء اختيارنا وقلة تمييزنا وفساد أهوائنا، فإن كتابك وردني من"
                            + " مدينة المرية إلى مسكني بحضرة شاطبة تذكر من حسن حالك ما يس"
                            + "رني وحمدت الله عز وجل عليه واستدمه لك واستزدته فيك. ثم لم "
                            + "ألبث أن اطلع على شخصك وقصدتني بنفسك، على بعد الشقة وتنائي "
                            + "الديار وشحط المزار وطول المسافة وغول الطريق وفي دون هذا ما"
                            + " سلى المشتاق ونسي الذاكر، إلا من تمسك بحبل الوفاء مثلك ورع"
                            + "ى سالف الأذمة و وكيد المودات وحق النشأة ومحبة الصبي وكانت "
                            + "مودته لله تعالى ولقد أثبت الله بيننا من ذلك ما نحن عليه حا"
                            + "مدون وشاكرون. وكانت معانيك في كتابك زائدة على ما عهدته من "
                            + "سائر كتبك، ثم كشفت إلي بإقبالك غرضك وأطلعتني على مذهبك، سج"
                            + "ية تلم تزل علينا من مشاركتك لي في حلوك ومرك وسرك وجهرك، يح"
                            + "دوك الود الصحيح الذي أنا لك على أضعافه، أبتغي جزاء غير مقا"
                            + "بلته بمثله.",
                    ),
                ),
            ),
        ),
    )

    val quotes = listOf(
        com.instinct.core.ui.data.Highlight(
            bookId = first.id,
            page = 12,
            chapter = "باب علامات الحب",
            text = "ومن علاماته النظر إلى المحبوب بعينٍ لا تريم عنه، والإصغاء إلى حديثه.",
            savedAt = 1_766_000_000_000,
        ),
        com.instinct.core.ui.data.Highlight(
            bookId = first.id,
            page = 48,
            chapter = "باب الوصل",
            text = "الوصل غاية كل محب، وبه تطيب الحياة.",
            savedAt = 1_765_900_000_000,
        ),
    )

    val nowPlaying = com.instinct.core.ui.components.NowPlaying(
        title = first.title,
        author = first.author,
        cover = first.cover,
        playing = true,
        progress = 0.34f,
    )
}
