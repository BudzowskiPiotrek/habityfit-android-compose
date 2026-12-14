package com.piodev.habityfit.features.informe.presentation.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.piodev.habityfit.R
import com.piodev.habityfit.features.informe.domain.model.InformePeriod

@Composable
fun InformeSelectorSection(
    selected: InformePeriod,
    onSelected: (InformePeriod) -> Unit,
    modifier: Modifier = Modifier
) {
    val options = listOf(
        InformePeriod.WEEK to stringResource(R.string.informe_period_week),
        InformePeriod.MONTH to stringResource(R.string.informe_period_month),
        InformePeriod.LAST_3_MONTHS to stringResource(R.string.informe_period_3_months),
        InformePeriod.YEAR to stringResource(R.string.informe_period_year)
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .selectableGroup()
        ) {
            options.forEach { (period, label) ->
                InformeSelectorOption(
                    label = label,
                    isSelected = selected == period,
                    onClick = { onSelected(period) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}