package com.aibuilt.buildthecompleteappmeeraexactl.engine

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.aibuilt.buildthecompleteappmeeraexactl.model.WearItem
import com.aibuilt.buildthecompleteappmeeraexactl.model.WearSlot

/** Paints wardrobe props at their anchors so they follow the body. */
class ItemPainter(private val renderer: Renderer, private val figure: Figure3D) {

    fun draw(scope: DrawScope, items: List<WearItem>) {
        items.forEach { item ->
            if (item.builtIn) drawStock(scope, item) else drawFetched(scope, item)
        }
    }

    private fun drawStock(scope: DrawScope, item: WearItem) {
        when (item.slot) {
            WearSlot.HAT -> hat(scope)
            WearSlot.GLASSES -> glasses(scope)
            WearSlot.HAND -> when {
                item.name.contains("rose") || item.name.contains("flower") -> rose(scope)
                item.name.contains("phone") -> phone(scope)
                item.name.contains("cup") || item.name.contains("mug") -> cup(scope)
                else -> bag(scope)
            }
            WearSlot.INTERNAL -> vibrator(scope)
            WearSlot.BACK -> backpack(scope)
            WearSlot.ON_BODY -> Unit
        }
    }

    private fun hat(scope: DrawScope) {
        val base = figure.headPoint(0f, Skeleton.HEAD_Y + 0.095f, 0f)
        val brim = Color(0xFFE8C26A)
        val crown = Color(0xFFD9A94A)
        renderer.ring(base, 0.155f, 0.42f, brim.darken(0.12f), scope, 12f)
        renderer.ring(V3(base.x, base.y - 0.004f, base.z), 0.135f, 0.42f, brim, scope, 10f)
        renderer.add(base, V3(base.x, base.y + 0.075f, base.z), 0.105f, 0.082f, crown)
        renderer.ring(V3(base.x, base.y + 0.075f, base.z), 0.082f, 0.5f, crown.lighten(0.2f), scope, 5f)
    }

    private fun glasses(scope: DrawScope) {
        val frame = Color(0xFF2B2B33)
        val z = Skeleton.faceZ + 0.012f
        val l = figure.headPoint(Skeleton.eyeLX, Skeleton.eyeLY, z)
        val r = figure.headPoint(Skeleton.eyeRX, Skeleton.eyeLY, z)
        renderer.ring(l, 0.031f, 0.85f, frame, scope, 3.2f)
        renderer.ring(r, 0.031f, 0.85f, frame, scope, 3.2f)
        renderer.add(
            figure.headPoint(-0.008f, Skeleton.eyeLY, z), figure.headPoint(0.008f, Skeleton.eyeLY, z),
            0.0022f, 0.0022f, frame
        )
        renderer.add(
            figure.headPoint(-0.062f, Skeleton.eyeLY + 0.004f, z - 0.01f),
            figure.headPoint(-0.094f, Skeleton.eyeLY + 0.008f, -0.01f), 0.0022f, 0.0022f, frame
        )
        renderer.add(
            figure.headPoint(0.062f, Skeleton.eyeLY + 0.004f, z - 0.01f),
            figure.headPoint(0.094f, Skeleton.eyeLY + 0.008f, -0.01f), 0.0022f, 0.0022f, frame
        )
    }

    private fun rose(scope: DrawScope) {
        val hand = figure.jointHandR()
        val stem = Color(0xFF3E7A3A)
        val bloom = Color(0xFFD9455A)
        renderer.add(hand, V3(hand.x + 0.01f, hand.y + 0.16f, hand.z + 0.01f), 0.006f, 0.005f, stem)
        renderer.drawSphere(V3(hand.x + 0.012f, hand.y + 0.185f, hand.z + 0.012f), 0.028f, bloom, scope)
        renderer.drawSphere(V3(hand.x + 0.020f, hand.y + 0.195f, hand.z + 0.020f), 0.015f, bloom.lighten(0.2f), scope)
        renderer.add(
            V3(hand.x - 0.008f, hand.y + 0.10f, hand.z), V3(hand.x + 0.028f, hand.y + 0.135f, hand.z),
            0.004f, 0.003f, stem.lighten(0.15f)
        )
    }

    private fun phone(scope: DrawScope) {
        val hand = figure.jointHandR()
        val body = Color(0xFF23232B)
        renderer.add(hand, V3(hand.x + 0.005f, hand.y + 0.085f, hand.z + 0.02f), 0.026f, 0.028f, body)
        renderer.add(
            V3(hand.x + 0.005f, hand.y + 0.03f, hand.z + 0.026f),
            V3(hand.x + 0.005f, hand.y + 0.075f, hand.z + 0.026f), 0.019f, 0.019f, Color(0xFF6FA8FF)
        )
    }

    private fun cup(scope: DrawScope) {
        val hand = figure.jointHandL()
        val white = Color(0xFFF2EEF0)
        renderer.add(hand, V3(hand.x - 0.005f, hand.y + 0.075f, hand.z + 0.02f), 0.026f, 0.030f, white)
        renderer.ring(V3(hand.x - 0.005f, hand.y + 0.075f, hand.z + 0.02f), 0.030f, 0.35f, white.darken(0.2f), scope, 3f)
    }

    private fun bag(scope: DrawScope) {
        val hand = figure.jointHandR()
        val leather = Color(0xFF8A4B32)
        renderer.ring(V3(hand.x + 0.005f, hand.y + 0.02f, hand.z + 0.01f), 0.055f, 1.6f, leather.darken(0.15f), scope, 3f)
        renderer.add(
            V3(hand.x + 0.005f, hand.y - 0.005f, hand.z + 0.01f),
            V3(hand.x + 0.005f, hand.y - 0.075f, hand.z + 0.01f), 0.030f, 0.048f, leather
        )
    }

    private fun vibrator(scope: DrawScope) {
        val base = figure.point(0f, 0.875f, 0.098f)
        val body = Color(0xFFE75A8C)
        renderer.add(base, V3(base.x, base.y - 0.055f, base.z + 0.012f), 0.024f, 0.020f, body)
        renderer.drawSphere(V3(base.x, base.y + 0.008f, base.z), 0.023f, body.lighten(0.12f), scope)
        renderer.drawSphere(V3(base.x, base.y - 0.062f, base.z + 0.014f), 0.012f, Color(0xFFC9C9D2), scope)
    }

    private fun backpack(scope: DrawScope) {
        val back = figure.point(0f, 1.25f, -0.16f)
        val cloth = Color(0xFF4C6FA8)
        renderer.add(V3(back.x, back.y + 0.09f, back.z), V3(back.x, back.y - 0.09f, back.z), 0.105f, 0.095f, cloth)
        renderer.add(
            figure.point(-0.09f, 1.40f, 0.02f), figure.point(-0.07f, 1.28f, -0.12f), 0.014f, 0.012f, cloth.darken(0.2f)
        )
        renderer.add(
            figure.point(0.09f, 1.40f, 0.02f), figure.point(0.07f, 1.28f, -0.12f), 0.014f, 0.012f, cloth.darken(0.2f)
        )
    }

    private fun drawFetched(scope: DrawScope, item: WearItem) {
        val anchor = when (item.slot) {
            WearSlot.HAT -> figure.headPoint(item.offsetX * 0.2f, Skeleton.HEAD_Y + 0.10f + item.offsetY * 0.3f, 0f)
            WearSlot.GLASSES -> figure.headPoint(item.offsetX * 0.2f, Skeleton.eyeLY + item.offsetY * 0.3f, Skeleton.faceZ + 0.02f)
            WearSlot.HAND -> figure.jointHandR() + V3(item.offsetX * 0.2f, item.offsetY * 0.3f, 0.03f)
            WearSlot.BACK -> figure.point(0f, 1.25f + item.offsetY * 0.3f, -0.17f)
            WearSlot.INTERNAL -> figure.point(item.offsetX * 0.1f, 0.885f + item.offsetY * 0.2f, 0.10f)
            WearSlot.ON_BODY -> figure.point(item.offsetX * 0.15f, 1.22f + item.offsetY * 0.4f, 0.06f)
        }
        val size = 0.09f * item.scale
        val tint = Color(item.colorHint)
        renderer.add(
            anchor + V3(0f, -size, 0f), anchor + V3(0f, size, 0f),
            size * 0.62f, size * 0.62f, tint.copy(alpha = 0.92f)
        )
        renderer.add(
            anchor + V3(0f, -size, 0.005f), anchor + V3(0f, size, 0.005f),
            0.006f, 0.006f, tint.lighten(0.45f)
        )
    }
}
