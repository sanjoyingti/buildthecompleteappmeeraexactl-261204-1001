package com.aibuilt.buildthecompleteappmeeraexactl.engine

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.math.cos
import kotlin.math.sin

/** Perspective camera with yaw/pitch/zoom around the figure. */
class Camera3D(
    var yaw: Float = 0f,
    var pitch: Float = 0.02f,
    var zoom: Float = 1f,
    var focusY: Float = 1.12f
) {
    var width = 1f
    var height = 1f

    private var cy = 1f
    private var sy = 0f
    private var cp = 1f
    private var sp = 0f

    fun updateProjection() {
        cy = cos(yaw); sy = sin(yaw)
        cp = cos(pitch); sp = sin(pitch)
    }

    fun resize(size: Size) {
        width = size.width.coerceAtLeast(1f)
        height = size.height.coerceAtLeast(1f)
    }

    private fun scale(): Float = (height / 2.05f) * zoom

    /** World -> camera space (rotate about Y then pitch about X). */
    fun toCamera(p: V3): V3 {
        val ox = p.x
        val oy = p.y - focusY
        val oz = p.z
        val x1 = ox * cy - oz * sy
        val z1 = ox * sy + oz * cy
        val y2 = oy * cp - z1 * sp
        val z2 = oy * sp + z1 * cp
        return V3(x1, y2, z2)
    }

    /** Depth after camera transform; bigger = further away. */
    fun depth(p: V3): Float = toCamera(p).z

    fun project(p: V3): Offset {
        val c = toCamera(p)
        val s = scale()
        val persp = 3.2f / (3.2f + c.z)
        return Offset(
            width / 2f + c.x * s * persp,
            height / 2f - c.y * s * persp
        )
    }

    fun projectSize(radius: Float, depthZ: Float): Float {
        val s = scale()
        val persp = 3.2f / (3.2f + depthZ)
        return radius * s * persp
    }
}
