package com.instinct.core.ui.books

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Reads a book straight out of the APK. The file already carries its chapters, its
 * pages and their numbers, so nothing here splits or renumbers anything.
 */
object BookLoader {

    fun load(context: Context, source: BookSource): BookText {
        val raw = read(source) { context.assets.open(source.asset).bufferedReader().use { it.readText() } }
        return parse(source, raw)
    }

    /** An imported book keeps its text in its own folder; a shipped one keeps it in the APK. */
    private fun read(source: BookSource, fromAssets: () -> String): String {
        val dir = source.dir ?: return fromAssets()
        val file = java.io.File(dir, source.asset)
        return if (file.isFile) file.readText() else fromAssets()
    }

    /** True when this source carries a text file inside the APK. */
    fun hasText(source: BookSource): Boolean = source.asset.isNotBlank()

    fun parse(source: BookSource, raw: String): BookText {
        val root = JSONObject(raw)
        val chapters = objects(root.optJSONArray("chapters")).mapIndexed { index, chapterJson ->
            val title = chapterJson.optString("title").ifBlank { "باب ${index + 1}" }
            BookChapter(title = title, pages = pages(chapterJson.optJSONArray("pages"), index, title))
        }
        return BookText(
            id = root.optString("id").ifBlank { source.id },
            title = root.optString("title").ifBlank { source.fallbackTitle },
            author = root.optString("author").ifBlank { source.fallbackAuthor },
            sourceUrl = root.optString("source_url"),
            license = root.optString("license", "public-domain"),
            chapters = chapters,
        )
    }

    private fun pages(array: JSONArray?, chapterIndex: Int, chapterTitle: String): List<BookPage> =
        objects(array).mapIndexedNotNull { index, pageJson ->
            val blocks = blocks(pageJson)
            if (blocks.isEmpty()) {
                null
            } else {
                BookPage(
                    chapterIndex = chapterIndex,
                    chapterTitle = chapterTitle,
                    number = pageJson.optInt("number", index + 1),
                    blocks = blocks,
                )
            }
        }

    /**
     * A page is a list of blocks and every block carries its own kind, so verse stays verse
     * on any screen. A page written as plain text still reads, one prose block per line.
     */
    private fun blocks(pageJson: JSONObject): List<BookBlock> {
        val marked = objects(pageJson.optJSONArray("blocks")).mapNotNull { blockJson ->
            val kind = BlockKind.of(blockJson.optString("kind"))
            val lines = strings(blockJson.optJSONArray("lines"))
            val text = if (lines.isNotEmpty()) lines.joinToString("\n") else blockJson.optString("text")
            text.trim().takeIf { it.isNotEmpty() }?.let { BookBlock(kind, it) }
        }
        if (marked.isNotEmpty()) return marked
        return pageJson.optString("text").split('\n').map { it.trim() }.filter { it.isNotEmpty() }
            .map { BookBlock.prose(it) }
    }

    private fun strings(array: JSONArray?): List<String> =
        (0 until (array?.length() ?: 0)).mapNotNull { array?.optString(it)?.trim() }.filter { it.isNotEmpty() }

    private fun objects(array: JSONArray?): List<JSONObject> =
        (0 until (array?.length() ?: 0)).mapNotNull { array?.optJSONObject(it) }
}
