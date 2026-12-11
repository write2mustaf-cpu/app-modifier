package com.webtoapp.core.appmodifier

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ButtonIconStorageTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun pngFile(size: Int): File {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(android.graphics.Color.RED)
        val file = File(context.cacheDir, "icon-$size.png")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return file
    }

    @Test
    fun aLargeIconIsShrunkAndStoredAsPng() {
        val saved = ButtonIconStorage.saveFromUri(context, Uri.fromFile(pngFile(1024)))

        assertNotNull(saved)
        val file = File(saved!!)
        assertTrue(file.isFile)
        val decoded = BitmapFactory.decodeFile(file.absolutePath)
        assertNotNull(decoded)
        assertEquals(256, maxOf(decoded.width, decoded.height))
        assertTrue("stored icon must be a png", file.readBytes().take(4).toByteArray().contentEquals(byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47)))
    }

    @Test
    fun aSmallIconKeepsItsSize() {
        val saved = ButtonIconStorage.saveFromUri(context, Uri.fromFile(pngFile(96)))

        assertNotNull(saved)
        val decoded = BitmapFactory.decodeFile(saved)
        assertEquals(96, maxOf(decoded.width, decoded.height))
    }

    @Test
    fun pickingTheSameIconTwiceReusesOneFile() {
        val first = ButtonIconStorage.saveFromUri(context, Uri.fromFile(pngFile(512)))
        val second = ButtonIconStorage.saveFromUri(context, Uri.fromFile(pngFile(512)))

        assertEquals(first, second)
    }

    @Test
    fun aMissingSourceReturnsNullInsteadOfCrashing() {
        assertNull(ButtonIconStorage.saveFromUri(context, Uri.fromFile(File(context.cacheDir, "absent.png"))))
    }
}
