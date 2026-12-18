package com.piodev.database.converters

import com.piodev.database.model.FeedEventType
import com.piodev.database.model.InvitationStatus
import com.piodev.database.model.RecordGoalType
import com.piodev.database.model.RelationStatus
import com.piodev.database.model.RequestStatus
import com.piodev.database.model.Sex
import com.piodev.database.model.SyncStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class ConvertersTest {

    private val converters = Converters()

    @Test
    fun `feed event type round trips`() {
        FeedEventType.values().forEach { value ->
            assertEquals(value, converters.toFeedEventType(converters.fromFeedEventType(value)))
        }
        assertNull(converters.fromFeedEventType(null))
        assertNull(converters.toFeedEventType(null))
    }

    @Test
    fun `sex round trips`() {
        Sex.values().forEach { value ->
            assertEquals(value, converters.toSex(converters.fromSex(value)))
        }
        assertNull(converters.fromSex(null))
        assertNull(converters.toSex(null))
    }

    @Test
    fun `sync status round trips`() {
        SyncStatus.values().forEach { value ->
            assertEquals(value, converters.toSyncStatus(converters.fromSyncStatus(value)))
        }
        assertNull(converters.fromSyncStatus(null))
        assertNull(converters.toSyncStatus(null))
    }

    @Test
    fun `request status round trips`() {
        RequestStatus.values().forEach { value ->
            assertEquals(value, converters.toRequestStatus(converters.fromRequestStatus(value)))
        }
        assertNull(converters.fromRequestStatus(null))
        assertNull(converters.toRequestStatus(null))
    }

    @Test
    fun `relation status round trips`() {
        RelationStatus.values().forEach { value ->
            assertEquals(value, converters.toRelationStatus(converters.fromRelationStatus(value)))
        }
        assertNull(converters.fromRelationStatus(null))
        assertNull(converters.toRelationStatus(null))
    }

    @Test
    fun `invitation status round trips`() {
        InvitationStatus.values().forEach { value ->
            assertEquals(value, converters.toInvitationStatus(converters.fromInvitationStatus(value)))
        }
        assertNull(converters.fromInvitationStatus(null))
        assertNull(converters.toInvitationStatus(null))
    }

    @Test
    fun `record goal type round trips`() {
        RecordGoalType.values().forEach { value ->
            assertEquals(value, converters.toRecordGoalType(converters.fromRecordGoalType(value)))
        }
        assertNull(converters.fromRecordGoalType(null))
        assertNull(converters.toRecordGoalType(null))
    }

    @Test
    fun `invalid enum values fail fast`() {
        assertThrows(IllegalArgumentException::class.java) {
            converters.toSex("UNKNOWN")
        }
        assertThrows(IllegalArgumentException::class.java) {
            converters.toSyncStatus("UNKNOWN")
        }
    }
}
