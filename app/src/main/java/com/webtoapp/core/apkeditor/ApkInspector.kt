package com.webtoapp.core.apkeditor

import android.content.Context
import android.content.pm.PackageManager
import com.android.apksig.ApkVerifier
import com.webtoapp.core.logging.AppLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest
import java.security.cert.X509Certificate
import java.util.zip.ZipFile

data class ApkDetails(
    val fileName: String,
    val label: String,
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val minSdk: Int,
    val targetSdk: Int,
    val permissions: List<String>,
    val signerSubjects: List<String>,
    val signerFingerprints: List<String>,
    val verified: Boolean,
    val signatureSchemes: List<String>,
    val sizeBytes: Long,
    val entryCount: Int,
    val splits: List<String>
)

class ApkInspector(private val context: Context) {

    private companion object {
        const val TAG = "ApkInspector"
    }

    suspend fun inspect(apk: File, splits: List<File> = emptyList()): ApkDetails = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val archive = pm.getPackageArchiveInfo(
            apk.absolutePath,
            PackageManager.GET_PERMISSIONS or PackageManager.GET_ACTIVITIES
        )
        val appInfo = archive?.applicationInfo
        var label = apk.name
        if (appInfo != null) {
            appInfo.sourceDir = apk.absolutePath
            appInfo.publicSourceDir = apk.absolutePath
            label = runCatching { pm.getApplicationLabel(appInfo).toString() }.getOrDefault(apk.name)
        }
        val signature = readSignature(apk)
        ApkDetails(
            fileName = apk.name,
            label = label,
            packageName = archive?.packageName ?: "",
            versionName = archive?.versionName ?: "",
            versionCode = if (archive != null) versionCodeOf(archive) else 0L,
            minSdk = appInfo?.minSdkVersion ?: 0,
            targetSdk = appInfo?.targetSdkVersion ?: 0,
            permissions = archive?.requestedPermissions?.toList()?.sorted() ?: emptyList(),
            signerSubjects = signature.subjects,
            signerFingerprints = signature.fingerprints,
            verified = signature.verified,
            signatureSchemes = signature.schemes,
            sizeBytes = apk.length(),
            entryCount = entryCount(apk),
            splits = splits.map { it.name }
        )
    }

    private fun versionCodeOf(info: android.content.pm.PackageInfo): Long =
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            info.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            info.versionCode.toLong()
        }

    private fun entryCount(apk: File): Int = runCatching {
        ZipFile(apk).use { it.entries().asSequence().count { entry -> !entry.isDirectory } }
    }.getOrDefault(0)

    private fun readSignature(apk: File): SignatureInfo {
        val subjects = mutableListOf<String>()
        val fingerprints = mutableListOf<String>()
        val schemes = mutableListOf<String>()
        var verified = false
        try {
            val result = ApkVerifier.Builder(apk).build().verify()
            verified = result.isVerified
            val certificates: List<X509Certificate> = result.signerCertificates ?: emptyList()
            certificates.forEach { certificate ->
                subjects += certificate.subjectDN.name
                fingerprints += sha256(certificate.encoded)
            }
            if (result.isVerifiedUsingV1Scheme) schemes += "v1"
            if (result.isVerifiedUsingV2Scheme) schemes += "v2"
            if (result.isVerifiedUsingV3Scheme) schemes += "v3"
        } catch (e: Exception) {
            AppLogger.w(TAG, "signature verification failed for ${apk.name}", e)
        }
        return SignatureInfo(subjects.distinct(), fingerprints.distinct(), verified, schemes)
    }

    private fun sha256(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString(":") { String.format("%02X", it) }
    }

    private data class SignatureInfo(
        val subjects: List<String>,
        val fingerprints: List<String>,
        val verified: Boolean,
        val schemes: List<String>
    )
}
