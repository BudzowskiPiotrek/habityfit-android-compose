package com.piodev.habityfit.features.record.data.mapper

import com.piodev.data.model.WorkoutSession
import com.piodev.habityfit.core.util.estimateOneRM
import com.piodev.habityfit.features.record.data.model.RecordExerciseStats

private data class LatestSessionBest(
    val date: Long,
    val estimatedOneRm: Double,
    val exerciseOrder: Int
)

fun List<WorkoutSession>.toRecordStatsByExercise(): Map<String, RecordExerciseStats> {
    val statsByExercise = mutableMapOf<String, RecordExerciseStats>()
    val latestBestByExercise = mutableMapOf<String, LatestSessionBest>()

    for (session in this) {
        for (workoutExercise in session.exercises) {
            var sessionBestRm = 0.0

            for (set in workoutExercise.sets) {
                val weight = set.weight ?: continue
                if (weight <= 0.0 || set.reps <= 0) continue

                val estimatedOneRm = estimateOneRM(weight, set.reps)
                if (estimatedOneRm > sessionBestRm) {
                    sessionBestRm = estimatedOneRm
                }

                val current = statsByExercise[workoutExercise.exerciseId]
                if (current == null || estimatedOneRm > current.estimatedOneRm) {
                    statsByExercise[workoutExercise.exerciseId] = RecordExerciseStats(
                        estimatedOneRm = estimatedOneRm,
                        weight = weight,
                        reps = set.reps,
                        exerciseOrder = workoutExercise.order
                    )
                }
            }

            if (sessionBestRm > 0.0) {
                val latest = latestBestByExercise[workoutExercise.exerciseId]
                if (latest == null || session.date >= latest.date) {
                    latestBestByExercise[workoutExercise.exerciseId] = LatestSessionBest(
                        date = session.date,
                        estimatedOneRm = sessionBestRm,
                        exerciseOrder = workoutExercise.order
                    )
                }
            }
        }
    }

    return statsByExercise.mapValues { (exerciseId, stats) ->
        val latest = latestBestByExercise[exerciseId]
        stats.copy(
            isIncreasing = latest == null || latest.estimatedOneRm >= stats.estimatedOneRm,
            latestOneRm = latest?.estimatedOneRm ?: stats.estimatedOneRm,
            lastExerciseOrder = latest?.exerciseOrder ?: stats.exerciseOrder
        )
    }
}
