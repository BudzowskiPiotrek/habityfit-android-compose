package com.piodev.habityfit.features.graphics.presentation.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.piodev.habityfit.core.theme.LINE_COLORS
import com.piodev.habityfit.core.util.buildSmoothLinePath
import com.piodev.habityfit.features.graphics.domain.model.ProgressMetric
import com.piodev.habityfit.features.graphics.presentation.state.ExerciseSeriesUiItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

private data class MappedPoint(
    val timestamp: Long,
    val value: Double,
    val offset: Offset
)

private data class MappedSeries(
    val name: String,
    val color: Color,
    val points: List<MappedPoint>
)

private data class ActivePoint(
    val series: MappedSeries,
    val point: MappedPoint
)

@Composable
fun ExerciseProgressChart(
    items: List<ExerciseSeriesUiItem>,
    allItems: List<ExerciseSeriesUiItem>,
    metric: ProgressMetric = ProgressMetric.MAX_WEIGHT,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val colorScheme = MaterialTheme.colorScheme
    val axisStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 10.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.2.sp,
        color = colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
    )
    val tooltipTitleStyle = MaterialTheme.typography.labelMedium.copy(
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = colorScheme.onSurface
    )
    val tooltipValueStyle = MaterialTheme.typography.titleSmall.copy(
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = colorScheme.onSurface
    )
    val tooltipDateStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 10.sp,
        color = colorScheme.onSurfaceVariant
    )
    val gridColor = colorScheme.onSurface.copy(alpha = 0.07f)
    val guideColor = colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    val tooltipBg = colorScheme.surfaceContainerHigh
    val tooltipBorder = colorScheme.outlineVariant.copy(alpha = 0.7f)
    val dateFormatter = remember { SimpleDateFormat("MM/dd", Locale.getDefault()) }
    val tooltipDateFormatter = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }

    // Position of the finger while pressed / dragging. Null when idle: no marker, no tooltip.
    var activeTouch by remember { mutableStateOf<Offset?>(null) }

    Canvas(
        modifier = modifier
            .background(Color.Transparent)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    activeTouch = down.position
                    try {
                        var horizontalDrag = false
                        var verticalScroll = false

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) break

                            if (!horizontalDrag && !verticalScroll) {
                                val delta = change.position - down.position
                                if (abs(delta.x) > viewConfiguration.touchSlop &&
                                    abs(delta.x) > abs(delta.y)
                                ) {
                                    horizontalDrag = true
                                } else if (abs(delta.y) > viewConfiguration.touchSlop) {
                                    // Vertical gesture belongs to the LazyColumn, don't steal it.
                                    verticalScroll = true
                                }
                            }

                            if (verticalScroll) break

                            if (horizontalDrag) {
                                activeTouch = change.position
                                change.consume()
                            }
                        }
                    } finally {
                        activeTouch = null
                    }
                }
            }
    ) {
        val padLeft = 46.dp.toPx()
        val padRight = 14.dp.toPx()
        val padTop = 14.dp.toPx()
        val padBottom = 30.dp.toPx()

        val chartLeft = padLeft
        val chartRight = size.width - padRight
        val chartTop = padTop
        val chartBottom = size.height - padBottom
        val chartWidth = chartRight - chartLeft
        val chartHeight = chartBottom - chartTop

        if (chartWidth <= 0f || chartHeight <= 0f) return@Canvas

        val allPoints: List<Pair<Long, Double>> = items.flatMap { item ->
            item.series.dataPoints.map { dp ->
                dp.sessionDate to when (metric) {
                    ProgressMetric.MAX_WEIGHT -> dp.maxWeight
                    ProgressMetric.ONE_RM -> dp.estimatedOneRM
                    ProgressMetric.VOLUME -> dp.totalVolume
                }
            }
        }

        if (allPoints.isEmpty()) return@Canvas

        val minX = allPoints.minOf { it.first }.toDouble()
        val maxX = allPoints.maxOf { it.first }.toDouble()
        val minY = (allPoints.minOf { it.second } * 0.9).coerceAtLeast(0.0)
        val maxY = allPoints.maxOf { it.second } * 1.1

        val xRange = (maxX - minX).takeIf { it > 0 } ?: 1.0
        val yRange = (maxY - minY).takeIf { it > 0 } ?: 1.0

        // ----- Horizontal grid + Y labels -----
        val gridLines = 5
        for (i in 0..gridLines) {
            val fraction = i.toFloat() / gridLines
            val y = chartTop + chartHeight * (1f - fraction)
            val value = minY + yRange * fraction
            val label =
                if (value >= 1000) "${"%.0f".format(value / 1000)}k" else "%.0f".format(value)

            drawLine(
                color = gridColor,
                start = Offset(chartLeft, y),
                end = Offset(chartRight, y),
                strokeWidth = 0.8.dp.toPx()
            )

            val measured = textMeasurer.measure(label, axisStyle)
            drawText(
                textLayoutResult = measured,
                topLeft = Offset(
                    x = chartLeft - 8.dp.toPx() - measured.size.width,
                    y = y - measured.size.height / 2f
                )
            )
        }

        // ----- X labels (same dates as before, collision aware) -----
        val allDates = allPoints.map { it.first }.distinct().sorted()
        val totalDates = allDates.size
        val indicesToShow = when {
            totalDates <= 5 -> allDates.indices.toList()
            else -> {
                val step = (totalDates - 1) / 4
                (0..4).map { (it * step).coerceAtMost(totalDates - 1) }
                    .plus(totalDates - 1)
                    .distinct()
                    .sorted()
            }
        }
        val xLabelTop = chartBottom + 8.dp.toPx()
        val labelGap = 10.dp.toPx()
        val xCandidates = indicesToShow.map { idx ->
            val timestamp = allDates[idx]
            val xFraction =
                if (xRange == 0.0) 0.5f else ((timestamp.toDouble() - minX) / xRange).toFloat()
            val x = chartLeft + chartWidth * xFraction
            val layout = textMeasurer.measure(dateFormatter.format(Date(timestamp)), axisStyle)
            val left = (x - layout.size.width / 2f)
                .coerceIn(chartLeft, (chartRight - layout.size.width).coerceAtLeast(chartLeft))
            left to layout
        }
        val drawnXLabels = ArrayList<Pair<Float, TextLayoutResult>>()
        xCandidates.dropLast(1).forEach { candidate ->
            val fits = drawnXLabels.none { drawn ->
                candidate.first < drawn.first + drawn.second.size.width + labelGap &&
                    drawn.first < candidate.first + candidate.second.size.width + labelGap
            }
            if (fits) drawnXLabels += candidate
        }
        xCandidates.lastOrNull()?.let { last ->
            // The most recent date always wins; drop middle labels that would collide with it.
            while (drawnXLabels.isNotEmpty() &&
                last.first < drawnXLabels.last().let { it.first + it.second.size.width } + labelGap
            ) {
                drawnXLabels.removeAt(drawnXLabels.lastIndex)
            }
            drawnXLabels += last
        }
        drawnXLabels.forEach { (left, layout) ->
            drawText(
                textLayoutResult = layout,
                topLeft = Offset(x = left, y = xLabelTop)
            )
        }

        // ----- Map series to pixels -----
        val mappedSeries = items.map { uiItem ->
            val originalIndex =
                allItems.indexOfFirst { it.series.exerciseId == uiItem.series.exerciseId }
            val color = LINE_COLORS[originalIndex.coerceAtLeast(0) % LINE_COLORS.size]

            val points = ArrayList<MappedPoint>()
            uiItem.series.dataPoints
                .sortedBy { it.sessionDate }
                .forEach { dp ->
                    val yVal = when (metric) {
                        ProgressMetric.MAX_WEIGHT -> dp.maxWeight
                        ProgressMetric.ONE_RM -> dp.estimatedOneRM
                        ProgressMetric.VOLUME -> dp.totalVolume
                    }
                    val xFraction =
                        if (xRange == 0.0) 0.5f else ((dp.sessionDate.toDouble() - minX) / xRange).toFloat()
                    val yFraction = ((yVal - minY) / yRange).toFloat()
                    val mapped = MappedPoint(
                        timestamp = dp.sessionDate,
                        value = yVal,
                        offset = Offset(
                            x = chartLeft + chartWidth * xFraction,
                            y = chartTop + chartHeight * (1f - yFraction)
                        )
                    )
                    // Keep X strictly increasing: same timestamp -> latest value wins.
                    if (points.isNotEmpty() && points.last().timestamp == dp.sessionDate) {
                        points[points.lastIndex] = mapped
                    } else {
                        points += mapped
                    }
                }

            MappedSeries(
                name = uiItem.series.exerciseName,
                color = color,
                points = points
            )
        }

        // ----- Gradient fills first so they never cover the strokes -----
        val fillAlpha = if (mappedSeries.size > 1) 0.13f else 0.22f
        mappedSeries.forEach { series ->
            if (series.points.size >= 2) {
                val offsets = series.points.map { it.offset }
                val fillPath = buildSmoothLinePath(offsets, closeAtBaseline = chartBottom)
                val topY = offsets.minOf { it.y }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            series.color.copy(alpha = fillAlpha),
                            series.color.copy(alpha = 0f)
                        ),
                        startY = topY,
                        endY = chartBottom
                    )
                )
            }
        }

        // ----- Smooth lines -----
        mappedSeries.forEach { series ->
            if (series.points.size >= 2) {
                val linePath = buildSmoothLinePath(series.points.map { it.offset })
                drawPath(
                    path = linePath,
                    color = series.color,
                    style = Stroke(
                        width = 2.2.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            } else {
                // A single sample has no line: show a soft dot so the series stays visible.
                series.points.firstOrNull()?.let { point ->
                    drawCircle(
                        color = series.color.copy(alpha = 0.18f),
                        radius = 7.dp.toPx(),
                        center = point.offset
                    )
                    drawCircle(
                        color = series.color,
                        radius = 3.5.dp.toPx(),
                        center = point.offset
                    )
                }
            }
        }

        // ----- Active marker + guide + tooltip (only while touching) -----
        val touch = activeTouch ?: return@Canvas
        val touchX = touch.x.coerceIn(chartLeft, chartRight)
        val nearest: ActivePoint? = mappedSeries
            .asSequence()
            .flatMap { series -> series.points.asSequence().map { ActivePoint(series, it) } }
            .minByOrNull { candidate ->
                val dx = candidate.point.offset.x - touchX
                val dy = candidate.point.offset.y - touch.y
                dx * dx + dy * dy * 0.25f
            }

        if (nearest != null) {
            val anchor = nearest.point.offset
            val seriesColor = nearest.series.color
            val dash = PathEffect.dashPathEffect(
                floatArrayOf(5.dp.toPx(), 5.dp.toPx()),
                0f
            )
            drawLine(
                color = guideColor,
                start = Offset(anchor.x, chartTop),
                end = Offset(anchor.x, chartBottom),
                strokeWidth = 1.dp.toPx(),
                pathEffect = dash
            )

            val haloRadius = 11.dp.toPx()
            drawCircle(
                color = seriesColor.copy(alpha = 0.18f),
                radius = haloRadius,
                center = anchor
            )
            drawCircle(
                color = tooltipBg,
                radius = 6.5.dp.toPx(),
                center = anchor
            )
            drawCircle(
                color = seriesColor,
                radius = 4.2.dp.toPx(),
                center = anchor
            )

            // ----- Tooltip bubble -----
            val name = if (nearest.series.name.length > 24) {
                nearest.series.name.take(23) + "…"
            } else {
                nearest.series.name
            }
            val nameLayout = textMeasurer.measure(AnnotatedString(name), tooltipTitleStyle)
            val valueLayout = textMeasurer.measure(
                AnnotatedString(formatMetricValue(nearest.point.value, metric)),
                tooltipValueStyle
            )
            val dateLayout = textMeasurer.measure(
                AnnotatedString(tooltipDateFormatter.format(Date(nearest.point.timestamp))),
                tooltipDateStyle
            )

            val paddingH = 10.dp.toPx()
            val paddingV = 8.dp.toPx()
            val lineGap = 2.dp.toPx()
            val dotSize = 6.dp.toPx()
            val dotGap = 6.dp.toPx()

            val titleRowWidth = dotSize + dotGap + nameLayout.size.width
            val contentWidth = maxOf(
                titleRowWidth,
                valueLayout.size.width.toFloat(),
                dateLayout.size.width.toFloat()
            )
            val contentHeight =
                nameLayout.size.height + valueLayout.size.height + dateLayout.size.height +
                    2 * lineGap
            val bubbleWidth = contentWidth + 2 * paddingH
            val bubbleHeight = contentHeight + 2 * paddingV
            val edge = 2.dp.toPx()

            val bubbleLeft = (anchor.x - bubbleWidth / 2f)
                .coerceIn(edge, (size.width - bubbleWidth - edge).coerceAtLeast(edge))
            val gapAbove = haloRadius + 6.dp.toPx()
            var bubbleTop = anchor.y - gapAbove - bubbleHeight
            if (bubbleTop < edge) {
                bubbleTop = anchor.y + gapAbove
            }
            bubbleTop = bubbleTop.coerceIn(edge, (size.height - bubbleHeight - edge).coerceAtLeast(edge))

            drawRoundRect(
                color = tooltipBg,
                topLeft = Offset(bubbleLeft, bubbleTop),
                size = Size(bubbleWidth, bubbleHeight),
                cornerRadius = CornerRadius(12.dp.toPx())
            )
            drawRoundRect(
                color = tooltipBorder,
                topLeft = Offset(bubbleLeft, bubbleTop),
                size = Size(bubbleWidth, bubbleHeight),
                cornerRadius = CornerRadius(12.dp.toPx()),
                style = Stroke(width = 1.dp.toPx())
            )

            val textLeft = bubbleLeft + paddingH
            var textTop = bubbleTop + paddingV
            drawCircle(
                color = seriesColor,
                radius = dotSize / 2f,
                center = Offset(textLeft + dotSize / 2f, textTop + nameLayout.size.height / 2f)
            )
            drawText(
                textLayoutResult = nameLayout,
                topLeft = Offset(textLeft + dotSize + dotGap, textTop)
            )
            textTop += nameLayout.size.height + lineGap
            drawText(
                textLayoutResult = valueLayout,
                topLeft = Offset(textLeft, textTop)
            )
            textTop += valueLayout.size.height + lineGap
            drawText(
                textLayoutResult = dateLayout,
                topLeft = Offset(textLeft, textTop)
            )
        }
    }
}

private fun formatMetricValue(value: Double, metric: ProgressMetric): String {
    val locale = Locale.getDefault()
    val number = when {
        metric == ProgressMetric.VOLUME -> "%,.0f".format(locale, value)
        abs(value - value.roundToLong()) < 0.05 -> "%,d".format(locale, value.roundToLong())
        else -> "%,.1f".format(locale, value)
    }
    val unit = if (metric == ProgressMetric.VOLUME) "kg·reps" else "kg"
    return "$number $unit"
}
