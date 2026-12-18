package com.instinct.core.ui.books

/** One chapter of an imported package, with the page it opens on when the file says so. */
data class RawiChapter(
    val title: String,
    val startPage: Int?,
)
