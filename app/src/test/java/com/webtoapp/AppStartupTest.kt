package com.webtoapp

import androidx.test.core.app.ApplicationProvider
import com.webtoapp.core.i18n.AppLanguage
import com.webtoapp.core.i18n.Strings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class AppStartupTest {

    @Test
    fun applicationStartsAndInitialisesLanguageAndServices() {
        val app = ApplicationProvider.getApplicationContext<AppModifierApplication>()

        assertNotNull(app.activationManager)
        assertNotNull(app.announcementManager)
        assertTrue(Strings.lang.code.isNotBlank())
        assertEquals(app, AppModifierApplication.getInstance())
    }

    @Test
    fun modifierStringsAreTranslatedForEverySupportedLanguage() {
        for (language in AppLanguage.entries) {
            Strings.setLanguage(language)
            assertTrue(language.code, Strings.appModifierSubtitle.isNotBlank())
            assertTrue(language.code, Strings.appModifierEmptyMessage.isNotBlank())
            assertTrue(language.code, Strings.btnCancel.isNotBlank())
        }
        Strings.setLanguage(AppLanguage.ENGLISH)
    }
}
