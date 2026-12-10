package com.webtoapp.core.apkbuilder

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.webtoapp.core.logging.AppLogger
import java.io.File
import java.io.RandomAccessFile

object ApkInstaller {

    sealed class Result {
        data object Launched : Result()
        data object FileMissing : Result()
        data object FileEmpty : Result()
        data object FileUnreadable : Result()
        data object CorruptApk : Result()
        data object PermissionDenied : Result()
        data object NoInstaller : Result()
        data class Failed(val detail: String) : Result()
    }

    private const val MIME_APK = "application/vnd.android.package-archive"

    fun canInstallFromThisApp(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            context.packageManager.canRequestPackageInstalls()

    fun openUnknownSourcesSettings(context: Context): Boolean {
        val candidates = listOf(
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ),
            Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES),
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}")
            )
        )
        for (intent in candidates) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                context.startActivity(intent)
                return true
            } catch (e: Exception) {
                AppLogger.w("ApkInstaller", "Settings intent unavailable: ${intent.action}", e)
            }
        }
        return false
    }

    fun validate(context: Context, apkFile: File): Result {
        if (!apkFile.exists() || !apkFile.isFile) return Result.FileMissing
        if (!apkFile.canRead()) return Result.FileUnreadable
        if (apkFile.length() <= 0L) return Result.FileEmpty
        val magic = ByteArray(4)
        try {
            RandomAccessFile(apkFile, "r").use { it.readFully(magic) }
        } catch (e: Exception) {
            AppLogger.e("ApkInstaller", "APK header unreadable: ${apkFile.absolutePath}", e)
            return Result.FileUnreadable
        }
        val isZip = magic[0] == 'P'.code.toByte() && magic[1] == 'K'.code.toByte() &&
            (magic[2] == 0x03.toByte() || magic[2] == 0x05.toByte() || magic[2] == 0x07.toByte())
        if (!isZip) return Result.CorruptApk
        val archive = try {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageArchiveInfo(apkFile.absolutePath, 0)
        } catch (e: Exception) {
            AppLogger.w("ApkInstaller", "APK archive inspection failed", e)
            null
        }
        if (archive == null) return Result.CorruptApk
        return Result.Launched
    }

    fun install(context: Context, apkFile: File): Result =
        installWith(context, apkFile) { validate(context, it) }

    internal fun installWith(
        context: Context,
        apkFile: File,
        validation: (File) -> Result
    ): Result {
        val validation = validation(apkFile)
        if (validation != Result.Launched) return validation
        if (!canInstallFromThisApp(context)) {
            AppLogger.i("ApkInstaller", "Install permission missing for ${context.packageName}")
            return Result.PermissionDenied
        }
        val uri = try {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
        } catch (e: Exception) {
            AppLogger.e("ApkInstaller", "FileProvider URI failed for ${apkFile.absolutePath}", e)
            return Result.Failed(e.message ?: "FileProvider")
        }
        val launched = startInstaller(context, uri, apkFile)
        if (launched == Result.Launched) return Result.Launched
        return shareAsFallback(context, uri, apkFile, launched)
    }

    fun shareApk(context: Context, apkFile: File): Boolean {
        if (validate(context, apkFile) != Result.Launched) return false
        val uri = try {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
        } catch (e: Exception) {
            AppLogger.e("ApkInstaller", "Share URI failed", e)
            return false
        }
        return shareAsFallback(context, uri, apkFile, Result.NoInstaller) == Result.Launched
    }

    private fun startInstaller(context: Context, uri: Uri, apkFile: File): Result {
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, MIME_APK)
            clipData = ClipData.newRawUri(apkFile.name, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        @Suppress("DEPRECATION")
        val legacyIntent = Intent(Intent.ACTION_INSTALL_PACKAGE).apply {
            data = uri
            putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
            putExtra(Intent.EXTRA_RETURN_RESULT, false)
            clipData = ClipData.newRawUri(apkFile.name, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        for (intent in listOf(viewIntent, legacyIntent)) {
            try {
                if (intent.resolveActivity(context.packageManager) == null) {
                    AppLogger.i("ApkInstaller", "No handler for ${intent.action}")
                    continue
                }
                context.startActivity(intent)
                return Result.Launched
            } catch (e: Exception) {
                AppLogger.w("ApkInstaller", "Installer intent failed: ${intent.action}", e)
            }
        }
        return Result.NoInstaller
    }

    private fun shareAsFallback(context: Context, uri: Uri, apkFile: File, reason: Result): Result {
        val share = Intent(Intent.ACTION_SEND).apply {
            type = MIME_APK
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newRawUri(apkFile.name, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(share, apkFile.name).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        if (chooser.resolveActivity(context.packageManager) == null) return reason
        return try {
            context.startActivity(chooser)
            Result.Launched
        } catch (e: Exception) {
            AppLogger.e("ApkInstaller", "Share fallback failed", e)
            reason
        }
    }
}
