package com.webtoapp.data.model

enum class AnnouncementTemplateType {
    MINIMAL,
    XIAOHONGSHU,
    GRADIENT,
    GLASSMORPHISM,
    NEON,
    CUTE,
    ELEGANT,
    FESTIVE,
    DARK,
    NATURE
}

enum class AnnouncementTriggerMode {
    ON_LAUNCH,
    ON_INTERVAL,
    ON_NO_NETWORK
}

enum class WindowTheme { LIGHT, DARK }

enum class WindowAnimationStyle { NONE, SCALE, FADE }

enum class WindowButtonStyle { PRIMARY, TONAL, OUTLINE, DANGER }

enum class WindowActionType {
    CLOSE,
    OPEN_URL,
    COPY,
    SHARE,
    LAUNCH,
    NEXT,
    SUBMIT,
    OPEN_PACKAGE,
    SHOW_HTML,
    AI_CHAT
}

data class WindowButtonSpec(
    val id: String = "",
    val text: String = "",
    val style: WindowButtonStyle = WindowButtonStyle.PRIMARY,
    val action: WindowActionType = WindowActionType.CLOSE,
    val value: String = "",
    val htmlFile: String? = null,
    val aiEndpoint: String? = null,
    val aiKey: String? = null,
    val aiModel: String? = null,
    val aiPrompt: String? = null
)

data class AnnouncementWindow(
    val title: String = "",
    val content: String = "",
    val contentIsHtml: Boolean = false,
    val theme: WindowTheme = WindowTheme.LIGHT,
    val background: String? = null,
    val textColor: String? = null,
    val accent: String? = null,
    val cornerRadius: Int = 20,
    val widthPercent: Int = 88,
    val heightPercent: Int = 0,
    val draggable: Boolean = false,
    val animation: WindowAnimationStyle = WindowAnimationStyle.SCALE,
    val autoCloseSeconds: Int = 0,
    val countdownVisible: Boolean = false,
    val closable: Boolean = true,
    val showIcon: Boolean = true,
    val iconPath: String? = null,
    val iconSizeDp: Int = 56,
    val iconPosition: WindowIconPosition = WindowIconPosition.TOP,
    val inputHint: String = "",
    val inputSecret: Boolean = false,
    val buttons: List<WindowButtonSpec> = defaultButtons()
) {
    companion object {
        fun defaultButtons(): List<WindowButtonSpec> = listOf(
            WindowButtonSpec(id = "primary", text = "OK", style = WindowButtonStyle.PRIMARY)
        )
    }
}

enum class WindowIconPosition { TOP, LEFT }

enum class ShowFrequency { ONCE, EVERY_LAUNCH, INTERVAL }

data class ShowSchedule(
    val mode: ShowFrequency = ShowFrequency.EVERY_LAUNCH,
    val delaySeconds: Int = 0,
    val maxShows: Int = 0,
    val intervalMinutes: Int = 0,
    val startDay: Long = 0L,
    val endDay: Long = 0L,
    val weekdaysMask: Int = 0,
    val timeStartMinute: Int = -1,
    val timeEndMinute: Int = -1,
    val paused: Boolean = false,
    val showOnLaunch: Boolean = true,
    val showOnNoNetwork: Boolean = false,
    val networkDelaySeconds: Int = 0,
    val networkReappearMinutes: Int = 0,
    val bypassIntervalOnLaunch: Boolean = false,
    val oncePerDay: Boolean = false,
    val minLaunches: Int = 0
)

data class Announcement(
    val title: String = "",
    val content: String = "",
    val contentIsHtml: Boolean = false,
    val linkUrl: String? = null,
    val linkText: String? = null,
    val showOnce: Boolean = true,
    val enabled: Boolean = true,
    val version: Int = 1,
    val template: AnnouncementTemplateType = AnnouncementTemplateType.XIAOHONGSHU,
    val requireConfirmation: Boolean = false,
    val allowNeverShow: Boolean = true,
    val triggerOnLaunch: Boolean = true,
    val triggerOnNoNetwork: Boolean = false,
    val triggerIntervalMinutes: Int = 0,
    val triggerIntervalIncludeLaunch: Boolean = false,
    val showIcon: Boolean = true,
    val customIconPath: String? = null,
    val window: AnnouncementWindow = AnnouncementWindow(),
    val secondWindow: AnnouncementWindow? = null,
    val schedule: ShowSchedule = ShowSchedule()
)

data class SplashConfig(
    val type: SplashType = SplashType.IMAGE,
    val mediaPath: String? = null,
    val duration: Int = 3,
    val clickToSkip: Boolean = true,
    val orientation: SplashOrientation = SplashOrientation.PORTRAIT,
    val fillScreen: Boolean = true,
    val enableAudio: Boolean = false,
    val videoStartMs: Long = 0,
    val videoEndMs: Long = 5000,
    val videoDurationMs: Long = 0,
    val showCountdown: Boolean = true,
    val backgroundColor: String? = null,
    val gradientEndColor: String? = null,
    val captionText: String = "",
    val skipText: String = "",
    val logoPath: String? = null,
    val logoSizePercent: Int = 35,
    val logoPosition: SplashLogoPosition = SplashLogoPosition.CENTER
)

enum class SplashLogoPosition {
    TOP,
    CENTER,
    BOTTOM
}

enum class SplashType {
    IMAGE,
    VIDEO
}

enum class SplashOrientation {
    PORTRAIT,
    LANDSCAPE
}

data class ActivationDialogConfig(
    val title: String = "",
    val subtitle: String = "",
    val inputLabel: String = "",
    val buttonText: String = "",
    val successMessage: String = "",
    val failureMessage: String = "",
    val expiredMessage: String = "",
    val notStartedMessage: String = "",
    val usedUpMessage: String = "",
    val cancelText: String = "",
    val contentIsHtml: Boolean = false,
    val window: AnnouncementWindow? = null
)

enum class RemoteActivationOfflinePolicy {
    ALLOW_CACHED,
    DENY,
    ALLOW
}

enum class RemoteActivationTrustMode {
    SYSTEM,
    PINNED
}

fun parseRemoteActivationTrustMode(name: String?): RemoteActivationTrustMode =
    RemoteActivationTrustMode.entries.firstOrNull { it.name.equals(name?.trim(), ignoreCase = true) }
        ?: RemoteActivationTrustMode.SYSTEM

data class RemoteActivationConfig(
    val enabled: Boolean = false,
    val verifyUrl: String = "",
    val publicKeyBase64: String = "",
    val offlinePolicy: RemoteActivationOfflinePolicy = RemoteActivationOfflinePolicy.ALLOW_CACHED,
    val deliverUrl: Boolean = false,
    val encryptUrl: Boolean = false,
    val aesKeyBase64: String = "",
    val deviceBound: Boolean = false,
    val timeoutMs: Int = 10000,
    val trustMode: RemoteActivationTrustMode = RemoteActivationTrustMode.SYSTEM,
    val pinnedCertificate: String = "",
    val pinnedCertHost: String = ""
)
