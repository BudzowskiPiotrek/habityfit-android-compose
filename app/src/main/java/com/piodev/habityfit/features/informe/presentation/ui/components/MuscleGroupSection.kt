package com.piodev.habityfit.features.informe.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.piodev.habityfit.R
import com.piodev.habityfit.core.componets.TextSectionTitle
import com.piodev.habityfit.features.informe.domain.model.MuscleGroupStat

@Composable
fun MuscleGroupSection(
    stats: List<MuscleGroupStat>,
    weeksInPeriod: Double,
    modifier: Modifier = Modifier
) {
    val sortedStats = stats.sortedByDescending { it.totalSets }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        TextSectionTitle(
            text = stringResource(R.string.informe_muscle_series_title),
            modifier = Modifier.padding(horizontal = 6.dp)
        )
        MuscleGroupLegend(
            modifier = Modifier.padding(horizontal = 6.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                sortedStats.forEachIndexed { index, stat ->
                    MuscleGroupItem(
                        stat = stat,
                        weeksInPeriod = weeksInPeriod,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )

                    if (index < sortedStats.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 0.dp),
                            color = MaterialTheme.colorScheme.background
                        )
                    }
                }
            }
        }
    }
}
