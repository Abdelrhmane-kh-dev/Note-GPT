package com.instinct.core.ui.data

/** One quote the owner saved from a real page: where it came from and when. */
data class Highlight(
    val bookId: String,
    val page: Int,
    val chapter: String,
    val text: String,
    val savedAt: Long,
    /** لون التظليل: رقم في لوحة ألوان التطبيق، 0 لو من غير لون. */
    val color: Int = 0,
) {
    /** The line the store keeps, so a highlight survives a relaunch. */
    fun encode(): String =
        listOf(bookId, page.toString(), savedAt.toString(), chapter, text, color.toString()).joinToString(SEP)

    companion object {
        private const val SEP = "\u001f"
        private const val PARTS = 5

        fun decode(line: String): Highlight? {
            val parts = line.split(SEP)
            val page = parts.getOrNull(1)?.toIntOrNull()
            val savedAt = parts.getOrNull(2)?.toLongOrNull()
            return if (parts.size < PARTS || page == null || savedAt == null) {
                null
            } else {
                Highlight(
                    bookId = parts[0],
                    page = page,
                    chapter = parts[3],
                    text = if (parts.size >= 6) parts.drop(4).dropLast(1).joinToString(SEP) else parts.drop(4).joinToString(SEP),
                    savedAt = savedAt,
                    color = parts.getOrNull(5)?.toIntOrNull() ?: 0,
                )
            }
        }
    }
}
