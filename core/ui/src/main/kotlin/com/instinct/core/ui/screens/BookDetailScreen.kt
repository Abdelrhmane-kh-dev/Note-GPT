package com.instinct.core.ui.screens

import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.instinct.core.ui.R
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.alpha
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.instinct.core.ui.books.Shelf
import com.instinct.core.ui.components.AutoSizeText
import com.instinct.core.ui.components.CoverImage
import com.instinct.core.ui.components.sharedCover
import com.instinct.core.ui.components.AppBottomBar
import com.instinct.core.ui.components.MiniPlayer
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

/**
 * صفحة الكتاب: هيدر غامق بحواف سفلية مستديرة والغلاف طالع منه، إحصاءين على جنبيه،
 * الاسم والمؤلف، زرارين دائريين + «ابدأ القراءة»، نبذة، تقييم شخصي محلي، والاقتباسات.
 */
@Composable
fun BookDetailScreen(
    info: BookInfo,
    actions: BookActions,
    nowPlaying: NowPlaying?,
    onOpenPlayer: () -> Unit,
    onTogglePlay: () -> Unit,
    selectedTab: Int = 0,
    onSelectTab: (Int) -> Unit = {},
    titleFont: androidx.compose.ui.text.font.FontFamily? = null,
    initialScroll: Int = 0,
) {
    val book = info.book
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val heroAlpha by animateFloatAsState(if (entered) 1f else 0f, tween(220), label = "hero-alpha")
    val bodyAlpha by animateFloatAsState(if (entered) 1f else 0f, tween(260, delayMillis = 90), label = "body-alpha")
    val bodyShift by animateFloatAsState(if (entered) 0f else 24f, tween(280, delayMillis = 90), label = "body-shift")
    Column(modifier = Modifier.fillMaxSize().background(Paper.background)) {
        Box(modifier = Modifier.weight(1f)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState(initialScroll)),
        ) {
            Column(modifier = Modifier.alpha(heroAlpha)) {
                DetailHero(info = info, onBack = actions.onBack)
            }
            Column(
                modifier = Modifier
                    .padding(horizontal = Space.x5)
                    .alpha(bodyAlpha)
                    .offset(y = bodyShift.dp),
            ) {
                AutoSizeText(
                    text = book.title,
                    style = (if (titleFont == null) Type.h1 else Type.h1.copy(fontFamily = titleFont))
                        .copy(letterSpacing = 0.sp),
                    color = Paper.ink,
                    align = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(0.86f).align(Alignment.CenterHorizontally),
                )
                Spacer(Modifier.height(Space.x1))
                AutoSizeText(
                    text = book.author,
                    style = Type.body,
                    color = Paper.muted,
                    align = TextAlign.Center,
                    maxChars = com.instinct.core.ui.theme.Rules.authorMaxChars,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(Space.x5))
                ActionRow(info = info, actions = actions)
                if (info.chapters.size > 1) {
                    Spacer(Modifier.height(Space.x4))
                    // الفصول صف واحد بيتفتح ويقفل في مكانه، والسهم بيتقلب.
                    var open by remember { mutableStateOf(false) }
                    Column {
                        Pressable(onClick = { open = !open }, content = "الفصول") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(Radius.pill))
                                    .background(Paper.surface)
                                    .border(Sizes.hairline, Paper.hairline, RoundedCornerShape(Radius.pill))
                                    .padding(horizontal = Space.x4, vertical = Space.x3),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("الفصول", style = Type.label, color = Paper.ink)
                                Spacer(Modifier.width(Space.x2))
                                Text(Numerals.of(info.chapters.size), style = Type.caption, color = Paper.muted)
                                Spacer(Modifier.weight(1f))
                                Icon(
                                    painter = InstinctIcons.chevronLeft(),
                                    contentDescription = if (open) "اقفل الفصول" else "افتح الفصول",
                                    tint = Paper.muted,
                                    modifier = Modifier
                                        .size(Sizes.iconSm)
                                        .rotate(if (open) -90f else 90f),
                                )
                            }
                        }
                        if (open) {
                            Spacer(Modifier.height(Space.x2))
                            Column(verticalArrangement = Arrangement.spacedBy(Space.x2)) {
                                info.chapters.forEachIndexed { index, title ->
                                    ChapterButton(
                                        index = index + 1,
                                        title = title,
                                        minutes = info.chapterMinutes.getOrElse(index) { 0 },
                                        active = index == info.activeChapter,
                                        onClick = { actions.onChapter(index) },
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(Space.x5))
                RatingCard(review = info.review, onReview = actions.onReview, onFinished = { actions.onShelf(Shelf.Finished) })
                // اقتباسات الكتاب ده بس: زرار بيفتح القسم في مكانه، ولو مفيش يبقى «لسه ماتعملش».
                Spacer(Modifier.height(Space.x3))
                BookQuotes(info = info, onOpen = actions.onQuote, onAll = actions.onQuotes)
                Spacer(Modifier.height(Space.x12))
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(Space.x8)
                .background(
                    Brush.verticalGradient(
                        0f to Paper.background.copy(alpha = 0f),
                        0.45f to Paper.background,
                        1f to Paper.background,
                    ),
                ),
        )
        }
        // صفحة الكتاب بتتفتح لوحدها: زرار رجوع بس، مفيش شريط سفلي ولا مشغل صغير فوق الفصول.
    }
}

/**
 * بلوك الغلاف: الخلفية الكريمية بتقف قبل آخر ربع من الغلاف، فالغلاف بيطلّ منها
 * وربعه بينزل على خلفية الصفحة، والحد السفلي للبلوك بيعدّي وراه.
 */
@Composable
private fun DetailHero(info: BookInfo, onBack: () -> Unit) {
    val shape = RoundedCornerShape(bottomStart = Radius.card, bottomEnd = Radius.card)
    val coverHeight = Sizes.detailCoverWidth / Sizes.coverAspect
    val overlap = coverHeight * 0.25f
    val headHeight = Space.x4 + Sizes.searchButton + Space.x3 + 20.dp + Space.x3
    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(headHeight + coverHeight - overlap)
                .clip(shape)
                .background(Paper.heroCream),
        )
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth().padding(top = Space.x4, start = Space.x4)) {
                Pressable(onClick = onBack, content = "رجوع") {
                    Box(
                        modifier = Modifier
                            .size(Sizes.searchButton)
                            .clip(CircleShape)
                            .background(Paper.surface),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = InstinctIcons.chevronLeft(),
                            contentDescription = "رجوع",
                            tint = Paper.ink,
                            modifier = Modifier.size(Sizes.iconMd),
                        )
                    }
                }
            }
            Spacer(Modifier.height(Space.x3))
            // الأرقام جوه البلوك الكريمي فوق الغلاف، متوازنة معاه.
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = Space.x6),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Stat(icon = InstinctIcons.bookOpen(), text = "${Numerals.of(info.pageCount)} صفحة")
                Spacer(Modifier.width(Space.x5))
                Stat(icon = InstinctIcons.headphones(), text = "${Numerals.of(info.minutes)} دقيقة")
            }
            Spacer(Modifier.height(Space.x3))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                // هالة ناعمة ورا الغلاف: بتراكوتا شفاف وبتتلاشى للصفر، فمفيش أي حد باين.
                Box(
                    modifier = Modifier
                        .width(Sizes.detailCoverWidth * 1.4f)
                        .aspectRatio(1f)
                        .drawBehind {
                            val r = size.minDimension / 2f
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Paper.accent.copy(alpha = 0.08f),
                                        Paper.accent.copy(alpha = 0.03f),
                                        androidx.compose.ui.graphics.Color.Transparent,
                                    ),
                                    center = center,
                                    radius = r,
                                ),
                                radius = r,
                                center = center,
                            )
                        },
                )
                CoverImage(
                    cover = info.book.cover,
                    description = info.book.title,
                    modifier = Modifier
                        .width(Sizes.detailCoverWidth)
                        .aspectRatio(Sizes.coverAspect)
                        .sharedCover(info.book.id)
                        .premiumShadow(RoundedCornerShape(Radius.card), Shadows.card)
                        .clip(RoundedCornerShape(Radius.card))
                        .border(
                            width = Sizes.hairline,
                            color = Paper.ink.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(Radius.card),
                        ),
                )
            }
        }
    }
}

@Composable
private fun Stat(icon: androidx.compose.ui.graphics.painter.Painter, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(painter = icon, contentDescription = null, tint = Paper.ink.copy(alpha = 0.6f), modifier = Modifier.size(Sizes.iconSm))
        Spacer(Modifier.width(Space.x1))
        Text(text, style = Type.caption, color = Paper.ink.copy(alpha = 0.7f))
    }
}

/** «اقرأ» دايمًا، و«استمع» جنبه لو الكتاب فيه تسجيل — بقرار شجرة الزراير v2. */
@Composable
private fun ActionRow(info: BookInfo, actions: BookActions) {
    val hasAudio = info.hasNarration
    Row(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.x2),
    ) {
        Pressable(onClick = actions.onRead, content = "اقرأ", modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth().fillMaxHeight()
                    .clip(RoundedCornerShape(Radius.pill)).background(Paper.accent),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(InstinctIcons.bookOpen(), contentDescription = null, tint = Paper.surface, modifier = Modifier.size(Sizes.iconSm))
                Spacer(Modifier.width(Space.x2))
                Text("اقرأ", style = Type.label, color = Paper.surface)
            }
        }
        if (hasAudio) {
            Pressable(onClick = actions.onListen, content = "استمع", modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth().fillMaxHeight()
                        .clip(RoundedCornerShape(Radius.pill)).background(Paper.surface)
                        .border(Sizes.hairline, Paper.hairline, RoundedCornerShape(Radius.pill)),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(InstinctIcons.headphones(), contentDescription = null, tint = Paper.accent, modifier = Modifier.size(Sizes.iconSm))
                    Spacer(Modifier.width(Space.x2))
                    Text("استمع", style = Type.label, color = Paper.ink)
                }
            }
        }
        // القلب: بيضيف الكتاب للمفضلة وبيتقلب معبي لما يتضغط.
        var loved by remember { mutableStateOf(info.book.shelf == Shelf.Favorite) }
        Pressable(onClick = { loved = !loved; actions.onLove() }, content = "المفضلة") {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(1f)
                    .clip(CircleShape)
                    .background(Paper.surface)
                    .border(Sizes.hairline, Paper.hairline, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = InstinctIcons.favourite(),
                    contentDescription = "المفضلة",
                    tint = if (loved) Paper.accent else Paper.ink.copy(alpha = 0.7f),
                    modifier = Modifier.size(Sizes.iconSm),
                )
            }
        }
    }
}

/** اقتباسات الكتاب: زرار بيفتح قايمة اقتباسات الكتاب ده، أو بيقول إنها لسه ماتعملتش. */
@Composable
private fun BookQuotes(info: BookInfo, onOpen: (Highlight) -> Unit, onAll: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Column {
        Pressable(onClick = { open = !open }, content = "اقتباسات الكتاب") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Radius.pill))
                    .background(Paper.surface)
                    .border(Sizes.hairline, Paper.hairline, RoundedCornerShape(Radius.pill))
                    .padding(horizontal = Space.x4, vertical = Space.x3),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = InstinctIcons.bookmark(),
                    contentDescription = null,
                    tint = Paper.ink.copy(alpha = 0.7f),
                    modifier = Modifier.size(Sizes.iconSm),
                )
                Spacer(Modifier.width(Space.x2))
                Text("اقتباسات الكتاب", style = Type.label, color = Paper.ink)
                if (info.highlights.isNotEmpty()) {
                    Spacer(Modifier.width(Space.x2))
                    Text(Numerals.of(info.highlights.size), style = Type.caption, color = Paper.muted)
                }
                Spacer(Modifier.weight(1f))
                Icon(
                    painter = InstinctIcons.chevronLeft(),
                    contentDescription = if (open) "اقفل" else "افتح",
                    tint = Paper.muted,
                    modifier = Modifier.size(Sizes.iconSm).rotate(if (open) -90f else 90f),
                )
            }
        }
        if (open) {
            Spacer(Modifier.height(Space.x2))
            if (info.highlights.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Radius.card))
                        .background(Paper.surface)
                        .padding(Space.x4),
                ) {
                    Text("لسه ماتعملش", style = Type.body, color = Paper.ink.copy(alpha = 0.55f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(Space.x2)) {
                    info.highlights.take(5).forEach { quote ->
                        Pressable(onClick = { onOpen(quote) }, content = "افتح الاقتباس") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(Radius.card))
                                    .background(Paper.surface)
                                    .padding(Space.x3),
                            ) {
                                Text(quote.text, style = Type.body, color = Paper.ink, maxLines = 3)
                                Text(
                                    "صفحة " + Numerals.of(quote.page),
                                    style = Type.caption,
                                    color = Paper.muted,
                                    modifier = Modifier.padding(top = Space.x1),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** صف الفصل: نفس شكل زرار «اقرأ»، بس بيوديك لأول صفحة في الفصل. */
@Composable
private fun ChapterButton(index: Int, title: String, minutes: Int, active: Boolean, onClick: () -> Unit) {
    Pressable(onClick = onClick, content = title) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.pill))
                .background(if (active) Paper.surfaceVariant else Paper.surface)
                .border(Sizes.hairline, Paper.hairline, RoundedCornerShape(Radius.pill))
                .padding(horizontal = Space.x4, vertical = Space.x3),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(Numerals.of(index), style = Type.caption, color = Paper.muted)
            Spacer(Modifier.width(Space.x3))
            Text(title, style = Type.label, color = Paper.ink, modifier = Modifier.weight(1f), maxLines = 1)
            if (minutes > 0) {
                Text("${Numerals.of(minutes)} د", style = Type.caption, color = Paper.muted)
            }
        }
    }
}

@Composable
private fun RoundAction(content: String, onClick: () -> Unit, icon: @Composable () -> Unit) {
    Pressable(onClick = onClick, content = content) {
        Box(
            modifier = Modifier
                .size(Sizes.touchTargetMin)
                .clip(CircleShape)
                .background(Paper.surface)
                .border(Sizes.hairline, Paper.hairline, CircleShape),
            contentAlignment = Alignment.Center,
        ) { icon() }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Column {
        Text(text, style = Type.h2, color = Paper.ink)
        Spacer(Modifier.height(Space.x1))
        Box(
            modifier = Modifier
                .width(Sizes.iconLg)
                .height(Sizes.hairline)
                .background(Paper.accent),
        )
    }
}

/**
 * التقييم الشخصي كما اتفقنا: لو الكتاب لسه مش متقيّم تبان شرطة وجنبها «خلصت الكتاب»،
 * ولو متقيّم تبان النجوم ورأيك. الزرار بيفتح كارت نجوم ورأي وخيار «ضيفه للكتب الخلصانة».
 */
@Composable
private fun RatingCard(
    review: com.instinct.core.ui.data.Review,
    onReview: (com.instinct.core.ui.data.Review) -> Unit,
    onFinished: () -> Unit,
) {
    val shape = RoundedCornerShape(Radius.card)
    var open by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .premiumShadow(shape, Shadows.card)
            .clip(shape)
            .background(Paper.surface)
            .padding(Space.x4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (review.stars == 0) {
            Text("—", style = Type.h2, color = Paper.muted)
            Spacer(Modifier.width(Space.x4))
            Text("تقييمك الشخصي", style = Type.label, color = Paper.ink, modifier = Modifier.weight(1f))
            Pressable(onClick = { open = true }, content = "خلصت الكتاب") {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(Radius.pill))
                        .background(Paper.accent)
                        .padding(horizontal = Space.x4, vertical = Space.x2),
                ) { Text("خلصت الكتاب", style = Type.label, color = Paper.surface) }
            }
        } else {
            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(Space.x1)) {
                    repeat(5) { index ->
                        Icon(
                            painter = if (index < review.stars) InstinctIcons.starFilled() else InstinctIcons.star(),
                            contentDescription = null,
                            tint = if (index < review.stars) Paper.accent else Paper.muted,
                            modifier = Modifier.size(Sizes.iconMd),
                        )
                    }
                }
                if (review.note.isNotBlank()) {
                    Spacer(Modifier.height(Space.x2))
                    Text(review.note, style = Type.caption, color = Paper.ink)
                }
            }
            Pressable(onClick = { open = true }, content = "تعديل التقييم") {
                Text("تعديل", style = Type.caption, color = Paper.accent)
            }
        }
    }
    if (open) {
        ReviewDialog(
            review = review,
            onDismiss = { open = false },
            onSave = { next, addToFinished ->
                onReview(next)
                if (addToFinished) onFinished()
                open = false
            },
        )
    }
}

/** كارت التقييم: بلور على التطبيق كله، الكتاب ونجوم ورأي وخيار «ضيفه للكتب الخلصانة» وX. */
@Composable
private fun ReviewDialog(
    review: com.instinct.core.ui.data.Review,
    onDismiss: () -> Unit,
    onSave: (com.instinct.core.ui.data.Review, Boolean) -> Unit,
) {
    var stars by remember { mutableStateOf(review.stars) }
    var note by remember { mutableStateOf(review.note) }
    var addToFinished by remember { mutableStateOf(true) }
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.card))
                .background(Paper.surface)
                .padding(Space.x5),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("خلصت الكتاب", style = Type.h2, color = Paper.ink, modifier = Modifier.weight(1f))
                Pressable(onClick = onDismiss, content = "إغلاق") {
                    Text("✕", style = Type.label, color = Paper.muted)
                }
            }
            Spacer(Modifier.height(Space.x4))
            Row(horizontalArrangement = Arrangement.spacedBy(Space.x2)) {
                repeat(5) { index ->
                    val star = index + 1
                    Pressable(onClick = { stars = star }, content = "$star نجوم") {
                        Icon(
                            painter = if (star <= stars) InstinctIcons.starFilled() else InstinctIcons.star(),
                            contentDescription = "$star نجوم",
                            tint = if (star <= stars) Paper.accent else Paper.muted,
                            modifier = Modifier.size(Sizes.iconLg),
                        )
                    }
                }
            }
            Spacer(Modifier.height(Space.x4))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Radius.input))
                    .background(Paper.background)
                    .padding(Space.x3),
            ) {
                if (note.isEmpty()) {
                    Text("اكتب رأيك في الكتاب…", style = Type.caption, color = Paper.muted)
                }
                BasicTextField(
                    value = note,
                    onValueChange = { note = it },
                    textStyle = Type.caption.copy(color = Paper.ink),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(Space.x3))
            Row(
                modifier = Modifier.fillMaxWidth().clickable { addToFinished = !addToFinished },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (addToFinished) Paper.accent else Paper.surfaceVariant),
                    contentAlignment = Alignment.Center,
                ) { if (addToFinished) Text("✓", style = Type.caption, color = Paper.surface) }
                Spacer(Modifier.width(Space.x2))
                Text("ضيفه للكتب الخلصانة", style = Type.caption, color = Paper.ink)
            }
            Spacer(Modifier.height(Space.x4))
            Pressable(onClick = { onSave(review.copy(stars = stars, note = note), addToFinished) }, content = "حفظ") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Radius.pill))
                        .background(Paper.accent)
                        .padding(vertical = Space.x3),
                    contentAlignment = Alignment.Center,
                ) { Text("حفظ", style = Type.label, color = Paper.surface) }
            }
        }
    }
}

@Composable
private fun QuotesRow(count: Int, first: Highlight, onOpen: (Highlight) -> Unit) {
    val shape = RoundedCornerShape(Radius.card)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .premiumShadow(shape, Shadows.card)
            .clip(shape)
            .background(Paper.surface)
            .clickable(onClickLabel = "افتح الاقتباسات", onClick = { onOpen(first) })
            .padding(Space.x4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(InstinctIcons.bookmark(), contentDescription = null, tint = Paper.accent, modifier = Modifier.size(Sizes.iconMd))
        Spacer(Modifier.width(Space.x3))
        Text("الاقتباسات المحفوظة (${Numerals.of(count)})", style = Type.label, color = Paper.ink, modifier = Modifier.weight(1f))
        Icon(InstinctIcons.chevronLeft(), contentDescription = "افتح الاقتباسات", tint = Paper.muted, modifier = Modifier.size(Sizes.iconSm))
    }
}

@Composable
private fun StateQuestion(current: Shelf, onShelf: (Shelf) -> Unit) {
    Column {
        Text("أين وصلت مع هذا الكتاب؟", style = Type.label, color = Paper.muted)
        Spacer(Modifier.height(Space.x2))
        Row(horizontalArrangement = Arrangement.spacedBy(Space.x2), modifier = Modifier.fillMaxWidth()) {
            StatePill(
                label = "أقرؤه الآن",
                on = current == Shelf.Reading,
                onClick = { onShelf(Shelf.Reading) },
                modifier = Modifier.weight(1f),
            )
            StatePill(
                label = "أنهيته",
                on = current == Shelf.Finished,
                onClick = { onShelf(Shelf.Finished) },
                modifier = Modifier.weight(1f),
            )
        }
        run {
            Spacer(Modifier.height(Space.x2))
            Pressable(onClick = { onShelf(Shelf.ToRead) }, content = "لم أبدأه بعد", modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Radius.pill))
                        .background(if (current == Shelf.ToRead) Paper.accent else Paper.surface)
                        .border(Sizes.hairline, Paper.hairline, RoundedCornerShape(Radius.pill))
                        .padding(vertical = Space.x3),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("لم أبدأه بعد", style = Type.label, color = if (current == Shelf.ToRead) Paper.surface else Paper.ink)
                }
            }
        }
    }
}

@Composable
private fun StatePill(label: String, on: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Pressable(onClick = onClick, content = label, modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.pill))
                .background(if (on) Paper.accent else Paper.surface)
                .border(Sizes.hairline, if (on) Paper.accent else Paper.hairline, RoundedCornerShape(Radius.pill))
                .padding(vertical = Space.x3),
            contentAlignment = Alignment.Center,
        ) {
            Text(label, style = Type.caption, color = if (on) Paper.surface else Paper.ink)
        }
    }
}

@Composable
private fun ChapterRow(index: Int, title: String, minutes: Int, active: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "افتح $title", onClick = onClick)
            .padding(vertical = Space.x2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = Numerals.of(index).padStart(2, '0'),
            style = Type.caption,
            color = if (active) Paper.accent else Paper.muted,
        )
        Spacer(Modifier.width(Space.x3))
        Text(
            text = title,
            style = Type.body,
            color = if (active) Paper.ink else Paper.muted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text("${Numerals.of(minutes)} د", style = Type.caption, color = Paper.muted)
    }
}
