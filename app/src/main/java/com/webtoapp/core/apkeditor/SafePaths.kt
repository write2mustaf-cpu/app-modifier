package com.webtoapp.core.apkeditor

import java.io.File

object SafePaths {

    fun resolve(root: File, relative: String): File {
        val rootCanonical = root.canonicalFile
        val target = File(rootCanonical, relative).canonicalFile
        if (target != rootCanonical && !target.path.startsWith(rootCanonical.path + File.separator)) {
            throw ApkSourceException("path escapes the project directory: $relative")
        }
        return target
    }

    fun relative(root: File, file: File): String {
        val rootPath = root.canonicalFile.toPath()
        val filePath = file.canonicalFile.toPath()
        if (!filePath.startsWith(rootPath)) throw ApkSourceException("file is outside the project directory")
        return rootPath.relativize(filePath).toString().replace(File.separatorChar, '/')
    }

    fun ensureParent(file: File): File {
        file.parentFile?.mkdirs()
        return file
    }
}
