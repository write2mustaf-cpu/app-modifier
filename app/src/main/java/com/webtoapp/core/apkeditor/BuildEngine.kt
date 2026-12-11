package com.webtoapp.core.apkeditor

import android.content.Context
import brut.androlib.ApkBuilder
import brut.androlib.Config
import brut.directory.ExtFile
import com.android.apksig.ApkVerifier
import com.webtoapp.core.apkbuilder.JarSigner
import com.webtoapp.core.logging.AppLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.PrintStream

data class BuildResult(
    val success: Boolean,
    val apk: File?,
    val log: String,
    val errorPath: String? = null,
    val errorLine: Int? = null,
    val message: String? = null
)

class BuildEngine(
    private val context: Context,
    private val signer: JarSigner
) {

    private companion object {
        const val TAG = "BuildEngine"
    }

    suspend fun build(
        workDir: File,
        frameworkDir: File,
        outDir: File,
        baseName: String,
        targetSdk: Int,
        minSdk: Int,
        sign: Boolean,
        onProgress: (Int, String) -> Unit
    ): BuildResult = withContext(Dispatchers.IO) {
        outDir.mkdirs()
        val unsigned = File(outDir, "$baseName-unsigned.apk")
        val aligned = File(outDir, "$baseName-aligned.apk")
        val signed = File(outDir, "$baseName-signed.apk")
        listOf(unsigned, aligned, signed).forEach { if (it.exists()) it.delete() }
        val log = StringBuilder()

        onProgress(10, "build")
        val buildError = runCatching {
            val config = Config.getDefaultConfig().apply {
                useAapt2 = false
                frameworkDirectory = frameworkDir.apply { mkdirs() }.absolutePath
                forceBuildAll = false
                noCrunch = false
            }
            val stdout = System.out
            val stderr = System.err
            val captured = ByteArrayOutputStream()
            val stream = PrintStream(captured, true, "UTF-8")
            try {
                System.setOut(stream)
                System.setErr(stream)
                ApkBuilder(config, ExtFile(workDir)).build(unsigned)
            } finally {
                System.setOut(stdout)
                System.setErr(stderr)
            }
            log.append(captured.toString("UTF-8"))
        }.exceptionOrNull()

        if (buildError != null || !unsigned.exists()) {
            val text = buildError?.stackTraceToString() ?: "unknown build failure"
            log.append(text)
            val location = parseLocation(text) ?: parseLocation(log.toString())
            return@withContext BuildResult(
                success = false,
                apk = null,
                log = log.toString(),
                errorPath = location?.first,
                errorLine = location?.second,
                message = buildError?.message
            )
        }

        onProgress(55, "align")
        val alignError = runCatching { ZipAligner.align(unsigned, aligned) }.exceptionOrNull()
        if (alignError != null) {
            log.append("\nzip align failed: ${alignError.message}")
            return@withContext BuildResult(false, null, log.toString(), message = alignError.message)
        }

        if (!sign) {
            onProgress(100, "done")
            return@withContext BuildResult(true, aligned, log.toString())
        }

        onProgress(75, "sign")
        val signError = runCatching {
            signer.sign(inputApk = aligned, outputApk = signed, targetSdk = targetSdk, minSdk = minSdk)
        }.exceptionOrNull()
        if (signError != null || !signed.exists()) {
            log.append("\nsign failed: ${signError?.message}")
            AppLogger.e(TAG, "signing failed", signError)
            return@withContext BuildResult(false, null, log.toString(), message = signError?.message)
        }

        onProgress(90, "verify")
        val verification = runCatching { ApkVerifier.Builder(signed).build().verify() }
            .getOrElse { failure ->
                log.append("\nverification error: ${failure.message}")
                null
            }
        val verified = verification?.isVerified == true
        log.append(
            "\nverified=${verified}" +
                " v1=${verification?.isVerifiedUsingV1Scheme}" +
                " v2=${verification?.isVerifiedUsingV2Scheme}" +
                " v3=${verification?.isVerifiedUsingV3Scheme}"
        )
        if (!verified) {
            return@withContext BuildResult(
                success = false,
                apk = signed,
                log = log.toString(),
                message = "the generated apk failed signature verification"
            )
        }

        unsigned.delete()
        aligned.delete()
        onProgress(100, "done")
        BuildResult(true, signed, log.toString())
    }

    private fun parseLocation(text: String): Pair<String, Int>? {
        val pattern = Regex("([^\\s:]+\\.(?:smali|xml|json|yml|yaml|txt)):(\\d+)")
        val match = pattern.find(text) ?: return null
        return match.groupValues[1] to (match.groupValues[2].toIntOrNull() ?: 0)
    }
}
