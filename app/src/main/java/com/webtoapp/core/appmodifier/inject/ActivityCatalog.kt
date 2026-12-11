package com.webtoapp.core.appmodifier.inject

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager

data class TargetActivity(
    val className: String,
    val declaredName: String,
    val aliasOf: String? = null,
    val launcher: Boolean = false,
    val exported: Boolean = false,
    val libraryOwned: Boolean = false
) {
    val shortName: String
        get() = declaredName.substringAfterLast('.').ifBlank { declaredName }

    val isAlias: Boolean get() = aliasOf != null
}

class ActivityCatalog(private val context: Context) {

    fun load(packageName: String): List<TargetActivity> {
        val activities: List<ActivityInfo> = try {
            readActivities(packageName).toList()
        } catch (error: Exception) {
            emptyList()
        }
        if (activities.isEmpty()) return emptyList()

        val launcherNames = launcherComponentNames(packageName)

        val mapped = activities.map { info ->
            val aliasTarget = info.targetActivity?.takeIf { it.isNotBlank() }
            val resolved = aliasTarget ?: info.name
            val declared = info.name
            TargetActivity(
                className = resolved,
                declaredName = declared,
                aliasOf = aliasTarget,
                launcher = launcherNames.contains(declared) || launcherNames.contains(resolved),
                exported = info.exported,
                libraryOwned = !isAppOwned(resolved, packageName) &&
                    !launcherNames.contains(declared)
            )
        }

        return mapped
            .distinctBy { it.declaredName }
            .sortedWith(
                compareByDescending<TargetActivity> { it.launcher }
                    .thenBy { it.libraryOwned }
                    .thenBy { it.shortName.lowercase() }
            )
    }

    private fun isAppOwned(className: String, packageName: String): Boolean =
        className == packageName || className.startsWith("$packageName.")

    private fun launcherComponentNames(packageName: String): Set<String> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved: List<android.content.pm.ResolveInfo> = try {
            context.packageManager.queryIntentActivities(intent, 0)
        } catch (error: Exception) {
            emptyList()
        }
        return resolved
            .map { it.activityInfo }
            .filter { it.packageName == packageName }
            .map { it.name }
            .toSet()
    }

    @Suppress("DEPRECATION")
    private fun readActivities(packageName: String): Array<ActivityInfo> {
        val info = context.packageManager.getPackageInfo(packageName, PackageManager.GET_ACTIVITIES)
        return info.activities ?: emptyArray()
    }

    fun launcherActivity(packageName: String): String? {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setPackage(packageName)
        val resolved = try {
            context.packageManager.resolveActivity(intent, 0)
        } catch (error: Exception) {
            null
        }
        val component: ComponentName? = resolved?.activityInfo?.let {
            ComponentName(it.packageName, it.name)
        }
        return component?.className
    }
}
