package com.webtoapp.ui.splash

import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.webtoapp.core.activation.ActivationCode
import com.webtoapp.core.appmodifier.AppModifyPayload
import com.webtoapp.core.appmodifier.PayloadIntegrity
import com.webtoapp.core.i18n.AppLanguage
import com.webtoapp.core.i18n.Strings
import com.webtoapp.data.model.ActivationDialogConfig
import com.webtoapp.data.model.Announcement
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class LegacyShortcutTest {

    private lateinit var context: android.content.Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        Strings.setLanguage(AppLanguage.ARABIC)
    }

    private fun legacyPayload(): String = AppModifyPayload(
        targetPackage = "com.example.legacy",
        splashEnabled = false,
        activationEnabled = true,
        activationCodes = listOf(ActivationCode(code = "OLD-CODE")),
        activationRequireEveryTime = false,
        activationDialogConfig = ActivationDialogConfig(title = "قديم"),
        announcementEnabled = true,
        announcement = Announcement(title = "خبر", content = "نص")
    ).toJson()

    @Test
    fun previouslyPinnedShortcutPayloadStillVerifies() {
        val payload = legacyPayload()
        val signature = PayloadIntegrity.sign(context, payload)
        assertTrue(PayloadIntegrity.verify(context, payload, signature))
    }

    @Test
    fun signedLegacyShortcutStillOpensItsGateInsteadOfBeingRejected() {
        val payload = legacyPayload()
        val intent = Intent(context, SplashLauncherActivity::class.java).apply {
            putExtra(SplashLauncherActivity.EXTRA_PAYLOAD_JSON, payload)
            putExtra(SplashLauncherActivity.EXTRA_PAYLOAD_SIGNATURE, PayloadIntegrity.sign(context, payload))
        }

        val controller = Robolectric.buildActivity(SplashLauncherActivity::class.java, intent).setup()
        val activity = controller.get()

        assertFalse("legacy shortcut must not be rejected", activity.isFinishing)
    }

    @Test
    fun tamperedPayloadIsStillRejected() {
        val payload = legacyPayload()
        val intent = Intent(context, SplashLauncherActivity::class.java).apply {
            putExtra(SplashLauncherActivity.EXTRA_PAYLOAD_JSON, payload.replace("OLD-CODE", "NEW-CODE"))
            putExtra(SplashLauncherActivity.EXTRA_PAYLOAD_SIGNATURE, PayloadIntegrity.sign(context, payload))
        }

        val controller = Robolectric.buildActivity(SplashLauncherActivity::class.java, intent).setup()
        assertTrue(controller.get().isFinishing)
    }

    @Test
    fun unsignedPayloadIsRejected() {
        val intent = Intent(context, SplashLauncherActivity::class.java).apply {
            putExtra(SplashLauncherActivity.EXTRA_PAYLOAD_JSON, legacyPayload())
        }
        val controller = Robolectric.buildActivity(SplashLauncherActivity::class.java, intent).setup()
        assertTrue(controller.get().isFinishing)
    }
}
