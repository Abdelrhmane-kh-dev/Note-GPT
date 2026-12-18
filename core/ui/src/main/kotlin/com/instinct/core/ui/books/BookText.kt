package com.instinct.core.ui.books

/** A whole book, its licence, and its pages in reading order. */
data class BookText(
    val id: String,
    val title: String,
    val author: String,
    val sourceUrl: String,
    val license: String,
    val chapters: List<BookChapter>,
) {
    val pages: List<BookPage> by lazy { chapters.flatMap { it.pages } }

    val pageCount: Int get() = pages.size

    val words: Int by lazy { pages.sumOf { it.words } }

    /** Minutes for the whole book at 150 words a minute. */
    val minutes: Int get() = (words / 150f).toInt().coerceAtLeast(1)

    /** Every page in order, which is what the voice reads. */
    val paragraphs: List<String> get() = pages.map { it.text }

    /** Every block in reading order with the chapter it belongs to, which is what the reader pages. */
    val flow: List<Pair<String, BookBlock>> by lazy {
        chapters.flatMap { chapter -> chapter.pages.flatMap { page -> page.blocks.map { chapter.title to it } } }
    }

    fun page(index: Int): BookPage? = pages.getOrNull(index)

    fun chapterOf(pageIndex: Int): BookChapter? = pages.getOrNull(pageIndex)?.let { chapters.getOrNull(it.chapterIndex) }
}
