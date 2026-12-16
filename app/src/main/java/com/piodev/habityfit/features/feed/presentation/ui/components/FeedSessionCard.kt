package com.piodev.habityfit.features.feed.presentation.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.piodev.data.model.FeedEvent
import com.piodev.database.model.FeedEventType
import com.piodev.habityfit.R
import com.piodev.habityfit.core.config.LimitsConfig
import com.piodev.habityfit.features.feed.presentation.state.FeedDayBlock

@Composable
private fun startSessionTitle(block: FeedDayBlock, peopleCount: Int): String = when (block) {
    FeedDayBlock.TODAY -> stringResource(R.string.feed_group_title_today, peopleCount)
    FeedDayBlock.YESTERDAY -> stringResource(R.string.feed_group_title_yesterday, peopleCount)
    FeedDayBlock.EARLIER -> stringResource(R.string.feed_group_title_earlier, peopleCount)
}

@Composable
fun FeedSessionCard(
    block: FeedDayBlock,
    events: List<FeedEvent>,
    modifier: Modifier = Modifier
) {
    if (events.isEmpty()) return

    var expanded by rememberSaveable(events.first().id) { mutableStateOf(false) }
    val peopleCount = remember(events) { events.map { it.userId }.distinct().size }
    val maxVisibleRows = LimitsConfig.FEED_MAX_VISIBLE_ROWS
    val visibleEvents = if (expanded) events else events.take(maxVisibleRows)
    val hiddenCount = events.size - maxVisibleRows

    FeedCardScaffold(
        eventType = FeedEventType.START_SESSION,
        modifier = modifier
    ) {
        Text(
            text = startSessionTitle(block, peopleCount),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )
        visibleEvents.forEach { event ->
            FeedSessionRow(event = event)
        }
        if (hiddenCount > 0) {
            Text(
                text = if (expanded) {
                    stringResource(R.string.feed_group_show_less)
                } else {
                    stringResource(R.string.feed_group_show_more, hiddenCount)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(vertical = 10.dp)
            )
        }
    }
}
