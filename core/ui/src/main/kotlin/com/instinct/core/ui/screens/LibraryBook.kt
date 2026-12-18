package com.instinct.core.ui.screens

import com.instinct.core.ui.books.Cover

import com.instinct.core.ui.books.Shelf

/** One book as the screens draw it: its cover, its real counts and the owner's place in it. */
data class LibraryBook(
    val id: String,
    val title: String,
    val author: String,
    val cover: Cover,
    val progress: Float = 0f,
    val progressLabel: String = "",
    val pages: Int = 0,
    val words: Int = 0,
    val chapterCount: Int = 0,
    val shelf: Shelf = Shelf.ToRead,
    val pageNow: Int = 0,
    val minutes: Int = 0,
    val category: String = "أدب",
)
