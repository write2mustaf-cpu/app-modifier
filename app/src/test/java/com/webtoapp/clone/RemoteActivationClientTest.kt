package com.webtoapp.clone

import android.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.RuntimeEnvironment
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class RemoteActivationClientTest {

    private val keyPair: KeyPair = KeyPairGenerator.getInstance("EC").apply {
        initialize(ECGenParameterSpec("secp256r1"))
    }.generateKeyPair()

    private val nonce = "bm9uY2UtZm9yLXRlc3Q="

    private fun sign(payload: String): String {
        val signer = Signature.getInstance("SHA256withECDSA")
        signer.initSign(keyPair.private)
        signer.update(payload.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(signer.sign(), Base64.DEFAULT)
    }

    private fun canonical(
        ok: Boolean = true,
        expiresAt: Long = 0L,
        remainingUses: Int = -1,
        includeUrl: Boolean = false,
        url: String = ""
    ) = RemoteActivationClient.canonicalPayload(ok, expiresAt, remainingUses, nonce, includeUrl, url)

    @Test
    fun validSignatureOverTheCanonicalPayloadIsAccepted() {
        val payload = canonical()
        val publicKey = RemoteActivationClient.parsePublicKey(
            Base64.encodeToString(keyPair.public.encoded, Base64.DEFAULT)
        )

        assertTrue(
            RemoteActivationClient.verifySignature(publicKey, payload, nonce, nonce, sign(payload))
        )
    }

    @Test
    fun tamperedPayloadIsRejected() {
        val publicKey = RemoteActivationClient.parsePublicKey(
            Base64.encodeToString(keyPair.public.encoded, Base64.DEFAULT)
        )
        val signature = sign(canonical(remainingUses = 5))

        assertFalse(
            RemoteActivationClient.verifySignature(
                publicKey, canonical(remainingUses = 500), nonce, nonce, signature
            )
        )
    }

    @Test
    fun signatureFromAnotherNonceIsRejected() {
        val payload = canonical()
        val publicKey = RemoteActivationClient.parsePublicKey(
            Base64.encodeToString(keyPair.public.encoded, Base64.DEFAULT)
        )

        assertFalse(
            RemoteActivationClient.verifySignature(publicKey, payload, "other", nonce, sign(payload))
        )
    }

    @Test
    fun deliveredUrlIsPartOfTheSignedPayload() {
        val withoutUrl = canonical(includeUrl = false)
        val withUrl = canonical(includeUrl = true, url = "https://example.com/a")
        val signature = sign(withoutUrl)
        val publicKey = RemoteActivationClient.parsePublicKey(
            Base64.encodeToString(keyPair.public.encoded, Base64.DEFAULT)
        )

        assertTrue(RemoteActivationClient.verifySignature(publicKey, withoutUrl, nonce, nonce, signature))
        assertFalse(RemoteActivationClient.verifySignature(publicKey, withUrl, nonce, nonce, signature))
    }

    @Test
    fun pemPublicKeyParses() {
        val pem = buildString {
            appendLine("-----BEGIN PUBLIC KEY-----")
            appendLine(Base64.encodeToString(keyPair.public.encoded, Base64.NO_WRAP))
            append("-----END PUBLIC KEY-----")
        }

        assertNotNull(RemoteActivationClient.parsePublicKey(pem))
    }

    @Test
    fun malformedPublicKeyIsRejected() {
        assertNull(RemoteActivationClient.parsePublicKey("not-a-key"))
        assertNull(RemoteActivationClient.parsePublicKey(""))
    }

    @Test
    fun encryptedUrlRoundTrips() {
        val key = ByteArray(32) { (it * 7).toByte() }
        val iv = ByteArray(12) { (it + 1).toByte() }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(
            Cipher.ENCRYPT_MODE,
            SecretKeySpec(key, "AES"),
            GCMParameterSpec(128, iv)
        )
        val plaintext = "https://example.com/landing"
        val ciphertext = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        val wire = Base64.encodeToString(iv + ciphertext, Base64.DEFAULT)

        assertEquals(
            plaintext,
            RemoteActivationClient.decryptUrl(wire, Base64.encodeToString(key, Base64.DEFAULT))
        )
    }

    @Test
    fun wrongAesKeyLengthIsRefused() {
        val shortKey = Base64.encodeToString(ByteArray(16), Base64.DEFAULT)
        val wire = Base64.encodeToString(ByteArray(64), Base64.DEFAULT)

        assertNull(RemoteActivationClient.decryptUrl(wire, shortKey))
    }

    @Test
    fun fingerprintAcceptsEverySupportedForm() {
        val hex = "AB".repeat(32)

        assertEquals(hex, RemoteActivationClient.normalizeFingerprint(hex.lowercase()))
        assertEquals(hex, RemoteActivationClient.normalizeFingerprint(hex.chunked(2).joinToString(":")))
        assertEquals(hex, RemoteActivationClient.normalizeFingerprint("SHA256 Fingerprint=$hex"))
    }

    @Test
    fun invalidFingerprintIsRefused() {
        assertNull(RemoteActivationClient.normalizeFingerprint("XYZ"))
        assertNull(RemoteActivationClient.normalizeFingerprint("AB".repeat(31)))
    }

    @Test
    fun plainHttpEndpointIsRefused() {
        val remote = ActivationGuard.Remote().apply {
            enabled = true
            verifyUrl = "http://example.com/verify"
            publicKeyBase64 = Base64.encodeToString(keyPair.public.encoded, Base64.DEFAULT)
        }

        val result = RemoteActivationClient.verify(remote, "CODE-1", RuntimeEnvironment.getApplication())

        assertFalse(result.ok)
        assertFalse(result.offline)
    }

    @Test
    fun missingPublicKeyFailsClosed() {
        val remote = ActivationGuard.Remote().apply {
            enabled = true
            verifyUrl = "https://example.com/verify"
        }

        val result = RemoteActivationClient.verify(remote, "CODE-1", RuntimeEnvironment.getApplication())

        assertFalse(result.ok)
    }

    @Test
    fun requestBodyCarriesEveryContractField() {
        val remote = ActivationGuard.Remote().apply { deviceBound = true }
        val body = RemoteActivationClient.buildRequestBody(
            remote, "CODE-9", RuntimeEnvironment.getApplication(), nonce, 1700000000000L
        )

        assertTrue(body.contains("\"code\":\"CODE-9\""))
        assertTrue(body.contains("\"nonce\":\"$nonce\""))
        assertTrue(body.contains("\"ts\":1700000000000"))
        assertTrue(body.contains("\"deviceBound\":true"))
        assertTrue(body.contains("\"packageName\":"))
        assertTrue(body.contains("\"deviceId\":"))
    }
}
