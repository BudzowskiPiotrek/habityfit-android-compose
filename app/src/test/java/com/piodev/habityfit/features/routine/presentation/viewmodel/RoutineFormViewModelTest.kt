package com.piodev.habityfit.features.routine.presentation.viewmodel

import com.piodev.data.model.Exercise
import com.piodev.data.model.User
import com.piodev.habityfit.core.testing.MainDispatcherRule
import com.piodev.habityfit.features.auth.domain.repository.AuthRepository
import com.piodev.habityfit.features.exercises.domain.repository.ExerciseRepository
import com.piodev.habityfit.features.routine.domain.repository.RoutineRepository
import com.piodev.habityfit.features.routine.presentation.state.ExerciseConfigForm
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RoutineFormViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val routineRepository = mockk<RoutineRepository>(relaxed = true)
    private val exerciseRepository = mockk<ExerciseRepository>(relaxed = true)
    private val authRepository = mockk<AuthRepository>(relaxed = true)
    private val user = User(
        id = "user-1",
        email = "user@example.com",
        fullName = "Test User",
        sex = null,
        birthDate = null,
        height = null
    )

    private fun prepare() {
        every { authRepository.getCurrentUser() } returns flowOf(user)
        every { exerciseRepository.getExercises() } returns flowOf(emptyList())
    }

    private fun exercise(id: String, name: String) = Exercise(
        id = id,
        name = name,
        description = null,
        imageUrl = null,
        equipmentType = null,
        position = null
    )

    @Test
    fun `name and description are truncated`() = runTest(mainDispatcherRule.testDispatcher) {
        prepare()
        val viewModel = RoutineFormViewModel(routineRepository, exerciseRepository, authRepository)
        advanceUntilIdle()

        viewModel.onNameChange("a".repeat(30))
        viewModel.onDescriptionChange("b".repeat(250))

        assertEquals(25, viewModel.state.name.length)
        assertEquals(200, viewModel.state.description.length)
    }

    @Test
    fun `config form values are normalized`() = runTest(mainDispatcherRule.testDispatcher) {
        prepare()
        val viewModel = RoutineFormViewModel(routineRepository, exerciseRepository, authRepository)
        advanceUntilIdle()

        viewModel.onConfigFormChange(
            ExerciseConfigForm(sets = "999", reps = "999", rest = "1000", weight = "999")
        )

        assertEquals("500", viewModel.state.configForm.sets)
        assertEquals("500", viewModel.state.configForm.reps)
        assertEquals("900", viewModel.state.configForm.rest)
        assertEquals("600.0", viewModel.state.configForm.weight)
    }

    @Test
    fun `confirming exercises keeps order and removal reindexes`() = runTest(mainDispatcherRule.testDispatcher) {
        prepare()
        val viewModel = RoutineFormViewModel(routineRepository, exerciseRepository, authRepository)
        advanceUntilIdle()

        viewModel.onExerciseSelectedForConfig(exercise("ex-1", "Bench Press"))
        viewModel.confirmExercise(sets = 3, reps = 10, restSeconds = 90, targetWeight = 60.0)
        viewModel.onExerciseSelectedForConfig(exercise("ex-2", "Squat"))
        viewModel.confirmExercise(sets = 4, reps = 8, restSeconds = 120, targetWeight = 80.0)

        assertEquals(2, viewModel.state.selectedExercises.size)
        assertEquals(listOf(0, 1), viewModel.state.selectedExercises.map { it.order })

        viewModel.removeExercise("ex-1")

        assertEquals(1, viewModel.state.selectedExercises.size)
        assertEquals("ex-2", viewModel.state.selectedExercises.first().exerciseId)
        assertEquals(0, viewModel.state.selectedExercises.first().order)
    }
}
