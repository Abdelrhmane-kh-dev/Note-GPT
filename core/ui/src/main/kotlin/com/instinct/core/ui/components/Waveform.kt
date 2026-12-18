package com.instinct.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import com.instinct.core.ui.theme.Paper
import com.instinct.core.ui.theme.Sizes

/** The fixed amplitude shape of a chapter; the heard part is drawn in the accent colour. */
private val AMPLITUDES = listOf(
    0.18f, 0.32f, 0.24f, 0.46f, 0.62f, 0.38f, 0.28f, 0.52f, 0.74f, 0.44f,
    0.30f, 0.22f, 0.40f, 0.58f, 0.34f, 0.26f, 0.48f, 0.66f, 0.42f, 0.30f,
    0.20f, 0.36f, 0.54f, 0.70f, 0.46f, 0.32f, 0.24f, 0.44f, 0.60f, 0.36f,
)

@Composable
fun Waveform(
    progress: Float,
    modifier: Modifier = Modifier,
    playedColor: Color = Paper.accent,
    restColor: Color = Paper.track,
) {
    Canvas(modifier = modifier.fillMaxWidth().height(Sizes.touchTargetMin)) {
        val count = AMPLITUDES.size
        val gap = size.width / count
        val barWidth = gap / 2.4f
        val centerY = size.height / 2f
        val playedUntil = (progress.coerceIn(0f, 1f) * count).toInt()
        AMPLITUDES.forEachIndexed { index, amplitude ->
            val barHeight = size.height * amplitude
            val top = centerY - barHeight / 2f
            drawRoundRect(
                color = if (index <= playedUntil) playedColor else restColor,
                topLeft = Offset(size.width - (index + 1) * gap + (gap - barWidth) / 2f, top),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
            )
        }
    }
}
