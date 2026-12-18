package com.instinct.core.ui.books

/** One page exactly as the book file numbers it: no invented numbers. */
data class BookPage(
    val chapterIndex: Int,
    val chapterTitle: String,
    val number: Int,
    val blocks: List<BookBlock>,
) {
    /** The page as one run of text, for quoting and for the voice. */
    val text: String get() = blocks.joinToString("\n\n") { it.text }

    val words: Int get() = blocks.sumOf { it.words }

    constructor(chapterIndex: Int, chapterTitle: String, number: Int, text: String) : this(
        chapterIndex = chapterIndex,
        chapterTitle = chapterTitle,
        number = number,
        blocks = listOf(BookBlock.prose(text)),
    )
}
