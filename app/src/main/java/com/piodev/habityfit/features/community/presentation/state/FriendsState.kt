package com.piodev.habityfit.features.community.presentation.state

import com.piodev.habityfit.core.util.UiText
import com.piodev.habityfit.features.community.domain.model.UserRelations

data class FriendsState(
    val friends: List<UserRelations> = emptyList(),
    val pendingReceived: List<UserRelations> = emptyList(),
    val pendingSent: List<UserRelations> = emptyList(),
    val friendCodeInput: String = "",
    val friendCodeError: UiText? = null,

    val isLoading: Boolean = false,
    val error: UiText? = null,

    val currentUserId: String = ""
)
