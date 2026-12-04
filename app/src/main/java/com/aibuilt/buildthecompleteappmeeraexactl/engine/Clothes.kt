package com.aibuilt.buildthecompleteappmeeraexactl.engine

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.aibuilt.buildthecompleteappmeeraexactl.model.Outfit
import com.aibuilt.buildthecompleteappmeeraexactl.model.WearItem

/**
 * All garments are built from the same 3D body points, so a dress stays on her
 * shoulders while she turns. The dress slides down and gathers into a heap.
 */
class ClothesRenderer(private val renderer: Renderer, private val figure: Figure3D) {

    fun draw(
        scope: DrawScope,
        outfit: Outfit,
        color: Color,
        slide: Float,
        underwearColor: Color,
        underwearVisible: Float,
        custom: WearItem?
    ) {
        val s = slide.coerceIn(0f, 1f)
        if (s < 0.995f) {
            val alpha = (1f - s).coerceIn(0.02f, 1f)
            val dy = -s * 0.95f
            val ox = custom?.offsetX ?: 0f
            val oy = (custom?.offsetY ?: 0f) + dy
            val sc = custom?.scale ?: 1f
            val c = color.copy(alpha = alpha)
            fun p(x: Float, y: Float, z: Float) = figure.point(x * sc + ox, y * sc + oy, z * sc)

            when (outfit) {
                Outfit.SUNDRESS -> {
                    tube(p, 1.36f, 1.12f, 0.132f, 0.114f, c)
                    tube(p, 1.12f, 0.60f, 0.114f, 0.240f, c)
                    strap(p, -1f, c)
                    strap(p, 1f, c)
                }
                Outfit.PARTY_DRESS -> {
                    tube(p, 1.33f, 1.11f, 0.136f, 0.118f, c)
                    tube(p, 1.11f, 0.78f, 0.118f, 0.190f, c)
                    strap(p, -1f, c)
                    strap(p, 1f, c)
                }
                Outfit.CASUAL -> {
                    tube(p, 1.36f, 1.10f, 0.132f, 0.112f, c)
                    tube(p, 1.08f, 0.70f, 0.128f, 0.200f, c.darken(0.05f))
                }
                Outfit.NIGHTDRESS -> {
                    tube(p, 1.35f, 1.05f, 0.136f, 0.130f, c)
                    tube(p, 1.05f, 0.52f, 0.130f, 0.235f, c)
                    strap(p, -1f, c)
                    strap(p, 1f, c)
                }
                Outfit.SPORTS -> {
                    tube(p, 1.36f, 1.17f, 0.130f, 0.118f, c)
                    tube(p, 1.00f, 0.66f, 0.140f, 0.112f, c.darken(0.08f))
                }
                Outfit.SWIMWEAR -> {
                    tube(p, 1.35f, 1.02f, 0.134f, 0.118f, c)
                    strap(p, -1f, c)
                    strap(p, 1f, c)
                }
            }
        }

        if (s > 0.62f) {
            val f = ((s - 0.62f) / 0.38f).coerceIn(0f, 1f)
            val heap = color.copy(alpha = 0.95f * f)
            renderer.drawSphere(figure.point(0f, 0.035f, 0.06f), 0.115f + 0.05f * f, heap, scope)
            renderer.drawSphere(figure.point(-0.08f, 0.028f, 0.02f), 0.075f, heap.darken(0.08f), scope)
            renderer.drawSphere(figure.point(0.075f, 0.030f, 0.01f), 0.070f, heap.darken(0.12f), scope)
        }

        val u = underwearVisible.coerceIn(0f, 1f)
        if (u > 0.02f) drawUnderwear(scope, underwearColor, u)
    }

    private fun tube(
        p: (Float, Float, Float) -> V3,
        top: Float,
        bottom: Float,
        rTop: Float,
        rBot: Float,
        color: Color
    ) {
        renderer.add(p(0f, top, 0.02f), p(0f, bottom, 0.02f), rTop, rBot, color, "cloth")
    }

    private fun strap(p: (Float, Float, Float) -> V3, side: Float, color: Color) {
        renderer.add(
            p(side * 0.088f, 1.432f, -0.004f),
            p(side * 0.052f, 1.352f, 0.062f),
            0.017f, 0.013f, color, "strap"
        )
    }

    private fun drawUnderwear(scope: DrawScope, color: Color, alpha: Float) {
        val c = color.copy(alpha = alpha)
        val dark = color.darken(0.10f).copy(alpha = alpha)
        renderer.drawSphere(figure.point(-0.063f, 1.318f, 0.098f), 0.050f, c, scope)
        renderer.drawSphere(figure.point(0.063f, 1.318f, 0.098f), 0.050f, c, scope)
        renderer.add(
            figure.point(-0.115f, 1.338f, 0.010f), figure.point(0.115f, 1.338f, 0.010f),
            0.012f, 0.012f, dark, "band"
        )
        renderer.add(
            figure.point(-0.10f, 1.34f, 0.006f), figure.point(-0.055f, 1.392f, 0.045f),
            0.009f, 0.007f, dark, "braStrap"
        )
        renderer.add(
            figure.point(0.10f, 1.34f, 0.006f), figure.point(0.055f, 1.392f, 0.045f),
            0.009f, 0.007f, dark, "braStrap"
        )
        renderer.add(
            figure.point(0f, 1.030f, 0.010f), figure.point(0f, 0.900f, 0.030f),
            0.130f, 0.108f, c, "briefs"
        )
        renderer.add(
            figure.point(-0.125f, 1.020f, 0.010f), figure.point(-0.105f, 0.940f, 0.010f),
            0.016f, 0.013f, dark, "briefSide"
        )
        renderer.add(
            figure.point(0.125f, 1.020f, 0.010f), figure.point(0.105f, 0.940f, 0.010f),
            0.016f, 0.013f, dark, "briefSide"
        )
    }
}
