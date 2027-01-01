package com.piodev.habityfit.core.util

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChartPathTest {

    @Test
    fun `fewer than two points produce no segments`() {
        assertTrue(monotoneCubicSegments(emptyList()).isEmpty())
        assertTrue(monotoneCubicSegments(listOf(Offset(1f, 2f))).isEmpty())
    }

    @Test
    fun `segments are continuous and pass through every point`() {
        val points = listOf(
            Offset(0f, 100f),
            Offset(10f, 80f),
            Offset(25f, 90f),
            Offset(40f, 40f),
            Offset(100f, 50f)
        )
        val segments = monotoneCubicSegments(points)

        assertEquals(points.size - 1, segments.size)
        assertEquals(points.first(), segments.first().start)
        assertEquals(points.last(), segments.last().end)
        segments.zipWithNext().forEach { (a, b) ->
            assertEquals(a.end, b.start)
        }
    }

    @Test
    fun `curve never overshoots the data range`() {
        val samples = listOf(
            listOf(10f, 10f, 10f, 10f),
            listOf(10f, 50f, 20f, 80f, 30f),
            listOf(100f, 90f, 85f, 60f, 20f),
            listOf(0f, 100f, 100f, 0f)
        )

        samples.forEach { values ->
            val points = values.mapIndexed { index, y -> Offset(index * 17f, y) }
            monotoneCubicSegments(points).forEachIndexed { index, segment ->
                val low = minOf(segment.start.y, segment.end.y)
                val high = maxOf(segment.start.y, segment.end.y)
                val tolerance = 0.001f

                assertTrue(segment.control1.y in (low - tolerance)..(high + tolerance))
                assertTrue(segment.control2.y in (low - tolerance)..(high + tolerance))

                // Sample the cubic to be sure the drawn curve stays inside the segment range.
                for (step in 0..100) {
                    val y = cubicY(segment, step / 100f)
                    assertTrue(
                        "value=$y outside [$low, $high] at segment $index",
                        y in (low - tolerance)..(high + tolerance)
                    )
                }
            }
        }
    }

    @Test
    fun `duplicate timestamps are collapsed keeping the latest value`() {
        val segments = monotoneCubicSegments(
            listOf(
                Offset(0f, 10f),
                Offset(10f, 20f),
                Offset(10f, 60f),
                Offset(20f, 80f)
            )
        )

        assertEquals(2, segments.size)
        assertEquals(60f, segments[0].end.y, 0.001f)
        assertEquals(80f, segments[1].end.y, 0.001f)
    }

    @Test
    fun `two points produce a straight cubic`() {
        val segments = monotoneCubicSegments(listOf(Offset(0f, 0f), Offset(30f, 60f)))
        val segment = segments.single()

        assertEquals(10f, segment.control1.x, 0.001f)
        assertEquals(20f, segment.control1.y, 0.001f)
        assertEquals(20f, segment.control2.x, 0.001f)
        assertEquals(40f, segment.control2.y, 0.001f)
    }

    private fun cubicY(segment: CubicSegment, t: Float): Float {
        val u = 1f - t
        return u * u * u * segment.start.y +
            3f * u * u * t * segment.control1.y +
            3f * u * t * t * segment.control2.y +
            t * t * t * segment.end.y
    }
}
