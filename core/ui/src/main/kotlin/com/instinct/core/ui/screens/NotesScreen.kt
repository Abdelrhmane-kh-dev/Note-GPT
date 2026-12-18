package com.instinct.core.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.draw.clip
import com.instinct.core.ui.components.MainScreenFrame
import com.instinct.core.ui.components.NowPlaying
import com.instinct.core.ui.components.Pressable
import com.instinct.core.ui.components.premiumShadow
import com.instinct.core.ui.data.Highlight
import com.instinct.core.ui.icons.InstinctIcons
import com.instinct.core.ui.text.Numerals
import com.instinct.core.ui.theme.Paper
import com.instinct.core.ui.theme.Radius
import com.instinct.core.ui.theme.Shadows
import com.instinct.core.ui.theme.Sizes
import com.instinct.core.ui.theme.Space
import com.instinct.core.ui.theme.Type
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * ملاحظاتي: كل اقتباس حفظه القارئ من صفحة حقيقية، بنصه واسم الكتاب وفصله وتاريخه،
 * والضغط على الاقتباس يفتح صفحته في الكتاب.
 */
@Composable
fun NotesScreen(
    highlights: List<Highlight>,
    titles: Map<String, String>,
    accountName: String,
    nowPlaying: NowPlaying?,
    onAccount: () -> Unit,
    onSettings: () -> Unit,
    onSelectTab: (Int) -> Unit,
    onOpenPlayer: () -> Unit,
    onTogglePlay: () -> Unit,
    onOpenQuote: (Highlight) -> Unit,
    onRemove: (Highlight) -> Unit,
    authors: Map<String, String> = emptyMap(),
) {
    var query by remember { mutableStateOf("") }
    var filterBook by remember { mutableStateOf<String?>(null) }
    var selecting by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Set<String>>(emptySet()) }
    var sharing by remember { mutableStateOf<Highlight?>(null) }
    val shown = highlights.filter { highlight ->
        (filterBook == null || highlight.bookId == filterBook) &&
            (query.isBlank() || highlight.text.contains(query, ignoreCase = true) ||
                titles[highlight.bookId].orEmpty().contains(query, ignoreCase = true))
    }
    MainScreenFrame(
        title = "اقتباساتي",
        accountName = accountName,
        onAccount = onAccount,
        onSettings = onSettings,
        selectedTab = 2,
        onSelectTab = onSelectTab,
        nowPlaying = null,
        onOpenPlayer = onOpenPlayer,
        onTogglePlay = onTogglePlay,
    ) { inset ->
        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(horizontal = Space.x5)) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(Sizes.searchButton)
                        .clip(RoundedCornerShape(Radius.pill)).background(Paper.surface)
                        .border(Sizes.hairline, Paper.hairline, RoundedCornerShape(Radius.pill))
                        .padding(horizontal = Space.x4),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = Type.body.copy(color = Paper.ink),
                        modifier = Modifier.fillMaxWidth(),
                        decorationBox = { inner ->
                            if (query.isEmpty()) Text("ابحث في اقتباساتك…", style = Type.caption, color = Paper.muted)
                            inner()
                        },
                    )
                }
                Spacer(Modifier.height(Space.x3))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(Space.x2),
                ) {
                    FilterChip("كل الكتب", filterBook == null) { filterBook = null }
                    titles.entries.distinctBy { it.key }.forEach { (id, title) ->
                        FilterChip(title, filterBook == id) { filterBook = id }
                    }
                    FilterChip(if (selecting) "إلغاء التحديد" else "تحديد", selecting) {
                        selecting = !selecting
                        if (!selecting) selected = emptySet()
                    }
                    if (selecting && selected.isNotEmpty()) {
                        FilterChip("حذف المحدد", false) {
                            highlights.filter { it.encode() in selected }.forEach(onRemove)
                            selected = emptySet()
                            selecting = false
                        }
                    }
                }
                Spacer(Modifier.height(Space.x3))
            }
        if (shown.isEmpty()) {
            EmptyNotes(bottom = inset)
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = Space.x5,
                    end = Space.x5,
                    top = Space.x2,
                    bottom = inset,
                ),
                verticalArrangement = Arrangement.spacedBy(Space.x3),
            ) {
                items(shown, key = { it.encode() }) { highlight ->
                    NoteCard(
                        highlight = highlight,
                        bookTitle = titles[highlight.bookId].orEmpty(),
                        selecting = selecting,
                        selected = highlight.encode() in selected,
                        onToggleSelect = {
                            selected = if (highlight.encode() in selected) {
                                selected - highlight.encode()
                            } else {
                                selected + highlight.encode()
                            }
                        },
                        onShare = { sharing = highlight },
                        onOpen = { onOpenQuote(highlight) },
                        onRemove = { onRemove(highlight) },
                    )
                }
            }
        }
        }
    }
    val toShare = sharing
    if (toShare != null) {
        QuoteShareDialog(
            highlight = toShare,
            bookTitle = titles[toShare.bookId].orEmpty(),
            author = authors[toShare.bookId].orEmpty(),
            onDismiss = { sharing = null },
        )
    }
}

@Composable
private fun FilterChip(label: String, on: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier.clip(RoundedCornerShape(Radius.pill))
            .background(if (on) Paper.accent else Paper.surface)
            .border(Sizes.hairline, Paper.hairline, RoundedCornerShape(Radius.pill))
            .clickable(onClickLabel = label, onClick = onClick)
            .padding(horizontal = Space.x3, vertical = Space.x2),
    ) {
        Text(label, style = Type.caption, color = if (on) Paper.onSecondary else Paper.ink)
    }
}

@Composable
private fun NoteCard(
    highlight: Highlight,
    bookTitle: String,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
    selecting: Boolean = false,
    selected: Boolean = false,
    onToggleSelect: () -> Unit = {},
    onShare: () -> Unit = {},
) {
    val shape = RoundedCornerShape(Radius.card)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .premiumShadow(shape, Shadows.card)
            .clip(shape)
            .background(Paper.surface)
            .clickable(onClickLabel = "افتح الاقتباس", onClick = { if (selecting) onToggleSelect() else onOpen() })
            .padding(Space.x4),
    ) {
        // The quote is capped so the card always keeps room for where it came from.
        Text(
            text = "« ${capQuote(highlight.text)} »",
            style = Type.reading.copy(fontSize = Type.body.fontSize),
            color = Paper.ink,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(Space.x3))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bookTitle.ifEmpty { highlight.bookId },
                    style = Type.label,
                    color = Paper.ink,
                )
                Text(
                    text = "${highlight.chapter} · صفحة ${Numerals.of(highlight.page)} · ${dateOf(highlight.savedAt)}",
                    style = Type.caption,
                    color = Paper.muted,
                )
            }
            if (selecting) {
                Text(
                    if (selected) "محدد" else "حدد",
                    style = Type.caption,
                    color = if (selected) Paper.accent else Paper.muted,
                    modifier = Modifier.clickable(onClick = onToggleSelect).padding(Space.x2),
                )
            }
            Pressable(onClick = onShare, content = "مشاركة الاقتباس") {
                Box(
                    modifier = Modifier.size(Sizes.touchTargetMin).clip(CircleShape).background(Paper.background),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("مشاركة", style = Type.caption, color = Paper.accent)
                }
            }
            Pressable(onClick = onRemove, content = "احذف الاقتباس") {
                Box(
                    modifier = Modifier
                        .size(Sizes.touchTargetMin)
                        .clip(CircleShape)
                        .background(Paper.background),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = InstinctIcons.bookmark(),
                        contentDescription = "احذف الاقتباس",
                        tint = Paper.accent,
                        modifier = Modifier.size(Sizes.iconSm),
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyNotes(bottom: androidx.compose.ui.unit.Dp) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Space.x6)
            .padding(bottom = bottom),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("لسه مفيش اقتباسات", style = Type.cardTitle, color = Paper.ink)
        Spacer(Modifier.height(Space.x2))
        Text(
            text = "افتح أي كتاب، وفي القارئ دوس علامة الحفظ — الاقتباس هيظهر هنا بنصه وصفحته.",
            style = Type.body,
            color = Paper.muted,
        )
    }
}

/** Cut a long passage at a whole word, so the card never ends mid-word, then a single ellipsis. */
private fun capQuote(text: String, max: Int = 110): String {
    if (text.length <= max) return text
    val cut = text.take(max)
    val space = cut.lastIndexOf(' ')
    val whole = if (space > max / 2) cut.substring(0, space) else cut
    return whole.trimEnd('،', ' ', '.', '؛', ':') + "…"
}

private fun dateOf(millis: Long): String {
    val formatter = DateTimeFormatter.ofPattern("d MMM", Locale("ar"))
    return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(formatter)
}
