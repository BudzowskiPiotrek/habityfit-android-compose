package com.piodev.data.mapper

import com.piodev.data.model.ExerciseSet
import com.piodev.data.model.WorkoutExercise
import com.piodev.data.model.WorkoutSession
import com.piodev.database.entities.ExerciseEntity
import com.piodev.database.entities.ExerciseSetEntity
import com.piodev.database.entities.WorkoutExerciseEntity
import com.piodev.database.entities.WorkoutSessionEntity
import com.piodev.database.model.SyncStatus
import com.piodev.database.model.WorkoutExerciseWithDetails
import com.piodev.database.model.WorkoutSessionWithExercises
import com.piodev.network.dto.sync.ExerciseSetDto
import com.piodev.network.dto.sync.WorkoutExerciseDto
import com.piodev.network.dto.sync.WorkoutSessionDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class WorkoutMappersTest {

    @Test
    fun `workout session dto maps to entity and domain`() {
        val dto = WorkoutSessionDto(
            id = "session-1",
            createdAt = Date(1_000L),
            updatedAt = null,
            deletedAt = null,
            userId = "user-1",
            date = Date(2_000L),
            durationMinutes = 60,
            notes = "Good session",
            title = "Push Day"
        )

        val entity = dto.toEntity(userId = "user-1")
        assertEquals("session-1", entity.ID)
        assertEquals("user-1", entity.userId)
        assertEquals(2_000L, entity.date)
        assertEquals("Push Day", entity.title)
        assertEquals(SyncStatus.SYNCED, entity.SYNC_STATUS)

        val domain = entity.toDomain()
        assertEquals("session-1", domain.id)
        assertEquals(60, domain.durationMinutes)
        assertEquals("Good session", domain.notes)
        assertEquals("Push Day", domain.title)
        assertEquals(2_000L, domain.date)
    }

    @Test
    fun `workout session domain without id preserves existing metadata`() {
        val existing = WorkoutSessionEntity(
            ID = "session-1",
            CREATED_AT = 100L,
            UPDATED_AT = null,
            DELETED_AT = null,
            SYNC_STATUS = SyncStatus.SYNCED,
            userId = "user-1",
            date = 200L,
            durationMinutes = 30,
            notes = null,
            title = null
        )

        val entity = WorkoutSession(
            id = "",
            date = 300L,
            durationMinutes = 45,
            notes = "Legs",
            title = "Leg Day"
        ).toEntity(userId = "", existingEntity = existing)

        assertEquals("session-1", entity.ID)
        assertEquals("user-1", entity.userId)
        assertEquals("Leg Day", entity.title)
        assertEquals(100L, entity.CREATED_AT)
        assertEquals(SyncStatus.PENDING, entity.SYNC_STATUS)
        assertTrue(entity.UPDATED_AT!! > 0L)
    }

    @Test
    fun `workout exercise dto maps to entity and domain`() {
        val dto = WorkoutExerciseDto(
            id = "we-1",
            createdAt = Date(1_000L),
            updatedAt = null,
            deletedAt = null,
            sessionId = "session-1",
            exerciseId = "ex-1",
            order = 2,
            restSecond = 90
        )

        val entity = dto.toEntity(sessionId = dto.sessionId)
        assertEquals("we-1", entity.ID)
        assertEquals("session-1", entity.sessionId)
        assertEquals(2, entity.order)
        assertEquals(SyncStatus.SYNCED, entity.SYNC_STATUS)

        val domain = entity.toDomain(
            exerciseName = "Bench Press",
            sets = listOf(ExerciseSet(id = "set-1", setNumber = 1, reps = 10, weight = 60.0, rpe = 8.0))
        )
        assertEquals("we-1", domain.id)
        assertEquals("Bench Press", domain.exerciseName)
        assertEquals(90, domain.restSecond)
        assertEquals(1, domain.sets.size)
    }

    @Test
    fun `exercise set dto maps to entity and domain`() {
        val dto = ExerciseSetDto(
            id = "set-1",
            createdAt = Date(1_000L),
            updatedAt = null,
            deletedAt = null,
            workoutExerciseId = "we-1",
            setNumber = 1,
            reps = 10,
            weight = 60.5,
            rpe = 8.5,
            completed = true
        )

        val entity = dto.toEntity(workoutExerciseId = dto.workoutExerciseId)
        assertEquals("set-1", entity.ID)
        assertEquals("we-1", entity.workoutExerciseId)
        assertEquals(SyncStatus.SYNCED, entity.SYNC_STATUS)
        assertTrue(entity.completed)

        val domain = entity.toDomain()
        assertEquals("set-1", domain.id)
        assertEquals(10, domain.reps)
        assertEquals(60.5, domain.weight!!, 0.0)
        assertEquals(8.5, domain.rpe!!, 0.0)
        assertTrue(domain.completed)
        assertTrue(entity.toDto().completed!!)
    }

    @Test
    fun `missing completed in dto defaults to false`() {
        val dto = ExerciseSetDto(
            id = "set-1",
            createdAt = Date(1_000L),
            updatedAt = null,
            deletedAt = null,
            workoutExerciseId = "we-1",
            setNumber = 1,
            reps = 10,
            weight = 60.5,
            rpe = 8.5
        )

        assertEquals(false, dto.toEntity("we-1").completed)
        assertEquals(false, dto.toDomain().completed)
    }

    @Test
    fun `workout session with exercises sorts exercises and sets`() {
        val session = WorkoutSessionEntity(
            ID = "session-1",
            CREATED_AT = 1_000L,
            UPDATED_AT = null,
            DELETED_AT = null,
            SYNC_STATUS = SyncStatus.SYNCED,
            userId = "user-1",
            date = 2_000L,
            durationMinutes = 60,
            notes = null,
            title = "Full Body"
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
        val exerciseConfig = WorkoutExerciseEntity(
            ID = "we-1",
            CREATED_AT = 1_000L,
            UPDATED_AT = null,
            DELETED_AT = null,
            SYNC_STATUS = SyncStatus.SYNCED,
            sessionId = "session-1",
            exerciseId = "ex-1",
            order = 1,
            restSecond = 60
        )
        val firstSet = ExerciseSetEntity(
            ID = "set-1",
            CREATED_AT = 1_000L,
            UPDATED_AT = null,
            DELETED_AT = null,
            SYNC_STATUS = SyncStatus.SYNCED,
            workoutExerciseId = "we-1",
            setNumber = 2,
            reps = 8,
            weight = 60.0,
            rpe = null
        )
        val secondSet = firstSet.copy(ID = "set-2", setNumber = 1)

        val mapped = WorkoutSessionWithExercises(
            session = session,
            exerciseConfigs = listOf(
                WorkoutExerciseWithDetails(
                    config = exerciseConfig,
                    exercise = exercise,
                    sets = listOf(firstSet, secondSet)
                )
            )
        ).toDomain()

        assertEquals("session-1", mapped.id)
        assertEquals("Full Body", mapped.title)
        assertEquals(1, mapped.exercises.size)
        assertEquals("Bench Press", mapped.exercises.first().exerciseName)
        assertEquals("set-2", mapped.exercises.first().sets.first().id)
    }
}
