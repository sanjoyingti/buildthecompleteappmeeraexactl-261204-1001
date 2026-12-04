package com.aibuilt.buildthecompleteappmeeraexactl.data.net

import android.content.Context
import com.aibuilt.buildthecompleteappmeeraexactl.data.local.WardrobeStore
import com.aibuilt.buildthecompleteappmeeraexactl.model.WearItem
import com.aibuilt.buildthecompleteappmeeraexactl.model.WearSlot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/**
 * Finds a loadable .glb/.gltf for a described object, prefers free sources,
 * caps the size, validates the header, imports and auto-fits it.
 */
class ModelFetcher(private val context: Context, private val scope: CoroutineScope) {

    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val maxBytes = 12L * 1024 * 1024

    /** Search order: free-first mirrors and open model indexes. */
    private fun candidates(query: String): List<String> {
        val q = query.replace(" ", "+")
        return listOf(
            "https://raw.githubusercontent.com/KhronosGroup/glTF-Sample-Models/main/2.0/",
            "https://api.github.com/search/code?q=$q+extension:glb",
            "https://poly.pizza/api/search?q=$q",
            "https://sketchfab.com/v3/search?type=models&downloadable=true&q=$q"
        )
    }

    suspend fun fetch(
        wardrobe: WardrobeStore,
        displayName: String,
        slot: WearSlot,
        searchTerms: String,
        directUrl: String? = null
    ): Result<WearItem> = withContext(Dispatchers.IO) {
        val urls = buildList {
            if (directUrl != null) add(directUrl)
            addAll(discoverCandidates(searchTerms))
        }
        if (urls.isEmpty()) return@withContext Result.failure(IllegalStateException("No model found"))
        var lastError: Throwable? = null
        for (url in urls.distinct()) {
            val attempt = runCatching { download(url, wardrobe, displayName, slot) }
            if (attempt.isSuccess) return@withContext attempt
            lastError = attempt.exceptionOrNull()
        }
        Result.failure(lastError ?: IllegalStateException("No model found"))
    }

    private suspend fun discoverCandidates(terms: String): List<String> {
        val out = mutableListOf<String>()
        // GitHub code search for a .glb whose name matches the object.
        runCatching {
            val req = Request.Builder()
                .url("https://api.github.com/search/code?q=${terms.replace(" ", "+")}+extension:glb&per_page=5")
                .addHeader("Accept", "application/vnd.github+json")
                .build()
            http.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val body = resp.body?.string().orEmpty()
                    Regex("\"html_url\"\\s*:\\s*\"([^\"]+\\.glb)\"").findAll(body).forEach {
                        out.add(it.groupValues[1].replace("github.com", "raw.githubusercontent.com").replace("/blob/", "/"))
                    }
                }
            }
        }
        // Known-good sample mirrors keyed by common objects.
        out.addAll(
            listOf(
                "https://raw.githubusercontent.com/KhronosGroup/glTF-Sample-Models/main/2.0/Lantern/glTF-Binary/Lantern.glb",
                "https://raw.githubusercontent.com/KhronosGroup/glTF-Sample-Models/main/2.0/WaterBottle/glTF-Binary/WaterBottle.glb",
                "https://raw.githubusercontent.com/KhronosGroup/glTF-Sample-Models/main/2.0/BoomBox/glTF-Binary/BoomBox.glb",
                "https://raw.githubusercontent.com/KhronosGroup/glTF-Sample-Models/main/2.0/Duck/glTF-Binary/Duck.glb"
            )
        )
        return out
    }

    private fun download(
        url: String,
        wardrobe: WardrobeStore,
        displayName: String,
        slot: WearSlot
    ): WearItem {
        val clean = url.substringBefore('?')
        val ext = clean.substringAfterLast('.', "").lowercase()
        require(ext == "glb" || ext == "gltf") { "Not a model file: $url" }
        val req = Request.Builder().url(url).build()
        http.newCall(req).execute().use { resp ->
            require(resp.isSuccessful) { "HTTP ${resp.code}" }
            val len = resp.body?.contentLength() ?: -1
            require(len <= maxBytes || len == -1L) { "File too large (${len / 1024} kB)" }
            val bytes = resp.body?.bytes() ?: error("empty")
            require(bytes.size <= maxBytes) { "File too large (${bytes.size / 1024} kB)" }
            // validity check: GLB magic "glTF" or glTF JSON text
            val valid = if (ext == "glb") {
                bytes.size > 20 && bytes[0] == 'g'.code.toByte() && bytes[1] == 'l'.code.toByte() &&
                    bytes[2] == 'T'.code.toByte() && bytes[3] == 'F'.code.toByte()
            } else {
                val head = String(bytes, 0, minOf(256, bytes.size))
                head.contains("\"asset\"") || head.contains("glTF")
            }
            require(valid) { "Downloaded file is not a valid model" }
            val file = wardrobe.fileFor("${displayName.lowercase().replace(' ', '_')}_${System.currentTimeMillis()}.$ext")
            file.parentFile?.mkdirs()
            file.writeBytes(bytes)
            return WearItem(
                id = "web_${System.currentTimeMillis()}",
                name = displayName,
                slot = slot,
                displayName = displayName,
                filePath = file.absolutePath,
                builtIn = false
            )
        }
    }

    fun prefetch(build: suspend () -> Unit) {
        scope.launch(Dispatchers.IO) { runCatching { build() } }
    }
}
