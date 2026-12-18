package com.instinct.core.ui

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.instinct.core.ui.data.AvatarStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * «إضافة صورة» حقيقية: الصورة اللي مان بيختارها بتتحفظ في التطبيق، وبتترجع بعد إعادة الفتح.
 * The photo survives the picker: it lands in the app's files and reads back as a square.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AvatarStoreTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun aPickedPhotoIsKeptAndComesBackAfterARelaunch() {
        AvatarStore.clear(context)
        assertTrue(!AvatarStore.has(context))

        // صورة غريبة المقاس: المفروض تتقص مربع.
        val wide = Bitmap.createBitmap(900, 600, Bitmap.Config.ARGB_8888)
        val source = File(context.cacheDir, "picked.png")
        source.outputStream().use { wide.compress(Bitmap.CompressFormat.PNG, 100, it) }

        assertTrue(AvatarStore.save(context, Uri.fromFile(source)))
        assertTrue(AvatarStore.has(context))

        val stored = AvatarStore.load(context)
        assertNotNull(stored)
        assertEquals(512, stored!!.width)
        assertEquals(512, stored.height)
        assertTrue(AvatarStore.file(context).isFile)
    }
}
