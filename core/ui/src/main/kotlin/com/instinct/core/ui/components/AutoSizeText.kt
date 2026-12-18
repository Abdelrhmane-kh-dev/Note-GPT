package com.instinct.core.ui.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.instinct.core.ui.theme.Rules

/**
 * عنوان الكتاب: سطر واحد دايمًا. لو العنوان طويل الخط بيصغر لحد [minSize]، وبعدها يتقص.
 * نفس القاعدة على أسماء المؤلفين، عشان مفيش عنوان بيكسر الشكل في أي شاشة.
 */
@Composable
fun AutoSizeText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    maxChars: Int = Rules.titleMaxChars,
    minSize: TextUnit = Rules.titleMinSize,
    align: TextAlign = TextAlign.Start,
) {
    val shown = remember(text, maxChars) {
        val clean = text.trim()
        if (clean.length > maxChars) clean.take(maxChars).trimEnd() + "…" else clean
    }
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    BoxWithConstraints(modifier) {
        val room = with(density) { constraints.maxWidth.toDp() }
        val size = remember(shown, room, style, minSize) {
            var sizeSp = style.fontSize.value
            val floor = minSize.value
            while (sizeSp > floor) {
                val width = measurer.measure(
                    text = AnnotatedString(shown),
                    style = style.copy(fontSize = sizeSp.sp),
                    maxLines = 1,
                    softWrap = false,
                ).size.width
                if (with(density) { width.toDp() } <= room) break
                sizeSp -= 1f
            }
            sizeSp.sp
        }
        Text(
            text = shown,
            style = style.copy(fontSize = size),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = align,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
