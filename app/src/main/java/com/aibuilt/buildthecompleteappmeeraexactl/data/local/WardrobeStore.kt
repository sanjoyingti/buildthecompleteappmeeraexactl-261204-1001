package com.aibuilt.buildthecompleteappmeeraexactl.data.local

import android.content.Context
import com.aibuilt.buildthecompleteappmeeraexactl.model.WearItem
import com.aibuilt.buildthecompleteappmeeraexactl.model.WearSlot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File

/** Local wardrobe: a JSON index plus the downloaded model files themselves. */
class WardrobeStore(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }
    private val indexFile = File(context.filesDir, "wardrobe/index.json")
    private val modelDir = File(context.filesDir, "wardrobe/models").apply { mkdirs() }

    private val _items = MutableStateFlow<List<WearItem>>(emptyList())
    val items: StateFlow<List<WearItem>> = _items

    suspend fun load() = withContext(Dispatchers.IO) {
        if (!indexFile.exists()) return@withContext
        runCatching {
            val parsed = json.decodeFromString<List<WearItem>>(indexFile.readText())
            _items.value = parsed.filter { File(it.filePath).exists() }
        }
    }

    private suspend fun persist() = withContext(Dispatchers.IO) {
        indexFile.parentFile?.mkdirs()
        indexFile.writeText(json.encodeToString(_items.value))
    }

    fun fileFor(name: String) = File(modelDir, name)

    suspend fun add(item: WearItem) = withContext(Dispatchers.IO) {
        _items.value = _items.value.filterNot {
            it.name.equals(item.name, true) && it.slot == item.slot
        } + item
        persist()
    }

    suspend fun updateFit(id: String, scale: Float, offsetX: Float, offsetY: Float, twist: Float) =
        withContext(Dispatchers.IO) {
            _items.value = _items.value.map {
                if (it.id == id) it.copy(scale = scale, offsetX = offsetX, offsetY = offsetY, twist = twist) else it
            }
            persist()
        }

    suspend fun remove(id: String) = withContext(Dispatchers.IO) {
        val target = _items.value.firstOrNull { it.id == id }
        if (target != null && target.filePath.contains("/wardrobe/models/")) {
            runCatching { File(target.filePath).delete() }
        }
        _items.value = _items.value.filterNot { it.id == id }
        persist()
    }

    suspend fun bySlot(slot: WearSlot) = _items.value.filter { it.slot == slot }
}
