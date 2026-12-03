package com.piodev.habityfit.features.routine.presentation.ui

import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.piodev.habityfit.core.componets.GenericScreen
import com.piodev.habityfit.core.util.groupByMonth
import com.piodev.habityfit.features.routine.presentation.viewmodel.RoutineViewModel
import com.piodev.habityfit.features.routine.presentation.ui.components.RoutineMonthGroupCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.piodev.habityfit.R
import com.piodev.habityfit.core.componets.AlertModalButton
import com.piodev.habityfit.core.componets.AlertModalInfo
import com.piodev.habityfit.core.componets.FullScreenBlurBlocker
import com.piodev.habityfit.features.routine.presentation.ui.components.FriendsSearchContent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineScreen(
    onAddRoutine: () -> Unit,
    onRoutineClick: (String) -> Unit,
    onEditRoutine: (String) -> Unit,
    viewModel: RoutineViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val monthGroups = remember(state.routines) {
        state.routines.groupByMonth { it.createdAt }
    }
    var pendingDeleteRoutineId by rememberSaveable { mutableStateOf<String?>(null) }

    GenericScreen(
        title = stringResource(R.string.routine_title_text),
        items = monthGroups,
        itemKey = { it.monthKey },
        emptyMessage = stringResource(R.string.routine_no_data_text),

        enableSwipeActions = false,
        onAddClick = onAddRoutine,
        onDelete = { viewModel.deleteRoutine(it) },
        onEdit = { onEditRoutine(it) },
        actions = { /* acciones adicionales si es necesario */ },

        listHeader = {
            Text(
                text = stringResource(R.string.routine_list_help_text),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        },

        itemContent = { group ->
            RoutineMonthGroupCard(
                group = group,
                onRoutineClick = onRoutineClick,
                onSendClick = { viewModel.onPendingRoutineId(it) },
                onEdit = onEditRoutine,
                onDeleteRequest = { pendingDeleteRoutineId = it }
            )
        }
    )

    if (state.pendingRoutineId != null && state.pendingRequest == null) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.dismissAll() },
            sheetState = sheetState
        ) {
            FriendsSearchContent(
                friends = state.friends,
                onFriendSelected = { viewModel.onPendingRequest(it) }
            )
        }
    }

    FullScreenBlurBlocker(
        isVisible = pendingDeleteRoutineId != null,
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
                    pendingDeleteRoutineId?.let { viewModel.deleteRoutine(it) }
                    pendingDeleteRoutineId = null
                },
                onCancel = { pendingDeleteRoutineId = null }
            )
        }
    )

    FullScreenBlurBlocker(
        isVisible = state.pendingRequest != null,
        modalContent = {
            AlertModalInfo(
                description = stringResource(
                    R.string.routine_description_Alert_modal,
                    state.friends.find { it.friend.id == state.pendingRequest?.receiverId }
                        ?.friend?.email ?: "")
            )
        },
        actionButtons = {
            AlertModalButton(
                confirmText = stringResource(R.string.send),
                cancelText = stringResource(R.string.cancel),
                onConfirm = { viewModel.onConfirmSend() },
                onCancel = { viewModel.dismissAll() }
            )
        }
    )
}
