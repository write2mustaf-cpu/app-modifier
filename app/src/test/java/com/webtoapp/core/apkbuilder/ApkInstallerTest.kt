package com.webtoapp.core.apkbuilder

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import androidx.core.content.FileProvider
import android.content.Intent
import android.content.pm.ResolveInfo
import org.junit.Assert.assertEquals
import org.robolectric.Shadows.shadowOf
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ApkInstallerTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @org.junit.Before
    fun resetFileProviderCache() {
        val field = FileProvider::class.java.getDeclaredField("sCache")
        field.isAccessible = true
        (field.get(null) as? MutableMap<*, *>)?.clear()
    }

    private fun apkFile(name: String = "clone.apk", bytes: ByteArray? = null): File {
        val dir = File(context.cacheDir, "clone_temp").apply { mkdirs() }
        val file = File(dir, name)
        file.writeBytes(bytes ?: zipBytes())
        return file
    }

    private fun zipBytes(): ByteArray {
        val buffer = java.io.ByteArrayOutputStream()
        ZipOutputStream(buffer).use { zip ->
            zip.putNextEntry(ZipEntry("AndroidManifest.xml"))
            zip.write(ByteArray(16))
            zip.closeEntry()
        }
        return buffer.toByteArray()
    }

    @Test
    fun missingFileIsReportedPrecisely() {
        val result = ApkInstaller.validate(context, File(context.cacheDir, "nope.apk"))
        assertEquals(ApkInstaller.Result.FileMissing, result)
    }

    @Test
    fun emptyFileIsReportedPrecisely() {
        val file = apkFile("empty.apk", ByteArray(0))
        assertEquals(ApkInstaller.Result.FileEmpty, ApkInstaller.validate(context, file))
    }

    @Test
    fun nonZipPayloadIsReportedAsCorrupt() {
        val file = apkFile("text.apk", "not an apk at all".toByteArray())
        assertEquals(ApkInstaller.Result.CorruptApk, ApkInstaller.validate(context, file))
    }

    @Test
    fun zipWithoutManifestIsReportedAsCorrupt() {
        val file = apkFile()
        assertEquals(ApkInstaller.Result.CorruptApk, ApkInstaller.validate(context, file))
    }

    @Test
    fun fileProviderServesCloneTempApk() {
        val file = apkFile()
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

        assertNotNull(uri)
        assertEquals("content", uri.scheme)
        assertTrue(uri.toString().startsWith("content://${context.packageName}.fileprovider/"))
        val stream = context.contentResolver.openInputStream(uri)
        assertNotNull("FileProvider must serve the APK bytes", stream)
        val size = stream!!.use { it.readBytes().size }
        assertEquals(file.length().toInt(), size)
    }

    @Test
    fun installStopsAtValidationInsteadOfThrowing() {
        val file = apkFile("text2.apk", "garbage".toByteArray())
        val result = ApkInstaller.install(context, file)
        assertEquals(ApkInstaller.Result.CorruptApk, result)
    }

    @Test
    fun validatedApkStillStopsWhenInstallPermissionIsMissing() {
        val file = apkFile()
        val result = ApkInstaller.installWith(context, file) { ApkInstaller.Result.Launched }

        if (ApkInstaller.canInstallFromThisApp(context)) {
            assertTrue(
                "expected installer handling, got $result",
                result == ApkInstaller.Result.Launched ||
                    result == ApkInstaller.Result.NoInstaller ||
                    result is ApkInstaller.Result.Failed
            )
        } else {
            assertEquals(ApkInstaller.Result.PermissionDenied, result)
        }
    }

    @Test
    fun installNeverLaunchesBeforeValidationSucceeds() {
        val file = apkFile("late.apk", "broken".toByteArray())
        var validatorCalls = 0
        val result = ApkInstaller.installWith(context, file) {
            validatorCalls++
            ApkInstaller.Result.CorruptApk
        }
        assertEquals(1, validatorCalls)
        assertEquals(ApkInstaller.Result.CorruptApk, result)
        assertFalse(result == ApkInstaller.Result.Launched)
    }

    @Test
    fun installerIntentCarriesContentUriGrantFlagAndApkMime() {
        val file = apkFile()
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val packageManager = context.packageManager
        shadowOf(packageManager).setCanRequestPackageInstalls(true)
        @Suppress("DEPRECATION")
        val probe = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
        }
        val resolveInfo = ResolveInfo().apply {
            activityInfo = android.content.pm.ActivityInfo().apply {
                packageName = "com.android.packageinstaller"
                name = "com.android.packageinstaller.PackageInstallerActivity"
            }
        }
        shadowOf(packageManager).addResolveInfoForIntent(probe, resolveInfo)

        val result = ApkInstaller.installWith(context, file) { ApkInstaller.Result.Launched }
        assertEquals(ApkInstaller.Result.Launched, result)

        val started = shadowOf(context as android.app.Application).nextStartedActivity
        assertNotNull("installer intent must be started", started)
        assertEquals(Intent.ACTION_VIEW, started.action)
        assertEquals("content", started.data?.scheme)
        assertEquals("application/vnd.android.package-archive", started.type)
        assertTrue(started.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        assertTrue(started.flags and Intent.FLAG_ACTIVITY_NEW_TASK != 0)
        assertNotNull(started.clipData)
    }

    @Test
    fun failureMessagesAreDistinctPerReason() {
        val messages = listOf(
            ApkInstaller.Result.FileMissing,
            ApkInstaller.Result.FileEmpty,
            ApkInstaller.Result.FileUnreadable,
            ApkInstaller.Result.CorruptApk,
            ApkInstaller.Result.PermissionDenied,
            ApkInstaller.Result.NoInstaller
        ).map { com.webtoapp.ui.screens.installFailureMessage(it) }

        assertEquals(messages.size, messages.toSet().size)
        assertTrue(messages.none { it.isBlank() })
    }
}
