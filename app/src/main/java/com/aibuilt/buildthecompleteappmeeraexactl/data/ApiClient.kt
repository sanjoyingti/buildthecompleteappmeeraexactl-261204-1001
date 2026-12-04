package com.aibuilt.buildthecompleteappmeeraexactl.data

import com.aibuilt.buildthecompleteappmeeraexactl.model.AppSettings
import com.aibuilt.buildthecompleteappmeeraexactl.model.ChatMessage
import com.aibuilt.buildthecompleteappmeeraexactl.model.ConnectionResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

@Serializable
private data class ApiMessage(val role: String, val content: String)

@Serializable
private data class ChatRequest(
    val model: String,
    val messages: List<ApiMessage>,
    val temperature: Double
)

@Serializable
private data class Choice(val message: ApiMessage? = null)

@Serializable
private data class ChatResponse(val choices: List<Choice> = emptyList())

@Serializable
private data class ModelEntry(val id: String = "")

@Serializable
private data class ModelsResponse(val data: List<ModelEntry> = emptyList())

class ApiClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private fun endpoint(base: String, path: String): String {
        val trimmed = base.trim().trimEnd('/')
        val root = if (trimmed.endsWith("/v1")) trimmed else trimmed + "/v1"
        return root + path
    }

    suspend fun test(settings: AppSettings): ConnectionResult = withContext(Dispatchers.IO) {
        if (settings.apiUrl.isBlank()) return@withContext ConnectionResult(false, "No API address filled in.")
        runCatching {
            val request = Request.Builder()
                .url(endpoint(settings.apiUrl, "/models"))
                .apply { if (settings.apiKey.isNotBlank()) header("Authorization", "Bearer ${settings.apiKey}") }
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                when {
                    response.isSuccessful -> {
                        val count = runCatching {
                            meeraJson.decodeFromString<ModelsResponse>(body).data.size
                        }.getOrDefault(0)
                        ConnectionResult(true, "Connected. The service answered and offers $count model(s).")
                    }
                    response.code == 401 -> ConnectionResult(false, "Reached the service but the key was refused (401).")
                    response.code == 404 -> ConnectionResult(false, "Address reached but /v1/models was not found (404).")
                    else -> ConnectionResult(false, "Service answered with code ${response.code}. ${body.take(120)}")
                }
            }
        }.getOrElse { error ->
            ConnectionResult(false, "Could not reach the service: ${error.message ?: "unknown error"}")
        }
    }

    suspend fun chat(settings: AppSettings, history: List<ChatMessage>, system: String): String? =
        withContext(Dispatchers.IO) {
            if (settings.apiKey.isBlank() || settings.apiUrl.isBlank()) return@withContext null
            val messages = buildList {
                if (system.isNotBlank()) add(ApiMessage("system", system))
                history.takeLast(12).forEach {
                    add(ApiMessage(if (it.fromMeera) "assistant" else "user", it.text))
                }
            }
            runCatching {
                val json = meeraJson.encodeToString(
                    ChatRequest(settings.modelName.ifBlank { "gpt-4o-mini" }, messages, settings.temperature.toDouble())
                )
                val request = Request.Builder()
                    .url(endpoint(settings.apiUrl, "/chat/completions"))
                    .header("Authorization", "Bearer ${settings.apiKey}")
                    .post(json.toRequestBody("application/json".toMediaType()))
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@use null
                    val body = response.body?.string().orEmpty()
                    meeraJson.decodeFromString<ChatResponse>(body).choices.firstOrNull()?.message?.content
                }
            }.getOrNull()
        }
}
