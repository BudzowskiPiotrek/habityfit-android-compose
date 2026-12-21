package com.piodev.habityfit.features.workout.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Test

class SessionMuscleFocusClassifierTest {

    private val classifier = SessionMuscleFocusClassifier()

    @Test
    fun `leg with lumbar is lower body`() {
        assertEquals(
            SessionFocus.LOWER_BODY,
            classifier.classify(listOf("Cuádriceps", "Lumbar"))
        )
    }

    @Test
    fun `leg with forearms is lower body`() {
        assertEquals(
            SessionFocus.LOWER_BODY,
            classifier.classify(listOf("Glúteo", "Isquiotibiales", "Antebrazos"))
        )
    }

    @Test
    fun `upper with forearms is upper body`() {
        assertEquals(
            SessionFocus.UPPER_BODY,
            classifier.classify(listOf("Pectorales", "Antebrazos"))
        )
    }

    @Test
    fun `lower and upper is full body`() {
        assertEquals(
            SessionFocus.FULL_BODY,
            classifier.classify(listOf("Cuádriceps", "Pectorales"))
        )
    }

    @Test
    fun `only neutral groups is core`() {
        assertEquals(
            SessionFocus.CORE,
            classifier.classify(listOf("Abdominales", "Antebrazos"))
        )
    }

    @Test
    fun `unknown group is neutral and does not change classification`() {
        assertEquals(
            SessionFocus.LOWER_BODY,
            classifier.classify(listOf("Cuádriceps", "Grupo Nuevo"))
        )
        assertEquals(
            SessionFocus.CORE,
            classifier.classify(listOf("Grupo Nuevo"))
        )
    }

    @Test
    fun `no groups is cardio`() {
        assertEquals(SessionFocus.CARDIO, classifier.classify(emptyList()))
    }

    @Test
    fun `names are trimmed`() {
        assertEquals(
            SessionFocus.UPPER_BODY,
            classifier.classify(listOf("  Pectorales "))
        )
    }

    @Test
    fun `regions are mapped for known groups`() {
        assertEquals(MuscleRegion.LOWER, classifier.regionOf("Gastrocnemios"))
        assertEquals(MuscleRegion.UPPER, classifier.regionOf("Dorsal Ancho"))
        assertEquals(MuscleRegion.NEUTRAL, classifier.regionOf("Abdominales"))
        assertEquals(MuscleRegion.NEUTRAL, classifier.regionOf("Antebrazos"))
    }
}
