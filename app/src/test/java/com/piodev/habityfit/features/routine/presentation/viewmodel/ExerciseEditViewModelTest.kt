package com.piodev.habityfit.features.routine.presentation.viewmodel

import com.piodev.habityfit.features.routine.domain.repository.RoutineRepository
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ExerciseEditViewModelTest {

    private val routineRepository = mockk<RoutineRepository>(relaxed = true)

    private fun viewModel() = ExerciseEditViewModel(routineRepository)

    @Test
    fun `numeric inputs are normalized to configured limits`() {
        val viewModel = viewModel()

        viewModel.onSetsChange("9999")
        viewModel.onRepsChange("9999")
        viewModel.onRepsSecondChange("9999")
        viewModel.onTargetWeightChange("9999")

        assertEquals("500", viewModel.state.sets)
        assertEquals("500", viewModel.state.reps)
        assertEquals("900", viewModel.state.restSecond)
        assertEquals("600.0", viewModel.state.targetWeight)
    }

    @Test
    fun `non numeric inputs fall back to zero`() {
        val viewModel = viewModel()

        viewModel.onSetsChange("abc")
        viewModel.onTargetWeightChange("abc")

        assertEquals("0", viewModel.state.sets)
        assertEquals("0.0", viewModel.state.targetWeight)
    }

    @Test
    fun `update without exercise id does not start loading`() {
        val viewModel = viewModel()

        viewModel.updateFromMap(mapOf("sets" to "4", "reps" to "8"))

        assertEquals("4", viewModel.state.sets)
        assertEquals("8", viewModel.state.reps)
        assertFalse(viewModel.state.isLoading)
        assertFalse(viewModel.state.isSaved)
    }

    @Test
    fun `load with null id keeps state`() {
        val viewModel = viewModel()

        viewModel.loadExercise(null)

        assertEquals("", viewModel.state.exerciseId)
        assertFalse(viewModel.state.isLoading)
    }
}
