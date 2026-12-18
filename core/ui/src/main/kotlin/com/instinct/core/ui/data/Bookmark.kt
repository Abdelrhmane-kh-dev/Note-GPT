package com.instinct.core.ui.data

/** علامة مرجع: موضع محفوظ في كتاب، مش اقتباس. */
data class Bookmark(
    val bookId: String,
    val page: Int,
    val chapter: String,
    val savedAt: Long,
) {
    fun encode(): String = listOf(bookId, page.toString(), savedAt.toString(), chapter).joinToString(SEP)

    companion object {
        private const val SEP = "\u001f"
        fun decode(line: String): Bookmark? {
            val parts = line.split(SEP)
            val page = parts.getOrNull(1)?.toIntOrNull() ?: return null
            val savedAt = parts.getOrNull(2)?.toLongOrNull() ?: return null
            if (parts.size < 4) return null
            return Bookmark(parts[0], page, parts.drop(3).joinToString(SEP), savedAt)
        }
    }
}
