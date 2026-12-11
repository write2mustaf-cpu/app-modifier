package com.webtoapp.core.apkeditor

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.webtoapp.R
import com.webtoapp.core.i18n.StringsF

object ApkToolNotifications {

    private const val CHANNEL_ID = "apk_tool_tasks"
    private const val NOTIFICATION_ID = 4401

    fun start(context: Context, text: String) = post(context, text, 0, ongoing = true)

    fun update(context: Context, text: String, progress: Int) = post(context, text, progress, ongoing = true)

    fun finish(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        runCatching { manager.cancel(NOTIFICATION_ID) }
    }

    private fun post(context: Context, text: String, progress: Int, ongoing: Boolean) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        runCatching {
            ensureChannel(manager)
            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(StringsF.apkToolTitle)
                .setContentText(text)
                .setOngoing(ongoing)
                .setOnlyAlertOnce(true)
                .setSilent(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
            if (progress in 1..99) builder.setProgress(100, progress, false)
            manager.notify(NOTIFICATION_ID, builder.build())
        }
    }

    private fun ensureChannel(manager: NotificationManager) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        runCatching {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, StringsF.apkToolTitle, NotificationManager.IMPORTANCE_LOW)
            )
        }
    }
}
