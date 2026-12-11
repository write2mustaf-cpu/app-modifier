package com.webtoapp.core.appmodifier.inject

import java.io.File
import java.util.zip.ZipFile

object InjectionInspector {

    private val DEX_PATTERN = Regex("^classes\\d*\\.dex$")

    fun readIndexes(apk: File): List<DexClassIndex> {
        if (!apk.exists()) return emptyList()
        return try {
            ZipFile(apk).use { zip ->
                zip.entries()
                    .toList()
                    .filter { DEX_PATTERN.matches(it.name) }
                    .sortedBy { it.name }
                    .mapNotNull { entry ->
                        try {
                            DexClassIndex.parse(entry.name, zip.getInputStream(entry).readBytes())
                        } catch (error: Exception) {
                            null
                        }
                    }
            }
        } catch (error: Exception) {
            emptyList()
        }
    }

    fun inspect(apk: File, targets: List<String>): List<InjectionPlanEntry> {
        if (targets.isEmpty()) return emptyList()
        return InjectionPlanner.plan(targets, readIndexes(apk))
    }
}
