package com.piodev.habityfit.features.feed.presentation.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.piodev.database.model.FeedEventType

@Composable
fun FeedNewRecordCard(
    modifier: Modifier = Modifier
) {
    FeedCardScaffold(
        eventType = FeedEventType.NEW_RECORD,
        modifier = modifier
    )
}
