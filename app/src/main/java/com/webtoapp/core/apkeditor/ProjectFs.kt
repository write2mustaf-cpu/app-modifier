package com.webtoapp.core.apkeditor

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class FileNode(
    val path: String,
    val name: String,
    val isDirectory: Boolean,
    val size: Long,
    val children: List<FileNode> = emptyList()
)

data class SearchHit(
    val path: String,
    val line: Int,
    val preview: String
)

object ProjectFs {

    const val MAX_TEXT_BYTES = 8 * 1024 * 1024L
    private const val MAX_SEARCH_FILE_BYTES = 2 * 1024 * 1024
    private const val MAX_SEARCH_HITS = 500

    private val textExtensions = setOf(
        "xml", "smali", "json", "txt", "yml", "yaml", "properties", "java", "kt", "js", "html",
        "css", "md", "csv", "pro", "gradle", "MF", "version", "map", "cfg", "ini", "sql"
    )

    fun isTextFile(name: String): Boolean {
        val extension = name.substringAfterLast('.', "")
        return extension in textExtensions || name == "apktool.yml"
    }

    fun isImageFile(name: String): Boolean {
        val extension = name.substringAfterLast('.', "").lowercase()
        return extension in setOf("png", "jpg", "jpeg", "webp", "gif", "bmp")
    }

    fun tree(root: File, maxDepth: Int = 10): FileNode = buildNode(root, "", 0, maxDepth)

    private fun buildNode(dir: File, relative: String, depth: Int, maxDepth: Int): FileNode {
        val children = (dir.listFiles() ?: emptyArray())
            .sortedWith(compareByDescending<File> { it.isDirectory }.thenBy { it.name.lowercase() })
            .map { child ->
                val childRelative = if (relative.isEmpty()) child.name else "$relative/${child.name}"
                if (child.isDirectory) {
                    if (depth + 1 > maxDepth) {
                        FileNode(childRelative, child.name, true, 0L, emptyList())
                    } else {
                        buildNode(child, childRelative, depth + 1, maxDepth)
                    }
                } else {
                    FileNode(childRelative, child.name, false, child.length())
                }
            }
        return FileNode(relative, dir.name, true, 0L, children)
    }

    suspend fun readText(root: File, relative: String): String = withContext(Dispatchers.IO) {
        val file = SafePaths.resolve(root, relative)
        if (!file.exists()) throw ApkSourceException("file not found: $relative")
        if (file.length() > MAX_TEXT_BYTES) throw ApkSourceException("file is too large to edit as text")
        file.readText()
    }

    suspend fun readBytes(root: File, relative: String, maxBytes: Long = MAX_TEXT_BYTES): ByteArray =
        withContext(Dispatchers.IO) {
            val file = SafePaths.resolve(root, relative)
            if (!file.exists()) throw ApkSourceException("file not found: $relative")
            if (file.length() > maxBytes) throw ApkSourceException("file is too large to open")
            file.readBytes()
        }

    suspend fun writeText(root: File, relative: String, text: String) = withContext(Dispatchers.IO) {
        val file = SafePaths.resolve(root, relative)
        SafePaths.ensureParent(file)
        file.writeText(text)
    }

    suspend fun writeBytes(root: File, relative: String, bytes: ByteArray) = withContext(Dispatchers.IO) {
        val file = SafePaths.resolve(root, relative)
        SafePaths.ensureParent(file)
        file.writeBytes(bytes)
    }

    suspend fun search(
        root: File,
        query: String,
        useRegex: Boolean,
        caseSensitive: Boolean,
        includeBinaryNames: Boolean = false
    ): List<SearchHit> = withContext(Dispatchers.IO) {
        if (query.isEmpty()) return@withContext emptyList()
        val pattern = buildPattern(query, useRegex, caseSensitive)
        val hits = mutableListOf<SearchHit>()
        val stack = ArrayDeque<File>()
        stack.addLast(root)
        while (stack.isNotEmpty() && hits.size < MAX_SEARCH_HITS) {
            val current = stack.removeLast()
            val children = current.listFiles() ?: continue
            for (child in children) {
                if (child.isDirectory) {
                    stack.addLast(child)
                    continue
                }
                if (!includeBinaryNames && !isTextFile(child.name)) continue
                if (child.length() > MAX_SEARCH_FILE_BYTES) continue
                val relative = SafePaths.relative(root, child)
                val lines = runCatching { child.readLines() }.getOrNull() ?: continue
                for ((index, line) in lines.withIndex()) {
                    if (pattern.containsMatchIn(line)) {
                        hits += SearchHit(relative, index + 1, line.trim().take(240))
                        if (hits.size >= MAX_SEARCH_HITS) break
                    }
                }
            }
        }
        hits
    }

    suspend fun replaceAll(
        root: File,
        query: String,
        replacement: String,
        useRegex: Boolean,
        caseSensitive: Boolean,
        onBeforeWrite: suspend (String) -> Unit
    ): Int = withContext(Dispatchers.IO) {
        if (query.isEmpty()) return@withContext 0
        val pattern = buildPattern(query, useRegex, caseSensitive)
        var changedFiles = 0
        val stack = ArrayDeque<File>()
        stack.addLast(root)
        while (stack.isNotEmpty()) {
            val current = stack.removeLast()
            val children = current.listFiles() ?: continue
            for (child in children) {
                if (child.isDirectory) {
                    stack.addLast(child)
                    continue
                }
                if (!isTextFile(child.name)) continue
                if (child.length() > MAX_SEARCH_FILE_BYTES) continue
                val text = runCatching { child.readText() }.getOrNull() ?: continue
                if (!pattern.containsMatchIn(text)) continue
                val relative = SafePaths.relative(root, child)
                onBeforeWrite(relative)
                child.writeText(pattern.replace(text, replacement))
                changedFiles++
            }
        }
        changedFiles
    }

    private fun buildPattern(query: String, useRegex: Boolean, caseSensitive: Boolean): Regex {
        val raw = if (useRegex) query else Regex.escape(query)
        val options = if (caseSensitive) emptySet() else setOf(RegexOption.IGNORE_CASE)
        return Regex(raw, options)
    }
}
