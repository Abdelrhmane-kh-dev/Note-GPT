package com.instinct.core.ui.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File

/**
 * صورة الحساب: بتتقص مربع وبتتحفظ في ملفات التطبيق، فبتفضل موجودة بعد ما التطبيق يتقفل.
 * The picked photo is cropped square and kept in the app's own files, so it survives a relaunch.
 */
object AvatarStore {

    private const val NAME = "avatar.png"
    private const val SIDE = 512

    fun file(context: Context): File = File(context.filesDir, NAME)

    fun has(context: Context): Boolean = runCatching { file(context).isFile }.getOrDefault(false)

    /** Takes the photo the owner chose in the system picker and keeps it, square. */
    fun save(context: Context, uri: Uri): Boolean = runCatching {
        val original = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
            ?: return false
        val side = minOf(original.width, original.height)
        val square = Bitmap.createBitmap(
            original,
            (original.width - side) / 2,
            (original.height - side) / 2,
            side,
            side,
        )
        val scaled = Bitmap.createScaledBitmap(square, SIDE, SIDE, true)
        file(context).outputStream().use { scaled.compress(Bitmap.CompressFormat.PNG, 100, it) }
        true
    }.getOrDefault(false)

    fun load(context: Context): ImageBitmap? = runCatching {
        if (!has(context)) return null
        BitmapFactory.decodeFile(file(context).absolutePath)?.asImageBitmap()
    }.getOrNull()

    fun clear(context: Context) {
        runCatching { file(context).delete() }
    }
}
