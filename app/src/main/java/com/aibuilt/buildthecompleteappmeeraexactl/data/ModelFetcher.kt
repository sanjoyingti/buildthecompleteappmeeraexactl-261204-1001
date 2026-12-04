package com.aibuilt.buildthecompleteappmeeraexactl.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

class ModelFetcher(private val context: Context, private val scope: CoroutineScope) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val maxBytes = 12L * 1024 * 1024

    /** Returns the saved file and its public name, or null when nothing usable was found. */
    suspend fun fetch(query: String, siteKey: String, store: WardrobeStore): Pair<File, String>? =
        withContext(Dispatchers.IO) {
            val slug = query.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "item" }
            val candidates = mutableListOf<String>()
            candidates += searchSketchfab(query, siteKey)
            candidates += searchDuckDuckGo(query)
            for (url in candidates.distinct().take(8)) {
                val file = download(url, slug) ?: continue
                if (isValidGlb(file)) return@withContext file to (slug + ".glb")
                file.delete()
            }
            null
        }

    private fun searchSketchfab(query: String, key: String): List<String> = runCatching {
        val url = "https://api.sketchfab.com/v3/search?type=models&downloadable=true&q=" +
            java.net.URLEncoder.encode(query, "UTF-8")
        val request = Request.Builder().url(url)
            .apply { if (key.isNotBlank()) header("Authorization", "Token $key") }
            .get().build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@use emptyList()
            val body = response.body?.string().orEmpty()
            Regex("\"(?:viewerUrl|uri)\"\\s*:\\s*\"([^\"]+)\"").findAll(body)
                .map { it.groupValues[1] }
                .filter { it.endsWith(".glb") }
                .toList()
        }
    }.getOrDefault(emptyList())

    private fun searchDuckDuckGo(query: String): List<String> = runCatching {
        val url = "https://html.duckduckgo.com/html/?q=" +
            java.net.URLEncoder.encode("$query free glb model download", "UTF-8")
        val request = Request.Builder().url(url)
            .header("User-Agent", "Mozilla/5.0 (Android)")
            .get().build()
        client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            Regex("https?://[^\\s\"']+\\.glb").findAll(body).map { it.value }.toList()
        }
    }.getOrDefault(emptyList())

    private suspend fun download(url: String, slug: String): File? = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder().url(url).header("User-Agent", "MeeraApp").get().build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val body = response.body ?: return@use null
                val length = body.contentLength()
                if (length > maxBytes) return@use null
                val dir = File(context.filesDir, "wardrobe").apply { mkdirs() }
                val file = File(dir, slug + ".glb")
                body.byteStream().use { input ->
                    file.outputStream().use { output ->
                        val buffer = ByteArray(64 * 1024)
                        var total = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            total += read
                            if (total > maxBytes) break
                            output.write(buffer, 0, read)
                        }
                    }
                }
                if (file.length() < 64) {
                    file.delete()
                    null
                } else file
            }
        }.getOrNull()
    }

    private fun isValidGlb(file: File): Boolean = runCatching {
        val header = ByteArray(4)
        file.inputStream().use { it.read(header) }
        String(header) == "glTF"
    }.getOrDefault(false)

    fun prefetch(names: List<String>, key: String, store: WardrobeStore) {
        names.forEach { name ->
            kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
                fetch(name, key, store)
            }
        }
    }
}

private fun CoroutineScope.launch(block: suspend () -> Unit) {
    kotlinx.coroutines.launch(this.coroutineContext, block = block)
}
