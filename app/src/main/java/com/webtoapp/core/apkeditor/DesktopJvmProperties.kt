package com.webtoapp.core.apkeditor

object DesktopJvmProperties {

    fun apply() {
        ensure("os.name", "Linux")
        ensure("os.arch", "aarch64")
        ensure("sun.arch.data.model", "64")
        ensure("java.version", "17")
        ensure("file.separator", "/")
        ensure("path.separator", ":")
    }

    private fun ensure(key: String, fallback: String) {
        if (System.getProperty(key).isNullOrBlank()) {
            runCatching { System.setProperty(key, fallback) }
        }
    }
}
