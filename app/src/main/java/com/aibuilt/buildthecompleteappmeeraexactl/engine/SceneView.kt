package com.aibuilt.buildthecompleteappmeeraexactl.engine

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import com.aibuilt.buildthecompleteappmeeraexactl.model.Expression
import com.aibuilt.buildthecompleteappmeeraexactl.model.Mood
import com.aibuilt.buildthecompleteappmeeraexactl.model.Motion
import com.aibuilt.buildthecompleteappmeeraexactl.model.Outfit
import com.aibuilt.buildthecompleteappmeeraexactl.model.UndressStage
import com.aibuilt.buildthecompleteappmeeraexactl.model.WearItem
import com.aibuilt.buildthecompleteappmeeraexactl.ui.theme.Palettes
import kotlin.math.max

@Composable
fun MeeraScene(
    modifier: Modifier = Modifier,
    expression: Expression,
    motion: Motion,
    seducing: Boolean,
    seductionLevel: Int,
    mood: Mood,
    intensity: Float,
    speed: Float,
    mouth: Float,
    beat: Float,
    stage: UndressStage,
    legsApart: Boolean,
    skinTone: Int,
    hairColor: Int,
    outfit: Outfit,
    outfitColor: Color,
    underwearColor: Color,
    roomColor: Int,
    worn: List<WearItem>,
    onReset: () -> Unit = {}
) {
    val camera = remember { Camera3D() }
    val renderer = remember { Renderer(camera) }
    val figure = remember { Figure3D(renderer, camera) }
    val clothes = remember { ClothesRenderer(renderer, figure) }
    val wearables = remember { Wearables(renderer, figure) }

    var userYaw by remember { mutableFloatStateOf(0f) }
    var pitch by remember { mutableFloatStateOf(0.02f) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var frame by remember { mutableLongStateOf(0L) }
    var motionStart by remember { mutableStateOf(0f) }

    val dressSlide by animateFloatAsState(
        targetValue = if (stage == UndressStage.DRESSED) 0f else 1f,
        animationSpec = tween(1100), label = "dress"
    )
    val underwearOn by animateFloatAsState(
        targetValue = if (stage == UndressStage.NUDE) 0f else 1f,
        animationSpec = tween(700), label = "underwear"
    )

    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos { frame = it }
        }
    }
    LaunchedEffect(motion) {
        motionStart = frame / 1_000_000_000f
    }

    Canvas(
        modifier = modifier
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, gestureZoom, _ ->
                    userYaw += pan.x * 0.010f
                    zoom = (zoom * gestureZoom).coerceIn(0.55f, 2.8f)
                    pitch = (pitch - pan.y * 0.005f).coerceIn(-0.55f, 0.65f)
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = {
                    userYaw = 0f
                    pitch = 0.02f
                    zoom = 1f
                    onReset()
                })
            }
    ) {
        val t = (frame / 1_000_000_000f) * max(0.35f, speed)
        val input = AnimInput(
            motion = motion,
            expression = expression,
            seducing = seducing,
            seductionLevel = seductionLevel,
            mood = mood,
            intensity = intensity,
            mouth = mouth,
            beat = beat,
            motionStart = motionStart,
            stage = stage,
            legsApart = legsApart
        )
        val scene = Animator.scene(input, t)
        camera.yaw = userYaw + scene.spin
        camera.pitch = pitch
        camera.zoom = zoom
        camera.resize(size)
        camera.updateProjection()

        val room = Palettes.safe(Palettes.room, roomColor)
        drawRect(Brush.verticalGradient(listOf(room.lighten(0.22f), room.darken(0.28f))))
        drawRect(
            Brush.verticalGradient(listOf(room.darken(0.14f), room.darken(0.42f))),
            topLeft = Offset(0f, size.height * 0.70f),
            size = Size(size.width, size.height * 0.31f)
        )
        drawOval(
            color = Color.Black.copy(alpha = 0.18f),
            topLeft = Offset(size.width * 0.28f, size.height * 0.905f),
            size = Size(size.width * 0.44f, size.height * 0.035f)
        )
        if (mood == Mood.BOLD) {
            drawRect(Color(0xFF3A1E28).copy(alpha = 0.16f))
        } else if (mood == Mood.ROMANTIC) {
            drawRect(Color(0xFFFFC79A).copy(alpha = 0.10f))
        }

        val palette = Palette(
            skin = Palettes.safe(Palettes.skin, skinTone),
            skinShadow = Palettes.safe(Palettes.skin, skinTone).darken(0.15f),
            hair = Palettes.safe(Palettes.hair, hairColor),
            hairShadow = Palettes.safe(Palettes.hair, hairColor).darken(0.25f),
            lip = Color(0xFFD4657F),
            outfit = outfitColor,
            outfitShadow = outfitColor.darken(0.25f),
            underwear = underwearColor,
            shoe = Color(0xFFE8DCD0),
            eye = Color(0xFF6B4A32),
            blush = Color(0xFFFF6F94)
        )

        wearables.remember(this)
        val customDress = worn.firstOrNull { it.slot == WearSlotRef.ON_BODY }
        figure.set(scene.pose, scene.face, palette.skin, palette.hair)
        figure.extras = { s ->
            wearables.draw(s, worn)
            clothes.draw(
                scope = s,
                outfit = outfit,
                color = if (customDress != null) Color(customDress.colorHint) else outfitColor,
                slide = dressSlide,
                underwearColor = underwearColor,
                underwearVisible = underwearOn,
                custom = customDress
            )
        }
        figure.build(palette, this)
    }
}

private val WearSlotRef = com.aibuilt.buildthecompleteappmeeraexactl.model.WearSlot.ON_BODY
