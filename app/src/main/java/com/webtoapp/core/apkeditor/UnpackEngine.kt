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

        prepareProcessEnvironment(projectDir)
        try {
            val config = buildConfig(projectDir, mode)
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
                    ApkDecoder(config, ExtFile(source.baseApk)).decode(workDir)
                } finally {
                    poller.cancel()
                }
            }
        } catch (e: CancellationException) {
            workDir.deleteRecursively()
            throw e
        } catch (e: Throwable) {
            AppLogger.e(TAG, "unpack failed", e)
            workDir.deleteRecursively()
            throw ApkSourceException(describe(e))
        }

        source.apkFiles.drop(1).forEachIndexed { index, split ->
            onProgress(UnpackProgress(94, "splits", index))
            val splitDir = File(projectDir, "splits/${split.nameWithoutExtension}")
            splitDir.mkdirs()
            runCatching {
                val splitConfig = buildConfig(projectDir, UnpackMode.RESOURCES_ONLY)
                ApkDecoder(splitConfig, ExtFile(split)).decode(splitDir)
            }.onFailure { AppLogger.w(TAG, "split decode failed for ${split.name}", it) }
        }

        val total = countFiles(workDir)
        onProgress(UnpackProgress(100, "done", total))
        workDir
    }

    private fun buildConfig(projectDir: File, mode: UnpackMode): Config {
        val config = Config.getDefaultConfig()
        config.frameworkDirectory = frameworkDirectory(projectDir).absolutePath
        config.useAapt2 = false
        config.forceDeleteFramework = false
        config.decodeResources = Config.DECODE_RESOURCES_FULL
        config.decodeSources = if (mode == UnpackMode.FULL) {
            Config.DECODE_SOURCES_SMALI
        } else {
            Config.DECODE_SOURCES_NONE
        }
        config.decodeAssets = Config.DECODE_ASSETS_FULL
        config.decodeResolveMode = Config.DECODE_RES_RESOLVE_RETAIN
        return config
    }

    private fun prepareProcessEnvironment(projectDir: File) {
        val sandbox = File(projectDir, "tmp").apply { mkdirs() }
        runCatching {
            System.setProperty("user.home", projectDir.absolutePath)
            System.setProperty("java.io.tmpdir", sandbox.absolutePath)
        }
    }

    private fun describe(error: Throwable): String {
        val head = "${error.javaClass.simpleName}: ${error.message ?: ""}".trim()
        val cause = error.cause
        return if (cause != null) "$head (${cause.javaClass.simpleName}: ${cause.message ?: ""})" else head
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
