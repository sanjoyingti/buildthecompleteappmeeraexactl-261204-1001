package com.aibuilt.buildthecompleteappmeeraexactl.engine

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.aibuilt.buildthecompleteappmeeraexactl.model.Outfit
import com.aibuilt.buildthecompleteappmeeraexactl.model.UndressStage
import com.aibuilt.buildthecompleteappmeeraexactl.model.WearItem
import com.aibuilt.buildthecompleteappmeeraexactl.model.WearSlot
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws hair colour, the outfit, the underwear and every worn object on top of
 * the body, each in the right place for the current pose.
 */
class Dresser(private val renderer: Renderer, private val camera: Camera3D) {

    private fun rot(p: V3, pivot: V3, yaw: Float, pitch: Float, roll: Float): V3 {
        var v = p - pivot
        var c = cos(yaw); var s = sin(yaw)
        v = V3(v.x * c + v.z * s, v.y, -v.x * s + v.z * c)
        c = cos(pitch); s = sin(pitch)
        v = V3(v.x, v.y * c - v.z * s, v.y * s + v.z * c)
        c = cos(roll); s = sin(roll)
        v = V3(v.x * c - v.y * s, v.x * s + v.y * c, v.z)
        return v + pivot
    }

    fun draw(
        scope: DrawScope,
        pose: Pose,
        face: FaceState,
        hairColor: Color,
        outfit: Outfit,
        outfitColor: Color,
        underwearColor: Color,
        stage: UndressStage,
        drop: Float,
        worn: List<WearItem>
    ) {
        val rootOff = V3(pose.swayX, pose.rootY, pose.rootZ)
        fun root(p: V3) = p + rootOff
        val hipPivot = root(Skeleton.hips)
        fun torso(p: V3): V3 = rot(root(p), hipPivot, 0f, pose.bodyLean, pose.bodyRoll)
        val neckP = torso(Skeleton.neck)
        fun head(p: V3): V3 = rot(
            root(p), neckP,
            pose.headYaw + face.headYaw,
            pose.headPitch + face.headPitch,
            pose.headRoll + face.headRoll
        )

        val fade = (1f - drop).coerceIn(0f, 1f)
        val slide = drop * 0.62f

        // lowest layer first: things carried on the back
        worn.filter { it.slot == WearSlot.BACK }.forEach { drawBackItem(scope, it, torso) }

        if (stage == UndressStage.DRESSED || drop > 0f) {
            drawOutfit(scope, outfit, outfitColor.copy(alpha = fade.coerceAtLeast(0.02f)), slide, torso)
        }
        if (stage != UndressStage.DRESSED && stage != UndressStage.NUDE) {
            drawUnderwear(scope, underwearColor, torso)
        } else if (stage == UndressStage.DRESSED && drop > 0.45f) {
            drawUnderwear(scope, underwearColor.copy(alpha = (drop - 0.45f) * 1.8f), torso)
        }

        worn.filter { it.slot == WearSlot.INTERNAL }.forEach { drawInternal(scope, it, torso) }
        worn.filter { it.slot == WearSlot.HAND }.forEach { drawHandItem(scope, it) }

        drawHair(scope, hairColor, head)

        worn.filter { it.slot == WearSlot.HAT }.forEach { drawHat(scope, it, head) }
        worn.filter { it.slot == WearSlot.GLASSES }.forEach { drawGlasses(scope, it, head) }
    }

    private fun seg(a: V3, b: V3, ra: Float, rb: Float, color: Color, scope: DrawScope) {
        if (color.alpha < 0.03f) return
        renderer.drawSeg(Renderer.Seg(a, b, ra, rb, color, ""), scope)
    }

    private fun drawOutfit(
        scope: DrawScope,
        outfit: Outfit,
        color: Color,
        slide: Float,
        torso: (V3) -> V3
    ) {
        val dark = Color(
            red = (color.red * 0.82f), green = (color.green * 0.82f),
            blue = (color.blue * 0.85f), alpha = color.alpha
        )
        val light = Color(
            red = (color.red + (1f - color.red) * 0.16f).coerceAtMost(1f),
            green = (color.green + (1f - color.green) * 0.16f).coerceAtMost(1f),
            blue = (color.blue + (1f - color.blue) * 0.16f).coerceAtMost(1f),
            alpha = color.alpha
        )
        fun down(p: V3) = V3(p.x, p.y - slide, p.z)

        when (outfit) {
            Outfit.SUNDRESS -> {
                seg(down(torso(V3(-0.085f, 1.43f, 0.01f))), down(torso(V3(-0.07f, 1.30f, 0.075f))), 0.016f, 0.020f, color, scope)
                seg(down(torso(V3(0.085f, 1.43f, 0.01f))), down(torso(V3(0.07f, 1.30f, 0.075f))), 0.016f, 0.020f, color, scope)
                seg(down(torso(V3(-0.115f, 1.32f, 0.055f))), down(torso(V3(0.115f, 1.32f, 0.055f))), 0.075f, 0.075f, color, scope)
                seg(down(torso(V3(-0.11f, 1.24f, 0.05f))), down(torso(V3(0.11f, 1.24f, 0.05f))), 0.072f, 0.072f, color, scope)
                seg(down(torso(V3(-0.098f, 1.14f, 0.03f))), down(torso(V3(0.098f, 1.14f, 0.03f))), 0.062f, 0.062f, color, scope)
                seg(down(torso(V3(-0.105f, 1.06f, 0.02f))), down(torso(V3(0.105f, 1.06f, 0.02f))), 0.090f, 0.090f, color, scope)
                seg(down(torso(V3(-0.135f, 0.92f, 0.01f))), down(torso(V3(0.135f, 0.92f, 0.01f))), 0.125f, 0.125f, color, scope)
                seg(down(torso(V3(-0.165f, 0.74f, 0.01f))), down(torso(V3(0.165f, 0.74f, 0.01f))), 0.155f, 0.155f, color, scope)
                seg(down(torso(V3(-0.175f, 0.60f, 0.01f))), down(torso(V3(0.175f, 0.60f, 0.01f))), 0.170f, 0.170f, color, scope)
                seg(down(torso(V3(-0.175f, 0.58f, 0.01f))), down(torso(V3(0.175f, 0.58f, 0.01f))), 0.168f, 0.168f, dark, scope)
                seg(down(torso(V3(-0.05f, 1.33f, 0.09f))), down(torso(V3(0.05f, 1.33f, 0.09f))), 0.055f, 0.055f, light, scope)
            }
            Outfit.PARTY_DRESS -> {
                seg(down(torso(V3(-0.10f, 1.34f, 0.05f))), down(torso(V3(0.10f, 1.34f, 0.05f))), 0.070f, 0.070f, color, scope)
                seg(down(torso(V3(-0.105f, 1.22f, 0.03f))), down(torso(V3(0.105f, 1.22f, 0.03f))), 0.070f, 0.070f, color, scope)
                seg(down(torso(V3(-0.10f, 1.10f, 0.02f))), down(torso(V3(0.10f, 1.10f, 0.02f))), 0.075f, 0.075f, color, scope)
                seg(down(torso(V3(-0.125f, 0.98f, 0.01f))), down(torso(V3(0.125f, 0.98f, 0.01f))), 0.110f, 0.110f, color, scope)
                seg(down(torso(V3(-0.145f, 0.84f, 0.01f))), down(torso(V3(0.145f, 0.84f, 0.01f))), 0.130f, 0.130f, color, scope)
                seg(down(torso(V3(-0.140f, 0.75f, 0.01f))), down(torso(V3(0.140f, 0.75f, 0.01f))), 0.135f, 0.135f, dark, scope)
                seg(down(torso(V3(-0.045f, 1.33f, 0.095f))), down(torso(V3(0.045f, 1.33f, 0.095f))), 0.050f, 0.050f, light, scope)
            }
            Outfit.CASUAL -> {
                seg(down(torso(V3(-0.10f, 1.33f, 0.05f))), down(torso(V3(0.10f, 1.33f, 0.05f))), 0.070f, 0.070f, color, scope)
                seg(down(torso(V3(-0.098f, 1.16f, 0.03f))), down(torso(V3(0.098f, 1.16f, 0.03f))), 0.070f, 0.070f, color, scope)
                seg(down(torso(V3(-0.098f, 1.10f, 0.03f))), down(torso(V3(0.098f, 1.10f, 0.03f))), 0.072f, 0.072f, dark, scope)
                seg(down(torso(V3(-0.115f, 1.02f, 0.02f))), down(torso(V3(0.115f, 1.02f, 0.02f))), 0.100f, 0.100f, color, scope)
                seg(down(torso(V3(-0.140f, 0.88f, 0.01f))), down(torso(V3(0.140f, 0.88f, 0.01f))), 0.140f, 0.140f, color, scope)
                seg(down(torso(V3(-0.155f, 0.78f, 0.01f))), down(torso(V3(0.155f, 0.78f, 0.01f))), 0.155f, 0.155f, color, scope)
            }
            Outfit.NIGHTDRESS -> {
                seg(down(torso(V3(-0.085f, 1.41f, 0.01f))), down(torso(V3(-0.06f, 1.30f, 0.07f))), 0.014f, 0.016f, color, scope)
                seg(down(torso(V3(0.085f, 1.41f, 0.01f))), down(torso(V3(0.06f, 1.30f, 0.07f))), 0.014f, 0.016f, color, scope)
                seg(down(torso(V3(-0.11f, 1.30f, 0.05f))), down(torso(V3(0.11f, 1.30f, 0.05f))), 0.080f, 0.080f, color, scope)
                seg(down(torso(V3(-0.105f, 1.14f, 0.03f))), down(torso(V3(0.105f, 1.14f, 0.03f))), 0.090f, 0.090f, color, scope)
                seg(down(torso(V3(-0.135f, 0.96f, 0.01f))), down(torso(V3(0.135f, 0.96f, 0.01f))), 0.130f, 0.130f, color, scope)
                seg(down(torso(V3(-0.170f, 0.70f, 0.01f))), down(torso(V3(0.170f, 0.70f, 0.01f))), 0.170f, 0.170f, color, scope)
                seg(down(torso(V3(-0.185f, 0.42f, 0.01f))), down(torso(V3(0.185f, 0.42f, 0.01f))), 0.190f, 0.190f, color, scope)
                seg(down(torso(V3(-0.190f, 0.14f, 0.01f))), down(torso(V3(0.190f, 0.14f, 0.01f))), 0.195f, 0.195f, dark, scope)
            }
            Outfit.SPORTS -> {
                seg(down(torso(V3(-0.10f, 1.35f, 0.05f))), down(torso(V3(0.10f, 1.35f, 0.05f))), 0.065f, 0.065f, color, scope)
                seg(down(torso(V3(-0.098f, 1.24f, 0.04f))), down(torso(V3(0.098f, 1.24f, 0.04f))), 0.060f, 0.060f, color, scope)
                seg(down(torso(V3(-0.098f, 1.20f, 0.04f))), down(torso(V3(0.098f, 1.20f, 0.04f))), 0.058f, 0.058f, dark, scope)
                seg(down(torso(V3(-0.115f, 1.00f, 0.02f))), down(torso(V3(0.115f, 1.00f, 0.02f))), 0.100f, 0.100f, color, scope)
                seg(down(torso(V3(-0.120f, 0.90f, 0.02f))), down(torso(V3(0.120f, 0.90f, 0.02f))), 0.100f, 0.100f, color, scope)
                seg(down(torso(V3(-0.082f, 0.86f, 0.02f))), down(torso(V3(0.082f, 0.86f, 0.02f))), 0.070f, 0.070f, color, scope)
                seg(down(torso(V3(-0.080f, 0.74f, 0.02f))), down(torso(V3(0.080f, 0.74f, 0.02f))), 0.070f, 0.070f, color, scope)
            }
            Outfit.SWIMWEAR -> {
                seg(down(torso(V3(-0.085f, 1.34f, 0.06f))), down(torso(V3(0.085f, 1.34f, 0.06f))), 0.056f, 0.056f, color, scope)
                seg(down(torso(V3(-0.030f, 1.34f, 0.08f))), down(torso(V3(0.030f, 1.34f, 0.08f))), 0.030f, 0.030f, dark, scope)
                seg(down(torso(V3(-0.100f, 1.06f, 0.03f))), down(torso(V3(0.100f, 1.06f, 0.03f))), 0.080f, 0.080f, color, scope)
                seg(down(torso(V3(-0.105f, 0.98f, 0.02f))), down(torso(V3(0.105f, 0.98f, 0.02f))), 0.082f, 0.082f, color, scope)
                seg(down(torso(V3(-0.070f, 0.92f, 0.02f))), down(torso(V3(0.070f, 0.92f, 0.02f))), 0.060f, 0.060f, dark, scope)
            }
        }
    }

    private fun drawUnderwear(scope: DrawScope, color: Color, torso: (V3) -> V3) {
        val dark = Color(color.red * 0.85f, color.green * 0.85f, color.blue * 0.85f, color.alpha)
        // bra
        seg(torso(V3(-0.105f, 1.30f, 0.045f)), torso(V3(0.105f, 1.30f, 0.045f)), 0.050f, 0.050f, color, scope)
        seg(torso(V3(-0.095f, 1.34f, 0.06f)), torso(V3(-0.02f, 1.35f, 0.07f)), 0.042f, 0.038f, color, scope)
        seg(torso(V3(0.095f, 1.34f, 0.06f)), torso(V3(0.02f, 1.35f, 0.07f)), 0.042f, 0.038f, color, scope)
        seg(torso(V3(-0.10f, 1.395f, 0.02f)), torso(V3(-0.05f, 1.35f, 0.05f)), 0.008f, 0.010f, dark, scope)
        seg(torso(V3(0.10f, 1.395f, 0.02f)), torso(V3(0.05f, 1.35f, 0.05f)), 0.008f, 0.010f, dark, scope)
        // briefs
        seg(torso(V3(-0.105f, 1.02f, 0.02f)), torso(V3(0.105f, 1.02f, 0.02f)), 0.085f, 0.085f, color, scope)
        seg(torso(V3(-0.100f, 0.96f, 0.02f)), torso(V3(0.100f, 0.96f, 0.02f)), 0.082f, 0.082f, color, scope)
        seg(torso(V3(-0.085f, 0.92f, 0.02f)), torso(V3(0.085f, 0.92f, 0.02f)), 0.070f, 0.070f, color, scope)
        seg(torso(V3(-0.060f, 0.895f, 0.045f)), torso(V3(0.060f, 0.895f, 0.045f)), 0.045f, 0.045f, dark, scope)
    }

    private fun drawHair(scope: DrawScope, hair: Color, head: (V3) -> V3) {
        val hairDark = Color(hair.red * 0.8f, hair.green * 0.8f, hair.blue * 0.8f, hair.alpha)
        renderer.drawSphere(head(V3(0f, Skeleton.HEAD_Y + 0.028f, -0.020f)), 0.109f, hair, scope)
        renderer.drawSphere(head(V3(-0.055f, Skeleton.HEAD_Y + 0.030f, -0.045f)), 0.082f, hair, scope)
        renderer.drawSphere(head(V3(0.055f, Skeleton.HEAD_Y + 0.030f, -0.045f)), 0.082f, hair, scope)
        seg(head(V3(-0.088f, Skeleton.HEAD_Y + 0.070f, 0.045f)), head(V3(-0.030f, Skeleton.HEAD_Y + 0.048f, 0.098f)), 0.042f, 0.026f, hair, scope)
        seg(head(V3(0.088f, Skeleton.HEAD_Y + 0.070f, 0.045f)), head(V3(0.030f, Skeleton.HEAD_Y + 0.048f, 0.098f)), 0.042f, 0.026f, hair, scope)
        seg(head(V3(0f, Skeleton.HEAD_Y + 0.086f, 0.070f)), head(V3(0f, Skeleton.HEAD_Y + 0.040f, 0.104f)), 0.046f, 0.020f, hair, scope)
        val back = listOf(-0.09f, -0.055f, -0.02f, 0.02f, 0.055f, 0.09f)
        back.forEachIndexed { i, x ->
            val sway = sin(i * 1.1f) * 0.012f
            seg(
                head(V3(x, Skeleton.HEAD_Y + 0.010f, -0.070f)),
                head(V3(x * 1.15f + sway, Skeleton.HEAD_Y - 0.34f, -0.058f)),
                0.030f, 0.019f, if (i % 2 == 0) hair else hairDark, scope
            )
        }
        seg(head(V3(-0.088f, Skeleton.HEAD_Y + 0.010f, 0.030f)), head(V3(-0.104f, Skeleton.HEAD_Y - 0.30f, 0.030f)), 0.026f, 0.016f, hairDark, scope)
        seg(head(V3(0.088f, Skeleton.HEAD_Y + 0.010f, 0.030f)), head(V3(0.104f, Skeleton.HEAD_Y - 0.30f, 0.030f)), 0.026f, 0.016f, hairDark, scope)
    }

    private fun drawHat(scope: DrawScope, item: WearItem, head: (V3) -> V3) {
        val c = fitColor(item.colorHint)
        val brim = c.darken(0.15f)
        renderer.drawSphere(head(V3(0f, Skeleton.HEAD_Y + 0.105f, 0.005f)), 0.085f, brim, scope)
        seg(
            head(V3(-0.155f, Skeleton.HEAD_Y + 0.112f, 0.02f)),
            head(V3(0.155f, Skeleton.HEAD_Y + 0.112f, 0.02f)),
            0.012f, 0.012f, c, scope
        )
        renderer.drawSphere(head(V3(0f, Skeleton.HEAD_Y + 0.135f, 0.005f)), 0.070f, c, scope)
    }

    private fun drawGlasses(scope: DrawScope, item: WearItem, head: (V3) -> V3) {
        val c = Color(0xFF2B2530)
        renderer.drawOutlineCircle(head(V3(-0.036f, Skeleton.eyeLY, Skeleton.faceZ + 0.02f)), 0.030f, c.copy(alpha = 0.9f), 3f, scope)
        renderer.drawOutlineCircle(head(V3(0.036f, Skeleton.eyeLY, Skeleton.faceZ + 0.02f)), 0.030f, c.copy(alpha = 0.9f), 3f, scope)
        seg(head(V3(-0.008f, Skeleton.eyeLY, Skeleton.faceZ + 0.022f)), head(V3(0.008f, Skeleton.eyeLY, Skeleton.faceZ + 0.022f)), 0.004f, 0.004f, c, scope)
        seg(head(V3(-0.066f, Skeleton.eyeLY, Skeleton.faceZ + 0.01f)), head(V3(-0.092f, Skeleton.eyeLY + 0.005f, 0f)), 0.004f, 0.004f, c, scope)
        seg(head(V3(0.066f, Skeleton.eyeLY, Skeleton.faceZ + 0.01f)), head(V3(0.092f, Skeleton.eyeLY + 0.005f, 0f)), 0.004f, 0.004f, c, scope)
    }

    private fun drawHandItem(scope: DrawScope, item: WearItem) {
        val hand = if (item.name.contains("phone", true) || item.name.contains("cup", true)) {
            V3(Skeleton.handR.x, Skeleton.handR.y + 0.02f, Skeleton.handR.z + 0.03f)
        } else {
            V3(Skeleton.handR.x, Skeleton.handR.y + 0.02f, Skeleton.handR.z + 0.03f)
        }
        when {
            item.name.contains("rose", true) -> {
                seg(V3(hand.x, hand.y - 0.10f, hand.z), V3(hand.x, hand.y + 0.10f, hand.z), 0.006f, 0.006f, Color(0xFF3E7A3A), scope)
                renderer.drawSphere(V3(hand.x, hand.y + 0.12f, hand.z), 0.026f, Color(0xFFD33A57), scope)
                renderer.drawSphere(V3(hand.x, hand.y + 0.12f, hand.z), 0.013f, Color(0xFF9C1F38), scope)
            }
            item.name.contains("phone", true) -> {
                seg(V3(hand.x, hand.y - 0.05f, hand.z), V3(hand.x, hand.y + 0.06f, hand.z), 0.026f, 0.026f, Color(0xFF23212A), scope)
                seg(V3(hand.x, hand.y - 0.035f, hand.z + 0.024f), V3(hand.x, hand.y + 0.045f, hand.z + 0.024f), 0.020f, 0.020f, Color(0xFF7FD8F0), scope)
            }
            item.name.contains("cup", true) || item.name.contains("mug", true) -> {
                seg(V3(hand.x, hand.y - 0.035f, hand.z), V3(hand.x, hand.y + 0.045f, hand.z), 0.026f, 0.030f, Color(0xFFF2EFEA), scope)
                seg(V3(hand.x + 0.030f, hand.y, hand.z), V3(hand.x + 0.048f, hand.y, hand.z), 0.008f, 0.008f, Color(0xFFF2EFEA), scope)
            }
            else -> {
                seg(V3(hand.x, hand.y - 0.09f, hand.z), V3(hand.x, hand.y + 0.02f, hand.z), 0.030f, 0.026f, fitColor(item.colorHint), scope)
                seg(V3(hand.x - 0.05f, hand.y - 0.09f, hand.z), V3(hand.x + 0.05f, hand.y - 0.09f, hand.z), 0.010f, 0.010f, Color(0xFF6B4A2A), scope)
            }
        }
    }

    private fun drawBackItem(scope: DrawScope, item: WearItem, torso: (V3) -> V3) {
        val c = fitColor(item.colorHint)
        seg(torso(V3(-0.09f, 1.36f, -0.06f)), torso(V3(0.09f, 1.36f, -0.06f)), 0.030f, 0.030f, c, scope)
        seg(torso(V3(-0.11f, 1.30f, -0.10f)), torso(V3(0.11f, 1.30f, -0.10f)), 0.070f, 0.070f, c, scope)
        seg(torso(V3(-0.11f, 1.12f, -0.10f)), torso(V3(0.11f, 1.12f, -0.10f)), 0.075f, 0.075f, c, scope)
        seg(torso(V3(-0.11f, 1.12f, -0.10f)), torso(V3(0.11f, 1.12f, -0.10f)), 0.070f, 0.070f, c.darken(0.15f), scope)
    }

    private fun drawInternal(scope: DrawScope, item: WearItem, torso: (V3) -> V3) {
        val c = item.colorHint.let { if (it == 0) 0xFFE75A8C.toInt() else it }
        val color = fitColor(c)
        val base = torso(V3(0f, 0.90f, 0.055f))
        val tip = torso(V3(0.012f, 0.966f, 0.055f))
        seg(base, tip, 0.020f, 0.014f, color, scope)
        renderer.drawSphere(tip, 0.016f, color.lighten(0.2f), scope)
        seg(base, V3(base.x + 0.004f, base.y + 0.02f, base.z + 0.03f), 0.008f, 0.006f, color.darken(0.2f), scope)
    }

    private fun fitColor(hint: Int): Color =
        if (hint == 0) Color(0xFFE75A8C) else Color(hint)
}
