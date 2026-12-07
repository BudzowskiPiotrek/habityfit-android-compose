package com.piodev.habityfit.features.workout.presentation.ui.componets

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
import com.piodev.data.model.WorkoutSession
import com.piodev.habityfit.core.componets.SwipeActions
import com.piodev.habityfit.core.util.MonthGroup
import com.piodev.habityfit.core.util.startOfWeek

@Composable
fun WorkoutMonthGroupCard(
    group: MonthGroup<WorkoutSession>,
    onSessionClick: (String) -> Unit,
    onFinishSessionClick: (String) -> Unit,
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
            shape = MaterialTheme.shapes.medium,
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            Column {
                group.items.forEachIndexed { index, session ->
                    SwipeActions(
                        onRequireDeleteConfirmation = { onDeleteRequest(session.id) },
                        onEdit = { onEdit(session.id) }
                    ) {
                        WorkoutDetailCard(
                            session = session,
                            onClick = { onSessionClick(session.id) },
                            onFinishSessionClick = { onFinishSessionClick(session.id) }
                        )
                    }
                    val next = group.items.getOrNull(index + 1)
                    if (next != null && startOfWeek(session.date) != startOfWeek(next.date)) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.background,
                            thickness = 1.dp
                        )
                    }
                }
            }
        }
    }
}
