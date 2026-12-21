package com.piodev.habityfit.features.record.domain.repository

import com.piodev.data.model.RecordSlot
import kotlinx.coroutines.flow.Flow

interface RecordRepository {
    fun observeSlots(userId: String): Flow<List<RecordSlot>>
    suspend fun assignExercise(userId: String, slotIndex: Int, exerciseId: String)
}
