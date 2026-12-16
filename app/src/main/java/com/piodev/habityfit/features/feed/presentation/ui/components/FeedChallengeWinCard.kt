package com.piodev.habityfit.features.feed.presentation.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.piodev.database.model.FeedEventType

@Composable
fun FeedChallengeWinCard(
    modifier: Modifier = Modifier
) {
    FeedCardScaffold(
        eventType = FeedEventType.CHALLENGE_WIN,
        modifier = modifier
    )
}
