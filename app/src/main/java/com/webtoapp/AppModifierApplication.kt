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
