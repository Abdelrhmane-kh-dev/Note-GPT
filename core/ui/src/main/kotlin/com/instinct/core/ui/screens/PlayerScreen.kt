package com.instinct.core.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.instinct.core.ui.components.CoverImage
import com.instinct.core.ui.components.MainTopBar
import com.instinct.core.ui.components.NowPlaying
import com.instinct.core.ui.components.Pressable
import com.instinct.core.ui.components.ProgressTrack
import com.instinct.core.ui.icons.InstinctIcons
import com.instinct.core.ui.text.Numerals
import com.instinct.core.ui.theme.Paper
import com.instinct.core.ui.theme.Radius
import com.instinct.core.ui.theme.Sizes
import com.instinct.core.ui.theme.Space
import com.instinct.core.ui.theme.Type

/** شاشة 11 — المشغل: غلاف وعنوان وتشغيل وتنقّل بين الفصول وسرعة. النص يفضل في القارئ. */
@Composable
fun PlayerScreen(
    now: NowPlaying?,
    accountName: String,
    speechRate: Float,
    onBack: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSpeed: (Float) -> Unit,
    onOpenBook: () -> Unit,
    onClose: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().background(Paper.background)) {
        MainTopBar(
            title = "المشغل",
            accountName = accountName,
            onAccount = onBack,
            onBack = onBack,
            showAccount = false,
        )
        if (now == null) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("مفيش سرد شغال دلوقتي", style = Type.body, color = Paper.muted)
            }
            return@Column
        }
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = Space.x6),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(Space.x6))
            Box(
                modifier = Modifier
                    .width(200.dp)
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(Radius.cover))
                    .clickable(onClickLabel = now.title, onClick = onOpenBook),
            ) {
                CoverImage(cover = now.cover, description = now.title, author = now.author, modifier = Modifier.fillMaxSize())
            }
            Spacer(Modifier.height(Space.x5))
            Text(
                now.title,
                style = Type.h1,
                color = Paper.ink,
                textAlign = TextAlign.Center,
                modifier = Modifier.clickable(onClickLabel = now.title, onClick = onOpenBook),
            )
            if (now.author.isNotBlank()) {
                Spacer(Modifier.height(Space.x1))
                Text(now.author, style = Type.caption, color = Paper.muted, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(Space.x6))
            ProgressTrack(progress = now.progress.coerceIn(0f, 1f), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(Space.x6))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Space.x5),
            ) {
                PlayerKey(label = "السابق", onClick = onPrev) {
                    Text("السابق", style = Type.caption, color = Paper.ink)
                }
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(Paper.accent)
                        .clickable(onClickLabel = if (now.playing) "إيقاف" else "تشغيل", onClick = onTogglePlay),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = if (now.playing) InstinctIcons.pause() else InstinctIcons.play(),
                        contentDescription = if (now.playing) "إيقاف" else "تشغيل",
                        tint = Paper.onSecondary,
                        modifier = Modifier.size(Sizes.iconLg),
                    )
                }
                PlayerKey(label = "التالي", onClick = onNext) {
                    Text("التالي", style = Type.caption, color = Paper.ink)
                }
            }
            Spacer(Modifier.height(Space.x6))
            Row(horizontalArrangement = Arrangement.spacedBy(Space.x2)) {
                listOf(0.8f, 1f, 1.25f, 1.5f, 2f).forEach { rate ->
                    val picked = rate == speechRate
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(Radius.pill))
                            .background(if (picked) Paper.accent else Paper.surface)
                            .clickable(onClickLabel = Numerals.of((rate * 100).toInt()) + "%") { onSpeed(rate) }
                            .padding(horizontal = Space.x3, vertical = Space.x2),
                    ) {
                        Text(
                            Numerals.of((rate * 100).toInt()) + "%",
                            style = Type.caption,
                            color = if (picked) Paper.onSecondary else Paper.ink,
                        )
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Pressable(onClick = onClose, content = "إغلاق المشغل") {
                Text("إغلاق المشغل", style = Type.label, color = Paper.accent, modifier = Modifier.padding(Space.x4))
            }
            Spacer(Modifier.height(Space.x6))
        }
    }
}

@Composable
private fun PlayerKey(label: String, onClick: () -> Unit, content: @Composable () -> Unit) {
    Pressable(onClick = onClick, content = label) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(Radius.pill))
                .background(Paper.surface)
                .padding(horizontal = Space.x4, vertical = Space.x3),
            contentAlignment = Alignment.Center,
        ) { content() }
    }
}
