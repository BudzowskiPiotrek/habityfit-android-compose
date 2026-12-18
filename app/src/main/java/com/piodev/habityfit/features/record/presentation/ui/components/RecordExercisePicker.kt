package com.piodev.habityfit.features.record.presentation.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import com.piodev.data.model.Exercise
import com.piodev.habityfit.features.routine.presentation.ui.components.ExerciseSearchContent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordExercisePicker(
    sheetState: SheetState,
    query: String,
    results: List<Exercise>,
    isSearching: Boolean,
    onQueryChange: (String) -> Unit,
    onExerciseSelected: (Exercise) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        windowInsets = WindowInsets.ime
    ) {
        ExerciseSearchContent(
            query = query,
            onQueryChange = onQueryChange,
            results = results,
            isSearching = isSearching,
            onExerciseSelected = onExerciseSelected
        )
    }
}
