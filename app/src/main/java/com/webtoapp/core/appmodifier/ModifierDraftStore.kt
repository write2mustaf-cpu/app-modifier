package com.webtoapp.core.appmodifier

import android.content.Context
import java.io.File

class ModifierDraftStore(context: Context, packageName: String) {

    private val file = File(context.filesDir, "modifier_draft_${sanitize(packageName)}.json")

    private fun sanitize(name: String): String =
        name.map { if (it.isLetterOrDigit() || it == '.' || it == '_') it else '_' }.joinToString("")

    fun save(json: String) {
        runCatching {
            val temp = File(file.parentFile, "${file.name}.tmp")
            temp.writeText(json)
            if (!temp.renameTo(file)) {
                file.writeText(json)
                temp.delete()
            }
        }
    }

    fun load(): String? = runCatching {
        file.takeIf { it.exists() }?.readText()?.takeIf { it.isNotBlank() }
    }.getOrNull()

    fun clear() {
        runCatching { file.delete() }
    }
}
