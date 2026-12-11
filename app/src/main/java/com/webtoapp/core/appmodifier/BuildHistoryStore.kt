package com.webtoapp.core.appmodifier

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.util.UUID

data class BuildRecord(
    val id: String,
    val appName: String,
    val packageName: String,
    val apkPath: String,
    val sizeBytes: Long,
    val createdAt: Long
)

class BuildHistoryStore(context: Context) {

    private val file = File(context.filesDir, "build_history.json")
    private val gson = Gson()

    fun load(): List<BuildRecord> {
        val raw = runCatching { file.takeIf { it.exists() }?.readText() }.getOrNull()
        if (raw.isNullOrBlank()) return emptyList()
        val type = object : TypeToken<List<BuildRecord>>() {}.type
        val records = runCatching { gson.fromJson<List<BuildRecord>>(raw, type) }.getOrNull()
            ?: return emptyList()
        return records.filter { File(it.apkPath).exists() }
    }

    fun add(appName: String, packageName: String, apkPath: String): List<BuildRecord> {
        val record = BuildRecord(
            id = UUID.randomUUID().toString(),
            appName = appName,
            packageName = packageName,
            apkPath = apkPath,
            sizeBytes = File(apkPath).length(),
            createdAt = System.currentTimeMillis()
        )
        val updated = (listOf(record) + load())
            .distinctBy { it.apkPath }
            .take(MAX_RECORDS)
        persist(updated)
        return updated
    }

    fun remove(id: String): List<BuildRecord> {
        val updated = load().filterNot { it.id == id }
        persist(updated)
        return updated
    }

    private fun persist(records: List<BuildRecord>) {
        runCatching { file.writeText(gson.toJson(records)) }
    }

    private companion object {
        const val MAX_RECORDS = 15
    }
}
