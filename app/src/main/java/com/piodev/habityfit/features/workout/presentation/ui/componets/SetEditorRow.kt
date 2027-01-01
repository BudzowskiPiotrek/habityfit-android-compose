package com.piodev.habityfit.features.workout.presentation.ui.componets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.piodev.data.model.ExerciseSet
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.res.stringResource
import com.piodev.habityfit.R
import com.piodev.habityfit.features.workout.presentation.state.SetEvent

@Composable
fun SetEditorHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HeaderText(
            text = stringResource(R.string.set_editor_column_index),
            modifier = Modifier.width(32.dp)
        )
        HeaderText(
            text = stringResource(R.string.set_editor_column_kg),
            modifier = Modifier.weight(1.2f)
        )
        HeaderText(
            text = stringResource(R.string.set_editor_column_reps),
            modifier = Modifier.weight(1f)
        )
        HeaderText(
            text = stringResource(R.string.set_editor_column_rpe),
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(48.dp))
    }
}

@Composable
private fun HeaderText(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
fun SetEditorRow(
    set: ExerciseSet,
    onEvent: (SetEvent) -> Unit
) {
    var repsText by remember(set.id) { mutableStateOf(set.reps.toString()) }
    var weightText by remember(set.id) { mutableStateOf(set.weight?.toString() ?: "") }
    var rpeText by remember(set.id) { mutableStateOf(set.rpe?.toString() ?: "") }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp, horizontal = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(
                    if (set.completed) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = set.setNumber.toString(),
                fontWeight = FontWeight.Bold,
                color = if (set.completed) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }

        // PESO
        OutlinedTextField(
            value = weightText,
            onValueChange = {
                weightText = it
                onEvent(SetEvent.OnWeightChanged(set.id, it))
            },
            modifier = Modifier
                .weight(1.2f)
                .onFocusChanged { focusState ->
                    if (focusState.isFocused) {
                        weightText = ""
                    }
                },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true
        )

        // REPS
        OutlinedTextField(
            value = repsText,
            onValueChange = {
                repsText = it
                onEvent(SetEvent.OnRepsChanged(set.id, it))
            },
            modifier = Modifier
                .weight(1f)
                .onFocusChanged { focusState ->
                    if (focusState.isFocused) {
                        repsText = ""
                    }
                },
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Bold
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        // RPE
        OutlinedTextField(
            value = rpeText,
            onValueChange = {
                rpeText = it
                onEvent(SetEvent.OnRpeChanged(set.id, it))
            },
            modifier = Modifier
                .weight(1f)
                .onFocusChanged { focusState ->
                    if (focusState.isFocused) {
                        rpeText = ""
                    }
                },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true
        )

        // CHECK
        IconButton(
            onClick = {
                onEvent(SetEvent.OnCompletedChanged(set.id, !set.completed))
            }
        ) {
            Icon(
                imageVector = if (set.completed) {
                    Icons.Default.CheckBox
                } else {
                    Icons.Outlined.CheckBoxOutlineBlank
                },
                contentDescription = stringResource(
                    if (set.completed) {
                        R.string.workout_set_completed_unmark_cd
                    } else {
                        R.string.workout_set_completed_mark_cd
                    }
                ),
                tint = if (set.completed) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}
