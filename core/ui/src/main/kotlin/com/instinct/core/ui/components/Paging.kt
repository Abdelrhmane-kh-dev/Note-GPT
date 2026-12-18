package com.instinct.core.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import com.instinct.core.ui.books.BlockKind
import com.instinct.core.ui.books.BookBlock

/** One page as the reader shows it: whole blocks, or whole lines of a block. */
data class ShownPage(val chapter: String, val blocks: List<BookBlock>) {
    val text: String get() = blocks.joinToString("\n\n") { it.text }
}

/** The space a page leaves before a block, in pixels. */
data class PageMetrics(val gapVerse: Int, val gapProse: Int) {
    fun gap(block: BookBlock): Int = if (block.kind == BlockKind.Verse) gapVerse else gapProse
}

/**
 * Lays the book's blocks into pages that fit the page box exactly.
 *
 * A page breaks only between whole lines, so it never ends with a line sliced in half: when a
 * block does not fit, the lines that do fit stay and the rest moves to the next page. Verse
 * keeps its centring and a verse line that wraps stays inside its own block.
 */
fun paginate(
    flow: List<Pair<String, BookBlock>>,
    style: TextStyle,
    widthPx: Int,
    heightPx: Int,
    metrics: PageMetrics,
    measurer: TextMeasurer,
): List<ShownPage> {
    if (flow.isEmpty() || widthPx <= 0 || heightPx <= 0) return emptyList()
    val pages = mutableListOf<ShownPage>()
    var page = mutableListOf<BookBlock>()
    var chapter = flow.first().first
    var used = 0
    val pending = ArrayDeque(flow)

    fun closePage() {
        if (page.isNotEmpty()) pages += ShownPage(chapter, page)
        page = mutableListOf()
        used = 0
    }

    while (pending.isNotEmpty()) {
        val (blockChapter, block) = pending.first()
        val gap = if (page.isEmpty()) 0 else metrics.gap(block)
        val room = heightPx - used - gap
        val style = styleFor(style, block)
        val whole = measurer.measure(AnnotatedString(block.text), style, constraints = Constraints(maxWidth = widthPx))
        if (whole.size.height <= room) {
            if (page.isEmpty()) chapter = blockChapter
            page += block
            used += gap + whole.size.height
            pending.removeFirst()
            continue
        }
        val split = splitAtWholeLine(block, style, widthPx, room, measurer)
        if (split == null) {
            // Not even one line fits here. Start a fresh page; if it still does not fit on an
            // empty page the block is taller than the page and is placed as it is.
            if (page.isEmpty()) {
                chapter = blockChapter
                page += block
                used += whole.size.height
                pending.removeFirst()
            } else {
                closePage()
            }
            continue
        }
        if (page.isEmpty()) chapter = blockChapter
        page += split.first
        pending[0] = blockChapter to split.second
        closePage()
    }
    closePage()
    return pages
}

private fun styleFor(base: TextStyle, block: BookBlock): TextStyle =
    if (block.kind == BlockKind.Verse) base.copy(textAlign = TextAlign.Center) else base

/** The whole lines of [block] that fit in [roomPx], and the rest. */
private fun splitAtWholeLine(
    block: BookBlock,
    style: TextStyle,
    widthPx: Int,
    roomPx: Int,
    measurer: TextMeasurer,
): Pair<BookBlock, BookBlock>? {
    if (roomPx <= 0) return null
    val layout = measurer.measure(AnnotatedString(block.text), style, constraints = Constraints(maxWidth = widthPx))
    var lastFitting = -1
    for (line in 0 until layout.lineCount) {
        if (layout.getLineBottom(line) <= roomPx) lastFitting = line else break
    }
    if (lastFitting < 0) return null
    val end = layout.getLineEnd(lastFitting, visibleEnd = true)
    if (end >= block.text.length) return null
    val head = block.text.substring(0, end).trimEnd()
    val tail = block.text.substring(end).trimStart()
    if (head.isEmpty() || tail.isEmpty()) return null
    return BookBlock(block.kind, head) to BookBlock(block.kind, tail)
}
