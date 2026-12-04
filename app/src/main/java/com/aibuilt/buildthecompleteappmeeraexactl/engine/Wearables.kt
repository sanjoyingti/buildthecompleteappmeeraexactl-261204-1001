package com.aibuilt.buildthecompleteappmeeraexactl.engine

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.aibuilt.buildthecompleteappmeeraexactl.model.WearItem
import com.aibuilt.buildthecompleteappmeeraexactl.model.WearSlot

/** Everything she can hold, wear on her head, on her back or inside. */
class Wearables(private val renderer: Renderer, private val figure: Figure3D) {

    fun draw(scope: DrawScope, worn: List<WearItem>) {
        worn.forEach { item ->
            when (item.slot) {
                WearSlot.HAT -> hat(scope, item)
                WearSlot.GLASSES -> glasses(item)
                WearSlot.HAND -> handItem(scope, item)
                WearSlot.BACK -> back(item)
                WearSlot.INTERNAL -> internal(scope, item)
                WearSlot.ON_BODY -> Unit
            }
        }
    }

    private fun head(x: Float, y: Float, z: Float, item: WearItem): V3 =
        figure.headPoint(
            x * item.scale + item.offsetX,
            y * item.scale + item.offsetY,
            z * item.scale
        )

    private fun hat(scope: DrawScope, item: WearItem) {
        val color = Color(0xFFF2D8A8)
        val band = Color(0xFFB4874C)
        val cy = Skeleton.HEAD_Y + 0.085f + item.offsetY
        renderer.drawSphere(head(0f, cy + 0.03f, -0.005f, item), 0.085f, color, scope)
        renderer.addHead(
            head(-0.175f, cy, 0.02f, item), head(0.175f, cy, 0.02f, item),
            0.020f, 0.020f, color
        )
        renderer.addHead(
            head(-0.11f, cy + 0.028f, 0.03f, item), head(0.11f, cy + 0.028f, 0.03f, item),
            0.014f, 0.014f, band
        )
    }

    private fun glasses(item: WearItem) {
        val frame = Color(0xFF2A2328)
        val lens = Color(0xFFBFD8E8).copy(alpha = 0.55f)
        val y = Skeleton.eyeLY + item.offsetY
        renderer.drawSphere(head(Skeleton.eyeLX, y, Skeleton.faceZ + 0.008f, item), 0.026f, lens, scopeOf())
        renderer.drawSphere(head(Skeleton.eyeRX, y, Skeleton.faceZ + 0.008f, item), 0.026f, lens, scopeOf())
        renderer.addHead(
            head(Skeleton.eyeLX - 0.028f, y + 0.012f, Skeleton.faceZ + 0.004f, item),
            head(Skeleton.eyeLX + 0.028f, y + 0.012f, Skeleton.faceZ + 0.004f, item),
            0.0035f, 0.0035f, frame
        )
        renderer.addHead(
            head(Skeleton.eyeRX - 0.028f, y + 0.012f, Skeleton.faceZ + 0.004f, item),
            head(Skeleton.eyeRX + 0.028f, y + 0.012f, Skeleton.faceZ + 0.004f, item),
            0.0035f, 0.0035f, frame
        )
        renderer.addHead(
            head(Skeleton.eyeLX + 0.028f, y + 0.012f, Skeleton.faceZ + 0.004f, item),
            head(Skeleton.eyeRX - 0.028f, y + 0.012f, Skeleton.faceZ + 0.004f, item),
            0.0028f, 0.0028f, frame
        )
        renderer.addHead(
            head(-0.096f, y + 0.014f, Skeleton.faceZ - 0.004f, item),
            head(Skeleton.eyeLX - 0.028f, y + 0.012f, Skeleton.faceZ + 0.004f, item),
            0.0025f, 0.0025f, frame
        )
        renderer.addHead(
            head(0.096f, y + 0.014f, Skeleton.faceZ - 0.004f, item),
            head(Skeleton.eyeRX + 0.028f, y + 0.012f, Skeleton.faceZ + 0.004f, item),
            0.0025f, 0.0025f, frame
        )
    }

    private fun scopeOf(): DrawScope = lastScope

    private fun handItem(scope: DrawScope, item: WearItem) {
        val hand = figure.jointHandR()
        val anchor = V3(
            hand.x + item.offsetX + 0.012f,
            hand.y + item.offsetY - 0.02f,
            hand.z + 0.02f
        )
        val name = item.name.lowercase()
        when {
            name.contains("rose") || name.contains("flower") -> {
                val stem = Color(0xFF3E7A45)
                val bud = item.colorHint.let { if (it == -1) Color(0xFFD9455A) else Color(it) }
                renderer.add(anchor, V3(anchor.x + 0.01f, anchor.y + 0.19f, anchor.z + 0.03f), 0.006f, 0.005f, stem)
                renderer.drawSphere(V3(anchor.x + 0.012f, anchor.y + 0.21f, anchor.z + 0.034f), 0.026f, bud, scope)
                renderer.drawSphere(V3(anchor.x + 0.004f, anchor.y + 0.20f, anchor.z + 0.028f), 0.017f, bud.darken(0.18f), scope)
            }
            name.contains("phone") -> {
                val body = Color(0xFF23262B)
                renderer.add(
                    V3(anchor.x, anchor.y + 0.10f, anchor.z + 0.01f),
                    V3(anchor.x, anchor.y - 0.02f, anchor.z + 0.01f), 0.045f, 0.042f, body
                )
                renderer.drawSphere(V3(anchor.x - 0.005f, anchor.y + 0.06f, anchor.z + 0.028f), 0.030f, Color(0xFF8EC6E8), scope)
            }
            name.contains("cup") || name.contains("mug") -> {
                val cup = Color(0xFFF0EDEA)
                renderer.add(
                    V3(anchor.x, anchor.y + 0.09f, anchor.z + 0.01f),
                    V3(anchor.x, anchor.y - 0.01f, anchor.z + 0.01f), 0.040f, 0.033f, cup
                )
                renderer.add(
                    V3(anchor.x + 0.04f, anchor.y + 0.07f, anchor.z + 0.01f),
                    V3(anchor.x + 0.04f, anchor.y + 0.02f, anchor.z + 0.01f), 0.012f, 0.012f, cup.darken(0.15f)
                )
            }
            name.contains("bag") -> {
                val bag = Color(0xFF9C6BB0)
                renderer.add(
                    V3(anchor.x, anchor.y + 0.04f, anchor.z + 0.01f),
                    V3(anchor.x, anchor.y - 0.12f, anchor.z + 0.01f), 0.055f, 0.048f, bag
                )
                renderer.add(
                    V3(anchor.x - 0.03f, anchor.y + 0.05f, anchor.z + 0.01f),
                    V3(anchor.x + 0.03f, anchor.y + 0.05f, anchor.z + 0.01f), 0.006f, 0.006f, bag.darken(0.3f)
                )
            }
            else -> {
                val c = Color(0xFFE75A8C)
                renderer.drawSphere(anchor, 0.035f, c, scope)
            }
        }
    }

    private fun back(item: WearItem) {
        val c = Color(0xFF4C7DE0)
        val a = figure.point(item.offsetX - 0.10f, 1.34f + item.offsetY, -0.10f)
        val b = figure.point(item.offsetX + 0.10f, 1.10f + item.offsetY, -0.12f)
        renderer.add(a, b, 0.115f, 0.095f, c, "backpack")
        renderer.add(
            figure.point(item.offsetX - 0.09f, 1.36f, -0.02f),
            figure.point(item.offsetX + 0.09f, 1.36f, -0.02f), 0.012f, 0.012f, c.darken(0.25f)
        )
    }

    private fun internal(scope: DrawScope, item: WearItem) {
        val c = item.colorHint.let { if (it == -1) Color(0xFFE75A8C) else Color(it) }
        val top = figure.point(item.offsetX, 0.905f + item.offsetY, 0.085f)
        val base = figure.point(item.offsetX + 0.004f, 0.855f + item.offsetY, 0.095f)
        renderer.add(top, base, 0.021f, 0.024f, c, "toy")
        renderer.drawSphere(base, 0.024f, c.darken(0.12f), scope)
        renderer.add(
            figure.point(item.offsetX, 0.905f, 0.075f),
            figure.point(item.offsetX + 0.05f, 0.975f, 0.055f), 0.008f, 0.008f, c.darken(0.3f)
        )
    }

    private var lastScope: DrawScope? = null

    fun remember(scope: DrawScope) { lastScope = scope }
}
