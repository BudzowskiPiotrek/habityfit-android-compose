package com.piodev.habityfit.features.feed.presentation.state

import com.piodev.data.model.FeedEvent

enum class FeedDayBlock {
    TODAY,
    YESTERDAY,
    EARLIER
}

data class FeedDaySection(
    val block: FeedDayBlock,
    val general: List<FeedEvent>,
    val startSessions: List<FeedEvent>,
    val newRecords: List<FeedEvent>,
    val challengeWins: List<FeedEvent>
) {
    val isEmpty: Boolean
        get() = general.isEmpty() &&
            startSessions.isEmpty() &&
            newRecords.isEmpty() &&
            challengeWins.isEmpty()
}

data class FeedState(
    val events: List<FeedEvent> = emptyList(),
    val sections: List<FeedDaySection> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
