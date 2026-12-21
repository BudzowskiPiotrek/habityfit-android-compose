package com.piodev.habityfit.features.workout.domain.usecase

enum class MuscleRegion {
    LOWER,
    UPPER,
    NEUTRAL
}

enum class SessionFocus {
    FULL_BODY,
    LOWER_BODY,
    UPPER_BODY,
    CORE,
    CARDIO
}

class SessionMuscleFocusClassifier {

    fun classify(muscleGroupNames: List<String>): SessionFocus {
        var hasLower = false
        var hasUpper = false
        var hasNeutral = false

        muscleGroupNames.forEach { name ->
            when (regionOf(name)) {
                MuscleRegion.LOWER -> hasLower = true
                MuscleRegion.UPPER -> hasUpper = true
                MuscleRegion.NEUTRAL -> hasNeutral = true
            }
        }

        return when {
            hasLower && hasUpper -> SessionFocus.FULL_BODY
            hasLower -> SessionFocus.LOWER_BODY
            hasUpper -> SessionFocus.UPPER_BODY
            hasNeutral -> SessionFocus.CORE
            else -> SessionFocus.CARDIO
        }
    }

    fun regionOf(name: String): MuscleRegion = when (name.trim()) {
        "Glúteo",
        "Aductores",
        "Cuádriceps",
        "Isquiotibiales",
        "Gastrocnemios" -> MuscleRegion.LOWER

        "Pectorales",
        "Dorsal Ancho",
        "Deltoides Anterior",
        "Deltoides Lateral",
        "Deltoides Posterior",
        "Deltoides Anterolateral",
        "Trapecio",
        "Bíceps Braquial",
        "Tríceps Braquial",
        "Músculos del Cuello" -> MuscleRegion.UPPER

        else -> MuscleRegion.NEUTRAL
    }
}
