package com.piodev.network.dto.model

import com.piodev.database.model.FeedEventType
import com.piodev.database.model.InvitationStatus
import com.piodev.database.model.RelationStatus
import com.piodev.database.model.RequestStatus
import com.piodev.database.model.Sex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NetworkAdaptersTest {

    @Test
    fun `feed event adapter maps known values and rejects unknown ones`() {
        val adapter = FeedEventAdapter()

        assertEquals(1, adapter.toJson(FeedEventType.START_SESSION))
        assertEquals(2, adapter.toJson(FeedEventType.NEW_RECORD))
        assertEquals(3, adapter.toJson(FeedEventType.CHALLENGE_WIN))
        assertEquals(4, adapter.toJson(FeedEventType.GENERAL))
        assertEquals(FeedEventType.START_SESSION, adapter.fromJson(1))
        assertEquals(FeedEventType.NEW_RECORD, adapter.fromJson(2))
        assertEquals(FeedEventType.CHALLENGE_WIN, adapter.fromJson(3))
        assertEquals(FeedEventType.GENERAL, adapter.fromJson(4))
        assertNull(adapter.fromJson(99))
        assertNull(adapter.toJson(null))
    }

    @Test
    fun `sex adapter maps known values and rejects unknown ones`() {
        val adapter = SexAdapter()

        assertEquals(1, adapter.toJson(Sex.MEN))
        assertEquals(2, adapter.toJson(Sex.WOMEN))
        assertEquals(Sex.MEN, adapter.fromJson(1))
        assertEquals(Sex.WOMEN, adapter.fromJson(2))
        assertNull(adapter.fromJson(99))
        assertNull(adapter.toJson(null))
    }

    @Test
    fun `request status adapter maps known values and rejects unknown ones`() {
        val adapter = RequestStatusAdapter()

        assertEquals(1, adapter.toJson(RequestStatus.PENDING))
        assertEquals(2, adapter.toJson(RequestStatus.ACCEPTED))
        assertEquals(3, adapter.toJson(RequestStatus.REJECTED))
        assertEquals(RequestStatus.PENDING, adapter.fromJson(1))
        assertEquals(RequestStatus.ACCEPTED, adapter.fromJson(2))
        assertEquals(RequestStatus.REJECTED, adapter.fromJson(3))
        assertNull(adapter.fromJson(99))
        assertNull(adapter.toJson(null))
    }

    @Test
    fun `relation status adapter maps known values and rejects unknown ones`() {
        val adapter = RelationStatusAdapter()

        assertEquals(1, adapter.toJson(RelationStatus.PENDING))
        assertEquals(2, adapter.toJson(RelationStatus.ACCEPTED))
        assertEquals(3, adapter.toJson(RelationStatus.REJECTED))
        assertEquals(RelationStatus.PENDING, adapter.fromJson(1))
        assertEquals(RelationStatus.ACCEPTED, adapter.fromJson(2))
        assertEquals(RelationStatus.REJECTED, adapter.fromJson(3))
        assertNull(adapter.fromJson(99))
        assertNull(adapter.toJson(null))
    }

    @Test
    fun `invitation status adapter maps known values and rejects unknown ones`() {
        val adapter = InvitationStatusAdapter()

        assertEquals(1, adapter.toJson(InvitationStatus.PENDING))
        assertEquals(2, adapter.toJson(InvitationStatus.ACCEPTED))
        assertEquals(3, adapter.toJson(InvitationStatus.EXPIRED))
        assertEquals(InvitationStatus.PENDING, adapter.fromJson(1))
        assertEquals(InvitationStatus.ACCEPTED, adapter.fromJson(2))
        assertEquals(InvitationStatus.EXPIRED, adapter.fromJson(3))
        assertNull(adapter.fromJson(99))
        assertNull(adapter.toJson(null))
    }
}
