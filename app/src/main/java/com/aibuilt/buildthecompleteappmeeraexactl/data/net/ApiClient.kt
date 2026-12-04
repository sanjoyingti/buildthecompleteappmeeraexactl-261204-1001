package com.aibuilt.buildthecompleteappmeeraexactl.data.net

import com.aibuilt.buildthecompleteappmeeraexactl.model.AppSettings
import com.aibuilt.buildthecompleteappmeeraexactl.model.ChatMessage
import com.aibuilt.buildthecompleteappmeeraexactl.model.ConnectionResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class ApiClient {

    private val json = Json { ignoreUnknownKeys = true }
    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .build()

    private val mediaType = "application/json; charset=utf-8".toMediaType()

    @Serializable private data class Msg(val role: String, val content: String)
    @Serializable private data class ChatReq(
        val model: String,
        val messages: List<Msg>,
        val temperature: Float
    )
    @Serializable private data class Choice(val message: Msg?)
    @Serializable private data class ChatResp(val choices: List<Choice> = emptyList())
    @Serializable private data class ModelsResp(val data: List<ModelEntry> = emptyList())
    @Serializable private data class ModelEntry(val id: String = "")

    private fun endpoint(base: String, path: String): String {
        val trimmed = base.trim().trimEnd('/')
        if (trimmed.endsWith(path)) return trimmed
        return trimmed + path
    }

    private fun builder(url: String, key: String): Request.Builder =
        Request.Builder().url(url).addHeader("Authorization", "Bearer $key")

    suspend fun test(settings: AppSettings): ConnectionResult = withContext(Dispatchers.IO) {
        if (settings.apiAddress.isBlank()) return@withContext ConnectionResult(false, "No address entered")
        if (settings.apiKey.isBlank()) return@withContext ConnectionResult(false, "No API key entered")
        val base = settings.apiAddress.trim()
        // 1) cheap models probe, 2) real chat probe — both give a clear verdict.
        val modelsUrl = endpoint(base, "/models")
        runCatching {
            val req = builder(modelsUrl, settings.apiKey).get().build()
            http.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val body = resp.body?.string().orEmpty()
                    val count = runCatching { json.decodeFromString<ModelsResp>(body).data.size }.getOrDefault(0)
                    return@withContext ConnectionResult(
                        true,
                        "Connected — server answered with ${resp.code}" +
                            if (count > 0) " and lists $count models." else "."
                    )
                }
                if (resp.code == 401 || resp.code == 403) {
                    return@withContext ConnectionResult(false, "Key rejected (HTTP ${resp.code}).")
                }
            }
        }
        runCatching {
            val body = json.encodeToString(
                ChatReq.serializer(),
                ChatReq(
                    model = settings.apiModel.ifBlank { "gpt-4o-mini" },
                    messages = listOf(Msg("user", "Hello! Answer with one short word.")),
                    temperature = 0.2f
                )
            )
            val req = builder(endpoint(base, "/chat/completions"), settings.apiKey)
                .post(body.toRequestBody(mediaType)).build()
            http.newCall(req).execute().use { resp ->
                val text = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    return@withContext ConnectionResult(false, "Chat failed (HTTP ${resp.code}): ${text.take(120)}")
                }
                val reply = runCatching {
                    json.decodeFromString<ChatResp>(text).choices.firstOrNull()?.message?.content
                }.getOrNull()
                if (reply.isNullOrBlank()) {
                    ConnectionResult(false, "Server answered but sent no message.")
                } else {
                    ConnectionResult(true, "Working — model replied \"${reply.take(60).trim()}\"")
                }
            }
        }.getOrElse { e ->
            ConnectionResult(false, "Could not reach server: ${e.message?.take(110) ?: "unknown error"}")
        }
    }

    suspend fun chat(
        settings: AppSettings,
        history: List<ChatMessage>,
        userText: String
    ): Result<String> = withContext(Dispatchers.IO) {
        if (!settings.apiReady) return@withContext Result.failure(IllegalStateException("no api"))
        runCatching {
            val messages = mutableListOf(Msg("system", settings.systemPrompt))
            history.takeLast(12).forEach {
                messages.add(Msg(if (it.fromMeera) "assistant" else "user", it.text))
            }
            messages.add(Msg("user", userText))
            val body = json.encodeToString(
                ChatReq.serializer(),
                ChatReq(
                    model = settings.apiModel.ifBlank { "gpt-4o-mini" },
                    messages = messages,
                    temperature = settings.temperature.coerceIn(0f, 2f)
                )
            )
            val req = builder(endpoint(settings.apiAddress, "/chat/completions"), settings.apiKey)
                .post(body.toRequestBody(mediaType)).build()
            http.newCall(req).execute().use { resp ->
                val text = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) error("HTTP ${resp.code}")
                val reply = runCatching {
                    json.decodeFromString<ChatResp>(text).choices.firstOrNull()?.message?.content
                }.getOrNull() ?: error("empty reply")
                reply
            }
        }
    }
}
