package com.webtoapp.core.apkeditor

import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class ImageInfo(
    val width: Int,
    val height: Int
)

data class HexRow(
    val offset: Long,
    val hex: String,
    val ascii: String
)

object MediaTools {

    fun imageInfo(bytes: ByteArray): ImageInfo? {
        if (!looksLikeImage(bytes)) return null
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
        if (options.outWidth <= 0 || options.outHeight <= 0) return null
        return ImageInfo(options.outWidth, options.outHeight)
    }

    private fun looksLikeImage(bytes: ByteArray): Boolean {
        if (bytes.size < 12) return false
        val png = bytes[0] == 0x89.toByte() && bytes[1] == 'P'.code.toByte()
        val jpeg = bytes[0] == 0xFF.toByte() && bytes[1] == 0xD8.toByte()
        val gif = bytes[0] == 'G'.code.toByte() && bytes[1] == 'I'.code.toByte()
        val webp = bytes.size > 12 && String(bytes, 0, 4, Charsets.US_ASCII) == "RIFF" &&
            String(bytes, 8, 4, Charsets.US_ASCII) == "WEBP"
        val bmp = bytes[0] == 'B'.code.toByte() && bytes[1] == 'M'.code.toByte()
        return png || jpeg || gif || webp || bmp
    }

    suspend fun replaceImageSameSize(root: File, relativePath: String, newBytes: ByteArray) = withContext(Dispatchers.IO) {
        val target = SafePaths.resolve(root, relativePath)
        if (!target.exists()) throw ApkSourceException("image not found: $relativePath")
        val original = imageInfo(target.readBytes()) ?: throw ApkSourceException("the original file is not a readable image")
        val replacement = imageInfo(newBytes) ?: throw ApkSourceException("the new file is not a readable image")
        if (original.width != replacement.width || original.height != replacement.height) {
            throw ApkSourceException("size mismatch: ${replacement.width}x${replacement.height} vs ${original.width}x${original.height}")
        }
        target.writeBytes(newBytes)
    }

    fun hexPage(file: File, offset: Long, rowCount: Int = 32, bytesPerRow: Int = 16): List<HexRow> {
        if (!file.exists()) return emptyList()
        val rows = mutableListOf<HexRow>()
        file.inputStream().use { input ->
            input.channel.position(offset.coerceAtLeast(0))
            val buffer = ByteArray(bytesPerRow)
            var currentOffset = offset.coerceAtLeast(0)
            repeat(rowCount) {
                val read = input.read(buffer)
                if (read <= 0) return@repeat
                val hex = (0 until read).joinToString(" ") { index -> String.format("%02X", buffer[index]) }
                val ascii = (0 until read).joinToString("") { index ->
                    val value = buffer[index].toInt() and 0xFF
                    if (value in 32..126) value.toChar().toString() else "."
                }
                rows += HexRow(currentOffset, hex, ascii)
                currentOffset += read
            }
        }
        return rows
    }
}
