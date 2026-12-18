package com.instinct.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import com.instinct.core.ui.theme.Paper
import com.instinct.core.ui.theme.Radius
import com.instinct.core.ui.theme.Sizes

/** One progress line: the muted track with the accent fill on the reading side. */
@Composable
fun ProgressTrack(
    progress: Float,
    height: Dp = Sizes.progressHeight,
    modifier: Modifier = Modifier,
    onDark: Boolean = false,
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(Radius.full))
            .background(if (onDark) Paper.surface.copy(alpha = 0.22f) else Paper.track),
    ) {
        Box(
            Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(height)
                .clip(RoundedCornerShape(Radius.full))
                .background(Paper.accent),
        )
    }
}
