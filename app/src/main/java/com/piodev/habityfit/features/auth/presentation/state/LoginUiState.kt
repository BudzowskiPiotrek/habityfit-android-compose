package com.piodev.habityfit.features.auth.presentation.state

import com.piodev.habityfit.core.util.UiText

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val passwordRepeat: String = "",
    val fullName: String = "",

    val isLoading: Boolean = false,
    val error: UiText? = null,
    val isLoginSuccess: Boolean = false,

    val isInviteMode: Boolean = false,
    val inviteToken: String? = null,

    val passwordError: UiText? = null,
    val passwordRepeatError: UiText? = null,
    val fullNameError: UiText? = null,
    val emailError: UiText? = null
)