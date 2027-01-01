package com.piodev.habityfit.features.record.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.piodev.habityfit.R
import com.piodev.habityfit.features.record.data.model.RecordExerciseStats
import com.piodev.habityfit.features.record.presentation.state.RecordSlotUi
import java.util.Locale

@Composable
fun RecordSlotCard(
    slot: RecordSlotUi,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.aspectRatio(16f / 9f),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        val exercise = slot.exercise
        if (exercise == null) {
            EmptyRecordSlot()
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                RecordExerciseBackground(
                    imageUrl = exercise.imageUrl,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.8f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = exercise.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        slot.stats?.let { stats ->
                            val trendTextColor = if (stats.isIncreasing) {
                                Color(0xFFA6FF00)
                            } else {
                                Color(0xFFFF9800)
                            }
                            val trendBackground = if (stats.isIncreasing) {
                                Color(0xFF2F5000)
                            } else {
                                Color(0xFF5A2D00)
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(
                                            color = trendBackground,
                                            shape = RoundedCornerShape(50)
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = stringResource(
                                            R.string.records_slot_trend_value,
                                            stringResource(
                                                if (stats.isIncreasing) R.string.records_trend_up
                                                else R.string.records_trend_down
                                            ),
                                            formatWeight(stats.latestOneRm)
                                        ),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = trendTextColor
                                    )
                                }
                                Text(
                                    text = stringResource(
                                        R.string.records_slot_last_exercise_order,
                                        stats.lastExerciseOrder + 1
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                    RecordOneRmBlock(slot.stats)
                    RecordMaxRealBlock(slot.stats)
                }
            }
        }
    }
}

@Composable
private fun EmptyRecordSlot() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = stringResource(R.string.records_add_exercise_cd),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxSize(0.35f)
        )
    }
}

@Composable
private fun RecordOneRmBlock(stats: RecordExerciseStats?) {
    if (stats == null) {
        Text(
            text = stringResource(R.string.records_slot_no_history_text),
            style = MaterialTheme.typography.bodySmall,
            color = Color.White
        )
        return
    }

    val neonGreen = Color(0xFFA6FF00)
    Column {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = formatWeight(stats.estimatedOneRm),
                style = MaterialTheme.typography.headlineMedium.copy(
                    shadow = Shadow(
                        color = Color.White.copy(alpha = 0.9f),
                        blurRadius = 12f
                    )
                ),
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = stringResource(R.string.records_slot_kg_suffix),
                style = MaterialTheme.typography.titleMedium.copy(
                    shadow = Shadow(
                        color = neonGreen.copy(alpha = 0.9f),
                        blurRadius = 12f
                    )
                ),
                fontWeight = FontWeight.Bold,
                color = neonGreen
            )
        }
        Text(
            text = stringResource(R.string.records_slot_one_rm_label),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun RecordMaxRealBlock(stats: RecordExerciseStats?) {
    if (stats == null) return

    Text(
        text = stringResource(
            R.string.records_slot_max_real_text,
            formatWeight(stats.weight),
            stats.reps,
            stats.exerciseOrder + 1
        ),
        style = MaterialTheme.typography.bodySmall,
        color = Color.White,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
    )
}

private fun formatWeight(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString()
    else String.format(Locale.getDefault(), "%.1f", value)
