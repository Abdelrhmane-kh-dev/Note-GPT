package com.instinct.core.ui.data

/** Everything the app remembers between launches. */
data class ReadingState(
    val accountName: String = "",
    val appearance: String = "paper",
    val language: String = "ar",
    val bookSettings: Map<String, String> = emptyMap(),
    val lastBookId: String? = null,
    val lastPage: Int = 0,
    val lastPageCount: Int = 0,
    val fontStep: Int = 2,
    val lineStep: Int = 1,
    val justify: Boolean = true,
    val bold: Boolean = false,
    /** خط القراءة: Amiri زي ما هو، أو IBM Plex Sans Arabic. */
    val sansReading: Boolean = false,
    val audioButtons: Boolean = true,
    val speechRate: Float = 1f,
    val shelves: Map<String, String> = emptyMap(),
    val addedBooks: Set<String> = emptySet(),
    val highlights: List<Highlight> = emptyList(),
    val bookmarks: List<Bookmark> = emptyList(),
    val ratings: Map<String, Int> = emptyMap(),
    val notes: Map<String, String> = emptyMap(),
) {
    /** The shelf a book sits on, or [fallback] when the owner has not moved it. */
    fun shelfOf(bookId: String, fallback: String): String = shelves[bookId] ?: fallback
}
