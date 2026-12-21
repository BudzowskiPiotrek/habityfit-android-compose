package com.piodev.habityfit.features.workout.presentation.viewmodel

import com.piodev.data.model.WorkoutSession
import com.piodev.data.repository.SyncRepository
import com.piodev.habityfit.core.testing.MainDispatcherRule
import com.piodev.habityfit.features.auth.domain.repository.AuthRepository
import com.piodev.habityfit.features.workout.domain.repository.WorkoutRepository
import com.piodev.network.dto.common.NetworkHelper
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class WorkoutViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<WorkoutRepository>(relaxed = true)
    private val authRepository = mockk<AuthRepository>(relaxed = true)
    private val syncRepository = mockk<SyncRepository>(relaxed = true)
    private val networkHelper = mockk<NetworkHelper>(relaxed = true)

    private val session = WorkoutSession(
        id = "session-1",
        date = System.currentTimeMillis() - 30 * 60_000L,
        durationMinutes = 0,
        notes = null,
        title = null
    )

    private fun createViewModel(): WorkoutViewModel {
        every { authRepository.getCurrentUser() } returns flowOf(null)
        coEvery { repository.getWorkoutById("session-1") } returns session
        return WorkoutViewModel(repository, authRepository, syncRepository, networkHelper)
    }

    @Test
    fun `with internet pushes pending changes after saving duration`() = runTest(mainDispatcherRule.testDispatcher) {
        every { networkHelper.hasInternet() } returns true
        val viewModel = createViewModel()

        viewModel.updateWorkoutDuration("session-1")
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.updateWorkoutDuration("session-1", any()) }
        coVerify(exactly = 1) { syncRepository.pushLocalChanges() }
    }

    @Test
    fun `without internet does not push and does not fail`() = runTest(mainDispatcherRule.testDispatcher) {
        every { networkHelper.hasInternet() } returns false
        val viewModel = createViewModel()

        viewModel.updateWorkoutDuration("session-1")
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.updateWorkoutDuration("session-1", any()) }
        coVerify(exactly = 0) { syncRepository.pushLocalChanges() }
    }

    @Test
    fun `push failure is swallowed and duration stays saved`() = runTest(mainDispatcherRule.testDispatcher) {
        every { networkHelper.hasInternet() } returns true
        coEvery { syncRepository.pushLocalChanges() } throws RuntimeException("network error")
        val viewModel = createViewModel()

        viewModel.updateWorkoutDuration("session-1")
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.updateWorkoutDuration("session-1", any()) }
        coVerify(exactly = 1) { syncRepository.pushLocalChanges() }
    }
}
