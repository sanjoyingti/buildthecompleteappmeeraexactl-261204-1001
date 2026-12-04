package com.aibuilt.buildthecompleteappmeeraexactl.data

import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.aibuilt.buildthecompleteappmeeraexactl.model.AppSettings
import com.aibuilt.buildthecompleteappmeeraexactl.model.Slot
import com.aibuilt.buildthecompleteappmeeraexactl.model.WearItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File

internal val meeraJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    isLenient = true
}

/** Settings live in one small JSON file in the app's private folder. */
class SettingsStore(context: Context) {

    private val file = File(context.filesDir, "meera_settings.json")
    private val _flow = MutableStateFlow(read())

    val flow: StateFlow<AppSettings> = _flow

    fun current(): AppSettings = _flow.value

    private fun read(): AppSettings = runCatching {
        if (!file.exists()) AppSettings() else meeraJson.decodeFromString(file.readText())
    }.getOrDefault(AppSettings())

    suspend fun update(block: (AppSettings) -> AppSettings) = withContext(Dispatchers.IO) {
        val next = block(_flow.value)
        _flow.value = next
        runCatching { file.writeText(meeraJson.encodeToString(next)) }
        Unit
    }
}

/** Everything she can wear or hold. Stock items plus anything fetched from the web. */
class WardrobeStore(context: Context) {

    private val dir = File(context.filesDir, "wardrobe").apply { runCatching { mkdirs() } }
    private val file = File(context.filesDir, "wardrobe.json")
    private val _flow = MutableStateFlow<List<WearItem>>(emptyList())

    val flow: StateFlow<List<WearItem>> = _flow

    suspend fun load() = withContext(Dispatchers.IO) {
        val saved = runCatching {
            if (file.exists()) meeraJson.decodeFromString<List<WearItem>>(file.readText()) else emptyList()
        }.getOrDefault(emptyList())
        _flow.value = saved.filter { it.stock || (it.modelFile != null && fileFor(it.modelFile).exists()) }
        Unit
    }

    private suspend fun persist() = withContext(Dispatchers.IO) {
        runCatching { file.writeText(meeraJson.encodeToString(_flow.value)) }
        Unit
    }

    fun fileFor(name: String): File = File(dir, name)

    suspend fun add(item: WearItem) {
        _flow.value = _flow.value.filterNot { it.id == item.id } + item
        persist()
    }

    suspend fun update(item: WearItem) {
        _flow.value = _flow.value.map { if (it.id == item.id) item else it }
        persist()
    }

    suspend fun remove(id: String) {
        _flow.value = _flow.value.filterNot { it.id == id }
        persist()
    }

    suspend fun setWearing(id: String, on: Boolean) {
        val target = _flow.value.firstOrNull { it.id == id } ?: return
        _flow.value = _flow.value.map {
            when {
                it.id == id -> it.copy(wearing = on)
                on && it.slot == target.slot -> it.copy(wearing = false)
                else -> it
            }
        }
        persist()
    }

    suspend fun wearing(): List<WearItem> = _flow.value.filter { it.wearing }

    fun stockFor(slot: Slot): List<WearItem> = _flow.value.filter { it.stock && it.slot == slot }
}

class PermissionHelper(private val context: Context) {
    fun has(permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
}
