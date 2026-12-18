package com.instinct.core.ui

import android.app.Notification
import android.app.NotificationManager
import com.instinct.core.ui.audio.NarrationService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The recording stays visible outside the app: the notification names the book and the
 * chapter, carries the three transport buttons, and lives on a channel the system accepts.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NarrationNotificationTest {

    @Test
    fun theNotificationNamesTheBookAndCarriesTheTransportButtons() {
        NarrationService.title = "طوق الحمامة"
        NarrationService.subtitle = "الفصل 3 من 32"
        NarrationService.playing = true

        val service = Robolectric.buildService(NarrationService::class.java).create().get()
        val notification = service.buildNotification()

        assertEquals("طوق الحمامة", notification.extras.getString(Notification.EXTRA_TITLE))
        assertEquals("الفصل 3 من 32", notification.extras.getString(Notification.EXTRA_TEXT))
        assertEquals(3, notification.actions.size)
        assertEquals("الفصل السابق", notification.actions[0].title.toString())
        assertEquals("إيقاف مؤقت", notification.actions[1].title.toString())
        assertEquals("الفصل التالي", notification.actions[2].title.toString())
        assertTrue(notification.flags and Notification.FLAG_ONGOING_EVENT != 0)

        val manager = service.getSystemService(NotificationManager::class.java)
        assertNotNull(manager.getNotificationChannel(NarrationService.CHANNEL))
    }

    @Test
    fun aPausedRecordingOffersPlayInsteadOfPause() {
        NarrationService.title = "طوق الحمامة"
        NarrationService.subtitle = "الفصل 3 من 32"
        NarrationService.playing = false

        val service = Robolectric.buildService(NarrationService::class.java).create().get()
        val notification = service.buildNotification()

        assertEquals("تشغيل", notification.actions[1].title.toString())
        assertTrue(notification.flags and Notification.FLAG_ONGOING_EVENT == 0)
    }
}
