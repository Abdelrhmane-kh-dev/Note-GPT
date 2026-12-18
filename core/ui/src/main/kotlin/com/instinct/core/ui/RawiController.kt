package com.instinct.core.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.instinct.core.ui.audio.SpeechEngine
import com.instinct.core.ui.books.BookLoader
import com.instinct.core.ui.books.Cover
import com.instinct.core.ui.books.InstallOutcome
import com.instinct.core.ui.books.RawiBook
import com.instinct.core.ui.books.RawiImporter
import com.instinct.core.ui.books.toSource
import com.instinct.core.ui.books.BookSource
import com.instinct.core.ui.books.BookText
import com.instinct.core.ui.books.Shelf
import com.instinct.core.ui.books.ownerBooks
import com.instinct.core.ui.books.shippedBooks
import com.instinct.core.ui.data.Bookmark
import com.instinct.core.ui.data.Highlight
import com.instinct.core.ui.data.ReadingState
import com.instinct.core.ui.data.Review
import com.instinct.core.ui.data.ReadingStore
import com.instinct.core.ui.screens.ImportState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Holds what the app knows: the catalogue, the owner's place in each book, the reading
 * preferences, and the voice. Everything it writes goes through [ReadingStore], so a
 * relaunch reads the same values back.
 */
class RawiController(private val context: Context, private val scope: CoroutineScope) {

    private companion object {
        const val MAX_QUOTE = 400
    }

    private val store = ReadingStore(context)
    private val speech = SpeechEngine(context)
    private val narration = com.instinct.core.ui.audio.NarrationPlayer()
    private val loaded = mutableMapOf<String, BookText>()

    var state by mutableStateOf(ReadingState())
        private set
    var playing by mutableStateOf(false)
        private set

    /** وضع التركيز: القارئ بيسيب النص بس، والزرار في إعدادات القراءة. */
    var focusMode by mutableStateOf(false)
        private set

    fun applyFocusMode(value: Boolean) {
        focusMode = value
    }

    /** True after the owner collapses the player, so the chrome stays out of the way. */
    var dismissed by mutableStateOf(false)
    var speechBlock by mutableIntStateOf(0)
        private set
    var speechReady by mutableStateOf(false)
        private set

    /** Books the owner imported from a `.rawi` package, on top of the shipped trial texts. */
    var installed by mutableStateOf<List<RawiBook>>(emptyList())
        private set

    init {
        scope.launch { store.state.collect { state = it } }
        scope.launch { installed = withContext(Dispatchers.IO) { RawiImporter(context).installed() } }
        speechReady = speech.isAvailable
        speech.onProgress = { block -> speechBlock = block }
        speech.onFinished = { playing = false }
    }

    /** The shipped catalogue, with the books the owner added from the free shelf. */
    /** The shipped trial texts plus every package the owner imported. */
    val catalogue: List<BookSource>
        get() = shippedBooks + ownerBooks + installed.map { it.toSource(java.io.File(RawiImporter(context).libraryDir(), it.id)) }

    /** The text of a book, or null for a package that carries narration without a text layer. */
    fun book(id: String): BookText? {
        val source = catalogue.firstOrNull { it.id == id }
        return loaded[id] ?: source
            ?.takeIf { BookLoader.hasText(it) }
            ?.let { BookLoader.load(context, it).also { text -> loaded[id] = text } }
    }

    fun source(id: String): BookSource? = catalogue.firstOrNull { it.id == id }

    fun shelfOf(id: String): Shelf {
        val fallback = source(id)?.shelf ?: Shelf.ToRead
        val stored = state.shelfOf(id, fallback.name)
        return Shelf.entries.firstOrNull { it.name == stored } ?: fallback
    }

    fun lastBook(): BookSource = catalogue.firstOrNull { it.id == state.lastBookId } ?: catalogue.first()

    fun setAccountName(name: String) = scope.launch { store.setAccountName(name) }

    fun setAppearance(value: String) = scope.launch { store.setAppearance(value) }

    fun setLanguage(value: String) = scope.launch { store.setLanguage(value) }

    /** Per-book reader settings, encoded font,line,bold,sans,justify. Falls back to globals. */
    fun bookSettings(bookId: String): List<String> =
        state.bookSettings[bookId]?.split(",") ?: listOf(
            state.fontStep.toString(), state.lineStep.toString(),
            state.bold.toString(), state.sansReading.toString(), state.justify.toString(),
        )

    fun saveBookSettings(bookId: String, font: Int, line: Int, bold: Boolean, sans: Boolean, justify: Boolean) =
        scope.launch { store.setBookSettings(bookId, "$font,$line,$bold,$sans,$justify") }

    fun savePage(bookId: String, page: Int, pageCount: Int) {
        scope.launch { store.setLastPosition(bookId, page, pageCount) }
    }

    fun saveShelf(bookId: String, shelf: Shelf) {
        scope.launch { store.setShelf(bookId, shelf.name) }
    }

    /** Everything the owner saved, newest first, or one book's own quotes. */
    fun highlights(bookId: String? = null): List<Highlight> =
        state.highlights.filter { bookId == null || it.bookId == bookId }

    fun saveHighlight(bookId: String, page: Int, chapter: String, text: String, color: Int = 0) {
        val quote = text.trim().take(MAX_QUOTE)
        if (quote.isEmpty()) return
        val highlight = Highlight(bookId, page, chapter, quote, System.currentTimeMillis(), color)
        scope.launch { store.addHighlight(highlight.encode()) }
    }

    fun removeHighlight(highlight: Highlight) = scope.launch { store.removeHighlight(highlight.encode()) }

    fun bookmarks(bookId: String): List<Bookmark> = state.bookmarks.filter { it.bookId == bookId }

    fun addBookmark(bookId: String, page: Int, chapter: String) {
        if (bookmarks(bookId).any { it.page == page }) return
        scope.launch { store.addBookmark(Bookmark(bookId, page, chapter, System.currentTimeMillis()).encode()) }
    }

    fun removeBookmark(bookmark: Bookmark) = scope.launch { store.removeBookmark(bookmark.encode()) }

    fun nextNarration() { if (narrated) narration.nextPart() }
    fun prevNarration() { if (narrated) narration.previousPart() }

    fun reviewOf(bookId: String): Review = Review(state.ratings[bookId] ?: 0, state.notes[bookId].orEmpty())

    fun setReview(bookId: String, review: Review) = scope.launch {
        store.setRating(bookId, review.stars)
        store.setNote(bookId, review.note)
    }

    /** The import screen's state: null when no import is running. */
    var importState by mutableStateOf<ImportState?>(null)
        private set

    /**
     * Installs a `.rawi` the owner opened or picked, and puts it on the shelf it belongs to.
     * Every outcome reaches the import screen: unpacking, refused with a reason, or landed.
     */
    fun installPackage(context: Context, uri: android.net.Uri, displayName: String? = null) = scope.launch {
        val name = displayName?.takeIf { it.isNotBlank() } ?: uri.lastPathSegment ?: "ملف RAWI"
        importState = ImportState.Unpacking(name)
        val importer = RawiImporter(context)
        when (val outcome = withContext(Dispatchers.IO) { importer.installChecked(uri, name) }) {
            is InstallOutcome.Installed -> {
                installed = withContext(Dispatchers.IO) { importer.installed() }
                store.setShelf(outcome.book.id, Shelf.Reading.name)
                val coverPath = outcome.book.coverEntry
                    ?.let { java.io.File(java.io.File(importer.libraryDir(), outcome.book.id), it) }
                    ?.takeIf { it.isFile }
                importState = ImportState.Landed(
                    bookId = outcome.book.id,
                    title = outcome.book.title,
                    author = outcome.book.author,
                    cover = coverPath?.let { Cover.Path(it.absolutePath) },
                )
            }
            InstallOutcome.NoCover -> importState = ImportState.Failed(
                reason = "الحزمة وصلت من غير غلاف. الغلاف إلزامي في صيغة راوي، فمش هيتحط على الرف من غيره.",
                fileName = name,
            )
            InstallOutcome.NotAPackage -> importState = ImportState.Failed(
                reason = "الملف مش حزمة RAWI مقروءة. جرّب تصدّره تاني من الأداة اللي عملته.",
                fileName = name,
            )
            InstallOutcome.NotRawiFile -> importState = ImportState.Failed(
                reason = "الملف اللي اخترته مش حزمة راوي ولا PDF نصي.",
                fileName = name,
            )
            InstallOutcome.NoText -> importState = ImportState.Failed(
                reason = "الحزمة دي صوت بس من غير نص، ومفيش كتاب صوت فقط في الراوي. لازم النص يكون موجود.",
                fileName = name,
            )
            InstallOutcome.ScannedPdf -> importState = ImportState.Failed(
                reason = "ملف PDF ده ممسوح ومفيهوش طبقة نصية. انسخ برومبت التحويل من شاشة إضافة كتاب وحوّله لحزمة .rawi.",
                fileName = name,
            )
        }
    }

    /** The person closed the import screen. */
    fun dismissImport() {
        importState = null
    }

    fun setFontStep(step: Int) = scope.launch { store.setFontStep(step) }

    fun setLineStep(step: Int) = scope.launch { store.setLineStep(step) }

    fun setJustify(on: Boolean) = scope.launch { store.setJustify(on) }

    fun setBold(on: Boolean) = scope.launch { store.setBold(on) }

    /** خط القراءة: Amiri أو IBM Plex Sans Arabic، اتنين بس. */
    fun setSansReading(on: Boolean) = scope.launch { store.setSansReading(on) }

    fun setAudioButtons(on: Boolean) = scope.launch { store.setAudioButtons(on) }

    fun setSpeechRate(rate: Float) = scope.launch {
        store.setSpeechRate(rate)
        speech.setRate(rate)
        narration.setRate(rate)
    }

    /** True when the book being read ships its own recorded narration. */
    var narrated by mutableStateOf(false)
        private set

    /** The page the recording has reached, so the reader can follow the voice. */
    var narratedPage by mutableIntStateOf(0)
        private set

    /**
     * The narration files an imported package carries, in order. Empty for a book without a
     * recording, which is when the device voice reads instead.
     */
    fun narrationFiles(bookId: String): List<java.io.File> {
        val book = installed.firstOrNull { it.id == bookId } ?: return emptyList()
        val dir = java.io.File(RawiImporter(context).libraryDir(), book.id)
        return book.audio.map { java.io.File(dir, it) }.filter { it.isFile }
    }

    /** Plays the recording from the page the owner is on, and keeps the page in step with it. */
    fun playNarration(bookId: String, fromPage: Int): Boolean {
        val files = narrationFiles(bookId)
        if (files.isEmpty()) return false
        val book = installed.firstOrNull { it.id == bookId }
        val part = book?.pages?.firstOrNull { it.page <= fromPage }?.part?.minus(1) ?: 0
        dismissed = false
        narrated = true
        narration.onPartChanged = { partIndex ->
            val page = book?.pages?.firstOrNull { it.part == partIndex + 1 }?.page ?: (partIndex + 1)
            narratedPage = page
            announce(book?.title.orEmpty(), partIndex + 1, files.size, playing = true)
        }
        narration.onFinished = {
            playing = false
            narrated = false
            announce(book?.title.orEmpty(), 0, files.size, playing = false)
        }
        narration.play(files, part.coerceIn(0, files.lastIndex), state.speechRate)
        playing = true
        announce(book?.title.orEmpty(), part.coerceIn(0, files.lastIndex) + 1, files.size, playing = true)
        return true
    }

    /**
     * Shows the recording in the notification, so the owner can pause or move a chapter from
     * the lock screen. The service reads these values; the controller keeps them current.
     */
    private fun announce(title: String, part: Int, total: Int, playing: Boolean) {
        com.instinct.core.ui.audio.NarrationService.title = title
        com.instinct.core.ui.audio.NarrationService.subtitle =
            if (part > 0) "الفصل $part من $total" else ""
        com.instinct.core.ui.audio.NarrationService.playing = playing
        com.instinct.core.ui.audio.NarrationService.onToggle = {
            if (this.playing) pause() else resumeNarration()
            com.instinct.core.ui.audio.NarrationService.playing = this.playing
            com.instinct.core.ui.audio.NarrationService.refresh()
        }
        com.instinct.core.ui.audio.NarrationService.onNext = {
            narration.nextPart()
            com.instinct.core.ui.audio.NarrationService.refresh()
        }
        com.instinct.core.ui.audio.NarrationService.onPrev = {
            narration.previousPart()
            com.instinct.core.ui.audio.NarrationService.refresh()
        }
        if (playing) {
            com.instinct.core.ui.audio.NarrationService.start(context)
        } else {
            com.instinct.core.ui.audio.NarrationService.refresh()
        }
    }

    /** True when the owner asked to listen and the phone has no Arabic voice to read with. */
    var voiceMissing by mutableStateOf(false)
        private set

    fun clearVoiceMissing() {
        voiceMissing = false
    }

    fun play(book: BookText, fromBlock: Int) {
        if (!speechReady) {
            voiceMissing = true
            playing = false
            return
        }
        voiceMissing = false
        dismissed = false
        speech.speak(book.paragraphs, fromBlock, state.speechRate)
        playing = true
    }

    fun pause() {
        if (narrated) {
            narration.pause()
        } else {
            speechBlock = speech.pause()
        }
        playing = false
        com.instinct.core.ui.audio.NarrationService.playing = false
        com.instinct.core.ui.audio.NarrationService.refresh()
    }

    fun resumeNarration() {
        if (!narrated) return
        narration.resume()
        playing = true
        com.instinct.core.ui.audio.NarrationService.playing = true
        com.instinct.core.ui.audio.NarrationService.start(context)
    }

    fun skipNarration(seconds: Int) {
        if (narrated) narration.skip(seconds)
    }

    fun release() {
        speech.shutdown()
        narration.release()
        com.instinct.core.ui.audio.NarrationService.stop(context)
    }
}
