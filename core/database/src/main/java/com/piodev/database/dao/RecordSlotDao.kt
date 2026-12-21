package com.piodev.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.piodev.database.entities.RecordSlotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordSlotDao : BaseDao<RecordSlotEntity> {

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // LECTURA
    ////////////////////////////////////////////////////////////////////////////////////////////////
    @Query("SELECT * FROM RECORD_SLOTS WHERE USER_ID = :userId AND DELETED_AT IS NULL ORDER BY SLOT_INDEX ASC")
    fun getSlotsByUser(userId: String): Flow<List<RecordSlotEntity>>

    @Query("SELECT * FROM RECORD_SLOTS WHERE ID = :id")
    suspend fun getSlotById(id: String): RecordSlotEntity?

    @Query("SELECT * FROM RECORD_SLOTS WHERE USER_ID = :userId AND SLOT_INDEX = :slotIndex")
    suspend fun getSlotByUserAndIndex(userId: String, slotIndex: Int): RecordSlotEntity?

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // SOFT DELETE
    ////////////////////////////////////////////////////////////////////////////////////////////////
    @Query("UPDATE RECORD_SLOTS SET DELETED_AT = :deletedAt, UPDATED_AT = :updatedAt, SYNC_STATUS = 'PENDING' WHERE ID = :id")
    suspend fun softDeleteById(id: String, deletedAt: Long, updatedAt: Long)
}
