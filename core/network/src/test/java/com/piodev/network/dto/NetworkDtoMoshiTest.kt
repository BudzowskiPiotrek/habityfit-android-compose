package com.piodev.network.dto

import com.piodev.database.model.FeedEventType
import com.piodev.database.model.InvitationStatus
import com.piodev.database.model.RelationStatus
import com.piodev.database.model.RequestStatus
import com.piodev.database.model.Sex
import com.piodev.network.dto.model.FeedEventAdapter
import com.piodev.network.dto.model.InvitationStatusAdapter
import com.piodev.network.dto.model.RelationStatusAdapter
import com.piodev.network.dto.model.RequestStatusAdapter
import com.piodev.network.dto.model.SexAdapter
import com.piodev.network.dto.request.SyncRequestDto
import com.piodev.network.dto.sync.FeedEventDto
import com.piodev.network.dto.sync.UserDto
import com.squareup.moshi.Moshi
import com.squareup.moshi.adapters.Rfc3339DateJsonAdapter
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class NetworkDtoMoshiTest {

    private val moshi = Moshi.Builder()
        .add(Date::class.java, Rfc3339DateJsonAdapter().nullSafe())
        .add(FeedEventAdapter())
        .add(SexAdapter())
        .add(RequestStatusAdapter())
        .add(RelationStatusAdapter())
        .add(InvitationStatusAdapter())
        .addLast(KotlinJsonAdapterFactory())
        .build()

    @Test
    fun `sync request uses the api field names and round trips`() {
        val adapter = moshi.adapter(SyncRequestDto::class.java)
        val request = SyncRequestDto(userId = "user-1", lastSync = Date(0L))

        val json = adapter.toJson(request)

        assertTrue(json.contains("\"USER_ID\":\"user-1\""))
        assertTrue(json.contains("\"LAST_SYNC\""))
        assertFalse(json.contains("userId"))
        assertEquals(request, adapter.fromJson(json))
    }

    @Test
    fun `user dto serializes sex and round trips`() {
        val adapter = moshi.adapter(UserDto::class.java)
        val user = UserDto(
            id = "user-1",
            createdAt = Date(0L),
            updatedAt = null,
            deletedAt = null,
            email = "user@example.com",
            fullName = "Jane Doe",
            sex = Sex.WOMEN,
            birthDate = Date(0L),
            height = 1.72,
            termsAcceptedAt = null
        )

        val json = adapter.toJson(user)

        assertTrue(json.contains("\"NAME\":\"Jane Doe\""))
        assertTrue(json.contains("\"SEX\":2"))
        assertEquals(user, adapter.fromJson(json))
    }

    @Test
    fun `feed event dto serializes the event type code and round trips`() {
        val adapter = moshi.adapter(FeedEventDto::class.java)
        val event = FeedEventDto(
            id = "event-1",
            createdAt = Date(0L),
            updatedAt = null,
            deletedAt = null,
            userId = "user-1",
            eventType = FeedEventType.NEW_RECORD,
            metricValue = 12.5
        )

        val json = adapter.toJson(event)

        assertTrue(json.contains("\"EVENT_TYPE\":2"))
        assertEquals(event, adapter.fromJson(json))
    }
}
