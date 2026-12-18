package com.instinct.core.ui.books

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.zip.InflaterInputStream

/**
 * استيراد PDF نصي فقط، من غير مكتبات خارجية.
 * بيستخرج النص من تدفقات المحتوى المضغوطة، ولو مفيش طبقة نص حقيقية
 * بيرفض الملف كـPDF ممسوح بدل ما يخترع نص.
 */
class PdfImporter(private val context: Context) {

    fun install(uri: Uri, displayName: String?): InstallOutcome {
        val bytes = runCatching {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        }.getOrNull() ?: return InstallOutcome.NotAPackage
        if (!bytes.startsWithPdfHeader()) return InstallOutcome.NotAPackage
        val pages = extractPages(bytes)
        val totalChars = pages.sumOf { it.count { ch -> !ch.isWhitespace() } }
        if (pages.isEmpty() || totalChars < MIN_TEXT_CHARS) return InstallOutcome.ScannedPdf

        val title = (displayName ?: "كتاب PDF").removeSuffix(".pdf").removeSuffix(".PDF")
            .ifBlank { "كتاب PDF" }
        val id = "pdf-" + MessageDigest.getInstance("SHA-256").digest(bytes)
            .take(8).joinToString("") { "%02x".format(it) }
        val importer = RawiImporter(context)
        val target = File(importer.libraryDir(), id)
        if (!target.isDirectory) {
            target.mkdirs()
            renderCover(uri, File(target, "cover.jpg"))
            val chapters = JSONArray().put(
                JSONObject().put("title", title).put(
                    "pages",
                    JSONArray(pages.mapIndexed { index, text ->
                        JSONObject().put("number", index + 1).put("text", text.trim())
                    }),
                ),
            )
            File(target, "text.json").writeText(
                JSONObject()
                    .put("id", id).put("title", title).put("author", "")
                    .put("license", "imported-pdf").put("chapters", chapters).toString(),
            )
            File(target, "book.json").writeText(
                JSONObject()
                    .put("id", id).put("title", title).put("author", "")
                    .put("narrator", "").put("language", "ar")
                    .put("cover", "cover.jpg").put("audio", JSONArray())
                    .put("chapters", JSONArray(listOf(title)))
                    .put("pages", JSONArray()).toString(),
            )
        }
        val book = RawiBook(
            id = id, title = title, author = "", narrator = "", language = "ar",
            coverEntry = "cover.jpg",
            chapters = listOf(RawiChapter(title, 1)),
            audio = emptyList(), pages = emptyList(),
        )
        return InstallOutcome.Installed(book)
    }

    /** الغلاف من أول صفحة في الملف نفسه، بنسبة 2:3. */
    private fun renderCover(uri: Uri, out: File) {
        runCatching {
            val descriptor: ParcelFileDescriptor =
                context.contentResolver.openFileDescriptor(uri, "r") ?: return
            descriptor.use { fd ->
                PdfRenderer(fd).use { renderer ->
                    if (renderer.pageCount == 0) return
                    renderer.openPage(0).use { page ->
                        val bitmap = Bitmap.createBitmap(1000, 1500, Bitmap.Config.ARGB_8888)
                        bitmap.eraseColor(android.graphics.Color.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        FileOutputStream(out).use { sink ->
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 88, sink)
                        }
                        bitmap.recycle()
                    }
                }
            }
        }
    }

    private fun ByteArray.startsWithPdfHeader(): Boolean =
        size > 4 && this[0] == '%'.code.toByte() && this[1] == 'P'.code.toByte() &&
            this[2] == 'D'.code.toByte() && this[3] == 'F'.code.toByte()

    /** كل تدفق محتوى فيه نص يبقى صفحة، بترتيب ظهوره في الملف. */
    private fun extractPages(bytes: ByteArray): List<String> {
        val pages = mutableListOf<String>()
        var from = 0
        while (true) {
            val streamStart = indexOf(bytes, STREAM, from) ?: break
            val dataStart = streamStart + STREAM.size + when {
                bytes.getOrNull(streamStart + STREAM.size) == '\r'.code.toByte() -> 2
                bytes.getOrNull(streamStart + STREAM.size) == '\n'.code.toByte() -> 1
                else -> 0
            }
            val streamEnd = indexOf(bytes, ENDSTREAM, dataStart) ?: break
            val raw = bytes.copyOfRange(dataStart, streamEnd)
            val content = runCatching {
                InflaterInputStream(raw.inputStream()).use { it.readBytes() }
            }.getOrNull() ?: raw
            val text = extractText(content)
            if (text.count { !it.isWhitespace() } >= MIN_PAGE_CHARS) pages += text
            from = streamEnd + ENDSTREAM.size
        }
        return pages
    }

    /** نصوص Tj وTJ من تدفق محتوى PDF، حرفية وست عشرية. */
    private fun extractText(content: ByteArray): String {
        val source = content.toString(Charsets.ISO_8859_1)
        if (!source.contains("BT")) return ""
        val out = StringBuilder()
        val literal = Regex("""\((?:\\.|[^()\\])*\)\s*(?:Tj|'|")""")
        literal.findAll(source).forEach { match ->
            out.append(unescapePdf(match.value.substringBeforeLast(')').drop(1))).append(' ')
        }
        val hex = Regex("""<([0-9A-Fa-f\s]+)>\s*Tj""")
        hex.findAll(source).forEach { match ->
            val digits = match.groupValues[1].replace(Regex("\\s"), "")
            val decoded = StringBuilder()
            var i = 0
            while (i + 3 < digits.length) {
                val code = digits.substring(i, i + 4).toIntOrNull(16) ?: break
                if (code in 0x0600..0x06FF || code in 0x20..0x7E) decoded.append(code.toChar())
                i += 4
            }
            if (decoded.isNotBlank()) out.append(decoded).append(' ')
        }
        return out.toString().replace(Regex("[ \\t]+"), " ").trim()
    }

    private fun unescapePdf(text: String): String {
        val out = StringBuilder()
        var i = 0
        while (i < text.length) {
            val ch = text[i]
            if (ch == '\\' && i + 1 < text.length) {
                when (val next = text[i + 1]) {
                    'n' -> out.append('\n')
                    'r', 't' -> out.append(' ')
                    '(', ')', '\\' -> out.append(next)
                    else -> out.append(next)
                }
                i += 2
            } else {
                out.append(ch)
                i += 1
            }
        }
        return out.toString()
    }

    private fun indexOf(bytes: ByteArray, needle: ByteArray, from: Int): Int? {
        if (from >= bytes.size) return null
        outer@ for (i in from..bytes.size - needle.size) {
            for (j in needle.indices) if (bytes[i + j] != needle[j]) continue@outer
            return i
        }
        return null
    }

    private companion object {
        val STREAM = "stream".toByteArray(Charsets.US_ASCII)
        val ENDSTREAM = "endstream".toByteArray(Charsets.US_ASCII)
        const val MIN_TEXT_CHARS = 200
        const val MIN_PAGE_CHARS = 20
    }
}
