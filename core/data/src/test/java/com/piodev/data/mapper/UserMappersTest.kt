package com.piodev.data.mapper

import com.piodev.data.model.BodyMeasurement
import com.piodev.data.model.User
import com.piodev.data.model.UserInvitation
import com.piodev.data.model.UserRelation
import com.piodev.database.entities.BodyEntity
import com.piodev.database.entities.UserEntity
import com.piodev.database.entities.UserInvitationEntity
import com.piodev.database.entities.UserRelationEntity
import com.piodev.database.model.InvitationStatus
import com.piodev.database.model.RelationStatus
import com.piodev.database.model.Sex
import com.piodev.database.model.SyncStatus
import com.piodev.network.dto.sync.BodyMeasurementDto
import com.piodev.network.dto.sync.UserDto
import com.piodev.network.dto.sync.UserInvitationDto
import com.piodev.network.dto.sync.UserRelationDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class UserMappersTest {

    @Test
    fun `user dto maps to entity and domain`() {
        val dto = UserDto(
            id = "user-1",
            createdAt = Date(1_000L),
            updatedAt = null,
            deletedAt = null,
            email = "user@example.com",
            fullName = "Test User",
            sex = Sex.MEN,
            birthDate = Date(500L),
            height = 180.0,
            termsAcceptedAt = Date(600L)
        )

        val entity = dto.toEntity()
        assertEquals("user-1", entity.ID)
        assertEquals("user@example.com", entity.email)
        assertEquals(Sex.MEN, entity.sex)
        assertEquals(500L, entity.birthDate)
        assertEquals(SyncStatus.SYNCED, entity.SYNC_STATUS)
        assertNotNull(entity.lastSyncDate)

        val domain = entity.toDomain()
        assertEquals("user-1", domain.id)
        assertEquals("Test User", domain.fullName)
        assertEquals(180.0, domain.height!!, 0.0)
        assertEquals(600L, domain.termsAcceptedAt!!)
        assertEquals(Date(500L).time, domain.birthDate)
    }

    @Test
    fun `user domain to entity preserves existing metadata`() {
        val existing = UserEntity(
            ID = "user-1",
            CREATED_AT = 100L,
            UPDATED_AT = null,
            DELETED_AT = null,
            SYNC_STATUS = SyncStatus.SYNCED,
            email = "old@example.com",
            fullName = "Old",
            sex = null,
            birthDate = null,
            height = null,
            lastSyncDate = 900L,
            termsAcceptedAt = 800L
        )

        val entity = User(
            id = "",
            email = "new@example.com",
            fullName = "New",
            sex = Sex.WOMEN,
            birthDate = 400L,
            height = 165.0,
            termsAcceptedAt = null
        ).toEntity(existing)

        assertEquals("user-1", entity.ID)
        assertEquals(100L, entity.CREATED_AT)
        assertEquals(900L, entity.lastSyncDate)
        assertEquals(800L, entity.termsAcceptedAt)
        assertEquals(SyncStatus.PENDING, entity.SYNC_STATUS)
    }

    @Test
    fun `user relation round trips`() {
        val dto = UserRelationDto(
            id = "rel-1",
            createdAt = Date(1_000L),
            updatedAt = null,
            deletedAt = null,
            userId = "user-1",
            friendId = "user-2",
            status = RelationStatus.ACCEPTED
        )

        val entity = dto.toEntity()
        assertEquals("rel-1", entity.ID)
        assertEquals(RelationStatus.ACCEPTED, entity.status)
        assertEquals(SyncStatus.SYNCED, entity.SYNC_STATUS)

        val domain = entity.toDomain()
        assertEquals("user-1", domain.userId)
        assertEquals("user-2", domain.friendId)
        assertEquals(RelationStatus.ACCEPTED, domain.status)
    }

    @Test
    fun `user invitation round trips`() {
        val dto = UserInvitationDto(id = "inv-1", email = "invite@example.com")

        val entity = dto.toEntity()
        assertEquals("inv-1", entity.ID)
        assertEquals(InvitationStatus.PENDING, entity.status)
        assertTrue(entity.sended)
        assertTrue(entity.senderUserId.isNotBlank())
        assertEquals(SyncStatus.SYNCED, entity.SYNC_STATUS)

        val domain = entity.toDomain()
        assertEquals("inv-1", domain.id)
        assertEquals("invite@example.com", domain.email)

        val pending = UserInvitation(id = "", email = "new@example.com").toEntity()
        assertTrue(pending.ID.isNotBlank())
        assertFalse(pending.sended)
        assertEquals(SyncStatus.PENDING, pending.SYNC_STATUS)
        assertNull(pending.token)
    }

    @Test
    fun `body measurement dto maps to entity and domain`() {
        val dto = BodyMeasurementDto(
            id = "body-1",
            createdAt = Date(1_000L),
            updatedAt = null,
            deletedAt = null,
            idUser = "user-1",
            date = Date(2_000L),
            weight = 80.5,
            muscleMass = 35.0,
            fatMass = 15.0,
            bodyWater = 60.0
        )

        val entity = dto.toEntity()
        assertEquals("body-1", entity.ID)
        assertEquals("user-1", entity.idUser)
        assertEquals(2_000L, entity.date)
        assertEquals(SyncStatus.SYNCED, entity.SYNC_STATUS)

        val domain = entity.toDomain()
        assertEquals("body-1", domain.id)
        assertEquals(80.5, domain.weight!!, 0.0)
        assertEquals(60.0, domain.bodyWater!!, 0.0)

        val existing = entity.copy(CREATED_AT = 50L)
        val updated = BodyMeasurement(
            id = "",
            idUser = "",
            date = 3_000L,
            weight = 81.0,
            muscleMass = null,
            fatMass = null,
            bodyWater = null
        ).toEntity(existing)
        assertEquals("body-1", updated.ID)
        assertEquals("user-1", updated.idUser)
        assertEquals(50L, updated.CREATED_AT)
        assertEquals(SyncStatus.PENDING, updated.SYNC_STATUS)
    }
}
