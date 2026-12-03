package com.craftbot.app.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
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

data class AntigravityAccountStatus(
    val bridgeOnline: Boolean,
    val signedIn: Boolean,
    val email: String = "",
    val error: String? = null
)

/**
 * Connects to the local AgentOS Antigravity bridge (`agy_ide_bridge`, default 127.0.0.1:1236 or 1238)
 * to reuse the user's Antigravity OAuth login instead of requiring a separate API key.
 */
object AntigravityClient {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private fun Request.Builder.applyBridgeToken(token: String): Request.Builder {
        if (token.isNotBlank()) {
            addHeader("X-Antigem-Token", token)
        }
        return this
    }

    suspend fun checkAccountStatus(bridgeUrl: String, token: String): AntigravityAccountStatus =
        withContext(Dispatchers.IO) {
            runCatching {
                val base = bridgeUrl.trimEnd('/')
                val req = Request.Builder()
                    .url("$base/api/agy/accounts")
                    .applyBridgeToken(token)
                    .get()
                    .build()

                client.newCall(req).execute().use { resp ->
                    val raw = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        return@runCatching AntigravityAccountStatus(
                            bridgeOnline = true,
                            signedIn = false,
                            error = "Bridge HTTP ${resp.code}"
                        )
                    }
                    val root = json.parseToJsonElement(raw).jsonObject
                    val cur = root["current"]?.jsonObject
                    val signedIn = cur?.get("signedIn")?.jsonPrimitive?.content?.toBooleanStrictOrNull() ?: false
                    val email = cur?.get("email")?.jsonPrimitive?.content.orEmpty()
                    val err = cur?.get("error")?.jsonPrimitive?.content?.takeIf { it.isNotBlank() }
                    AntigravityAccountStatus(
                        bridgeOnline = true,
                        signedIn = signedIn,
                        email = email,
                        error = err
                    )
                }
            }.getOrElse { e ->
                AntigravityAccountStatus(
                    bridgeOnline = false,
                    signedIn = false,
                    error = e.message ?: "AgentOS bridge not reachable at $bridgeUrl"
                )
            }
        }

    suspend fun getLoginUrl(bridgeUrl: String, token: String): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val base = bridgeUrl.trimEnd('/')
                val req = Request.Builder()
                    .url("$base/api/auth/login-url")
                    .applyBridgeToken(token)
                    .get()
                    .build()

                client.newCall(req).execute().use { resp ->
                    val raw = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        error("Bridge login-url HTTP ${resp.code}: ${raw.take(150)}")
                    }
                    val root = json.parseToJsonElement(raw).jsonObject
                    root["url"]?.jsonPrimitive?.content
                        ?: root["loginUrl"]?.jsonPrimitive?.content
                        ?: error("No login URL returned by bridge")
                }
            }
        }

    suspend fun requestNextAction(
        bridgeUrl: String,
        token: String,
        goal: String,
        visibleLabels: List<String>,
        screenshotBase64: String?
    ): Result<AiActionResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val base = bridgeUrl.trimEnd('/')
            val payload = buildJsonObject {
                put("goal", goal)
                put("visible_labels", visibleLabels.joinToString(", "))
                if (!screenshotBase64.isNullOrBlank()) {
                    put("screenshot_base64", screenshotBase64)
                }
                put(
                    "prompt",
                    "Return ONLY JSON: {\"action\":\"tap|drag|type|wait|done\",\"x\":0,\"y\":0,\"x2\":0,\"y2\":0,\"text\":\"\",\"reason\":\"...\"}. Goal: $goal. Labels: ${visibleLabels.joinToString(", ")}"
                )
            }

            // TODO: Verify exact bridge step/hub endpoint for CraftBot AI actions against your running AgentOS version.
            val req = Request.Builder()
                .url("$base/api/agy/step")
                .applyBridgeToken(token)
                .post(payload.toString().toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    error("Antigravity bridge HTTP ${resp.code}: ${raw.take(200)}")
                }
                val cleaned = raw.trim()
                    .removePrefix("```json")
                    .removePrefix("```")
                    .removeSuffix("```")
                    .trim()
                json.decodeFromString(AiActionResponse.serializer(), cleaned)
            }
        }
    }
}
