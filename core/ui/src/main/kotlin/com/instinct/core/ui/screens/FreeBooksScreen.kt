package com.instinct.core.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.clip
import com.instinct.core.ui.components.AutoSizeText
import com.instinct.core.ui.components.CoverImage
import com.instinct.core.ui.components.MainScreenFrame
import com.instinct.core.ui.components.NowPlaying
import com.instinct.core.ui.components.Pressable
import com.instinct.core.ui.components.premiumShadow
import com.instinct.core.ui.icons.InstinctIcons
import com.instinct.core.ui.text.Numerals
import com.instinct.core.ui.theme.Paper
import com.instinct.core.ui.theme.Radius
import com.instinct.core.ui.theme.Shadows
import com.instinct.core.ui.theme.Sizes
import com.instinct.core.ui.theme.Space
import com.instinct.core.ui.theme.Type

/**
 * كتب مجانية: بحث، تصنيفات نصية بخط سفلي، كارت كتاب مميز، ومختارات أفقية.
 * كل كتاب هنا من مكتبة التطبيق المعتمدة، والزرار بيضيفه لرف القارئ فعلًا.
 */
@Composable
fun FreeBooksScreen(
    books: List<LibraryBook>,
    accountName: String,
    nowPlaying: NowPlaying?,
    onAccount: () -> Unit,
    onSettings: () -> Unit,
    onBack: () -> Unit = {},
    onSelectTab: (Int) -> Unit,
    onOpenPlayer: () -> Unit,
    onTogglePlay: () -> Unit,
    onAdd: (String) -> Unit,
    onOpenBook: (String) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var added by remember { mutableStateOf<Set<String>>(emptySet()) }
    var category by remember { mutableStateOf("الكل") }
    val categories = listOf("الكل") + books.map { it.category }.distinct().filter { it.isNotBlank() }
    val visible = books.filter { book ->
        (category == "الكل" || book.category == category) &&
            (query.isBlank() || book.title.contains(query, ignoreCase = true) || book.author.contains(query, ignoreCase = true))
    }
    MainScreenFrame(
        title = "كتب جاهزة",
        accountName = accountName,
        onAccount = onAccount,
        onSettings = null,
        showAccount = false,
        showBar = false,
        selectedTab = 0,
        onSelectTab = onSelectTab,
        nowPlaying = nowPlaying,
        onOpenPlayer = onOpenPlayer,
        onTogglePlay = onTogglePlay,
        onBack = onBack,
    ) { inset ->
        val listState = androidx.compose.foundation.lazy.rememberLazyListState()
        androidx.compose.runtime.LaunchedEffect(category, query) {
            listState.animateScrollToItem(0)
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(bottom = inset),
            state = listState,
            contentPadding = PaddingValues(top = Space.x2, bottom = Space.x2),
        ) {
            item {
                SearchField(query = query, onQuery = { query = it })
                Spacer(Modifier.height(Space.x3))
                CategoryRow(categories = categories, selected = category, onSelect = { category = it })
                Spacer(Modifier.height(Space.x4))
            }
            // الكتب بس: كل كتاب في صف، غلاف وعنوان ومؤلف وزرار «تنزيل»، والشارة على اللي ليها.
            if (visible.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(Space.x6),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("مفيش كتب مطابقة", style = Type.h2, color = Paper.ink)
                        Spacer(Modifier.height(Space.x2))
                        Text("جرّب كلمة تانية أو تصنيف تاني.", style = Type.caption, color = Paper.muted)
                    }
                }
            }
            items(visible, key = { "row-${it.id}" }) { book ->
                Box(Modifier.animateItem()) {
                    ExploreRow(
                        book = book,
                        added = book.id in added,
                        onOpen = { onOpenBook(book.id) },
                        onAdd = { added = added + book.id; onAdd(book.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun Key(description: String, onClick: () -> Unit, icon: @Composable () -> Unit) {
    Pressable(onClick = onClick, content = description) {
        Box(
            modifier = Modifier
                .size(Sizes.searchButton)
                .clip(CircleShape)
                .background(Paper.surface)
                .border(Sizes.hairline, Paper.hairline, CircleShape),
            contentAlignment = Alignment.Center,
        ) { icon() }
    }
}

@Composable
private fun SearchField(query: String, onQuery: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Space.x5)
            .clip(RoundedCornerShape(Radius.pill))
            .background(Paper.surface)
            .border(Sizes.hairline, Paper.hairline, RoundedCornerShape(Radius.pill))
            .padding(horizontal = Space.x4, vertical = Space.x3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(InstinctIcons.search(), contentDescription = "بحث", tint = Paper.muted, modifier = Modifier.size(Sizes.iconMd))
        Spacer(Modifier.width(Space.x3))
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text("ابحث عن كتاب أو مؤلف…", style = Type.caption, color = Paper.muted)
            }
            BasicTextField(
                value = query,
                onValueChange = onQuery,
                singleLine = true,
                textStyle = Type.caption.copy(color = Paper.ink),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** التصنيفات نص، والنشط تحته خط سميك بلون الهوية. */
@Composable
private fun CategoryRow(categories: List<String>, selected: String, onSelect: (String) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = Space.x5),
        horizontalArrangement = Arrangement.spacedBy(Space.x5),
    ) {
        items(categories, key = { it }) { label ->
            val on = label == selected
            Box(
                modifier = Modifier.height(38.dp).clip(RoundedCornerShape(Radius.pill))
                    .background(if (on) Paper.accent else Paper.surfaceVariant)
                    .clickable(onClickLabel = label) { onSelect(label) }
                    .padding(horizontal = Space.x4),
                contentAlignment = Alignment.Center,
            ) {
                Text(label, style = Type.label, color = if (on) Paper.onSecondary else Paper.ink)
            }
        }
    }
}

/** الكارت المميز: خلفية هادية، غلاف كبير، وكارت أبيض تحته من غير أي تراكب. */
@Composable
private fun FeaturedBook(book: LibraryBook, onOpen: () -> Unit, onAdd: () -> Unit) {
    val shape = RoundedCornerShape(Radius.card)
    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = Space.x5)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Paper.surfaceVariant)
                .padding(top = Space.x6, bottom = Space.x5),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CoverImage(
                cover = book.cover,
                description = book.title,
                modifier = Modifier
                    .width(Sizes.featuredCoverWidth)
                    .aspectRatio(Sizes.coverAspect)
                    .premiumShadow(RoundedCornerShape(Radius.chip), Shadows.card)
                    .clip(RoundedCornerShape(Radius.chip)),
            )
            Spacer(Modifier.height(Space.x5))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Space.x3)
                    .premiumShadow(shape, Shadows.card)
                    .clip(shape)
                    .background(Paper.surface)
                    .clickable(onClickLabel = "افتح ${book.title}", onClick = onOpen)
                    .padding(Space.x4),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        AutoSizeText(text = book.title, style = Type.h2, color = Paper.ink)
                        Text(book.author, style = Type.caption, color = Paper.muted, maxLines = 1)
                    }
                    Badge(text = "معتمد")
                }
                Spacer(Modifier.height(Space.x3))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(InstinctIcons.headphones(), contentDescription = null, tint = Paper.muted, modifier = Modifier.size(Sizes.iconSm))
                    Spacer(Modifier.width(Space.x1))
                    Text(
                        text = "نص وصوت الجهاز · ${Numerals.of(book.minutes)} دقيقة",
                        style = Type.caption,
                        color = Paper.muted,
                        modifier = Modifier.weight(1f),
                    )
                    Pressable(onClick = onAdd, content = "تنزيل ${book.title}") {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(Radius.pill))
                                .background(Paper.accent)
                                .padding(horizontal = Space.x4, vertical = Space.x2),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(InstinctIcons.plus(), contentDescription = null, tint = Paper.surface, modifier = Modifier.size(Sizes.iconSm))
                            Spacer(Modifier.width(Space.x1))
                            Text("تنزيل", style = Type.label, color = Paper.surface)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Badge(text: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(Radius.pill))
            .background(Paper.surfaceVariant)
            .padding(horizontal = Space.x2, vertical = Space.x1),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(InstinctIcons.check(), contentDescription = null, tint = Paper.accent, modifier = Modifier.size(Sizes.iconSm))
        Spacer(Modifier.width(Space.x1))
        Text(text, style = Type.caption, color = Paper.ink)
    }
}

@Composable
private fun SectionLine(title: String, action: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = Space.x5),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = Type.h2, color = Paper.ink, modifier = Modifier.weight(1f))
        Text(action, style = Type.caption, color = Paper.muted)
    }
}

@Composable
private fun ShelfCell(book: LibraryBook, onOpen: () -> Unit) {
    Column(
        modifier = Modifier
            .width(Sizes.cardCoverWidth)
            .clickable(onClickLabel = "افتح ${book.title}", onClick = onOpen),
    ) {
        CoverImage(
            cover = book.cover,
            description = book.title,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(Sizes.coverAspect)
                .clip(RoundedCornerShape(Radius.chip)),
        )
        Spacer(Modifier.height(Space.x2))
        AutoSizeText(text = book.title, style = Type.label, color = Paper.ink)
        Text(book.author, style = Type.caption, color = Paper.muted, maxLines = 1)
    }
}

@Composable
private fun ExploreRow(book: LibraryBook, onOpen: () -> Unit, onAdd: () -> Unit, added: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "افتح ${book.title}", onClick = onOpen)
            .padding(horizontal = Space.x5, vertical = Space.x3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CoverImage(
            cover = book.cover,
            description = book.title,
            modifier = Modifier
                .width(Sizes.rowCoverWidth)
                .aspectRatio(Sizes.coverAspect)
                .clip(RoundedCornerShape(Radius.chip)),
        )
        Spacer(Modifier.width(Space.x4))
        Column(modifier = Modifier.weight(1f)) {
            AutoSizeText(text = book.title, style = Type.h2, color = Paper.ink)
            Spacer(Modifier.height(Space.x1))
            Text(book.author, style = Type.caption, color = Paper.muted, maxLines = 1)
            Spacer(Modifier.height(Space.x1))
            Text(
                text = if (book.chapterCount > 1) "${Numerals.chapters(book.chapterCount)} · ${Numerals.of(book.minutes)} دقيقة" else "${Numerals.of(book.minutes)} دقيقة",
                style = Type.caption,
                color = Paper.muted,
            )
            Spacer(Modifier.height(Space.x2))
            Badge(text = "معتمد")
        }
        Pressable(onClick = { if (!added) onAdd() }, content = if (added) "في مكتبتك" else "تنزيل ${book.title}") {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(Radius.pill))
                    .background(if (added) Paper.accentContainer else Paper.surfaceVariant)
                    .padding(horizontal = Space.x3, vertical = Space.x1),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    if (added) InstinctIcons.check() else InstinctIcons.plus(),
                    contentDescription = null,
                    tint = if (added) Paper.accent else Paper.ink,
                    modifier = Modifier.size(Sizes.iconSm),
                )
                Spacer(Modifier.width(Space.x1))
                Text(if (added) "في مكتبتك" else "تنزيل", style = Type.caption, color = Paper.ink)
            }
        }
    }
}
