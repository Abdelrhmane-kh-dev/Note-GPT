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
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.instinct.core.ui.components.CoverImage
import com.instinct.core.ui.components.Pressable
import com.instinct.core.ui.components.premiumShadow
import com.instinct.core.ui.theme.Paper
import com.instinct.core.ui.theme.Radius
import com.instinct.core.ui.theme.Shadows
import com.instinct.core.ui.theme.Sizes
import com.instinct.core.ui.theme.Space
import com.instinct.core.ui.theme.Type

/**
 * The import screen: the one place a `.rawi` file is turned into a book.
 *
 * It says what is happening while the package unpacks, says plainly what was wrong when a
 * file is refused, and shows the book it landed on the shelf when it works. Nothing here is
 * a bare spinner: every state names the file and the step.
 */
@Composable
fun ImportScreen(
    state: ImportState,
    onPickAnother: () -> Unit,
    onOpenBook: (String) -> Unit,
    onClose: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize().background(Paper.background).padding(horizontal = Space.x5),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text("استيراد كتاب", style = Type.label, color = Paper.muted)
            Spacer(Modifier.height(Space.x4))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .premiumShadow(RoundedCornerShape(Radius.card), Shadows.card)
                    .clip(RoundedCornerShape(Radius.card))
                    .background(Paper.surface)
                    .padding(Space.x6),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                when (state) {
                    is ImportState.Unpacking -> Unpacking(state)
                    is ImportState.Failed -> Refused(state, onPickAnother = onPickAnother, onClose = onClose)
                    is ImportState.Landed -> Landed(state, onOpenBook = { onOpenBook(state.bookId) }, onClose = onClose)
                }
            }
        }
    }
}

@Composable
private fun Unpacking(state: ImportState.Unpacking) {
    Text("بنفتح الكتاب", style = Type.h1, color = Paper.ink, textAlign = TextAlign.Center)
    Spacer(Modifier.height(Space.x2))
    FileName(name = state.fileName)
    Spacer(Modifier.height(Space.x3))
    // نبضة Lottie (ملف محلي في الأصول، شغال أوفلاين) بلون التطبيق.
    com.airbnb.lottie.compose.LottieAnimation(
        composition = com.airbnb.lottie.compose.rememberLottieComposition(
            com.airbnb.lottie.compose.LottieCompositionSpec.Asset("pulse.json"),
        ).value,
        iterations = 2,
        modifier = Modifier.size(44.dp),
    )
    Spacer(Modifier.height(Space.x3))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(Radius.pill))
            .background(Paper.surfaceVariant),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.55f)
                .height(8.dp)
                .clip(RoundedCornerShape(Radius.pill))
                .background(Paper.accent),
        )
    }
    Spacer(Modifier.height(Space.x5))
    Step("فك الحزمة", done = true)
    Step("قراءة الغلاف والصفحات", done = false)
    Step("ترتيب الكتاب على الرف", done = false)
    Spacer(Modifier.height(Space.x2))
    Text(
        text = "ثانية واحدة، الكتاب بيتفك على جهازك ومش بيطلع منه حاجة.",
        style = Type.caption,
        color = Paper.muted,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
}

/**
 * The file name, with the extension in its own chip. A Latin extension set beside an Arabic
 * name reorders in an RTL line, so it is never written into the same run of text.
 */
@Composable
private fun FileName(name: String) {
    val base = name.substringBeforeLast('.', name)
    val extension = name.substringAfterLast('.', "").takeIf { it.isNotBlank() && it.length <= 5 }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = base,
            style = Type.caption,
            color = Paper.muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (extension != null) {
            Spacer(Modifier.width(Space.x2))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(Radius.pill))
                    .background(Paper.surfaceVariant)
                    .padding(horizontal = Space.x2, vertical = 2.dp),
            ) {
                Text(extension, style = Type.caption, color = Paper.muted)
            }
        }
    }
}

@Composable
private fun Step(label: String, done: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = Space.x1),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (done) Paper.accent else Paper.surfaceVariant),
        )
        Spacer(Modifier.width(Space.x2))
        Text(label, style = Type.caption, color = if (done) Paper.ink else Paper.muted)
    }
}

@Composable
private fun Refused(state: ImportState.Failed, onPickAnother: () -> Unit, onClose: () -> Unit) {
    Text("الملف مش راضي يفتح", style = Type.h1, color = Paper.ink, textAlign = TextAlign.Center)
    Spacer(Modifier.height(Space.x2))
    FileName(name = state.fileName)
    Spacer(Modifier.height(Space.x4))
    Text(
        text = state.reason,
        style = Type.body,
        color = Paper.ink,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(Space.x6))
    PrimaryAction(label = "اختر ملف تاني", onClick = onPickAnother)
    Spacer(Modifier.height(Space.x2))
    QuietAction(label = "إغلاق", onClick = onClose)
}

@Composable
private fun Landed(state: ImportState.Landed, onOpenBook: () -> Unit, onClose: () -> Unit) {
    // علامة النجاح بتنزل بحركة صغيرة: بتكبر وتثبت، مرة واحدة بس.
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val scale by animateFloatAsState(
        targetValue = if (shown) 1f else 0.6f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "landed",
    )
    val alpha by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(320),
        label = "landedAlpha",
    )
    Box(
        modifier = Modifier
            .size(46.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale; this.alpha = alpha }
            .clip(CircleShape)
            .background(Paper.success),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = com.instinct.core.ui.icons.InstinctIcons.check(),
            contentDescription = null,
            tint = Paper.surface,
            modifier = Modifier.size(24.dp),
        )
    }
    Spacer(Modifier.height(Space.x3))
    val cover = state.cover
    if (cover != null) {
        CoverImage(
            cover = cover,
            description = state.title,
            modifier = Modifier
                .width(112.dp)
                .aspectRatio(0.61f)
                .premiumShadow(RoundedCornerShape(Radius.chip), Shadows.card)
                .clip(RoundedCornerShape(Radius.chip)),
        )
        Spacer(Modifier.height(Space.x4))
    }
    Text(state.title, style = Type.h1, color = Paper.ink, textAlign = TextAlign.Center)
    if (state.author.isNotBlank()) {
        Spacer(Modifier.height(Space.x1))
        Text(state.author, style = Type.caption, color = Paper.muted, textAlign = TextAlign.Center)
    }
    Spacer(Modifier.height(Space.x3))
    Text(
        text = "بقى على رف «أقرؤها» في مكتبتك، وبيشتغل من غير نت.",
        style = Type.body,
        color = Paper.muted,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(Space.x6))
    PrimaryAction(label = "افتح الكتاب", onClick = onOpenBook)
    Spacer(Modifier.height(Space.x2))
    QuietAction(label = "تمام", onClick = onClose)
}

@Composable
private fun PrimaryAction(label: String, onClick: () -> Unit) {
    Pressable(onClick = onClick, content = label) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.pill))
                .background(Paper.accent)
                .padding(vertical = Space.x3),
            contentAlignment = Alignment.Center,
        ) {
            Text(label, style = Type.label, color = Paper.surface)
        }
    }
}

@Composable
private fun QuietAction(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.pill))
            .clickable(onClickLabel = label, onClick = onClick)
            .padding(vertical = Space.x3),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = Type.label, color = Paper.muted)
    }
}
