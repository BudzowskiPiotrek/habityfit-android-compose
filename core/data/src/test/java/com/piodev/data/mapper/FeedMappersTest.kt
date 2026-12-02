package com.piodev.data.mapper

import com.piodev.data.model.FeedEvent
import com.piodev.database.entities.FeedEventEntity
import com.piodev.database.model.FeedEventType
import com.piodev.database.model.SyncStatus
import com.piodev.network.dto.sync.FeedEventDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class FeedMappersTest {

    @Test
    fun `feed event dto maps to entity and domain`() {
        val dto = FeedEventDto(
            id = "feed-1",
            createdAt = Date(1_000L),
            updatedAt = Date(2_000L),
            deletedAt = null,
            userId = "user-1",
            eventType = FeedEventType.NEW_RECORD,
            exerciseId = "ex-1",
            metricValue = 120.5,
            customText = "New PR"
        )

        val entity = dto.toEntity()

        assertEquals("feed-1", entity.ID)
        assertEquals("user-1", entity.userId)
        assertEquals(FeedEventType.NEW_RECORD, entity.eventType)
        assertEquals(1_000L, entity.CREATED_AT)
        assertEquals(2_000L, entity.UPDATED_AT)
        assertEquals(SyncStatus.SYNCED, entity.SYNC_STATUS)

        val domain = entity.toDomain()
        assertEquals(dto.id, domain.id)
        assertEquals(dto.userId, domain.userId)
        assertEquals(dto.eventType, domain.eventType)
        assertEquals(120.5, domain.metricValue!!, 0.0)
        assertEquals(dto.customText, domain.customText)
        assertEquals(dto.createdAt.time, domain.createdAt)
    }

    @Test
    fun `feed event entity to dto preserves metadata`() {
        val entity = FeedEventEntity(
            ID = "feed-1",
            CREATED_AT = 1_000L,
            UPDATED_AT = 2_000L,
            DELETED_AT = 3_000L,
            SYNC_STATUS = SyncStatus.PENDING,
            userId = "user-1",
            eventType = FeedEventType.GENERAL,
            exerciseId = null,
            metricValue = null,
            customText = null
        )

        val dto = entity.toDto()

        assertEquals("feed-1", dto.id)
        assertEquals(Date(1_000L), dto.createdAt)
        assertEquals(Date(2_000L), dto.updatedAt)
        assertEquals(Date(3_000L), dto.deletedAt)
        assertNull(dto.exerciseId)
    }

    @Test
    fun `domain feed event without id generates id and timestamp`() {
        val entity = FeedEvent(
            id = "",
            userId = "user-1",
            eventType = FeedEventType.START_SESSION,
            createdAt = 0L
        ).toEntity()

        assertTrue(entity.ID.isNotBlank())
        assertTrue(entity.CREATED_AT > 0L)
        assertEquals(SyncStatus.PENDING, entity.SYNC_STATUS)
        assertNull(entity.DELETED_AT)
    }
}
