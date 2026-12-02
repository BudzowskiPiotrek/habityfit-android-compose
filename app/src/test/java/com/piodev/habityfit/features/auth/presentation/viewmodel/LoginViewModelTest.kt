package com.piodev.habityfit.features.auth.presentation.viewmodel

import com.piodev.data.model.User
import com.piodev.habityfit.core.testing.MainDispatcherRule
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

class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val authRepository = mockk<AuthRepository>(relaxed = true)

    @Test
    fun `email change validates format`() {
        val viewModel = LoginViewModel(authRepository)

        viewModel.onEmailChange("invalid-email")
        assertEquals("Formato de email incorrecto", viewModel.uiState.value.emailError)

        viewModel.onEmailChange("user@example.com")
        assertEquals("user@example.com", viewModel.uiState.value.email)
        assertNull(viewModel.uiState.value.emailError)
    }

    @Test
    fun `password change enforces length uppercase digit and quotes`() {
        val viewModel = LoginViewModel(authRepository)

        viewModel.onPasswordChange("short1A")
        assertEquals("Mínimo 12 caracteres", viewModel.uiState.value.passwordError)

        viewModel.onPasswordChange("alllowercasepassword1")
        assertEquals("Debe contener al menos una mayúscula", viewModel.uiState.value.passwordError)

        viewModel.onPasswordChange("NoDigitsPassword")
        assertEquals("Debe contener al menos un número", viewModel.uiState.value.passwordError)

        viewModel.onPasswordChange("ValidPassword1'")
        assertEquals("No se permiten comillas", viewModel.uiState.value.passwordError)

        viewModel.onPasswordChange("ValidPassword123")
        assertNull(viewModel.uiState.value.passwordError)
    }

    @Test
    fun `password repeat reports mismatch`() {
        val viewModel = LoginViewModel(authRepository)

        viewModel.onPasswordChange("ValidPassword123")
        viewModel.onPasswordRepeatChange("DifferentPassword1")

        assertEquals(
            "Las contraseñas no coinciden",
            viewModel.uiState.value.passwordRepeatError
        )

        viewModel.onPasswordRepeatChange("ValidPassword123")
        assertNull(viewModel.uiState.value.passwordRepeatError)
    }

    @Test
    fun `login with blank credentials does not call repository`() {
        val viewModel = LoginViewModel(authRepository)

        viewModel.login()

        assertEquals("Email y contraseña requeridos", viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `login success updates state`() = runTest(mainDispatcherRule.testDispatcher) {
        val user = User(
            id = "user-1",
            email = "user@example.com",
            fullName = "Test User",
            sex = null,
            birthDate = null,
            height = null
        )
        coEvery { authRepository.login(any(), any()) } returns Result.success(user)
        val viewModel = LoginViewModel(authRepository)
        viewModel.onEmailChange("user@example.com")
        viewModel.onPasswordChange("ValidPassword123")

        viewModel.login()
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.isLoginSuccess)
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun `login failure exposes repository message`() = runTest(mainDispatcherRule.testDispatcher) {
        coEvery { authRepository.login(any(), any()) } returns Result.failure(Exception("Credenciales inválidas"))
        val viewModel = LoginViewModel(authRepository)
        viewModel.onEmailChange("user@example.com")
        viewModel.onPasswordChange("ValidPassword123")

        viewModel.login()
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertFalse(viewModel.uiState.value.isLoginSuccess)
        assertEquals("Credenciales inválidas", viewModel.uiState.value.error)
    }
}
