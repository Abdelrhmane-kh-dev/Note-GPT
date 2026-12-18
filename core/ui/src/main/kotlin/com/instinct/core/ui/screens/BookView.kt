package com.instinct.core.ui.screens

import com.instinct.core.ui.books.BookSource
import com.instinct.core.ui.books.BookText
import com.instinct.core.ui.books.Shelf
import com.instinct.core.ui.data.ReadingState

/**
 * Maps a shipped book onto the card the screens draw. Progress is the owner's real
 * position divided by the page count the book file carries, never a guess.
 */
fun BookSource.toLibraryBook(text: BookText?, state: ReadingState, shelf: Shelf): LibraryBook {
    val isLast = state.lastBookId == id
    val pageCount = text?.pageCount ?: 0
    val page = if (isLast) state.lastPage.coerceIn(0, pageCount) else 0
    val progress = when {
        shelf == Shelf.Finished -> 1f
        pageCount > 0 && page > 0 -> (page.toFloat() / pageCount).coerceIn(0f, 1f)
        else -> 0f
    }
    return LibraryBook(
        id = id,
        title = text?.title ?: fallbackTitle,
        author = text?.author ?: fallbackAuthor,
        cover = cover,
        progress = progress,
        progressLabel = "${(progress * 100).toInt()}%",
        pages = pageCount,
        words = text?.words ?: 0,
        chapterCount = text?.chapters?.size ?: 0,
        shelf = shelf,
        pageNow = page,
        minutes = text?.minutes ?: 0,
        category = category,
    )
}
