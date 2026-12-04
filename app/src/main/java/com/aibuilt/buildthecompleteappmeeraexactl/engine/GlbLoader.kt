package com.aibuilt.buildthecompleteappmeeraexactl.engine

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import java.io.File

data class Tri(val a: V3, val b: V3, val c: V3)

data class Mesh(
    val tris: List<Tri>,
    val minX: Float,
    val maxX: Float,
    val minY: Float,
    val maxY: Float,
    val minZ: Float,
    val maxZ: Float
)

/**
 * Minimal binary glTF (GLB) reader: pulls triangle positions out of the file so
 * a downloaded object can be placed on her. Node transforms are ignored, which
 * is fine for the single-object accessory files that get imported.
 */
object GlbLoader {

    private const val JSON_CHUNK = 0x4E4F534A
    private const val BIN_CHUNK = 0x004E4942
    private const val MAX_TRIS = 3000

    fun load(file: File): Mesh? {
        if (!file.exists() || file.length() < 20L) return null
        val bytes = runCatching { file.readBytes() }.getOrNull() ?: return null
        if (bytes.size < 20) return null
        if (bytes[0] != 'g'.code.toByte() || bytes[1] != 'l'.code.toByte() ||
            bytes[2] != 'T'.code.toByte() || bytes[3] != 'F'.code.toByte()
        ) return null

        var offset = 12
        var jsonBytes: ByteArray? = null
        var binBytes: ByteArray? = null
        while (offset + 8 <= bytes.size) {
            val len = readInt(bytes, offset)
            val type = readInt(bytes, offset + 4)
            offset += 8
            if (len <= 0 || offset + len > bytes.size) break
            val slice = bytes.copyOfRange(offset, offset + len)
            if (type == JSON_CHUNK) jsonBytes = slice else if (type == BIN_CHUNK) binBytes = slice
            offset += len
        }
        val jsonText = jsonBytes?.toString(Charsets.UTF_8) ?: return null
        val bin = binBytes ?: return null
        val root = runCatching { Json.parseToJsonElement(jsonText) }.getOrNull() as? JsonObject ?: return null
        val accessors = root["accessors"] as? JsonArray ?: return null
        val bufferViews = root["bufferViews"] as? JsonArray ?: return null
        val meshes = root["meshes"] as? JsonArray ?: return null

        val tris = mutableListOf<Tri>()
        var minX = Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var minZ = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE
        var maxZ = -Float.MAX_VALUE

        for (meshJson in meshes) {
            val primitives = (meshJson as? JsonObject)?.get("primitives") as? JsonArray ?: continue
            for (primJson in primitives) {
                if (tris.size >= MAX_TRIS) break
                val prim = primJson as? JsonObject ?: continue
                val attrs = prim["attributes"] as? JsonObject ?: continue
                val posIndex = attrs["POSITION"]?.jsonPrimitive?.intOrNull ?: continue
                val positions = readVec3(accessors, bufferViews, bin, posIndex) ?: continue
                val indices = (prim["indices"]?.jsonPrimitive?.intOrNull)
                    ?.let { readScalar(accessors, bufferViews, bin, it) }
                if (indices != null) {
                    var i = 0
                    while (i + 2 < indices.size && tris.size < MAX_TRIS) {
                        val ia = indices[i] * 3
                        val ib = indices[i + 1] * 3
                        val ic = indices[i + 2] * 3
                        if (ia + 2 < positions.size && ib + 2 < positions.size && ic + 2 < positions.size) {
                            val a = V3(positions[ia], positions[ia + 1], positions[ia + 2])
                            val b = V3(positions[ib], positions[ib + 1], positions[ib + 2])
                            val c = V3(positions[ic], positions[ic + 1], positions[ic + 2])
                            tris.add(Tri(a, b, c))
                            minX = minOf(minX, a.x, b.x, c.x); maxX = maxOf(maxX, a.x, b.x, c.x)
                            minY = minOf(minY, a.y, b.y, c.y); maxY = maxOf(maxY, a.y, b.y, c.y)
                            minZ = minOf(minZ, a.z, b.z, c.z); maxZ = maxOf(maxZ, a.z, b.z, c.z)
                        }
                        i += 3
                    }
                } else {
                    var i = 0
                    while (i + 8 < positions.size && tris.size < MAX_TRIS) {
                        val a = V3(positions[i], positions[i + 1], positions[i + 2])
                        val b = V3(positions[i + 3], positions[i + 4], positions[i + 5])
                        val c = V3(positions[i + 6], positions[i + 7], positions[i + 8])
                        tris.add(Tri(a, b, c))
                        minX = minOf(minX, a.x, b.x, c.x); maxX = maxOf(maxX, a.x, b.x, c.x)
                        minY = minOf(minY, a.y, b.y, c.y); maxY = maxOf(maxY, a.y, b.y, c.y)
                        minZ = minOf(minZ, a.z, b.z, c.z); maxZ = maxOf(maxZ, a.z, b.z, c.z)
                        i += 9
                    }
                }
            }
        }
        if (tris.isEmpty()) return null
        return Mesh(tris, minX, maxX, minY, maxY, minZ, maxZ)
    }

    private fun readInt(bytes: ByteArray, at: Int): Int =
        (bytes[at].toInt() and 0xFF) or
            ((bytes[at + 1].toInt() and 0xFF) shl 8) or
            ((bytes[at + 2].toInt() and 0xFF) shl 16) or
            ((bytes[at + 3].toInt() and 0xFF) shl 24)

    private fun sliceOf(accessors: JsonArray, bufferViews: JsonArray, bin: ByteArray, accIdx: Int): Pair<ByteArray, Int>? {
        val acc = accessors.getOrNull(accIdx) as? JsonObject ?: return null
        val bvIndex = acc["bufferView"]?.jsonPrimitive?.intOrNull ?: return null
        val bv = bufferViews.getOrNull(bvIndex) as? JsonObject ?: return null
        val bvOffset = bv["byteOffset"]?.jsonPrimitive?.intOrNull ?: 0
        val accOffset = acc["byteOffset"]?.jsonPrimitive?.intOrNull ?: 0
        val start = bvOffset + accOffset
        if (start < 0 || start >= bin.size) return null
        return bin to start
    }

    private fun readVec3(accessors: JsonArray, bufferViews: JsonArray, bin: ByteArray, idx: Int): FloatArray? {
        val acc = accessors.getOrNull(idx) as? JsonObject ?: return null
        val count = acc["count"]?.jsonPrimitive?.intOrNull ?: return null
        val (buf, start) = sliceOf(accessors, bufferViews, bin, idx) ?: return null
        val total = count * 12
        if (start + total > buf.size) return null
        val out = FloatArray(count * 3)
        var p = start
        for (i in 0 until count * 3) {
            val bits = readInt(buf, p)
            out[i] = Float.fromBits(bits)
            p += 4
        }
        return out
    }

    private fun readScalar(accessors: JsonArray, bufferViews: JsonArray, bin: ByteArray, idx: Int): IntArray? {
        val acc = accessors.getOrNull(idx) as? JsonObject ?: return null
        val count = acc["count"]?.jsonPrimitive?.intOrNull ?: return null
        val componentType = acc["componentType"]?.jsonPrimitive?.intOrNull ?: return null
        val (buf, start) = sliceOf(accessors, bufferViews, bin, idx) ?: return null
        val size = when (componentType) {
            5121 -> 1
            5123 -> 2
            5125 -> 4
            else -> return null
        }
        if (start + count * size > buf.size) return null
        val out = IntArray(count)
        var p = start
        for (i in 0 until count) {
            out[i] = when (componentType) {
                5121 -> buf[p].toInt() and 0xFF
                5123 -> (buf[p].toInt() and 0xFF) or ((buf[p + 1].toInt() and 0xFF) shl 8)
                else -> readInt(buf, p)
            }
            p += size
        }
        return out
    }
}
