package com.piodev.habityfit.features.record.data.mapper

import com.piodev.database.entities.RecordSlotEntity
import com.piodev.database.model.SyncStatus
import com.piodev.habityfit.features.record.data.model.RecordSlot
import java.util.UUID

fun RecordSlotEntity.toDomain(): RecordSlot = RecordSlot(
    id = ID,
    slotIndex = slotIndex,
    exerciseId = exerciseId,
    createdAt = CREATED_AT,
    updatedAt = UPDATED_AT
)

fun RecordSlot.toEntity(
    userId: String,
    updatedAt: Long,
    deletedAt: Long? = null,
    syncStatus: SyncStatus = SyncStatus.PENDING
): RecordSlotEntity = RecordSlotEntity(
    ID = id,
    CREATED_AT = createdAt,
    UPDATED_AT = updatedAt,
    DELETED_AT = deletedAt,
    SYNC_STATUS = syncStatus,
    userId = userId,
    slotIndex = slotIndex,
    exerciseId = exerciseId
)

fun newRecordSlot(
    slotIndex: Int,
    exerciseId: String,
    now: Long
): RecordSlot = RecordSlot(
    id = UUID.randomUUID().toString(),
    slotIndex = slotIndex,
    exerciseId = exerciseId,
    createdAt = now,
    updatedAt = now
)
