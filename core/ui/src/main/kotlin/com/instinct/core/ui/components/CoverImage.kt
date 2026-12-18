package com.instinct.core.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.instinct.core.ui.theme.Type
import com.instinct.core.ui.theme.Sizes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.instinct.core.ui.books.Cover
import com.instinct.core.ui.theme.Paper

/** Draws a cover from wherever it lives: a shipped drawable or a file unpacked from a package. */
@Composable
fun CoverImage(
    cover: Cover,
    description: String?,
    modifier: Modifier = Modifier,
    scale: ContentScale = ContentScale.Crop,
    author: String? = null,
) {
    when (cover) {
        is Cover.Res -> if (cover.id == com.instinct.core.ui.R.drawable.cover_imported) {
            // كتاب لسه من غير غلاف: اسمه بالخط الكبير على كريمي، مش مربع رمادي.
            MissingCover(title = description, author = author, modifier = modifier)
        } else {
            Image(
                painter = painterResource(cover.id),
                contentDescription = description,
                contentScale = scale,
                modifier = modifier,
            )
        }
        is Cover.Path -> {
            // الغلاف بيتفك على خيط الخلفية وبمقاس الكارت، مش بالحجم الكامل على الـmain thread.
            val density = LocalDensity.current
            val targetPx = with(density) { 128.dp.roundToPx() }
            val bitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(
                initialValue = CoverCache.bitmap(cover.path, targetPx)?.asImageBitmap(),
                cover.path,
                targetPx,
            ) {
                if (value == null) {
                    val decoded = withContext(Dispatchers.IO) { CoverCache.load(cover.path, targetPx) }
                    value = decoded?.asImageBitmap()
                }
            }
            val shown = bitmap
            if (shown != null) {
                Image(
                    bitmap = shown,
                    contentDescription = description,
                    contentScale = scale,
                    modifier = modifier.fillMaxSize(),
                )
            } else {
                // لحد ما الصورة تجهز: الغلاف الناقص، مش مربع رمادي فاضي.
                MissingCover(title = description, author = author, modifier = modifier)
            }
        }
    }
}

/**
 * غلاف مؤقت لكتاب لسه غلافه ماوصلش: نقش الأندلس بخط خفيف، اسم الكتاب فوق والكاتب تحت،
 * وفاصل رفيع بينهم، فالكارت بيقرا كغلاف ناقص مش كمربع فاضي.
 */
@Composable
private fun MissingCover(title: String?, author: String?, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .shadow(2.dp, RoundedCornerShape(3.dp))
            .clip(RoundedCornerShape(3.dp))
            .background(Paper.heroCream)
            .border(Sizes.hairline, Paper.hairline, RoundedCornerShape(3.dp)),
    ) {
        Image(
            painter = painterResource(com.instinct.core.ui.R.drawable.rawi_pattern_alhambra),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.12f,
            colorFilter = ColorFilter.tint(Paper.accent),
            modifier = Modifier.fillMaxSize(),
        )
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title.orEmpty(),
                style = Type.display.copy(fontSize = 13.sp, lineHeight = 18.sp),
                color = Paper.ink,
                textAlign = TextAlign.Center,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.weight(1f))
            if (!author.isNullOrBlank()) {
                Box(Modifier.width(22.dp).height(1.dp).background(Paper.accent.copy(alpha = 0.5f)))
                Spacer(Modifier.height(6.dp))
                Text(
                    text = author,
                    style = Type.caption.copy(fontSize = 9.sp, lineHeight = 12.sp),
                    color = Paper.muted,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * كاش الأغلفة: كل غلاف بيتفك مرة واحدة بمقاسه المضغوط، ويفضل في الذاكرة.
 * ده اللي بيمنع الشاشة إنها تفك نفس الصور من الأول كل ما ترجع.
 */
private object CoverCache {
    private val cache = android.util.LruCache<String, android.graphics.Bitmap>(
        // ربع الذاكرة المتاحة للتطبيق كحد أقصى، بالكيلوبايت.
        ((Runtime.getRuntime().maxMemory() / 4) / 1024).toInt().coerceIn(4 * 1024, 32 * 1024),
    )

    private fun key(path: String, targetPx: Int) = path + "@" + targetPx

    fun bitmap(path: String, targetPx: Int): android.graphics.Bitmap? = cache.get(key(path, targetPx))

    fun load(path: String, targetPx: Int): android.graphics.Bitmap? {
        bitmap(path, targetPx)?.let { return it }
        val decoded = runCatching { decodeSampled(path, targetPx) }.getOrNull() ?: return null
        cache.put(key(path, targetPx), decoded)
        return decoded
    }

    /** بيفك الغلاف بأقل دقة تكفي العرض، مش بالحجم الأصلي. */
    private fun decodeSampled(path: String, targetPx: Int): android.graphics.Bitmap? {
        val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
        android.graphics.BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0) return null
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= targetPx) sample *= 2
        val opts = android.graphics.BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = android.graphics.Bitmap.Config.RGB_565
        }
        return android.graphics.BitmapFactory.decodeFile(path, opts)
    }
}
