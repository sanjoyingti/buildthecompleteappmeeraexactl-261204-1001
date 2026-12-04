package com.aibuilt.buildthecompleteappmeeraexactl.engine

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.aibuilt.buildthecompleteappmeeraexactl.model.Outfit
import com.aibuilt.buildthecompleteappmeeraexactl.model.UndressStage
import kotlin.math.cos
import kotlin.math.sin

/** Clothes drawn over the body, using the same pose maths as the figure. */
class Outfit3D(private val renderer: Renderer, private val camera: Camera3D) {

    private var pose = Pose()

    fun set(p: Pose) {
        pose = p
    }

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

    private fun root(p: V3) = p + V3(pose.swayX, pose.rootY, pose.rootZ)

    private fun torso(p: V3): V3 =
        rot(root(p), root(Skeleton.hips), 0f, pose.bodyLean, pose.bodyRoll)

    fun draw(
        outfit: Outfit,
        stage: UndressStage,
        dressColor: Color,
        underwearColor: Color,
        dressDrop: Float,
        dressAlpha: Float,
        scope: DrawScope
    ) {
        if (stage != UndressStage.NUDE) drawUnderwear(underwearColor, scope)
        if (stage == UndressStage.DRESSED && dressAlpha > 0.02f) {
            drawDress(outfit, dressColor.copy(alpha = dressAlpha), dressDrop, scope)
        }
    }

    private fun drawUnderwear(color: Color, scope: DrawScope) {
        val bra = color
        val band = color.darken(0.16f)
        val breathOut = 0.006f + pose.breath * 0.010f
        // bra cups
        renderer.drawSphere(torso(V3(-0.062f, 1.325f, 0.078f + breathOut)), 0.061f, bra, scope)
        renderer.drawSphere(torso(V3(0.062f, 1.322f, 0.078f + breathOut)), 0.061f, bra, scope)
        // band and straps
        renderer.add(
            torso(V3(-0.115f, 1.322f, 0.058f)), torso(V3(0.115f, 1.322f, 0.058f)),
            0.010f, 0.010f, band
        )
        renderer.add(torso(V3(-0.105f, 1.335f, 0.055f)), torso(V3(-0.075f, 1.428f, 0.030f)), 0.007f, 0.006f, band)
        renderer.add(torso(V3(0.105f, 1.335f, 0.055f)), torso(V3(0.075f, 1.428f, 0.030f)), 0.007f, 0.006f, band)
        // panties
        renderer.add(
            torso(V3(-0.112f, 0.975f, 0.010f)), torso(V3(0.112f, 0.975f, 0.010f)),
            0.028f, 0.028f, bra
        )
        renderer.add(
            torso(V3(-0.100f, 0.975f, 0.045f)), torso(V3(-0.048f, 0.885f, 0.055f)),
            0.030f, 0.024f, bra
        )
        renderer.add(
            torso(V3(0.100f, 0.975f, 0.045f)), torso(V3(0.048f, 0.885f, 0.055f)),
            0.030f, 0.024f, bra
        )
        renderer.add(
            torso(V3(-0.048f, 0.885f, 0.055f)), torso(V3(0.048f, 0.885f, 0.055f)),
            0.024f, 0.024f, bra
        )
        renderer.add(
            torso(V3(-0.108f, 0.968f, -0.030f)), torso(V3(0.108f, 0.968f, -0.030f)),
            0.026f, 0.026f, band
        )
    }

    private fun drawDress(outfit: Outfit, color: Color, drop: Float, scope: DrawScope) {
        val shade = color.darken(0.18f)
        val hemY = when (outfit) {
            Outfit.NIGHTDRESS -> 0.60f
            Outfit.SWIMWEAR -> 0.78f
            Outfit.SPORTS -> 0.86f
            Outfit.CASUAL -> 0.70f
            Outfit.PARTY_DRESS -> 0.56f
            Outfit.SUNDRESS -> 0.62f
        }
        val hemR = when (outfit) {
            Outfit.NIGHTDRESS -> 0.20f
            Outfit.SWIMWEAR -> 0.14f
            Outfit.SPORTS -> 0.15f
            Outfit.CASUAL -> 0.19f
            Outfit.PARTY_DRESS -> 0.21f
            Outfit.SUNDRESS -> 0.20f
        }
        val loweredHem = hemY - drop * 0.55f
        val top = if (outfit == Outfit.SWIMWEAR) 1.36f else 1.435f
        val steps = 7
        var prev = torso(V3(0f, top - drop * 0.25f, -0.01f))
        var prevR = if (outfit == Outfit.SWIMWEAR) 0.135f else 0.150f
        for (i in 1..steps) {
            val u = i / steps.toFloat()
            val y = top + (loweredHem - top) * u
            val radius = when {
                y > 1.30f -> prevR
                y > 1.20f -> 0.115f
                y > 1.10f -> 0.108f
                y > 1.00f -> 0.120f
                y > 0.93f -> 0.150f
                else -> 0.150f + (hemR - 0.150f) * ((0.93f - y) / (0.93f - loweredHem).coerceAtLeast(0.05f))
            }
            val point = torso(V3(0f, y, 0.005f))
            renderer.add(prev, point, prevR, radius, if (i % 2 == 0) color else shade)
            prev = point
            prevR = radius
        }
        // straps or sleeves
        if (outfit == Outfit.SUNDRESS || outfit == Outfit.NIGHTDRESS || outfit == Outfit.PARTY_DRESS) {
            renderer.add(torso(V3(-0.085f, 1.425f, 0.030f)), torso(V3(-0.105f, 1.345f, 0.055f)), 0.011f, 0.009f, shade)
            renderer.add(torso(V3(0.085f, 1.425f, 0.030f)), torso(V3(0.105f, 1.345f, 0.055f)), 0.011f, 0.009f, shade)
        }
        if (outfit == Outfit.CASUAL || outfit == Outfit.SPORTS) {
            // short sleeves
            renderer.add(torso(V3(-0.150f, 1.420f, 0f)), torso(V3(-0.185f, 1.320f, 0.01f)), 0.062f, 0.048f, color)
            renderer.add(torso(V3(0.150f, 1.420f, 0f)), torso(V3(0.185f, 1.320f, 0.01f)), 0.062f, 0.048f, color)
        }
        // hem shadow
        renderer.add(
            torso(V3(-hemR * 0.9f, loweredHem, 0.005f)), torso(V3(hemR * 0.9f, loweredHem, 0.005f)),
            0.012f, 0.012f, shade
        )
    }
}
