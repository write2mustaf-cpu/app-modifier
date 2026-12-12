package com.webtoapp.core.appmodifier

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.webtoapp.core.i18n.StringsF
import com.webtoapp.data.model.AnnouncementWindow
import com.webtoapp.data.model.ShowFrequency
import com.webtoapp.data.model.ShowSchedule
import com.webtoapp.data.model.SplashLogoPosition
import com.webtoapp.data.model.SplashOrientation
import com.webtoapp.data.model.SplashType
import com.webtoapp.data.model.WindowActionType
import com.webtoapp.data.model.WindowButtonSpec

object CloneConfigBuilder {

    const val WINDOW_ICON_ASSET = "clone_window_icon.png"
    const val BUTTON_ICON_ASSET = "clone_button_icon.png"
    const val INJECTION_MODE_LIFECYCLE = "lifecycle"
    const val SPLASH_LOGO_ASSET = "clone_splash_logo.png"
    const val MODDER_ASSET = "modder_config.json"

    fun modderJson(config: AppModifyConfig): String {
        val spec = config.modder.normalized()
        val design = config.buttonDesign.normalized()
        val root = JsonObject()
        root.addProperty("version", 1)
        root.addProperty("enabled", config.floatingButtonEnabled)
        root.addProperty("allActivities", injectsEverywhere(config))
        root.addProperty("lockPassword", spec.lockPassword)
        val schedule = JsonObject()
        schedule.addProperty("enabled", spec.schedule.enabled)
        schedule.addProperty("startHour", spec.schedule.startHour)
        schedule.addProperty("endHour", spec.schedule.endHour)
        schedule.addProperty("daysMask", spec.schedule.days.mask)
        root.add("schedule", schedule)
        root.addProperty("targetPackage", config.originalApp.packageName)

        val targets = JsonArray()
        injectionTargets(config).forEach { targets.add(it) }
        root.add("activities", targets)

        val behavior = JsonObject()
        behavior.addProperty("mode", spec.behavior.mode.name)
        behavior.addProperty("fixedX", spec.behavior.fixedX)
        behavior.addProperty("fixedY", spec.behavior.fixedY)
        behavior.addProperty("sizeDp", config.floatingButtonSizeDp.coerceIn(36, 96))
        behavior.addProperty("opacity", config.floatingButtonOpacity.coerceIn(20, 100))
        behavior.addProperty("autoHideSeconds", spec.behavior.autoHideSeconds)
        behavior.addProperty("snapToEdge", spec.behavior.snapToEdge)
        behavior.addProperty("rememberPosition", spec.behavior.rememberPosition)
        behavior.addProperty("gestureToggle", spec.behavior.gestureToggle)
        behavior.addProperty("reappearOnResume", spec.behavior.reappearOnResume)
        behavior.addProperty("hideOnKeyboard", spec.behavior.hideOnKeyboard)
        root.add("behavior", behavior)

        val button = JsonObject()
        button.addProperty("shape", design.shape.name)
        button.addProperty("text", design.text)
        button.addProperty("colorStart", design.colorStart)
        button.addProperty("colorEnd", design.colorEnd)
        button.addProperty("borderColor", design.borderColor)
        button.addProperty("borderWidthDp", design.borderWidthDp)
        button.addProperty("elevationDp", design.elevationDp)
        button.addProperty("pressAnimation", design.pressAnimation)
        button.addProperty("idleFade", design.idleFade)
        if (buttonIconPath(config) != null) {
            button.addProperty("iconAsset", BUTTON_ICON_ASSET)
        }
        root.add("button", button)

        val events = JsonObject()
        GestureEvent.entries.forEach { event ->
            val actions = spec.actionsFor(event)
            if (actions.isNotEmpty()) {
                events.add(event.jsonName, actionArray(actions))
            }
        }
        root.add("events", events)

        val menu = JsonArray()
        spec.menu.forEach { item ->
            val entry = JsonObject()
            entry.addProperty("label", item.label)
            entry.add("action", actionJson(item.action))
            menu.add(entry)
        }
        root.add("menu", menu)

        return root.toString()
    }

    private fun actionArray(actions: List<ActionSpec>): JsonArray {
        val array = JsonArray()
        actions.forEach { array.add(actionJson(it)) }
        return array
    }

    private fun actionJson(action: ActionSpec): JsonObject {
        val json = JsonObject()
        json.addProperty("type", action.type.id)
        if (action.value.isNotBlank()) json.addProperty("value", action.value)
        if (action.delayMs > 0) json.addProperty("delayMs", action.delayMs)
        return json
    }

    fun buttonHtmlAssetName(buttonId: String): String {
        val safe = buttonId.filter { it.isLetterOrDigit() }.ifBlank { "payload" }
        return "clone_button_$safe.html"
    }

    fun encryptedHtmlAssetName(buttonId: String): String = buttonHtmlAssetName(buttonId) + ".enc"

    fun buttonHtmlAssets(config: AppModifyConfig): List<Pair<String, String>> =
        allWindows(config).flatMap { window ->
            window.buttons.mapNotNull { button ->
                val path = button.htmlFile
                if (button.action != WindowActionType.SHOW_HTML || path.isNullOrBlank()) {
                    null
                } else {
                    path to buttonHtmlAssetName(button.id)
                }
            }
        }

    fun requiredPermissions(config: AppModifyConfig): List<String> {
        val permissions = mutableListOf<String>()
        val needsNetwork = allWindows(config).any { window ->
            window.buttons.any {
                it.action == WindowActionType.AI_CHAT || it.action == WindowActionType.SHOW_HTML
            }
        }
        if (needsNetwork) permissions.add("android.permission.INTERNET")
        if (needsOverlayWindow(config)) {
            permissions.add("android.permission.SYSTEM_ALERT_WINDOW")
        }
        if (needsScreenCapture(config)) {
            permissions.add("android.permission.FOREGROUND_SERVICE")
            permissions.add("android.permission.FOREGROUND_SERVICE_MEDIA_PROJECTION")
        }
        return permissions
    }

    private fun allWindows(config: AppModifyConfig): List<AnnouncementWindow> = buildList {
        add(config.announcement.window)
        config.announcement.secondWindow?.let { add(it) }
        config.activationDialogConfig.window?.let { add(it) }
    }

    fun buildJson(
        config: AppModifyConfig,
        windowIconAsset: String = "",
        secrets: CloneSecretsPlan? = null
    ): String {
        val root = JsonObject()
        root.addProperty("targetPackage", config.originalApp.packageName)

        val splash = JsonObject()
        val splashConfig = config.splashConfig
        splash.addProperty("enabled", config.splashEnabled && !splashConfig.mediaPath.isNullOrBlank())
        splash.addProperty("type", if (splashConfig.type == SplashType.VIDEO) "VIDEO" else "IMAGE")
        splash.addProperty("duration", splashConfig.duration)
        splash.addProperty("clickToSkip", splashConfig.clickToSkip)
        splash.addProperty(
            "orientation",
            if (splashConfig.orientation == SplashOrientation.LANDSCAPE) "LANDSCAPE" else "PORTRAIT"
        )
        splash.addProperty("fillScreen", splashConfig.fillScreen)
        splash.addProperty("enableAudio", splashConfig.enableAudio)
        splash.addProperty("showCountdown", splashConfig.showCountdown)
        splash.addProperty("videoStartMs", splashConfig.videoStartMs)
        splash.addProperty("videoEndMs", splashConfig.videoEndMs)
        splashConfig.backgroundColor?.let { splash.addProperty("backgroundColor", it) }
        splashConfig.gradientEndColor?.let { splash.addProperty("gradientEndColor", it) }
        splash.addProperty("captionText", splashConfig.captionText)
        splash.addProperty("skipText", splashConfig.skipText)
        if (splashLogoPath(config) != null) {
            splash.addProperty("logoAsset", SPLASH_LOGO_ASSET)
            splash.addProperty("logoSizePercent", splashConfig.logoSizePercent.coerceIn(10, 90))
            splash.addProperty(
                "logoPosition",
                when (splashConfig.logoPosition) {
                    SplashLogoPosition.TOP -> "TOP"
                    SplashLogoPosition.BOTTOM -> "BOTTOM"
                    SplashLogoPosition.CENTER -> "CENTER"
                }
            )
        }
        root.add("splash", splash)

        root.add("activation", activationJson(config, secrets))
        root.add("announcement", announcementJson(config, windowIconAsset, secrets))
        root.add("schedule", scheduleJson(config.announcement.schedule))
        val floating = JsonObject()
        floating.addProperty("enabled", config.floatingButtonEnabled && config.announcementEnabled)
        floating.addProperty("overlayEnabled", config.floatingButtonEnabled && config.announcementEnabled)
        floating.addProperty("sizeDp", config.floatingButtonSizeDp.coerceIn(36, 96))
        floating.addProperty("opacity", config.floatingButtonOpacity.coerceIn(20, 100))
        root.add("floating", floating)

        val injection = JsonObject()
        injection.addProperty("mode", INJECTION_MODE_LIFECYCLE)
        injection.addProperty("allActivities", injectsEverywhere(config))
        val targets = JsonArray()
        injectionTargets(config).forEach { targets.add(it) }
        injection.add("activities", targets)
        root.add("injection", injection)

        val button = JsonObject()
        val design = config.buttonDesign.normalized()
        button.addProperty("shape", design.shape.name)
        button.addProperty("text", design.text)
        button.addProperty("colorStart", design.colorStart)
        button.addProperty("colorEnd", design.colorEnd)
        button.addProperty("borderColor", design.borderColor)
        button.addProperty("borderWidthDp", design.borderWidthDp)
        button.addProperty("elevationDp", design.elevationDp)
        button.addProperty("pressAnimation", design.pressAnimation)
        button.addProperty("idleFade", design.idleFade)
        if (buttonIconPath(config) != null) {
            button.addProperty("iconAsset", BUTTON_ICON_ASSET)
        }
        root.add("button", button)

        if (secrets != null) {
            val secret = JsonObject()
            secret.addProperty("salt", secrets.salt)
            secret.addProperty("iterations", secrets.iterations)
            val wrapped = JsonArray()
            secrets.wrappedKeys.forEach { wrapped.add(it) }
            secret.add("wrappedKeys", wrapped)
            root.add("secret", secret)
        }

        return root.toString()
    }

    private fun activationJson(config: AppModifyConfig, secrets: CloneSecretsPlan?): JsonObject {
        val activation = JsonObject()
        activation.addProperty("enabled", config.activationEnabled)
        activation.addProperty("requireEveryTime", config.activationRequireEveryTime)
        activation.addProperty("trialDays", config.activationTrialDays)
        activation.addProperty("validDays", config.activationValidDays)
        activation.addProperty("remainingFormat", StringsF.activationRemainingFormat)

        val codes = JsonArray()
        config.activationCodes.forEach { code ->
            val item = JsonObject()
            item.addProperty("code", code.code)
            item.addProperty("startsAt", code.startsAt)
            item.addProperty("expiresAt", code.expiresAt ?: 0L)
            item.addProperty("usageLimit", code.usageLimit ?: 0)
            item.addProperty("timeLimitMs", code.timeLimitMs ?: 0L)
            item.addProperty("showRemainingDays", code.showRemainingDays)
            codes.add(item)
        }
        activation.add("codes", codes)

        val dialogConfig = config.activationDialogConfig
        val dialog = JsonObject()
        dialog.addProperty("title", dialogConfig.title)
        dialog.addProperty("subtitle", dialogConfig.subtitle)
        dialog.addProperty("inputLabel", dialogConfig.inputLabel)
        dialog.addProperty("buttonText", dialogConfig.buttonText)
        dialog.addProperty("successMessage", dialogConfig.successMessage)
        dialog.addProperty("failureMessage", dialogConfig.failureMessage)
        dialog.addProperty("expiredMessage", dialogConfig.expiredMessage)
        dialog.addProperty("notStartedMessage", dialogConfig.notStartedMessage)
        dialog.addProperty("usedUpMessage", dialogConfig.usedUpMessage)
        dialog.addProperty("cancelText", dialogConfig.cancelText)
        dialog.addProperty("contentIsHtml", dialogConfig.contentIsHtml)
        activation.add("dialog", dialog)

        val remoteConfig = config.activationRemoteConfig
        val remote = JsonObject()
        remote.addProperty("enabled", remoteConfig.enabled)
        remote.addProperty("verifyUrl", remoteConfig.verifyUrl)
        remote.addProperty("offlinePolicy", remoteConfig.offlinePolicy.name)
        remote.addProperty("timeoutMs", remoteConfig.timeoutMs)
        remote.addProperty("publicKeyBase64", remoteConfig.publicKeyBase64)
        remote.addProperty("deliverUrl", remoteConfig.deliverUrl)
        remote.addProperty("encryptUrl", remoteConfig.encryptUrl)
        remote.addProperty("aesKeyBase64", remoteConfig.aesKeyBase64)
        remote.addProperty("deviceBound", remoteConfig.deviceBound)
        remote.addProperty("trustMode", remoteConfig.trustMode.name)
        remote.addProperty("pinnedCertificate", remoteConfig.pinnedCertificate)
        remote.addProperty("pinnedCertHost", remoteConfig.pinnedCertHost)
        activation.add("remote", remote)

        val window = dialogConfig.window ?: defaultActivationWindow(config)
        activation.add("window", windowJson(window, iconAsset = "", secrets = secrets))
        return activation
    }

    private fun defaultActivationWindow(config: AppModifyConfig): AnnouncementWindow {
        val dialogConfig = config.activationDialogConfig
        val buttons = mutableListOf(
            WindowButtonSpec(
                id = "submit",
                text = dialogConfig.buttonText.ifBlank { "Activate" },
                style = com.webtoapp.data.model.WindowButtonStyle.PRIMARY,
                action = com.webtoapp.data.model.WindowActionType.SUBMIT,
                value = ""
            )
        )
        return AnnouncementWindow(
            title = dialogConfig.title.ifBlank { "Activation Required" },
            cornerRadius = 24,
            widthPercent = 88,
            closable = dialogConfig.cancelText.isNotBlank(),
            inputHint = dialogConfig.inputLabel.ifBlank { "Activation Code" },
            inputSecret = true,
            buttons = buttons
        )
    }

    private fun announcementJson(
        config: AppModifyConfig,
        windowIconAsset: String,
        secrets: CloneSecretsPlan?
    ): JsonObject {
        val announcement = JsonObject()
        announcement.addProperty("enabled", config.announcementEnabled)

        val window = windowFromAnnouncement(config)
        announcement.add("window", windowJson(window, iconAsset = windowIconAsset, secrets = secrets))
        config.announcement.secondWindow?.let { second ->
            announcement.add("secondWindow", windowJson(second, iconAsset = "", secrets = secrets))
        }
        return announcement
    }

    fun windowFromAnnouncement(config: AppModifyConfig): AnnouncementWindow {
        val announcement = config.announcement
        val base = announcement.window
        val hasLinkButton = base.buttons.any {
            it.action == com.webtoapp.data.model.WindowActionType.OPEN_URL
        }
        val buttons = if (base.buttons.isEmpty()) {
            val list = mutableListOf(
                WindowButtonSpec(
                    id = "close",
                    text = "OK",
                    style = com.webtoapp.data.model.WindowButtonStyle.PRIMARY,
                    action = com.webtoapp.data.model.WindowActionType.CLOSE
                )
            )
            if (!announcement.linkUrl.isNullOrBlank()) {
                list.add(
                    WindowButtonSpec(
                        id = "link",
                        text = announcement.linkText.orEmpty().ifBlank { "Open" },
                        style = com.webtoapp.data.model.WindowButtonStyle.TONAL,
                        action = com.webtoapp.data.model.WindowActionType.OPEN_URL,
                        value = announcement.linkUrl.orEmpty()
                    )
                )
            }
            list
        } else if (!hasLinkButton && !announcement.linkUrl.isNullOrBlank()) {
            base.buttons + WindowButtonSpec(
                id = "link",
                text = announcement.linkText.orEmpty().ifBlank { "Open" },
                style = com.webtoapp.data.model.WindowButtonStyle.TONAL,
                action = com.webtoapp.data.model.WindowActionType.OPEN_URL,
                value = announcement.linkUrl.orEmpty()
            )
        } else {
            base.buttons
        }

        return base.copy(
            title = base.title.ifBlank { announcement.title },
            content = base.content.ifBlank { announcement.content },
            contentIsHtml = base.contentIsHtml || announcement.contentIsHtml,
            showIcon = base.showIcon && announcement.showIcon,
            iconPath = base.iconPath ?: announcement.customIconPath,
            closable = base.closable && announcement.allowNeverShow && !announcement.requireConfirmation,
            buttons = buttons
        )
    }

    fun windowJson(
        window: AnnouncementWindow,
        iconAsset: String,
        secrets: CloneSecretsPlan? = null
    ): JsonObject {
        val json = JsonObject()
        json.addProperty("theme", window.theme.name)
        json.addProperty("background", window.background.orEmpty())
        json.addProperty("textColor", window.textColor.orEmpty())
        json.addProperty("accent", window.accent.orEmpty())
        json.addProperty("cornerRadius", window.cornerRadius)
        json.addProperty("widthPercent", window.widthPercent)
        json.addProperty("heightPercent", window.heightPercent)
        json.addProperty("draggable", window.draggable)
        json.addProperty("animation", window.animation.name)
        json.addProperty("autoCloseSeconds", window.autoCloseSeconds)
        json.addProperty("countdownVisible", window.countdownVisible)
        json.addProperty("closable", window.closable)
        json.addProperty("showIcon", window.showIcon)
        json.addProperty("iconAsset", iconAsset)
        json.addProperty("iconSize", window.iconSizeDp.coerceIn(24, 160))
        json.addProperty("iconPosition", window.iconPosition.name)
        json.addProperty("title", window.title)
        json.addProperty("content", window.content)
        json.addProperty("contentIsHtml", window.contentIsHtml)
        json.addProperty("inputHint", window.inputHint)
        json.addProperty("inputSecret", window.inputSecret)

        val buttons = JsonArray()
        window.buttons.forEachIndexed { index, button ->
            val item = JsonObject()
            item.addProperty("id", button.id.ifBlank { "btn$index" })
            item.addProperty("text", button.text)
            item.addProperty("style", button.style.name)
            item.addProperty("action", button.action.name)
            item.addProperty("value", button.value)
            if (button.action == WindowActionType.SHOW_HTML && !button.htmlFile.isNullOrBlank()) {
                item.addProperty(
                    "htmlAsset",
                    if (secrets != null) {
                        encryptedHtmlAssetName(button.id)
                    } else {
                        buttonHtmlAssetName(button.id)
                    }
                )
            }
            if (button.action == WindowActionType.AI_CHAT) {
                button.aiEndpoint?.takeIf { it.isNotBlank() }?.let { item.addProperty("aiEndpoint", it) }
                button.aiKey?.takeIf { it.isNotBlank() }?.let { key ->
                    if (secrets != null) {
                        item.addProperty("aiKeyEnc", secrets.encryptText(key))
                    } else {
                        item.addProperty("aiKey", key)
                    }
                }
                button.aiModel?.takeIf { it.isNotBlank() }?.let { item.addProperty("aiModel", it) }
                button.aiPrompt?.takeIf { it.isNotBlank() }?.let { item.addProperty("aiPrompt", it) }
            }
            buttons.add(item)
        }
        json.add("buttons", buttons)
        return json
    }

    private fun scheduleJson(schedule: ShowSchedule): JsonObject {
        val json = JsonObject()
        json.addProperty("mode", schedule.mode.name)
        json.addProperty("delaySeconds", schedule.delaySeconds)
        json.addProperty("maxShows", schedule.maxShows)
        json.addProperty("intervalMinutes", schedule.intervalMinutes)
        json.addProperty("startDay", schedule.startDay)
        json.addProperty("endDay", schedule.endDay)
        json.addProperty("weekdaysMask", schedule.weekdaysMask)
        json.addProperty("timeStartMinute", schedule.timeStartMinute)
        json.addProperty("timeEndMinute", schedule.timeEndMinute)
        json.addProperty("paused", schedule.paused)
        json.addProperty("showOnLaunch", schedule.showOnLaunch)
        json.addProperty("showOnNoNetwork", schedule.showOnNoNetwork)
        json.addProperty("networkDelaySeconds", schedule.networkDelaySeconds)
        json.addProperty("networkReappearMinutes", schedule.networkReappearMinutes)
        json.addProperty("bypassIntervalOnLaunch", schedule.bypassIntervalOnLaunch)
        json.addProperty("oncePerDay", schedule.oncePerDay)
        json.addProperty("minLaunches", schedule.minLaunches)
        return json
    }

    fun needsSplashMedia(config: AppModifyConfig): Boolean {
        return config.splashEnabled && !config.splashConfig.mediaPath.isNullOrBlank()
    }

    fun getSplashMediaPath(config: AppModifyConfig): String? {
        return config.splashConfig.mediaPath
    }

    fun getSplashType(config: AppModifyConfig): String {
        return if (config.splashConfig.type == SplashType.VIDEO) "VIDEO" else "IMAGE"
    }

    fun splashLogoPath(config: AppModifyConfig): String? {
        if (!config.splashEnabled) return null
        val path = config.splashConfig.logoPath
        return if (path.isNullOrBlank() || !java.io.File(path).exists()) null else path
    }

    fun getWindowIconPath(config: AppModifyConfig): String? {
        val window = windowFromAnnouncement(config)
        if (!window.showIcon) return null
        return window.iconPath
    }

    fun injectionTargets(config: AppModifyConfig): List<String> =
        config.targetActivities.map { it.trim() }.filter { it.isNotEmpty() }.distinct()

    fun injectsEverywhere(config: AppModifyConfig): Boolean =
        config.injectAllActivities || (config.floatingButtonEnabled && injectionTargets(config).isEmpty())

    fun usesRouterScope(config: AppModifyConfig): Boolean =
        injectionTargets(config).isNotEmpty() || config.injectAllActivities

    fun needsActivityRouter(config: AppModifyConfig): Boolean =
        usesRouterScope(config) || config.floatingButtonEnabled

    fun needsScreenCapture(config: AppModifyConfig): Boolean =
        config.floatingButtonEnabled && config.modder.normalized().needsScreenCapture

    fun needsOverlayWindow(config: AppModifyConfig): Boolean =
        config.floatingButtonEnabled && config.announcementEnabled && !usesRouterScope(config)

    fun buttonIconPath(config: AppModifyConfig): String? {
        val path = config.buttonDesign.iconPath
        return if (path.isNullOrBlank() || !java.io.File(path).exists()) null else path
    }

    fun hasAnyModification(config: AppModifyConfig): Boolean {
        val hasSplash = config.splashEnabled && !config.splashConfig.mediaPath.isNullOrBlank()
        val hasActivation = config.activationEnabled &&
            (config.activationCodes.isNotEmpty() || config.activationRemoteConfig.enabled)
        val hasAnnouncement = config.announcementEnabled && config.announcement.title.isNotBlank()
        val hasInjection = needsActivityRouter(config) &&
            config.floatingButtonEnabled && config.announcementEnabled
        return hasSplash || hasActivation || hasAnnouncement || hasInjection
    }

    fun frequencyLabel(frequency: ShowFrequency): String = frequency.name
}
