package com.piodev.habityfit.features.rm.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RMCalculateUseCaseTest {

    private val useCase = RMCalculateUseCase()

    @Test
    fun testCalculateInvalidInputs() {
        assertTrue(useCase(0.0, 10).isEmpty())
        assertTrue(useCase(100.0, 0).isEmpty())
        assertTrue(useCase(1000.0, 5).isEmpty()) // weight > MAX_ALLOWED_WEIGHT (999.0)
        assertTrue(useCase(100.0, 15).isEmpty()) // reps > MAX_ALLOWED_REPS (14)
    }

    @Test
    fun testCalculateValidInputs() {
        val results = useCase(100.0, 5)
        assertTrue(results.isNotEmpty())
        assertEquals(10, results.size) // repSubsets has 10 items
        assertEquals(5, results.first { it.reps == 5 }.reps)
        assertEquals(20, results.last().reps)
    }
}
