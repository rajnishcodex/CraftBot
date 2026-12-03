package com.craftbot.app.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

@Serializable
data class AiActionResponse(
    val action: String,
    val x: Float? = null,
    val y: Float? = null,
    val x2: Float? = null,
    val y2: Float? = null,
    val text: String? = null,
    val reason: String = ""
)

/**
 * Optional Claude API client. Only invoked when the user enables AI Mode
 * and provides their own Anthropic API key in Settings.
 */
object ClaudeClient {

    private const val ENDPOINT = "https://api.anthropic.com/v1/messages"
    private const val MODEL = "claude-3-5-sonnet-20241022"

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(40, TimeUnit.SECONDS)
        .build()

    suspend fun requestNextAction(
        apiKey: String,
        goal: String,
        visibleLabels: List<String>,
        screenshotBase64: String?
    ): Result<AiActionResponse> = withContext(Dispatchers.IO) {
        runCatching {
            require(apiKey.isNotBlank()) { "Claude API key is empty" }

            val systemPrompt = """
                You are CraftBot operating the Free Fire MAX Craftland editor.
                Return ONLY a single JSON object (no markdown) matching:
                {"action":"tap|drag|type|wait|done","x":0,"y":0,"x2":0,"y2":0,"text":"","reason":"..."}
                Never interact with passwords, OTPs, purchases, diamonds, or PUBLISH without human approval.
            """.trimIndent()

            val contentArray: JsonArray = buildJsonArray {
                if (!screenshotBase64.isNullOrBlank()) {
                    addJsonObject {
                        put("type", "image")
                        put("source", buildJsonObject {
                            put("type", "base64")
                            put("media_type", "image/jpeg")
                            put("data", screenshotBase64)
                        })
                    }
                }
                addJsonObject {
                    put("type", "text")
                    put(
                        "text",
                        "Goal: $goal\nVisible UI labels: ${visibleLabels.joinToString(", ")}\nReply with next JSON action."
                    )
                }
            }

            val bodyJson: JsonObject = buildJsonObject {
                put("model", MODEL)
                put("max_tokens", 256)
                put("system", systemPrompt)
                put("messages", buildJsonArray {
                    addJsonObject {
                        put("role", "user")
                        put("content", contentArray)
                    }
                })
            }

            val request = Request.Builder()
                .url(ENDPOINT)
                .addHeader("x-api-key", apiKey)
                .addHeader("anthropic-version", "2023-06-01")
                .addHeader("content-type", "application/json")
                .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    error("Claude API HTTP ${response.code}: ${raw.take(200)}")
                }
                val root = json.parseToJsonElement(raw).jsonObject
                val textBlock = root["content"]?.jsonArray
                    ?.firstOrNull()?.jsonObject
                    ?.get("text")?.jsonPrimitive?.content
                    ?: error("Empty Claude response")

                val cleaned = textBlock.trim()
                    .removePrefix("```json")
                    .removePrefix("```")
                    .removeSuffix("```")
                    .trim()

                json.decodeFromString(AiActionResponse.serializer(), cleaned)
            }
        }
    }
}
