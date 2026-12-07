package com.piodev.data.mapper

import com.piodev.data.model.Exercise
import com.piodev.data.model.MuscleGroup
import com.piodev.database.entities.ExerciseEntity
import com.piodev.database.entities.ExerciseMuscleGroupEntity
import com.piodev.database.entities.MuscleGroupEntity
import com.piodev.database.model.SyncStatus
import com.piodev.network.dto.sync.ExerciseDto
import com.piodev.network.dto.sync.ExerciseMuscleGroupDto
import com.piodev.network.dto.sync.MuscleGroupDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class ExerciseMappersTest {

    @Test
    fun `muscle group dto maps to entity and back`() {
        val dto = MuscleGroupDto(
            id = "mg-1",
            createdAt = Date(1_000L),
            updatedAt = Date(2_000L),
            deletedAt = null,
            name = "Chest",
            description = "Pectorals",
            minSets = 2,
            maxSets = 5
        )

        val entity = dto.toEntity()

        assertEquals("mg-1", entity.ID)
        assertEquals("Chest", entity.name)
        assertEquals("Pectorals", entity.description)
        assertEquals(2, entity.minSets)
        assertEquals(5, entity.maxSets)
        assertEquals(1_000L, entity.CREATED_AT)
        assertEquals(2_000L, entity.UPDATED_AT)
        assertEquals(SyncStatus.SYNCED, entity.SYNC_STATUS)

        val roundTrip = entity.toDto()
        assertEquals(dto.id, roundTrip.id)
        assertEquals(dto.createdAt, roundTrip.createdAt)
        assertEquals(dto.updatedAt, roundTrip.updatedAt)
        assertEquals(dto.name, roundTrip.name)
    }

    @Test
    fun `muscle group domain without id generates id and pending status`() {
        val domain = MuscleGroup(
            id = "",
            name = "Back",
            description = null,
            minSets = 3,
            maxSets = 6
        )

        val entity = domain.toEntity()

        assertTrue(entity.ID.isNotBlank())
        assertEquals(SyncStatus.PENDING, entity.SYNC_STATUS)
        assertTrue(entity.CREATED_AT > 0L)

        val mapped = entity.toDomain()
        assertEquals(entity.ID, mapped.id)
        assertEquals("Back", mapped.name)
        assertEquals(3, mapped.minSets)
    }

    @Test
    fun `exercise dto maps to entity and domain`() {
        val dto = ExerciseDto(
            id = "ex-1",
            createdAt = Date(1_000L),
            updatedAt = null,
            deletedAt = null,
            name = "Bench Press",
            description = "Barbell bench press",
            imageUrl = "bench.png",
            equipmentType = "BARBELL",
            position = "Tumbado en el banco"
        )

        val entity = dto.toEntity()

        assertEquals("ex-1", entity.ID)
        assertEquals("Bench Press", entity.name)
        assertEquals("bench.png", entity.imageUrl)
        assertEquals("Tumbado en el banco", entity.position)
        assertEquals(SyncStatus.SYNCED, entity.SYNC_STATUS)

        val domain = entity.toDomain(
            muscleGroups = listOf(MuscleGroup(id = "mg-1", name = "Chest"))
        )
        assertEquals("ex-1", domain.id)
        assertEquals("Barbell bench press", domain.description)
        assertEquals("Tumbado en el banco", domain.position)
        assertEquals(1, domain.muscleGroups.size)
        assertEquals("Chest", domain.muscleGroups.first().name)
    }

    @Test
    fun `exercise domain without id generates id and pending status`() {
        val entity = Exercise(
            id = "",
            name = "Squat",
            description = null,
            imageUrl = null,
            equipmentType = null,
            position = null
        ).toEntity()

        assertTrue(entity.ID.isNotBlank())
        assertEquals(SyncStatus.PENDING, entity.SYNC_STATUS)
        assertNotNull(entity.CREATED_AT)
    }

    @Test
    fun `exercise muscle group relation round trips`() {
        val dto = ExerciseMuscleGroupDto(
            id = "rel-1",
            createdAt = Date(10L),
            updatedAt = null,
            deletedAt = null,
            exerciseId = "ex-1",
            muscleId = "mg-1"
        )

        val entity = dto.toEntity()

        assertEquals("rel-1", entity.ID)
        assertEquals("ex-1", entity.exerciseId)
        assertEquals("mg-1", entity.muscleId)
        assertEquals(SyncStatus.SYNCED, entity.SYNC_STATUS)
        assertEquals(dto.createdAt, entity.toDto().createdAt)
    }

    @Test
    fun `exercise entity to dto preserves sync metadata`() {
        val entity = ExerciseEntity(
            ID = "ex-1",
            CREATED_AT = 100L,
            UPDATED_AT = 200L,
            DELETED_AT = 300L,
            SYNC_STATUS = SyncStatus.PENDING,
            name = "Row",
            description = null,
            imageUrl = null,
            equipmentType = "CABLE",
            position = "Sentado"
        )

        val dto = entity.toDto()

        assertEquals("ex-1", dto.id)
        assertEquals("Sentado", dto.position)
        assertEquals(Date(100L), dto.createdAt)
        assertEquals(Date(200L), dto.updatedAt)
        assertEquals(Date(300L), dto.deletedAt)
    }
}
