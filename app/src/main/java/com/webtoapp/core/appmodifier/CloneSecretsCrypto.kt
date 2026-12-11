package com.webtoapp.core.appmodifier

import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object CloneSecretsCrypto {

    const val DEFAULT_ITERATIONS = 200_000

    private val ALPHABET =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/".toCharArray()

    private const val KDF = "PBKDF2WithHmacSHA1"
    private const val CIPHER = "AES/GCM/NoPadding"
    private const val IV_BYTES = 12
    private const val TAG_BITS = 128

    fun newSalt(): String {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        return encodeBase64(salt)
    }

    fun derive(code: String, saltBase64: String, iterations: Int = DEFAULT_ITERATIONS): SecretKey? {
        if (code.isBlank() || saltBase64.isBlank()) return null
        val salt = decodeBase64(saltBase64)
        val spec = PBEKeySpec(code.trim().toCharArray(), salt, iterations, 256)
        return try {
            val raw = SecretKeyFactory.getInstance(KDF).generateSecret(spec).encoded
            SecretKeySpec(raw, "AES")
        } finally {
            spec.clearPassword()
        }
    }

    fun encryptString(key: SecretKey, value: String): String =
        encodeBase64(encrypt(key, value.toByteArray()))

    fun decryptString(key: SecretKey, payloadBase64: String): String? = runCatching {
        String(decrypt(key, decodeBase64(payloadBase64)))
    }.getOrNull()

    fun encodeBase64(value: ByteArray): String {
        val out = StringBuilder((value.size + 2) / 3 * 4)
        var i = 0
        while (i < value.size) {
            val b0 = value[i].toInt() and 0xFF
            val b1 = if (i + 1 < value.size) value[i + 1].toInt() and 0xFF else 0
            val b2 = if (i + 2 < value.size) value[i + 2].toInt() and 0xFF else 0
            out.append(ALPHABET[b0 shr 2])
            out.append(ALPHABET[((b0 and 0x03) shl 4) or (b1 shr 4)])
            out.append(if (i + 1 < value.size) ALPHABET[((b1 and 0x0F) shl 2) or (b2 shr 6)] else '=')
            out.append(if (i + 2 < value.size) ALPHABET[b2 and 0x3F] else '=')
            i += 3
        }
        return out.toString()
    }

    fun decodeBase64(value: String): ByteArray {
        val clean = value.filter { !it.isWhitespace() }
        val out = java.io.ByteArrayOutputStream(clean.length * 3 / 4 + 3)
        var buffer = 0
        var bits = 0
        for (ch in clean) {
            if (ch == '=') break
            val index = ALPHABET.indexOf(ch)
            if (index < 0) throw IllegalArgumentException("invalid base64 character: $ch")
            buffer = (buffer shl 6) or index
            bits += 6
            if (bits >= 8) {
                bits -= 8
                out.write((buffer shr bits) and 0xFF)
            }
        }
        return out.toByteArray()
    }

    fun encrypt(key: SecretKey, plain: ByteArray): ByteArray {
        val iv = ByteArray(IV_BYTES)
        SecureRandom().nextBytes(iv)
        val cipher = Cipher.getInstance(CIPHER)
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
        val body = cipher.doFinal(plain)
        return iv + body
    }

    fun decrypt(key: SecretKey, blob: ByteArray): ByteArray {
        require(blob.size > IV_BYTES) { "ciphertext too short" }
        val cipher = Cipher.getInstance(CIPHER)
        cipher.init(
            Cipher.DECRYPT_MODE,
            key,
            GCMParameterSpec(TAG_BITS, blob.copyOfRange(0, IV_BYTES))
        )
        return cipher.doFinal(blob, IV_BYTES, blob.size - IV_BYTES)
    }
}
