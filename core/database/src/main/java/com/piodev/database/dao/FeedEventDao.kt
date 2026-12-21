package com.piodev.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.piodev.database.entities.FeedEventEntity
import com.piodev.database.model.FeedEventWithUser
import kotlinx.coroutines.flow.Flow

@Dao
interface FeedEventDao : BaseDao<FeedEventEntity> {
    ////////////////////////////////////////////////////////////////////////////////////////////////
    // LECTURA
    ////////////////////////////////////////////////////////////////////////////////////////////////
    @Query(
        """
        SELECT * FROM FEED_EVENTS
        WHERE DELETED_AT IS NULL
          AND (:currentUserId IS NULL OR USER_ID != :currentUserId)
        ORDER BY CREATED_AT DESC
        """
    )
    fun getVisibleFeedEvents(currentUserId: String?): Flow<List<FeedEventEntity>>

    @Transaction
    @Query(
        """
        SELECT * FROM FEED_EVENTS
        WHERE DELETED_AT IS NULL
          AND (:currentUserId IS NULL OR USER_ID != :currentUserId)
        ORDER BY CREATED_AT DESC
        """
    )
    fun getVisibleFeedEventsWithUser(currentUserId: String?): Flow<List<FeedEventWithUser>>

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // BORRADO
    ////////////////////////////////////////////////////////////////////////////////////////////////
    @Query("DELETE FROM FEED_EVENTS WHERE CREATED_AT < :threshold")
    suspend fun deleteOlderThan(threshold: Long)

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // SINCRONIZACIÓN
    ////////////////////////////////////////////////////////////////////////////////////////////////
    @Query("SELECT * FROM FEED_EVENTS WHERE SYNC_STATUS = 'PENDING'")
    suspend fun getPendingSync(): List<FeedEventEntity>

    @Query("UPDATE FEED_EVENTS SET SYNC_STATUS = 'SYNCED' WHERE ID IN (:ids)")
    suspend fun markAsSynced(ids: List<String>)
}