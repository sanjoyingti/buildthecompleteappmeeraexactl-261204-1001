package com.aibuilt.buildthecompleteappmeeraexactl.engine

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.aibuilt.buildthecompleteappmeeraexactl.model.Outfit

/**
 * Paints a garment over her body. [slip] runs 0 (worn) to 1 (folded on the floor)
 * so the undress animation reads as fabric sliding away.
 */
object Clothing {

    private class Pen(val r: Renderer, val fig: Figure3D, val slip: Float, val alpha: Float) {
        fun p(x: Float, y: Float, z: Float): V3 {
            val b = fig.point(x, y, z)
            val drop = slip * (b.y - 0.06f) * 0.95f
            return V3(b.x, b.y - drop, b.z - drop * 0.15f)
        }
        fun seg(a: V3, b: V3, ra: Float, rb: Float, c: Color, trail: Float = 0f) {
            val aa = if (slip > 0.01f) {
                val spread = 1f + slip * 0.55f
                V3(a.x * spread + trail * slip, a.y, a.z)
            } else a
            val bb = if (slip > 0.01f) {
                val spread = 1f + slip * 0.55f
                V3(b.x * spread + trail * slip, b.y, b.z)
            } else b
            r.add(aa, bb, ra * (1f + slip * 0.3f), rb * (1f + slip * 0.3f), c)
        }
    }

    fun draw(scope: DrawScope, r: Renderer, fig: Figure3D, outfit: Outfit, color: Color, slip: Float) {
        val alpha = (1f - slip * 0.72f).coerceIn(0.12f, 1f)
        val c = color.copy(alpha = alpha)
        val cd = color.darken(0.16f).copy(alpha = alpha)
        val pen = Pen(r, fig, slip, alpha)
        when (outfit) {
            Outfit.SUNDRESS -> dress(pen, c, cd, 0.60f, 0.20f, bare = false)
            Outfit.PARTY_DRESS -> dress(pen, c, cd, 0.55f, 0.16f, bare = false, sparkle = true)
            Outfit.NIGHTDRESS -> dress(pen, c, cd, 0.20f, 0.22f, bare = true, loose = true)
            Outfit.CASUAL -> {
                skirt(pen, c, cd, 0.52f, 0.20f)
                top(pen, c, cd)
            }
            Outfit.SPORTS -> {
                skirt(pen, cd, cd, 0.28f, 0.115f)
                cropTop(pen, c, cd)
            }
            Outfit.SWIMWEAR -> swim(pen, c, cd)
        }
    }

    private fun dress(
        pen: Pen, c: Color, cd: Color, hemY: Float, hemR: Float,
        bare: Boolean, loose: Boolean = false, sparkle: Boolean = false
    ) {
        // bodice
        pen.seg(pen.p(0f, 1.16f, 0.03f), pen.p(0f, 1.40f, 0.02f), 0.135f, 0.125f, c)
        if (!bare) {
            pen.seg(pen.p(-0.062f, 1.31f, 0.075f), pen.p(-0.062f, 1.34f, 0.062f), 0.062f, 0.058f, c)
            pen.seg(pen.p(0.062f, 1.31f, 0.075f), pen.p(0.062f, 1.34f, 0.062f), 0.062f, 0.058f, c)
        }
        // straps
        pen.seg(pen.p(-0.075f, 1.40f, 0.03f), pen.p(-0.115f, 1.44f, 0.01f), 0.016f, 0.014f, cd)
        pen.seg(pen.p(0.075f, 1.40f, 0.03f), pen.p(0.115f, 1.44f, 0.01f), 0.016f, 0.014f, cd)
        // waist
        pen.seg(pen.p(0f, 1.16f, 0.02f), pen.p(0f, 1.02f, 0.01f), 0.128f, 0.165f, c)
        skirt(pen, c, cd, hemY, hemR, loose)
        if (sparkle) {
            for (i in 0..5) {
                val a = i / 6f * 6.28f
                val x = kotlin.math.cos(a) * 0.14f
                val z = kotlin.math.sin(a) * 0.09f
                pen.seg(pen.p(x, 1.10f, z), pen.p(x, 1.09f, z), 0.012f, 0.008f, Color.White.copy(alpha = 0.7f))
            }
        }
    }

    private fun skirt(pen: Pen, c: Color, cd: Color, hemY: Float, hemR: Float, loose: Boolean = false) {
        pen.seg(pen.p(0f, 1.02f, 0.01f), pen.p(0f, hemY, 0.0f), 0.16f, hemR, c)
        pen.seg(pen.p(0f, 1.02f, 0.0f), pen.p(0f, hemY, -0.01f), 0.155f, hemR * 0.94f, cd)
        val folds = if (loose) 9 else 7
        for (i in 0 until folds) {
            val a = (i / folds.toFloat()) * 6.28f
            val x = kotlin.math.cos(a)
            val z = kotlin.math.sin(a) * 0.7f
            pen.seg(
                pen.p(x * 0.10f, 1.01f, z * 0.10f),
                pen.p(x * hemR * 0.98f, hemY, z * hemR * 0.98f),
                0.030f, 0.020f, cd
            )
        }
    }

    private fun top(pen: Pen, c: Color, cd: Color) {
        pen.seg(pen.p(0f, 1.14f, 0.02f), pen.p(0f, 1.38f, 0.02f), 0.132f, 0.118f, c)
        pen.seg(pen.p(-0.06f, 1.30f, 0.072f), pen.p(-0.06f, 1.33f, 0.06f), 0.058f, 0.055f, c)
        pen.seg(pen.p(0.06f, 1.30f, 0.072f), pen.p(0.06f, 1.33f, 0.06f), 0.058f, 0.055f, c)
        pen.seg(pen.p(-0.075f, 1.375f, 0.03f), pen.p(-0.115f, 1.435f, 0.01f), 0.014f, 0.012f, cd)
        pen.seg(pen.p(0.075f, 1.375f, 0.03f), pen.p(0.115f, 1.435f, 0.01f), 0.014f, 0.012f, cd)
    }

    private fun cropTop(pen: Pen, c: Color, cd: Color) {
        pen.seg(pen.p(0f, 1.22f, 0.02f), pen.p(0f, 1.36f, 0.02f), 0.128f, 0.115f, c)
        pen.seg(pen.p(-0.06f, 1.30f, 0.07f), pen.p(-0.06f, 1.33f, 0.058f), 0.055f, 0.052f, cd)
        pen.seg(pen.p(0.06f, 1.30f, 0.07f), pen.p(0.06f, 1.33f, 0.058f), 0.055f, 0.052f, cd)
    }

    private fun swim(pen: Pen, c: Color, cd: Color) {
        pen.seg(pen.p(0f, 1.28f, 0.03f), pen.p(0f, 1.37f, 0.02f), 0.125f, 0.115f, c)
        pen.seg(pen.p(0f, 1.12f, 0.02f), pen.p(0f, 1.26f, 0.02f), 0.108f, 0.122f, c)
        pen.seg(pen.p(0f, 0.90f, 0.02f), pen.p(0f, 1.10f, 0.02f), 0.125f, 0.108f, cd)
        pen.seg(pen.p(-0.075f, 1.385f, 0.02f), pen.p(-0.115f, 1.43f, 0.005f), 0.014f, 0.012f, cd)
        pen.seg(pen.p(0.075f, 1.385f, 0.02f), pen.p(0.115f, 1.43f, 0.005f), 0.014f, 0.012f, cd)
    }

    /** Underwear layer: bra and briefs. */
    fun drawUnderwear(r: Renderer, fig: Figure3D, color: Color, slip: Float) {
        val alpha = (1f - slip * 0.75f).coerceIn(0.1f, 1f)
        val c = color.copy(alpha = alpha)
        val cd = color.darken(0.18f).copy(alpha = alpha)
        val pen = Pen(r, fig, slip, alpha)
        pen.seg(pen.p(-0.062f, 1.30f, 0.072f), pen.p(-0.062f, 1.335f, 0.06f), 0.060f, 0.056f, c)
        pen.seg(pen.p(0.062f, 1.30f, 0.072f), pen.p(0.062f, 1.335f, 0.06f), 0.060f, 0.056f, c)
        pen.seg(pen.p(-0.13f, 1.32f, 0.01f), pen.p(0.13f, 1.32f, 0.01f), 0.020f, 0.020f, cd)
        pen.seg(pen.p(-0.115f, 1.06f, 0.02f), pen.p(0.115f, 1.06f, 0.02f), 0.030f, 0.030f, c)
        pen.seg(pen.p(0f, 1.06f, 0.06f), pen.p(0f, 0.88f, 0.055f), 0.075f, 0.048f, c)
        pen.seg(pen.p(0f, 0.95f, -0.05f), pen.p(0f, 0.90f, -0.04f), 0.085f, 0.060f, cd)
    }
}
