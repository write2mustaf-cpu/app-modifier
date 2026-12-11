package com.webtoapp.core.apkeditor

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.android.apksig.ApkVerifier
import com.webtoapp.core.apkbuilder.JarSigner
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ApkEditorPipelineTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    private fun fixture(): File {
        val stream = javaClass.classLoader!!.getResourceAsStream("fixture.apk")
            ?: throw IllegalStateException("fixture.apk missing from test resources")
        val target = File(temporaryFolder.newFolder(), "fixture.apk")
        stream.use { input -> target.outputStream().use { output -> input.copyTo(output) } }
        return target
    }

    @Test
    fun unpackDecodesManifestResourcesAndSmali() = runBlocking {
        val apk = fixture()
        val projectDir = temporaryFolder.newFolder()
        val work = UnpackEngine(context).unpack(ApkSource.LocalFile(apk), projectDir, UnpackMode.FULL) { }

        assertTrue(File(work, "AndroidManifest.xml").exists())
        assertTrue(File(work, "apktool.yml").exists())
        val manifest = File(work, "AndroidManifest.xml").readText()
        assertTrue(manifest.contains("<manifest"))
        assertTrue(manifest.contains("com.example.fixture"))
        assertTrue(File(work, "res/values/strings.xml").exists())
        assertTrue(File(work, "res/values/strings.xml").readText().contains("Fixture App"))
        assertTrue(File(work, "smali").walkTopDown().any { it.name.endsWith(".smali") })
    }

    @Test
    fun resourcesOnlyModeSkipsSmali() = runBlocking {
        val apk = fixture()
        val projectDir = temporaryFolder.newFolder()
        val work = UnpackEngine(context).unpack(ApkSource.LocalFile(apk), projectDir, UnpackMode.RESOURCES_ONLY) { }
        assertTrue(File(work, "res/values/strings.xml").exists())
        val smali = File(work, "smali")
        assertTrue(!smali.exists() || smali.walkTopDown().none { it.name.endsWith(".smali") })
    }

    @Test
    fun editingStringsAndRebuildingProducesAVerifiedApk() = runBlocking {
        val apk = fixture()
        val projectDir = temporaryFolder.newFolder()
        val work = UnpackEngine(context).unpack(ApkSource.LocalFile(apk), projectDir, UnpackMode.FULL) { }

        val entries = StringsTable.read(work, "res/values/strings.xml")
        assertTrue(entries.any { it.name == "app_name" })
        StringsTable.write(
            work,
            "res/values/strings.xml",
            entries.map { if (it.name == "app_name") it.copy(value = "Rebuilt Fixture") else it }
        )
        assertTrue(File(work, "res/values/strings.xml").readText().contains("Rebuilt Fixture"))

        val signer = JarSigner(context)
        if (!signer.isReady()) {
            signer.createCustomKeystore(
                JarSigner.CertificateSpec(
                    alias = "key0",
                    password = "test1234",
                    commonName = "Apk Editor Test",
                    organization = "WebToApp",
                    country = "SY"
                )
            )
        }

        val result = BuildEngine(context, signer).build(
            workDir = work,
            frameworkDir = File(projectDir, "framework"),
            outDir = File(projectDir, "out"),
            baseName = "fixture",
            targetSdk = 30,
            minSdk = 26,
            sign = true,
            onProgress = { _, _ -> }
        )

        assertTrue("build failed: ${result.message}\n${result.log}", result.success)
        val built = result.apk
        assertNotNull(built)
        assertTrue(built!!.length() > 0)

        val verification = ApkVerifier.Builder(built).build().verify()
        assertTrue("apk is not verified", verification.isVerified)

        val verifyWork = UnpackEngine(context).unpack(
            ApkSource.LocalFile(built),
            temporaryFolder.newFolder(),
            UnpackMode.RESOURCES_ONLY
        ) { }
        assertTrue(File(verifyWork, "res/values/strings.xml").readText().contains("Rebuilt Fixture"))
    }

    @Test
    fun zipAlignerKeepsEntriesReadable() {
        val apk = fixture()
        val aligned = File(temporaryFolder.newFolder(), "aligned.apk")
        assertTrue(ZipAligner.align(apk, aligned))
        val entries = java.util.zip.ZipFile(aligned).use { zip ->
            zip.entries().asSequence().filter { !it.isDirectory }.map { it.name }.toList()
        }
        val original = java.util.zip.ZipFile(apk).use { zip ->
            zip.entries().asSequence().filter { !it.isDirectory }.map { it.name }.toList()
        }
        assertEquals(original.sorted(), entries.sorted())
    }

    @Test
    fun pathsOutsideTheProjectAreRejected() {
        val root = temporaryFolder.newFolder()
        try {
            SafePaths.resolve(root, "../../etc/passwd")
            fail("expected the traversal to be rejected")
        } catch (expected: ApkSourceException) {
            assertTrue(expected.message!!.contains("escapes"))
        }
    }

    @Test
    fun searchReplaceAndRestoreRoundTrip() = runBlocking {
        val apk = fixture()
        val work = UnpackEngine(context).unpack(ApkSource.LocalFile(apk), temporaryFolder.newFolder(), UnpackMode.RESOURCES_ONLY) { }
        val store = ProjectStore(context)
        val project = store.create("fixture", "com.example.fixture", "1.0", apk.name, UnpackMode.RESOURCES_ONLY, 0)
        val projectWork = store.workDir(project)
        work.copyRecursively(projectWork, overwrite = true)

        val hits = ProjectFs.search(projectWork, "Fixture App", useRegex = false, caseSensitive = true)
        assertTrue(hits.isNotEmpty())

        val changed = ProjectFs.replaceAll(
            projectWork,
            "Fixture App",
            "Edited Fixture",
            useRegex = false,
            caseSensitive = true
        ) { path -> store.backupBeforeWrite(project, path) }
        assertTrue(changed > 0)
        assertTrue(store.changedFiles(project).isNotEmpty())

        val diff = store.diff(project, "res/values/strings.xml")
        assertTrue(diff.any { it.kind == DiffKind.ADDED && it.text.contains("Edited Fixture") })

        assertTrue(store.restoreFile(project, "res/values/strings.xml"))
        assertTrue(File(projectWork, "res/values/strings.xml").readText().contains("Fixture App"))
        assertTrue(store.changedFiles(project).isEmpty())
    }

    @Test
    fun xmlAndJsonValidationReportsTheBrokenLine() {
        assertTrue(TextTools.validateXml("<resources>\n<string name=\"a\">b</string>\n</resources>").ok)
        assertTrue(!TextTools.validateXml("<resources>\n<string name=\"a\">b</string>\n").ok)
        assertTrue(TextTools.validateJson("{\"a\": 1}").ok)
        assertTrue(!TextTools.validateJson("{\"a\": }").ok)
    }

    @Test
    fun imageInfoRejectsNonImages() {
        assertEquals(null, MediaTools.imageInfo(byteArrayOf()))
        assertEquals(null, MediaTools.imageInfo("not an image".toByteArray()))
    }
}
