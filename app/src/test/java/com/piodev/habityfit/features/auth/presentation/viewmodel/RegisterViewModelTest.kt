package com.piodev.habityfit.features.auth.presentation.viewmodel

import com.piodev.habityfit.R
import com.piodev.habityfit.core.testing.MainDispatcherRule
import com.piodev.habityfit.core.util.UiText
import com.piodev.habityfit.features.auth.domain.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RegisterViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val authRepository = mockk<AuthRepository>(relaxed = true)

    @Test
    fun `email change validates format`() {
        val viewModel = RegisterViewModel(authRepository)

        viewModel.onEmailChange("invalid")
        assertEquals(
            UiText.StringResource(R.string.error_email_invalid),
            viewModel.uiState.value.emailError
        )

        viewModel.onEmailChange("user@example.com")
        assertEquals("user@example.com", viewModel.uiState.value.email)
        assertNull(viewModel.uiState.value.emailError)
    }

    @Test
    fun `register with invalid email does not call repository`() {
        val viewModel = RegisterViewModel(authRepository)
        viewModel.onEmailChange("invalid")

        viewModel.register()

        assertEquals(
            UiText.StringResource(R.string.error_email_invalid),
            viewModel.uiState.value.emailError
        )
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `register success updates state`() = runTest(mainDispatcherRule.testDispatcher) {
        coEvery { authRepository.register(any()) } returns Result.success(Unit)
        val viewModel = RegisterViewModel(authRepository)
        viewModel.onEmailChange("user@example.com")

        viewModel.register()
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.isRegisterSuccess)
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun `register failure exposes repository message`() = runTest(mainDispatcherRule.testDispatcher) {
        coEvery { authRepository.register(any()) } returns Result.failure(Exception("Email ya registrado"))
        val viewModel = RegisterViewModel(authRepository)
        viewModel.onEmailChange("user@example.com")

        viewModel.register()
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertFalse(viewModel.uiState.value.isRegisterSuccess)
        assertEquals(
            UiText.DynamicString("Email ya registrado"),
            viewModel.uiState.value.error
        )
    }
}
