package com.instinct.core.ui.books

/** How a block of a page is set: running prose, or a verse line the page centres. */
enum class BlockKind {
    Prose,
    Verse,

    /** The book's own closing line, set apart the way a printed book ends. */
    Closing,
    ;

    companion object {
        fun of(raw: String?): BlockKind = when (raw?.trim()?.lowercase()) {
            "verse" -> Verse
            "closing" -> Closing
            else -> Prose
        }
    }
}

/**
 * One block of a page. The package says which blocks are verse; the reader never guesses
 * from how long a line happens to be.
 */
data class BookBlock(
    val kind: BlockKind,
    val text: String,
) {
    val words: Int get() = text.split(' ', '\n').count { it.isNotBlank() }

    companion object {
        fun prose(text: String) = BookBlock(BlockKind.Prose, text)
        fun verse(text: String) = BookBlock(BlockKind.Verse, text)
    }
}
