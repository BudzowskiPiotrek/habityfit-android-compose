package com.piodev.habityfit.features.auth.presentation.state

import com.piodev.habityfit.core.util.UiText

data class RegisterUiState(
    val email: String = "",
    val emailError: UiText? = null,

    val isLoading: Boolean = false,
    val error: UiText? = null,
    val isRegisterSuccess: Boolean = false
)