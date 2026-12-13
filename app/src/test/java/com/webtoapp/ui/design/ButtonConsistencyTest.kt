package com.webtoapp.ui.design

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ButtonConsistencyTest {

    private val uiRoot = File("src/main/java/com/webtoapp/ui")

    private val rawButtons = listOf(
        "Button(",
        "TextButton(",
        "OutlinedButton(",
        "FilledTonalButton(",
        "ElevatedButton(",
        "IconButton("
    )

    private fun sources(): List<File> =
        uiRoot.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .filterNot { it.parentFile.name == "design" }
            .toList()

    @Test
    fun theUiTreeExists() {
        assertTrue("ui sources must be readable from the test working directory: ${uiRoot.absolutePath}", uiRoot.isDirectory)
        assertTrue(sources().size > 10)
    }

    @Test
    fun noScreenReachesPastTheDesignSystemForAButton() {
        val offenders = mutableListOf<String>()
        sources().forEach { file ->
            file.readLines().forEachIndexed { index, line ->
                val trimmed = line.trimStart()
                if (trimmed.startsWith("//")) return@forEachIndexed
                rawButtons.forEach { raw ->
                    if (trimmed.startsWith(raw)) {
                        offenders += "${file.relativeTo(uiRoot)}:${index + 1} $raw"
                    }
                }
            }
        }

        assertTrue(
            "buttons must come from WtaButton / WtaIconButton / WtaDialogActions so every screen shares " +
                "one height, padding, shape and label style. Offenders:\n" + offenders.joinToString("\n"),
            offenders.isEmpty()
        )
    }

    @Test
    fun everyButtonVariantIsReachableThroughTheDesignSystem() {
        val tokens = File("src/main/java/com/webtoapp/ui/design/WtaTokens.kt").readText()
        listOf("Primary", "Tonal", "Outlined", "Text", "Destructive").forEach { variant ->
            assertTrue("WtaButtonVariant.$variant must stay available", tokens.contains(variant))
        }
    }
}
