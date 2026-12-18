package com.piodev.habityfit.features.record.data.model

data class RecordSlot(
    val id: String,
    val slotIndex: Int,
    val exerciseId: String,
    val createdAt: Long,
    val updatedAt: Long?
)
