package com.instinct.core.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.instinct.core.ui.books.Cover
import com.instinct.core.ui.icons.InstinctIcons
import com.instinct.core.ui.text.Numerals
import com.instinct.core.ui.theme.Motion
import com.instinct.core.ui.theme.Paper
import com.instinct.core.ui.theme.Radius
import com.instinct.core.ui.theme.Shadows
import com.instinct.core.ui.theme.Sizes
import com.instinct.core.ui.theme.Space
import com.instinct.core.ui.theme.Type

/** One destination in the app bar. */
data class TabItem(val label: String, val icon: @Composable () -> androidx.compose.ui.graphics.painter.Painter)

/** The four destinations of the app bar, in reading order. */
val mainTabs: List<TabItem> = listOf(
    TabItem("مكتبتي") { InstinctIcons.library() },
    TabItem("اقتباساتي") { InstinctIcons.bookmark() },
)

/** What the mini player needs to draw itself. */
data class NowPlaying(
    val title: String,
    val author: String,
    val cover: Cover,
    val playing: Boolean,
    val progress: Float,
)

/**
 * The header every main screen wears: the account on the reading side (it opens the
 * profile), the screen's own keys and the settings gear on the other side, and the
 * title underneath. One shape for مكتبتي وكتب جاهزة واقتباساتي, so no screen invents
 * a header of its own.
 */
@Composable
fun MainTopBar(
    title: String,
    accountName: String,
    onAccount: () -> Unit,
    onSettings: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    showAccount: Boolean = true,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = Space.x5)
            .padding(top = Space.x8, bottom = Space.x4),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            // الرجوع في مكان واحد في التطبيق كله: فوق يمين، وبيشاور لبره.
            if (onBack != null) {
                Pressable(onClick = onBack, content = "رجوع") {
                    Box(
                        modifier = Modifier
                            .size(Sizes.searchButton)
                            .clip(CircleShape)
                            .background(Paper.surface)
                            .border(Sizes.hairline, Paper.hairline, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = InstinctIcons.chevronLeft(),
                            contentDescription = "رجوع",
                            tint = Paper.ink,
                            modifier = Modifier.size(Sizes.iconSm),
                        )
                    }
                }
                Spacer(Modifier.width(Space.x3))
            }
            if (showAccount) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onAccount)
                        .padding(end = Space.x1),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = accountName, style = Type.label, color = Paper.ink)
                    Spacer(Modifier.width(Space.x2))
                    Box(
                        modifier = Modifier
                            .size(Sizes.searchButton)
                            .clip(CircleShape)
                            .background(Paper.surface)
                            .border(Sizes.hairline, Paper.hairline, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = InstinctIcons.person(),
                            contentDescription = accountName,
                            tint = Paper.ink,
                            modifier = Modifier.size(Sizes.iconSm),
                        )
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            actions()
            if (onSettings != null) {
                ChromeKey(content = "الإعدادات", onClick = onSettings) {
                    Icon(
                        painter = InstinctIcons.settings(),
                        contentDescription = "الإعدادات",
                        tint = Paper.ink,
                        modifier = Modifier.size(Sizes.iconSm),
                    )
                }
            }
        }
        if (title.isNotBlank()) {
            Spacer(Modifier.height(Space.x3))
            Text(text = title, style = Type.screenTitle, color = Paper.ink)
        }
    }
}

@Composable
private fun ChromeKey(content: String, onClick: () -> Unit, icon: @Composable () -> Unit) {
    Pressable(onClick = onClick, content = content) {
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

/** A clickable surface that answers the finger with a small scale, never a dead tap. */
@Composable
fun Pressable(
    onClick: () -> Unit,
    content: String,
    modifier: Modifier = Modifier,
    scaleTo: Float = 0.96f,
    body: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) scaleTo else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "press-scale",
    )
    Box(
        modifier = modifier
            .scale(scale)
            .clickable(interactionSource = interaction, indication = null, onClickLabel = content, onClick = onClick),
    ) { body() }
}

/** الشريط السفلي: شقة بيضاء بخط رفيع، التلاتة عناصر وزر الإضافة البرتقالي في النص. */
@Composable
fun AppBottomBar(
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onAdd: () -> Unit = {},
) {
    // خانات الشريط: 0 مكتبتي، 1 إضافة، 2 اقتباساتي
    val index = selected
    Column(modifier = modifier.fillMaxWidth().background(Paper.surface)) {
        Box(modifier = Modifier.fillMaxWidth().height(Sizes.hairline).background(Paper.hairline))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(Sizes.barHeight)
                .padding(horizontal = Space.x6),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            mainTabs.forEachIndexed { tabIndex, tab ->
                if (tabIndex == 1) {
                    // زرار الإضافة صغير وجوه الشريط، بنفس ارتفاع الأيقونات، مش دايرة طالعة فوقه.
                    Box(modifier = Modifier.weight(0.7f), contentAlignment = Alignment.Center) {
                        Pressable(onClick = onAdd, content = "إضافة كتاب") {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Paper.accent),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = InstinctIcons.plus(),
                                    contentDescription = "إضافة كتاب",
                                    tint = Paper.onSecondary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
                val slot = if (tabIndex == 0) 0 else 2
                val on = slot == index
                val tint = if (on) Paper.accent else Paper.muted
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(Radius.chip))
                        .clickable(onClickLabel = tab.label) { onSelect(slot) }
                        .padding(vertical = Space.x1),
                ) {
                    Icon(
                        painter = tab.icon(),
                        contentDescription = tab.label,
                        tint = tint,
                        modifier = Modifier.size(Sizes.iconMd),
                    )
                    Spacer(Modifier.height(Space.x1))
                    Text(tab.label, style = Type.caption, color = tint)
                    // التاب المفتوح معاه بار تراكوتا قصير قريب من الاسم، عشان يبان من غير نسخة معبية.
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(16.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (on) Paper.accent else androidx.compose.ui.graphics.Color.Transparent),
                    )
                }
            }
        }
    }
}

/**
 * المشغل الصغير: غلاف صغير، اسم الكتاب، زرار تشغيل واضح، شريط تقدم رفيع، وحدود ناعمة.
 * مش صف أيقونات — اللمس على الكارت بيفتح المشغل، والقفل الصغير بيقفله.
 */
@Composable
fun MiniPlayer(
    now: NowPlaying?,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
    onSkipBack: () -> Unit = {},
    onSkipForward: () -> Unit = {},
    onClose: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = now != null,
        enter = fadeIn() + expandVertically(spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier,
    ) {
        val playing = now ?: return@AnimatedVisibility
        // المشغل جزء من الشريط: نفس العرض، حواف عليا مدورة بس، وخط رفيع بينهم.
        val shape = RoundedCornerShape(topStart = Radius.chip, topEnd = Radius.chip)
        Column(
            modifier = Modifier
                .testTag("mini-player")
                .fillMaxWidth()
                .clip(shape)
                .background(Paper.surface)
                .border(Sizes.hairline, Paper.hairline, shape)
                .clickable(onClickLabel = "افتح المشغّل", onClick = onOpen),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = Space.x3, vertical = Space.x2),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .testTag("mini-cover")
                        .size(40.dp)
                        .clip(RoundedCornerShape(Radius.chip))
                        .border(Sizes.hairline, Paper.hairline, RoundedCornerShape(Radius.chip))
                        .background(Paper.heroCream),
                ) {
                    CoverImage(
                        cover = playing.cover,
                        description = playing.title,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Spacer(Modifier.width(Space.x3))
                Column(modifier = Modifier.weight(1f)) {
                    Text(playing.title, style = Type.cellTitle, color = Paper.ink, maxLines = 1)
                    Spacer(Modifier.height(Space.x1))
                    Text(
                        text = if (playing.playing) "بيتقرأ عليك دلوقتي" else "متوقف",
                        style = Type.caption,
                        color = Paper.muted,
                        maxLines = 1,
                    )
                }
                Spacer(Modifier.width(Space.x2))
                Pressable(onClick = onToggle, content = if (playing.playing) "إيقاف" else "تشغيل") {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Paper.accent),
                        contentAlignment = Alignment.Center,
                    ) {
                        // تشغيل/إيقاف بيتقلب بحركة قصيرة بدل ما الأيقونة تنط من شكل لشكل.
                        androidx.compose.animation.AnimatedContent(
                            targetState = playing.playing,
                            transitionSpec = {
                                (androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(180)) +
                                    androidx.compose.animation.scaleIn(initialScale = 0.7f, animationSpec = androidx.compose.animation.core.tween(180)))
                                    .togetherWith(androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(120)))
                            },
                            label = "playPause",
                        ) { isPlaying ->
                            Icon(
                                painter = if (isPlaying) InstinctIcons.pause() else InstinctIcons.play(),
                                contentDescription = if (isPlaying) "إيقاف" else "تشغيل",
                                tint = Paper.surface,
                                modifier = Modifier.size(Sizes.iconSm),
                            )
                        }
                    }
                }
                Spacer(Modifier.width(Space.x1))
                Pressable(onClick = onClose, content = "إغلاق المشغل") {
                    Box(
                        modifier = Modifier.size(30.dp).clip(CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("×", style = Type.h2, color = Paper.muted)
                    }
                }
            }
            // شريط التقدم رفيع على حرف الكارت، من غير أرقام.
            ProgressTrack(
                progress = playing.progress,
                height = 2.dp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = Space.x3, vertical = Space.x1),
            )
        }
    }
}

/** زر «±10 ث»: بيدوّر عشرة ثواني في النص اللي بيتقرأ دلوقتي. */
@Composable
private fun SkipKey(seconds: Int, onClick: () -> Unit) {
    // one left-to-right run keeps the sign before the number and «ث» after it
    val label = if (seconds < 0) "\u2066-${Numerals.of(-seconds)} ث\u2069" else "\u2066+${Numerals.of(seconds)} ث\u2069"
    Pressable(onClick = onClick, content = "تقديم أو تأخير ${Numerals.of(seconds)} ثانية") {
        Box(
            modifier = Modifier
                .size(Sizes.buttonHeight)
                .clip(CircleShape)
                .background(Paper.surface.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(label, style = Type.caption, color = Paper.surface)
        }
    }
}

/**
 * The frame the main screens share: header, content, the mini player and the bar. The
 * content is padded for both, so nothing is ever covered.
 */
@Composable
fun MainScreenFrame(
    title: String,
    accountName: String,
    onAccount: () -> Unit,
    onSettings: (() -> Unit)? = null,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    nowPlaying: NowPlaying?,
    onOpenPlayer: () -> Unit,
    onTogglePlay: () -> Unit,
    onSkipBack: () -> Unit = {},
    onSkipForward: () -> Unit = {},
    onClosePlayer: () -> Unit = {},
    onAdd: () -> Unit = {},
    headerActions: @Composable () -> Unit = {},
    showAccount: Boolean = true,
    showBar: Boolean = true,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    background: androidx.compose.ui.graphics.Color = Paper.background,
    content: @Composable (bottomInset: androidx.compose.ui.unit.Dp) -> Unit,
) {
    Box(modifier.fillMaxSize().background(background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            MainTopBar(
                title = title,
                accountName = accountName,
                onAccount = onAccount,
                onSettings = onSettings,
                showAccount = showAccount,
                onBack = onBack,
                actions = headerActions,
            )
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                // The content is padded for the floating chrome, so nothing ends up behind it.
                content(if (showBar) Sizes.bottomInset(nowPlaying != null) else Space.x4)
            }
        }
        if (showBar) Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = Space.x2),
        ) {
            MiniPlayer(
                now = nowPlaying,
                onOpen = onOpenPlayer,
                onToggle = onTogglePlay,
                onSkipBack = onSkipBack,
                onSkipForward = onSkipForward,
                onClose = onClosePlayer,
            )
            AppBottomBar(selected = selectedTab, onSelect = onSelectTab, onAdd = onAdd)
        }
    }
}

/** A section line: the title on the reading side, a quiet counter or action on the other. */
@Composable
fun SectionHeader(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = Space.x5, vertical = Space.x3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = Type.h2, color = Paper.ink, modifier = Modifier.weight(1f))
        if (action != null) {
            Text(
                text = action,
                style = Type.caption,
                color = Paper.muted,
                modifier = if (onAction != null) Modifier.clickable(onClick = onAction) else Modifier,
            )
        }
    }
}
