package com.piodev.data.mapper

import com.piodev.data.model.*
import com.piodev.database.entities.*
import com.piodev.database.model.SyncStatus
import com.piodev.database.model.WorkoutExerciseWithDetails
import com.piodev.database.model.WorkoutSessionWithExercises
import com.piodev.network.dto.sync.*
import java.util.UUID
import java.util.Date

// --- WORKOUT SESSION ---

fun WorkoutSessionDto.toDomain(exercises: List<WorkoutExercise> = emptyList()) = WorkoutSession(
    id = this.id,
    date = this.date.time,
    durationMinutes = this.durationMinutes,
    notes = this.notes,
    title = this.title,
    exercises = exercises
)

fun WorkoutSessionEntity.toDomain(exercises: List<WorkoutExercise> = emptyList()) = WorkoutSession(
    id = this.ID,
    date = this.date,
    durationMinutes = this.durationMinutes,
    notes = this.notes,
    title = this.title,
    exercises = exercises
)

fun WorkoutSessionWithExercises.toDomain(): WorkoutSession {
    return WorkoutSession(
        id = this.session.ID,
        date = this.session.date,
        durationMinutes = this.session.durationMinutes,
        notes = this.session.notes,
        title = this.session.title,
        exercises = this.exerciseConfigs
            .sortedBy { it.config.order }
            .map { it.toDomain() }
    )
}

fun WorkoutExerciseWithDetails.toDomain(): WorkoutExercise {
    return WorkoutExercise(
        id = this.config.ID,
        exerciseName = this.exercise.name,
        exerciseId = this.exercise.ID,
        order = this.config.order,
        restSecond = this.config.restSecond,
        sets = this.sets
            .sortedBy { it.setNumber }
            .map { it.toDomain() },
        imageUrl = this.exercise.imageUrl
    )
}

fun WorkoutSession.toEntity(
    userId: String,
    existingEntity: WorkoutSessionEntity? = null
): WorkoutSessionEntity {
    val now = System.currentTimeMillis()
    return WorkoutSessionEntity(
        userId = userId.ifBlank { existingEntity?.userId ?: "" },
        date = this.date,
        durationMinutes = this.durationMinutes,
        notes = this.notes,
        title = this.title,
        ID = this.id.ifBlank { existingEntity?.ID ?: UUID.randomUUID().toString() },
        CREATED_AT = existingEntity?.CREATED_AT ?: now,
        UPDATED_AT = now,
        DELETED_AT = null,
        SYNC_STATUS = SyncStatus.PENDING
    )
}

fun WorkoutSessionEntity.toDto() = WorkoutSessionDto(
    id = this.ID,
    createdAt = Date(this.CREATED_AT),
    updatedAt = this.UPDATED_AT?.let { Date(it) },
    deletedAt = this.DELETED_AT?.let { Date(it) },
    userId = userId,
    date = Date(this.date),
    durationMinutes = this.durationMinutes,
    notes = this.notes,
    title = this.title
)

fun WorkoutSessionDto.toEntity(userId: String): WorkoutSessionEntity = WorkoutSessionEntity(
    userId = userId,
    date = this.date.time,
    durationMinutes = this.durationMinutes,
    notes = this.notes,
    title = this.title,
    ID = this.id,
    CREATED_AT = this.createdAt.time,
    UPDATED_AT = this.updatedAt?.time,
    DELETED_AT = this.deletedAt?.time,
    SYNC_STATUS = SyncStatus.SYNCED
)

// --- WORKOUT EXERCISE ---

fun WorkoutExerciseDto.toDomain(sets: List<ExerciseSet> = emptyList()) = WorkoutExercise(
    id = this.id,
    exerciseId = this.exerciseId,
    order = this.order,
    sets = sets,
    restSecond = this.restSecond
)

fun WorkoutExerciseEntity.toDomain(
    exerciseName: String = "",
    sets: List<ExerciseSet> = emptyList()
) = WorkoutExercise(
    id = this.ID,
    exerciseId = this.exerciseId,
    exerciseName = exerciseName,
    order = this.order,
    sets = sets,
    restSecond = this.restSecond
)

fun WorkoutExercise.toEntity(
    sessionId: String,
    exerciseId: String = this.exerciseId,
    existingEntity: WorkoutExerciseEntity? = null
): WorkoutExerciseEntity {
    val now = System.currentTimeMillis()
    return WorkoutExerciseEntity(
        sessionId = sessionId,
        exerciseId = exerciseId,
        order = this.order,
        restSecond = this.restSecond,
        ID = this.id.ifBlank { existingEntity?.ID ?: UUID.randomUUID().toString() },
        CREATED_AT = existingEntity?.CREATED_AT ?: now,
        UPDATED_AT = now,
        DELETED_AT = null,
        SYNC_STATUS = SyncStatus.PENDING
    )
}

fun WorkoutExerciseEntity.toDto() = WorkoutExerciseDto(
    id = this.ID,
    createdAt = Date(this.CREATED_AT),
    updatedAt = this.UPDATED_AT?.let { Date(it) },
    deletedAt = this.DELETED_AT?.let { Date(it) },
    sessionId = sessionId,
    exerciseId = this.exerciseId,
    order = this.order,
    restSecond = this.restSecond
)

fun WorkoutExerciseDto.toEntity(sessionId: String): WorkoutExerciseEntity = WorkoutExerciseEntity(
    sessionId = sessionId,
    exerciseId = this.exerciseId,
    order = this.order,
    ID = this.id,
    restSecond = this.restSecond,
    CREATED_AT = this.createdAt.time,
    UPDATED_AT = this.updatedAt?.time,
    DELETED_AT = this.deletedAt?.time,
    SYNC_STATUS = SyncStatus.SYNCED
)

// --- DE SETS ---

fun ExerciseSetDto.toDomain() = ExerciseSet(
    id = this.id,
    setNumber = this.setNumber,
    reps = this.reps,
    weight = this.weight,
    rpe = this.rpe,
    completed = this.completed ?: false
)

fun ExerciseSetEntity.toDomain() = ExerciseSet(
    id = this.ID,
    setNumber = this.setNumber,
    reps = this.reps,
    weight = this.weight,
    rpe = this.rpe,
    completed = this.completed
)

fun ExerciseSet.toEntity(
    workoutExerciseId: String,
    existingEntity: ExerciseSetEntity? = null
): ExerciseSetEntity {
    val now = System.currentTimeMillis()
    return ExerciseSetEntity(
        workoutExerciseId = workoutExerciseId,
        setNumber = this.setNumber,
        reps = this.reps,
        weight = this.weight,
        rpe = this.rpe,
        completed = this.completed,
        ID = this.id.ifBlank { existingEntity?.ID ?: UUID.randomUUID().toString() },
        CREATED_AT = existingEntity?.CREATED_AT ?: now,
        UPDATED_AT = now,
        DELETED_AT = null,
        SYNC_STATUS = SyncStatus.PENDING
    )
}

fun ExerciseSetEntity.toDto() = ExerciseSetDto(
    id = this.ID,
    createdAt = Date(this.CREATED_AT),
    updatedAt = this.UPDATED_AT?.let { Date(it) },
    deletedAt = this.DELETED_AT?.let { Date(it) },
    setNumber = this.setNumber,
    workoutExerciseId = workoutExerciseId,
    reps = this.reps,
    weight = this.weight,
    rpe = this.rpe,
    completed = this.completed
)
fun ExerciseSetDto.toEntity(workoutExerciseId: String): ExerciseSetEntity = ExerciseSetEntity(
    workoutExerciseId = workoutExerciseId,
    setNumber = this.setNumber,
    reps = this.reps,
    weight = this.weight,
    rpe = this.rpe,
    completed = this.completed ?: false,
    ID = this.id,
    CREATED_AT = this.createdAt.time,
    UPDATED_AT = this.updatedAt?.time,
    DELETED_AT = this.deletedAt?.time,
    SYNC_STATUS = SyncStatus.SYNCED
)

