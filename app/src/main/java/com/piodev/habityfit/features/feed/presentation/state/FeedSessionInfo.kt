package com.piodev.habityfit.features.feed.presentation.state

import com.piodev.data.model.FeedEvent

data class FeedSessionInfo(
    val name: String?,
    val activity: String?,
    val sessionNumber: Int?,
    val createdAt: Long
)

fun parseSessionInfo(event: FeedEvent): FeedSessionInfo {
    val firstLine = event.customText.orEmpty()
        .lineSequence()
        .map { it.trim() }
        .firstOrNull { it.isNotEmpty() }
        .orEmpty()

    return FeedSessionInfo(
        name = event.userName?.takeIf { it.isNotBlank() },
        activity = firstLine.takeIf { it.isNotEmpty() },
        sessionNumber = event.metricValue?.toInt(),
        createdAt = event.createdAt
    )
}

fun feedDedupeKey(event: FeedEvent, dayStart: Long): String {
    val sessionNumber = parseSessionInfo(event).sessionNumber
    val sessionKey = sessionNumber?.toString() ?: event.id
    return "${event.eventType.name}|${event.userId}|$sessionKey|$dayStart"
}
