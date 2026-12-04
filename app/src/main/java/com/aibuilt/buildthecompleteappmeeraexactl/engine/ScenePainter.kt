package com.aibuilt.buildthecompleteappmeeraexactl.engine

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.aibuilt.buildthecompleteappmeeraexactl.model.AppSettings
import com.aibuilt.buildthecompleteappmeeraexactl.model.Mood
import com.aibuilt.buildthecompleteappmeeraexactl.model.UndressStage
import com.aibuilt.buildthecompleteappmeeraexactl.model.WearItem
import com.aibuilt.buildthecompleteappmeeraexactl.model.WearSlot
import com.aibuilt.buildthecompleteappmeeraexactl.ui.theme.Look
import com.aibuilt.buildthecompleteappmeeraexactl.ui.theme.Palettes
import kotlin.math.cos
import kotlin.math.sin

/** Everything the painter needs for one frame. */
data class PaintState(
    val time: Float = 0f,
    val input: AnimInput = AnimInput(),
    val stage: UndressStage = UndressStage.DRESSED,
    val dressSlip: Float = 0f,
    val underwearSlip: Float = 0f,
    val worn: List<WearItem> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val look: Look = Look(),
    val mood: Mood = Mood.PLAYFUL,
    val listening: Boolean = false
)

/** Where the viewer is looking from. */
class Orbit {
    var yaw: Float = 0f
    var pitch: Float = 0.02f
    var zoom: Float = 1f

    fun reset() { yaw = 0f; pitch = 0.02f; zoom = 1f }
}

/** Assembles and paints the whole scene. */
class ScenePainter(val camera: Camera3D) {

    val renderer = Renderer(camera)
    val figure = Figure3D(renderer, camera)

    fun paint(scope: DrawScope, orbit: Orbit, s: PaintState) {
        val spin = Animator.spin(s.input, s.time)
        camera.yaw = orbit.yaw + spin
        camera.pitch = orbit.pitch
        camera.zoom = orbit.zoom
        camera.resize(Size(scope.size.width, scope.size.height))
        camera.updateProjection()

        drawRoom(scope, s)

        val skin = Palettes.safe(Palettes.skin, s.settings.skinTone)
        val hair = Palettes.safe(Palettes.hair, s.settings.hairColor)
        val pose = Animator.pose(s.input, s.time)
        val face = Animator.face(s.input, s.time)

        figure.set(pose, face, skin, hair)
        val palette = Palette(
            skin = skin,
            skinShadow = skin.darken(0.13f),
            hair = hair,
            hairShadow = hair.darken(0.24f),
            lip = Color(0xFFD4657F),
            outfit = s.look.outfit,
            outfitShadow = s.look.outfit.darken(0.18f),
            underwear = s.look.underwear,
            shoe = Color(0xFFE7DCDC),
            eye = Color(0xFF6B4A32),
            blush = Color(0xFFFF7C9E)
        )
        figure.build(palette, scope)

        renderer.clear()
        drawLayers(s, skin, hair)
        renderer.flush(scope)
        drawShadow(scope)
    }

    private fun drawLayers(s: PaintState, skin: Color, hair: Color) {
        val stage = s.stage
        val bodyItem = s.worn.firstOrNull { it.slot == WearSlot.ON_BODY }
        if (stage == UndressStage.DRESSED || stage == UndressStage.ONE_STEP) {
            val outfit = s.outfit()
            val colour = bodyItem?.let { Color(it.colorHint) } ?: s.look.outfit
            Clothing.draw(scopeHolder, renderer, figure, outfit, colour, s.dressSlip)
        }
        if (stage != UndressStage.NUDE) {
            Clothing.drawUnderwear(renderer, figure, s.look.underwear, s.underwearSlip)
        }
        s.worn.forEach { item ->
            when (item.slot) {
                WearSlot.HAT -> drawHat(skin, hair)
                WearSlot.GLASSES -> drawGlasses()
                WearSlot.HAND -> drawHandItem(item)
                WearSlot.INTERNAL -> drawInternal(item)
                WearSlot.BACK -> drawBackpack(item)
                WearSlot.ON_BODY -> Unit
            }
        }
    }

    private fun PaintState.outfit() = settings.outfit

    private lateinit var scopeHolder: DrawScope

    fun drawRoom(scope: DrawScope, s: PaintState) {
        scopeHolder = scope
        val room = Palettes.safe(Palettes.room, s.settings.roomColor)
        val warm = when (s.mood) {
            Mood.BOLD -> Color(0x33FF8A5C)
            Mood.ROMANTIC -> Color(0x33FF7FA8)
            Mood.PLAYFUL -> Color(0x2290C8FF)
        }
        scope.drawRect(
            Brush.verticalGradient(
                listOf(room.lighten(0.10f), room, room.darken(0.24f))
            )
        )
        scope.drawRect(Brush.verticalGradient(listOf(warm, Color.Transparent)))
        // soft wall glow behind her
        scope.drawCircle(
            Brush.radialGradient(
                listOf(room.lighten(0.35f).copy(alpha = 0.85f), Color.Transparent),
                center = Offset(scope.size.width / 2f, scope.size.height * 0.42f),
                radius = scope.size.height * 0.6f
            ),
            radius = scope.size.height * 0.6f,
            center = Offset(scope.size.width / 2f, scope.size.height * 0.42f)
        )
        // floor
        val floorTop = scope.size.height * 0.86f
        scope.drawRect(
            Brush.verticalGradient(listOf(room.darken(0.30f), room.darken(0.46f))),
            topLeft = Offset(0f, floorTop),
            size = Size(scope.size.width, scope.size.height - floorTop)
        )
        scope.drawRect(
            color = room.darken(0.55f),
            topLeft = Offset(0f, floorTop),
            size = Size(scope.size.width, 2f)
        )
    }

    private fun drawShadow(scope: DrawScope) {
        val feet = camera.project(V3(0f, 0.02f, 0.05f))
        val r = camera.projectSize(0.34f, camera.depth(V3(0f, 0.02f, 0.05f)))
        scope.drawOval(
            Brush.radialGradient(
                listOf(Color.Black.copy(alpha = 0.28f), Color.Transparent),
                center = feet, radius = r.coerceAtLeast(8f)
            ),
            topLeft = Offset(feet.x - r, feet.y - r * 0.28f),
            size = Size(r * 2f, r * 0.56f)
        )
    }

    private fun drawHat(skin: Color, hair: Color) {
        val brim = Color(0xFFF0D9A8)
        val band = Color(0xFFB6754B)
        val centre = figure.headPoint(0f, Skeleton.HEAD_Y + 0.085f, 0f)
        val r = 0.165f
        val ring = (0..28).map { i ->
            val a = i / 28f * 6.283f
            figure.headPoint(cos(a) * r, Skeleton.HEAD_Y + 0.082f, sin(a) * r)
        }
        renderer.strokeOf(ring, scopeHolder, brim, 2f)
        for (i in 0 until 28) {
            val a = i / 28f * 6.283f
            renderer.add(
                figure.headPoint(cos(a) * 0.02f, Skeleton.HEAD_Y + 0.085f, sin(a) * 0.02f),
                figure.headPoint(cos(a) * r, Skeleton.HEAD_Y + 0.082f, sin(a) * r),
                0.010f, 0.006f, brim
            )
        }
        renderer.add(
            figure.headPoint(0f, Skeleton.HEAD_Y + 0.096f, 0f),
            figure.headPoint(0f, Skeleton.HEAD_Y + 0.140f, 0f),
            0.090f, 0.070f, brim.lighten(0.08f)
        )
        renderer.add(
            figure.headPoint(0f, Skeleton.HEAD_Y + 0.098f, 0f),
            figure.headPoint(0f, Skeleton.HEAD_Y + 0.106f, 0f),
            0.093f, 0.092f, band
        )
        renderer.drawSphere(figure.headPoint(0.06f, Skeleton.HEAD_Y + 0.104f, 0.06f), 0.018f, Color(0xFFE75A8C), scopeHolder)
        if (hair.alpha >= 0f) Unit
        if (skin.alpha >= 0f) Unit
    }

    private fun drawGlasses() {
        val frame = Color(0xFF2E2A2E)
        listOf(-0.036f, 0.036f).forEach { x ->
            val ring = (0..18).map { i ->
                val a = i / 18f * 6.283f
                figure.headPoint(x + cos(a) * 0.026f, Skeleton.eyeLY + sin(a) * 0.020f, Skeleton.faceZ + 0.016f)
            }
            renderer.strokeOf(ring, scopeHolder, frame, 2f)
        }
        renderer.add(
            figure.headPoint(-0.010f, Skeleton.eyeLY + 0.004f, Skeleton.faceZ + 0.016f),
            figure.headPoint(0.010f, Skeleton.eyeLY + 0.004f, Skeleton.faceZ + 0.016f),
            0.0025f, 0.0025f, frame
        )
        renderer.add(
            figure.headPoint(-0.062f, Skeleton.eyeLY + 0.006f, Skeleton.faceZ + 0.010f),
            figure.headPoint(-0.092f, Skeleton.eyeLY + 0.010f, -0.005f), 0.0025f, 0.0025f, frame
        )
        renderer.add(
            figure.headPoint(0.062f, Skeleton.eyeLY + 0.006f, Skeleton.faceZ + 0.010f),
            figure.headPoint(0.092f, Skeleton.eyeLY + 0.010f, -0.005f), 0.0025f, 0.0025f, frame
        )
    }

    private fun drawHandItem(item: WearItem) {
        val hand = figure.jointHandR()
        val out = V3(0.075f, 0f, 0.02f)
        when {
            item.name.contains("rose") -> {
                renderer.add(hand, hand + out, 0.008f, 0.006f, Color(0xFF3E7A46))
                renderer.drawSphere(hand + out, 0.028f, Color(0xFFD9455A), scopeHolder)
                renderer.drawSphere(hand + out, 0.016f, Color(0xFFB02F44), scopeHolder)
                renderer.add(
                    hand + out + V3(-0.02f, 0.03f, 0f), hand + out + V3(0.02f, 0.032f, 0f),
                    0.006f, 0.006f, Color(0xFF3E7A46)
                )
            }
            item.name.contains("phone") -> {
                renderer.add(hand + V3(0f, -0.05f, 0.02f), hand + V3(0.01f, 0.06f, 0.02f), 0.030f, 0.026f, Color(0xFF23232A))
                renderer.add(
                    hand + V3(-0.008f, -0.038f, 0.028f), hand + V3(0.002f, 0.048f, 0.028f),
                    0.024f, 0.020f, Color(0xFF7EC8F2)
                )
            }
            item.name.contains("cup") -> {
                renderer.add(hand + V3(0f, 0.01f, 0.01f), hand + V3(0f, 0.075f, 0.01f), 0.028f, 0.032f, Color(0xFFF4EFEA))
                renderer.drawSphere(hand + V3(0f, 0.070f, 0.01f), 0.028f, Color(0xFFC98B5E), scopeHolder)
            }
            else -> {
                renderer.add(hand + V3(0f, 0f, 0f), hand + V3(0f, -0.12f, 0.03f), 0.034f, 0.052f, Color(0xFF8A5A78))
                renderer.add(
                    hand + V3(0f, -0.03f, 0.02f), hand + V3(0f, -0.10f, 0.02f),
                    0.030f, 0.044f, Color(0xFF7A4C69)
                )
            }
        }
    }

    private fun drawInternal(item: WearItem) {
        val base = V3(0f, 0.905f + s0(), 0.070f)
        renderer.drawSphere(base, 0.026f, Color(0xFFE75A8C), scopeHolder)
        renderer.add(
            base, V3(0.006f, 0.865f + s0(), 0.072f), 0.019f, 0.014f, Color(0xFFF08FB0)
        )
        renderer.add(
            V3(0.006f, 0.865f + s0(), 0.072f), V3(0.030f, 0.845f + s0(), 0.078f), 0.006f, 0.005f, Color(0xFFC74169)
        )
        val glow = camera.project(base)
        scopeHolder.drawCircle(
            Brush.radialGradient(
                listOf(Color(0x55FF6F9C), Color.Transparent),
                center = glow, radius = camera.projectSize(0.075f, camera.depth(base)).coerceAtLeast(4f)
            ),
            radius = camera.projectSize(0.075f, camera.depth(base)).coerceAtLeast(4f),
            center = glow
        )
        if (item.name.contains("vibrator")) Unit
    }

    private fun s0() = 0f

    private fun drawBackpack(item: WearItem) {
        val top = V3(0f, 1.40f, -0.10f)
        val bottom = V3(0f, 1.12f, -0.13f)
        renderer.add(top, bottom, 0.10f, 0.11f, Color(0xFF6E5566))
        renderer.add(
            V3(-0.10f, 1.38f, -0.02f), V3(-0.11f, 1.18f, -0.04f), 0.020f, 0.020f, Color(0xFF5A4353)
        )
        renderer.add(
            V3(0.10f, 1.38f, -0.02f), V3(0.11f, 1.18f, -0.04f), 0.020f, 0.020f, Color(0xFF5A4353)
        )
        if (item.name.contains("backpack")) Unit
    }

    fun drawOutline(scope: DrawScope) {
        scope.drawRect(Color.Transparent, style = Stroke(0f))
    }
}
