package com.piodev.data.mapper

import com.piodev.data.model.Routine
import com.piodev.data.model.RoutineExercise
import com.piodev.database.entities.ExerciseEntity
import com.piodev.database.entities.RoutineEntity
import com.piodev.database.entities.RoutineExerciseEntity
import com.piodev.database.model.RoutineExerciseWithDetails
import com.piodev.database.model.RoutineWithExercises
import com.piodev.database.model.SyncStatus
import com.piodev.network.dto.sync.RoutineDto
import com.piodev.network.dto.sync.RoutineExerciseDto
import com.piodev.network.dto.sync.RoutineRequestDto
import com.piodev.database.model.RequestStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class RoutineMappersTest {

    @Test
    fun `routine dto maps to entity and domain`() {
        val dto = RoutineDto(
            id = "routine-1",
            createdAt = Date(1_000L),
            updatedAt = null,
            deletedAt = null,
            userId = "user-1",
            name = "Push",
            description = "Chest and triceps"
        )

        val entity = dto.toEntity()
        assertEquals("routine-1", entity.ID)
        assertEquals("user-1", entity.userId)
        assertEquals("Push", entity.name)
        assertEquals(SyncStatus.SYNCED, entity.SYNC_STATUS)

        val domain = entity.toDomain(
            exercises = listOf(RoutineExercise(id = "re-1", routineId = "routine-1", exerciseId = "ex-1", order = 1, sets = 3, reps = 10, targetWeight = 50.0, restSecond = 60))
        )
        assertEquals("routine-1", domain.id)
        assertEquals("Push", domain.name)
        assertEquals(1, domain.exercises.size)
    }

    @Test
    fun `routine domain without id generates id and pending status`() {
        val existing = RoutineEntity(
            ID = "existing",
            CREATED_AT = 100L,
            UPDATED_AT = null,
            DELETED_AT = null,
            SYNC_STATUS = SyncStatus.SYNCED,
            userId = "user-1",
            name = "Old",
            description = null
        )

        val entity = Routine(
            id = "",
            userId = "",
            name = "Legs",
            description = "Squats",
            createdAt = 1_000L
        ).toEntity(existing)

        assertEquals("existing", entity.ID)
        assertEquals("user-1", entity.userId)
        assertEquals(100L, entity.CREATED_AT)
        assertEquals(SyncStatus.PENDING, entity.SYNC_STATUS)
        assertTrue(entity.UPDATED_AT!! > 0L)
    }

    @Test
    fun `routine with exercises filters deleted and sorts by order`() {
        val routineEntity = RoutineEntity(
            ID = "routine-1",
            CREATED_AT = 1_000L,
            UPDATED_AT = null,
            DELETED_AT = null,
            SYNC_STATUS = SyncStatus.SYNCED,
            userId = "user-1",
            name = "Push",
            description = null
        )
        val exercise = ExerciseEntity(
            ID = "ex-1",
            CREATED_AT = 1_000L,
            UPDATED_AT = null,
            DELETED_AT = null,
            SYNC_STATUS = SyncStatus.SYNCED,
            name = "Bench Press",
            description = null,
            imageUrl = "bench.png",
            equipmentType = null,
            position = null
        )
        val first = RoutineExerciseEntity(
            ID = "re-1",
            CREATED_AT = 1_000L,
            UPDATED_AT = null,
            DELETED_AT = null,
            SYNC_STATUS = SyncStatus.SYNCED,
            routineId = "routine-1",
            exerciseId = "ex-1",
            order = 2,
            sets = 3,
            reps = 10,
            targetWeight = 60.0,
            restSecond = 90
        )
        val deleted = first.copy(ID = "re-2", order = 0)
        deleted.DELETED_AT = 2_000L

        val mapped = RoutineWithExercises(
            routine = routineEntity,
            exerciseConfigs = listOf(
                RoutineExerciseWithDetails(config = first, exercise = exercise),
                RoutineExerciseWithDetails(config = deleted, exercise = exercise)
            )
        ).toDomain()

        assertEquals(1, mapped!!.exercises.size)
        assertEquals("re-1", mapped.exercises.first().id)
        assertEquals("Bench Press", mapped.exercises.first().name)
        assertEquals("bench.png", mapped.exercises.first().imageUrl)
        assertNull((null as RoutineWithExercises?).toDomain())
    }

    @Test
    fun `routine exercise dto maps to entity and domain`() {
        val dto = RoutineExerciseDto(
            id = "re-1",
            createdAt = Date(1_000L),
            updatedAt = null,
            deletedAt = null,
            routineId = "routine-1",
            exerciseId = "ex-1",
            order = 1,
            sets = 4,
            reps = 8,
            targetWeight = 80.0,
            restSecond = 120
        )

        val entity = dto.toEntity()
        assertEquals("re-1", entity.ID)
        assertEquals("routine-1", entity.routineId)
        assertEquals(SyncStatus.SYNCED, entity.SYNC_STATUS)

        val domain = entity.toDomain()
        assertEquals("re-1", domain.id)
        assertEquals(4, domain.sets)
        assertEquals(120, domain.restSecond)
    }

    @Test
    fun `routine request dto maps to entity and domain`() {
        val dto = RoutineRequestDto(
            id = "req-1",
            createdAt = Date(1_000L),
            updatedAt = null,
            deletedAt = null,
            senderId = "sender-1",
            receiverId = "receiver-1",
            routineId = "routine-1",
            status = RequestStatus.PENDING
        )

        val entity = dto.toEntity()
        assertEquals("req-1", entity.ID)
        assertEquals("sender-1", entity.senderId)
        assertEquals(SyncStatus.SYNCED, entity.SYNC_STATUS)

        val domain = entity.toDomain()
        assertEquals("req-1", domain.id)
        assertEquals(RequestStatus.PENDING, domain.status)
    }
}
