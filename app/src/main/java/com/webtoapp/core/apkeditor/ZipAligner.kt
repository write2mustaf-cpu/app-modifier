package com.webtoapp.core.apkeditor

import java.io.File
import java.io.FilterOutputStream
import java.io.OutputStream
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

object ZipAligner {

    private const val ALIGNMENT_EXTRA_ID_LOW = 0xD9
    private const val ALIGNMENT_EXTRA_ID_HIGH = 0x35
    private const val EXTRA_HEADER_SIZE = 6

    private class CountingStream(out: OutputStream) : FilterOutputStream(out) {
        var count: Long = 0
            private set

        override fun write(b: Int) {
            out.write(b)
            count++
        }

        override fun write(buffer: ByteArray, offset: Int, length: Int) {
            out.write(buffer, offset, length)
            count += length
        }
    }

    fun align(input: File, output: File, alignment: Int = 4, pageAlignment: Int = 4096): Boolean {
        ZipFile(input).use { zip ->
            val fileStream = output.outputStream()
            val counting = CountingStream(fileStream)
            ZipOutputStream(counting).use { zipOut ->
                for (entry in zip.entries()) {
                    if (entry.isDirectory) {
                        zipOut.putNextEntry(ZipEntry(entry.name).apply { time = entry.time })
                        zipOut.closeEntry()
                        continue
                    }
                    val data = zip.getInputStream(entry).use { it.readBytes() }
                    val stored = entry.method == ZipEntry.STORED
                    val target = ZipEntry(entry.name).apply {
                        method = if (stored) ZipEntry.STORED else ZipEntry.DEFLATED
                        time = entry.time
                        if (stored) {
                            size = data.size.toLong()
                            compressedSize = data.size.toLong()
                            crc = CRC32().apply { update(data) }.value
                        }
                    }
                    val align = if (entry.name.endsWith(".so")) pageAlignment else alignment
                    val nameBytes = entry.name.toByteArray(Charsets.UTF_8).size
                    val dataOffset = counting.count + 30 + nameBytes
                    val extra = alignmentExtra(dataOffset, align)
                    if (extra != null) target.extra = extra
                    zipOut.putNextEntry(target)
                    zipOut.write(data)
                    zipOut.closeEntry()
                }
            }
            counting.flush()
        }
        return true
    }

    private fun alignmentExtra(dataOffset: Long, alignment: Int): ByteArray? {
        val remainder = (dataOffset % alignment).toInt()
        if (remainder == 0) return null
        var extraTotal = alignment - remainder
        while (extraTotal < EXTRA_HEADER_SIZE) extraTotal += alignment
        val padding = extraTotal - EXTRA_HEADER_SIZE
        val extra = ByteArray(extraTotal)
        extra[0] = ALIGNMENT_EXTRA_ID_LOW.toByte()
        extra[1] = ALIGNMENT_EXTRA_ID_HIGH.toByte()
        extra[2] = (extraTotal - 4).toByte()
        extra[3] = ((extraTotal - 4) shr 8).toByte()
        extra[4] = alignment.toByte()
        extra[5] = (alignment shr 8).toByte()
        for (index in EXTRA_HEADER_SIZE until extraTotal) extra[index] = 0
        return extra
    }
}
