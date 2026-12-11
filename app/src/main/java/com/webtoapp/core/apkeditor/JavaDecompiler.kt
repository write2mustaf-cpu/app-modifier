package com.webtoapp.core.apkeditor

import com.webtoapp.core.logging.AppLogger
import jadx.api.JadxArgs
import jadx.api.JadxDecompiler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class JavaDecompiler {

    private companion object {
        const val TAG = "JavaDecompiler"
    }

    private var cachedFile: File? = null
    private var cached: JadxDecompiler? = null

    suspend fun classNames(input: File): List<String> = withContext(Dispatchers.IO) {
        try {
            val decompiler = obtain(input)
            decompiler.classes.map { it.fullName }.sorted()
        } catch (e: Exception) {
            AppLogger.e(TAG, "cannot list classes", e)
            throw ApkSourceException(e.message ?: "cannot read classes")
        }
    }

    suspend fun decompile(input: File, className: String): String = withContext(Dispatchers.IO) {
        try {
            val decompiler = obtain(input)
            val clazz = decompiler.searchJavaClassByOrigFullName(className)
                ?: throw ApkSourceException("class not found: $className")
            clazz.decompile()
            clazz.code ?: ""
        } catch (e: ApkSourceException) {
            throw e
        } catch (e: Exception) {
            AppLogger.e(TAG, "decompile failed for $className", e)
            throw ApkSourceException(e.message ?: "decompile failed")
        }
    }

    private fun obtain(input: File): JadxDecompiler {
        DesktopJvmProperties.apply()
        val current = cached
        if (current != null && cachedFile == input) return current
        close()
        val args = JadxArgs().apply {
            setInputFile(input)
            isShowInconsistentCode = false
            isUseImports = true
            isSkipResources = true
        }
        val decompiler = JadxDecompiler(args)
        decompiler.load()
        cached = decompiler
        cachedFile = input
        return decompiler
    }

    fun close() {
        runCatching { cached?.close() }
        cached = null
        cachedFile = null
    }
}
