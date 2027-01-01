package com.piodev.habityfit.features.routine.presentation.state

import com.piodev.habityfit.core.util.UiText

data class ExerciseEditorState(
    val exerciseId: String = "",
    val sets: String = "",
    val reps: String = "",
    val order: String = "",
    val restSecond: String = "",
    val targetWeight: String = "",

    val isLoading: Boolean = false,
    val error: UiText? = null,
    val isSaved: Boolean = false,
)
