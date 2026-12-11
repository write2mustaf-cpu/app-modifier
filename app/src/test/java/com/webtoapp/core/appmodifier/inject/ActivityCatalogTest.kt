package com.webtoapp.core.appmodifier.inject

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ActivityCatalogTest {

    private val packageName = "com.example.app"

    private fun installPackage(): Context {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val shadow = shadowOf(context.packageManager)
        val pkg = packageName

        val launcher = ComponentName(packageName, "$packageName.MainActivity")
        shadow.addActivityIfNotPresent(launcher)
        shadow.addIntentFilterForActivity(
            launcher,
            IntentFilter(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
        )

        shadow.addOrUpdateActivity(
            ActivityInfo().apply {
                name = "$pkg.SettingsActivity"
                packageName = pkg
                exported = true
            }
        )
        shadow.addOrUpdateActivity(
            ActivityInfo().apply {
                name = "$pkg.Shortcut"
                packageName = pkg
                targetActivity = "$pkg.MainActivity"
            }
        )
        shadow.addOrUpdateActivity(
            ActivityInfo().apply {
                name = "com.otherlib.LibraryActivity"
                packageName = pkg
            }
        )
        return context
    }

    @Test
    fun theLauncherActivityIsListedFirstAndFlagged() {
        val activities = ActivityCatalog(installPackage()).load(packageName)

        assertTrue("the catalog must not be empty", activities.isNotEmpty())
        assertEquals("$packageName.MainActivity", activities.first().className)
        assertTrue(activities.first().launcher)
    }

    @Test
    fun anActivityAliasResolvesToItsTargetAndIsMarked() {
        val activities = ActivityCatalog(installPackage()).load(packageName)
        val alias = activities.first { it.declaredName == "$packageName.Shortcut" }

        assertTrue(alias.isAlias)
        assertEquals("$packageName.MainActivity", alias.aliasOf)
        assertEquals(
            "the hook must attach to the real activity, not the alias name",
            "$packageName.MainActivity",
            alias.className
        )
    }

    @Test
    fun foreignPackageActivitiesAreMarkedAsLibraryOwned() {
        val activities = ActivityCatalog(installPackage()).load(packageName)
        val library = activities.first { it.className == "com.otherlib.LibraryActivity" }
        val own = activities.first { it.className == "$packageName.SettingsActivity" }

        assertTrue(library.libraryOwned)
        assertFalse(own.libraryOwned)
    }

    @Test
    fun shortNameAndFullPathAreBothAvailable() {
        val activities = ActivityCatalog(installPackage()).load(packageName)
        val settings = activities.first { it.className == "$packageName.SettingsActivity" }

        assertEquals("SettingsActivity", settings.shortName)
        assertEquals("$packageName.SettingsActivity", settings.className)
    }

    @Test
    fun anUnknownPackageYieldsAnEmptyCatalogInsteadOfCrashing() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        assertTrue(ActivityCatalog(context).load("com.example.not.installed").isEmpty())
    }
}
