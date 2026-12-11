package com.piodev.habityfit.features.informe.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.piodev.habityfit.R
import com.piodev.habityfit.core.theme.BelowGoalColor
import com.piodev.habityfit.core.theme.InGoalColor
import com.piodev.habityfit.features.informe.domain.model.MuscleGroupStat

@Composable
fun MuscleGroupItem(
    stat: MuscleGroupStat,
    weeksInPeriod: Double,
    modifier: Modifier = Modifier
) {
    val setsPerWeek = if (weeksInPeriod > 0) stat.totalSets / weeksInPeriod else 0.0
    val setsPerWeekText = "%.1f".format(setsPerWeek)
    val minSets = stat.minSets
    val maxSets = stat.maxSets
    val progress = if (maxSets != null && maxSets > 0) {
        (setsPerWeek / maxSets).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }
    val progressColor = when {
        maxSets != null && setsPerWeek > maxSets -> MaterialTheme.colorScheme.error
        minSets != null && setsPerWeek < minSets -> BelowGoalColor
        minSets != null && maxSets != null -> InGoalColor
        else -> MaterialTheme.colorScheme.primary
    }
    val goalText = if (stat.minSets != null && stat.maxSets != null) {
        stringResource(
            R.string.informe_sets_per_week_and_goal,
            setsPerWeekText,
            stat.minSets,
            stat.maxSets
        )
    } else {
        stringResource(R.string.informe_sets_per_week_no_goal, setsPerWeekText)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stat.muscleGroupName,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = stringResource(R.string.informe_sets_count, stat.totalSets),
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = goalText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(4.dp))

        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier
                .fillMaxWidth(),
            color = progressColor,
            trackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
        )
    }
}
