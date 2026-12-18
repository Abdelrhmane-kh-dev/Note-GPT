package com.instinct.core.ui.screens

import com.instinct.core.ui.books.Shelf
import com.instinct.core.ui.data.Highlight

/** What the book page can do. */
data class BookActions(
    val onBack: () -> Unit,
    val onRead: () -> Unit,
    val onListen: () -> Unit,
    val onShelf: (Shelf) -> Unit,
    val onChapter: (Int) -> Unit,
    val onQuote: (Highlight) -> Unit,
    val onReview: (com.instinct.core.ui.data.Review) -> Unit,
    val onLove: () -> Unit = {},
    val onQuotes: () -> Unit = {},
)
