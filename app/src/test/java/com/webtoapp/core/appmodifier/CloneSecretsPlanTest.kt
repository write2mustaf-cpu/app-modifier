package com.webtoapp.core.appmodifier

import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.crypto.spec.SecretKeySpec

private object TestConfigs {
    fun withAiButton(apiKey: String): AppModifyConfig {
        val installed = InstalledAppInfo(
            packageName = "com.example.target",
            appName = "Target",
            versionName = "1.0",
            versionCode = 1L,
            icon = null,
            apkPath = "/data/app/target/base.apk",
            isSystemApp = false,
            installedTime = 0L,
            updatedTime = 0L,
            apkSize = 1024L
        )
        return AppModifyConfig(
            originalApp = installed,
            newAppName = "Cloned",
            announcementEnabled = true,
            announcement = com.webtoapp.data.model.Announcement(
                window = com.webtoapp.data.model.AnnouncementWindow(
                    title = "AI",
                    buttons = listOf(
                        com.webtoapp.data.model.WindowButtonSpec(
                            id = "ai",
                            text = "Ask",
                            action = com.webtoapp.data.model.WindowActionType.AI_CHAT,
                            aiEndpoint = "https://api.example.com",
                            aiKey = apiKey,
                            aiModel = "gpt-4o-mini"
                        )
                    )
                )
            )
        )
    }
}

class CloneSecretsPlanTest {

    private val codes = listOf("ABCD-1111", "WXYZ-2222")

    @Test
    fun dataKeyIsWrappedOnceForEachCodeAndUnreadableWithoutOne() {
        val plan = CloneSecretsPlan.create(codes)!!
        assertEquals(codes.size, plan.wrappedKeys.size)
        plan.wrappedKeys.forEach { wrapped ->
            assertTrue(
                "a wrapped key must be valid base64",
                CloneSecretsCrypto.decodeBase64(wrapped).size > 12
            )
        }

        val recovered = codes.mapNotNull { code ->
            val codeKey = CloneSecretsCrypto.derive(code, plan.salt, plan.iterations)!!
            CloneSecretsCrypto.decryptString(codeKey, plan.wrappedKeys.first())
        }.distinct()

        assertEquals("both codes must unwrap the same data key", 1, recovered.size)
    }

    @Test
    fun wrongCodeCannotUnwrapTheDataKey() {
        val plan = CloneSecretsPlan.create(codes)!!
        val wrongKey = CloneSecretsCrypto.derive("NOPE-0000", plan.salt, plan.iterations)!!
        val attempts = plan.wrappedKeys.map { CloneSecretsCrypto.decryptString(wrongKey, it) }
        assertTrue("an invalid code must not decrypt anything: $attempts", attempts.all { it == null })
    }

    @Test
    fun encryptedPayloadRoundTripsAndDetectsTampering() {
        val plan = CloneSecretsPlan.create(codes)!!
        val plain = "<html><body>محتوى سري</body></html>".toByteArray()

        val blob = plan.encryptBytes(plain)
        assertNotEquals(String(plain), String(blob))

        val dataKey = codes.mapNotNull { code ->
            val codeKey = CloneSecretsCrypto.derive(code, plan.salt, plan.iterations)!!
            CloneSecretsCrypto.decryptString(codeKey, plan.wrappedKeys.first())
        }.first().let { SecretKeySpec(CloneSecretsCrypto.decodeBase64(it), "AES") }

        assertEquals(String(plain), String(CloneSecretsCrypto.decrypt(dataKey, blob)))

        val tampered = blob.copyOf()
        tampered[tampered.size - 1] = (tampered[tampered.size - 1].toInt() xor 0x01).toByte()
        val failed = runCatching { CloneSecretsCrypto.decrypt(dataKey, tampered) }.isFailure
        assertTrue("GCM must reject a modified ciphertext", failed)
    }

    @Test
    fun aiKeyIsExportedEncryptedAndNeverInPlainText() {
        val plan = CloneSecretsPlan.create(codes)!!
        val config = TestConfigs.withAiButton(apiKey = "sk-live-secret-value")
        val json = CloneConfigBuilder.buildJson(config, "", plan)

        assertFalse("the plaintext key must not survive export", json.contains("sk-live-secret-value"))

        val secret = JsonParser.parseString(json).asJsonObject.getAsJsonObject("secret")
        assertNotNull(secret)
        assertEquals(plan.iterations, secret.get("iterations").asInt)
        assertEquals(codes.size, secret.getAsJsonArray("wrappedKeys").size())

        val button = JsonParser.parseString(json).asJsonObject
            .getAsJsonObject("announcement")
            .getAsJsonObject("window")
            .getAsJsonArray("buttons")
            .first()
            .asJsonObject
        val encrypted = button.get("aiKeyEnc").asString

        val dataKey = codes.mapNotNull { code ->
            val codeKey = CloneSecretsCrypto.derive(code, plan.salt, plan.iterations)!!
            CloneSecretsCrypto.decryptString(codeKey, plan.wrappedKeys.first())
        }.first().let { SecretKeySpec(CloneSecretsCrypto.decodeBase64(it), "AES") }

        assertEquals("sk-live-secret-value", CloneSecretsCrypto.decryptString(dataKey, encrypted))
    }

    @Test
    fun withoutCodesNothingIsEncrypted() {
        assertNull(CloneSecretsPlan.create(emptyList()))
        assertNull(CloneSecretsPlan.create(listOf("  ", "")))

        val config = TestConfigs.withAiButton(apiKey = "sk-plain")
        val json = CloneConfigBuilder.buildJson(config, "", null)
        assertTrue(json.contains("sk-plain"))
        assertNull(JsonParser.parseString(json).asJsonObject.getAsJsonObject("secret"))
    }
}
