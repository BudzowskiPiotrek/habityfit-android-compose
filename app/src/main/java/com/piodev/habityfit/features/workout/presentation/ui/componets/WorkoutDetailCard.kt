package com.piodev.habityfit.features.workout.presentation.ui.componets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.piodev.data.model.WorkoutSession
import java.text.SimpleDateFormat
import java.util.*
import com.piodev.habityfit.R

@Composable
fun WorkoutDetailCard(
    session: WorkoutSession,
    onClick: () -> Unit,
    onFinishSessionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val notes = session.notes
    val title = session.title
    val hasTitle = !title.isNullOrBlank()
    val dayFormatter = remember { SimpleDateFormat("d", Locale.getDefault()) }
    val formattedDay = dayFormatter.format(Date(session.date))

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .shadow(
                    elevation = 4.dp,
                    shape = CircleShape,
                    clip = false
                )
                .background(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = formattedDay,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = if (hasTitle) 8.dp else 12.dp)
        ) {
            if (hasTitle) {
                Text(
                    text = title.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!notes.isNullOrBlank()) {
                Text(
                    text = notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 6,
                    overflow = TextOverflow.Ellipsis,
                    modifier = if (hasTitle) Modifier.padding(top = 2.dp) else Modifier
                )
            }
        }

        Surface(
            modifier = Modifier.padding(top = 8.dp),
            color = if (session.durationMinutes == 0)
                MaterialTheme.colorScheme.error
            else
                MaterialTheme.colorScheme.tertiary,
            shape = MaterialTheme.shapes.small,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (session.durationMinutes == 0) {
                    Text(
                        text = stringResource(R.string.workout_card_duration_text_button),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onError,
                        modifier = Modifier.clickable(
                            onClick = { onFinishSessionClick() })
                    )
                } else {
                    Text(
                        text = stringResource(
                            R.string.workout_duration_minutes,
                            session.durationMinutes
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onTertiary
                    )
                }
            }
        }
    }
}
