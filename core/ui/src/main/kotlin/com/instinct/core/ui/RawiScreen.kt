package com.instinct.core.ui

/** Every place the app can be. The book id travels with the screen that shows it. */
sealed interface RawiScreen {
    data object Welcome : RawiScreen

    data object Profile : RawiScreen

    data object Library : RawiScreen

    data object FreeBooks : RawiScreen

    data object Notes : RawiScreen

    data object AddBook : RawiScreen

    data object Player : RawiScreen

    data object Settings : RawiScreen

    data object ReaderSettings : RawiScreen

    data class Book(val bookId: String) : RawiScreen

    data class Reader(val bookId: String, val startPage: Int? = null) : RawiScreen

    /** The tab the bottom bar highlights on this screen, or -1 for a pushed screen. */
    val tab: Int
        get() = when (this) {
            Library -> 0
            AddBook -> 1
            Notes -> 2
            else -> -1
        }
}
