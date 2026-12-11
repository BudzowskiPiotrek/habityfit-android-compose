package com.piodev.habityfit.core.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Forma de galleta con 9 lóbulos (hf-shape-cookie).
 */
private const val COOKIE_LOBES = 9
private const val COOKIE_STEPS = COOKIE_LOBES * 24
private const val COOKIE_LOBE_DEPTH = 0.12f

val HfShapeCookie: Shape = object : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path()
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = minOf(size.width, size.height) / 2f

        for (i in 0..COOKIE_STEPS) {
            val angle = (2.0 * PI * i / COOKIE_STEPS).toFloat()
            val lobeFactor = (1f - COOKIE_LOBE_DEPTH) + COOKIE_LOBE_DEPTH * cos(COOKIE_LOBES * angle)
            val x = center.x + radius * lobeFactor * cos(angle)
            val y = center.y + radius * lobeFactor * sin(angle)

            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        path.close()
        return Outline.Generic(path)
    }
}
