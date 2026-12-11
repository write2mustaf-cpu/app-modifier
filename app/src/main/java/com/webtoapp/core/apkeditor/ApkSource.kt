package com.webtoapp.core.apkeditor

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.webtoapp.core.logging.AppLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipFile

sealed class ApkSource {

    abstract val label: String

    data class LocalFile(val file: File, override val label: String = file.name) : ApkSource()

    data class Installed(
        val packageName: String,
        val appName: String,
        val baseApkFile: File,
        val splitFiles: List<File>
    ) : ApkSource() {
        override val label: String get() = appName
    }

    val apkFiles: List<File>
        get() = when (this) {
            is LocalFile -> listOf(file)
            is Installed -> listOf(baseApkFile) + splitFiles
        }

    val baseApk: File
        get() = when (this) {
            is LocalFile -> file
            is Installed -> baseApkFile
        }
}

class ApkSourceException(message: String) : IOException(message)

object ApkSourceResolver {

    private const val TAG = "ApkSourceResolver"
    const val MAX_SOURCE_BYTES = 2L * 1024 * 1024 * 1024
    private const val MAX_NESTED_APK_COUNT = 64

    suspend fun fromUri(context: Context, uri: Uri): ApkSource = withContext(Dispatchers.IO) {
        val name = queryDisplayName(context, uri) ?: "source.apk"
        val dir = File(context.cacheDir, "apk_sources").apply { mkdirs() }
        val local = File(dir, sanitizeName(name))
        if (local.exists()) local.delete()
        val written = context.contentResolver.openInputStream(uri)?.use { input ->
            local.outputStream().use { output -> copyLimited(input, output, MAX_SOURCE_BYTES) }
        } ?: throw ApkSourceException("cannot open the selected file")
        if (written <= 0L) throw ApkSourceException("the selected file is empty")
        if (isNestedPackage(local)) expandNestedPackage(context, local, name) else ApkSource.LocalFile(local, name)
    }

    suspend fun fromInstalled(context: Context, packageName: String): ApkSource = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val info = try {
            pm.getPackageInfo(packageName, 0)
        } catch (e: Exception) {
            throw ApkSourceException("package not found: $packageName")
        }
        val appInfo = info.applicationInfo ?: throw ApkSourceException("package has no application info")
        val base = File(appInfo.sourceDir)
        if (!base.exists()) throw ApkSourceException("base apk is not readable: ${base.absolutePath}")
        val splits = appInfo.splitSourceDirs?.map(::File)?.filter { it.exists() } ?: emptyList()
        val label = pm.getApplicationLabel(appInfo).toString()
        val dir = File(context.cacheDir, "apk_sources").apply { mkdirs() }
        val copy = File(dir, "${packageName}_base.apk")
        if (!copy.exists() || copy.length() != base.length()) base.copyTo(copy, overwrite = true)
        val splitCopies = splits.mapIndexed { index, split ->
            val target = File(dir, "${packageName}_split_${index}_${split.name}")
            if (!target.exists() || target.length() != split.length()) {
                runCatching { split.copyTo(target, overwrite = true) }
                    .onFailure { AppLogger.w(TAG, "cannot copy split ${split.name}", it) }
            }
            target
        }
        ApkSource.Installed(packageName, label, copy, splitCopies)
    }

    fun isNestedPackage(file: File): Boolean {
        val name = file.name.lowercase()
        val looksNested = name.endsWith(".apks") || name.endsWith(".xapk") ||
            name.endsWith(".apkm") || name.endsWith(".zip")
        if (!looksNested) return false
        return runCatching {
            ZipFile(file).use { zip -> zip.entries().asSequence().any { it.name.lowercase().endsWith(".apk") } }
        }.getOrDefault(false)
    }

    private fun expandNestedPackage(context: Context, archive: File, displayName: String): ApkSource {
        val dir = File(context.cacheDir, "apk_sources/${archive.nameWithoutExtension}").apply {
            if (exists()) deleteRecursively()
            mkdirs()
        }
        val extracted = mutableListOf<File>()
        ZipFile(archive).use { zip ->
            var count = 0
            for (entry in zip.entries()) {
                if (entry.isDirectory) continue
                if (!entry.name.lowercase().endsWith(".apk")) continue
                if (count >= MAX_NESTED_APK_COUNT) break
                val target = SafePaths.resolve(dir, entry.name.substringAfterLast('/'))
                zip.getInputStream(entry).use { input ->
                    target.outputStream().use { output -> copyLimited(input, output, MAX_SOURCE_BYTES) }
                }
                extracted += target
                count++
            }
        }
        if (extracted.isEmpty()) throw ApkSourceException("the archive contains no apk")
        val base = extracted.firstOrNull { it.name.equals("base.apk", ignoreCase = true) }
            ?: extracted.firstOrNull { it.name.contains("base", ignoreCase = true) }
            ?: extracted.maxByOrNull { it.length() }
            ?: throw ApkSourceException("cannot determine the base apk")
        return ApkSource.Installed(
            packageName = displayName.substringBeforeLast('.'),
            appName = displayName,
            baseApkFile = base,
            splitFiles = extracted.filter { it != base }
        )
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }.getOrNull()

    private fun sanitizeName(name: String): String {
        val cleaned = name.replace(Regex("[^A-Za-z0-9._-]"), "_").trim('_')
        return cleaned.ifEmpty { "source.apk" }
    }

    fun copyLimited(input: InputStream, output: OutputStream, limit: Long): Long {
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var total = 0L
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            total += read
            if (total > limit) throw ApkSourceException("the file is larger than the supported limit")
            output.write(buffer, 0, read)
        }
        return total
    }
}
