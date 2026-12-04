package com.aibuilt.buildthecompleteappmeeraexactl.engine

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap

/**
 * Minimal reader for .glb / .gltf model files: pulls the triangles out of the
 * binary chunk and normalises them to one unit of height, centred on the origin.
 */
object GltfLoader {

    class Mesh(val triangles: List<Triple<V3, V3, V3>>)

    private const val MAX_BYTES = 12L * 1024 * 1024
    private const val MAX_TRIS = 4000

    fun parseFile(path: String): Mesh? = runCatching {
        val file = File(path)
        if (!file.exists() || file.length() > MAX_BYTES || file.length() < 24) return null
        parse(file.readBytes())
    }.getOrNull()

    private fun parse(bytes: ByteArray): Mesh? {
        val isGlb = bytes.size > 12 &&
            bytes[0] == 'g'.code.toByte() && bytes[1] == 'l'.code.toByte() &&
            bytes[2] == 'T'.code.toByte() && bytes[3] == 'F'.code.toByte()
        var jsonText: String
        var bin: ByteArray? = null
        if (isGlb) {
            val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
            buf.position(12)
            var jsonChunk: ByteArray? = null
            while (buf.remaining() >= 8) {
                val len = buf.int
                val type = buf.int
                if (len <= 0 || len > buf.remaining()) break
                val data = ByteArray(len)
                buf.get(data)
                when (type) {
                    0x4E4F534A -> jsonChunk = data
                    0x004E4942 -> bin = data
                }
            }
            jsonChunk ?: return null
            jsonText = String(jsonChunk, Charsets.UTF_8)
        } else {
            jsonText = String(bytes, Charsets.UTF_8)
        }
        val root = runCatching { Json.parseToJsonElement(jsonText).jsonObject }.getOrNull() ?: return null
        val accessors = root["accessors"]?.jsonArray ?: return null
        val views = root["bufferViews"]?.jsonArray ?: return null
        val meshes = root["meshes"]?.jsonArray ?: return null
        val buffer = bin ?: root["buffers"]?.jsonArray
            ?.firstOrNull()?.jsonObject?.get("uri")?.jsonPrimitive?.content?.let { decodeDataUri(it) }
            ?: return null

        val raw = ArrayList<Triple<V3, V3, V3>>()
        for (meshEl in meshes) {
            val prims = meshEl.jsonObject["primitives"]?.jsonArray ?: continue
            for (prim in prims) {
                if (raw.size >= MAX_TRIS) break
                val attrs = prim.jsonObject["attributes"]?.jsonObject ?: continue
                val posIndex = attrs["POSITION"]?.jsonPrimitive?.intOrNull ?: continue
                val positions = readVec3(accessors, views, buffer, posIndex) ?: continue
                val idxIndex = prim.jsonObject["indices"]?.jsonPrimitive?.intOrNull
                val indices = if (idxIndex != null) readIndices(accessors, views, buffer, idxIndex) else null
                if (indices != null) {
                    var i = 0
                    while (i + 2 < indices.size && raw.size < MAX_TRIS) {
                        val a = indices[i]; val b = indices[i + 1]; val c = indices[i + 2]
                        if (a < positions.size && b < positions.size && c < positions.size) {
                            raw.add(Triple(positions[a], positions[b], positions[c]))
                        }
                        i += 3
                    }
                } else {
                    var i = 0
                    while (i + 2 < positions.size && raw.size < MAX_TRIS) {
                        raw.add(Triple(positions[i], positions[i + 1], positions[i + 2]))
                        i += 3
                    }
                }
            }
        }
        if (raw.isEmpty()) return null
        var minX = Float.MAX_VALUE; var minY = Float.MAX_VALUE; var minZ = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE; var maxY = -Float.MAX_VALUE; var maxZ = -Float.MAX_VALUE
        raw.forEach { t ->
            listOf(t.first, t.second, t.third).forEach { v ->
                if (v.x.isFinite() && v.y.isFinite() && v.z.isFinite()) {
                    if (v.x < minX) minX = v.x
                    if (v.y < minY) minY = v.y
                    if (v.z < minZ) minZ = v.z
                    if (v.x > maxX) maxX = v.x
                    if (v.y > maxY) maxY = v.y
                    if (v.z > maxZ) maxZ = v.z
                }
            }
        }
        if (minY > maxY) return null
        val height = (maxY - minY).coerceAtLeast(1e-4f)
        val cx = (minX + maxX) / 2f
        val cy = (minY + maxY) / 2f
        val cz = (minZ + maxZ) / 2f
        val s = 1f / height
        val tris = raw.map { t ->
            Triple(
                V3((t.first.x - cx) * s, (t.first.y - cy) * s, (t.first.z - cz) * s),
                V3((t.second.x - cx) * s, (t.second.y - cy) * s, (t.second.z - cz) * s),
                V3((t.third.x - cx) * s, (t.third.y - cy) * s, (t.third.z - cz) * s)
            )
        }
        return Mesh(tris)
    }

    private fun decodeDataUri(uri: String): ByteArray? {
        val marker = ";base64,"
        val at = uri.indexOf(marker)
        if (at < 0) return null
        return runCatching {
            android.util.Base64.decode(uri.substring(at + marker.length), android.util.Base64.DEFAULT)
        }.getOrNull()
    }

    private fun readVec3(
        accessors: JsonArray,
        views: JsonArray,
        buffer: ByteArray,
        index: Int
    ): List<V3>? {
        val acc = accessors.getOrNull(index)?.jsonObject ?: return null
        if (acc["type"]?.jsonPrimitive?.content != "VEC3") return null
        if (acc["componentType"]?.jsonPrimitive?.int != 5126) return null
        val count = acc["count"]?.jsonPrimitive?.intOrNull ?: return null
        val viewIndex = acc["bufferView"]?.jsonPrimitive?.intOrNull ?: return null
        val view = views.getOrNull(viewIndex)?.jsonObject ?: return null
        val viewOffset = view["byteOffset"]?.jsonPrimitive?.intOrNull ?: 0
        val stride = view["byteStride"]?.jsonPrimitive?.intOrNull ?: 12
        val accOffset = acc["byteOffset"]?.jsonPrimitive?.intOrNull ?: 0
        val base = viewOffset + accOffset
        val buf = ByteBuffer.wrap(buffer).order(ByteOrder.LITTLE_ENDIAN)
        val out = ArrayList<V3>(count.coerceAtMost(MAX_TRIS * 3))
        for (i in 0 until count) {
            val offset = base + i * stride
            if (offset + 12 > buffer.size) break
            out.add(V3(buf.getFloat(offset), buf.getFloat(offset + 4), buf.getFloat(offset + 8)))
        }
        return out.ifEmpty { null }
    }

    private fun readIndices(
        accessors: JsonArray,
        views: JsonArray,
        buffer: ByteArray,
        index: Int
    ): IntArray? {
        val acc = accessors.getOrNull(index)?.jsonObject ?: return null
        val component = acc["componentType"]?.jsonPrimitive?.intOrNull ?: return null
        val size = when (component) {
            5121 -> 1
            5123 -> 2
            5125 -> 4
            else -> return null
        }
        val count = acc["count"]?.jsonPrimitive?.intOrNull ?: return null
        val viewIndex = acc["bufferView"]?.jsonPrimitive?.intOrNull ?: return null
        val view = views.getOrNull(viewIndex)?.jsonObject ?: return null
        val viewOffset = view["byteOffset"]?.jsonPrimitive?.intOrNull ?: 0
        val stride = view["byteStride"]?.jsonPrimitive?.intOrNull ?: size
        val accOffset = acc["byteOffset"]?.jsonPrimitive?.intOrNull ?: 0
        val base = viewOffset + accOffset
        val out = IntArray(count)
        for (i in 0 until count) {
            val offset = base + i * stride
            if (offset + size > buffer.size) return out.copyOf(i)
            out[i] = when (size) {
                1 -> (buffer[offset].toInt() and 0xFF)
                2 -> ((buffer[offset].toInt() and 0xFF) or ((buffer[offset + 1].toInt() and 0xFF) shl 8))
                else -> (buffer[offset].toInt() and 0xFF) or
                    ((buffer[offset + 1].toInt() and 0xFF) shl 8) or
                    ((buffer[offset + 2].toInt() and 0xFF) shl 16) or
                    ((buffer[offset + 3].toInt() and 0xFF) shl 24)
            }
        }
        return out
    }
}

/** Parsed models cached per file, loaded off the drawing thread. */
object MeshCache {

    private val cache = ConcurrentHashMap<String, GltfLoader.Mesh?>()
    private val launched: MutableSet<String> = Collections.synchronizedSet(HashSet())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun meshFor(path: String): GltfLoader.Mesh? {
        val hit = cache[path]
        if (hit != null) return hit
        if (cache.containsKey(path)) return null
        if (launched.add(path)) {
            scope.launch {
                val mesh = GltfLoader.parseFile(path)
                cache[path] = mesh
            }
        }
        return null
    }

    fun forget(path: String) {
        cache.remove(path)
        launched.remove(path)
    }
}
