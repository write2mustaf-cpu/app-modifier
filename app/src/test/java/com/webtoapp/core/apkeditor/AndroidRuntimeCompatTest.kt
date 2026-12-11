package com.webtoapp.core.apkeditor

import brut.androlib.res.decoder.Res9patchStreamDecoder
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.ByteArrayOutputStream

class AndroidRuntimeCompatTest {

    @Test
    fun archModelPropertyIsProvidedForDesktopLibraries() {
        val previous = System.getProperty("sun.arch.data.model")
        System.clearProperty("sun.arch.data.model")
        try {
            DesktopJvmProperties.apply()
            assertEquals("64", System.getProperty("sun.arch.data.model"))
        } finally {
            if (previous == null) {
                System.clearProperty("sun.arch.data.model")
            } else {
                System.setProperty("sun.arch.data.model", previous)
            }
        }
    }

    @Test
    fun ninePatchDecoderCopiesTheStreamWithoutDesktopImaging() {
        val png = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00, 0x01, 0x02)
        val out = ByteArrayOutputStream()
        Res9patchStreamDecoder().decode(png.inputStream(), out)
        assertArrayEquals(png, out.toByteArray())
    }
}
