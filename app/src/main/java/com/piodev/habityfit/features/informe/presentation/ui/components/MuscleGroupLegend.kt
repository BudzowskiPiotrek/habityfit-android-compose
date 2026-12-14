package com.piodev.habityfit.features.informe.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.piodev.habityfit.R
import com.piodev.habityfit.core.theme.BelowGoalColor
import com.piodev.habityfit.core.theme.InGoalColor
import com.piodev.habityfit.core.theme.LegendItem

@Composable
fun MuscleGroupLegend(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        LegendItem(
            color = InGoalColor,
            text = stringResource(R.string.informe_legend_in_goal)
        )
        LegendItem(
            color = BelowGoalColor,
            text = stringResource(R.string.informe_legend_below)
        )
        LegendItem(
            color = MaterialTheme.colorScheme.error,
            text = stringResource(R.string.informe_legend_above)
        )
    }
}
