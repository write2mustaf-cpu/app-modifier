package com.webtoapp.core.appmodifier

import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.webtoapp.clone.CloneConfig
import com.webtoapp.clone.ShowSchedule
import com.webtoapp.core.activation.ActivationCode
import com.webtoapp.data.model.Announcement
import com.webtoapp.data.model.SplashConfig
import com.webtoapp.data.model.SplashOrientation
import com.webtoapp.data.model.SplashType
import com.webtoapp.ui.screens.AppModifierEditState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.zip.ZipFile

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ClonePipelineTest {

    private lateinit var context: android.content.Context
    private lateinit var workDir: File

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        Dispatchers.setMain(UnconfinedTestDispatcher())
        workDir = File(context.cacheDir, "clone-pipeline-test").apply {
            deleteRecursively()
            mkdirs()
        }
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        workDir.deleteRecursively()
    }

    private fun sourceApk(): File {
        val candidates = listOf(
            File("build/outputs/apk/debug/app-debug.apk"),
            File("app/build/outputs/apk/debug/app-debug.apk")
        )
        return candidates.firstOrNull { it.isFile }
            ?: error("debug APK not found; run :app:assembleDebug before :app:testDebugUnitTest")
    }

    private fun writeIcon(color: Int): File {
        val bitmap = Bitmap.createBitmap(256, 256, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(color)
        val file = File(workDir, "custom_icon.png")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return file
    }

    private fun writeSplash(): File {
        val bitmap = Bitmap.createBitmap(320, 480, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.rgb(12, 34, 56))
        val file = File(workDir, "splash.png")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return file
    }

    private fun cloneSource(): InstalledAppInfo {
        val apk = sourceApk()
        return InstalledAppInfo(
            packageName = "com.webtoapp.appmodifier",
            appName = "App Modifier",
            versionName = "1.0.0",
            versionCode = 1L,
            icon = null,
            apkPath = apk.absolutePath,
            isSystemApp = false,
            installedTime = 0L,
            updatedTime = 0L,
            apkSize = apk.length()
        )
    }

    private fun cloneHostDexBytes(): ByteArray {
        val asset = File("src/main/assets/clone_host/clone_host.dex")
        val alt = File("app/src/main/assets/clone_host/clone_host.dex")
        return (asset.takeIf { it.isFile } ?: alt).readBytes()
    }

    @Test
    fun injectionTargetsAndButtonDesignReachTheExportedApk() = runBlocking {
        val icon = writeIcon(Color.rgb(10, 200, 30))
        val state = AppModifierEditState(
            newAppName = "Injected",
            newPackageName = "com.webtoapp.appmodifier.clone2",
            announcementEnabled = true,
            announcement = Announcement(title = "Hi", content = "Body"),
            floatingButtonEnabled = true,
            floatingButtonSizeDp = 60,
            floatingButtonOpacity = 80,
            targetActivities = listOf("com.webtoapp.ui.MainActivity"),
            buttonDesign = ButtonDesign(
                shape = ButtonShape.SQUARE,
                text = "AI",
                iconPath = icon.absolutePath,
                colorStart = "#101820",
                colorEnd = "#203040",
                borderColor = "#80FF0000",
                borderWidthDp = 3,
                elevationDp = 12
            )
        )

        val result = AppCloner(context).buildCloneApk(state.toConfig(cloneSource())) { _, _ -> }
        assertTrue("clone failed: $result", result is AppModifyResult.CloneSuccess)
        val apk = File((result as AppModifyResult.CloneSuccess).apkPath)
        assertTrue("clone APK missing", apk.isFile)

        ZipFile(apk).use { zip ->
            val manifest = zip.getInputStream(zip.getEntry("AndroidManifest.xml")).readBytes()
            val manifestText = String(manifest, Charsets.UTF_16LE)
            assertTrue(
                "the activity router provider must be declared so the hook installs",
                manifestText.contains("com.webtoapp.clone.CloneProcessProvider")
            )
            assertTrue(
                "the router authority must carry the clone package",
                manifestText.contains("com.webtoapp.appmodifier.clone2.clone.router")
            )
            assertTrue(
                "an in-app injected button must not ask for the overlay permission",
                !manifestText.contains("android.permission.SYSTEM_ALERT_WINDOW")
            )

            val config = CloneConfig.parse(
                zip.getInputStream(zip.getEntry("assets/clone_config.json"))
                    .bufferedReader().use { it.readText() }
            )
            assertNotNull(config)
            assertEquals(listOf("com.webtoapp.ui.MainActivity"), config!!.targetActivities)
            assertTrue(config.injectsInto("com.webtoapp.ui.MainActivity"))
            assertTrue(!config.injectsInto("com.webtoapp.ui.OtherActivity"))
            assertEquals("SQUARE", config.buttonShape)
            assertEquals("AI", config.buttonText)
            assertEquals("#101820", config.buttonColorStart)
            assertEquals("#203040", config.buttonColorEnd)
            assertEquals("#80FF0000", config.buttonBorderColor)
            assertEquals(3, config.buttonBorderWidthDp)
            assertEquals(12, config.buttonElevationDp)
            assertEquals("clone_button_icon.png", config.buttonIconAsset)
            val iconEntry = zip.getEntry("assets/clone_button_icon.png")
            assertNotNull("the button icon must be embedded", iconEntry)
            assertTrue(
                "the embedded icon must be the picked file",
                zip.getInputStream(iconEntry).readBytes().contentEquals(icon.readBytes())
            )
        }
    }

    @Test
    fun fullCloneCarriesEveryFeatureIntoTheInstalledPackage() = runBlocking {
        val icon = writeIcon(Color.rgb(200, 30, 40))
        val splash = writeSplash()

        val state = AppModifierEditState(
            newAppName = "نسختي",
            newPackageName = "com.webtoapp.appmodifier.clone1",
            newIconPath = icon.absolutePath,
            splashEnabled = true,
            splashConfig = SplashConfig(
                type = SplashType.IMAGE,
                mediaPath = splash.absolutePath,
                duration = 4,
                clickToSkip = true,
                orientation = SplashOrientation.PORTRAIT,
                fillScreen = true
            ),
            activationEnabled = true,
            activationCodes = listOf(ActivationCode(code = "TEST-CODE-1")),
            announcementEnabled = true,
            announcement = Announcement(
                title = "مرحبا",
                content = "محتوى الإعلان",
                linkUrl = "https://example.com",
                linkText = "المزيد",
                customIconPath = icon.absolutePath,
                schedule = com.webtoapp.data.model.ShowSchedule(
                    mode = com.webtoapp.data.model.ShowFrequency.INTERVAL,
                    delaySeconds = 4,
                    maxShows = 6,
                    intervalMinutes = 45,
                    showOnNoNetwork = true,
                    networkReappearMinutes = 15
                ),
                window = com.webtoapp.data.model.AnnouncementWindow(
                    theme = com.webtoapp.data.model.WindowTheme.DARK,
                    background = "#FF221133",
                    accent = "#FFAA3355",
                    cornerRadius = 16,
                    widthPercent = 82,
                    autoCloseSeconds = 8,
                    countdownVisible = true,
                    draggable = true,
                    buttons = listOf(
                        com.webtoapp.data.model.WindowButtonSpec(
                            id = "close",
                            text = "إغلاق",
                            style = com.webtoapp.data.model.WindowButtonStyle.OUTLINE,
                            action = com.webtoapp.data.model.WindowActionType.CLOSE
                        ),
                        com.webtoapp.data.model.WindowButtonSpec(
                            id = "open",
                            text = "المزيد",
                            style = com.webtoapp.data.model.WindowButtonStyle.PRIMARY,
                            action = com.webtoapp.data.model.WindowActionType.OPEN_URL,
                            value = "https://example.com"
                        )
                    )
                )
            )
        )

        val progress = mutableListOf<Int>()
        val result = AppCloner(context).buildCloneApk(
            state.toConfig(cloneSource())
        ) { percent, _ -> progress.add(percent) }

        assertTrue("clone failed: $result", result is AppModifyResult.CloneSuccess)
        val success = result as AppModifyResult.CloneSuccess
        org.junit.Assert.assertNull(
            "buildCloneApk must not claim an install it never attempted",
            success.install
        )
        val apkPath = success.apkPath
        val apk = File(apkPath)
        assertTrue("clone APK missing", apk.isFile)
        apk.copyTo(File("../dist/clone-sample.apk"), overwrite = true)
        assertTrue("progress must advance", progress.isNotEmpty() && progress.last() >= 90)

        ZipFile(apk).use { zip ->
            val names = zip.entries().toList().map { it.name }

            val manifest = zip.getInputStream(zip.getEntry("AndroidManifest.xml")).readBytes()
            val manifestText = String(manifest, Charsets.UTF_16LE)
            assertTrue("package must be renamed", manifestText.contains("com.webtoapp.appmodifier.clone1"))
            assertTrue(
                "clone launcher must be registered",
                manifestText.contains("com.webtoapp.clone.CloneLauncherActivity")
            )

            val injectedDex = names.filter { it.matches(Regex("^classes\\d*\\.dex$")) }
                .map { name -> name to zip.getInputStream(zip.getEntry(name)).readBytes() }
                .firstOrNull { (_, bytes) -> bytes.contentEquals(cloneHostDexBytes()) }
            assertNotNull("clone runtime DEX must be injected verbatim", injectedDex)

            val targetEntry = zip.getEntry("assets/${AppCloner.CLONE_TARGET_ASSET}")
            assertNotNull("clone target fallback asset must be injected", targetEntry)
            val targetText = zip.getInputStream(targetEntry).readBytes().toString(Charsets.UTF_8)
            assertTrue("target fallback must name a real activity: $targetText", targetText.contains("."))

            val configEntry = zip.getEntry("assets/clone_config.json")
            assertNotNull("clone config must be injected", configEntry)
            val config = CloneConfig.parse(
                zip.getInputStream(configEntry).bufferedReader().use { it.readText() }
            )
            assertNotNull(config)
            assertEquals("com.webtoapp.appmodifier", config!!.targetPackage)
            assertTrue(config.splashEnabled)
            assertEquals("IMAGE", config.splashType)
            assertEquals(4, config.splashDuration)
            assertTrue(config.activationEnabled)
            assertEquals(listOf("TEST-CODE-1"), config.activationCodes)
            assertTrue(config.announcementEnabled)
            assertEquals("مرحبا", config.announcementTitle)
            assertNotNull("announcement window must be injected", config.announcementWindow)
            assertTrue(config.announcementWindow!!.buttons.isNotEmpty())
            assertEquals(ShowSchedule.MODE_INTERVAL, config.schedule.mode)
            assertEquals(4, config.schedule.delaySeconds)
            assertEquals(6, config.schedule.maxShows)
            assertEquals(45, config.schedule.intervalMinutes)
            assertTrue(config.schedule.showOnNoNetwork)
            assertEquals("DARK", config.announcementWindow!!.theme)
            assertEquals(16, config.announcementWindow!!.cornerRadiusDp)
            assertEquals(82, config.announcementWindow!!.widthPercent)
            assertEquals(8, config.announcementWindow!!.autoCloseSeconds)
            assertTrue(config.announcementWindow!!.draggable)
            assertEquals("clone_window_icon.png", config.announcementWindow!!.iconAsset)
            assertNotNull("window icon must be injected", zip.getEntry("assets/clone_window_icon.png"))
            assertEquals("محتوى الإعلان", config.announcementContent)
            assertTrue(
                "original launcher must be recorded so the clone can open it",
                config.originalLauncherActivity.isNotBlank()
            )

            val splashEntry = zip.getEntry("assets/splash_media.png")
            assertNotNull("splash media must be embedded", splashEntry)
            assertTrue(
                "splash bytes must match the selected image",
                zip.getInputStream(splashEntry).readBytes().contentEquals(splash.readBytes())
            )

            val iconEntry = zip.getEntry("res/mipmap-xxxhdpi-v4/ic_launcher.png")
                ?: names.firstOrNull { it.endsWith("ic_launcher.png") && it.contains("xxxhdpi") }
                    ?.let { zip.getEntry(it) }
            assertNotNull("launcher icon entry must exist", iconEntry)
            val iconName = iconEntry!!.name
            val iconBytes = zip.getInputStream(iconEntry).readBytes()
            val sourceIconBytes = ZipFile(sourceApk()).use { source ->
                source.getInputStream(source.getEntry(iconName)!!).readBytes()
            }
            assertFalse(
                "launcher icon must be replaced by the selected image",
                iconBytes.contentEquals(sourceIconBytes)
            )
            val foregroundEntry = zip.getEntry("res/drawable/ic_launcher_foreground.png")
            assertNotNull("adaptive icon foreground must be replaced too", foregroundEntry)
            assertFalse(
                "adaptive icon foreground must not keep the original artwork",
                zip.getInputStream(foregroundEntry).readBytes().contentEquals(
                    ZipFile(sourceApk()).use { source ->
                        source.getInputStream(source.getEntry("res/drawable/ic_launcher_foreground.png"))
                            .readBytes()
                    }
                )
            )

            assertTrue(
                "APK must be signed (v1 entries present)",
                names.any { it.startsWith("META-INF/") && it.endsWith(".SF") } &&
                    names.any { it.startsWith("META-INF/") && (it.endsWith(".RSA") || it.endsWith(".EC")) }
            )
        }
    }

    @Test
    fun renameOnlyCloneStaysLeanAndStillRenamesThePackage() = runBlocking {
        val state = AppModifierEditState(
            newAppName = "Renamed",
            newPackageName = "com.webtoapp.appmodifier.clone2"
        )

        val result = AppCloner(context).buildCloneApk(state.toConfig(cloneSource()))
        assertTrue("clone failed: $result", result is AppModifyResult.CloneSuccess)

        ZipFile((result as AppModifyResult.CloneSuccess).apkPath).use { zip ->
            val names = zip.entries().toList().map { it.name }
            assertEquals(null, zip.getEntry("assets/clone_config.json"))
            assertFalse(
                "runtime DEX must not be injected when no enhancement is configured",
                names.filter { it.matches(Regex("^classes\\d*\\.dex$")) }.any { name ->
                    zip.getInputStream(zip.getEntry(name)).readBytes().contentEquals(cloneHostDexBytes())
                }
            )
            val manifestText = String(
                zip.getInputStream(zip.getEntry("AndroidManifest.xml")).readBytes(),
                Charsets.UTF_16LE
            )
            assertTrue(manifestText.contains("com.webtoapp.appmodifier.clone2"))
        }
    }
}
