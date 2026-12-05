package com.piodev.habityfit.features.workout.presentation.viewmodel

import com.piodev.data.model.ExerciseSet
import com.piodev.habityfit.core.testing.MainDispatcherRule
import com.piodev.habityfit.features.graphics.domain.repository.GraphicsRepository
import com.piodev.habityfit.features.workout.domain.repository.WorkoutRepository
import com.piodev.habityfit.features.workout.presentation.state.SetEvent
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class SetEditViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<WorkoutRepository>(relaxed = true)
    private val graphicsRepository = mockk<GraphicsRepository>(relaxed = true)
    private val set = ExerciseSet(
        id = "set-1",
        setNumber = 1,
        reps = 10,
        weight = 60.0,
        rpe = 8.0
    )

    private fun prepareSet(restSeconds: Int = 0) {
        every { repository.getSetsForExercise("we-1") } returns flowOf(listOf(set))
        coEvery { repository.getRestSecondsForExercise("we-1") } returns restSeconds
        coEvery { repository.getExerciseByWorkoutExerciseId("we-1") } returns null
    }

    @Test
    fun `weight reps and rpe are normalized`() = runTest(mainDispatcherRule.testDispatcher) {
        prepareSet()
        val viewModel = SetEditViewModel(repository, graphicsRepository)
        viewModel.loadSets("we-1")
        advanceUntilIdle()

        viewModel.onEvent(SetEvent.OnWeightChanged("set-1", "1500"))
        viewModel.onEvent(SetEvent.OnRepsChanged("set-1", "999"))
        viewModel.onEvent(SetEvent.OnRpeChanged("set-1", "11"))
        advanceUntilIdle()

        val updated = viewModel.setsState.value.first()
        assertEquals(600.0, updated.weight!!, 0.0)
        assertEquals(500, updated.reps)
        assertEquals(10.0, updated.rpe!!, 0.0)
    }

    @Test
    fun `empty weight and rpe are cleared`() = runTest(mainDispatcherRule.testDispatcher) {
        prepareSet()
        val viewModel = SetEditViewModel(repository, graphicsRepository)
        viewModel.loadSets("we-1")
        advanceUntilIdle()

        viewModel.onEvent(SetEvent.OnWeightChanged("set-1", ""))
        viewModel.onEvent(SetEvent.OnRpeChanged("set-1", ""))
        advanceUntilIdle()

        val updated = viewModel.setsState.value.first()
        assertNull(updated.weight)
        assertNull(updated.rpe)
    }

    @Test
    fun `invalid values are ignored`() = runTest(mainDispatcherRule.testDispatcher) {
        prepareSet()
        val viewModel = SetEditViewModel(repository, graphicsRepository)
        viewModel.loadSets("we-1")
        advanceUntilIdle()

        viewModel.onEvent(SetEvent.OnWeightChanged("set-1", "abc"))
        viewModel.onEvent(SetEvent.OnRepsChanged("set-1", "1a"))
        advanceUntilIdle()

        val updated = viewModel.setsState.value.first()
        assertEquals(60.0, updated.weight!!, 0.0)
        assertEquals(10, updated.reps)
    }

    @Test
    fun `completed toggles and persists`() = runTest(mainDispatcherRule.testDispatcher) {
        prepareSet()
        val viewModel = SetEditViewModel(repository, graphicsRepository)
        viewModel.loadSets("we-1")
        advanceUntilIdle()

        viewModel.onEvent(SetEvent.OnCompletedChanged("set-1", true))
        advanceUntilIdle()
        assertEquals(true, viewModel.setsState.value.first().completed)
        coVerify {
            repository.updateSet(
                "we-1",
                match { it.id == "set-1" && it.completed }
            )
        }

        viewModel.onEvent(SetEvent.OnCompletedChanged("set-1", false))
        advanceUntilIdle()
        assertEquals(false, viewModel.setsState.value.first().completed)
    }

    @Test
    fun `timer counts down to zero`() = runTest(mainDispatcherRule.testDispatcher) {
        prepareSet(restSeconds = 2)
        val viewModel = SetEditViewModel(repository, graphicsRepository)
        viewModel.loadSets("we-1")
        advanceUntilIdle()

        viewModel.onEvent(SetEvent.OnStartTimer("we-1"))
        advanceUntilIdle()

        assertEquals(0, viewModel.timerValue.value)
    }
}
