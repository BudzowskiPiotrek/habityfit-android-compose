package com.piodev.habityfit.features.record.data.model

data class RecordExerciseStats(
    val estimatedOneRm: Double,
    val weight: Double,
    val reps: Int,
    val exerciseOrder: Int,
    val lastExerciseOrder: Int = exerciseOrder,
    val isIncreasing: Boolean = true,
    val latestOneRm: Double = estimatedOneRm
)
