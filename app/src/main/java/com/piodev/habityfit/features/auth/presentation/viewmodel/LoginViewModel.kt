package com.piodev.habityfit.features.auth.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.piodev.habityfit.R
import com.piodev.habityfit.core.config.LimitsConfig.EMAIL_REGEX
import com.piodev.habityfit.core.util.UiText
import com.piodev.habityfit.core.util.toUiText
import com.piodev.habityfit.core.config.LimitsConfig.MAX_PASSWORD_LENGTH
import com.piodev.habityfit.core.config.LimitsConfig.MIN_PASSWORD_LENGTH
import com.piodev.habityfit.features.auth.domain.repository.AuthRepository
import com.piodev.habityfit.features.auth.presentation.state.LoginUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    ////////////////////////////////////////////////////////////////////////////////////////////////
    // INIT, ESTADO Y EVENTOS DE FORMULARIO
    ////////////////////////////////////////////////////////////////////////////////////////////////
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState

    fun initWithToken(token: String) {
        _uiState.update { it.copy(inviteToken = token, isInviteMode = true) }
    }

    fun onPasswordChange(password: String) {
        val error = validatePassword(password)
        _uiState.update { it.copy(password = password, error = null, passwordError = error) }
    }

    fun onPasswordRepeatChange(v: String) {
        val error = if (v != _uiState.value.password) {
            UiText.StringResource(R.string.error_passwords_mismatch)
        } else null
        _uiState.update { it.copy(passwordRepeat = v, error = null, passwordRepeatError = error) }
    }

    fun onFullNameChange(v: String) {
        val error = if (v.isBlank()) UiText.StringResource(R.string.error_name_empty) else null
        _uiState.update { it.copy(fullName = v, error = null, fullNameError = error) }
    }

    fun onEmailChange(email: String) {
        val error =
            if (email.isNotBlank() && !EMAIL_REGEX.matches(email)) {
                UiText.StringResource(R.string.error_email_invalid)
            } else null
        _uiState.update { it.copy(email = email, error = null, emailError = error) }
    }


    ////////////////////////////////////////////////////////////////////////////////////////////////
    // LOGICA DE LOGIN
    ////////////////////////////////////////////////////////////////////////////////////////////////
    fun login() {
        val currentState = _uiState.value
        if (currentState.email.isBlank() || currentState.password.isBlank()) {
            _uiState.update {
                it.copy(error = UiText.StringResource(R.string.error_email_password_required))
            }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, error = null, isLoginSuccess = false)
            }
            val result = authRepository.login(
                currentState.email,
                currentState.password
            )
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoginSuccess = true
                        )
                    }
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = e.toUiText()
                        )
                    }
                }
            )
        }
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // LOGICA DE INVITACION
    ////////////////////////////////////////////////////////////////////////////////////////////////
    fun acceptInvite() {
        val s = _uiState.value
        val nameError = if (s.fullName.isBlank()) {
            UiText.StringResource(R.string.error_name_empty)
        } else null
        val passError = validatePassword(s.password)
        val repeatError = if (s.password != s.passwordRepeat) {
            UiText.StringResource(R.string.error_passwords_mismatch)
        } else null

        if (nameError != null || passError != null || repeatError != null) {
            _uiState.update {
                it.copy(
                    fullNameError = nameError,
                    passwordError = passError,
                    passwordRepeatError = repeatError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = authRepository.accept(s.inviteToken ?: "", s.fullName, s.password)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoginSuccess = true
                        )
                    }
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = e.toUiText()
                        )
                    }
                }
            )
        }
    }

    private fun validatePassword(password: String): UiText? {
        return when {
            password.length < MIN_PASSWORD_LENGTH -> UiText.StringResource(
                R.string.error_password_min,
                listOf(MIN_PASSWORD_LENGTH)
            )
            password.length > MAX_PASSWORD_LENGTH -> UiText.StringResource(
                R.string.error_password_max,
                listOf(MAX_PASSWORD_LENGTH)
            )

            !password.any { it.isUpperCase() } ->
                UiText.StringResource(R.string.error_password_uppercase)

            !password.any { it.isDigit() } ->
                UiText.StringResource(R.string.error_password_digit)

            password.contains("'") || password.contains("\"") ->
                UiText.StringResource(R.string.error_password_quotes)
            else -> null
        }
    }
}