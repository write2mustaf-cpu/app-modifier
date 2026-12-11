package com.webtoapp.core.appmodifier

import com.webtoapp.core.activation.ActivationCode
import com.webtoapp.core.activation.ActivationCodeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModifyPreflightTest {

    private fun check(
        appName: String = "Clone",
        packageName: String = "com.example.clone",
        packageInstalled: Boolean = false,
        activationEnabled: Boolean = false,
        activationRequireEveryTime: Boolean = false,
        codes: List<ActivationCode> = emptyList(),
        remoteEnabled: Boolean = false,
        splashEnabled: Boolean = false,
        splashMediaPath: String? = null,
        announcementEnabled: Boolean = false,
        announcementTitle: String = "",
        showOnLaunch: Boolean = true,
        showOnNoNetwork: Boolean = false,
        now: Long = 1_800_000_000_000L
    ) = ModifyPreflight.check(
        appName = appName,
        packageName = packageName,
        packageInstalled = packageInstalled,
        activationEnabled = activationEnabled,
        activationRequireEveryTime = activationRequireEveryTime,
        codes = codes,
        remoteEnabled = remoteEnabled,
        splashEnabled = splashEnabled,
        splashMediaPath = splashMediaPath,
        announcementEnabled = announcementEnabled,
        announcementTitle = announcementTitle,
        announcementShowOnLaunch = showOnLaunch,
        announcementShowOnNoNetwork = showOnNoNetwork,
        now = now
    )

    @Test
    fun cleanConfigurationHasNoIssues() {
        assertTrue(check().isEmpty())
    }

    @Test
    fun missingNameIsError() {
        val issues = check(appName = " ")
        assertEquals(listOf(PreflightCode.NAME_MISSING), issues.map { it.code })
        assertTrue(ModifyPreflight.hasErrors(issues))
    }

    @Test
    fun invalidPackageIsError() {
        val issues = check(packageName = "not a package")
        assertTrue(issues.any { it.code == PreflightCode.PACKAGE_INVALID })
    }

    @Test
    fun installedPackageIsError() {
        val issues = check(packageInstalled = true)
        assertTrue(issues.any { it.code == PreflightCode.PACKAGE_IN_USE })
    }

    @Test
    fun activationWithoutCodesIsError() {
        val issues = check(activationEnabled = true)
        assertEquals(listOf(PreflightCode.ACTIVATION_NO_CODES), issues.map { it.code })
    }

    @Test
    fun activationWithRemoteNeedsNoLocalCodes() {
        assertTrue(check(activationEnabled = true, remoteEnabled = true).isEmpty())
    }

    @Test
    fun duplicateCodesAreCounted() {
        val issues = check(
            activationEnabled = true,
            codes = listOf(
                ActivationCode(code = "ABC-123"),
                ActivationCode(code = "abc123")
            )
        )
        val duplicate = issues.first { it.code == PreflightCode.ACTIVATION_DUPLICATE_CODES }
        assertEquals(1, duplicate.count)
    }

    @Test
    fun expiredCodeIsWarningOnly() {
        val now = 1_800_000_000_000L
        val issues = check(
            activationEnabled = true,
            codes = listOf(ActivationCode(code = "OLD", expiresAt = now - 1000)),
            now = now
        )
        assertFalse(ModifyPreflight.hasErrors(issues))
        assertTrue(issues.any { it.code == PreflightCode.ACTIVATION_EXPIRED_CODES })
    }

    @Test
    fun invertedWindowIsError() {
        val issues = check(
            activationEnabled = true,
            codes = listOf(
                ActivationCode(code = "X", startsAt = 2_000L, expiresAt = 1_000L)
            )
        )
        assertTrue(issues.any { it.code == PreflightCode.ACTIVATION_INVALID_WINDOW })
        assertTrue(ModifyPreflight.hasErrors(issues))
    }

    @Test
    fun timeLimitedCodeWithoutDurationIsError() {
        val issues = check(
            activationEnabled = true,
            codes = listOf(ActivationCode(code = "T", type = ActivationCodeType.TIME_LIMITED))
        )
        assertTrue(issues.any { it.code == PreflightCode.ACTIVATION_TIME_LIMIT_MISSING })
        assertTrue(ModifyPreflight.hasErrors(issues))

        val fixed = check(
            activationEnabled = true,
            codes = listOf(
                ActivationCode(
                    code = "T",
                    type = ActivationCodeType.TIME_LIMITED,
                    timeLimitMs = 24L * 60 * 60 * 1000
                )
            )
        )
        assertTrue(fixed.none { it.code == PreflightCode.ACTIVATION_TIME_LIMIT_MISSING })
    }

    @Test
    fun usageLimitedCodeWithoutCountIsError() {
        val issues = check(
            activationEnabled = true,
            codes = listOf(ActivationCode(code = "U", type = ActivationCodeType.USAGE_LIMITED))
        )
        assertTrue(issues.any { it.code == PreflightCode.ACTIVATION_USAGE_LIMIT_MISSING })
        assertTrue(ModifyPreflight.hasErrors(issues))
    }

    @Test
    fun useCountWithEveryLaunchIsAWarning() {
        val issues = check(
            activationEnabled = true,
            activationRequireEveryTime = true,
            codes = listOf(
                ActivationCode(code = "U", type = ActivationCodeType.USAGE_LIMITED, usageLimit = 5)
            )
        )
        val warning = issues.firstOrNull {
            it.code == PreflightCode.ACTIVATION_USAGE_LIMIT_WITH_EVERY_TIME
        }
        assertNotNull(warning)
        assertEquals(PreflightSeverity.WARNING, warning!!.severity)
        assertFalse(ModifyPreflight.hasErrors(issues))
    }

    @Test
    fun splashWithoutMediaIsError() {
        val issues = check(splashEnabled = true)
        assertTrue(issues.any { it.code == PreflightCode.SPLASH_NO_MEDIA })
    }

    @Test
    fun announcementWarnings() {
        val issues = check(
            announcementEnabled = true,
            announcementTitle = "",
            showOnLaunch = false,
            showOnNoNetwork = false
        )
        assertTrue(issues.any { it.code == PreflightCode.ANNOUNCEMENT_NO_TITLE })
        assertTrue(issues.any { it.code == PreflightCode.ANNOUNCEMENT_NEVER_SHOWN })
        assertFalse(ModifyPreflight.hasErrors(issues))
    }
}
