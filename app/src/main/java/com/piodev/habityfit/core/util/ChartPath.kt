package com.piodev.habityfit.core.util

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path


data class CubicSegment(
    val start: Offset,
    val control1: Offset,
    val control2: Offset,
    val end: Offset
)

fun monotoneCubicSegments(points: List<Offset>): List<CubicSegment> {
    val pts = sanitizePoints(points)
    if (pts.size < 2) return emptyList()

    val tangents = monotoneTangents(pts)
    val segments = ArrayList<CubicSegment>(pts.size - 1)

    for (i in 0 until pts.size - 1) {
        val p0 = pts[i]
        val p1 = pts[i + 1]
        val h = p1.x - p0.x
        val c1 = Offset(
            x = p0.x + h / 3f,
            y = p0.y + tangents[i] * h / 3f
        )
        val c2 = Offset(
            x = p1.x - h / 3f,
            y = p1.y - tangents[i + 1] * h / 3f
        )
        segments += CubicSegment(p0, c1, c2, p1)
    }
    return segments
}

fun buildSmoothLinePath(points: List<Offset>, closeAtBaseline: Float? = null): Path {
    val path = Path()
    val segments = monotoneCubicSegments(points)
    if (segments.isEmpty()) return path

    val first = segments.first().start
    val last = segments.last().end
    path.moveTo(first.x, first.y)

    segments.forEach { segment ->
        path.cubicTo(
            segment.control1.x, segment.control1.y,
            segment.control2.x, segment.control2.y,
            segment.end.x, segment.end.y
        )
    }

    if (closeAtBaseline != null) {
        path.lineTo(last.x, closeAtBaseline)
        path.lineTo(first.x, closeAtBaseline)
        path.close()
    }
    return path
}

private fun sanitizePoints(points: List<Offset>): List<Offset> {
    if (points.size < 2) return points
    val result = ArrayList<Offset>(points.size)
    points.forEach { point ->
        if (result.isNotEmpty() && point.x <= result.last().x) {
            // Keep x strictly increasing: for duplicate timestamps the latest value wins.
            if (point.x == result.last().x) {
                result[result.lastIndex] = point
            }
        } else {
            result += point
        }
    }
    return result
}


private fun monotoneTangents(points: List<Offset>): FloatArray {
    val n = points.size
    val h = DoubleArray(n - 1) { (points[it + 1].x - points[it].x).toDouble() }
    val secant = DoubleArray(n - 1) { (points[it + 1].y - points[it].y).toDouble() / h[it] }
    val m = DoubleArray(n)

    m[0] = secant[0]
    m[n - 1] = secant[n - 2]

    for (i in 1 until n - 1) {
        val previous = secant[i - 1]
        val next = secant[i]
        m[i] = if (previous * next <= 0.0) {
            0.0
        } else {
            val w1 = 2.0 * h[i] + h[i - 1]
            val w2 = h[i] + 2.0 * h[i - 1]
            (w1 + w2) / (w1 / previous + w2 / next)
        }
    }

    return FloatArray(n) { m[it].toFloat() }
}
