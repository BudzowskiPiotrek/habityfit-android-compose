package com.piodev.habityfit.features.workout.presentation.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.piodev.habityfit.R
import com.piodev.habityfit.core.componets.AlertModalButton
import com.piodev.habityfit.core.componets.AlertModalInfo
import com.piodev.habityfit.core.componets.FullScreenBlurBlocker
import com.piodev.habityfit.core.componets.GenericScreen
import com.piodev.habityfit.core.componets.TextHelp
import com.piodev.habityfit.core.util.groupByMonth
import com.piodev.habityfit.features.workout.presentation.ui.componets.WorkoutMonthGroupCard
import com.piodev.habityfit.features.workout.presentation.viewmodel.WorkoutViewModel

@Composable
fun WorkoutScreen(
    onAddWorkout: () -> Unit,
    onSessionClick: (String) -> Unit,
    onEditSession: (String) -> Unit,
    viewModel: WorkoutViewModel = hiltViewModel()
) {
    val sessions by viewModel.session.collectAsStateWithLifecycle()
    val monthGroups = remember(sessions) {
        sessions.groupByMonth { it.date }
    }
    var pendingDeleteWorkoutId by rememberSaveable { mutableStateOf<String?>(null) }

    GenericScreen(
        title = stringResource(R.string.workout_title_text),
        items = monthGroups,
        itemKey = { it.monthKey },
        emptyMessage = stringResource(R.string.workout_no_data_text),

        enableSwipeActions = false,
        onAddClick = onAddWorkout,
        onDelete = { viewModel.deleteWorkout(it) },
        onEdit = { onEditSession(it) },
        actions = { /* acciones adicionales si es necesario */ },

        listHeader = {
            TextHelp(
                text = stringResource(R.string.workout_help_text),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        },

        itemContent = { group ->
            WorkoutMonthGroupCard(
                group = group,
                onSessionClick = onSessionClick,
                onFinishSessionClick = { viewModel.updateWorkoutDuration(it) },
                onEdit = onEditSession,
                onDeleteRequest = { pendingDeleteWorkoutId = it }
            )
        }
    )

    FullScreenBlurBlocker(
        isVisible = pendingDeleteWorkoutId != null,
        modalContent = {
            AlertModalInfo(
                description = stringResource(R.string.core_generic_delete_confirm_text)
            )
        },
        actionButtons = {
            AlertModalButton(
                confirmText = stringResource(R.string.eliminate),
                cancelText = stringResource(R.string.cancel),
                isDestructive = true,
                onConfirm = {
                    pendingDeleteWorkoutId?.let { viewModel.deleteWorkout(it) }
                    pendingDeleteWorkoutId = null
                },
                onCancel = { pendingDeleteWorkoutId = null }
            )
        }
    )
}
