package com.instinct.core.ui.books

/** Where a page starts inside the narration: the audio part and the millisecond in it. */
data class RawiPage(
    val part: Int,
    val startMs: Long,
    val page: Int,
)
