package com.instinct.core.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import com.instinct.core.ui.icons.InstinctIcons
import androidx.compose.material3.Icon
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.instinct.core.ui.components.Pressable
import com.instinct.core.ui.components.premiumShadow
import com.instinct.core.ui.text.Numerals
import com.instinct.core.ui.theme.Paper
import com.instinct.core.ui.theme.Radius
import com.instinct.core.ui.theme.Shadows
import com.instinct.core.ui.theme.Sizes
import com.instinct.core.ui.theme.Space
import com.instinct.core.ui.theme.Type

/** إعدادات القراءة أثناء القراءة: بتتغيّر هنا وبتتطبّق فورًا على الصفحة. */
@Composable
fun ReaderSettingsScreen(
    fontStep: Int,
    lineStep: Int,
    justify: Boolean,
    bold: Boolean = false,
    sansReading: Boolean = false,
    onSansReading: (Boolean) -> Unit = {},
    onFontStep: (Int) -> Unit,
    onLineStep: (Int) -> Unit,
    onJustify: (Boolean) -> Unit,
    onBold: (Boolean) -> Unit = {},
    focusMode: Boolean = false,
    onFocusMode: (Boolean) -> Unit = {},
    onBack: () -> Unit,
) {
    val bodySize = (16 + fontStep * 2).sp
    // A sheet that hugs its three controls, the way a settings panel should: it ends
    // after the last row instead of stretching down an empty page.
    Box(
        modifier = Modifier.fillMaxSize().background(Paper.background),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .premiumShadow(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp), Shadows.card)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(Paper.surface)
                // لو الشاشة قصيرة، الورقة بتتزحلق بدل ما آخر سطر يتقطع.
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Space.x5)
                .padding(top = Space.x2, bottom = Space.x4),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(38.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(Radius.pill))
                    .background(Paper.hairline),
            )
            Spacer(Modifier.height(Space.x4))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("إعدادات القراءة", style = Type.screenTitle, color = Paper.ink)
                Spacer(Modifier.weight(1f))
                Pressable(onClick = onBack, content = "تم") {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(Radius.pill))
                            .background(Paper.background)
                            .border(Sizes.hairline, Paper.hairline, RoundedCornerShape(Radius.pill))
                            .padding(horizontal = Space.x4, vertical = Space.x2),
                    ) { Text("تم", style = Type.label, color = Paper.ink) }
                }
            }
            Spacer(Modifier.height(Space.x3))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Radius.card))
                    .background(Paper.background)
                    .padding(Space.x3),
            ) {
                Text(
                    text = "حجم الخط وسمكه وتباعد الأسطر يغيّروا شكل الصفحة أثناء القراءة، وكل كتاب بيحفظ إعداداته لوحده.",
                    style = Type.body.copy(
                        fontSize = bodySize,
                        lineHeight = bodySize * (1.65f + lineStep * 0.1f),
                        textAlign = if (justify) TextAlign.Justify else TextAlign.Start,
                        fontWeight = if (bold) androidx.compose.ui.text.font.FontWeight.Bold else null,
                    ),
                    color = Paper.ink,
                )
            }
            Spacer(Modifier.height(Space.x4))
            FocusToggle(focusMode, onFocusMode)
            Spacer(Modifier.height(Space.x2))
            Stepper("حجم الخط", Numerals.of(16 + fontStep * 2), { onFontStep((fontStep - 1).coerceAtLeast(0)) }, { onFontStep((fontStep + 1).coerceAtMost(5)) }, Modifier.fillMaxWidth())
            Spacer(Modifier.height(Space.x3))
            // عرض السطر والمسافات: شريط، مش زرارين.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Radius.card))
                    .background(Paper.surface)
                    .border(Sizes.hairline, Paper.hairline, RoundedCornerShape(Radius.card))
                    .padding(Space.x3),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("عرض السطر والمسافات", style = Type.caption, color = Paper.muted, modifier = Modifier.weight(1f))
                    Text("1." + Numerals.of(65 + lineStep * 10), style = Type.label, color = Paper.ink)
                }
                Spacer(Modifier.height(Space.x2))
                com.instinct.core.ui.components.SeekBar(
                    fraction = lineStep / 4f,
                    onChange = { f -> onLineStep((f * 4f).toInt().coerceIn(0, 4)) },
                    onCommit = {},
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(Space.x3))
            // خط القراءة: Amiri أو IBM Plex Sans Arabic.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Radius.card))
                    .background(Paper.surface)
                    .border(Sizes.hairline, Paper.hairline, RoundedCornerShape(Radius.card))
                    .padding(horizontal = Space.x3, vertical = Space.x2),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("خط القراءة", style = Type.cellTitle, color = Paper.ink, modifier = Modifier.weight(1f))
                Pressable(onClick = { onSansReading(false) }, content = "خط القراءة أميري") {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(Radius.pill))
                            .background(if (!sansReading) Paper.accent else Paper.background)
                            .border(Sizes.hairline, Paper.hairline, RoundedCornerShape(Radius.pill))
                            .padding(horizontal = Space.x3, vertical = Space.x1),
                    ) { Text("أميري", style = Type.caption, color = if (!sansReading) Paper.surface else Paper.muted) }
                }
                Spacer(Modifier.width(Space.x2))
                Pressable(onClick = { onSansReading(true) }, content = "خط القراءة بلكس") {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(Radius.pill))
                            .background(if (sansReading) Paper.accent else Paper.background)
                            .border(Sizes.hairline, Paper.hairline, RoundedCornerShape(Radius.pill))
                            .padding(horizontal = Space.x3, vertical = Space.x1),
                    ) { Text("بلكس", style = Type.caption, color = if (sansReading) Paper.surface else Paper.muted) }
                }
            }
            Spacer(Modifier.height(Space.x4))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = Space.x1),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "سمك الخط",
                    style = Type.cellTitle,
                    color = Paper.ink,
                    modifier = Modifier.weight(1f),
                )
                Pressable(onClick = { onBold(!bold) }, content = "سمك الخط") {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(Radius.pill))
                            .background(if (bold) Paper.accent else Paper.background)
                            .border(Sizes.hairline, Paper.hairline, RoundedCornerShape(Radius.pill))
                            .padding(horizontal = Space.x3, vertical = Space.x1),
                    ) {
                        Text(
                            text = if (bold) "عريض" else "عادي",
                            style = Type.caption,
                            color = if (bold) Paper.surface else Paper.muted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Stepper(title: String, value: String, onMinus: () -> Unit, onPlus: () -> Unit, modifier: Modifier) {
    Column(
        modifier = modifier
            .premiumShadow(RoundedCornerShape(Radius.card), Shadows.card)
            .clip(RoundedCornerShape(Radius.card))
            .background(Paper.surface)
            .padding(Space.x3),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, style = Type.caption, color = Paper.muted)
        Spacer(Modifier.height(Space.x1))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Pressable(onClick = onMinus, content = "$title أقل") { Key("−", "$title أقل") }
            Text(value, style = Type.label, color = Paper.ink, modifier = Modifier.padding(horizontal = Space.x2))
            Pressable(onClick = onPlus, content = "$title أكثر") { Key("+", "$title أكثر") }
        }
    }
}

@Composable
private fun Key(label: String, description: String = label) {
    Box(
        modifier = Modifier
            .semantics { contentDescription = description }
            .clip(RoundedCornerShape(Radius.pill))
            .background(Paper.background)
            .padding(horizontal = Space.x2, vertical = Space.x1),
    ) { Text(label, style = Type.label, color = Paper.ink) }
}

/** «وضع التركيز»: بيخفي كل حاجة في القارئ إلا النص، ومكانه هنا في الإعدادات. */
@Composable
private fun FocusToggle(on: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.card))
            .background(Paper.surface)
            .border(Sizes.hairline, Paper.hairline, RoundedCornerShape(Radius.card))
            .clickable(onClickLabel = "وضع التركيز") { onChange(!on) }
            .padding(horizontal = Space.x3, vertical = Space.x3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("وضع التركيز", style = Type.label, color = Paper.ink)
            Text(
                "يخفي الشريط والهيدر ويسيب النص لوحده",
                style = Type.caption,
                color = Paper.muted,
            )
        }
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(RoundedCornerShape(Radius.pill))
                .background(if (on) Paper.accent else Paper.track)
                .border(Sizes.hairline, Paper.hairline, RoundedCornerShape(Radius.pill)),
            contentAlignment = Alignment.Center,
        ) {
            if (on) {
                Icon(
                    InstinctIcons.check(),
                    contentDescription = "مفعّل",
                    tint = Paper.surface,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}
