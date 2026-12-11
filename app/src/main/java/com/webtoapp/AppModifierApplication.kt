package com.webtoapp

import android.app.Application
import com.webtoapp.core.activation.ActivationManager
import com.webtoapp.core.announcement.AnnouncementManager
import com.webtoapp.core.i18n.HostLanguage
import com.webtoapp.core.i18n.Strings
import com.webtoapp.core.logging.AppLogger

class AppModifierApplication : Application() {

    val activationManager by lazy { ActivationManager(this) }
    val announcementManager by lazy { AnnouncementManager(this) }

    override fun onCreate() {
        super.onCreate()
        instance = this
        AppLogger.init(this)
        Strings.initialize(this)
        HostLanguage.applyBlocking(this)
        announcementManager.startNetworkMonitoring()
        installCrashLogger()
    }

    private fun installCrashLogger() {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                java.io.File(filesDir, "last_crash.txt").writeText(
                    java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US)
                        .format(java.util.Date()) + "\n" +
                        thread.name + "\n" + android.util.Log.getStackTraceString(throwable)
                )
            }
            previous?.uncaughtException(thread, throwable)
        }
    }

    override fun onTerminate() {
        announcementManager.stopNetworkMonitoring()
        super.onTerminate()
    }

    companion object {
        private lateinit var instance: AppModifierApplication

        fun getInstance(): AppModifierApplication = instance

        val activation: ActivationManager
            get() = instance.activationManager

        val announcement: AnnouncementManager
            get() = instance.announcementManager
    }
}
