package com.webtoapp.core.appmodifier

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.webtoapp.core.activation.ActivationCode
import com.webtoapp.core.activation.ActivationCodeType
import com.webtoapp.data.model.ActivationDialogConfig
import com.webtoapp.data.model.Announcement
import com.webtoapp.data.model.AnnouncementTemplateType
import com.webtoapp.data.model.AnnouncementWindow
import com.webtoapp.data.model.RemoteActivationConfig
import com.webtoapp.data.model.RemoteActivationOfflinePolicy
import com.webtoapp.data.model.RemoteActivationTrustMode
import com.webtoapp.data.model.ShowFrequency
import com.webtoapp.data.model.ShowSchedule
import com.webtoapp.data.model.SplashConfig
import com.webtoapp.data.model.SplashLogoPosition
import com.webtoapp.data.model.SplashOrientation
import com.webtoapp.data.model.SplashType
import com.webtoapp.data.model.WindowActionType
import com.webtoapp.data.model.WindowAnimationStyle
import com.webtoapp.data.model.WindowButtonSpec
import com.webtoapp.data.model.WindowButtonStyle
import com.webtoapp.data.model.WindowTheme

data class ModifierPreset(
    val splashEnabled: Boolean,
    val splash: SplashConfig,
    val activationEnabled: Boolean,
    val activationRequireEveryTime: Boolean,
    val activationTrialDays: Int,
    val activationValidDays: Int,
    val activationCodes: List<ActivationCode>,
    val activationDialog: ActivationDialogConfig,
    val activationRemote: RemoteActivationConfig,
    val announcementEnabled: Boolean,
    val announcement: Announcement,
    val floatingButtonEnabled: Boolean = false,
    val floatingButtonSizeDp: Int = 52,
    val floatingButtonOpacity: Int = 90,
    val targetActivities: List<String> = emptyList(),
    val injectAllActivities: Boolean = false,
    val buttonDesign: ButtonDesign = ButtonDesign(),
    val modder: ModderSpec = ModderSpec()
) {

    fun applyTo(config: AppModifyConfig): AppModifyConfig {
        val keepMedia = config.splashConfig.type == splash.type
        return config.copy(
            splashEnabled = splashEnabled,
            splashConfig = splash.copy(
                mediaPath = if (keepMedia) config.splashConfig.mediaPath else null,
                logoPath = config.splashConfig.logoPath
            ),
            activationEnabled = activationEnabled,
            activationRequireEveryTime = activationRequireEveryTime,
            activationTrialDays = activationTrialDays,
            activationValidDays = activationValidDays,
            activationCodes = activationCodes,
            activationDialogConfig = activationDialog,
            activationRemoteConfig = activationRemote,
            announcementEnabled = announcementEnabled,
            announcement = announcement.copy(
                customIconPath = config.announcement.customIconPath,
                window = announcement.window.copy(iconPath = config.announcement.window.iconPath),
                secondWindow = announcement.secondWindow?.copy(
                    iconPath = config.announcement.secondWindow?.iconPath
                )
            ),
            floatingButtonEnabled = floatingButtonEnabled,
            floatingButtonSizeDp = floatingButtonSizeDp,
            floatingButtonOpacity = floatingButtonOpacity,
            targetActivities = targetActivities,
            injectAllActivities = injectAllActivities,
            buttonDesign = buttonDesign,
            modder = modder
        )
    }
}

data class ModifierDraft(
    val preset: ModifierPreset,
    val sourcePackage: String,
    val newAppName: String,
    val newPackageName: String?,
    val newIconPath: String?,
    val splashMediaPath: String?,
    val splashLogoPath: String?,
    val announcementIconPath: String?,
    val windowIconPath: String?,
    val secondWindowIconPath: String?
)

object ModifierPresetCodec {

    private const val VERSION = 1

    fun capture(config: AppModifyConfig): ModifierPreset = ModifierPreset(
        splashEnabled = config.splashEnabled,
        splash = config.splashConfig.copy(mediaPath = null, logoPath = null),
        activationEnabled = config.activationEnabled,
        activationRequireEveryTime = config.activationRequireEveryTime,
        activationTrialDays = config.activationTrialDays,
        activationValidDays = config.activationValidDays,
        activationCodes = config.activationCodes,
        activationDialog = config.activationDialogConfig.copy(
            window = config.activationDialogConfig.window?.copy(iconPath = null)
        ),
        activationRemote = config.activationRemoteConfig,
        announcementEnabled = config.announcementEnabled,
        announcement = config.announcement.copy(
            customIconPath = null,
            window = config.announcement.window.copy(iconPath = null),
            secondWindow = config.announcement.secondWindow?.copy(iconPath = null)
        ),
        floatingButtonEnabled = config.floatingButtonEnabled,
        floatingButtonSizeDp = config.floatingButtonSizeDp,
        floatingButtonOpacity = config.floatingButtonOpacity,
        targetActivities = config.targetActivities,
        injectAllActivities = config.injectAllActivities,
        buttonDesign = config.buttonDesign,
        modder = config.modder
    )

    fun encode(config: AppModifyConfig, includeDeviceFiles: Boolean = false): String {
        val preset = capture(config)
        val root = JsonObject()
        root.addProperty("format", "webtoapp.appmodifier.preset")
        root.addProperty("version", VERSION)

        val splash = JsonObject()
        splash.addProperty("enabled", preset.splashEnabled)
        splash.addProperty("type", preset.splash.type.name)
        splash.addProperty("duration", preset.splash.duration)
        splash.addProperty("clickToSkip", preset.splash.clickToSkip)
        splash.addProperty("orientation", preset.splash.orientation.name)
        splash.addProperty("fillScreen", preset.splash.fillScreen)
        splash.addProperty("enableAudio", preset.splash.enableAudio)
        splash.addProperty("videoStartMs", preset.splash.videoStartMs)
        splash.addProperty("videoEndMs", preset.splash.videoEndMs)
        splash.addProperty("showCountdown", preset.splash.showCountdown)
        splash.addProperty("backgroundColor", preset.splash.backgroundColor)
        splash.addProperty("gradientEndColor", preset.splash.gradientEndColor)
        splash.addProperty("captionText", preset.splash.captionText)
        splash.addProperty("skipText", preset.splash.skipText)
        splash.addProperty("logoSizePercent", preset.splash.logoSizePercent)
        splash.addProperty("logoPosition", preset.splash.logoPosition.name)
        root.add("splash", splash)

        val activation = JsonObject()
        activation.addProperty("enabled", preset.activationEnabled)
        activation.addProperty("requireEveryTime", preset.activationRequireEveryTime)
        activation.addProperty("trialDays", preset.activationTrialDays)
        activation.addProperty("validDays", preset.activationValidDays)

        val codes = JsonArray()
        preset.activationCodes.forEach { code ->
            val item = JsonObject()
            item.addProperty("code", code.code)
            item.addProperty("type", code.type.name)
            item.addProperty("startsAt", code.startsAt)
            item.addProperty("expiresAt", code.expiresAt)
            item.addProperty("timeLimitMs", code.timeLimitMs)
            item.addProperty("usageLimit", code.usageLimit)
            item.addProperty("showRemainingDays", code.showRemainingDays)
            item.addProperty("note", code.note)
            item.addProperty("createdAt", code.createdAt)
            codes.add(item)
        }
        activation.add("codes", codes)
        activation.add("dialog", encodeDialog(preset.activationDialog))
        activation.add("remote", encodeRemote(preset.activationRemote))
        root.add("activation", activation)

        val announcement = JsonObject()
        announcement.addProperty("enabled", preset.announcementEnabled)
        announcement.add("content", encodeAnnouncement(preset.announcement))
        root.add("announcement", announcement)

        val floating = JsonObject()
        floating.addProperty("enabled", preset.floatingButtonEnabled)
        floating.addProperty("sizeDp", preset.floatingButtonSizeDp)
        floating.addProperty("opacity", preset.floatingButtonOpacity)
        root.add("floating", floating)

        val injection = JsonObject()
        injection.addProperty("injectAllActivities", preset.injectAllActivities)
        injection.add("modder", modderJson(preset.modder))
        val activities = JsonArray()
        preset.targetActivities.forEach { activities.add(it) }
        injection.add("activities", activities)
        root.add("injection", injection)

        val button = JsonObject()
        val design = preset.buttonDesign.normalized()
        button.addProperty("shape", design.shape.name)
        button.addProperty("text", design.text)
        button.addProperty("colorStart", design.colorStart)
        button.addProperty("colorEnd", design.colorEnd)
        button.addProperty("borderColor", design.borderColor)
        button.addProperty("borderWidthDp", design.borderWidthDp)
        button.addProperty("elevationDp", design.elevationDp)
        button.addProperty("pressAnimation", design.pressAnimation)
        button.addProperty("idleFade", design.idleFade)
        root.add("button", button)

        if (includeDeviceFiles) {
            val app = JsonObject()
            app.addProperty("package", config.originalApp.packageName)
            app.addProperty("name", config.newAppName)
            app.addProperty("newPackage", config.newPackageName)
            app.addProperty("icon", config.newIconPath)
            root.add("app", app)

            val files = JsonObject()
            files.addProperty("splashMedia", config.splashConfig.mediaPath)
            files.addProperty("splashLogo", config.splashConfig.logoPath)
            files.addProperty("announcementIcon", config.announcement.customIconPath)
            files.addProperty("windowIcon", config.announcement.window.iconPath)
            files.addProperty("secondWindowIcon", config.announcement.secondWindow?.iconPath)
            root.add("files", files)
        }

        return root.toString()
    }

    fun encodeDraft(config: AppModifyConfig): String = encode(config, includeDeviceFiles = true)

    fun decodeDraft(json: String): ModifierDraft? {
        val preset = decode(json) ?: return null
        val root = try {
            JsonParser.parseString(json).asJsonObject
        } catch (error: Exception) {
            return null
        }
        val app = root.getAsJsonObject("app") ?: return null
        val files = root.getAsJsonObject("files")
        return ModifierDraft(
            preset = preset,
            sourcePackage = app.stringOrNull("package").orEmpty(),
            newAppName = app.stringOrNull("name").orEmpty(),
            newPackageName = app.stringOrNull("newPackage"),
            newIconPath = app.stringOrNull("icon"),
            splashMediaPath = files?.stringOrNull("splashMedia"),
            splashLogoPath = files?.stringOrNull("splashLogo"),
            announcementIconPath = files?.stringOrNull("announcementIcon"),
            windowIconPath = files?.stringOrNull("windowIcon"),
            secondWindowIconPath = files?.stringOrNull("secondWindowIcon")
        )
    }

    fun decode(json: String): ModifierPreset? {
        val root = try {
            JsonParser.parseString(json).asJsonObject
        } catch (error: Exception) {
            return null
        }
        if (root.get("format")?.asString != "webtoapp.appmodifier.preset") return null

        val splashJson = root.getAsJsonObject("splash") ?: JsonObject()
        val activationJson = root.getAsJsonObject("activation") ?: JsonObject()
        val announcementJson = root.getAsJsonObject("announcement") ?: JsonObject()
        val floatingJson = root.getAsJsonObject("floating") ?: JsonObject()
        val injectionJson = root.getAsJsonObject("injection") ?: JsonObject()
        val buttonJson = root.getAsJsonObject("button") ?: JsonObject()

        val codes = mutableListOf<ActivationCode>()
        activationJson.getAsJsonArray("codes")?.forEach { element ->
            val item = element.asJsonObject
            val value = item.get("code")?.asString.orEmpty()
            if (value.isBlank()) return@forEach
            codes += ActivationCode(
                code = value,
                type = enumOr(item, "type", ActivationCodeType.PERMANENT),
                startsAt = item.get("startsAt")?.asLong ?: 0L,
                expiresAt = item.get("expiresAt")?.takeIf { !it.isJsonNull }?.asLong,
                timeLimitMs = item.get("timeLimitMs")?.takeIf { !it.isJsonNull }?.asLong,
                usageLimit = item.get("usageLimit")?.takeIf { !it.isJsonNull }?.asInt,
                showRemainingDays = item.get("showRemainingDays")?.asBoolean ?: false,
                note = item.stringOrNull("note"),
                createdAt = item.get("createdAt")?.asLong ?: System.currentTimeMillis()
            )
        }

        return ModifierPreset(
            splashEnabled = splashJson.get("enabled")?.asBoolean ?: false,
            splash = SplashConfig(
                type = enumOr(splashJson, "type", SplashType.IMAGE),
                duration = splashJson.get("duration")?.asInt ?: 3,
                clickToSkip = splashJson.get("clickToSkip")?.asBoolean ?: true,
                orientation = enumOr(splashJson, "orientation", SplashOrientation.PORTRAIT),
                fillScreen = splashJson.get("fillScreen")?.asBoolean ?: true,
                enableAudio = splashJson.get("enableAudio")?.asBoolean ?: false,
                videoStartMs = splashJson.get("videoStartMs")?.asLong ?: 0L,
                videoEndMs = splashJson.get("videoEndMs")?.asLong ?: 5000L,
                showCountdown = splashJson.get("showCountdown")?.asBoolean ?: true,
                backgroundColor = splashJson.stringOrNull("backgroundColor"),
                gradientEndColor = splashJson.stringOrNull("gradientEndColor"),
                captionText = splashJson.get("captionText")?.asString.orEmpty(),
                skipText = splashJson.get("skipText")?.asString.orEmpty(),
                logoSizePercent = splashJson.get("logoSizePercent")?.asInt ?: 35,
                logoPosition = enumOr(splashJson, "logoPosition", SplashLogoPosition.CENTER)
            ),
            activationEnabled = activationJson.get("enabled")?.asBoolean ?: false,
            activationRequireEveryTime = activationJson.get("requireEveryTime")?.asBoolean ?: false,
            activationTrialDays = activationJson.get("trialDays")?.asInt ?: 0,
            activationValidDays = activationJson.get("validDays")?.asInt ?: 0,
            activationCodes = codes,
            activationDialog = decodeDialog(activationJson.getAsJsonObject("dialog")),
            activationRemote = decodeRemote(activationJson.getAsJsonObject("remote")),
            announcementEnabled = announcementJson.get("enabled")?.asBoolean ?: false,
            announcement = decodeAnnouncement(announcementJson.getAsJsonObject("content")),
            floatingButtonEnabled = floatingJson.get("enabled")?.asBoolean ?: false,
            floatingButtonSizeDp = floatingJson.get("sizeDp")?.asInt ?: 52,
            floatingButtonOpacity = floatingJson.get("opacity")?.asInt ?: 90,
            targetActivities = injectionJson.getAsJsonArray("activities")
                ?.mapNotNull { element -> element.takeIf { it.isJsonPrimitive }?.asString }
                ?.filter { it.isNotBlank() }
                ?: emptyList(),
            injectAllActivities = injectionJson.get("injectAllActivities")?.asBoolean ?: false,
            buttonDesign = decodeButton(buttonJson),
            modder = decodeModder(injectionJson.getAsJsonObject("modder"))
        )
    }

    private fun decodeButton(json: JsonObject): ButtonDesign {
        val defaults = ButtonDesign()
        if (json.size() == 0) return defaults
        val shape = runCatching {
            ButtonShape.valueOf(json.get("shape")?.asString ?: defaults.shape.name)
        }.getOrDefault(defaults.shape)
        return ButtonDesign(
            shape = shape,
            text = json.get("text")?.asString ?: defaults.text,
            iconPath = json.get("iconPath")?.asString,
            colorStart = json.get("colorStart")?.asString ?: defaults.colorStart,
            colorEnd = json.get("colorEnd")?.asString ?: defaults.colorEnd,
            borderColor = json.get("borderColor")?.asString ?: defaults.borderColor,
            borderWidthDp = json.get("borderWidthDp")?.asInt ?: defaults.borderWidthDp,
            elevationDp = json.get("elevationDp")?.asInt ?: defaults.elevationDp,
            pressAnimation = json.get("pressAnimation")?.asBoolean ?: defaults.pressAnimation,
            idleFade = json.get("idleFade")?.asBoolean ?: defaults.idleFade
        ).normalized()
    }

    private fun modderJson(spec: ModderSpec): JsonObject {
        val normalized = spec.normalized()
        val json = JsonObject()
        json.addProperty("lockPassword", normalized.lockPassword)
        val schedule = JsonObject()
        schedule.addProperty("enabled", normalized.schedule.enabled)
        schedule.addProperty("startHour", normalized.schedule.startHour)
        schedule.addProperty("endHour", normalized.schedule.endHour)
        schedule.addProperty("daysMask", normalized.schedule.days.mask)
        json.add("schedule", schedule)
        val behavior = JsonObject()
        behavior.addProperty("mode", normalized.behavior.mode.name)
        behavior.addProperty("fixedX", normalized.behavior.fixedX)
        behavior.addProperty("fixedY", normalized.behavior.fixedY)
        behavior.addProperty("autoHideSeconds", normalized.behavior.autoHideSeconds)
        behavior.addProperty("snapToEdge", normalized.behavior.snapToEdge)
        behavior.addProperty("rememberPosition", normalized.behavior.rememberPosition)
        behavior.addProperty("gestureToggle", normalized.behavior.gestureToggle)
        behavior.addProperty("reappearOnResume", normalized.behavior.reappearOnResume)
        behavior.addProperty("hideOnKeyboard", normalized.behavior.hideOnKeyboard)
        json.add("behavior", behavior)

        val events = JsonObject()
        GestureEvent.entries.forEach { event ->
            val actions = normalized.actionsFor(event)
            if (actions.isEmpty()) return@forEach
            val array = JsonArray()
            actions.forEach { action -> array.add(actionJson(action)) }
            events.add(event.jsonName, array)
        }
        json.add("events", events)

        val menu = JsonArray()
        normalized.menu.forEach { item ->
            val entry = JsonObject()
            entry.addProperty("label", item.label)
            entry.add("action", actionJson(item.action))
            menu.add(entry)
        }
        json.add("menu", menu)
        return json
    }

    private fun actionJson(action: ActionSpec): JsonObject {
        val json = JsonObject()
        json.addProperty("type", action.type.id)
        if (action.value.isNotBlank()) json.addProperty("value", action.value)
        if (action.delayMs > 0) json.addProperty("delayMs", action.delayMs)
        return json
    }

    private fun decodeModder(json: JsonObject?): ModderSpec {
        if (json == null) return ModderSpec()
        val behaviorJson = json.getAsJsonObject("behavior")
        val defaults = ButtonBehavior()
        val behavior = ButtonBehavior(
            mode = runCatching {
                ButtonMode.valueOf(behaviorJson?.get("mode")?.asString ?: defaults.mode.name)
            }.getOrDefault(defaults.mode),
            fixedX = behaviorJson?.get("fixedX")?.asFloat ?: defaults.fixedX,
            fixedY = behaviorJson?.get("fixedY")?.asFloat ?: defaults.fixedY,
            autoHideSeconds = behaviorJson?.get("autoHideSeconds")?.asInt ?: defaults.autoHideSeconds,
            snapToEdge = behaviorJson?.get("snapToEdge")?.asBoolean ?: defaults.snapToEdge,
            rememberPosition = behaviorJson?.get("rememberPosition")?.asBoolean ?: defaults.rememberPosition,
            gestureToggle = behaviorJson?.get("gestureToggle")?.asBoolean ?: defaults.gestureToggle,
            reappearOnResume = behaviorJson?.get("reappearOnResume")?.asBoolean ?: defaults.reappearOnResume,
            hideOnKeyboard = behaviorJson?.get("hideOnKeyboard")?.asBoolean ?: defaults.hideOnKeyboard
        )

        val decodedEvents = mutableMapOf<GestureEvent, List<ActionSpec>>()
        GestureEvent.entries.forEach { event ->
            val array = json.getAsJsonObject("events")?.getAsJsonArray(event.jsonName) ?: return@forEach
            val actions = array.mapNotNull { it.asJsonObject?.let(::decodeAction) }.filter { it.isConfigured }
            if (actions.isNotEmpty()) decodedEvents[event] = actions
        }

        val menu = json.getAsJsonArray("menu")?.mapNotNull { element ->
            val entry = element.asJsonObject ?: return@mapNotNull null
            val action = entry.getAsJsonObject("action")?.let(::decodeAction) ?: return@mapNotNull null
            val label = entry.get("label")?.asString ?: ""
            if (label.isBlank() || !action.isConfigured) null else MenuItemSpec(label, action)
        } ?: emptyList()

        val lockPassword = json.get("lockPassword")?.asString ?: ""
        val scheduleJson = json.getAsJsonObject("schedule")
        val mask = scheduleJson?.get("daysMask")?.asInt ?: 0
        val schedule = ButtonSchedule(
            enabled = scheduleJson?.get("enabled")?.asBoolean ?: false,
            startHour = scheduleJson?.get("startHour")?.asInt ?: 8,
            endHour = scheduleJson?.get("endHour")?.asInt ?: 22,
            days = ButtonDayGroup.entries.firstOrNull { it.mask == mask } ?: ButtonDayGroup.ALL
        )
        return ModderSpec(
            behavior = behavior,
            events = decodedEvents,
            menu = menu,
            lockPassword = lockPassword,
            schedule = schedule
        ).normalized()
    }

    private fun decodeAction(json: JsonObject): ActionSpec? {
        val type = runCatching { ActionType.entries.first { it.id == json.get("type")?.asString } }
            .getOrNull() ?: return null
        return ActionSpec(
            type = type,
            value = json.get("value")?.asString ?: "",
            delayMs = json.get("delayMs")?.asInt ?: 0
        )
    }

    private fun encodeDialog(config: ActivationDialogConfig): JsonObject {
        val dialog = JsonObject()
        dialog.addProperty("title", config.title)
        dialog.addProperty("subtitle", config.subtitle)
        dialog.addProperty("inputLabel", config.inputLabel)
        dialog.addProperty("buttonText", config.buttonText)
        dialog.addProperty("successMessage", config.successMessage)
        dialog.addProperty("failureMessage", config.failureMessage)
        dialog.addProperty("expiredMessage", config.expiredMessage)
        dialog.addProperty("notStartedMessage", config.notStartedMessage)
        dialog.addProperty("usedUpMessage", config.usedUpMessage)
        dialog.addProperty("cancelText", config.cancelText)
        dialog.addProperty("contentIsHtml", config.contentIsHtml)
        config.window?.let { dialog.add("window", encodeWindow(it)) }
        return dialog
    }

    private fun decodeDialog(json: JsonObject?): ActivationDialogConfig {
        if (json == null) return ActivationDialogConfig()
        return ActivationDialogConfig(
            title = json.get("title")?.asString.orEmpty(),
            subtitle = json.get("subtitle")?.asString.orEmpty(),
            inputLabel = json.get("inputLabel")?.asString.orEmpty(),
            buttonText = json.get("buttonText")?.asString.orEmpty(),
            successMessage = json.get("successMessage")?.asString.orEmpty(),
            failureMessage = json.get("failureMessage")?.asString.orEmpty(),
            expiredMessage = json.get("expiredMessage")?.asString.orEmpty(),
            notStartedMessage = json.get("notStartedMessage")?.asString.orEmpty(),
            usedUpMessage = json.get("usedUpMessage")?.asString.orEmpty(),
            cancelText = json.get("cancelText")?.asString.orEmpty(),
            contentIsHtml = json.get("contentIsHtml")?.asBoolean ?: false,
            window = json.getAsJsonObject("window")?.let { decodeWindow(it) }
        )
    }

    private fun encodeRemote(config: RemoteActivationConfig): JsonObject {
        val remote = JsonObject()
        remote.addProperty("enabled", config.enabled)
        remote.addProperty("verifyUrl", config.verifyUrl)
        remote.addProperty("publicKeyBase64", config.publicKeyBase64)
        remote.addProperty("offlinePolicy", config.offlinePolicy.name)
        remote.addProperty("deliverUrl", config.deliverUrl)
        remote.addProperty("encryptUrl", config.encryptUrl)
        remote.addProperty("aesKeyBase64", config.aesKeyBase64)
        remote.addProperty("deviceBound", config.deviceBound)
        remote.addProperty("timeoutMs", config.timeoutMs)
        remote.addProperty("trustMode", config.trustMode.name)
        remote.addProperty("pinnedCertificate", config.pinnedCertificate)
        remote.addProperty("pinnedCertHost", config.pinnedCertHost)
        return remote
    }

    private fun decodeRemote(json: JsonObject?): RemoteActivationConfig {
        if (json == null) return RemoteActivationConfig()
        return RemoteActivationConfig(
            enabled = json.get("enabled")?.asBoolean ?: false,
            verifyUrl = json.get("verifyUrl")?.asString.orEmpty(),
            publicKeyBase64 = json.get("publicKeyBase64")?.asString.orEmpty(),
            offlinePolicy = enumOr(json, "offlinePolicy", RemoteActivationOfflinePolicy.ALLOW_CACHED),
            deliverUrl = json.get("deliverUrl")?.asBoolean ?: false,
            encryptUrl = json.get("encryptUrl")?.asBoolean ?: false,
            aesKeyBase64 = json.get("aesKeyBase64")?.asString.orEmpty(),
            deviceBound = json.get("deviceBound")?.asBoolean ?: false,
            timeoutMs = json.get("timeoutMs")?.asInt ?: 10000,
            trustMode = enumOr(json, "trustMode", RemoteActivationTrustMode.SYSTEM),
            pinnedCertificate = json.get("pinnedCertificate")?.asString.orEmpty(),
            pinnedCertHost = json.get("pinnedCertHost")?.asString.orEmpty()
        )
    }

    private fun encodeAnnouncement(announcement: Announcement): JsonObject {
        val json = JsonObject()
        json.addProperty("title", announcement.title)
        json.addProperty("content", announcement.content)
        json.addProperty("contentIsHtml", announcement.contentIsHtml)
        json.addProperty("linkUrl", announcement.linkUrl)
        json.addProperty("linkText", announcement.linkText)
        json.addProperty("showOnce", announcement.showOnce)
        json.addProperty("enabled", announcement.enabled)
        json.addProperty("version", announcement.version)
        json.addProperty("template", announcement.template.name)
        json.addProperty("requireConfirmation", announcement.requireConfirmation)
        json.addProperty("allowNeverShow", announcement.allowNeverShow)
        json.addProperty("triggerOnLaunch", announcement.triggerOnLaunch)
        json.addProperty("triggerOnNoNetwork", announcement.triggerOnNoNetwork)
        json.addProperty("triggerIntervalMinutes", announcement.triggerIntervalMinutes)
        json.addProperty("triggerIntervalIncludeLaunch", announcement.triggerIntervalIncludeLaunch)
        json.addProperty("showIcon", announcement.showIcon)
        json.add("window", encodeWindow(announcement.window))
        announcement.secondWindow?.let { json.add("secondWindow", encodeWindow(it)) }
        json.add("schedule", encodeSchedule(announcement.schedule))
        return json
    }

    private fun decodeAnnouncement(json: JsonObject?): Announcement {
        if (json == null) return Announcement()
        return Announcement(
            title = json.get("title")?.asString.orEmpty(),
            content = json.get("content")?.asString.orEmpty(),
            contentIsHtml = json.get("contentIsHtml")?.asBoolean ?: false,
            linkUrl = json.stringOrNull("linkUrl"),
            linkText = json.stringOrNull("linkText"),
            showOnce = json.get("showOnce")?.asBoolean ?: true,
            enabled = json.get("enabled")?.asBoolean ?: true,
            version = json.get("version")?.asInt ?: 1,
            template = enumOr(json, "template", AnnouncementTemplateType.XIAOHONGSHU),
            requireConfirmation = json.get("requireConfirmation")?.asBoolean ?: false,
            allowNeverShow = json.get("allowNeverShow")?.asBoolean ?: true,
            triggerOnLaunch = json.get("triggerOnLaunch")?.asBoolean ?: true,
            triggerOnNoNetwork = json.get("triggerOnNoNetwork")?.asBoolean ?: false,
            triggerIntervalMinutes = json.get("triggerIntervalMinutes")?.asInt ?: 0,
            triggerIntervalIncludeLaunch = json.get("triggerIntervalIncludeLaunch")?.asBoolean ?: false,
            showIcon = json.get("showIcon")?.asBoolean ?: true,
            window = json.getAsJsonObject("window")?.let { decodeWindow(it) } ?: AnnouncementWindow(),
            secondWindow = json.getAsJsonObject("secondWindow")?.let { decodeWindow(it) },
            schedule = decodeSchedule(json.getAsJsonObject("schedule"))
        )
    }

    private fun encodeSchedule(schedule: ShowSchedule): JsonObject {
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

    private fun decodeSchedule(json: JsonObject?): ShowSchedule {
        if (json == null) return ShowSchedule()
        return ShowSchedule(
            mode = enumOr(json, "mode", ShowFrequency.EVERY_LAUNCH),
            delaySeconds = json.get("delaySeconds")?.asInt ?: 0,
            maxShows = json.get("maxShows")?.asInt ?: 0,
            intervalMinutes = json.get("intervalMinutes")?.asInt ?: 0,
            startDay = json.get("startDay")?.asLong ?: 0L,
            endDay = json.get("endDay")?.asLong ?: 0L,
            weekdaysMask = json.get("weekdaysMask")?.asInt ?: 0,
            timeStartMinute = json.get("timeStartMinute")?.asInt ?: -1,
            timeEndMinute = json.get("timeEndMinute")?.asInt ?: -1,
            paused = json.get("paused")?.asBoolean ?: false,
            showOnLaunch = json.get("showOnLaunch")?.asBoolean ?: true,
            showOnNoNetwork = json.get("showOnNoNetwork")?.asBoolean ?: false,
            networkDelaySeconds = json.get("networkDelaySeconds")?.asInt ?: 0,
            networkReappearMinutes = json.get("networkReappearMinutes")?.asInt ?: 0,
            bypassIntervalOnLaunch = json.get("bypassIntervalOnLaunch")?.asBoolean ?: false,
            oncePerDay = json.get("oncePerDay")?.asBoolean ?: false,
            minLaunches = json.get("minLaunches")?.asInt ?: 0
        )
    }

    private fun encodeWindow(window: AnnouncementWindow): JsonObject {
        val json = JsonObject()
        json.addProperty("title", window.title)
        json.addProperty("content", window.content)
        json.addProperty("contentIsHtml", window.contentIsHtml)
        json.addProperty("theme", window.theme.name)
        json.addProperty("background", window.background)
        json.addProperty("textColor", window.textColor)
        json.addProperty("accent", window.accent)
        json.addProperty("cornerRadius", window.cornerRadius)
        json.addProperty("widthPercent", window.widthPercent)
        json.addProperty("heightPercent", window.heightPercent)
        json.addProperty("draggable", window.draggable)
        json.addProperty("animation", window.animation.name)
        json.addProperty("autoCloseSeconds", window.autoCloseSeconds)
        json.addProperty("countdownVisible", window.countdownVisible)
        json.addProperty("closable", window.closable)
        json.addProperty("showIcon", window.showIcon)
        json.addProperty("inputHint", window.inputHint)
        json.addProperty("inputSecret", window.inputSecret)
        val buttons = JsonArray()
        window.buttons.forEach { button ->
            val item = JsonObject()
            item.addProperty("id", button.id)
            item.addProperty("text", button.text)
            item.addProperty("style", button.style.name)
            item.addProperty("action", button.action.name)
            item.addProperty("value", button.value)
            buttons.add(item)
        }
        json.add("buttons", buttons)
        return json
    }

    private fun decodeWindow(json: JsonObject): AnnouncementWindow {
        val buttons = mutableListOf<WindowButtonSpec>()
        json.getAsJsonArray("buttons")?.forEach { element ->
            val item = element.asJsonObject
            buttons += WindowButtonSpec(
                id = item.get("id")?.asString.orEmpty(),
                text = item.get("text")?.asString.orEmpty(),
                style = enumOr(item, "style", WindowButtonStyle.PRIMARY),
                action = enumOr(item, "action", WindowActionType.CLOSE),
                value = item.get("value")?.asString.orEmpty()
            )
        }
        return AnnouncementWindow(
            title = json.get("title")?.asString.orEmpty(),
            content = json.get("content")?.asString.orEmpty(),
            contentIsHtml = json.get("contentIsHtml")?.asBoolean ?: false,
            theme = enumOr(json, "theme", WindowTheme.LIGHT),
            background = json.stringOrNull("background"),
            textColor = json.stringOrNull("textColor"),
            accent = json.stringOrNull("accent"),
            cornerRadius = json.get("cornerRadius")?.asInt ?: 20,
            widthPercent = json.get("widthPercent")?.asInt ?: 88,
            heightPercent = json.get("heightPercent")?.asInt ?: 0,
            draggable = json.get("draggable")?.asBoolean ?: false,
            animation = enumOr(json, "animation", WindowAnimationStyle.SCALE),
            autoCloseSeconds = json.get("autoCloseSeconds")?.asInt ?: 0,
            countdownVisible = json.get("countdownVisible")?.asBoolean ?: false,
            closable = json.get("closable")?.asBoolean ?: true,
            showIcon = json.get("showIcon")?.asBoolean ?: true,
            inputHint = json.get("inputHint")?.asString.orEmpty(),
            inputSecret = json.get("inputSecret")?.asBoolean ?: false,
            buttons = if (buttons.isEmpty()) AnnouncementWindow().buttons else buttons
        )
    }

    private fun JsonObject.stringOrNull(key: String): String? =
        get(key)?.takeIf { !it.isJsonNull }?.asString

    private inline fun <reified T : Enum<T>> enumOr(json: JsonObject, key: String, fallback: T): T {
        val raw = json.stringOrNull(key) ?: return fallback
        return try {
            enumValueOf<T>(raw)
        } catch (error: IllegalArgumentException) {
            fallback
        }
    }
}
