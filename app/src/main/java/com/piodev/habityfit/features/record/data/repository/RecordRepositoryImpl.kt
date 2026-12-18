package com.piodev.habityfit.features.record.data.repository

import com.piodev.database.dao.RecordSlotDao
import com.piodev.database.model.SyncStatus
import com.piodev.habityfit.features.record.data.mapper.newRecordSlot
import com.piodev.habityfit.features.record.data.mapper.toDomain
import com.piodev.habityfit.features.record.data.mapper.toEntity
import com.piodev.habityfit.features.record.data.model.RecordSlot
import com.piodev.habityfit.features.record.domain.repository.RecordRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RecordRepositoryImpl @Inject constructor(
    private val slotDao: RecordSlotDao
) : RecordRepository {

    override fun observeSlots(userId: String): Flow<List<RecordSlot>> =
        slotDao.getSlotsByUser(userId).map { slots -> slots.map { it.toDomain() } }

    override suspend fun assignExercise(userId: String, slotIndex: Int, exerciseId: String) {
        val now = System.currentTimeMillis()
        val existing = slotDao.getSlotByUserAndIndex(userId, slotIndex)
        if (existing != null) {
            val updated = existing.copy(
                exerciseId = exerciseId,
                DELETED_AT = null,
                UPDATED_AT = now,
                SYNC_STATUS = SyncStatus.PENDING
            )
            slotDao.update(updated)
        } else {
            val slot = newRecordSlot(slotIndex, exerciseId, now)
            slotDao.insert(slot.toEntity(userId = userId, updatedAt = now))
        }
    }
}
