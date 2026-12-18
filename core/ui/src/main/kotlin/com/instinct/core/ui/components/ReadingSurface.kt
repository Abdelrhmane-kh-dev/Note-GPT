package com.instinct.core.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.gestures.detectTapGestures as tapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.instinct.core.ui.books.BlockKind
import com.instinct.core.ui.books.BookText
import com.instinct.core.ui.icons.InstinctIcons
import com.instinct.core.ui.text.Numerals
import com.instinct.core.ui.theme.Motion
import com.instinct.core.ui.theme.Paper
import com.instinct.core.ui.theme.Radius
import com.instinct.core.ui.theme.Sizes
import com.instinct.core.ui.theme.Space
import com.instinct.core.ui.theme.Type
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle

/**
 * The book page: the real page from the book file, its own number, the باب it belongs
 * to, and the reading controls in the page under the text. Nothing floats over the words.
 */
@Composable
fun ReadingSurface(
    book: BookText,
    startPage: Int,
    fontStep: Int,
    lineStep: Int,
    justify: Boolean,
    onPageChanged: (Int) -> Unit,
    onListen: () -> Unit,
    onSettings: () -> Unit,
    onSaveQuote: (Int, String, String) -> Unit = { _, _, _ -> },
    /** تظليل سطر بلون: (رقم الصفحة، الباب، نص السطر، رقم اللون). */
    onHighlight: (Int, String, String, Int) -> Unit = { _, _, _, _ -> },
    /** كل تظليلات الكتاب، عشان الصفحة تعرف تلوّن اللي اتظلل. */
    highlights: List<com.instinct.core.ui.data.Highlight> = emptyList(),
    bookmarks: List<com.instinct.core.ui.data.Bookmark> = emptyList(),
    onAddBookmark: (Int, String) -> Unit = { _, _ -> },
    onRemoveBookmark: (com.instinct.core.ui.data.Bookmark) -> Unit = {},
    /** نص الصفحة اللي السرد واقف عليها دلوقتي، عشان سطرها يتظلل وهو شغال. */
    activeText: String? = null,
    onSkip: (Int) -> Unit = {},
    onSpeed: (Float) -> Unit = {},
    onSleep: (Int) -> Unit = {},
    speechRate: Float = 1f,
    followPage: Int? = null,
    focusMode: Boolean = false,
    /** خط القراءة: false = Amiri، true = IBM Plex Sans Arabic. */
    sansReading: Boolean = false,
    /** الكتاب النصي مفيش فيه صوت، فشريط الاستماع والمؤقت بيتشالوا منه خالص. */
    hasAudio: Boolean = true,
    /** الصوت شغال دلوقتي ولا واقف، عشان زرار التشغيل يبان صح. */
    isPlaying: Boolean = false,
    onTogglePlay: () -> Unit = {},
    onFocusExit: () -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var index by remember(book.id) { mutableIntStateOf(startPage.coerceAtLeast(0)) }
    // الصفحة بتتبع الصوت: لما السرد يوصل صفحة، القارئ بيتنقل عليها.
    LaunchedEffect(followPage) {
        val target = followPage ?: return@LaunchedEffect
        val page = (target - 1).coerceAtLeast(0)
        if (page != index) {
            index = page
            onPageChanged(index)
        }
    }
    var pageCount by remember(book.id) { mutableIntStateOf(0) }
    var shownText by remember(book.id) { mutableStateOf("") }
    // السطر اللي اتحدد بضغطة طويلة، والقائمة اللي بتظهر عليه.
    var menuBlock by remember(book.id) { mutableStateOf<String?>(null) }
    var shownChapter by remember(book.id) { mutableStateOf("") }
    val bodySize = (16 + fontStep * 2).sp
    val bodyStyle = Type.reading.copy(
        fontFamily = if (sansReading) com.instinct.core.ui.theme.DisplayFont else Type.reading.fontFamily,
        fontSize = bodySize,
        lineHeight = bodySize * (1.65f + lineStep * 0.1f),
        color = Paper.ink,
        textAlign = if (justify) TextAlign.Justify else TextAlign.Start,
    )
    val density = LocalDensity.current
    val metrics = remember(density) {
        PageMetrics(
            gapVerse = with(density) { Space.x1.roundToPx() },
            gapProse = with(density) { Space.x4.roundToPx() },
        )
    }

    // وضع التركيز جاي من إعدادات القراءة، مش زرار في الشريط.
    val focus = focusMode
    Column(modifier.fillMaxSize().background(Paper.background)) {
        if (!focus) ReaderHeader(chapter = shownChapter, onBack = onBack, onSettings = onSettings)
        if (focus) FocusLock(onExit = onFocusExit)
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = Space.x6, vertical = Space.x4),
        ) {
            val measurer = rememberTextMeasurer()
            val widthPx = constraints.maxWidth
            val heightPx = constraints.maxHeight
            val pages = remember(book.id, bodyStyle, widthPx, heightPx) {
                paginate(book.flow, bodyStyle, widthPx, heightPx, metrics, measurer)
            }
            LaunchedEffect(pages) {
                pageCount = pages.size
                if (index > pages.lastIndex) index = pages.lastIndex.coerceAtLeast(0)
            }
            val shown = pages.getOrNull(index.coerceIn(0, pages.lastIndex.coerceAtLeast(0)))
            LaunchedEffect(shown) {
                shownChapter = shown?.chapter.orEmpty()
                shownText = shown?.text.orEmpty()
            }
            AnimatedContent(
                targetState = index,
                transitionSpec = {
                    val direction = if (targetState > initialState) 1 else -1
                    (
                        slideInHorizontally(animationSpec = tween(Motion.baseMs)) { width -> direction * width / 10 } +
                            fadeIn(tween(Motion.baseMs))
                        ) togetherWith fadeOut(tween(Motion.quickMs))
                },
                label = "page-turn",
            ) { turn ->
                val page = pages.getOrNull(turn.coerceIn(0, pages.lastIndex.coerceAtLeast(0)))
                Column(Modifier.fillMaxSize().testTag("reader-page")) {
                    page?.blocks?.forEachIndexed { blockIndex, block ->
                        if (blockIndex > 0) {
                            val gap = if (block.kind == BlockKind.Closing) Space.x6 else with(density) { metrics.gap(block).toDp() }
                            Spacer(Modifier.height(gap))
                        }
                        val tint = highlights.firstOrNull { it.page == turn + 1 && it.text == block.text }
                        Text(
                            text = block.text,
                            style = when (block.kind) {
                                BlockKind.Verse -> bodyStyle.copy(textAlign = TextAlign.Center)
                                BlockKind.Closing -> Type.caption.copy(textAlign = TextAlign.Center)
                                BlockKind.Prose -> bodyStyle
                            },
                            color = if (block.kind == BlockKind.Closing) Paper.muted else Color.Unspecified,
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (activeText != null && block.text == activeText) {
                                        Modifier.background(Paper.accentContainer, RoundedCornerShape(6.dp))
                                    } else if (tint != null && tint.color > 0) {
                                        Modifier.background(HighlightColors.of(tint.color), RoundedCornerShape(6.dp))
                                    } else {
                                        Modifier
                                    },
                                )
                                // ضغطة طويلة على سطر تفتح قائمة التحديد.
                                .pointerInput(block.text) {
                                    tapGestures(onLongPress = { menuBlock = block.text })
                                }
                                .padding(horizontal = 2.dp, vertical = 1.dp),
                        )
                    }
                }
            }
        }
        val selected = menuBlock
        if (selected != null) {
            SelectionMenu(
                text = selected,
                onDismiss = { menuBlock = null },
                onQuote = {
                    onSaveQuote(index + 1, shownChapter, selected)
                    menuBlock = null
                },
                onHighlight = { color ->
                    onHighlight(index + 1, shownChapter, selected, color)
                    menuBlock = null
                },
            )
        }
        if (!focus) ReaderDock(
            hasAudio = hasAudio,
            playing = isPlaying,
            onTogglePlay = onTogglePlay,
            page = index + 1,
            total = pageCount,
            onSeek = { target ->
                val page = target.coerceIn(0, (pageCount - 1).coerceAtLeast(0))
                index = page
                onPageChanged(page)
            },
            onQuote = { onSaveQuote(index + 1, shownChapter, shownText) },
            onSettings = onSettings,
            chapters = book.chapters.map { it.title },
            rate = speechRate,
            onSpeed = onSpeed,
            onChapter = { chapterIndex ->
                val start = book.chapters.take(chapterIndex).sumOf { it.pages.size }
                index = start.coerceIn(0, (pageCount - 1).coerceAtLeast(0))
                onPageChanged(index)
            },
            onSleep = onSleep,
            onBookmark = { onAddBookmark(index + 1, shownChapter) },
            bookmarks = bookmarks,
            onRemoveBookmark = onRemoveBookmark,
            onJumpToPage = { page ->
                index = (page - 1).coerceIn(0, (pageCount - 1).coerceAtLeast(0))
                onPageChanged(index)
            },
            // الفصل اللي بعده: أول صفحة في الفصل اللي بعد اللي إحنا فيه.
            onNextChapter = {
                val current = book.chapters.indexOfFirst { it.title == shownChapter }
                val next = if (current < 0) -1 else current + 1
                if (next in book.chapters.indices) {
                    val start = book.chapters.take(next).sumOf { it.pages.size }
                    index = start.coerceIn(0, (pageCount - 1).coerceAtLeast(0))
                    onPageChanged(index)
                }
            },
        )
    }
}

/**
 * الشريط اللي تحت الصفحة: شريط تقدم بيتسحب، وزرار التشغيل والسرعة والاقتباس والفصول
 * ومؤقت النوم، ومستوى الصوت. كل زرار هنا بيحرّك حاجة حقيقية في القارئ.
 */
@Composable
private fun ReaderDock(
    hasAudio: Boolean,
    playing: Boolean,
    onTogglePlay: () -> Unit,
    page: Int,
    total: Int,
    onSeek: (Int) -> Unit,
    onQuote: () -> Unit,
    onSettings: () -> Unit,
    chapters: List<String>,
    rate: Float,
    onSpeed: (Float) -> Unit,
    onChapter: (Int) -> Unit,
    onSleep: (Int) -> Unit,
    onNextChapter: () -> Unit,
    onBookmark: () -> Unit = {},
    bookmarks: List<com.instinct.core.ui.data.Bookmark> = emptyList(),
    onRemoveBookmark: (com.instinct.core.ui.data.Bookmark) -> Unit = {},
    onJumpToPage: (Int) -> Unit = {},
) {
    val rates = listOf(0.8f, 1f, 1.25f, 1.5f, 2f)
    var showChapters by remember { mutableStateOf(false) }
    var showSpeed by remember { mutableStateOf(false) }
    var showSleep by remember { mutableStateOf(false) }
    var showBookmarks by remember { mutableStateOf(false) }
    var dragging by remember { mutableStateOf(false) }
    var dragPage by remember { mutableStateOf(0) }
    val context = LocalContext.current
    val audio = remember(context) { context.getSystemService(android.content.Context.AUDIO_SERVICE) as? android.media.AudioManager }
    val maxVolume = remember(audio) { audio?.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC) ?: 15 }
    var volume by remember { mutableStateOf(audio?.getStreamVolume(android.media.AudioManager.STREAM_MUSIC) ?: 0) }
    var sleepMinutes by remember { mutableStateOf(0) }
    LaunchedEffect(sleepMinutes) {
        if (sleepMinutes > 0) {
            kotlinx.coroutines.delay(sleepMinutes * 60_000L)
            onSleep(sleepMinutes)
            sleepMinutes = 0
        }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
            .background(Paper.surface)
            .border(Sizes.hairline, Paper.hairline, RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
            .padding(top = Space.x2, bottom = Space.x2),
    ) {
        // شريط التقدم: سحب بإصبعك ينقلك في الكتاب.
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = Space.x4),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SeekBar(
                fraction = ((if (dragging) dragPage else page - 1).toFloat() /
                    (total - 1).coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
                onChange = { fraction ->
                    dragging = true
                    dragPage = (fraction * (total - 1).coerceAtLeast(1)).toInt()
                },
                onCommit = {
                    dragging = false
                    onSeek(dragPage)
                },
                modifier = Modifier.weight(1f).testTag("reader-progress"),
            )
            Spacer(Modifier.width(Space.x3))
            Text(
                text = "صفحة " + Numerals.of(if (dragging) dragPage + 1 else page) + " من " + Numerals.of(total.coerceAtLeast(1)),
                style = Type.caption,
                color = Paper.muted,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = Space.x4, vertical = Space.x2),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Space.x2),
        ) {
            if (hasAudio) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Paper.accent)
                        .clickable(onClickLabel = if (playing) "إيقاف" else "تشغيل") { onTogglePlay() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = if (playing) InstinctIcons.pause() else InstinctIcons.play(),
                        contentDescription = if (playing) "إيقاف" else "تشغيل",
                        tint = Paper.surface,
                        modifier = Modifier.size(Sizes.iconSm),
                    )
                }
            }
            ListenKey(label = "اقتباس") { onQuote() }
            ListenKey(label = "العلامة") { onBookmark() }
            ListenKey(label = "علاماتي") { showBookmarks = true }
            ListenKey(label = "الفصول") { showChapters = true }
            if (hasAudio) {
                ListenKey(label = Numerals.of((rate * 100).toInt()) + "%") { showSpeed = true }
                ListenKey(label = if (sleepMinutes > 0) "نوم " + Numerals.of(sleepMinutes) else "مؤقت النوم") {
                    showSleep = true
                }
            }
        }
        if (hasAudio) {
            // مستوى الصوت: شريط باين على طول، مش مخفي ورا زرار.
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = Space.x4),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("الصوت", style = Type.caption, color = Paper.muted)
                Spacer(Modifier.width(Space.x3))
                SeekBar(
                    fraction = (volume.toFloat() / maxVolume.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
                    onChange = { fraction ->
                        volume = (fraction * maxVolume).toInt().coerceIn(0, maxVolume)
                        runCatching { audio?.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, volume, 0) }
                    },
                    onCommit = {},
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
    if (showBookmarks) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showBookmarks = false },
            containerColor = Paper.surface,
            title = { Text("علاماتي", style = Type.h2, color = Paper.ink) },
            text = {
                if (bookmarks.isEmpty()) {
                    Text("مفيش علامات محفوظة في الكتاب ده لسه.", style = Type.body, color = Paper.muted)
                } else {
                    androidx.compose.foundation.lazy.LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                        items(bookmarks.size) { i ->
                            val mark = bookmarks[i]
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = Space.x2),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = mark.chapter.ifBlank { "صفحة" } + " · صفحة " + Numerals.of(mark.page),
                                    style = Type.body,
                                    color = Paper.ink,
                                    modifier = Modifier.weight(1f).clickable {
                                        showBookmarks = false
                                        onJumpToPage(mark.page)
                                    },
                                )
                                Text(
                                    "حذف",
                                    style = Type.caption,
                                    color = Paper.error,
                                    modifier = Modifier.clickable { onRemoveBookmark(mark) }.padding(Space.x2),
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Text("اقفل", style = Type.label, color = Paper.accent,
                    modifier = Modifier.clickable { showBookmarks = false }.padding(Space.x3))
            },
        )
    }
    if (showSpeed) {
        ChoiceSheet(
            title = "سرعة القراءة",
            options = rates.map { r -> Numerals.of((r * 100).toInt()) + "%" to (r == rate) },
            onPick = { i -> showSpeed = false; onSpeed(rates[i]) },
            onDismiss = { showSpeed = false },
        )
    }
    if (showSleep) {
        val minutes = listOf(15, 30, 45, 60)
        ChoiceSheet(
            title = "مؤقت النوم",
            options = minutes.map { m -> Numerals.of(m) + " دقيقة" to (m == sleepMinutes) } +
                listOf("إلغاء" to false),
            onPick = { i -> showSleep = false; sleepMinutes = if (i < minutes.size) minutes[i] else 0 },
            onDismiss = { showSleep = false },
        )
    }
    if (showChapters) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showChapters = false },
            containerColor = Paper.surface,
            title = { Text("الفصول", style = Type.h2, color = Paper.ink) },
            text = {
                androidx.compose.foundation.lazy.LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                    items(chapters.size) { i ->
                        Text(
                            text = Numerals.of(i + 1) + ". " + chapters[i],
                            style = Type.body,
                            color = Paper.ink,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showChapters = false; onChapter(i) }
                                .padding(vertical = Space.x2),
                        )
                    }
                }
            },
            confirmButton = {
                Text(
                    "اقفل",
                    style = Type.label,
                    color = Paper.accent,
                    modifier = Modifier.clickable { showChapters = false }.padding(Space.x3),
                )
            },
        )
    }
}

/** لوحة ألوان التظليل: تلات ألوان من لوحة التطبيق، مش ألوان صارخة. */
internal object HighlightColors {
    private val swatches = listOf(
        Color(0x33A9502A), // طيني
        Color(0x336E7F5C), // زيتي
        Color(0x33C9A227), // رملي
    )

    fun of(index: Int): Color = swatches.getOrElse(index - 1) { Color.Transparent }

    fun count(): Int = swatches.size

    fun swatch(index: Int): Color = swatches.getOrElse(index - 1) { Color.Transparent }
}

/**
 * تحديد سطر: تظليل بلون، أو اقتباس، أو نسخ، أو مشاركة. الضغطة الطويلة على أي سطر
 * في الصفحة بتفتح القائمة دي.
 */
@Composable
private fun SelectionMenu(
    text: String,
    onDismiss: () -> Unit,
    onQuote: () -> Unit,
    onHighlight: (Int) -> Unit,
) {
    val context = LocalContext.current
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper.surface,
        title = { Text("تحديد", style = Type.h2, color = Paper.ink) },
        text = {
            Column {
                Text(
                    text = text,
                    style = Type.body,
                    color = Paper.ink,
                    maxLines = 3,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(Space.x3))
                Text("لون التظليل", style = Type.caption, color = Paper.muted)
                Spacer(Modifier.height(Space.x2))
                Row(horizontalArrangement = Arrangement.spacedBy(Space.x3)) {
                    for (i in 1..HighlightColors.count()) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(HighlightColors.swatch(i))
                                .border(Sizes.hairline, Paper.hairline, CircleShape)
                                .clickable(onClickLabel = "لون " + Numerals.of(i)) { onHighlight(i) },
                        )
                    }
                }
                Spacer(Modifier.height(Space.x3))
                Row(horizontalArrangement = Arrangement.spacedBy(Space.x2)) {
                    ListenKey(label = "اقتباس") { onQuote() }
                    ListenKey(label = "نسخ") {
                        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                        clipboard?.setPrimaryClip(android.content.ClipData.newPlainText("اقتباس", text))
                        onDismiss()
                    }
                    ListenKey(label = "مشاركة") {
                        val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(android.content.Intent.EXTRA_TEXT, text)
                        }
                        runCatching {
                            context.startActivity(android.content.Intent.createChooser(send, "مشاركة"))
                        }
                        onDismiss()
                    }
                }
            }
        },
        confirmButton = {
            Text(
                "اقفل",
                style = Type.label,
                color = Paper.accent,
                modifier = Modifier.clickable(onClick = onDismiss).padding(Space.x3),
            )
        },
    )
}

/** شيت اختيار واحد من كام حاجة، بنفس شكل شيت الفصول. */
@Composable
private fun ChoiceSheet(
    title: String,
    options: List<Pair<String, Boolean>>,
    onPick: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper.surface,
        title = { Text(title, style = Type.h2, color = Paper.ink) },
        text = {
            Column {
                options.forEachIndexed { i, option ->
                    val label = option.first
                    val picked = option.second
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Radius.pill))
                            .background(if (picked) Paper.accentContainer else Color.Transparent)
                            .clickable(onClickLabel = label) { onPick(i) }
                            .padding(horizontal = Space.x3, vertical = Space.x2),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(label, style = Type.body, color = Paper.ink)
                        if (picked) {
                            Spacer(Modifier.weight(1f))
                            Icon(
                                InstinctIcons.check(),
                                contentDescription = "مختار",
                                tint = Paper.accent,
                                modifier = Modifier.size(Sizes.iconSm),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Text(
                "اقفل",
                style = Type.label,
                color = Paper.accent,
                modifier = Modifier.clickable(onClick = onDismiss).padding(Space.x3),
            )
        },
    )
}

@Composable
private fun ListenKey(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(Radius.pill))
            .background(Paper.background)
            .border(Sizes.hairline, Paper.hairline, RoundedCornerShape(Radius.pill))
            .clickable(onClickLabel = label, onClick = onClick)
            .padding(horizontal = Space.x3, vertical = Space.x2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = Type.caption, color = Paper.ink)
    }
}

/** A source line shorter than this is verse, which the page centres; longer is prose. */
private const val VERSE_CHARS = 64

/** فوق: الرجوع (أعلى يمين) واسم الباب. باقي الزراير في الشريط اللي تحت. */
@Composable
private fun ReaderHeader(chapter: String, onBack: () -> Unit, onSettings: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = Space.x4, vertical = Space.x3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundKey(content = "رجوع", onClick = onBack) {
            Icon(InstinctIcons.chevronLeft(), contentDescription = "رجوع", tint = Paper.ink, modifier = Modifier.size(Sizes.iconMd).rotate(180f))
        }
        Spacer(Modifier.width(Space.x3))
        Text(
            text = chapter,
            style = Type.label,
            color = Paper.muted,
            maxLines = 1,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(Space.x3))
        RoundKey(content = "إعدادات القراءة", onClick = onSettings) {
            Icon(InstinctIcons.settings(), contentDescription = "إعدادات القراءة", tint = Paper.ink, modifier = Modifier.size(Sizes.iconSm))
        }
    }
}

/** وضع التركيز: الشاشة كلها للنص، وقفل صغير فوق شمال بيرجّع الشريط. */
@Composable
private fun FocusLock(onExit: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = Space.x4, vertical = Space.x2)) {
        RoundKey(content = "اقفل وضع التركيز", onClick = onExit) {
            Icon(
                painter = InstinctIcons.bookmark(),
                contentDescription = "اقفل وضع التركيز",
                tint = Paper.muted,
                modifier = Modifier.size(Sizes.iconSm),
            )
        }
    }
}

@Composable
private fun RoundKey(content: String, onClick: () -> Unit, icon: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(Sizes.searchButton)
            .clip(CircleShape)
            .background(Paper.surface)
            .border(Sizes.hairline, Paper.hairline, CircleShape)
            .clickable(onClickLabel = content, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { icon() }
}
