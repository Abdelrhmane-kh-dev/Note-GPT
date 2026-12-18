package com.instinct.core.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.instinct.core.ui.books.BookText
import com.instinct.core.ui.books.Shelf
import com.instinct.core.ui.components.NowPlaying
import com.instinct.core.ui.components.VoiceMissingNote
import com.instinct.core.ui.components.Pressable
import com.instinct.core.ui.components.ReadingSurface
import com.instinct.core.ui.screens.AddBookScreen
import com.instinct.core.ui.screens.BookActions
import com.instinct.core.ui.screens.BookDetailScreen
import com.instinct.core.ui.screens.BookInfo
import com.instinct.core.ui.screens.FreeBooksScreen
import com.instinct.core.ui.screens.ImportScreen
import com.instinct.core.ui.screens.LibraryBook
import com.instinct.core.ui.screens.LibraryScreen
import com.instinct.core.ui.screens.NotesScreen
import com.instinct.core.ui.screens.PlayerScreen
import com.instinct.core.ui.screens.ProfileScreen
import com.instinct.core.ui.screens.ReaderSettingsScreen
import com.instinct.core.ui.screens.SettingsScreen
import com.instinct.core.ui.screens.WelcomeScreen
import com.instinct.core.ui.screens.toLibraryBook
import com.instinct.core.ui.theme.AppTheme
import com.instinct.core.ui.theme.Paper
import com.instinct.core.ui.theme.Space
import com.instinct.core.ui.theme.Type
import com.instinct.core.ui.theme.Motion
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/**
 * The shell: the theme, the controller, the navigation stack, the mini player that follows
 * the voice, and the animated host that shows the current screen.
 */
@Composable
fun RawiRoot(screen: String? = null, incomingPackage: android.net.Uri? = null) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val controller = remember { RawiController(context, scope) }
    AppTheme(
        darkTheme = controller.state.appearance == "dark",
        rtl = controller.state.language == "ar",
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
        InstallIncoming(incomingPackage, controller)
        DisposableEffect(Unit) { onDispose { controller.release() } }

        val nav = remember { RawiNav(startScreen(screen)) }
        BackHandler(enabled = !nav.atHome) { if (nav.current == RawiScreen.FreeBooks) nav.home() else nav.back() }

        val account = controller.state.accountName
        val lastBook = controller.lastBook()
        val lastView = lastBook.toLibraryBook(
            controller.book(lastBook.id),
            controller.state,
            controller.shelfOf(lastBook.id),
        )
        val lastText = controller.book(lastBook.id)
        val nowPlaying = nowPlaying(controller, lastText?.title ?: lastView.title, lastView)
        val openPlayer = { nav.go(RawiScreen.Player) }
        val togglePlay = {
            if (controller.playing) {
                controller.pause()
            } else if (lastText != null) {
                controller.play(lastText, controller.speechBlock)
            }
        }

        androidx.compose.animation.SharedTransitionLayout {
            androidx.compose.runtime.CompositionLocalProvider(
                com.instinct.core.ui.components.LocalSharedTransition provides this,
            ) {
        AnimatedContent(
            targetState = nav.current,
            transitionSpec = {
                val direction = if (nav.forward) 1 else -1
                (
                    slideInHorizontally(animationSpec = tween(Motion.baseMs)) { width -> direction * width / 8 } +
                        fadeIn(animationSpec = tween(Motion.baseMs))
                    ) togetherWith (
                    slideOutHorizontally(animationSpec = tween(Motion.baseMs)) { width -> -direction * width / 8 } +
                        fadeOut(animationSpec = tween(Motion.quickMs))
                    )
            },
            label = "rawi-screen",
        ) { target ->
            androidx.compose.runtime.CompositionLocalProvider(
                com.instinct.core.ui.components.LocalAnimatedVisibility provides this,
            ) {
                ScreenHost(
                    target = target,
                    controller = controller,
                    account = account,
                    nowPlaying = nowPlaying,
                    nav = nav,
                    openPlayer = openPlayer,
                    togglePlay = togglePlay,
                )
            }
        }
            }
        }
        val importState = controller.importState
        val pickAnother = androidx.activity.compose.rememberLauncherForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.OpenDocument(),
        ) { uri -> if (uri != null) controller.installPackage(context, uri, displayNameOf(context, uri)) }
        if (importState != null) {
            ImportScreen(
                state = importState,
                onPickAnother = {
                    controller.dismissImport()
                    pickAnother.launch(arrayOf("application/x-rawi", "application/zip", "application/octet-stream"))
                },
                onOpenBook = { id ->
                    controller.dismissImport()
                    nav.go(RawiScreen.Book(id))
                },
                onClose = { controller.dismissImport() },
            )
        }
        }
    }
}

/** The file name the picker handed over, which is what the import screen shows. */
private fun displayNameOf(context: android.content.Context, uri: android.net.Uri): String? = runCatching {
    context.contentResolver
        .query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)
        ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
}.getOrNull() ?: uri.lastPathSegment

/** Installs a package the app was opened with, then shows the library it landed on. */
@Composable
private fun InstallIncoming(uri: android.net.Uri?, controller: RawiController) {
    val context = LocalContext.current
    LaunchedEffect(uri) {
        if (uri != null) controller.installPackage(context, uri, displayNameOf(context, uri))
    }
}

/** The mini player only appears while the voice is on a book. */
private fun nowPlaying(
    controller: RawiController,
    title: String,
    view: LibraryBook,
): NowPlaying? {
    val listening = !controller.dismissed && (controller.playing || controller.speechBlock > 0)
    val text = if (listening) controller.book(view.id) else null
    val pages = text?.pageCount ?: 0
    if (!listening) return null
    return NowPlaying(
        title = title,
        author = text?.author ?: view.author,
        cover = view.cover,
        playing = controller.playing,
        progress = if (pages > 0) controller.state.lastPage.toFloat() / pages else 0f,
    )
}

/** The one place that maps a screen to its composable. */
@Composable
private fun ScreenHost(
    target: RawiScreen,
    controller: RawiController,
    account: String,
    nowPlaying: NowPlaying?,
    nav: RawiNav,
    openPlayer: () -> Unit,
    togglePlay: () -> Unit,
) {
    val go = { next: RawiScreen -> nav.go(next) }
    when (target) {
        RawiScreen.Welcome -> WelcomeScreen(
            onStart = { name -> controller.setAccountName(name); go(RawiScreen.Profile) },
            onSkip = { go(RawiScreen.Library) },
        )
        RawiScreen.Profile -> ProfileScreen(
            name = account,
            onDone = { name -> controller.setAccountName(name); go(RawiScreen.Library) },
            onSettings = { go(RawiScreen.Settings) },
            onQuotes = { go(RawiScreen.Notes) },
            onAbout = { go(RawiScreen.Settings) },
        )
        RawiScreen.Library -> LibraryRoute(controller, account, nowPlaying, go, openPlayer, togglePlay)
        RawiScreen.FreeBooks -> ExploreRoute(controller, account, nowPlaying, go, openPlayer, togglePlay)
        RawiScreen.Notes -> NotesRoute(controller, account, nowPlaying, go, openPlayer, togglePlay)
        RawiScreen.AddBook -> AddBookRoute(controller, account, nav::back)
        RawiScreen.Player -> PlayerScreen(
            now = nowPlaying,
            accountName = account,
            speechRate = controller.state.speechRate,
            onBack = nav::back,
            onTogglePlay = togglePlay,
            onNext = { controller.nextNarration() },
            onPrev = { controller.prevNarration() },
            onSpeed = { controller.setSpeechRate(it) },
            onOpenBook = { go(RawiScreen.Book(controller.lastBook().id)) },
            onClose = { controller.pause(); controller.dismissed = true; nav.back() },
        )
        RawiScreen.Settings -> SettingsRoute(controller, account, go, nav::back)
        RawiScreen.ReaderSettings -> {
            // إعدادات القارئ لكل كتاب على حدة، والعام مجرد قيمة بداية.
            val bookId = controller.lastBook().id
            val perBook = controller.bookSettings(bookId)
            val font = perBook.getOrNull(0)?.toIntOrNull() ?: controller.state.fontStep
            val line = perBook.getOrNull(1)?.toIntOrNull() ?: controller.state.lineStep
            val bold = perBook.getOrNull(2)?.toBooleanStrictOrNull() ?: controller.state.bold
            val sans = perBook.getOrNull(3)?.toBooleanStrictOrNull() ?: controller.state.sansReading
            val justify = perBook.getOrNull(4)?.toBooleanStrictOrNull() ?: controller.state.justify
            ReaderSettingsScreen(
                focusMode = controller.focusMode,
                sansReading = sans,
                onFocusMode = { controller.applyFocusMode(it) },
                fontStep = font,
                lineStep = line,
                justify = justify,
                bold = bold,
                onFontStep = { controller.saveBookSettings(bookId, it, line, bold, sans, justify) },
                onLineStep = { controller.saveBookSettings(bookId, font, it, bold, sans, justify) },
                onJustify = { controller.saveBookSettings(bookId, font, line, bold, sans, it) },
                onBold = { controller.saveBookSettings(bookId, font, line, it, sans, justify) },
                onSansReading = { controller.saveBookSettings(bookId, font, line, bold, it, justify) },
                onBack = nav::back,
            )
        }
        is RawiScreen.Book -> BookRoute(target.bookId, controller, nowPlaying, go, nav::back, openPlayer, togglePlay)
        is RawiScreen.Reader -> ReaderRoute(target, controller, go, nav::back)
    }
}

private fun startScreen(screen: String?): RawiScreen = when (screen) {
    "library" -> RawiScreen.Library
    "settings" -> RawiScreen.Settings
    "free" -> RawiScreen.FreeBooks
    else -> RawiScreen.Welcome
}

/** The destinations the bar can reach without knowing which book is playing. */
private fun tabTarget(tab: Int): RawiScreen? = when (tab) {
    0 -> RawiScreen.Library
    1 -> RawiScreen.AddBook
    2 -> RawiScreen.Notes
    else -> null
}

@Composable
@Composable
private fun AddBookRoute(controller: RawiController, account: String, back: () -> Unit) {
    val context = LocalContext.current
    var pendingLarge by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<android.net.Uri?>(null) }
    val picker = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            val size = runCatching {
                context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.SIZE), null, null, null)
                    ?.use { cursor -> if (cursor.moveToFirst()) cursor.getLong(0) else 0L }
            }.getOrNull() ?: 0L
            if (size > 300L * 1024 * 1024) pendingLarge = uri
            else controller.installPackage(context, uri, displayNameOf(context, uri))
        }
    }
    AddBookScreen(
        accountName = account,
        onBack = back,
        onPickFile = {
            picker.launch(arrayOf("application/pdf", "application/x-rawi", "application/zip", "application/octet-stream"))
        },
    )
    val large = pendingLarge
    if (large != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { pendingLarge = null },
            containerColor = Paper.surface,
            title = { Text("ملف كبير", style = Type.h2, color = Paper.ink) },
            text = { Text("الملف أكبر من 300 ميجابايت. الاستيراد ممكن ياخد وقت ومساحة.", style = Type.body, color = Paper.ink) },
            confirmButton = {
                Text("كمّل", style = Type.label, color = Paper.accent,
                    modifier = Modifier.clickable {
                        pendingLarge = null
                        controller.installPackage(context, large, displayNameOf(context, large))
                    }.padding(Space.x3))
            },
            dismissButton = {
                Text("إلغاء", style = Type.label, color = Paper.muted,
                    modifier = Modifier.clickable { pendingLarge = null }.padding(Space.x3))
            },
        )
    }
}

private fun NotesRoute(
    controller: RawiController,
    account: String,
    nowPlaying: NowPlaying?,
    go: (RawiScreen) -> Unit,
    openPlayer: () -> Unit,
    togglePlay: () -> Unit,
) {
    NotesScreen(
        highlights = controller.highlights(),
        titles = controller.catalogue.associate { it.id to it.fallbackTitle },
        authors = controller.catalogue.associate { it.id to it.fallbackAuthor },
        accountName = account,
        nowPlaying = nowPlaying,
        onAccount = { go(RawiScreen.Profile) },
        onSettings = { go(RawiScreen.Settings) },
        onSelectTab = { tab -> tabTarget(tab)?.let(go) },
        onOpenPlayer = openPlayer,
        onTogglePlay = togglePlay,
        onOpenQuote = { quote -> go(RawiScreen.Reader(quote.bookId, quote.page - 1)) },
        onRemove = { quote -> controller.removeHighlight(quote) },
    )
}

@Composable
private fun LibraryRoute(
    controller: RawiController,
    account: String,
    nowPlaying: NowPlaying?,
    go: (RawiScreen) -> Unit,
    openPlayer: () -> Unit,
    togglePlay: () -> Unit,
) {
    val books = controller.catalogue.map {
        it.toLibraryBook(controller.book(it.id), controller.state, controller.shelfOf(it.id))
    }
    val last = controller.lastBook()
    // المشغل الصغير في المكتبة بيوري آخر كتاب اتفتح حتى وهو مش شغال، وبيشغله بزرار التشغيل.
    val lastView = books.firstOrNull { it.id == last.id } ?: books.firstOrNull()
    val player = nowPlaying ?: lastView?.let {
        NowPlaying(title = it.title, author = it.author, cover = it.cover, playing = false, progress = it.progress)
    }
    LibraryScreen(
        books = books,
        lastBook = last.toLibraryBook(controller.book(last.id), controller.state, controller.shelfOf(last.id)),
        accountName = account,
        nowPlaying = player,
        onAccount = { go(RawiScreen.Profile) },
        onSettings = { go(RawiScreen.Settings) },
        onSelectTab = { tab -> tabTarget(tab)?.let(go) },
        onOpenPlayer = openPlayer,
        onTogglePlay = togglePlay,
        onSkipBack = { skipBy(controller, -10) },
        onSkipForward = { skipBy(controller, 10) },
        onAddBook = { go(RawiScreen.AddBook) },
        onClosePlayer = { controller.pause(); controller.dismissed = true },
        onOpenBook = { id -> go(RawiScreen.Book(id)) },
        onContinue = { id -> go(RawiScreen.Reader(id)) },
        onFreeBooks = { go(RawiScreen.FreeBooks) },
    )
}

@Composable
private fun ExploreRoute(
    controller: RawiController,
    account: String,
    nowPlaying: NowPlaying?,
    go: (RawiScreen) -> Unit,
    openPlayer: () -> Unit,
    togglePlay: () -> Unit,
) {
    val books = controller.catalogue.map {
        it.toLibraryBook(controller.book(it.id), controller.state, controller.shelfOf(it.id))
    }
    FreeBooksScreen(
        books = books,
        accountName = account,
        nowPlaying = nowPlaying,
        onAccount = { go(RawiScreen.Profile) },
        onSettings = { go(RawiScreen.Settings) },
        onSelectTab = { tab -> tabTarget(tab)?.let(go) },
        onOpenPlayer = openPlayer,
        onTogglePlay = togglePlay,
        onAdd = { id -> controller.saveShelf(id, Shelf.Reading) },
        onOpenBook = { id -> go(RawiScreen.Book(id)) },
    )
}

@Composable
private fun SettingsRoute(
    controller: RawiController,
    account: String,
    go: (RawiScreen) -> Unit,
    back: () -> Unit,
) {
    SettingsScreen(
        accountName = account,
        audioButtons = controller.state.audioButtons,
        onAudioButtons = { controller.setAudioButtons(it) },
        onProfile = { go(RawiScreen.Profile) },
        appearance = controller.state.appearance,
        onAppearance = { controller.setAppearance(it) },
        language = controller.state.language,
        onLanguage = { controller.setLanguage(it) },
        fontStep = controller.state.fontStep,
        lineStep = controller.state.lineStep,
        justify = controller.state.justify,
        bold = controller.state.bold,
        onBold = { controller.setBold(it) },
        speechRate = controller.state.speechRate,
        onSelectTab = { tab -> tabTarget(tab)?.let(go) },
        onFontStep = { controller.setFontStep(it) },
        onLineStep = { controller.setLineStep(it) },
        onJustify = { controller.setJustify(it) },
        onSpeechRate = { controller.setSpeechRate(it) },
        onBack = back,
    )
}

@Composable
private fun BookRoute(
    bookId: String,
    controller: RawiController,
    nowPlaying: NowPlaying?,
    go: (RawiScreen) -> Unit,
    back: () -> Unit,
    openPlayer: () -> Unit,
    togglePlay: () -> Unit,
) {
    val source = controller.source(bookId) ?: controller.lastBook()
    val text = controller.book(source.id)
    BookDetailScreen(
        info = BookInfo(
            book = source.toLibraryBook(text, controller.state, controller.shelfOf(source.id)),
            chapters = text?.chapters?.map { it.title }.orEmpty(),
            chapterMinutes = text?.chapters?.map { it.minutes }.orEmpty(),
            pageCount = text?.pageCount ?: 0,
            words = text?.words ?: 0,
            minutes = text?.minutes ?: 0,
            hasNarration = controller.narrationFiles(source.id).isNotEmpty(),
            highlights = controller.highlights(source.id),
            activeChapter = chapterOf(text, controller.state.lastPage),
            review = controller.reviewOf(source.id),
        ),
        actions = BookActions(
            onLove = {
                val now = controller.shelfOf(source.id)
                controller.saveShelf(source.id, if (now == Shelf.Favorite) Shelf.Reading else Shelf.Favorite)
            },
            onQuotes = { go(RawiScreen.Notes) },
            onBack = back,
            onRead = { go(RawiScreen.Reader(source.id)) },
            onListen = { go(RawiScreen.Reader(source.id)) },
            onShelf = { shelf -> controller.saveShelf(source.id, shelf) },
            onChapter = { index -> go(RawiScreen.Reader(source.id, chapterStart(text, index))) },
            onQuote = { quote -> go(RawiScreen.Reader(quote.bookId, quote.page - 1)) },
            onReview = { review -> controller.setReview(source.id, review) },
        ),
        nowPlaying = nowPlaying,
        onOpenPlayer = openPlayer,
        onTogglePlay = togglePlay,
        selectedTab = 0,
        onSelectTab = { tab -> tabTarget(tab)?.let(go) },
    )
}

@Composable
private fun ReaderRoute(target: RawiScreen.Reader, controller: RawiController, go: (RawiScreen) -> Unit, back: () -> Unit) {
    val source = controller.source(target.bookId) ?: controller.lastBook()
    val text = controller.book(source.id)
    if (text == null) {
        // مفيش كتاب صوت فقط: الحزمة اللي بلا نص مش بتتفتح على قارئ.
        back()
        return
    }
    Column(Modifier.fillMaxSize()) {
        if (controller.voiceMissing) {
            VoiceMissingNote(onDismiss = { controller.clearVoiceMissing() })
        }
    val perBook = controller.bookSettings(source.id)
    ReadingSurface(
        book = text,
        startPage = target.startPage ?: controller.state.lastPage,
        fontStep = perBook.getOrNull(0)?.toIntOrNull() ?: controller.state.fontStep,
        lineStep = perBook.getOrNull(1)?.toIntOrNull() ?: controller.state.lineStep,
        justify = perBook.getOrNull(4)?.toBooleanStrictOrNull() ?: controller.state.justify,
        sansReading = perBook.getOrNull(3)?.toBooleanStrictOrNull() ?: controller.state.sansReading,
        bookmarks = controller.bookmarks(source.id),
        onAddBookmark = { page, chapter -> controller.addBookmark(source.id, page, chapter) },
        onRemoveBookmark = { controller.removeBookmark(it) },
        activeText = if (controller.playing && !controller.narrated) {
            text.paragraphs.getOrNull(controller.speechBlock)
        } else {
            null
        },
        onPageChanged = { controller.savePage(source.id, it, text.pageCount) },
        // كتاب جواه تسجيل بيتشغّل صوته، والكتاب اللي مفيش فيه تسجيل بيتقرا بصوت الجهاز.
        onListen = {
            if (!controller.playNarration(source.id, controller.state.lastPage)) {
                controller.play(text, controller.state.lastPage)
            }
        },
        // زرار واحد بيشغّل وبيوقف، وحالته جاية من المتحكم نفسه.
        isPlaying = controller.playing,
        onTogglePlay = {
            if (controller.playing) {
                controller.pause()
            } else if (controller.narrated) {
                controller.resumeNarration()
            } else if (!controller.playNarration(source.id, controller.state.lastPage)) {
                controller.play(text, controller.state.lastPage)
            }
        },
        onFocusExit = { controller.applyFocusMode(false) },
        onSettings = { go(RawiScreen.ReaderSettings) },
        onSaveQuote = { number, chapter, text -> controller.saveHighlight(source.id, number, chapter, text) },
        // ضغطة طويلة على سطر: تظليل بلون، والصفحة بتلوّنه على طول.
        onHighlight = { page, chapter, line, color ->
            controller.saveHighlight(source.id, page, chapter, line, color)
        },
        highlights = controller.highlights(source.id),
        onSkip = { seconds -> skipBy(controller, seconds) },
        onSpeed = { rate -> controller.setSpeechRate(rate) },
        onSleep = { controller.pause() },
        speechRate = controller.state.speechRate,
        followPage = if (controller.narrated) controller.narratedPage else null,
        focusMode = controller.focusMode,
        hasAudio = controller.narrationFiles(source.id).isNotEmpty(),
        onBack = back,
    )
    }
}



/** The page a chapter starts on, so the index can jump straight into the text. */
private fun chapterStart(text: BookText?, chapterIndex: Int): Int {
    val chapters = text?.chapters.orEmpty()
    if (chapterIndex <= 0) return 0
    return chapters.take(chapterIndex).sumOf { it.pages.size }
}

/** The chapter the owner is currently inside. */
private fun chapterOf(text: BookText?, page: Int): Int =
    text?.pages?.getOrNull(page)?.chapterIndex ?: 0


/** Moves the voice roughly [seconds] through the text, landing on a real block boundary. */
private fun skipBy(controller: RawiController, seconds: Int) {
    val text = controller.book(controller.lastBook().id) ?: return
    val blocks = text.paragraphs
    if (blocks.isEmpty()) return
    val words = blocks.sumOf { block -> block.split(" ").count { it.isNotBlank() } }.toFloat()
    val secondsPerBlock = (words / blocks.size / 150f * 60f).coerceAtLeast(3f)
    val step = (kotlin.math.abs(seconds) / secondsPerBlock).toInt().coerceAtLeast(1)
    val target = (controller.speechBlock + if (seconds < 0) -step else step).coerceIn(0, blocks.lastIndex)
    controller.play(text, target)
}
