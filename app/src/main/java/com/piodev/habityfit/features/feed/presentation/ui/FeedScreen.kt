package com.piodev.habityfit.features.feed.presentation.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.piodev.habityfit.R
import com.piodev.habityfit.features.feed.presentation.state.FeedDayBlock
import com.piodev.habityfit.features.feed.presentation.ui.components.FeedChallengeWinCard
import com.piodev.habityfit.features.feed.presentation.ui.components.FeedGeneralCard
import com.piodev.habityfit.features.feed.presentation.ui.components.FeedNewRecordCard
import com.piodev.habityfit.features.feed.presentation.ui.components.FeedSessionCard
import com.piodev.habityfit.features.feed.presentation.ui.components.FeedHeader
import com.piodev.habityfit.features.feed.presentation.viewmodel.FeedViewModel

private fun FeedDayBlock.titleRes(): Int = when (this) {
    FeedDayBlock.TODAY -> R.string.feed_block_today
    FeedDayBlock.YESTERDAY -> R.string.feed_block_yesterday
    FeedDayBlock.EARLIER -> R.string.feed_block_earlier
}

@Composable
fun FeedScreen(
    viewModel: FeedViewModel = hiltViewModel()
) {
    val state = viewModel.state
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp)
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            item {
                FeedHeader()
            }
            if (state.events.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillParentMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(stringResource(R.string.feed_no_data_text))
                    }
                }
            } else {
                state.sections.forEach { section ->
                    val blockKey = section.block.name

                    item(key = "section_$blockKey") {
                        Text(
                            text = stringResource(section.block.titleRes()),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                        )
                    }
                    items(section.general, key = { "general_${it.id}" }) { event ->
                        FeedGeneralCard(event = event)
                    }
                    if (section.startSessions.isNotEmpty()) {
                        item(key = "start_session_$blockKey") {
                            FeedSessionCard(
                                block = section.block,
                                events = section.startSessions
                            )
                        }
                    }
                    if (section.newRecords.isNotEmpty()) {
                        item(key = "new_record_$blockKey") {
                            FeedNewRecordCard()
                        }
                    }
                    if (section.challengeWins.isNotEmpty()) {
                        item(key = "challenge_win_$blockKey") {
                            FeedChallengeWinCard()
                        }
                    }
                }
            }
        }
    }
}