package com.webtoapp.core.apkeditor

import android.content.Context
import com.webtoapp.core.logging.AppLogger
import brut.androlib.ApkDecoder
import brut.androlib.Config
import brut.directory.ExtFile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class UnpackMode {
    FULL,
    RESOURCES_ONLY
}

data class UnpackProgress(
    val percent: Int,
    val stage: String,
    val fileCount: Int
)

class UnpackEngine(private val context: Context) {

    private companion object {
        const val TAG = "UnpackEngine"
        const val POLL_INTERVAL_MS = 250L
    }

    fun frameworkDirectory(projectDir: File): File =
        File(projectDir, "framework").apply { mkdirs() }

    suspend fun unpack(
        source: ApkSource,
        projectDir: File,
        mode: UnpackMode,
        onProgress: (UnpackProgress) -> Unit
    ): File = withContext(Dispatchers.IO) {
        val workDir = File(projectDir, "work")
        if (workDir.exists()) workDir.deleteRecursively()
        projectDir.mkdirs()
        requireFreeSpace(projectDir, source.baseApk.length() * 6 + 32L * 1024 * 1024)
        onProgress(UnpackProgress(2, "prepare", 0))

        val config = Config.getDefaultConfig().apply {
            useAapt2 = false
            frameworkDirectory = frameworkDirectory(projectDir).absolutePath
            forceDeleteFramework = false
            decodeResources = Config.DECODE_RESOURCES_FULL
            decodeSources = if (mode == UnpackMode.FULL) {
                Config.DECODE_SOURCES_SMALI
            } else {
                Config.DECODE_SOURCES_NONE
            }
            decodeAssets = Config.DECODE_ASSETS_FULL
            decodeResolveMode = Config.DECODE_RES_RESOLVE_RETAIN
        }

        try {
            coroutineScope {
                val poller = launch {
                    while (isActive) {
                        delay(POLL_INTERVAL_MS)
                        val count = countFiles(workDir)
                        val percent = (10 + (count / 12).coerceAtMost(80)).coerceAtMost(92)
                        onProgress(UnpackProgress(percent, "decode", count))
                    }
                }
                try {
                    val decoder = ApkDecoder(config, ExtFile(source.baseApk))
                    decoder.decode(workDir)
                } finally {
                    poller.cancel()
                }
            }
        } catch (e: CancellationException) {
            workDir.deleteRecursively()
            throw e
        } catch (e: Exception) {
            AppLogger.e(TAG, "unpack failed", e)
            workDir.deleteRecursively()
            throw ApkSourceException(e.message ?: e.toString())
        }

        source.apkFiles.drop(1).forEachIndexed { index, split ->
            onProgress(UnpackProgress(94, "splits", index))
            val splitDir = File(projectDir, "splits/${split.nameWithoutExtension}")
            splitDir.mkdirs()
            runCatching {
                val splitConfig = Config.getDefaultConfig().apply {
                    useAapt2 = false
                    frameworkDirectory = frameworkDirectory(projectDir).absolutePath
                    decodeResources = Config.DECODE_RESOURCES_FULL
                    decodeSources = Config.DECODE_SOURCES_NONE
                }
                ApkDecoder(splitConfig, ExtFile(split)).decode(splitDir)
            }.onFailure { AppLogger.w(TAG, "split decode failed for ${split.name}", it) }
        }

        val total = countFiles(workDir)
        onProgress(UnpackProgress(100, "done", total))
        workDir
    }

    private fun countFiles(dir: File): Int {
        var count = 0
        val stack = ArrayDeque<File>()
        stack.addLast(dir)
        while (stack.isNotEmpty()) {
            val current = stack.removeLast()
            val children = current.listFiles() ?: continue
            for (child in children) {
                if (child.isDirectory) stack.addLast(child) else count++
            }
        }
        return count
    }

    private fun requireFreeSpace(target: File, requiredBytes: Long) {
        val free = target.usableSpace
        if (free in 1 until requiredBytes) {
            throw ApkSourceException("not enough free space: need ${requiredBytes / (1024 * 1024)} MB")
        }
    }
}
