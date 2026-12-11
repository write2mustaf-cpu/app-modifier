package com.webtoapp.core.apkeditor

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

data class EditorProject(
    val id: String,
    val name: String,
    val packageName: String,
    val versionName: String,
    val sourceLabel: String,
    val mode: String,
    val createdAt: Long,
    val updatedAt: Long,
    val lastOpenedAt: Long,
    val favorite: Boolean = false,
    val splitCount: Int = 0,
    val builtApk: String? = null,
    val buildSucceeded: Boolean? = null
) {
    val isFullUnpack: Boolean get() = mode == UnpackMode.FULL.name
}

data class FileChange(
    val path: String,
    val changedAt: Long,
    val size: Long
)

data class DiffLine(
    val kind: DiffKind,
    val text: String,
    val oldLine: Int,
    val newLine: Int
)

enum class DiffKind { SAME, ADDED, REMOVED }

class ProjectStore(private val context: Context) {

    private val gson = Gson()

    val root: File get() = File(context.filesDir, "apk_editor").apply { mkdirs() }

    fun projectDir(project: EditorProject): File = File(root, project.id)
    fun workDir(project: EditorProject): File = File(projectDir(project), "work")
    fun splitsDir(project: EditorProject): File = File(projectDir(project), "splits")
    fun originalDir(project: EditorProject): File = File(projectDir(project), "original")
    fun outDir(project: EditorProject): File = File(projectDir(project), "out")
    private fun metaFile(project: EditorProject): File = File(projectDir(project), "project.json")
    private fun changesFile(project: EditorProject): File = File(projectDir(project), "changes.json")

    suspend fun list(): List<EditorProject> = withContext(Dispatchers.IO) {
        val dirs = root.listFiles { file -> file.isDirectory } ?: return@withContext emptyList()
        dirs.mapNotNull { dir -> readMeta(File(dir, "project.json")) }
            .sortedWith(compareByDescending<EditorProject> { it.favorite }.thenByDescending { it.lastOpenedAt })
    }

    fun find(id: String): EditorProject? = readMeta(File(File(root, id), "project.json"))

    suspend fun create(
        name: String,
        packageName: String,
        versionName: String,
        sourceLabel: String,
        mode: UnpackMode,
        splitCount: Int
    ): EditorProject = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val project = EditorProject(
            id = UUID.randomUUID().toString(),
            name = name.ifBlank { packageName.ifBlank { "project" } },
            packageName = packageName,
            versionName = versionName,
            sourceLabel = sourceLabel,
            mode = mode.name,
            createdAt = now,
            updatedAt = now,
            lastOpenedAt = now,
            splitCount = splitCount
        )
        projectDir(project).mkdirs()
        workDir(project).mkdirs()
        save(project)
        project
    }

    suspend fun save(project: EditorProject) = withContext(Dispatchers.IO) {
        metaFile(project).writeText(gson.toJson(project.copy(updatedAt = System.currentTimeMillis())))
    }

    suspend fun touch(project: EditorProject): EditorProject = withContext(Dispatchers.IO) {
        val updated = project.copy(lastOpenedAt = System.currentTimeMillis())
        save(updated)
        updated
    }

    suspend fun setFavorite(project: EditorProject, favorite: Boolean): EditorProject = withContext(Dispatchers.IO) {
        val updated = project.copy(favorite = favorite)
        save(updated)
        updated
    }

    suspend fun delete(project: EditorProject) = withContext(Dispatchers.IO) {
        projectDir(project).deleteRecursively()
        Unit
    }

    suspend fun duplicateSource(project: EditorProject, source: File) = withContext(Dispatchers.IO) {
        val target = File(projectDir(project), "source.apk")
        if (!target.exists() || target.length() != source.length()) source.copyTo(target, overwrite = true)
        target
    }

    fun sourceApk(project: EditorProject): File = File(projectDir(project), "source.apk")

    fun changedFiles(project: EditorProject): List<FileChange> = readChanges(project).values.sortedByDescending { it.changedAt }

    fun isChanged(project: EditorProject, relativePath: String): Boolean =
        readChanges(project).containsKey(relativePath)

    suspend fun backupBeforeWrite(project: EditorProject, relativePath: String) = withContext(Dispatchers.IO) {
        val changes = readChanges(project).toMutableMap()
        if (changes.containsKey(relativePath)) return@withContext
        val current = SafePaths.resolve(workDir(project), relativePath)
        if (!current.exists()) return@withContext
        val backup = SafePaths.resolve(originalDir(project), relativePath)
        SafePaths.ensureParent(backup)
        current.copyTo(backup, overwrite = true)
        changes[relativePath] = FileChange(relativePath, System.currentTimeMillis(), current.length())
        writeChanges(project, changes)
    }

    suspend fun restoreFile(project: EditorProject, relativePath: String): Boolean = withContext(Dispatchers.IO) {
        val backup = SafePaths.resolve(originalDir(project), relativePath)
        if (!backup.exists()) return@withContext false
        val target = SafePaths.resolve(workDir(project), relativePath)
        SafePaths.ensureParent(target)
        backup.copyTo(target, overwrite = true)
        val changes = readChanges(project).toMutableMap()
        changes.remove(relativePath)
        writeChanges(project, changes)
        backup.delete()
        true
    }

    suspend fun diff(project: EditorProject, relativePath: String): List<DiffLine> = withContext(Dispatchers.IO) {
        val original = SafePaths.resolve(originalDir(project), relativePath)
        val current = SafePaths.resolve(workDir(project), relativePath)
        val oldText = if (original.exists()) original.readText() else ""
        val newText = if (current.exists()) current.readText() else ""
        LineDiff.compute(oldText.lines(), newText.lines())
    }

    fun totalSize(project: EditorProject): Long = projectDir(project).walkTopDown()
        .filter { it.isFile }
        .sumOf { it.length() }

    private fun readChanges(project: EditorProject): Map<String, FileChange> {
        val file = changesFile(project)
        if (!file.exists()) return emptyMap()
        return runCatching {
            val type = object : TypeToken<Map<String, FileChange>>() {}.type
            gson.fromJson<Map<String, FileChange>>(file.readText(), type) ?: emptyMap()
        }.getOrDefault(emptyMap())
    }

    private fun writeChanges(project: EditorProject, changes: Map<String, FileChange>) {
        changesFile(project).writeText(gson.toJson(changes))
    }

    private fun readMeta(file: File): EditorProject? {
        if (!file.exists()) return null
        return runCatching { gson.fromJson(file.readText(), EditorProject::class.java) }.getOrNull()
    }
}

object LineDiff {

    private const val MAX_LINES = 20000

    fun compute(oldLines: List<String>, newLines: List<String>): List<DiffLine> {
        if (oldLines.size > MAX_LINES || newLines.size > MAX_LINES) {
            return newLines.mapIndexed { index, line -> DiffLine(DiffKind.SAME, line, index + 1, index + 1) }
        }
        val table = lcsTable(oldLines, newLines)
        val result = mutableListOf<DiffLine>()
        var i = 0
        var j = 0
        while (i < oldLines.size && j < newLines.size) {
            when {
                oldLines[i] == newLines[j] -> {
                    result += DiffLine(DiffKind.SAME, oldLines[i], i + 1, j + 1)
                    i++
                    j++
                }
                table[i + 1][j] >= table[i][j + 1] -> {
                    result += DiffLine(DiffKind.REMOVED, oldLines[i], i + 1, 0)
                    i++
                }
                else -> {
                    result += DiffLine(DiffKind.ADDED, newLines[j], 0, j + 1)
                    j++
                }
            }
        }
        while (i < oldLines.size) {
            result += DiffLine(DiffKind.REMOVED, oldLines[i], i + 1, 0)
            i++
        }
        while (j < newLines.size) {
            result += DiffLine(DiffKind.ADDED, newLines[j], 0, j + 1)
            j++
        }
        return result
    }

    private fun lcsTable(a: List<String>, b: List<String>): Array<IntArray> {
        val table = Array(a.size + 1) { IntArray(b.size + 1) }
        for (i in a.size - 1 downTo 0) {
            for (j in b.size - 1 downTo 0) {
                table[i][j] = if (a[i] == b[j]) table[i + 1][j + 1] + 1 else maxOf(table[i + 1][j], table[i][j + 1])
            }
        }
        return table
    }
}
