package com.piodev.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.piodev.database.entities.RecordGoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordGoalDao : BaseDao<RecordGoalEntity> {

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // LECTURA
    ////////////////////////////////////////////////////////////////////////////////////////////////
    @Query("SELECT * FROM RECORD_GOALS WHERE USER_ID = :userId AND COMPLETED_AT IS NULL AND DELETED_AT IS NULL")
    fun getActiveGoalsByUser(userId: String): Flow<List<RecordGoalEntity>>

    @Query("SELECT * FROM RECORD_GOALS WHERE USER_ID = :userId AND COMPLETED_AT IS NOT NULL AND DELETED_AT IS NULL ORDER BY COMPLETED_AT DESC")
    fun getGoalHistoryByUser(userId: String): Flow<List<RecordGoalEntity>>

    @Query("SELECT * FROM RECORD_GOALS WHERE USER_ID = :userId AND EXERCISE_ID = :exerciseId AND COMPLETED_AT IS NULL AND DELETED_AT IS NULL")
    suspend fun getActiveGoalForExercise(userId: String, exerciseId: String): RecordGoalEntity?

    @Query("SELECT * FROM RECORD_GOALS WHERE ID = :id")
    suspend fun getGoalById(id: String): RecordGoalEntity?

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // ESCRITURA
    ////////////////////////////////////////////////////////////////////////////////////////////////
    @Query("UPDATE RECORD_GOALS SET COMPLETED_AT = :completedAt, UPDATED_AT = :updatedAt, SYNC_STATUS = 'PENDING' WHERE ID = :id")
    suspend fun markCompleted(id: String, completedAt: Long, updatedAt: Long)

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // SOFT DELETE
    ////////////////////////////////////////////////////////////////////////////////////////////////
    @Query("UPDATE RECORD_GOALS SET DELETED_AT = :deletedAt, UPDATED_AT = :updatedAt, SYNC_STATUS = 'PENDING' WHERE ID = :id")
    suspend fun softDeleteById(id: String, deletedAt: Long, updatedAt: Long)
}
