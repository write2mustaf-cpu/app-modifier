package com.webtoapp.core.apkbuilder

import android.graphics.Bitmap
import java.io.ByteArrayOutputStream

object IconRasterizer {

    fun createSolidBackgroundIcon(
        bitmap: Bitmap,
        size: Int,
        backgroundColor: Int? = null
    ): ByteArray {
        val output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        output.eraseColor(backgroundColor ?: deriveLauncherBackgroundColor(bitmap))

        val baos = ByteArrayOutputStream()
        output.compress(Bitmap.CompressFormat.PNG, 100, baos)
        output.recycle()
        return baos.toByteArray()
    }

    fun normalizeIconBackgroundColor(picked: String?): String? {
        if (picked.isNullOrBlank()) return null
        val digits = picked.trim().removePrefix("#")
        return when {
            digits.length == 8 && digits.take(2).equals("00", ignoreCase = true) -> "#00000000"
            digits.length == 8 -> "#${digits.takeLast(6).uppercase()}"
            digits.length == 6 -> "#${digits.uppercase()}"
            else -> null
        }
    }

    fun deriveLauncherBackgroundColor(bitmap: Bitmap): Int {
        val cols = minOf(32, bitmap.width)
        val rows = minOf(32, bitmap.height)
        val band = maxOf(1, minOf(cols, rows) / 8)

        val borderCounts = HashMap<Int, Int>()
        var borderOpaque = 0
        var borderCells = 0

        for (gy in 0 until rows) {
            val y = ((gy + 0.5f) * bitmap.height / rows).toInt().coerceIn(0, bitmap.height - 1)
            for (gx in 0 until cols) {
                val x = ((gx + 0.5f) * bitmap.width / cols).toInt().coerceIn(0, bitmap.width - 1)

                val isBorder = gx < band || gy < band || gx >= cols - band || gy >= rows - band
                if (isBorder) {
                    borderCells++
                }

                val pixel = bitmap.getPixel(x, y)
                if ((pixel ushr 24) < 128) continue
                if (isBorder) {
                    val quantized = quantizeColor(pixel)
                    borderCounts[quantized] = (borderCounts[quantized] ?: 0) + 1
                    borderOpaque++
                }
            }
        }

        if (borderOpaque * 2 >= borderCells) {
            borderCounts.maxByOrNull { it.value }?.let { return it.key }
        }
        return 0xFFFFFFFF.toInt()
    }

    private fun quantizeColor(color: Int): Int {
        val r = (color shr 16) and 0xF8
        val g = (color shr 8) and 0xF8
        val b = color and 0xF8
        return 0xFF000000.toInt() or (r shl 16) or (g shl 8) or b
    }
}
