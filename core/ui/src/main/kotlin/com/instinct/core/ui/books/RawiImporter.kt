package com.instinct.core.ui.books

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.zip.ZipInputStream

/**
 * Installs a `.rawi` package the owner opens from a file manager, Telegram or WhatsApp.
 *
 * The package is unpacked into the app's own storage, so the book keeps working offline and
 * the original file can be deleted. Installing the same book twice does not duplicate it: the
 * book id decides, and an existing install is left untouched.
 */
class RawiImporter(private val context: Context) {

    /** Where every imported book lives: files/books/<id>/. */
    fun libraryDir(): File = File(context.filesDir, "books").apply { mkdirs() }

    fun isInstalled(id: String): Boolean = File(libraryDir(), id).isDirectory

    /**
     * Reads the package at [uri] and installs it. Returns the book, or null when the file is
     * not a readable package.
     */
    fun install(uri: Uri): RawiBook? = install { context.contentResolver.openInputStream(uri) }

    /**
     * The path the app's import screen uses: same install, but it says why a package was
     * refused instead of failing quietly, and it refuses a package with no cover.
     */
    fun installChecked(uri: Uri, displayName: String?): InstallOutcome {
        if (displayName != null && displayName.endsWith(".pdf", ignoreCase = true)) {
            return PdfImporter(context).install(uri, displayName)
        }
        if (displayName != null && !displayName.endsWith(".rawi", ignoreCase = true)) {
            return InstallOutcome.NotRawiFile
        }
        val book = readBook { context.contentResolver.openInputStream(uri) }
            ?: return InstallOutcome.NotAPackage
        if (book.text.values.all { it.isBlank() }) return InstallOutcome.NoText
        val coverEntry = book.coverEntry
        if (coverEntry.isNullOrBlank()) return InstallOutcome.NoCover
        if (!isInstalled(book.id)) {
            val target = File(libraryDir(), book.id)
            target.mkdirs()
            val opened = runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    ZipInputStream(stream.buffered()).use { zip -> unpack(zip, target) }
                }
            }.getOrNull()
            if (opened == null) {
                target.deleteRecursively()
                return InstallOutcome.NotAPackage
            }
            File(target, MANIFEST).writeText(manifestOf(book).toString())
            writeText(book, target)
        }
        // The cover is mandatory: a package that names one but does not carry it is refused.
        val coverFile = File(File(libraryDir(), book.id), coverEntry)
        val inside = runCatching {
            coverFile.canonicalPath.startsWith(File(libraryDir(), book.id).canonicalPath)
        }.getOrDefault(false)
        if (!inside || !coverFile.isFile) {
            File(libraryDir(), book.id).deleteRecursively()
            return InstallOutcome.NoCover
        }
        return InstallOutcome.Installed(book)
    }

    /** The same install from any stream opener, which is what the tests drive. */
    fun install(open: () -> java.io.InputStream?): RawiBook? {
        val book = readBook(open)
        if (book != null && !isInstalled(book.id)) {
            val target = File(libraryDir(), book.id)
            target.mkdirs()
            open()?.use { stream -> ZipInputStream(stream.buffered()).use { zip -> unpack(zip, target) } }
            File(target, MANIFEST).writeText(manifestOf(book).toString())
            writeText(book, target)
        }
        return book
    }

    private fun readBook(open: () -> java.io.InputStream?): RawiBook? =
        open()?.use { stream -> ZipInputStream(stream.buffered()).use { zip -> RawiPackage.read(zip) } }

    /** Every book already on the device, newest install first. */
    fun installed(): List<RawiBook> = libraryDir().listFiles().orEmpty()
        .filter { it.isDirectory }
        .mapNotNull { dir -> File(dir, MANIFEST).takeIf { it.isFile }?.let { readManifest(it.readText()) } }
        .sortedByDescending { it.title }

    private fun unpack(zip: ZipInputStream, target: File) {
        var entry = zip.nextEntry
        while (entry != null) {
            val name = entry.name
            if (!entry.isDirectory && isSafe(name)) {
                val out = File(target, name)
                out.parentFile?.mkdirs()
                out.outputStream().use { sink -> zip.copyTo(sink) }
            }
            entry = zip.nextEntry
        }
    }

    /** A package never writes outside its own folder. */
    private fun isSafe(name: String): Boolean =
        !name.startsWith("/") && !name.contains("..") && !name.contains('\\')

    /**
     * Turns the package's own text files into the book file the reader already knows how to
     * page, so an imported book opens like a shipped one. Nothing is split or renumbered:
     * one text file is one page, and the chapter list decides where a chapter starts.
     */
    private fun writeText(book: RawiBook, target: File) {
        if (book.text.isEmpty()) return
        val files = book.text.entries.sortedWith(compareBy({ RawiPackage.partOfName(it.key) }, { it.key }))
        // ملف نصي لكل فصل، وكل صفحة تبدأ بـ[[page:N]]. من غير علامات: ملف = صفحة.
        val marker = Regex("""\[\[page:(\d+)]]""")
        val chapters = mutableListOf<JSONObject>()
        files.forEachIndexed { fileIndex, entry ->
            val body = entry.value
            val matches = marker.findAll(body).toList()
            val pages = JSONArray()
            if (matches.isEmpty()) {
                pages.put(JSONObject().put("number", fileIndex + 1).put("text", body.trim()))
            } else {
                matches.forEachIndexed { i, match ->
                    val start = match.range.last + 1
                    val end = matches.getOrNull(i + 1)?.range?.first ?: body.length
                    pages.put(
                        JSONObject()
                            .put("number", match.groupValues[1].toIntOrNull() ?: (i + 1))
                            .put("text", body.substring(start, end).trim()),
                    )
                }
            }
            chapters += JSONObject()
                .put("title", book.chapters.getOrNull(fileIndex)?.title ?: "")
                .put("pages", pages)
        }
        val root = JSONObject()
            .put("id", book.id)
            .put("title", book.title)
            .put("author", book.author)
            .put("license", "imported")
            .put("chapters", JSONArray(chapters))
        File(target, TEXT_FILE).writeText(root.toString())
    }

    private fun manifestOf(book: RawiBook): JSONObject = JSONObject()
        .put("id", book.id)
        .put("title", book.title)
        .put("author", book.author)
        .put("narrator", book.narrator)
        .put("language", book.language)
        .put("cover", book.coverEntry.orEmpty())
        .put("audio", JSONArray(book.audio))
        .put("chapters", JSONArray(book.chapters.map { it.title }))
        .put(
            "pages",
            JSONArray(
                book.pages.map { page ->
                    JSONObject().put("part", page.part).put("start_ms", page.startMs).put("page", page.page)
                },
            ),
        )

    private fun readManifest(text: String): RawiBook? {
        val json = runCatching { JSONObject(text) }.getOrNull()
        val title = json?.optString("title")?.takeIf { it.isNotBlank() }
        return if (json == null || title == null) null else RawiBook(
            id = json.optString("id"),
            title = title,
            author = json.optString("author"),
            narrator = json.optString("narrator"),
            language = json.optString("language", "ar"),
            coverEntry = json.optString("cover").takeIf { it.isNotBlank() },
            chapters = json.optJSONArray("chapters")?.let { array ->
                (0 until array.length()).map { RawiChapter(array.optString(it), null) }
            }.orEmpty(),
            audio = json.optJSONArray("audio")?.let { array ->
                (0 until array.length()).map { array.optString(it) }
            }.orEmpty(),
            pages = json.optJSONArray("pages")?.let { array ->
                (0 until array.length()).mapNotNull { index ->
                    val item = array.optJSONObject(index) ?: return@mapNotNull null
                    RawiPage(item.optInt("part", 1), item.optLong("start_ms"), item.optInt("page"))
                }
            }.orEmpty(),
        )
    }

    private companion object {
        const val MANIFEST = "book.json"
    }
}
