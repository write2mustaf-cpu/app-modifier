package com.webtoapp.util

import android.content.Context
import android.net.Uri
import com.webtoapp.core.logging.AppLogger
import java.io.File
import java.util.UUID

object PayloadStorage {

    private const val TAG = "PayloadStorage"
    private const val PAYLOAD_DIR = "payloads"
    private const val BUFFER_SIZE = 8192

    fun saveFromUri(context: Context, uri: Uri, extension: String = "html"): String? {
        return try {
            val dir = File(context.filesDir, PAYLOAD_DIR).apply { mkdirs() }
            val target = File(dir, "payload_${UUID.randomUUID()}.$extension")
            context.contentResolver.openInputStream(uri)?.use { input ->
                target.outputStream().buffered(BUFFER_SIZE).use { output ->
                    input.copyTo(output, BUFFER_SIZE)
                }
            } ?: return null
            target.absolutePath
        } catch (error: Exception) {
            AppLogger.e(TAG, "Operation failed", error)
            null
        }
    }
}
