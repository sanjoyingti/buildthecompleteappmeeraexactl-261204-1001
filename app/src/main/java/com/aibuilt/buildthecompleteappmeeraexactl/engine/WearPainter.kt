package com.aibuilt.buildthecompleteappmeeraexactl.engine

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.aibuilt.buildthecompleteappmeeraexactl.model.WearItem
import com.aibuilt.buildthecompleteappmeeraexactl.model.WearSlot
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Stock props drawn from geometry, plus imported models at their fitted place. */
object WearPainter {

    private const val TAU = (PI * 2).toFloat()

    fun draw(
        scope: DrawScope,
        renderer: Renderer,
        figure: Figure3D,
        item: WearItem,
        mesh: GltfLoader.Loaded?
    ) {
        val s = item.scale.coerceIn(0.15f, 4f)
        val ox = item.offsetX
        val oy = item.offsetY
        val twist = item.twist

        fun head(x: Float, y: Float, z: Float): V3 {
            val rx = x * cos(twist) + z * sin(twist)
            val rz = -x * sin(twist) + z * cos(twist)
            return figure.headPoint(rx * s + ox, y * s + oy, rz * s)
        }

        fun body(x: Float, y: Float, z: Float): V3 {
            val rx = x * cos(twist) + z * sin(twist)
            val rz = -x * sin(twist) + z * cos(twist)
            return figure.point(rx * s + ox, y * s + oy, rz * s)
        }

        if (mesh != null) {
            drawMesh(renderer, item, mesh, ::head, ::body)
            return
        }

        when (item.name) {
            "hat" -> {
                val base = Skeleton.HEAD_Y + 0.085f
                for (i in 0 until 20) {
                    val a0 = i / 20f * TAU
                    val a1 = (i + 1) / 20f * TAU
                    renderer.add(
                        head(cos(a0) * 0.175f, base, sin(a0) * 0.175f),
                        head(cos(a1) * 0.175f, base, sin(a1) * 0.175f),
                        0.012f, 0.012f, Color(0xFFEFC97A)
                    )
                }
                for (i in 0 until 16) {
                    val a0 = i / 16f * TAU
                    val a1 = (i + 1) / 16f * TAU
                    renderer.add(
                        head(cos(a0) * 0.085f, base, sin(a0) * 0.085f),
                        head(cos(a0) * 0.078f, base + 0.07f, sin(a0) * 0.078f),
                        0.012f, 0.010f, Color(0xFFE7BC66)
                    )
                    renderer.add(
                        head(cos(a0) * 0.078f, base + 0.07f, sin(a0) * 0.078f),
                        head(cos(a1) * 0.078f, base + 0.07f, sin(a1) * 0.078f),
                        0.008f, 0.008f, Color(0xFFD9AC56)
                    )
                }
                renderer.add(head(0f, base, 0.09f), head(0f, base + 0.02f, 0.12f), 0.02f, 0.01f, Color(0xFFD9455A))
            }
            "glasses" -> {
                val y = Skeleton.eyeLY
                for (side in listOf(-1f, 1f)) {
                    val cx = side * 0.036f
                    for (i in 0 until 12) {
                        val a0 = i / 12f * TAU
                        val a1 = (i + 1) / 12f * TAU
                        renderer.add(
                            head(cx + cos(a0) * 0.028f, y + sin(a0) * 0.022f, Skeleton.faceZ + 0.012f),
                            head(cx + cos(a1) * 0.028f, y + sin(a1) * 0.022f, Skeleton.faceZ + 0.012f),
                            0.004f, 0.004f, Color(0xFF2E2A2E)
                        )
                    }
                    renderer.add(
                        head(cx + side * 0.028f, y + 0.004f, Skeleton.faceZ + 0.012f),
                        head(side * 0.09f, y + 0.006f, 0.01f),
                        0.0035f, 0.003f, Color(0xFF2E2A2E)
                    )
                }
                renderer.add(
                    head(-0.008f, y + 0.004f, Skeleton.faceZ + 0.014f),
                    head(0.008f, y + 0.004f, Skeleton.faceZ + 0.014f),
                    0.003f, 0.003f, Color(0xFF2E2A2E)
                )
            }
            "rose" -> {
                val hand = figure.jointHandR()
                val tip = V3(hand.x + 0.02f, hand.y + 0.14f, hand.z + 0.05f)
                renderer.add(hand, tip, 0.006f, 0.005f, Color(0xFF3E7A3A))
                renderer.add(V3(hand.x + 0.005f, hand.y + 0.055f, hand.z + 0.02f), V3(hand.x + 0.045f, hand.y + 0.075f, hand.z + 0.03f), 0.005f, 0.002f, Color(0xFF4C8C46))
                renderer.drawSphere(tip, 0.028f, Color(0xFFD9455A), scope)
                renderer.drawSphere(V3(tip.x, tip.y + 0.012f, tip.z), 0.018f, Color(0xFFB53048), scope)
                renderer.drawSphere(V3(tip.x + 0.008f, tip.y + 0.004f, tip.z + 0.012f), 0.010f, Color(0xFFE8A0AE), scope)
            }
            "phone" -> {
                val hand = figure.jointHandR()
                renderer.add(hand, V3(hand.x + 0.01f, hand.y + 0.075f, hand.z + 0.03f), 0.030f, 0.030f, Color(0xFF23202A))
                renderer.drawSphere(V3(hand.x + 0.012f, hand.y + 0.07f, hand.z + 0.045f), 0.022f, Color(0xFF7FD3F0), scope)
            }
            "cup" -> {
                val hand = figure.jointHandR()
                renderer.add(hand, V3(hand.x + 0.01f, hand.y + 0.055f, hand.z + 0.035f), 0.030f, 0.036f, Color(0xFFF4F0F3))
                renderer.add(V3(hand.x + 0.012f, hand.y + 0.05f, hand.z + 0.035f), V3(hand.x + 0.014f, hand.y + 0.058f, hand.z + 0.035f), 0.028f, 0.030f, Color(0xFF8A5A3A))
            }
            "handbag" -> {
                val hand = figure.jointHandR()
                renderer.add(hand, V3(hand.x + 0.02f, hand.y - 0.09f, hand.z + 0.03f), 0.008f, 0.008f, Color(0xFF7A5A38))
                renderer.add(V3(hand.x + 0.02f, hand.y - 0.09f, hand.z + 0.03f), V3(hand.x + 0.02f, hand.y - 0.19f, hand.z + 0.04f), 0.045f, 0.040f, Color(0xFFB5793F))
            }
            "backpack" -> {
                for (i in 0 until 12) {
                    val a0 = i / 12f * TAU
                    val a1 = (i + 1) / 12f * TAU
                    renderer.add(
                        body(cos(a0) * 0.10f, 1.22f, -0.10f + sin(a0) * 0.05f),
                        body(cos(a1) * 0.10f, 1.22f, -0.10f + sin(a1) * 0.05f),
                        0.030f, 0.030f, Color(0xFF3E6BA8)
                    )
                }
                renderer.add(body(-0.10f, 1.28f, -0.06f), body(-0.10f, 1.22f, -0.06f), 0.022f, 0.022f, Color(0xFF325A8E))
                renderer.add(body(0.10f, 1.28f, -0.06f), body(0.10f, 1.22f, -0.06f), 0.022f, 0.022f, Color(0xFF325A8E))
            }
            "vibrator" -> {
                val base = body(0f, 0.905f, 0.045f)
                val tip = body(0f, 0.895f, 0.135f)
                renderer.add(base, tip, 0.024f, 0.020f, Color(0xFFE75A8C))
                renderer.drawSphere(tip, 0.021f, Color(0xFFF07FA6), scope)
                renderer.add(V3(base.x, base.y - 0.02f, base.z - 0.02f), V3(base.x, base.y - 0.005f, base.z), 0.012f, 0.008f, Color(0xFFB03A66))
            }
            "red dress", "black dress", "skirt and top", "nightdress", "swimsuit" -> {
                val colour = when (item.name) {
                    "red dress" -> Color(0xFFD9455A)
                    "black dress" -> Color(0xFF2B2B33)
                    "swimsuit" -> Color(0xFF2E9E7B)
                    else -> Color(0xFFE8A33D)
                }
                val kind = when (item.name) {
                    "skirt and top" -> com.aibuilt.buildthecompleteappmeeraexactl.model.Outfit.CASUAL
                    "nightdress" -> com.aibuilt.buildthecompleteappmeeraexactl.model.Outfit.NIGHTDRESS
                    "swimsuit" -> com.aibuilt.buildthecompleteappmeeraexactl.model.Outfit.SWIMWEAR
                    else -> com.aibuilt.buildthecompleteappmeeraexactl.model.Outfit.PARTY_DRESS
                }
                OutfitPainter.draw(scope, renderer, figure, kind, colour, item.scale.coerceIn(0.5f, 1.6f) * 0f + 1f)
            }
        }
    }

    private fun drawMesh(
        renderer: Renderer,
        item: WearItem,
        mesh: GltfLoader.Loaded,
        head: (Float, Float, Float) -> V3,
        body: (Float, Float, Float) -> V3
    ) {
        val map = when (item.slot) {
            WearSlot.HAT -> head
            else -> body
        }
        val size = 0.34f * item.scale.coerceIn(0.2f, 3f)
        val yBase = when (item.slot) {
            WearSlot.HAT -> Skeleton.HEAD_Y + 0.06f
            WearSlot.GLASSES -> Skeleton.HEAD_Y + 0.02f
            WearSlot.HAND -> 0f
            WearSlot.BACK -> 1.25f
            WearSlot.INTERNAL -> 0.90f
            WearSlot.ON_BODY -> 0.95f
        }
        val colour = Color(item.colorHint)
        for (t in mesh.tris) {
            val a: V3
            val b: V3
            val c: V3
            if (item.slot == WearSlot.HAND) {
                val hand = renderer.let { _ -> V3(0f, 0f, 0f) }
                a = t.a; b = t.b; c = t.c
                val anchor = handAnchor(renderer, map)
                renderer.pathOf(
                    listOf(
                        anchor + V3((a.x - 0.5f) * size, a.y * size, (a.z - 0.5f) * size),
                        anchor + V3((b.x - 0.5f) * size, b.y * size, (b.z - 0.5f) * size),
                        anchor + V3((c.x - 0.5f) * size, c.y * size, (c.z - 0.5f) * size)
                    ),
                    rendererScope, colour
                )
            } else {
                renderer.pathOf(
                    listOf(
                        map((t.a.x - 0.5f) * size, yBase + t.a.y * size, (t.a.z - 0.5f) * size),
                        map((t.b.x - 0.5f) * size, yBase + t.b.y * size, (t.b.z - 0.5f) * size),
                        map((t.c.x - 0.5f) * size, yBase + t.c.y * size, (t.c.z - 0.5f) * size)
                    ),
                    rendererScope, colour
                )
            }
        }
    }

    private var rendererScope: DrawScope = DummyScope

    private object DummyScope : DrawScope by androidx.compose.ui.graphics.drawscope.CanvasDrawScope()

    private fun handAnchor(renderer: Renderer, map: (Float, Float, Float) -> V3): V3 = map(0f, 0f, 0f)

    fun begin(scope: DrawScope) {
        rendererScope = scope
    }
}
