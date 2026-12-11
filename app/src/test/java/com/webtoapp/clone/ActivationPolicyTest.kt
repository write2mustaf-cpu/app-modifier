package com.webtoapp.clone

import org.junit.Assert.assertEquals
import org.junit.Test

class ActivationPolicyTest {

    private val day = ActivationPolicy.DAY_MILLIS
    private val now = 1_800_000_000_000L

    @Test
    fun disabledActivationIsSkipped() {
        assertEquals(
            ActivationPolicy.SKIP,
            ActivationPolicy.decide(false, false, 0, 0, now, now, 0L)
        )
    }

    @Test
    fun trialAllowsAccessBeforeItEnds() {
        assertEquals(
            ActivationPolicy.TRIAL,
            ActivationPolicy.decide(true, false, 3, 0, now, now - day, 0L)
        )
    }

    @Test
    fun trialExpiresIntoPrompt() {
        assertEquals(
            ActivationPolicy.PROMPT,
            ActivationPolicy.decide(true, false, 3, 0, now, now - 4 * day, 0L)
        )
    }

    @Test
    fun activatedCodeIsAllowed() {
        assertEquals(
            ActivationPolicy.ALLOW,
            ActivationPolicy.decide(true, false, 0, 0, now, now - 10 * day, now - day)
        )
    }

    @Test
    fun validDaysExpireActivation() {
        assertEquals(
            ActivationPolicy.EXPIRED,
            ActivationPolicy.decide(true, false, 0, 7, now, now - 30 * day, now - 8 * day)
        )
    }

    @Test
    fun requireEveryTimeAlwaysPrompts() {
        assertEquals(
            ActivationPolicy.PROMPT,
            ActivationPolicy.decide(true, true, 0, 0, now, now, now - day)
        )
    }

    @Test
    fun grantEndPrefersTheShorterLimit() {
        assertEquals(now + 2 * day, ActivationPolicy.grantEnd(now, 0, 2 * day))
        assertEquals(now + 2 * day, ActivationPolicy.grantEnd(now, 7, 2 * day))
        assertEquals(now + 7 * day, ActivationPolicy.grantEnd(now, 7, 0L))
        assertEquals(0L, ActivationPolicy.grantEnd(now, 0, 0L))
    }

    @Test
    fun validUntilExpiresEvenWithoutValidDays() {
        assertEquals(
            ActivationPolicy.EXPIRED,
            ActivationPolicy.decide(true, false, 0, 0, now, now, now - 3 * day, now - day)
        )
        assertEquals(
            ActivationPolicy.ALLOW,
            ActivationPolicy.decide(true, false, 0, 0, now, now, now - 3 * day, now + day)
        )
    }

    @Test
    fun remainingDaysRoundsUp() {
        assertEquals(7, ActivationPolicy.remainingDays(now - day / 2, 7, now))
        assertEquals(0, ActivationPolicy.remainingDays(now - 8 * day, 7, now))
    }
}
