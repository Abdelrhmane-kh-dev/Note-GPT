package com.instinct.core.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.instinct.core.ui.data.Highlight
import com.instinct.core.ui.theme.Paper
import com.instinct.core.ui.theme.Radius
import com.instinct.core.ui.theme.Space
import com.instinct.core.ui.theme.Type
import java.io.File
import java.io.FileOutputStream

/** ألوان كارت مشاركة الاقتباس: كريمي، طيني فاتح، فحمي. */
private val QuoteCardColors = listOf(
    Triple(0xFFFAF7F2.toInt(), 0xFF221D17.toInt(), 0xFFA9502A.toInt()),
    Triple(0xFFF3E3D6.toInt(), 0xFF221D17.toInt(), 0xFFA9502A.toInt()),
    Triple(0xFF221D17.toInt(), 0xFFFAF7F2.toInt(), 0xFFE8B48C.toInt()),
)

/**
 * صورة اقتباس auto-fit: حجم الخط بيقل لحد ما النص كله يدخل،
 * ممنوع القص وممنوع السكرول جوه الصورة.
 */
fun quoteBitmap(
    quote: String,
    bookTitle: String,
    author: String,
    showBook: Boolean,
    showAuthor: Boolean,
    colorIndex: Int,
    rounded: Boolean,
): Bitmap {
    val width = 1080
    val height = 1350
    val (bg, ink, accent) = QuoteCardColors[colorIndex.coerceIn(0, QuoteCardColors.lastIndex)]
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val radius = if (rounded) 64f else 0f
    canvas.drawRoundRect(RectF(0f, 0f, width.toFloat(), height.toFloat()), radius, radius,
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bg })
    val margin = 96f
    val textWidth = width - margin * 2
    val footer = listOfNotNull(
        bookTitle.takeIf { showBook && it.isNotBlank() },
        author.takeIf { showAuthor && it.isNotBlank() },
    ).joinToString(" · ")
    val available = height - margin * 2 - if (footer.isBlank()) 120f else 260f

    var fontSize = 64f
    var lines: List<String> = emptyList()
    var lineHeight = 0f
    while (fontSize >= 24f) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            textSize = fontSize
            typeface = Typeface.SERIF
        }
        lines = wrapText("« $quote »", paint, textWidth)
        lineHeight = fontSize * 1.65f
        if (lines.size * lineHeight <= available) break
        fontSize -= 4f
    }
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ink
        textSize = fontSize
        typeface = Typeface.SERIF
        textAlign = Paint.Align.CENTER
    }
    var y = margin + (available - lines.size * lineHeight) / 2f + fontSize
    lines.forEach { line ->
        canvas.drawText(line, width / 2f, y, paint)
        y += lineHeight
    }
    val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
    canvas.drawRoundRect(
        RectF(width / 2f - 48f, height - margin - 120f, width / 2f + 48f, height - margin - 112f),
        4f, 4f, accentPaint,
    )
    if (footer.isNotBlank()) {
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            textSize = 36f
            typeface = Typeface.SANS_SERIF
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(footer, width / 2f, height - margin - 32f, footerPaint)
    }
    return bitmap
}

private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
    val words = text.split(Regex("\\s+")).filter { it.isNotBlank() }
    val lines = mutableListOf<String>()
    var current = ""
    words.forEach { word ->
        val next = if (current.isEmpty()) word else "$current $word"
        if (paint.measureText(next) <= maxWidth || current.isEmpty()) {
            current = next
        } else {
            lines += current
            current = word
        }
    }
    if (current.isNotBlank()) lines += current
    return lines
}

private fun shareQuoteImage(context: Context, bitmap: Bitmap, quote: String) {
    val dir = File(context.cacheDir, "quotes").apply { mkdirs() }
    val file = File(dir, "quote-${System.currentTimeMillis()}.png")
    FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, quote)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(send, "مشاركة الاقتباس"))
}

/** حوار مشاركة الاقتباس: معاينة الصورة زي ما هتخرج بالظبط، وخيارات، وزر مشاركة. */
@Composable
fun QuoteShareDialog(
    highlight: Highlight,
    bookTitle: String,
    author: String,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var showBook by remember { mutableStateOf(true) }
    var showAuthor by remember { mutableStateOf(true) }
    var colorIndex by remember { mutableStateOf(0) }
    var rounded by remember { mutableStateOf(true) }
    val bitmap = remember(highlight, showBook, showAuthor, colorIndex, rounded) {
        quoteBitmap(highlight.text, bookTitle, author, showBook, showAuthor, colorIndex, rounded)
    }
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper.surface,
        title = {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("مشاركة الاقتباس", style = Type.h2, color = Paper.ink, modifier = Modifier.weight(1f))
                Text("×", style = Type.h1, color = Paper.muted,
                    modifier = Modifier.clickable(onClickLabel = "اقفل", onClick = onDismiss).padding(Space.x2))
            }
        },
        text = {
            Column {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "معاينة صورة الاقتباس",
                    modifier = Modifier.fillMaxWidth().aspectRatio(1080f / 1350f)
                        .clip(RoundedCornerShape(if (rounded) Radius.card else 0.dp)),
                )
                Spacer(Modifier.height(Space.x4))
                Row(horizontalArrangement = Arrangement.spacedBy(Space.x2)) {
                    ToggleChip("اسم الكتاب", showBook) { showBook = !showBook }
                    ToggleChip("المؤلف", showAuthor) { showAuthor = !showAuthor }
                    ToggleChip("حواف دائرية", rounded) { rounded = !rounded }
                }
                Spacer(Modifier.height(Space.x3))
                Row(horizontalArrangement = Arrangement.spacedBy(Space.x3)) {
                    QuoteCardColors.forEachIndexed { index, colors ->
                        Box(
                            modifier = Modifier.size(36.dp).clip(CircleShape)
                                .background(androidx.compose.ui.graphics.Color(colors.first))
                                .border(
                                    if (index == colorIndex) 2.dp else 1.dp,
                                    if (index == colorIndex) Paper.accent else Paper.hairline,
                                    CircleShape,
                                )
                                .clickable(onClickLabel = "لون الكارت") { colorIndex = index },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Text(
                "مشاركة",
                style = Type.label,
                color = Paper.accent,
                modifier = Modifier.clickable {
                    shareQuoteImage(context, bitmap, highlight.text)
                    onDismiss()
                }.padding(Space.x3),
            )
        },
        dismissButton = {
            Text("إلغاء", style = Type.label, color = Paper.muted,
                modifier = Modifier.clickable(onClick = onDismiss).padding(Space.x3))
        },
    )
}

@Composable
private fun ToggleChip(label: String, on: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier.clip(RoundedCornerShape(Radius.pill))
            .background(if (on) Paper.accent else Paper.surfaceVariant)
            .clickable(onClickLabel = label, onClick = onClick)
            .padding(horizontal = Space.x3, vertical = Space.x2),
    ) {
        Text(label, style = Type.caption, color = if (on) Paper.onSecondary else Paper.ink)
    }
}
