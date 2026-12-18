package com.piodev.habityfit.features.record.presentation.state

import com.piodev.data.model.Exercise
import com.piodev.habityfit.core.config.LimitsConfig

data class RecordSlotUi(
    val slotIndex: Int,
    val exercise: Exercise? = null
)

data class RecordsState(
    val slots: List<RecordSlotUi> = List(LimitsConfig.MAX_RECORD_SLOTS) { RecordSlotUi(it) },
    val query: String = "",
    val searchResults: List<Exercise> = emptyList(),
    val isSearching: Boolean = false,
    val selectedSlotIndex: Int? = null
)
