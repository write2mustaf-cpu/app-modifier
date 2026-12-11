package com.webtoapp.core.apkeditor

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.webtoapp.R
import com.webtoapp.core.i18n.StringsF

class ApkToolTaskService : Service() {

    companion object {
        private const val CHANNEL_ID = "apk_tool_tasks"
        private const val NOTIFICATION_ID = 4401
        private const val EXTRA_TITLE = "title"

        fun start(context: Context, title: String) {
            val intent = Intent(context, ApkToolTaskService::class.java).putExtra(EXTRA_TITLE, title)
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            }
        }

        fun update(context: Context, text: String, progress: Int) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            runCatching {
                manager.notify(NOTIFICATION_ID, buildNotification(context, StringsF.apkToolTitle, text, progress))
            }
        }

        fun stop(context: Context) {
            runCatching { context.stopService(Intent(context, ApkToolTaskService::class.java)) }
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            runCatching { manager.cancel(NOTIFICATION_ID) }
        }

        private fun buildNotification(
            context: Context,
            title: String,
            text: String,
            progress: Int
        ): Notification {
            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(text)
                .setOngoing(progress in 1..99)
                .setOnlyAlertOnce(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
            if (progress in 1..99) {
                builder.setProgress(100, progress, false)
            }
            return builder.build()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ensureChannel()
        val title = intent?.getStringExtra(EXTRA_TITLE) ?: StringsF.apkToolTitle
        val notification = buildNotification(this, title, StringsF.apkToolUnpacking, 0)
        runCatching { startForeground(NOTIFICATION_ID, notification) }
        return START_NOT_STICKY
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        runCatching {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, StringsF.apkToolTitle, NotificationManager.IMPORTANCE_LOW)
            )
        }
    }
}
