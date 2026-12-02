package com.piodev.habityfit.features.measurements.presentation.viewmodel

import com.piodev.habityfit.core.testing.MainDispatcherRule
import com.piodev.habityfit.features.auth.domain.repository.AuthRepository
import com.piodev.habityfit.features.measurements.domain.repository.MeasurementsRepository
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MeasurementsFormViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<MeasurementsRepository>(relaxed = true)
    private val authRepository = mockk<AuthRepository>(relaxed = true)

    private fun viewModel() = MeasurementsFormViewModel(repository, authRepository)

    @Test
    fun `weight is normalized to maximum`() {
        val viewModel = viewModel()

        viewModel.onWeightChange("1000")
        assertEquals("999.0", viewModel.state.weight)

        viewModel.onWeightChange("abc")
        assertEquals("0.0", viewModel.state.weight)
    }

    @Test
    fun `muscle fat and water are normalized`() {
        val viewModel = viewModel()

        viewModel.onMuscleChange("1000")
        viewModel.onFatChange("1000")
        viewModel.onWaterChange("1000")

        assertEquals("999.0", viewModel.state.muscleMass)
        assertEquals("999.0", viewModel.state.fatMass)
        assertEquals("999.0", viewModel.state.bodyWater)
    }

    @Test
    fun `blank values stay blank`() {
        val viewModel = viewModel()

        viewModel.onWeightChange("")
        viewModel.onMuscleChange("")

        assertEquals("", viewModel.state.weight)
        assertEquals("", viewModel.state.muscleMass)
    }

    @Test
    fun `save without weight does not change loading state`() {
        val viewModel = viewModel()

        viewModel.saveBodyData()

        assertEquals("", viewModel.state.weight)
        assertEquals(false, viewModel.state.isLoading)
        assertEquals(false, viewModel.state.isSaved)
    }
}
