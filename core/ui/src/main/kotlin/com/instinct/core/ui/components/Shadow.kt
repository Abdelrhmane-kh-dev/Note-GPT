package com.instinct.core.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import com.instinct.core.ui.theme.Paper
import com.instinct.core.ui.theme.ShadowLayer

/** Every layer of [layers] under one shape: soft depth from stacked ink-tinted shadows. */
fun Modifier.premiumShadow(shape: Shape, layers: List<ShadowLayer>): Modifier =
    layers.fold(this) { acc, layer ->
        acc.shadow(
            elevation = layer.elevation,
            shape = shape,
            clip = false,
            ambientColor = Paper.ink.copy(alpha = layer.alpha),
            spotColor = Paper.ink.copy(alpha = layer.alpha),
        )
    }
