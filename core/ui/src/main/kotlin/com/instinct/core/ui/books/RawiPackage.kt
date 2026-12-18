package com.instinct.core.ui.books

import org.json.JSONArray
import org.json.JSONObject
import java.util.zip.ZipInputStream

/**
 * Reads a `.rawi` package. The format is a ZIP holding `book.json`, a `cover.*`, the
 * narration under `audio/`, and `sync.json` with the page offsets.
 *
 * The reader is deliberately tolerant: packages made by different versions of the exporter
 * name their keys slightly differently, so every known spelling is accepted and anything the
 * file leaves out is derived from the archive itself instead of guessed from the network.
 */
object RawiPackage {

    private val AUDIO = Regex("""(^|/)audio/[^/]+\.(ogg|mp3|m4a|opus|wav)$""", RegexOption.IGNORE_CASE)
    private val COVER = Regex("""(^|/)(cover|غلاف)[^/]*\.(jpg|jpeg|png|webp)$""", RegexOption.IGNORE_CASE)
    private val TEXT = Regex("""(^|/)(text|نص)/[^/]+\.(txt|md|json)$""", RegexOption.IGNORE_CASE)
    private val LOOSE_TEXT = Regex("""(^|/)[^/]+\.txt$""", RegexOption.IGNORE_CASE)

    /** Reads the package from a stream. Returns null when the file is not a readable package. */
    fun read(input: ZipInputStream): RawiBook? {
        val entries = mutableMapOf<String, ByteArray>()
        var entry = input.nextEntry
        while (entry != null) {
            if (!entry.isDirectory) entries[entry.name] = input.readBytes()
            entry = input.nextEntry
        }
        val bookJson = entries.entries.firstOrNull { it.key.endsWith("book.json", ignoreCase = true) }?.value
        val book = bookJson?.let { bytes -> runCatching { JSONObject(bytes.toString(Charsets.UTF_8)) }.getOrNull() }
        val sync = entries.entries.firstOrNull { it.key.endsWith("sync.json", ignoreCase = true) }?.value
            ?.let { bytes -> runCatching { JSONArray(bytes.toString(Charsets.UTF_8)) }.getOrNull() }

        // نص الكتاب: ملفات text/ بالترتيب، وأي .txt بره مجلد الصوت لو الحزمة حطته في الجذر.
        val textNames = entries.keys
            .filter { TEXT.matches(it) || (LOOSE_TEXT.matches(it) && !it.contains("audio/", ignoreCase = true)) }
            .sortedWith(compareBy({ partOf(it) }, { it }))
        val text = textNames.associateWith { name -> entries.getValue(name).toString(Charsets.UTF_8) }
        val audio = entries.keys.filter { AUDIO.matches(it) }.sortedWith(compareBy({ partOf(it) }, { it }))
        val cover = entries.keys.firstOrNull { COVER.matches(it) }
            ?: book?.text("cover", "cover_path", "coverPath", "coverFile")
        val title = book?.text("title", "name", "book_title").orEmpty()
        if (book == null || title.isEmpty()) return null
        // قواعد الصيغة النهائية: مفيش format، وpages مصفوفة، وid آمن، والنص إجباري.
        if (book.has("format")) return null
        if (book.has("pages") && book.optJSONArray("pages") == null) return null
        if (text.values.all { it.isBlank() }) return null
        val rawId = book.text("id", "book_id", "slug")?.takeIf { it.isNotBlank() }
        if (rawId != null && !Regex("[a-z0-9-]+").matches(rawId)) return null
        return RawiBook(
            id = rawId ?: slugOf(title),
            title = title,
            author = book.text("author", "writer").orEmpty(),
            narrator = book.text("narrator", "voice", "reader", "narrator_name").orEmpty(),
            language = book.text("language", "lang", "locale") ?: "ar",
            coverEntry = cover,
            chapters = chaptersOf(book),
            audio = audio,
            pages = pagesOf(book, sync),
            text = text,
        )
    }

    private fun chaptersOf(book: JSONObject): List<RawiChapter> {
        val array = book.array("chapters", "chapter_list", "toc") ?: return emptyList()
        return (0 until array.length()).mapNotNull { index ->
            when (val item = array.opt(index)) {
                is String -> RawiChapter(item, null)
                is JSONObject -> {
                    val title = item.text("title", "name", "chapter_title") ?: return@mapNotNull null
                    RawiChapter(title, item.number("start_page", "startPage", "page"))
                }
                else -> null
            }
        }
    }

    private fun pagesOf(book: JSONObject, sync: JSONArray?): List<RawiPage> {
        // marks أولًا، وpages تتقرأ فقط لو marks فاضية.
        val marks = book.optJSONArray("marks")?.takeIf { it.length() > 0 }
        val source = marks ?: book.array("pages", "page_offsets", "positions") ?: sync
        if (source == null) return emptyList()
        return (0 until source.length()).mapNotNull { index ->
            val item = source.optJSONObject(index) ?: return@mapNotNull null
            val page = item.number("page", "page_number", "number") ?: return@mapNotNull null
            RawiPage(
                part = item.number("part", "part_index", "file") ?: 1,
                startMs = item.long("start_ms", "startMs", "start") ?: 0L,
                page = page,
            )
        }.sortedBy { it.page }
    }

    /** The number a text file carries, so pages stay in the order the package wrote them. */
    fun partOfName(name: String): Int = partOf(name)

    private fun partOf(name: String): Int =
        Regex("""(\d+)""").find(name.substringAfterLast('/'))?.value?.toIntOrNull() ?: Int.MAX_VALUE

    /** A stable id for packages that do not carry one, so the same book never installs twice. */
    fun slugOf(title: String): String = title.trim().lowercase()
        .replace(Regex("""[^a-z0-9-]+"""), "-")
        .trim('-')
        .take(64)
        .ifEmpty { "rawi-book" }
}

private fun JSONObject.text(vararg keys: String): String? =
    keys.firstNotNullOfOrNull { key -> optString(key).takeIf { it.isNotBlank() } }

private fun JSONObject.number(vararg keys: String): Int? =
    keys.firstNotNullOfOrNull { key -> if (has(key)) optInt(key) else null }

private fun JSONObject.long(vararg keys: String): Long? =
    keys.firstNotNullOfOrNull { key -> if (has(key)) optLong(key) else null }

private fun JSONObject.array(vararg keys: String): JSONArray? =
    keys.firstNotNullOfOrNull { key -> optJSONArray(key) }
