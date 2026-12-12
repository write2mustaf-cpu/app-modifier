package com.webtoapp.core.appmodifier

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CloneManifestRewriterTest {

    private val aliasManifest: ByteArray =
        javaClass.getResourceAsStream("/alias-launcher-manifest.bin")!!.readBytes()
    private val sourceManifest: ByteArray =
        javaClass.getResourceAsStream("/source-manifest.bin")!!.readBytes()

    private fun rewrite(bytes: ByteArray, pkg: String = "com.example.aliasapp") =
        CloneManifestRewriter().rewrite(bytes, pkg, "$pkg.clone1")

    @Test
    fun activityAliasLauncherResolvesToItsTargetActivity() {
        assertEquals("com.example.aliasapp.RealMain", rewrite(aliasManifest).originalLauncherActivity)
    }

    @Test
    fun aliasTargetActivityIsExpandedToTheOriginalPackage() {
        val manifest = ManifestReader(rewrite(aliasManifest).axmlData)
        val alias = manifest.elements("activity-alias").single()

        assertEquals("com.example.aliasapp.RealMain", alias.attributes["targetActivity"])
    }

    @Test
    fun cloneLauncherBecomesTheOnlyLauncherEntry() {
        val manifest = ManifestReader(rewrite(sourceManifest, "com.webtoapp.appmodifier").axmlData)
        val launchers = manifest.launcherActivities()

        assertEquals("exactly one activity may own MAIN/LAUNCHER: $launchers", 1, launchers.size)
        assertEquals("com.webtoapp.clone.CloneLauncherActivity", launchers.single())
    }

    @Test
    fun cloneLauncherSurvivesConfigurationChanges() {
        val manifest = ManifestReader(rewrite(sourceManifest, "com.webtoapp.appmodifier").axmlData)
        val launcher = manifest.elements("activity")
            .first { it.attributes["name"] == "com.webtoapp.clone.CloneLauncherActivity" }

        assertTrue(
            "the clone launcher must handle rotation itself, otherwise the splash restarts: ${launcher.attributes}",
            launcher.attributeIds.contains(0x0101001f)
        )
    }

    @Test
    fun originalLauncherIsResolvedFromTheRealManifest() {
        assertEquals(
            "com.webtoapp.ui.MainActivity",
            rewrite(sourceManifest, "com.webtoapp.appmodifier").originalLauncherActivity
        )
    }

    @Test
    fun providerAuthorityIsRenamedExactlyOnce() {
        val manifest = ManifestReader(rewrite(sourceManifest, "com.webtoapp.appmodifier").axmlData)
        val authorities = manifest.elements("provider")
            .mapNotNull { it.attributes["authorities"] }

        assertTrue("com.webtoapp.appmodifier.clone1.fileprovider" in authorities)
        assertTrue("com.webtoapp.appmodifier.clone1.androidx-startup" in authorities)
        assertTrue(
            "the package must never be substituted twice: $authorities",
            authorities.none { it.contains(".clone1.clone1") }
        )
    }

    @Test
    fun rewrittenManifestKeepsAValidHeaderAndRenamedPackage() {
        val output = rewrite(sourceManifest, "com.webtoapp.appmodifier").axmlData
        val manifest = ManifestReader(output)

        assertEquals(0x00080003, readInt(output, 0))
        assertEquals(output.size, readInt(output, 4))
        assertEquals("com.webtoapp.appmodifier.clone1", manifest.attributes("manifest")["package"])
    }

    private fun readInt(bytes: ByteArray, offset: Int): Int =
        (bytes[offset].toInt() and 0xFF) or
            ((bytes[offset + 1].toInt() and 0xFF) shl 8) or
            ((bytes[offset + 2].toInt() and 0xFF) shl 16) or
            ((bytes[offset + 3].toInt() and 0xFF) shl 24)

    private class Element(
        val name: String,
        val attributes: Map<String, String>,
        val children: List<Element>,
        val attributeIds: Set<Int> = emptySet(),
        val attributeIdOrder: List<Int> = emptyList(),
        val typedValues: Map<String, Pair<Int, Int>> = emptyMap()
    )

    private class ManifestReader(private val data: ByteArray) {

        private val strings = readStrings()
        private val resourceIds = readResourceIds()
        private val roots = readChunks()

        fun elements(name: String): List<Element> {
            val found = mutableListOf<Element>()
            fun walk(element: Element) {
                if (element.name == name) found.add(element)
                element.children.forEach(::walk)
            }
            roots.forEach(::walk)
            return found
        }

        fun attributes(name: String): Map<String, String> = elements(name).first().attributes

        fun launcherActivities(): List<String> {
            val result = mutableListOf<String>()
            fun walk(element: Element) {
                if (element.name == "activity" || element.name == "activity-alias") {
                    val hasLauncher = element.children.any { filter ->
                        filter.name == "intent-filter" &&
                            filter.children.any { it.name == "action" && it.attributes["name"] == ACTION_MAIN } &&
                            filter.children.any {
                                it.name == "category" && it.attributes["name"] == CATEGORY_LAUNCHER
                            }
                    }
                    if (hasLauncher) element.attributes["name"]?.let(result::add)
                }
                element.children.forEach(::walk)
            }
            roots.forEach(::walk)
            return result
        }

        private fun readStrings(): List<String> {
            val headerSize = readShort(10)
            val count = readInt(16)
            val flags = readInt(24)
            val stringsStart = readInt(28)
            val offsetsStart = 8 + headerSize
            val dataStart = 8 + stringsStart
            val utf8 = flags and 0x100 != 0
            return (0 until count).map { index ->
                val offset = dataStart + readInt(offsetsStart + index * 4)
                if (utf8) readUtf8(offset) else readUtf16(offset)
            }
        }

        private fun readResourceIds(): List<Int> {
            var cursor = 8
            while (cursor + 8 <= data.size) {
                val type = readShort(cursor)
                val size = readInt(cursor + 4)
                if (size <= 0) break
                if (type == 0x0180) {
                    val headerSize = readShort(cursor + 2)
                    val count = (size - headerSize) / 4
                    return (0 until count).map { readInt(cursor + headerSize + it * 4) }
                }
                cursor += size
            }
            return emptyList()
        }

        private fun readUtf8(offset: Int): String {
            var cursor = offset
            while (data[cursor].toInt() != 0) cursor++
            cursor++
            var length = data[cursor].toInt() and 0xFF
            cursor++
            if (length and 0x80 != 0) {
                length = ((length and 0x7F) shl 8) or (data[cursor].toInt() and 0xFF)
                cursor++
            }
            return String(data, cursor, length, Charsets.UTF_8)
        }

        private fun readUtf16(offset: Int): String {
            var cursor = offset
            var length = readShort(cursor)
            cursor += 2
            if (length and 0x8000 != 0) {
                length = ((length and 0x7FFF) shl 16) or readShort(cursor)
                cursor += 2
            }
            return String(data, cursor, length * 2, Charsets.UTF_16LE)
        }

        private fun readChunks(): List<Element> {
            val roots = mutableListOf<Element>()
            val stack = mutableListOf<MutableList<Element>>()
            val pending = mutableListOf<PendingElement>()
            var cursor = 8
            while (cursor + 8 <= data.size) {
                val type = readShort(cursor)
                val size = readInt(cursor + 4)
                if (size <= 0) break
                if (type == 0x0102) {
                    val name = strings[readInt(cursor + 20)]
                    val attributeStart = readShort(cursor + 24)
                    val attributeSize = readShort(cursor + 26)
                    val attributeCount = readShort(cursor + 28)
                    val attributes = mutableMapOf<String, String>()
                    val attributeIds = mutableSetOf<Int>()
                    val attributeIdOrder = mutableListOf<Int>()
                    val typedValues = mutableMapOf<String, Pair<Int, Int>>()
                    for (index in 0 until attributeCount) {
                        val offset = cursor + 16 + attributeStart + index * attributeSize
                        val nameIndex = readInt(offset + 4)
                        val attributeName = if (readInt(offset) == -1) {
                            strings.getOrNull(nameIndex)
                        } else {
                            ANDROID_ATTRIBUTES[resourceIds.getOrNull(nameIndex)]
                        }
                        resourceIds.getOrNull(nameIndex)?.let {
                            attributeIds.add(it)
                            attributeIdOrder.add(it)
                        }
                        val valueType = data[offset + 15].toInt() and 0xFF
                        val valueData = readInt(offset + 16)
                        if (attributeName != null && valueType == 0x03) {
                            attributes[attributeName] = strings[valueData]
                        } else if (attributeName != null) {
                            typedValues[attributeName] = valueType to valueData
                        }
                    }
                    pending.add(PendingElement(name, attributes, attributeIds, attributeIdOrder, typedValues))
                    stack.add(mutableListOf())
                } else if (type == 0x0103 && pending.isNotEmpty()) {
                    val pendingElement = pending.removeAt(pending.size - 1)
                    val children = stack.removeAt(stack.size - 1)
                    val element = Element(
                        pendingElement.name,
                        pendingElement.attributes,
                        children,
                        pendingElement.attributeIds,
                        pendingElement.attributeIdOrder,
                        pendingElement.typedValues
                    )
                    if (stack.isEmpty()) roots.add(element) else stack.last().add(element)
                }
                cursor += size
            }
            return roots
        }

        private class PendingElement(
            val name: String,
            val attributes: MutableMap<String, String>,
            val attributeIds: MutableSet<Int>,
            val attributeIdOrder: MutableList<Int>,
            val typedValues: MutableMap<String, Pair<Int, Int>>
        )

        private fun readShort(offset: Int): Int =
            (data[offset].toInt() and 0xFF) or ((data[offset + 1].toInt() and 0xFF) shl 8)

        private fun readInt(offset: Int): Int =
            (data[offset].toInt() and 0xFF) or
                ((data[offset + 1].toInt() and 0xFF) shl 8) or
                ((data[offset + 2].toInt() and 0xFF) shl 16) or
                ((data[offset + 3].toInt() and 0xFF) shl 24)
    }

    private companion object {
        const val ACTION_MAIN = "android.intent.action.MAIN"
        const val CAPTURE_ACTIVITY = "com.webtoapp.clone.modder.ModderCaptureActivity"
        const val CAPTURE_SERVICE = "com.webtoapp.clone.modder.ModderRecordService"
        const val CATEGORY_LAUNCHER = "android.intent.category.LAUNCHER"
        val ANDROID_ATTRIBUTES = mapOf(
            0x01010001 to "label",
            0x01010002 to "icon",
            0x01010003 to "name",
            0x01010000 to "theme",
            0x01010010 to "exported",
            0x01010018 to "authorities",
            0x01010202 to "targetActivity",
            0x0101001f to "configChanges",
            0x01010599 to "foregroundServiceType"
        )
    }

    @Test
    fun screenCaptureIsNotDeclaredUnlessTheSpecAsksForIt() {
        val manifest = ManifestReader(rewrite(sourceManifest, "com.webtoapp.appmodifier").axmlData)

        assertTrue(
            "screen capture components must stay out of clones that never record",
            manifest.elements("service").none { it.attributes["name"] == CAPTURE_SERVICE }
        )
        assertTrue(
            manifest.elements("activity").none { it.attributes["name"] == CAPTURE_ACTIVITY }
        )
    }

    @Test
    fun screenCaptureDeclaresTheConsentActivityAndTheRecordingService() {
        val manifest = ManifestReader(
            CloneManifestRewriter().rewrite(
                sourceManifest,
                "com.webtoapp.appmodifier",
                "com.webtoapp.appmodifier.clone1",
                injectScreenCapture = true
            ).axmlData
        )

        val activity = manifest.elements("activity").single { it.attributes["name"] == CAPTURE_ACTIVITY }
        val service = manifest.elements("service").single { it.attributes["name"] == CAPTURE_SERVICE }

        assertEquals(
            "another app must not be able to open the consent screen",
            0x12 to 0,
            activity.typedValues["exported"]
        )
        assertEquals(
            "another app must not be able to start the recorder",
            0x12 to 0,
            service.typedValues["exported"]
        )
        assertEquals(0x10 to 0x20, service.typedValues["foregroundServiceType"])
    }

    @Test
    fun injectedAttributesKeepResourceIdsAscending() {
        val manifest = ManifestReader(
            CloneManifestRewriter().rewrite(
                sourceManifest,
                "com.webtoapp.appmodifier",
                "com.webtoapp.appmodifier.clone1",
                injectScreenCapture = true
            ).axmlData
        )

        val service = manifest.elements("service").single { it.attributes["name"] == CAPTURE_SERVICE }

        assertEquals(
            "PackageParser rejects a manifest whose attributes are out of resource-id order: ${service.attributeIdOrder}",
            service.attributeIdOrder.sorted(),
            service.attributeIdOrder
        )
        assertEquals(3, service.attributeIdOrder.size)
    }

    @Test
    fun theInjectionRouterProviderCarriesItsOwnAuthorities() {
        val manifest = ManifestReader(
            CloneManifestRewriter().rewrite(
                sourceManifest,
                "com.webtoapp.appmodifier",
                "com.webtoapp.appmodifier.clone1",
                injectActivityRouter = true
            ).axmlData
        )
        val provider = manifest.elements("provider")
            .first { it.attributes["name"] == "com.webtoapp.clone.CloneProcessProvider" }

        assertEquals(
            "com.webtoapp.appmodifier.clone1.clone.router",
            provider.attributes["authorities"]
        )
    }

    @Test
    fun theRouterProviderAttributesAreSortedByResourceId() {
        val manifest = ManifestReader(
            CloneManifestRewriter().rewrite(
                sourceManifest,
                "com.webtoapp.appmodifier",
                "com.webtoapp.appmodifier.clone1",
                injectActivityRouter = true
            ).axmlData
        )
        val provider = manifest.elements("provider")
            .first { it.attributes["name"] == "com.webtoapp.clone.CloneProcessProvider" }

        assertEquals(
            "PackageParser rejects an out-of-order attribute table: ${provider.attributeIdOrder}",
            provider.attributeIdOrder.sorted(),
            provider.attributeIdOrder
        )
    }

    @Test
    fun theRouterProviderIsNotInjectedWhenTheFeatureIsOff() {
        val manifest = ManifestReader(rewrite(sourceManifest, "com.webtoapp.appmodifier").axmlData)

        assertTrue(
            manifest.elements("provider")
                .none { it.attributes["name"] == "com.webtoapp.clone.CloneProcessProvider" }
        )
    }

    @Test
    fun theRouterProviderIsInjectedOnlyOnce() {
        val once = CloneManifestRewriter().rewrite(
            sourceManifest,
            "com.webtoapp.appmodifier",
            "com.webtoapp.appmodifier.clone1",
            injectActivityRouter = true
        ).axmlData
        val twice = CloneManifestRewriter().rewrite(
            once,
            "com.webtoapp.appmodifier",
            "com.webtoapp.appmodifier.clone1",
            injectActivityRouter = true
        ).axmlData

        val providers = ManifestReader(twice).elements("provider")
            .count { it.attributes["name"] == "com.webtoapp.clone.CloneProcessProvider" }
        assertEquals(1, providers)
    }

    @Test
    fun requiredPermissionIsInjectedIntoTheManifest() {
        val manifest = ManifestReader(
            CloneManifestRewriter().rewrite(
                sourceManifest,
                "com.webtoapp.appmodifier",
                "com.webtoapp.appmodifier.clone1",
                listOf("android.permission.INTERNET")
            ).axmlData
        )
        val permissions = manifest.elements("uses-permission")
            .mapNotNull { it.attributes["name"] }
        assertEquals(
            "INTERNET must appear exactly once: $permissions",
            1,
            permissions.count { it == "android.permission.INTERNET" }
        )
    }

    @Test
    fun injectingAnAlreadyDeclaredPermissionDoesNotDuplicateIt() {
        val once = CloneManifestRewriter().rewrite(
            sourceManifest,
            "com.webtoapp.appmodifier",
            "com.webtoapp.appmodifier.clone1",
            listOf("android.permission.INTERNET")
        ).axmlData
        val twice = CloneManifestRewriter().rewrite(
            once,
            "com.webtoapp.appmodifier",
            "com.webtoapp.appmodifier.clone2",
            listOf("android.permission.INTERNET")
        ).axmlData
        val permissions = ManifestReader(twice).elements("uses-permission")
            .mapNotNull { it.attributes["name"] }
        assertEquals(1, permissions.count { it == "android.permission.INTERNET" })
    }

    @Test
    fun permissionIsAddedToAManifestThatNeverDeclaredIt() {
        val before = ManifestReader(aliasManifest).elements("uses-permission")
            .mapNotNull { it.attributes["name"] }
        assertTrue(
            "the alias fixture must not declare INTERNET, otherwise this test proves nothing: $before",
            "android.permission.INTERNET" !in before
        )

        val after = ManifestReader(
            CloneManifestRewriter().rewrite(
                aliasManifest,
                "com.example.aliasapp",
                "com.example.aliasapp.clone1",
                listOf("android.permission.INTERNET")
            ).axmlData
        ).elements("uses-permission").mapNotNull { it.attributes["name"] }

        assertEquals(listOf("android.permission.INTERNET"), after)
    }

    @Test
    fun floatingOverlayInjectsItsServiceAndPanelActivity() {
        val manifest = ManifestReader(
            CloneManifestRewriter().rewrite(
                sourceManifest,
                "com.webtoapp.appmodifier",
                "com.webtoapp.appmodifier.clone1",
                listOf("android.permission.SYSTEM_ALERT_WINDOW"),
                injectFloatingOverlay = true
            ).axmlData
        )

        val services = manifest.elements("service").mapNotNull { it.attributes["name"] }
        assertTrue(
            "the bubble service must be declared: $services",
            "com.webtoapp.clone.CloneOverlayService" in services
        )

        val activities = manifest.elements("activity").mapNotNull { it.attributes["name"] }
        assertTrue(
            "the payload panel must be declared: $activities",
            "com.webtoapp.clone.ClonePanelActivity" in activities
        )

        val permissions = manifest.elements("uses-permission").mapNotNull { it.attributes["name"] }
        assertTrue("android.permission.SYSTEM_ALERT_WINDOW" in permissions)
    }

    @Test
    fun overlayComponentsStayOutWhenTheFeatureIsOff() {
        val manifest = ManifestReader(rewrite(sourceManifest, "com.webtoapp.appmodifier").axmlData)
        val services = manifest.elements("service").mapNotNull { it.attributes["name"] }
        assertTrue(
            "no bubble service without the feature: $services",
            "com.webtoapp.clone.CloneOverlayService" !in services
        )
    }
}
