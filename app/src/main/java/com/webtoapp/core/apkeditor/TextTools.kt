package com.webtoapp.core.apkeditor

import com.google.gson.JsonParser
import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory

data class ValidationResult(
    val ok: Boolean,
    val line: Int = 0,
    val column: Int = 0,
    val message: String = ""
)

data class TextSpan(
    val start: Int,
    val end: Int,
    val type: SpanType
)

enum class SpanType { COMMENT, STRING, NUMBER, TAG, ATTRIBUTE, KEYWORD }

enum class HighlightKind { XML, JSON, SMALI, PROPERTIES, PLAIN }

object TextTools {

    fun kindOf(fileName: String): HighlightKind {
        val extension = fileName.substringAfterLast('.', "").lowercase()
        return when {
            extension == "xml" -> HighlightKind.XML
            extension == "json" -> HighlightKind.JSON
            extension == "smali" -> HighlightKind.SMALI
            extension == "properties" || extension == "yml" || extension == "yaml" -> HighlightKind.PROPERTIES
            else -> HighlightKind.PLAIN
        }
    }

    fun validate(fileName: String, text: String): ValidationResult? {
        val extension = fileName.substringAfterLast('.', "").lowercase()
        return when (extension) {
            "xml" -> validateXml(text)
            "json" -> validateJson(text)
            else -> null
        }
    }

    fun validateXml(text: String): ValidationResult {
        return try {
            val factory = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
            val builder = factory.newDocumentBuilder()
            builder.setErrorHandler(object : org.xml.sax.ErrorHandler {
                override fun warning(exception: org.xml.sax.SAXParseException) = Unit
                override fun error(exception: org.xml.sax.SAXParseException) = throw exception
                override fun fatalError(exception: org.xml.sax.SAXParseException) = throw exception
            })
            builder.parse(org.xml.sax.InputSource(StringReader(text)))
            ValidationResult(true)
        } catch (e: org.xml.sax.SAXParseException) {
            ValidationResult(false, e.lineNumber, e.columnNumber, e.message ?: "invalid xml")
        } catch (e: Exception) {
            ValidationResult(false, 0, 0, e.message ?: "invalid xml")
        }
    }

    fun validateJson(text: String): ValidationResult {
        return try {
            JsonParser.parseString(text)
            ValidationResult(true)
        } catch (e: Exception) {
            val message = e.message ?: "invalid json"
            val lineMatch = Regex("line (\\d+)").find(message)
            val columnMatch = Regex("column (\\d+)").find(message)
            ValidationResult(
                false,
                lineMatch?.groupValues?.get(1)?.toIntOrNull() ?: 0,
                columnMatch?.groupValues?.get(1)?.toIntOrNull() ?: 0,
                message
            )
        }
    }

    fun highlight(text: String, kind: HighlightKind): List<TextSpan> {
        val spans = mutableListOf<TextSpan>()
        when (kind) {
            HighlightKind.XML -> highlightXml(text, spans)
            HighlightKind.JSON -> highlightJson(text, spans)
            HighlightKind.SMALI -> highlightSmali(text, spans)
            HighlightKind.PROPERTIES -> highlightProperties(text, spans)
            HighlightKind.PLAIN -> Unit
        }
        return spans
    }

    private fun highlightXml(text: String, spans: MutableList<TextSpan>) {
        var index = 0
        while (index < text.length) {
            when {
                text.startsWith("<!--", index) -> {
                    val end = text.indexOf("-->", index).let { if (it < 0) text.length else it + 3 }
                    spans += TextSpan(index, end, SpanType.COMMENT)
                    index = end
                }
                text[index] == '<' -> {
                    val end = text.indexOf('>', index).let { if (it < 0) text.length else it + 1 }
                    spans += TextSpan(index, end, SpanType.TAG)
                    var cursor = index
                    while (cursor < end) {
                        val quote = text.indexOf('"', cursor)
                        if (quote < 0 || quote >= end) break
                        val closing = text.indexOf('"', quote + 1)
                        if (closing < 0 || closing >= end) break
                        spans += TextSpan(quote, closing + 1, SpanType.STRING)
                        cursor = closing + 1
                    }
                    index = end
                }
                else -> index++
            }
        }
    }

    private fun highlightJson(text: String, spans: MutableList<TextSpan>) {
        var index = 0
        while (index < text.length) {
            val char = text[index]
            when {
                char == '"' -> {
                    var end = index + 1
                    while (end < text.length && text[end] != '"') {
                        if (text[end] == '\\') end++
                        end++
                    }
                    spans += TextSpan(index, (end + 1).coerceAtMost(text.length), SpanType.STRING)
                    index = end + 1
                }
                char.isDigit() || (char == '-' && index + 1 < text.length && text[index + 1].isDigit()) -> {
                    var end = index + 1
                    while (end < text.length && (text[end].isDigit() || text[end] in ".eE+-")) end++
                    spans += TextSpan(index, end, SpanType.NUMBER)
                    index = end
                }
                text.startsWith("//", index) -> {
                    val end = text.indexOf('\n', index).let { if (it < 0) text.length else it }
                    spans += TextSpan(index, end, SpanType.COMMENT)
                    index = end
                }
                else -> index++
            }
        }
    }

    private fun highlightSmali(text: String, spans: MutableList<TextSpan>) {
        text.lineSequence().forEach { line ->
            val trimmed = line.trimStart()
            if (trimmed.startsWith("#")) return@forEach
            if (trimmed.startsWith(".")) {
                val start = text.indexOf(line)
                spans += TextSpan(start, start + trimmed.length, SpanType.KEYWORD)
            }
        }
    }

    private fun highlightProperties(text: String, spans: MutableList<TextSpan>) {
        var offset = 0
        text.lineSequence().forEach { line ->
            val trimmed = line.trimStart()
            when {
                trimmed.startsWith("#") || trimmed.startsWith("//") ->
                    spans += TextSpan(offset, offset + line.length, SpanType.COMMENT)
                line.contains(':') -> {
                    val colon = line.indexOf(':')
                    spans += TextSpan(offset, offset + colon, SpanType.ATTRIBUTE)
                }
            }
            offset += line.length + 1
        }
    }
}
