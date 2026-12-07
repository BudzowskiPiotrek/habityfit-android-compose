package com.piodev.habityfit.features.exercises.presentation.ui.componets

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.piodev.habityfit.R
import com.piodev.habityfit.core.componets.BorderedText
import com.piodev.habityfit.core.componets.TextHelp
import com.piodev.data.model.Exercise
import com.piodev.habityfit.features.graphics.domain.model.ExerciseProgressSeries
import com.piodev.habityfit.features.graphics.domain.model.ProgressMetric
import com.piodev.habityfit.features.graphics.presentation.state.ExerciseSeriesUiItem
import com.piodev.habityfit.features.graphics.presentation.ui.components.ExerciseProgressChart

@Composable
fun ExerciseDetailOverlay(
    exercise: Exercise,
    series: ExerciseProgressSeries?,
    onClose: () -> Unit
) {
    val description = exercise.description
    val position = exercise.position
    val equipmentType = exercise.equipmentType
    val sections = listOfNotNull(
        position
            ?.takeIf { it.isNotBlank() }
            ?.let {
                ExerciseDetailSection(
                    title = stringResource(R.string.exercises_detail_position_text),
                    body = it
                )
            },
        description
            ?.takeIf { it.isNotBlank() }
            ?.let {
                ExerciseDetailSection(
                    title = stringResource(R.string.exercises_detail_movement_text),
                    body = it
                )
            }
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = { onClose() })
            }
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .aspectRatio(1.2f)
                ) {
                    ExercisePatternViewer(
                        imageUrl = exercise.imageUrl
                    )
                }
            }
            item {
                TextHelp(
                    text = stringResource(R.string.exercises_detail_double_tap_hint),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }

            if (exercise.muscleGroups.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.exercises_detail_muscle_groups_text),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        exercise.muscleGroups.forEach { muscleGroup ->
                            BorderedText(text = muscleGroup.name)
                        }
                    }
                }
            }

            if (!equipmentType.isNullOrBlank()) {
                item {
                    Text(
                        text = stringResource(R.string.exercises_detail_equipment_text),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BorderedText(text = equipmentType)
                    }
                }
            }

            if (sections.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        sections.forEachIndexed { index, section ->
                            if (index > 0) {
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                            ExerciseDetailSectionContent(
                                number = index + 1,
                                section = section
                            )
                        }
                    }
                }
            }

            if (series != null && series.dataPoints.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.exercises_detail_est_weight_text),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                    ExerciseProgressChart(
                        items = listOf(ExerciseSeriesUiItem(series = series, isVisible = true)),
                        allItems = listOf(ExerciseSeriesUiItem(series = series, isVisible = true)),
                        metric = ProgressMetric.ONE_RM,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .padding(horizontal = 8.dp)
                    )
                }
                item {
                    Text(
                        text = stringResource(R.string.exercises_detail_max_weight_text),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                    ExerciseProgressChart(
                        items = listOf(ExerciseSeriesUiItem(series = series, isVisible = true)),
                        allItems = listOf(ExerciseSeriesUiItem(series = series, isVisible = true)),
                        metric = ProgressMetric.MAX_WEIGHT,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .padding(horizontal = 8.dp)
                    )
                }
            }
        }
    }
}