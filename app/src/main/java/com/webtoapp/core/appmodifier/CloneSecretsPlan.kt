package com.webtoapp.core.appmodifier

import java.security.SecureRandom
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec

class CloneSecretsPlan private constructor(
    val salt: String,
    val iterations: Int,
    val wrappedKeys: List<String>,
    private val dataKey: SecretKey
) {

    fun encryptText(value: String): String = CloneSecretsCrypto.encryptString(dataKey, value)

    fun encryptBytes(value: ByteArray): ByteArray = CloneSecretsCrypto.encrypt(dataKey, value)

    companion object {
        private const val DATA_KEY_BYTES = 32

        fun create(codes: List<String>): CloneSecretsPlan? {
            val usable = codes.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
            if (usable.isEmpty()) return null

            val rawDataKey = ByteArray(DATA_KEY_BYTES)
            SecureRandom().nextBytes(rawDataKey)
            val dataKey = SecretKeySpec(rawDataKey, "AES")

            val salt = CloneSecretsCrypto.newSalt()
            val iterations = CloneSecretsCrypto.DEFAULT_ITERATIONS
            val wrapped = usable.mapNotNull { code ->
                CloneSecretsCrypto.derive(code, salt, iterations)?.let { codeKey ->
                    CloneSecretsCrypto.encryptString(codeKey, CloneSecretsCrypto.encodeBase64(rawDataKey))
                }
            }
            if (wrapped.isEmpty()) return null

            return CloneSecretsPlan(salt, iterations, wrapped, dataKey)
        }
    }
}
