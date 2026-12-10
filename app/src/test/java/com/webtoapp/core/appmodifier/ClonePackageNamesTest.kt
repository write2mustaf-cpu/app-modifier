package com.webtoapp.core.appmodifier

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClonePackageNamesTest {

    @Test
    fun generatedNamesAreValidAndDistinct() {
        val first = ClonePackageNames.generate("com.example.app")
        val second = ClonePackageNames.generate("com.example.app")

        assertTrue(first, ClonePackageNames.isValid(first))
        assertTrue(second, ClonePackageNames.isValid(second))
        assertNotEquals(first, second)
    }

    @Test
    fun generatedNameNeverReusesTheOriginalPackage() {
        val original = "c.abcdef"
        repeat(50) {
            assertNotEquals(original, ClonePackageNames.generate(original))
        }
    }

    @Test
    fun reservedPrefixesAreRejected() {
        assertFalse(ClonePackageNames.isValid("android"))
        assertFalse(ClonePackageNames.isValid("android.app"))
        assertFalse(ClonePackageNames.isValid("com.android.settings"))
    }

    @Test
    fun malformedNamesAreRejected() {
        assertFalse(ClonePackageNames.isValid(""))
        assertFalse(ClonePackageNames.isValid("no-dots"))
        assertFalse(ClonePackageNames.isValid(".leading"))
        assertFalse(ClonePackageNames.isValid("trailing."))
        assertFalse(ClonePackageNames.isValid("double..dot"))
        assertFalse(ClonePackageNames.isValid("1numeric.start"))
        assertFalse(ClonePackageNames.isValid("a".repeat(201)))
    }

    @Test
    fun regularNamesAreAccepted() {
        assertTrue(ClonePackageNames.isValid("com.example.clone"))
        assertTrue(ClonePackageNames.isValid("c.x1y2z3"))
    }
}
