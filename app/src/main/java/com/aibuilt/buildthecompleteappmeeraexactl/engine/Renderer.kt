package com.aibuilt.buildthecompleteappmeeraexactl.engine

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.cos
import kotlin.math.sin

/**
 * Paints the figure. Everything is projected from 3D joint positions so the
 * silhouette stays correct from any angle; depth decides paint order.
 *  layer 0 = skin, 1 = clothing, 2 = held things, 5 = hat/glasses over the head.
 */
class Renderer(private val camera: Camera3D) {

    class Seg(
        val a: V3,
        val b: V3,
        val ra: Float,
        val rb: Float,
        val color: Color,
        val name: String,
        val layer: Int = 0,
        val tri: Triple<V3, V3, V3>? = null
    )

    private val order = mutableListOf<Seg>()
    private val head = mutableListOf<Seg>()

    fun clear() { order.clear(); head.clear() }

    fun add(a: V3, b: V3, ra: Float, rb: Float, color: Color, name: String = "", layer: Int = 0) {
        order.add(Seg(a, b, ra, rb, color, name, layer))
    }

    fun addTriangle(a: V3, b: V3, c: V3, color: Color, layer: Int = 1) {
        order.add(Seg(a, b, 0f, 0f, color, "", layer, Triple(a, b, c)))
    }

    fun addHead(a: V3, b: V3, ra: Float, rb: Float, color: Color) {
        head.add(Seg(a, b, ra, rb, color, "", 5))
    }

    private fun drawTriangle(seg: Seg, scope: DrawScope) {
        val t = seg.tri ?: return
        val pa = camera.project(t.first)
        val pb = camera.project(t.second)
        val pc = camera.project(t.third)
        val normal = (t.second - t.first).cross(t.third - t.first).norm()
        val light = camera.toCamera(V3(-0.5f, 0.75f, -0.6f)).norm()
        val lit = normal.dot(light).coerceIn(-1f, 1f)
        val color = if (lit >= 0f) seg.color.lighten(lit * 0.32f) else seg.color.darken(-lit * 0.35f)
        val path = Path().apply {
            moveTo(pa.x, pa.y)
            lineTo(pb.x, pb.y)
            lineTo(pc.x, pc.y)
            close()
        }
        scope.drawPath(path, color)
    }

    /** Draw a tapered capsule between two points, with shading across its width. */
    fun drawSeg(seg: Seg, scope: DrawScope) {
        if (seg.tri != null) {
            drawTriangle(seg, scope)
            return
        }
        val depthA = camera.depth(seg.a)
        val depthB = camera.depth(seg.b)
        val pa = camera.project(seg.a)
        val pb = camera.project(seg.b)
        val ra = camera.projectSize(seg.ra, depthA)
        val rb = camera.projectSize(seg.rb, depthB)
        if (ra < 0.35f && rb < 0.35f) return
        val dx = pb.x - pa.x
        val dy = pb.y - pa.y
        val len = kotlin.math.hypot(dx, dy).coerceAtLeast(0.01f)
        val nx = -dy / len
        val ny = dx / len

        val path = Path().apply {
            moveTo(pa.x + nx * ra, pa.y + ny * ra)
            quadraticBezierTo(
                (pa.x + pb.x) / 2f + nx * (ra + rb) * 0.5f,
                (pa.y + pb.y) / 2f + ny * (ra + rb) * 0.5f,
                pb.x + nx * rb, pb.y + ny * rb
            )
            lineTo(pb.x - nx * rb, pb.y - ny * rb)
            quadraticBezierTo(
                (pa.x + pb.x) / 2f - nx * (ra + rb) * 0.5f,
                (pa.y + pb.y) / 2f - ny * (ra + rb) * 0.5f,
                pa.x - nx * ra, pa.y - ny * ra
            )
            close()
        }

        val midX = (pa.x + pb.x) / 2f
        val midY = (pa.y + pb.y) / 2f
        val r = (ra + rb) * 0.5f
        val lightDir = camera.toCamera(V3(-0.55f, 0.75f, -0.6f)).norm()
        val across = V3(nx * 1f, -ny * 1f, 0f)
        val lit = (across.norm().dot(lightDir) * 0.5f) + 0.62f
        val dark = seg.color.darken(0.30f - lit * 0.12f)
        val light = seg.color.lighten(0.16f + lit * 0.14f)
        scope.drawPath(
            path,
            Brush.linearGradient(
                colors = listOf(dark, seg.color, light, dark.lighten(0.05f)),
                start = Offset(midX - r, midY - r),
                end = Offset(midX + r, midY + r)
            )
        )
    }

    /** Draw everything sorted back to front, then the head, then head accessories. */
    fun flush(scope: DrawScope) {
        val sorted = order.sortedWith(
            compareBy<Seg> { it.layer }.thenByDescending { camera.depth(it.a) + camera.depth(it.b) }
        )
        sorted.forEach { if (it.layer < 5) drawSeg(it, scope) }
        head.forEach { drawSeg(it, scope) }
        sorted.forEach { if (it.layer >= 5) drawSeg(it, scope) }
    }

    fun drawSphere(p: V3, radius: Float, color: Color, scope: DrawScope) {
        val depth = camera.depth(p)
        val c = camera.project(p)
        val r = camera.projectSize(radius, depth)
        if (r < 0.4f) return
        scope.drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color.lighten(0.22f), color, color.darken(0.30f)),
                center = Offset(c.x - r * 0.32f, c.y - r * 0.36f),
                radius = r * 1.5f
            ),
            radius = r,
            center = c
        )
    }

    fun drawOutlineCircle(p: V3, radius: Float, color: Color, width: Float, scope: DrawScope) {
        val r = camera.projectSize(radius, camera.depth(p))
        if (r < 0.5f) return
        scope.drawCircle(
            color = color,
            radius = r,
            center = camera.project(p),
            style = Stroke(width = width)
        )
    }

    /** Glossy sheen streak used on shoulders, collarbones, thighs and knees. */
    fun sheen(a: V3, b: V3, widthScale: Float, scope: DrawScope, strength: Float = 1f) {
        val pa = camera.project(a)
        val pb = camera.project(b)
        val w = camera.projectSize(widthScale, camera.depth(a))
        if (w < 0.6f) return
        scope.drawPath(
            Path().apply {
                moveTo(pa.x, pa.y)
                quadraticBezierTo((pa.x + pb.x) / 2f, (pa.y + pb.y) / 2f - w * 0.5f, pb.x, pb.y)
                quadraticBezierTo((pa.x + pb.x) / 2f, (pa.y + pb.y) / 2f + w * 0.35f, pa.x, pa.y)
                close()
            },
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0f),
                    Color.White.copy(alpha = 0.34f * strength),
                    Color.White.copy(alpha = 0f)
                ),
                start = pa, end = pb
            )
        )
    }

    fun pathOf(points: List<V3>, scope: DrawScope, color: Color) {
        if (points.size < 3) return
        val path = Path()
        points.forEachIndexed { i, p ->
            val o = camera.project(p)
            if (i == 0) path.moveTo(o.x, o.y) else path.lineTo(o.x, o.y)
        }
        path.close()
        scope.drawPath(path, color)
    }

    fun strokeOf(points: List<V3>, scope: DrawScope, color: Color, width: Float) {
        if (points.size < 2) return
        val path = Path()
        points.forEachIndexed { i, p ->
            val o = camera.project(p)
            if (i == 0) path.moveTo(o.x, o.y) else path.lineTo(o.x, o.y)
        }
        scope.drawPath(path, color, style = Stroke(width = width))
    }

    fun ring(center: V3, radius: Float, tilt: Float, color: Color, scope: DrawScope, width: Float = 2f) {
        val pts = (0..32).map { i ->
            val a = (i / 32f) * Math.PI.toFloat() * 2f
            V3(center.x + cos(a) * radius, center.y + sin(a) * radius * tilt, center.z + sin(a) * radius * 0.45f)
        }
        strokeOf(pts, scope, color, width)
    }
}

fun Color.lighten(amount: Float): Color = Color(
    red = (red + (1f - red) * amount).coerceIn(0f, 1f),
    green = (green + (1f - green) * amount).coerceIn(0f, 1f),
    blue = (blue + (1f - blue) * amount).coerceIn(0f, 1f),
    alpha = alpha
)

fun Color.darken(amount: Float): Color = Color(
    red = (red * (1f - amount)).coerceIn(0f, 1f),
    green = (green * (1f - amount)).coerceIn(0f, 1f),
    blue = (blue * (1f - amount)).coerceIn(0f, 1f),
    alpha = alpha
)
