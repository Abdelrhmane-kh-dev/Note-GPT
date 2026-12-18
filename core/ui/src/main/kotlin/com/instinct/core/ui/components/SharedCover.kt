package com.instinct.core.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier

/** The transition scope the shell provides, so any cover can travel between screens. */
val LocalSharedTransition = staticCompositionLocalOf<SharedTransitionScope?> { null }

/** The animation scope of the screen currently on top. */
val LocalAnimatedVisibility = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }

/**
 * Marks a cover as the same object across screens: the library cover becomes the book page
 * cover, and that becomes the player cover, instead of one fading out and another fading in.
 */
@Composable
fun Modifier.sharedCover(bookId: String): Modifier {
    val shared = LocalSharedTransition.current
    val animated = LocalAnimatedVisibility.current
    return if (shared == null || animated == null) {
        this
    } else with(shared) {
        this@sharedCover.sharedElement(
            sharedContentState = rememberSharedContentState(key = "cover-$bookId"),
            animatedVisibilityScope = animated,
        )
    }
}
