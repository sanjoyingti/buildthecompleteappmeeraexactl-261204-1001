package com.aibuilt.buildthecompleteappmeeraexactl.engine

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.aibuilt.buildthecompleteappmeeraexactl.model.Outfit
import com.aibuilt.buildthecompleteappmeeraexactl.model.UnderwearStyle

/** Draws the chosen outfit (and underwear) so it follows every pose. */
class OutfitPainter(private val renderer: Renderer, private val figure: Figure3D) {

    private fun p(x: Float, y: Float, z: Float, slide: Float) =
        figure.point(x, y - slide, z)

    fun draw(
        scope: DrawScope,
        outfit: Outfit,
        dressFade: Float,
        underwearFade: Float,
        clothing: Color,
        underwearColor: Color,
        underwearStyle: UnderwearStyle
    ) {
        if (underwearFade > 0.02f) drawUnderwear(scope, underwearFade, underwearColor, underwearStyle)
        if (dressFade > 0.02f) {
            val slide = (1f - dressFade) * 0.55f
            val c = clothing.copy(alpha = dressFade.coerceIn(0f, 1f))
            when (outfit) {
                Outfit.SUNDRESS -> dress(scope, c, slide, 0.62f, true)
                Outfit.PARTY_DRESS -> dress(scope, c, slide, 0.44f, false)
                Outfit.NIGHTDRESS -> dress(scope, c.copy(alpha = c.alpha * 0.72f), slide, 0.78f, false)
                Outfit.CASUAL -> { top(scope, c, slide); skirt(scope, c, slide, 0.40f) }
                Outfit.SPORTS -> { top(scope, c, slide); skirt(scope, c, slide, 0.20f) }
                Outfit.SWIMWEAR -> swim(scope, c, slide)
            }
        }
        if (dressFade < 0.45f) heap(scope, clothing, (1f - dressFade))
    }

    private fun dress(scope: DrawScope, c: Color, slide: Float, hemDrop: Float, straps: Boolean) {
        val hem = (0.985f - hemDrop).coerceAtLeast(0.30f)
        renderer.pathOf(
            listOf(
                p(-0.135f, 1.415f, 0.045f, slide),
                p(-0.105f, 1.20f, 0.085f, slide),
                p(-0.10f, 1.10f, 0.09f, slide),
                p(0.10f, 1.10f, 0.09f, slide),
                p(0.105f, 1.20f, 0.085f, slide),
                p(0.135f, 1.415f, 0.045f, slide)
            ), scope, c
        )
        renderer.pathOf(
            listOf(
                p(-0.15f, 1.00f, 0.055f, slide),
                p(0.15f, 1.00f, 0.055f, slide),
                p(0.24f, hem, 0.10f, slide),
                p(0.0f, hem - 0.03f, 0.16f, slide),
                p(-0.24f, hem, 0.10f, slide)
            ), scope, c
        )
        renderer.pathOf(
            listOf(
                p(-0.15f, 1.00f, -0.05f, slide),
                p(0.15f, 1.00f, -0.05f, slide),
                p(0.24f, hem, -0.10f, slide),
                p(-0.24f, hem, -0.10f, slide)
            ), scope, c.darken(0.12f)
        )
        if (straps) {
            renderer.add(p(-0.115f, 1.435f, 0.03f, slide), p(-0.085f, 1.36f, 0.07f, slide), 0.011f, 0.009f, c)
            renderer.add(p(0.115f, 1.435f, 0.03f, slide), p(0.085f, 1.36f, 0.07f, slide), 0.011f, 0.009f, c)
        } else {
            renderer.add(p(-0.135f, 1.425f, 0.03f, slide), p(0.135f, 1.425f, 0.03f, slide), 0.012f, 0.012f, c)
        }
        renderer.add(p(-0.10f, 1.10f, 0.095f, slide), p(0.10f, 1.10f, 0.095f, slide), 0.008f, 0.008f, c.lighten(0.15f))
    }

    private fun top(scope: DrawScope, c: Color, slide: Float) {
        renderer.pathOf(
            listOf(
                p(-0.13f, 1.40f, 0.05f, slide),
                p(0.13f, 1.40f, 0.05f, slide),
                p(0.11f, 1.19f, 0.085f, slide),
                p(-0.11f, 1.19f, 0.085f, slide)
            ), scope, c
        )
        renderer.pathOf(
            listOf(
                p(-0.13f, 1.40f, -0.05f, slide),
                p(0.13f, 1.40f, -0.05f, slide),
                p(0.11f, 1.19f, -0.075f, slide),
                p(-0.11f, 1.19f, -0.075f, slide)
            ), scope, c.darken(0.12f)
        )
    }

    private fun skirt(scope: DrawScope, c: Color, slide: Float, drop: Float) {
        val hem = 0.97f - drop
        renderer.pathOf(
            listOf(
                p(-0.145f, 1.02f, 0.05f, slide),
                p(0.145f, 1.02f, 0.05f, slide),
                p(0.20f, hem, 0.09f, slide),
                p(-0.20f, hem, 0.09f, slide)
            ), scope, c
        )
        renderer.pathOf(
            listOf(
                p(-0.145f, 1.02f, -0.05f, slide),
                p(0.145f, 1.02f, -0.05f, slide),
                p(0.20f, hem, -0.09f, slide),
                p(-0.20f, hem, -0.09f, slide)
            ), scope, c.darken(0.12f)
        )
    }

    private fun swim(scope: DrawScope, c: Color, slide: Float) {
        renderer.pathOf(
            listOf(
                p(-0.125f, 1.40f, 0.05f, slide),
                p(0.125f, 1.40f, 0.05f, slide),
                p(0.09f, 1.16f, 0.09f, slide),
                p(0.0f, 1.08f, 0.10f, slide),
                p(-0.09f, 1.16f, 0.09f, slide)
            ), scope, c
        )
        renderer.pathOf(
            listOf(
                p(-0.14f, 1.00f, 0.05f, slide),
                p(0.14f, 1.00f, 0.05f, slide),
                p(0.07f, 0.90f, 0.09f, slide),
                p(-0.07f, 0.90f, 0.09f, slide)
            ), scope, c
        )
    }

    private fun drawUnderwear(scope: DrawScope, fade: Float, c: Color, style: UnderwearStyle) {
        val colour = c.copy(alpha = fade.coerceIn(0f, 1f))
        val cupLift = if (style == UnderwearStyle.SPORTS) 0.02f else 0f
        renderer.pathOf(
            listOf(
                figure.point(-0.125f, 1.365f + cupLift, 0.055f),
                figure.point(-0.012f, 1.375f + cupLift, 0.095f),
                figure.point(-0.012f, 1.285f, 0.105f),
                figure.point(-0.125f, 1.30f, 0.06f)
            ), scope, colour
        )
        renderer.pathOf(
            listOf(
                figure.point(0.125f, 1.365f + cupLift, 0.055f),
                figure.point(0.012f, 1.375f + cupLift, 0.095f),
                figure.point(0.012f, 1.285f, 0.105f),
                figure.point(0.125f, 1.30f, 0.06f)
            ), scope, colour
        )
        renderer.add(
            figure.point(-0.13f, 1.362f + cupLift, 0.05f),
            figure.point(0.13f, 1.362f + cupLift, 0.05f), 0.009f, 0.009f, colour
        )
        renderer.pathOf(
            listOf(
                figure.point(-0.135f, 1.005f, 0.05f),
                figure.point(0.135f, 1.005f, 0.05f),
                figure.point(0.08f, 0.905f, 0.075f),
                figure.point(0.0f, 0.878f, 0.082f),
                figure.point(-0.08f, 0.905f, 0.075f)
            ), scope, colour
        )
        renderer.pathOf(
            listOf(
                figure.point(-0.135f, 1.005f, -0.05f),
                figure.point(0.135f, 1.005f, -0.05f),
                figure.point(0.08f, 0.925f, -0.075f),
                figure.point(-0.08f, 0.925f, -0.075f)
            ), scope, colour.darken(0.10f)
        )
        if (style == UnderwearStyle.LACE) {
            renderer.add(
                figure.point(-0.09f, 0.895f, 0.08f), figure.point(0.09f, 0.895f, 0.08f),
                0.006f, 0.006f, colour.lighten(0.35f)
            )
        }
    }

    private fun heap(scope: DrawScope, c: Color, strength: Float) {
        val alpha = strength.coerceIn(0f, 1f)
        val pile = c.copy(alpha = alpha * 0.85f)
        val baseY = 0.02f + 0.0f
        renderer.pathOf(
            listOf(
                V3(-0.20f, baseY, 0.14f), V3(0.20f, baseY, 0.14f),
                V3(0.26f, baseY, 0.30f), V3(-0.26f, baseY, 0.30f)
            ), scope, pile
        )
        renderer.pathOf(
            listOf(
                V3(-0.14f, baseY, 0.10f), V3(0.14f, baseY, 0.10f),
                V3(0.18f, baseY + 0.05f, 0.20f), V3(-0.18f, baseY + 0.05f, 0.20f)
            ), scope, pile.lighten(0.1f)
        )
    }
}
