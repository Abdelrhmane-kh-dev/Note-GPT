package com.instinct.core.ui.screens

import com.instinct.core.ui.data.Highlight

/** Everything the book page draws: the book, its real numbers, and the quotes kept from it. */
data class BookInfo(
    val book: LibraryBook,
    val chapters: List<String>,
    val chapterMinutes: List<Int>,
    val pageCount: Int,
    val words: Int = 0,
    val minutes: Int,
    val highlights: List<Highlight>,
    val activeChapter: Int,
    val review: com.instinct.core.ui.data.Review,
    /** الكتاب اللي معاه تسجيل فعلي على الجهاز بس هو اللي بيوري «استمع». */
    val hasNarration: Boolean = false,
)
