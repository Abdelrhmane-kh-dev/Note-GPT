package com.instinct.core.ui.books

/** A باب of a book with the pages the file gives it. */
data class BookChapter(
    val title: String,
    val pages: List<BookPage>,
) {
    /** Minutes at the 150 words a minute a narrator actually reads. */
    val minutes: Int get() = ((pages.sumOf { it.words }) / 150f).toInt().coerceAtLeast(1)
}
