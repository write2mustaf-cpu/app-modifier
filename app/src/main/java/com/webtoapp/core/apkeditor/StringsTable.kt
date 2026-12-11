package com.webtoapp.core.apkeditor

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.OutputKeys
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult

data class StringEntry(
    val name: String,
    val value: String
)

data class StringsFileInfo(
    val relativePath: String,
    val locale: String
)

object StringsTable {

    val supportedLocales = listOf("values", "values-ar", "values-de", "values-es", "values-fr", "values-ja", "values-ko", "values-pt", "values-ru", "values-zh")

    fun listFiles(root: File): List<StringsFileInfo> {
        val res = File(root, "res")
        if (!res.exists()) return emptyList()
        return (res.listFiles() ?: emptyArray())
            .filter { it.isDirectory && it.name.startsWith("values") }
            .mapNotNull { dir ->
                val file = File(dir, "strings.xml")
                if (!file.exists()) return@mapNotNull null
                StringsFileInfo("res/${dir.name}/strings.xml", dir.name.removePrefix("values").removePrefix("-").ifEmpty { "default" })
            }
            .sortedBy { it.relativePath }
    }

    fun read(root: File, relativePath: String): List<StringEntry> {
        val file = SafePaths.resolve(root, relativePath)
        if (!file.exists()) return emptyList()
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val nodes = document.getElementsByTagName("string")
        val entries = mutableListOf<StringEntry>()
        for (index in 0 until nodes.length) {
            val element = nodes.item(index) as? Element ?: continue
            val name = element.getAttribute("name")
            if (name.isBlank()) continue
            entries += StringEntry(name, element.textContent ?: "")
        }
        return entries
    }

    fun write(root: File, relativePath: String, entries: List<StringEntry>) {
        val file = SafePaths.resolve(root, relativePath)
        val factory = DocumentBuilderFactory.newInstance()
        val document = if (file.exists()) {
            factory.newDocumentBuilder().parse(file)
        } else {
            factory.newDocumentBuilder().newDocument().apply { appendChild(createElement("resources")) }
        }
        val nodes = document.getElementsByTagName("string")
        val existing = mutableMapOf<String, Element>()
        for (index in 0 until nodes.length) {
            val element = nodes.item(index) as? Element ?: continue
            existing[element.getAttribute("name")] = element
        }
        val resources = document.documentElement
        entries.forEach { entry ->
            val element = existing[entry.name]
            if (element != null) {
                element.textContent = entry.value
            } else {
                val created = document.createElement("string").apply {
                    setAttribute("name", entry.name)
                    textContent = entry.value
                }
                resources.appendChild(created)
            }
        }
        val transformer = TransformerFactory.newInstance().newTransformer().apply {
            setOutputProperty(OutputKeys.INDENT, "yes")
            setOutputProperty(OutputKeys.ENCODING, "utf-8")
        }
        SafePaths.ensureParent(file)
        transformer.transform(DOMSource(document), StreamResult(file))
    }

    fun addLocale(root: File, locale: String, entries: List<StringEntry>) {
        val relative = "res/values-$locale/strings.xml"
        val file = SafePaths.resolve(root, relative)
        if (file.exists()) {
            val merged = read(root, relative).associateBy { it.name }.toMutableMap()
            entries.forEach { merged[it.name] = it }
            write(root, relative, merged.values.toList())
        } else {
            write(root, relative, entries)
        }
    }

    suspend fun readAsync(root: File, relativePath: String): List<StringEntry> =
        withContext(Dispatchers.IO) { read(root, relativePath) }

    suspend fun writeAsync(root: File, relativePath: String, entries: List<StringEntry>) =
        withContext(Dispatchers.IO) { write(root, relativePath, entries) }
}
