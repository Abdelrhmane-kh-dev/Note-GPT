package com.instinct.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import com.instinct.core.ui.theme.Paper

/**
 * شريط سحب بشكل التطبيق: خط رفيع، بيتملى من اليمين (اتجاه القراءة)، ومقبض دايرة صغيرة.
 * مش Slider بتاع Material اللي بيجيب مقبض طويل وألوان برّه اللوحة.
 */
@Composable
internal fun SeekBar(
    fraction: Float,
    onChange: (Float) -> Unit,
    onCommit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var width by remember { mutableStateOf(1f) }
    var latest by remember { mutableStateOf(fraction) }
    latest = fraction
    Box(
        modifier = modifier
            .height(26.dp)
            .onSizeChanged { width = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(width) {
                detectTapGestures { offset ->
                    val f = (1f - offset.x / width).coerceIn(0f, 1f)
                    onChange(f)
                    onCommit()
                }
            }
            .pointerInput(width) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        val f = (1f - offset.x / width).coerceIn(0f, 1f)
                        onChange(f)
                    },
                    onHorizontalDrag = { change, _ ->
                        val f = (1f - change.position.x / width).coerceIn(0f, 1f)
                        onChange(f)
                    },
                    onDragEnd = { onCommit() },
                    onDragCancel = { onCommit() },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(4.dp)) {
            val h = size.height
            drawRoundRect(
                color = Paper.track,
                cornerRadius = CornerRadius(h / 2f),
            )
            val thumbX = size.width * (1f - latest)
            drawRoundRect(
                color = Paper.accent,
                topLeft = Offset(thumbX, 0f),
                size = Size((size.width - thumbX).coerceAtLeast(0f), h),
                cornerRadius = CornerRadius(h / 2f),
            )
            drawCircle(color = Paper.accent, radius = 7.dp.toPx(), center = Offset(thumbX, h / 2f))
        }
    }
}

