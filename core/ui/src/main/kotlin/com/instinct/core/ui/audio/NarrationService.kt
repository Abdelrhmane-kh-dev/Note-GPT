package com.instinct.core.ui.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat

/**
 * Keeps the narration visible while the owner is outside the app: a notification with the
 * book, the chapter and the transport controls, so pausing from the lock screen works
 * without opening الراوي again. The controller owns the values; the service only shows them.
 */
class NarrationService : Service() {

    companion object {
        const val CHANNEL = "narration"
        const val ID = 4171
        const val ACTION_START = "com.instinct.core.ui.NARRATION_START"
        const val ACTION_TOGGLE = "com.instinct.core.ui.NARRATION_TOGGLE"
        const val ACTION_NEXT = "com.instinct.core.ui.NARRATION_NEXT"
        const val ACTION_PREV = "com.instinct.core.ui.NARRATION_PREV"
        const val ACTION_STOP = "com.instinct.core.ui.NARRATION_STOP"

        /** What the notification says, and what its buttons do. The controller sets both. */
        var title: String = ""
        var subtitle: String = ""
        var playing: Boolean = false
        var onToggle: () -> Unit = {}
        var onNext: () -> Unit = {}
        var onPrev: () -> Unit = {}

        private var live: NarrationService? = null

        /** Repaints the notification after the narration state changed. */
        fun refresh() {
            live?.let { runCatching { it.post(it.buildNotification()) } }
        }

        /** Brings the notification up, or leaves the running one in place. */
        fun start(context: Context) {
            val intent = Intent(context, NarrationService::class.java).setAction(ACTION_START)
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            }
        }

        fun stop(context: Context) {
            playing = false
            runCatching { context.startService(Intent(context, NarrationService::class.java).setAction(ACTION_STOP)) }
            live = null
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        live = this
        channel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_TOGGLE -> { onToggle(); refresh() }
            ACTION_NEXT -> { onNext(); refresh() }
            ACTION_PREV -> { onPrev(); refresh() }
            ACTION_STOP -> { stopSelf(); return START_NOT_STICKY }
            else -> post(buildNotification())
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        if (live === this) live = null
        super.onDestroy()
    }

    private fun post(notification: Notification) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(ID, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
            } else {
                startForeground(ID, notification)
            }
        }.onFailure {
            runCatching { (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).notify(ID, notification) }
        }
    }

    private fun channel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL) != null) return
        val channel = NotificationChannel(CHANNEL, "الاستماع", NotificationManager.IMPORTANCE_LOW)
        channel.description = "تشغيل السرد وأزرار التحكم وهو شغال بره التطبيق"
        channel.setShowBadge(false)
        manager.createNotificationChannel(channel)
    }

    private fun action(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(this, NarrationService::class.java).setAction(action)
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or
            (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        return PendingIntent.getService(this, requestCode, intent, flags)
    }

    fun buildNotification(): Notification {
        channel()
        val open = packageManager.getLaunchIntentForPackage(packageName)?.let { launch ->
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
            PendingIntent.getActivity(this, 90, launch, flags)
        }
        val toggleLabel = if (playing) "إيقاف مؤقت" else "تشغيل"
        val toggleIcon = if (playing) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play
        return NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle(title.ifBlank { "الراوي" })
            .setContentText(subtitle)
            .setContentIntent(open)
            .setCategory(NotificationCompat.CATEGORY_TRANSPORT)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOnlyAlertOnce(true)
            .setOngoing(playing)
            .setShowWhen(false)
            .addAction(android.R.drawable.ic_media_previous, "الفصل السابق", action(ACTION_PREV, 1))
            .addAction(toggleIcon, toggleLabel, action(ACTION_TOGGLE, 2))
            .addAction(android.R.drawable.ic_media_next, "الفصل التالي", action(ACTION_NEXT, 3))
            .build()
    }
}
