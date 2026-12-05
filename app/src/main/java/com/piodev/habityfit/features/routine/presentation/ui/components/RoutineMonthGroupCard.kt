package com.piodev.habityfit.features.routine.presentation.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.piodev.data.model.Routine
import com.piodev.habityfit.core.componets.SwipeActions
import com.piodev.habityfit.core.util.MonthGroup

@Composable
fun RoutineMonthGroupCard(
    group: MonthGroup<Routine>,
    onRoutineClick: (String) -> Unit,
    onSendClick: (String) -> Unit,
    onEdit: (String) -> Unit,
    onDeleteRequest: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = group.monthLabel,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            Column {
                group.items.forEachIndexed { index, routine ->
                    SwipeActions(
                        onRequireDeleteConfirmation = { onDeleteRequest(routine.id) },
                        onEdit = { onEdit(routine.id) }
                    ) {
                        RoutineSelectionItem(
                            routine = routine,
                            dayNumber = group.items.size - index,
                            onClick = { onRoutineClick(routine.id) },
                            onSendClick = { onSendClick(routine.id) }
                        )
                    }
//                    if (index < group.items.lastIndex) {
//                        HorizontalDivider(
//                            color = MaterialTheme.colorScheme.outlineVariant,
//                            thickness = 1.dp
//                        )
//                    }
                }
            }
        }
    }
}
