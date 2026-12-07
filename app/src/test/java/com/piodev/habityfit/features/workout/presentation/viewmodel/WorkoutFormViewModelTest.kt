package com.piodev.habityfit.features.workout.presentation.viewmodel

import com.piodev.data.model.User
import com.piodev.habityfit.core.testing.MainDispatcherRule
import com.piodev.habityfit.features.auth.domain.repository.AuthRepository
import com.piodev.habityfit.features.routine.domain.repository.RoutineRepository
import com.piodev.habityfit.features.workout.domain.repository.WorkoutRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class WorkoutFormViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val workoutRepository = mockk<WorkoutRepository>(relaxed = true)
    private val routineRepository = mockk<RoutineRepository>(relaxed = true)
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
        every { routineRepository.getRoutines("user-1") } returns flowOf(emptyList())
    }

    @Test
    fun `duration only accepts digits and respects maximum`() = runTest(mainDispatcherRule.testDispatcher) {
        prepare()
        val viewModel = WorkoutFormViewModel(workoutRepository, routineRepository, authRepository)
        advanceUntilIdle()

        viewModel.onDurationChange("45")
        assertEquals("45", viewModel.state.durationMinutes)

        viewModel.onDurationChange("abc")
        assertEquals("45", viewModel.state.durationMinutes)

        viewModel.onDurationChange("999")
        assertEquals("300", viewModel.state.durationMinutes)
    }

    @Test
    fun `notes are truncated to maximum length`() = runTest(mainDispatcherRule.testDispatcher) {
        prepare()
        val viewModel = WorkoutFormViewModel(workoutRepository, routineRepository, authRepository)
        advanceUntilIdle()

        viewModel.onNotesChange("a".repeat(250))

        assertEquals(200, viewModel.state.notes.length)
    }

    @Test
    fun `title is truncated to maximum length`() = runTest(mainDispatcherRule.testDispatcher) {
        prepare()
        val viewModel = WorkoutFormViewModel(workoutRepository, routineRepository, authRepository)
        advanceUntilIdle()

        viewModel.onTitleChange("a".repeat(30))

        assertEquals(25, viewModel.state.title.length)
    }

    @Test
    fun `routine selection clears the search query`() = runTest(mainDispatcherRule.testDispatcher) {
        prepare()
        val viewModel = WorkoutFormViewModel(workoutRepository, routineRepository, authRepository)
        advanceUntilIdle()
        viewModel.onSearchQueryChange("push")
        advanceUntilIdle()

        viewModel.onRoutineSelected("routine-1", "Push")

        assertEquals("routine-1", viewModel.state.selectedRoutineId)
        assertEquals("Push", viewModel.state.selectedRoutineName)
        assertEquals("", viewModel.state.searchQuery)
    }

    @Test
    fun `load with null id keeps state`() = runTest(mainDispatcherRule.testDispatcher) {
        prepare()
        val viewModel = WorkoutFormViewModel(workoutRepository, routineRepository, authRepository)
        advanceUntilIdle()

        viewModel.loadWorkout(null)

        assertNull(viewModel.state.workoutId)
        assertEquals(false, viewModel.state.isLoading)
    }
}
