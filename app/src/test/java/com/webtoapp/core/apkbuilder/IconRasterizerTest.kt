package com.webtoapp.core.apkbuilder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IconRasterizerTest {

    @Test
    fun opaqueColorsAreNormalizedToUppercaseRgb() {
        assertEquals("#AABBCC", IconRasterizer.normalizeIconBackgroundColor("#aabbcc"))
        assertEquals("#AABBCC", IconRasterizer.normalizeIconBackgroundColor("aabbcc"))
        assertEquals("#AABBCC", IconRasterizer.normalizeIconBackgroundColor("#FFAABBCC"))
    }

    @Test
    fun fullyTransparentColorIsPreservedAsTransparent() {
        assertEquals("#00000000", IconRasterizer.normalizeIconBackgroundColor("#00FFFFFF"))
    }

    @Test
    fun blankOrMalformedColorsReturnNull() {
        assertNull(IconRasterizer.normalizeIconBackgroundColor(null))
        assertNull(IconRasterizer.normalizeIconBackgroundColor("  "))
        assertNull(IconRasterizer.normalizeIconBackgroundColor("#12345"))
    }
}
