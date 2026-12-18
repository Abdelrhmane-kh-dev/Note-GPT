package com.instinct.core.ui.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.instinct.core.ui.theme.Sizes
import com.instinct.core.ui.theme.Space

/** The room the floating chrome takes at the bottom of a scrolling screen. */
fun Sizes.bottomInset(withMiniPlayer: Boolean): Dp =
    barHeight + Space.x4 + if (withMiniPlayer) miniPlayerHeight + Space.x4 else 0.dp
