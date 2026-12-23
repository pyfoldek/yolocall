package com.chooloo.www.chooloolib.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density as UiDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.chooloo.www.chooloolib.domain.enum.AvatarShape
import com.chooloo.www.chooloolib.domain.enum.Corners
import com.chooloo.www.chooloolib.domain.enum.Density
import com.chooloo.www.chooloolib.domain.model.Settings
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** The chosen sizes and shapes that Material's own theme has no place for. */
@Immutable
data class Look(
    val corner: Dp = 24.dp,
    val rowHeight: Dp = 74.dp,
    val avatar: Dp = 54.dp,
    val gap: Dp = 4.dp,
    val avatarShape: Shape = CircleShape,
)

val LocalLook = staticCompositionLocalOf { Look() }

fun lookOf(settings: Settings): Look {
    val (rowHeight, avatar) = when (settings.density) {
        Density.COMPACT -> 60.dp to 42.dp
        Density.NORMAL -> 74.dp to 54.dp
        Density.LARGE -> 88.dp to 64.dp
    }
    return Look(
        corner = when (settings.corners) {
            Corners.SOFT -> 14.dp
            Corners.ROUND -> 24.dp
            Corners.MAX -> 36.dp
        },
        rowHeight = rowHeight,
        avatar = avatar,
        gap = if (settings.density == Density.COMPACT) 3.dp else 4.dp,
        avatarShape = shapeOf(settings.avatarShape),
    )
}

fun shapeOf(avatarShape: AvatarShape): Shape = when (avatarShape) {
    AvatarShape.CIRCLE -> CircleShape
    AvatarShape.SQUIRCLE -> RoundedCornerShape(percent = 34)
    AvatarShape.COOKIE -> CookieShape
    AvatarShape.FLOWER -> FlowerShape
}

fun shapesOf(corner: Dp) = Shapes(
    extraSmall = RoundedCornerShape(corner * 0.35f),
    small = RoundedCornerShape(corner * 0.5f),
    medium = RoundedCornerShape(corner * 0.75f),
    large = RoundedCornerShape(corner),
    extraLarge = RoundedCornerShape(corner * 1.3f),
)

private val CookieShape = WavyShape(lobes = 12, depth = 0.05f)
private val FlowerShape = WavyShape(lobes = 6, depth = 0.09f)

/** A circle whose edge waves [lobes] times. */
private class WavyShape(private val lobes: Int, private val depth: Float) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: UiDensity,
    ): Outline {
        val radius = min(size.width, size.height) / 2f
        val path = Path()
        for (step in 0 until STEPS) {
            val angle = 2 * PI * step / STEPS
            val distance = radius * (1 - depth + depth * cos(lobes * angle).toFloat())
            val x = size.width / 2f + distance * sin(angle).toFloat()
            val y = size.height / 2f - distance * cos(angle).toFloat()
            if (step == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }

    private companion object {
        const val STEPS = 180
    }
}
