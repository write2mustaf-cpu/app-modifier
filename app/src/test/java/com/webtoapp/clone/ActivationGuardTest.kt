package com.webtoapp.clone

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ActivationGuardTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    private fun code(
        value: String,
        startsAt: Long = 0L,
        expiresAt: Long = 0L,
        usageLimit: Int = 0
    ) = ActivationGuard.Code().apply {
        this.value = value
        this.startsAt = startsAt
        this.expiresAt = expiresAt
        this.usageLimit = usageLimit
    }

    @Test
    fun matchingAcceptsPlainAndHashedCodes() {
        val now = 1_800_000_000_000L
        val codes = listOf(code("ALPHA-1234"))

        assertEquals(ActivationGuard.OK, ActivationGuard.match("alpha1234", codes, now, ActivationGuard.State()).reason)
        assertEquals(
            ActivationGuard.OK,
            ActivationGuard.match(ActivationGuard.hashOf("ALPHA1234"), codes, now, ActivationGuard.State()).reason
        )
        assertEquals(
            ActivationGuard.NOT_FOUND,
            ActivationGuard.match("WRONG", codes, now, ActivationGuard.State()).reason
        )
    }

    @Test
    fun expiredAndNotStartedCodesAreRejected() {
        val now = 1_800_000_000_000L
        val expired = listOf(code("OLD", expiresAt = now - 1000))
        val upcoming = listOf(code("NEW", startsAt = now + 1000))

        assertEquals(ActivationGuard.EXPIRED, ActivationGuard.match("OLD", expired, now, ActivationGuard.State()).reason)
        assertEquals(ActivationGuard.NOT_STARTED, ActivationGuard.match("NEW", upcoming, now, ActivationGuard.State()).reason)
    }

    @Test
    fun usageLimitIsEnforcedAgainstStoredState() {
        val now = 1_800_000_000_000L
        val codes = listOf(code("LIMITED", usageLimit = 2))
        val state = ActivationGuard.State().apply {
            codeHash = ActivationGuard.hashOf("LIMITED")
            uses = 2
        }

        assertEquals(ActivationGuard.USED_UP, ActivationGuard.match("LIMITED", codes, now, state).reason)
        state.uses = 1
        assertEquals(ActivationGuard.OK, ActivationGuard.match("LIMITED", codes, now, state).reason)
    }

    @Test
    fun storeSignsAndRejectsTamperedState() {
        val state = ActivationGuard.State().apply {
            codeHash = "abc"
            activatedAt = 123L
            uses = 1
        }
        ActivationGuard.Store.save(context, state)

        val loaded = ActivationGuard.Store.load(context)
        assertEquals("abc", loaded.codeHash)
        assertEquals(123L, loaded.activatedAt)
        assertEquals(1, loaded.uses)

        val prefs = context.getSharedPreferences("clone_activation_state", Context.MODE_PRIVATE)
        prefs.edit().putString("state", """{"codeHash":"hacked","activatedAt":1,"uses":99}""").apply()

        val tampered = ActivationGuard.Store.load(context)
        assertEquals("", tampered.codeHash)
        assertEquals(0, tampered.uses)
    }

    @Test
    fun offlinePolicyMatrix() {
        assertTrue(CloneConfig.offlineAllowed("ALLOW", false))
        assertTrue(CloneConfig.offlineAllowed("ALLOW_CACHED", true))
        assertFalse(CloneConfig.offlineAllowed("ALLOW_CACHED", false))
        assertFalse(CloneConfig.offlineAllowed("DENY", true))
    }

    @Test
    fun configParsesNestedActivationPayload() {
        val json = """
            {
              "targetPackage":"com.example.clone",
              "activation":{
                "enabled":true,
                "requireEveryTime":true,
                "codes":[{"code":"ONE","startsAt":10,"expiresAt":20,"usageLimit":5}],
                "dialog":{"title":"T","subtitle":"S","successMessage":"GOOD","failureMessage":"BAD","cancelText":"NO"},
                "remote":{"enabled":true,"verifyUrl":"https://example.com/verify","offlinePolicy":"DENY","timeoutMs":5000}
              },
              "announcement":{"enabled":true,"window":{"title":"W","content":"C","theme":"DARK","buttons":[{"text":"OK","action":"CLOSE"}]}},
              "schedule":{"mode":"ONCE","delaySeconds":2}
            }
        """.trimIndent()

        val config = CloneConfig.parse(json)
        assertNotNull(config)
        assertTrue(config.activationEnabled)
        assertTrue(config.activationRequireEveryTime)
        assertEquals(1, config.codeEntries.size)
        assertEquals(5, config.codeEntries[0].usageLimit)
        assertEquals(20L, config.codeEntries[0].expiresAt)
        assertEquals("GOOD", config.activationSuccessMessage)
        assertEquals("BAD", config.activationFailureMessage)
        assertEquals("NO", config.activationCancelText)
        assertTrue(config.remote.enabled)
        assertEquals(5000, config.remote.timeoutMs)
        assertTrue(config.announcementEnabled)
        assertEquals("DARK", config.announcementWindow.theme)
        assertEquals(ShowSchedule.MODE_ONCE, config.schedule.mode)
        assertEquals(2, config.schedule.delaySeconds)
    }

    @Test
    fun configStillReadsLegacyFlatPayload() {
        val json = """
            {"targetPackage":"com.legacy","splashEnabled":true,"splashDuration":4,
             "activationEnabled":true,"activationCodes":["AAA-111"],
             "announcementEnabled":true,"announcementTitle":"Old","announcementContent":"Body"}
        """.trimIndent()

        val config = CloneConfig.parse(json)
        assertNotNull(config)
        assertTrue(config.splashEnabled)
        assertEquals(4, config.splashDuration)
        assertTrue(config.activationEnabled)
        assertEquals(listOf("AAA-111"), config.activationCodes)
        assertTrue(config.announcementEnabled)
        assertEquals("Old", config.announcementTitle)
    }
}
