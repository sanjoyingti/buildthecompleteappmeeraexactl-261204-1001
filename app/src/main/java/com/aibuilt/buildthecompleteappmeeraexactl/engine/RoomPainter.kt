package com.aibuilt.buildthecompleteappmeeraexactl.engine

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.aibuilt.buildthecompleteappmeeraexactl.model.Mood

/** Background room: warm wall glow, soft rug, gentle vignette. */
object RoomPainter {

    fun draw(scope: DrawScope, size: Size, base: Color, mood: Mood, seducing: Boolean) {
        val warm = when {
            seducing -> 0.35f
            mood == Mood.BOLD -> 0.28f
            mood == Mood.ROMANTIC -> 0.16f
            else -> 0.05f
        }
        val dim = when {
            seducing -> 0.30f
            mood == Mood.BOLD -> 0.22f
            mood == Mood.ROMANTIC -> 0.10f
            else -> 0f
        }
        val wall = base.mix(Color(0xFFFF9A5A), warm).darken(dim)
        val floor = wall.darken(0.16f)
        scope.drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(wall.lighten(0.10f), wall, floor),
                startY = 0f,
                endY = size.height
            ),
            size = size
        )
        // soft light pool behind her head
        scope.drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.34f), Color.Transparent),
                center = Offset(size.width * 0.5f, size.height * 0.26f),
                radius = size.minDimension * 0.62f
            ),
            radius = size.minDimension * 0.62f,
            center = Offset(size.width * 0.5f, size.height * 0.26f)
        )
        // floor
        val floorTop = size.height * 0.80f
        scope.drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(floor, floor.darken(0.12f)),
                startY = floorTop,
                endY = size.height
            ),
            topLeft = Offset(0f, floorTop),
            size = Size(size.width, size.height - floorTop)
        )
        // rug under her feet
        scope.drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.16f), Color.Transparent),
                center = Offset(size.width * 0.5f, size.height * 0.92f),
                radius = size.width * 0.46f
            ),
            topLeft = Offset(size.width * 0.06f, size.height * 0.86f),
            size = Size(size.width * 0.88f, size.height * 0.14f)
        )
        // vignette
        scope.drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.16f + dim * 0.4f)),
                center = Offset(size.width * 0.5f, size.height * 0.45f),
                radius = size.maxDimension * 0.78f
            ),
            size = size
        )
    }
}

private fun Color.mix(other: Color, t: Float): Color = Color(
    red = red + (other.red - red) * t,
    green = green + (other.green - green) * t,
    blue = blue + (other.blue - blue) * t,
    alpha = alpha
)
