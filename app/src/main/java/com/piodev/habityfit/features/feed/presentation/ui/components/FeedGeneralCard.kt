package com.piodev.habityfit.features.feed.presentation.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.piodev.data.model.FeedEvent
import com.piodev.habityfit.R

@Composable
fun FeedGeneralCard(
    event: FeedEvent,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            FeedImage(eventType = event.eventType)
            FeedGeneralMessage(event = event)
        }
    }
}

@Composable
private fun FeedGeneralMessage(event: FeedEvent) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        val text = event.customText ?: ""
        val urlRegex = Regex("""https?://\S+""")
        val match = urlRegex.find(text)

        if (match != null) {
            val annotated = buildAnnotatedString {
                append(text.substring(0, match.range.first))
                pushLink(
                    LinkAnnotation.Url(
                        match.value,
                        TextLinkStyles(
                            style = SpanStyle(
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                textDecoration = TextDecoration.Underline
                            )
                        )
                    )
                )
                append(stringResource(R.string.feed_card_link_text))
                pop()
                append(text.substring(match.range.last + 1))
            }
            Text(
                text = annotated,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Justify
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Justify
            )
        }
    }
}
