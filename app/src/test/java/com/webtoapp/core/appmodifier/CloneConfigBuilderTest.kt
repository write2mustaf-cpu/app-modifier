package com.webtoapp.core.appmodifier

import com.google.gson.JsonParser
import com.webtoapp.core.activation.ActivationCode
import com.webtoapp.data.model.Announcement
import com.webtoapp.data.model.AnnouncementTemplateType
import com.webtoapp.data.model.AnnouncementWindow
import com.webtoapp.data.model.ActivationDialogConfig
import com.webtoapp.data.model.ShowFrequency
import com.webtoapp.data.model.ShowSchedule
import com.webtoapp.data.model.SplashConfig
import com.webtoapp.data.model.SplashLogoPosition
import com.webtoapp.data.model.SplashType
import com.webtoapp.data.model.WindowActionType
import com.webtoapp.data.model.WindowButtonSpec
import com.webtoapp.data.model.WindowButtonStyle
import com.webtoapp.data.model.WindowIconPosition
import com.webtoapp.data.model.WindowTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CloneConfigBuilderTest {

    private val installed = InstalledAppInfo(
        packageName = "com.example.target",
        appName = "Target",
        versionName = "1.0",
        versionCode = 1L,
        icon = null,
        apkPath = "/data/app/target/base.apk",
        isSystemApp = false,
        installedTime = 0L,
        updatedTime = 0L,
        apkSize = 1024L
    )

    private fun config(
        splash: SplashConfig = SplashConfig(),
        splashEnabled: Boolean = false,
        activationCodes: List<ActivationCode> = emptyList(),
        dialog: ActivationDialogConfig = ActivationDialogConfig(),
        announcement: Announcement = Announcement()
    ) = AppModifyConfig(
        originalApp = installed,
        newAppName = "Cloned",
        splashEnabled = splashEnabled,
        splashConfig = splash,
        activationEnabled = activationCodes.isNotEmpty(),
        activationCodes = activationCodes,
        activationDialogConfig = dialog,
        announcementEnabled = true,
        announcement = announcement
    )

    @Test
    fun splashStyleReachesTheCloneConfig() {
        val splash = JsonParser.parseString(
            CloneConfigBuilder.buildJson(
                config(
                    splash = SplashConfig(
                        mediaPath = "/tmp/splash.png",
                        backgroundColor = "#101820",
                        gradientEndColor = "#334455",
                        captionText = "Welcome",
                        skipText = "Skip"
                    ),
                    splashEnabled = true
                )
            )
        ).asJsonObject.getAsJsonObject("splash")

        assertEquals("#101820", splash.get("backgroundColor").asString)
        assertEquals("#334455", splash.get("gradientEndColor").asString)
        assertEquals("Welcome", splash.get("captionText").asString)
        assertEquals("Skip", splash.get("skipText").asString)
    }

    @Test
    fun activationTrialAndValidityDaysReachTheCloneConfig() {
        val activation = JsonParser.parseString(
            CloneConfigBuilder.buildJson(
                config(activationCodes = listOf(ActivationCode(code = "A1")))
                    .copy(activationTrialDays = 3, activationValidDays = 30)
            )
        ).asJsonObject.getAsJsonObject("activation")

        assertEquals(3, activation.get("trialDays").asInt)
        assertEquals(30, activation.get("validDays").asInt)
    }

    @Test
    fun codeTimeLimitReachesTheCloneConfig() {
        val activation = JsonParser.parseString(
            CloneConfigBuilder.buildJson(
                config(
                    activationCodes = listOf(
                        ActivationCode(
                            code = "T1",
                            timeLimitMs = 7L * 24 * 60 * 60 * 1000,
                            showRemainingDays = true
                        )
                    )
                )
            )
        ).asJsonObject.getAsJsonObject("activation")

        val code = activation.getAsJsonArray("codes")[0].asJsonObject
        assertEquals(7L * 24 * 60 * 60 * 1000, code.get("timeLimitMs").asLong)
        assertTrue(code.get("showRemainingDays").asBoolean)
        assertTrue(activation.get("remainingFormat").asString.isNotEmpty())
    }

    @Test
    fun scheduleOncePerDayAndMinLaunchesReachTheCloneConfig() {
        val announcement = Announcement(
            title = "t",
            schedule = ShowSchedule(oncePerDay = true, minLaunches = 4)
        )
        val schedule = JsonParser.parseString(
            CloneConfigBuilder.buildJson(config(announcement = announcement))
        ).asJsonObject.getAsJsonObject("schedule")

        assertTrue(schedule.get("oncePerDay").asBoolean)
        assertEquals(4, schedule.get("minLaunches").asInt)
    }

    @Test
    fun requireConfirmationAndDismissalTogglesReachTheWindow() {
        val strict = JsonParser.parseString(
            CloneConfigBuilder.buildJson(
                config(announcement = Announcement(title = "t", requireConfirmation = true))
            )
        ).asJsonObject.getAsJsonObject("announcement").getAsJsonObject("window")
        assertFalse(strict.get("closable").asBoolean)

        val noDismiss = JsonParser.parseString(
            CloneConfigBuilder.buildJson(
                config(announcement = Announcement(title = "t", allowNeverShow = false))
            )
        ).asJsonObject.getAsJsonObject("announcement").getAsJsonObject("window")
        assertFalse(noDismiss.get("closable").asBoolean)

        val lenient = JsonParser.parseString(
            CloneConfigBuilder.buildJson(
                config(announcement = Announcement(title = "t", allowNeverShow = true))
            )
        ).asJsonObject.getAsJsonObject("announcement").getAsJsonObject("window")
        assertTrue(lenient.get("closable").asBoolean)
    }

    @Test
    fun darkTemplateReachesTheCloneWindow() {
        val announcement = Announcement(
            title = "t",
            template = AnnouncementTemplateType.DARK,
            window = AnnouncementWindow(theme = WindowTheme.DARK)
        )
        val window = JsonParser.parseString(CloneConfigBuilder.buildJson(config(announcement = announcement)))
            .asJsonObject.getAsJsonObject("announcement").getAsJsonObject("window")

        assertEquals("DARK", window.get("theme").asString)
    }

    @Test
    fun splashLogoIsExportedOnlyWhenTheFileExists() {
        val logo = kotlin.io.path.createTempFile("logo", ".png").toFile()
        logo.writeBytes(byteArrayOf(1, 2, 3))
        try {
            val splash = JsonParser.parseString(
                CloneConfigBuilder.buildJson(
                    config(
                        splash = SplashConfig(
                            mediaPath = "/tmp/splash.png",
                            logoPath = logo.absolutePath,
                            logoSizePercent = 50,
                            logoPosition = SplashLogoPosition.BOTTOM
                        ),
                        splashEnabled = true
                    )
                )
            ).asJsonObject.getAsJsonObject("splash")
            assertEquals(CloneConfigBuilder.SPLASH_LOGO_ASSET, splash.get("logoAsset").asString)
            assertEquals(50, splash.get("logoSizePercent").asInt)
            assertEquals("BOTTOM", splash.get("logoPosition").asString)
        } finally {
            logo.delete()
        }

        val missing = JsonParser.parseString(
            CloneConfigBuilder.buildJson(
                config(
                    splash = SplashConfig(mediaPath = "/tmp/splash.png", logoPath = "/tmp/does-not-exist.png"),
                    splashEnabled = true
                )
            )
        ).asJsonObject.getAsJsonObject("splash")
        assertFalse(missing.has("logoAsset"))
    }

    @Test
    fun splashCountdownToggleIsEmitted() {
        val splash = JsonParser.parseString(
            CloneConfigBuilder.buildJson(config(splash = SplashConfig(showCountdown = false), splashEnabled = true))
        ).asJsonObject.getAsJsonObject("splash")

        assertFalse(splash.get("showCountdown").asBoolean)
    }

    @Test
    fun triggerSettingsReachTheExportedSchedule() {
        val announcement = Announcement(
            title = "News",
            content = "Body",
            schedule = ShowSchedule(
                mode = ShowFrequency.INTERVAL,
                intervalMinutes = 15,
                showOnLaunch = false,
                showOnNoNetwork = true,
                bypassIntervalOnLaunch = true
            )
        )
        val json = JsonParser.parseString(
            CloneConfigBuilder.buildJson(config(announcement = announcement))
        ).asJsonObject
        val schedule = json.getAsJsonObject("schedule")

        assertEquals("INTERVAL", schedule.get("mode").asString)
        assertEquals(15, schedule.get("intervalMinutes").asInt)
        assertFalse(schedule.get("showOnLaunch").asBoolean)
        assertTrue(schedule.get("showOnNoNetwork").asBoolean)
        assertTrue(schedule.get("bypassIntervalOnLaunch").asBoolean)
    }

    @Test
    fun jsonCarriesTheModifierPayload() {
        val json = CloneConfigBuilder.buildJson(
            config(
                splash = SplashConfig(type = SplashType.VIDEO, mediaPath = "/tmp/splash.mp4", duration = 5),
                splashEnabled = true,
                activationCodes = listOf(ActivationCode(code = "ABCD1234")),
                announcement = Announcement(title = "Hi", content = "<b>x</b>", contentIsHtml = true)
            )
        )
        val root = JsonParser.parseString(json).asJsonObject

        assertEquals("com.example.target", root["targetPackage"].asString)
        assertTrue(root["splash"].asJsonObject["enabled"].asBoolean)
        assertEquals("VIDEO", root["splash"].asJsonObject["type"].asString)
        assertEquals(5, root["splash"].asJsonObject["duration"].asInt)
        assertEquals(
            "ABCD1234",
            root["activation"].asJsonObject["codes"].asJsonArray[0].asJsonObject["code"].asString
        )
        assertEquals("Hi", root["announcement"].asJsonObject["window"].asJsonObject["title"].asString)
        assertTrue(root["announcement"].asJsonObject["window"].asJsonObject["contentIsHtml"].asBoolean)
    }

    @Test
    fun codeValidityAndUsageTravelToRuntime() {
        val expiresAt = 1_900_000_000_000L
        val startsAt = 1_800_000_000_000L
        val json = CloneConfigBuilder.buildJson(
            config(
                activationCodes = listOf(
                    ActivationCode(
                        code = "VAL1D",
                        startsAt = startsAt,
                        expiresAt = expiresAt,
                        usageLimit = 3
                    )
                )
            )
        )
        val code = JsonParser.parseString(json).asJsonObject["activation"]
            .asJsonObject["codes"].asJsonArray[0].asJsonObject

        assertEquals(startsAt, code["startsAt"].asLong)
        assertEquals(expiresAt, code["expiresAt"].asLong)
        assertEquals(3, code["usageLimit"].asInt)
    }

    @Test
    fun activationDialogMessagesTravelToRuntime() {
        val json = CloneConfigBuilder.buildJson(
            config(
                activationCodes = listOf(ActivationCode(code = "ABCD")),
                dialog = ActivationDialogConfig(
                    title = "T",
                    subtitle = "S",
                    inputLabel = "I",
                    buttonText = "B",
                    successMessage = "OK!",
                    failureMessage = "BAD",
                    expiredMessage = "EXP",
                    notStartedMessage = "SOON",
                    usedUpMessage = "USED",
                    cancelText = "X"
                )
            )
        )
        val dialog = JsonParser.parseString(json).asJsonObject["activation"]
            .asJsonObject["dialog"].asJsonObject

        assertEquals("OK!", dialog["successMessage"].asString)
        assertEquals("BAD", dialog["failureMessage"].asString)
        assertEquals("EXP", dialog["expiredMessage"].asString)
        assertEquals("SOON", dialog["notStartedMessage"].asString)
        assertEquals("USED", dialog["usedUpMessage"].asString)
        assertEquals("X", dialog["cancelText"].asString)
    }

    @Test
    fun scheduleTravelsToRuntime() {
        val schedule = ShowSchedule(
            mode = ShowFrequency.INTERVAL,
            delaySeconds = 7,
            maxShows = 4,
            intervalMinutes = 90,
            weekdaysMask = 0b0000101,
            timeStartMinute = 480,
            timeEndMinute = 1320,
            paused = true,
            showOnLaunch = true,
            showOnNoNetwork = true,
            networkDelaySeconds = 3,
            networkReappearMinutes = 30
        )
        val json = CloneConfigBuilder.buildJson(
            config(announcement = Announcement(title = "A", schedule = schedule))
        )
        val root = JsonParser.parseString(json).asJsonObject["schedule"].asJsonObject

        assertEquals("INTERVAL", root["mode"].asString)
        assertEquals(7, root["delaySeconds"].asInt)
        assertEquals(4, root["maxShows"].asInt)
        assertEquals(90, root["intervalMinutes"].asInt)
        assertEquals(5, root["weekdaysMask"].asInt)
        assertEquals(480, root["timeStartMinute"].asInt)
        assertEquals(1320, root["timeEndMinute"].asInt)
        assertTrue(root["paused"].asBoolean)
        assertTrue(root["showOnNoNetwork"].asBoolean)
        assertEquals(3, root["networkDelaySeconds"].asInt)
        assertEquals(30, root["networkReappearMinutes"].asInt)
    }

    @Test
    fun windowDesignAndButtonsTravelToRuntime() {
        val window = AnnouncementWindow(
            title = "Title",
            content = "Body",
            theme = WindowTheme.DARK,
            background = "#FF112233",
            accent = "#FF445566",
            cornerRadius = 12,
            widthPercent = 76,
            draggable = true,
            autoCloseSeconds = 6,
            countdownVisible = true,
            closable = false,
            buttons = listOf(
                WindowButtonSpec(
                    id = "go",
                    text = "Go",
                    style = WindowButtonStyle.TONAL,
                    action = WindowActionType.OPEN_URL,
                    value = "https://example.com"
                ),
                WindowButtonSpec(
                    id = "close",
                    text = "Close",
                    style = WindowButtonStyle.OUTLINE,
                    action = WindowActionType.CLOSE
                )
            )
        )
        val json = CloneConfigBuilder.buildJson(
            config(announcement = Announcement(title = "A", window = window))
        )
        val spec = JsonParser.parseString(json).asJsonObject["announcement"]
            .asJsonObject["window"].asJsonObject

        assertEquals("DARK", spec["theme"].asString)
        assertEquals("#FF112233", spec["background"].asString)
        assertEquals(12, spec["cornerRadius"].asInt)
        assertEquals(76, spec["widthPercent"].asInt)
        assertTrue(spec["draggable"].asBoolean)
        assertEquals(6, spec["autoCloseSeconds"].asInt)
        assertTrue(spec["countdownVisible"].asBoolean)
        assertFalse(spec["closable"].asBoolean)

        val buttons = spec["buttons"].asJsonArray
        assertEquals(2, buttons.size())
        assertEquals("OPEN_URL", buttons[0].asJsonObject["action"].asString)
        assertEquals("https://example.com", buttons[0].asJsonObject["value"].asString)
        assertEquals("OUTLINE", buttons[1].asJsonObject["style"].asString)
    }

    @Test
    fun splashWithoutMediaIsNotExported() {
        val built = config(splash = SplashConfig(mediaPath = null), splashEnabled = true)
        val root = JsonParser.parseString(CloneConfigBuilder.buildJson(built)).asJsonObject

        assertFalse(root["splash"].asJsonObject["enabled"].asBoolean)
        assertFalse(CloneConfigBuilder.needsSplashMedia(built))
    }

    @Test
    fun anyModificationDetectsEachFeature() {
        assertFalse(CloneConfigBuilder.hasAnyModification(config()))

        assertTrue(
            CloneConfigBuilder.hasAnyModification(
                config(splash = SplashConfig(mediaPath = "/tmp/a.png"), splashEnabled = true)
            )
        )
        assertTrue(
            CloneConfigBuilder.hasAnyModification(
                config(activationCodes = listOf(ActivationCode(code = "AAAA1111")))
            )
        )
        assertTrue(
            CloneConfigBuilder.hasAnyModification(
                config(announcement = Announcement(title = "Notice"))
            )
        )
    }

    @Test
    fun htmlButtonCarriesAssetAndAiButtonCarriesConfig() {
        val window = AnnouncementWindow(
            title = "Menu",
            buttons = listOf(
                WindowButtonSpec(
                    id = "btn0",
                    text = "Help",
                    action = WindowActionType.SHOW_HTML,
                    htmlFile = "/data/user/0/app/files/payloads/help.html"
                ),
                WindowButtonSpec(
                    id = "btn1",
                    text = "AI",
                    action = WindowActionType.AI_CHAT,
                    aiEndpoint = "https://api.example.com/v1",
                    aiKey = "sk-test",
                    aiModel = "model-x",
                    aiPrompt = "be brief"
                ),
                WindowButtonSpec(
                    id = "btn2",
                    text = "Sibling",
                    action = WindowActionType.OPEN_PACKAGE,
                    value = "com.example.other"
                )
            )
        )
        val json = JsonParser.parseString(
            CloneConfigBuilder.buildJson(config(announcement = Announcement(window = window)))
        ).asJsonObject
        val buttons = json.getAsJsonObject("announcement")
            .getAsJsonObject("window")
            .getAsJsonArray("buttons")

        val html = buttons[0].asJsonObject
        assertEquals("SHOW_HTML", html.get("action").asString)
        assertEquals(CloneConfigBuilder.buttonHtmlAssetName("btn0"), html.get("htmlAsset").asString)

        val ai = buttons[1].asJsonObject
        assertEquals("https://api.example.com/v1", ai.get("aiEndpoint").asString)
        assertEquals("sk-test", ai.get("aiKey").asString)
        assertEquals("model-x", ai.get("aiModel").asString)
        assertEquals("be brief", ai.get("aiPrompt").asString)
        assertFalse(ai.has("htmlAsset"))

        val sibling = buttons[2].asJsonObject
        assertEquals("OPEN_PACKAGE", sibling.get("action").asString)
        assertEquals("com.example.other", sibling.get("value").asString)
    }

    @Test
    fun buttonPayloadsAreBundledForEveryWindow() {
        val first = AnnouncementWindow(
            buttons = listOf(
                WindowButtonSpec(
                    id = "btn0",
                    text = "Help",
                    action = WindowActionType.SHOW_HTML,
                    htmlFile = "/files/a.html"
                )
            )
        )
        val second = AnnouncementWindow(
            buttons = listOf(
                WindowButtonSpec(
                    id = "btn1",
                    text = "Docs",
                    action = WindowActionType.SHOW_HTML,
                    htmlFile = "/files/b.html"
                )
            )
        )
        val assets = CloneConfigBuilder.buttonHtmlAssets(
            config(announcement = Announcement(window = first, secondWindow = second))
        )
        assertEquals(
            listOf("/files/a.html" to "clone_button_btn0.html", "/files/b.html" to "clone_button_btn1.html"),
            assets
        )
    }

    @Test
    fun windowIconSizeAndPositionAreExported() {
        val window = AnnouncementWindow(
            title = "Menu",
            showIcon = true,
            iconSizeDp = 96,
            iconPosition = WindowIconPosition.LEFT
        )
        val json = JsonParser.parseString(
            CloneConfigBuilder.buildJson(config(announcement = Announcement(window = window)))
        ).asJsonObject
        val exported = json.getAsJsonObject("announcement").getAsJsonObject("window")
        assertEquals(96, exported.get("iconSize").asInt)
        assertEquals("LEFT", exported.get("iconPosition").asString)
    }

    @Test
    fun windowIconSizeIsClampedToTheRenderRange() {
        val window = AnnouncementWindow(showIcon = true, iconSizeDp = 900)
        val json = JsonParser.parseString(
            CloneConfigBuilder.buildJson(config(announcement = Announcement(window = window)))
        ).asJsonObject
        assertEquals(
            160,
            json.getAsJsonObject("announcement").getAsJsonObject("window").get("iconSize").asInt
        )
    }

    @Test
    fun networkPermissionsFollowTheConfiguredButtons() {
        val offline = config(
            announcement = Announcement(
                window = AnnouncementWindow(
                    buttons = listOf(WindowButtonSpec(id = "b", text = "OK"))
                )
            )
        )
        assertEquals(emptyList<String>(), CloneConfigBuilder.requiredPermissions(offline))

        val ai = config(
            announcement = Announcement(
                window = AnnouncementWindow(
                    buttons = listOf(
                        WindowButtonSpec(id = "b", text = "AI", action = WindowActionType.AI_CHAT)
                    )
                )
            )
        )
        assertEquals(
            listOf("android.permission.INTERNET"),
            CloneConfigBuilder.requiredPermissions(ai)
        )

        val html = config(
            announcement = Announcement(
                secondWindow = AnnouncementWindow(
                    buttons = listOf(
                        WindowButtonSpec(
                            id = "b",
                            text = "Help",
                            action = WindowActionType.SHOW_HTML,
                            htmlFile = "/files/help.html"
                        )
                    )
                )
            )
        )
        assertEquals(
            listOf("android.permission.INTERNET"),
            CloneConfigBuilder.requiredPermissions(html)
        )
    }

    @Test
    fun floatingButtonReachesTheCloneConfigAndAsksForOverlayPermission() {
        val withFloating = config().copy(
            floatingButtonEnabled = true,
            floatingButtonSizeDp = 64,
            floatingButtonOpacity = 70
        )
        val floating = JsonParser.parseString(CloneConfigBuilder.buildJson(withFloating))
            .asJsonObject.getAsJsonObject("floating")

        assertTrue(floating.get("enabled").asBoolean)
        assertEquals(64, floating.get("sizeDp").asInt)
        assertEquals(70, floating.get("opacity").asInt)
        assertTrue(
            "the overlay permission is required for the bubble: " +
                CloneConfigBuilder.requiredPermissions(withFloating),
            "android.permission.SYSTEM_ALERT_WINDOW" in
                CloneConfigBuilder.requiredPermissions(withFloating)
        )

        val withoutFloating = JsonParser.parseString(CloneConfigBuilder.buildJson(config()))
            .asJsonObject.getAsJsonObject("floating")
        assertFalse(withoutFloating.get("enabled").asBoolean)
        assertFalse(
            "android.permission.SYSTEM_ALERT_WINDOW" in
                CloneConfigBuilder.requiredPermissions(config())
        )
    }

    @Test
    fun theBubbleIsDroppedWhenTheAnnouncementIsOff() {
        val floatingWithoutPanel = JsonParser.parseString(
            CloneConfigBuilder.buildJson(
                config().copy(floatingButtonEnabled = true, announcementEnabled = false)
            )
        ).asJsonObject.getAsJsonObject("floating")

        assertFalse(
            "a bubble with no window to open is dead weight",
            floatingWithoutPanel.get("enabled").asBoolean
        )
        assertFalse(
            "android.permission.SYSTEM_ALERT_WINDOW" in
                CloneConfigBuilder.requiredPermissions(
                    config().copy(floatingButtonEnabled = true, announcementEnabled = false)
                )
        )
    }
}
