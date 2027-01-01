package com.piodev.habityfit.features.community.presentation.state

import com.piodev.data.model.RoutineRequest
import com.piodev.habityfit.core.util.UiText

data class RoutineRequestState(
    val requests: List<RoutineRequest> = emptyList(),
    val isLoading: Boolean = false,
    val error: UiText? = null
)