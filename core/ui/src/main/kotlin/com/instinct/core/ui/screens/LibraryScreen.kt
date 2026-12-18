package com.instinct.core.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.instinct.core.ui.R
import com.instinct.core.ui.books.Shelf
import com.instinct.core.ui.components.AppBottomBar
import com.instinct.core.ui.components.MiniPlayer
import com.instinct.core.ui.components.CoverImage
import com.instinct.core.ui.components.premiumShadow
import com.instinct.core.ui.components.NowPlaying
import com.instinct.core.ui.theme.ArabicFont
import com.instinct.core.ui.theme.DisplayFont
import com.instinct.core.ui.theme.Paper
import com.instinct.core.ui.theme.Shadows
import com.instinct.core.ui.theme.Sizes
import com.instinct.core.ui.theme.Space

/** ستايلات قديمة لسه بتتنادى من الاختبارات؛ الشاشة بقت بلون واحد. */
enum class LibraryStyle { Dark, Paper, Cover }

private val PagePad = 24.dp

private val BookWidth = 96.dp

private val ScreenTitle = TextStyle(
    fontFamily = DisplayFont,
    fontWeight = FontWeight.Bold,
    fontSize = 34.sp,
    lineHeight = 46.sp,
)

private val SectionTitle = TextStyle(
    fontFamily = DisplayFont,
    fontWeight = FontWeight.Bold,
    fontSize = 19.sp,
    lineHeight = 26.sp,
)

private val BodyBold = TextStyle(
    fontFamily = ArabicFont,
    fontWeight = FontWeight.SemiBold,
    fontSize = 13.sp,
    lineHeight = 19.sp,
)

private val BodyMuted = TextStyle(
    fontFamily = ArabicFont,
    fontWeight = FontWeight.Normal,
    fontSize = 11.5.sp,
    lineHeight = 17.sp,
)

private val TabText = TextStyle(
    fontFamily = ArabicFont,
    fontWeight = FontWeight.SemiBold,
    fontSize = 14.sp,
)

/**
 * مكتبتي: الهيدر بحساب المستخدم وزر «كتب جاهزة» والبحث والإعدادات،
 * عنوان كبير، تابتين (أقرؤها / أنهيتها)، رف خشب بثلاث أغلفة في الصف،
 * ثم «كل الكتب» بقائمة صفوف، وشريط سفلي بتلاتة عناصر وزر إضافة برتقالي.
 */
@Composable
fun LibraryScreen(
    books: List<LibraryBook>,
    lastBook: LibraryBook,
    accountName: String,
    nowPlaying: NowPlaying?,
    onAccount: () -> Unit,
    onSettings: () -> Unit,
    onSelectTab: (Int) -> Unit,
    onOpenPlayer: () -> Unit,
    onTogglePlay: () -> Unit,
    onSkipBack: () -> Unit,
    onSkipForward: () -> Unit,
    onAddBook: () -> Unit,
    onClosePlayer: () -> Unit,
    onOpenBook: (String) -> Unit,
    onContinue: (String) -> Unit = onOpenBook,
    onFreeBooks: () -> Unit = {},
    updateVersion: String? = null,
    updateNotes: String = "",
    onUpdate: () -> Unit = {},
    style: LibraryStyle = LibraryStyle.Paper,
    /** للقطات: بيفتح الرف الأخير عشان يبان إنه بيخلص قبل المشغل الصغير. */
    scrollToEnd: Boolean = false,
) {
    var tab by remember { mutableStateOf(0) }
    var query by remember { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }

    // ثلاث تابات بقرار شجرة الزراير v2: أقرؤها / مفضلة / خلصتها.
    val shelf = when (tab) { 0 -> Shelf.Reading; 1 -> Shelf.Favorite; else -> Shelf.Finished }
    val filtered = books.filter { book ->
        val onShelf = book.shelf == shelf || (tab == 0 && book.progress > 0f && book.shelf != Shelf.Finished)
        onShelf && (query.isBlank() || book.title.contains(query, ignoreCase = true) ||
            book.author.contains(query, ignoreCase = true))
    }
    val pool = filtered
    val rows = pool.distinctBy { it.id }.chunked(3)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to Paper.background,
                    0.6f to Paper.background,
                    1f to Paper.heroCream,
                ),
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(top = Space.x4),
    ) {
        val listState = androidx.compose.foundation.lazy.rememberLazyListState()
        androidx.compose.runtime.LaunchedEffect(scrollToEnd, rows.size) {
            if (scrollToEnd && rows.isNotEmpty()) listState.scrollToItem(rows.size)
        }
        androidx.compose.foundation.layout.Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().testTag("shelf-list"),
            // الشريط والمشغل الصغير تحت القائمة في نفس العمود، مش فوقها،
            // فآخر رف بيخلص قبلهم من غير ما يتقطع، والمسافة الزيادة كانت بتعمل فراغ ميت.
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = Space.x6),
        ) {
            item {
                Column(modifier = Modifier.padding(horizontal = PagePad)) {
                    TopRow(
                        accountName = accountName,
                        searching = searching,
                        query = query,
                        onQuery = { query = it },
                        onAccount = onAccount,
                        onSettings = onSettings,
                        onFreeBooks = onFreeBooks,
                        onSearch = { searching = !searching; if (!searching) query = "" },
                    )
                    if (updateVersion != null) {
                        Spacer(Modifier.height(Space.x3))
                        UpdateBar(version = updateVersion, notes = updateNotes, onUpdate = onUpdate)
                    }
                    Spacer(Modifier.height(Space.x4))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("مكتبتي", style = BodyBold.copy(fontSize = 15.sp), color = Paper.ink)
                        Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(Space.x4))
                    Tabs(active = tab, onPick = { tab = it })
                    Spacer(Modifier.height(Space.x4))
                    if (tab == 0) {
                        // «إضافة كتاب» و«كتب جاهزة» جنب بعض، كل واحد نص الشاشة.
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Space.x3),
                        ) {
                            AddBookCard(onAdd = onAddBook, modifier = Modifier.weight(1f))
                            FreeBooksCard(onClick = onFreeBooks, modifier = Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(Space.x5))
                    }
                    if (rows.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = Space.x8),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                "مفيش كتب هنا لسه",
                                style = BodyBold.copy(fontSize = 15.sp), color = Paper.ink,
                            )
                            Spacer(Modifier.height(Space.x2))
                            Text(
                                "ضيف كتاب من جهازك أو من الكتب الجاهزة.",
                                style = BodyMuted.copy(fontSize = 12.sp),
                                color = Paper.ink.copy(alpha = 0.55f),
                            )
                            Spacer(Modifier.height(Space.x4))
                            AddBookCard(onAdd = onAddBook, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }
            rows.forEachIndexed { index, row ->
                item(key = "shelf-$index") {
                    Spacer(Modifier.height(Space.x1))
                    ShelfRow(
                        books = row,
                        liftedId = lastBook.id,
                        onOpen = { onOpenBook(it.id) },
                    )
                }
            }
        }
        }
        // المشغل الصغير فوق الشريط: آخر كتاب، وبيشغله من هنا.
        MiniPlayer(
            now = nowPlaying,
            onOpen = onOpenPlayer,
            onToggle = onTogglePlay,
            onSkipBack = onSkipBack,
            onSkipForward = onSkipForward,
            onClose = onClosePlayer,
        )
        // The one bottom bar the whole app wears; the library used to draw its own.
        AppBottomBar(
            selected = 0,
            onSelect = onSelectTab,
            onAdd = onAddBook,
            modifier = Modifier.padding(bottom = Space.x2),
        )
    }
}

/* ------------------------------- الهيدر ------------------------------- */

@Composable
private fun TopRow(
    accountName: String,
    searching: Boolean,
    query: String,
    onQuery: (String) -> Unit,
    onAccount: () -> Unit,
    onSettings: () -> Unit,
    onFreeBooks: () -> Unit,
    onSearch: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(44.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // يمين: الإعدادات ثم البحث
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTap(onClick = onSettings) {
                androidx.compose.material3.Icon(
                    painter = com.instinct.core.ui.icons.InstinctIcons.settings(),
                    contentDescription = "الإعدادات",
                    tint = Paper.ink,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(Space.x3))
            IconTap(onClick = onSearch) {
                androidx.compose.material3.Icon(
                    painter = com.instinct.core.ui.icons.InstinctIcons.search(),
                    contentDescription = "بحث",
                    tint = Paper.ink,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Spacer(Modifier.weight(1f))
        // شمال: الحساب والاسم والصورة
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable(onClick = onAccount),
        ) {
            Text(
                text = accountName,
                style = BodyBold.copy(fontSize = 14.sp),
                color = Paper.ink,
            )
            Spacer(Modifier.width(Space.x2))
            Avatar()
        }
    }
    if (searching) {
        Spacer(Modifier.height(Space.x3))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Paper.surface)
                .border(1.dp, Paper.hairline, RoundedCornerShape(22.dp))
                .padding(horizontal = Space.x4),
            contentAlignment = Alignment.CenterStart,
        ) {
            BasicTextField(
                value = query,
                onValueChange = onQuery,
                singleLine = true,
                textStyle = BodyBold.copy(color = Paper.ink, fontSize = 14.sp),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    if (query.isEmpty()) {
                        Text("ابحث عن كتاب أو مؤلف…", style = BodyBold.copy(fontSize = 13.sp), color = Paper.ink.copy(alpha = 0.45f))
                    }
                    inner()
                },
            )
        }
    }
}

@Composable
private fun Avatar() {
    Box(
        modifier = Modifier.size(34.dp).clip(CircleShape).background(Paper.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(20.dp)) {
            val w = size.width
            val h = size.height
            drawCircle(Paper.ink.copy(alpha = 0.35f), radius = w * 0.20f, center = Offset(w / 2f, h * 0.32f))
            drawArc(
                color = Paper.ink.copy(alpha = 0.35f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.18f, h * 0.55f),
                size = androidx.compose.ui.geometry.Size(w * 0.64f, h * 0.52f),
                style = Stroke(width = w * 0.16f, cap = StrokeCap.Round),
            )
        }
    }
}

@Composable
private fun PillButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(32.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Paper.surface)
            .border(1.dp, Paper.hairline, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = Space.x3),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = BodyBold.copy(fontSize = 12.sp), color = Paper.ink.copy(alpha = 0.8f))
    }
}

@Composable
private fun IconTap(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier.size(36.dp).clip(CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

/* -------------------------------- التابات ------------------------------- */

@Composable
private fun Tabs(active: Int, onPick: (Int) -> Unit) {
    val labels = listOf("أقرؤها", "مفضلة", "خلصتها")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(RoundedCornerShape(21.dp))
            .background(Paper.surfaceVariant)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        labels.forEachIndexed { index, label ->
            val on = index == active
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (on) Paper.surface else Color.Transparent)
                    .clickable { onPick(index) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = TabText,
                    color = if (on) Paper.accent else Paper.ink.copy(alpha = 0.45f),
                )
            }
        }
    }
}

/* --------------------------------- الرف -------------------------------- */

@Composable
private fun ShelfRow(
    books: List<LibraryBook>,
    liftedId: String,
    onOpen: (LibraryBook) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = PagePad),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            books.forEach { book ->
                val lifted = book.id == liftedId
                Box(
                    modifier = Modifier
                        .padding(horizontal = Space.x1)
                        .width(BookWidth)
                        .aspectRatio(0.66f)
                        // كل الكتب واقفة على نفس خط الرف.
                        .clickable { onOpen(book) },
                ) {
                    CoverImage(
                        cover = book.cover,
                        description = book.title,
                        author = book.author,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(3.dp)),
                    )
                }
            }
        }
        Image(
            painter = painterResource(R.drawable.shelf_plank),
            contentDescription = null,
            contentScale = androidx.compose.ui.layout.ContentScale.FillWidth,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(Space.x2))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = PagePad),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            books.forEach { book ->
                Column(
                    modifier = Modifier
                        .width(BookWidth)
                        .clickable(onClickLabel = book.title) { onOpen(book) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = book.title,
                        style = BodyBold.copy(fontSize = 12.sp, lineHeight = 16.sp),
                        color = Paper.ink,
                        // الاسم على سطرين وبعدهم نقط لو طال، مش سطر واحد مقصوص.
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )

                }
            }
        }
        Spacer(Modifier.height(Space.x6))
    }
}

/** كارت «إضافة كتاب»: نص الشاشة، بنفس مقاس وشكل كارت «كتب جاهزة» اللي جنبه. */
@Composable
private fun AddBookCard(onAdd: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Paper.surface)
            .border(1.dp, Paper.hairline, RoundedCornerShape(18.dp))
            .clickable(onClick = onAdd)
            .padding(horizontal = Space.x3, vertical = Space.x3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(34.dp).clip(CircleShape).background(Paper.accentContainer),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.material3.Icon(
                painter = com.instinct.core.ui.icons.InstinctIcons.plus(),
                contentDescription = null,
                tint = Paper.accent,
                modifier = Modifier.size(17.dp),
            )
        }
        Spacer(Modifier.width(Space.x2))
        Column(modifier = Modifier.weight(1f)) {
            Text("إضافة كتاب", style = BodyBold.copy(fontSize = 13.5.sp), color = Paper.ink, maxLines = 1)
            Text("من جهازك", style = BodyMuted.copy(fontSize = 11.sp), color = Paper.ink.copy(alpha = 0.5f), maxLines = 1)
        }
    }
}

/** كارت «كتب جاهزة»: نص الشاشة التاني، جنب كارت الإضافة. */
@Composable
private fun FreeBooksCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Paper.surface)
            .border(1.dp, Paper.hairline, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = Space.x3, vertical = Space.x3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(34.dp).clip(CircleShape).background(Paper.accentContainer),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.material3.Icon(
                painter = com.instinct.core.ui.icons.InstinctIcons.bookmark(),
                contentDescription = null,
                tint = Paper.accent,
                modifier = Modifier.size(17.dp),
            )
        }
        Spacer(Modifier.width(Space.x2))
        Column(modifier = Modifier.weight(1f)) {
            Text("كتب جاهزة", style = BodyBold.copy(fontSize = 13.5.sp), color = Paper.ink, maxLines = 1)
            Text("مختارة", style = BodyMuted.copy(fontSize = 11.sp), color = Paper.ink.copy(alpha = 0.5f), maxLines = 1)
        }
    }
}

/**
 * آخر كتاب اتفتح: حافز في أول «اقرؤها» — الغلاف والعنوان، بار رفيع من غير أي أرقام،
 * وزرار «كمّل». مفيش نسبة ولا «خلصت قد إيه».
 */
@Composable
private fun ContinueCard(book: LibraryBook, onContinue: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Paper.surface)
            .border(1.dp, Paper.hairline, RoundedCornerShape(18.dp))
            .padding(Space.x3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.width(46.dp).aspectRatio(0.66f).clip(RoundedCornerShape(4.dp))) {
            CoverImage(cover = book.cover, description = book.title, modifier = Modifier.fillMaxSize())
        }
        Spacer(Modifier.width(Space.x3))
        Column(modifier = Modifier.weight(1f)) {
            Text(book.title, style = BodyBold.copy(fontSize = 14.sp), color = Paper.ink, maxLines = 1)
            Text(book.author, style = BodyMuted, color = Paper.ink.copy(alpha = 0.5f), maxLines = 1)
            Spacer(Modifier.height(Space.x2))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Paper.surfaceVariant),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(book.progress.coerceIn(0f, 1f))
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Paper.accent),
                )
            }
        }
        Spacer(Modifier.width(Space.x3))
        Box(
            modifier = Modifier
                .height(34.dp)
                .clip(RoundedCornerShape(17.dp))
                .background(Paper.accent)
                .clickable(onClick = onContinue)
                .padding(horizontal = Space.x4),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "كمّل",
                style = BodyBold.copy(
                    fontFamily = DisplayFont,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 22.sp,
                ),
                color = Color.White,
            )
        }
    }
}

/** شريط التحديث: أيقونة التطبيق ورقم الإصدار وسطر المميزات وزرار «تحديث»، وبيختفي بعد التثبيت. */
@Composable
private fun UpdateBar(version: String, notes: String, onUpdate: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Paper.surfaceVariant)
            .padding(horizontal = Space.x3, vertical = Space.x2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(34.dp).clip(RoundedCornerShape(9.dp)).background(Paper.accent),
            contentAlignment = Alignment.Center,
        ) {
            Text("ر", style = BodyBold.copy(fontSize = 16.sp), color = Color.White)
        }
        Spacer(Modifier.width(Space.x3))
        Column(modifier = Modifier.weight(1f)) {
            Text("إصدار $version متاح", style = BodyBold.copy(fontSize = 13.sp), color = Paper.ink, maxLines = 1)
            if (notes.isNotBlank()) {
                Text(notes, style = BodyMuted, color = Paper.ink.copy(alpha = 0.55f), maxLines = 1)
            }
        }
        Spacer(Modifier.width(Space.x2))
        Box(
            modifier = Modifier
                .height(30.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(Paper.accent)
                .clickable(onClick = onUpdate)
                .padding(horizontal = Space.x3),
            contentAlignment = Alignment.Center,
        ) { Text("تحديث", style = BodyBold.copy(fontSize = 12.sp), color = Color.White) }
    }
}

/* ------------------------------ كل الكتب ------------------------------- */

@Composable
private fun BookRow(book: LibraryBook, onOpen: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(horizontal = PagePad, vertical = Space.x2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.width(38.dp).aspectRatio(0.66f).clip(RoundedCornerShape(4.dp))) {
            CoverImage(cover = book.cover, description = book.title, modifier = Modifier.fillMaxSize())
        }
        Spacer(Modifier.width(Space.x3))
        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
            Text(book.title, style = BodyBold.copy(fontSize = 14.sp), color = Paper.ink, maxLines = 1)
            Text(book.author, style = BodyMuted, color = Paper.ink.copy(alpha = 0.5f), maxLines = 1)
        }
        // The chevron sits with the row it opens, not stranded at the far edge of the page.
        Chevron(color = Paper.ink.copy(alpha = 0.35f), size = 14.dp)
    }
}

/* --------------------------------- أيقونات ------------------------------ */

@Composable
private fun SearchIcon(color: Color) {
    Canvas(modifier = Modifier.size(21.dp)) {
        val r = size.minDimension * 0.32f
        drawCircle(color, radius = r, center = Offset(size.width * 0.44f, size.height * 0.44f), style = Stroke(width = 2f))
        drawLine(
            color,
            Offset(size.width * 0.66f, size.height * 0.66f),
            Offset(size.width * 0.9f, size.height * 0.9f),
            strokeWidth = 2f,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun GearIcon(color: Color) {
    Canvas(modifier = Modifier.size(21.dp)) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension * 0.30f
        drawCircle(color, radius = r, center = c, style = Stroke(width = 2f))
        drawCircle(color, radius = size.minDimension * 0.09f, center = c)
        repeat(8) { i ->
            val a = Math.toRadians((i * 45).toDouble())
            val cos = kotlin.math.cos(a).toFloat()
            val sin = kotlin.math.sin(a).toFloat()
            val inner = r + size.minDimension * 0.03f
            val outer = size.minDimension * 0.47f
            drawLine(
                color,
                Offset(c.x + inner * cos, c.y + inner * sin),
                Offset(c.x + outer * cos, c.y + outer * sin),
                strokeWidth = 4f,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun Chevron(color: Color, size: androidx.compose.ui.unit.Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawLine(color, Offset(w * 0.62f, h * 0.2f), Offset(w * 0.32f, h * 0.5f), 1.8f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.32f, h * 0.5f), Offset(w * 0.62f, h * 0.8f), 1.8f, cap = StrokeCap.Round)
    }
}



