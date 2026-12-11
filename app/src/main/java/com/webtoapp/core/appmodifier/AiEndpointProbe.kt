package com.webtoapp.core.appmodifier

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

object AiEndpointProbe {

    private const val DEFAULT_MODEL = "gpt-4o-mini"
    private const val TIMEOUT_MS = 30000

    sealed class Outcome {
        data class Success(val reply: String) : Outcome()
        data class Failure(val message: String) : Outcome()
    }

    suspend fun probe(endpoint: String, key: String, model: String): Outcome =
        withContext(Dispatchers.IO) {
            try {
                val payload = JsonObject().apply {
                    addProperty("model", model.ifBlank { DEFAULT_MODEL })
                    add(
                        "messages",
                        JsonArray().apply {
                            add(
                                JsonObject().apply {
                                    addProperty("role", "user")
                                    addProperty("content", "ping")
                                }
                            )
                        }
                    )
                }

                val connection = (URL(normalize(endpoint)).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = TIMEOUT_MS
                    readTimeout = TIMEOUT_MS
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    setRequestProperty("Accept", "application/json")
                    if (key.isNotBlank()) {
                        setRequestProperty("Authorization", "Bearer ${key.trim()}")
                    }
                }

                try {
                    connection.outputStream.use { it.write(payload.toString().toByteArray()) }
                    val code = connection.responseCode
                    val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                    val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()

                    if (code !in 200..299) {
                        val detail = runCatching {
                            JsonParser.parseString(body)
                                .asJsonObject.getAsJsonObject("error")
                                ?.get("message")?.asString
                        }.getOrNull()
                        return@withContext Outcome.Failure(detail?.takeIf { it.isNotBlank() } ?: "HTTP $code")
                    }

                    val reply = runCatching {
                        JsonParser.parseString(body)
                            .asJsonObject.getAsJsonArray("choices")
                            ?.firstOrNull()
                            ?.asJsonObject
                            ?.getAsJsonObject("message")
                            ?.get("content")?.asString
                    }.getOrNull()

                    Outcome.Success(reply?.takeIf { it.isNotBlank() } ?: "HTTP $code")
                } finally {
                    connection.disconnect()
                }
            } catch (e: Exception) {
                Outcome.Failure(e.message ?: e.javaClass.simpleName)
            }
        }

    fun normalize(raw: String): String {
        var value = raw.trim()
        if (value.isEmpty()) return "https://api.openai.com/v1/chat/completions"
        while (value.endsWith("/")) value = value.dropLast(1)
        return when {
            value.contains("/chat/completions") || value.contains("/responses") -> value
            value.endsWith("/v1") -> "$value/chat/completions"
            else -> "$value/v1/chat/completions"
        }
    }
}
