package com.piodev.habityfit.features.feed.presentation.state

import com.piodev.data.model.FeedEvent
import com.piodev.database.model.FeedEventType
import java.util.Calendar

private const val DAY_MILLIS = 86_400_000L

fun buildFeedSections(
    events: List<FeedEvent>,
    now: Long = System.currentTimeMillis()
): List<FeedDaySection> {
    val todayStart = dayStart(now)
    val sortedEvents = events.sortedByDescending { it.createdAt }

    val eventsByBlock = linkedMapOf<FeedDayBlock, MutableList<FeedEvent>>()
    sortedEvents.forEach { event ->
        val block = blockFor(event.createdAt, todayStart)
        eventsByBlock.getOrPut(block) { mutableListOf() }.add(event)
    }

    return listOf(FeedDayBlock.TODAY, FeedDayBlock.YESTERDAY, FeedDayBlock.EARLIER)
        .mapNotNull { block ->
            val blockEvents = eventsByBlock[block] ?: return@mapNotNull null
            val section = buildSection(block, blockEvents, todayStart)
            if (section.isEmpty) null else section
        }
}

private fun buildSection(
    block: FeedDayBlock,
    events: List<FeedEvent>,
    dayStart: Long
): FeedDaySection {
    val groupedSeenKeys = mutableSetOf<String>()

    fun grouped(type: FeedEventType): List<FeedEvent> = events
        .filter { it.eventType == type }
        .filter { groupedSeenKeys.add(feedDedupeKey(it, dayStart)) }

    return FeedDaySection(
        block = block,
        general = events.filter { it.eventType == FeedEventType.GENERAL },
        startSessions = grouped(FeedEventType.START_SESSION),
        newRecords = grouped(FeedEventType.NEW_RECORD),
        challengeWins = grouped(FeedEventType.CHALLENGE_WIN)
    )
}

private fun blockFor(createdAt: Long, todayStart: Long): FeedDayBlock {
    val diffDays = ((todayStart - dayStart(createdAt)) / DAY_MILLIS).toInt()
    return when {
        diffDays <= 0 -> FeedDayBlock.TODAY
        diffDays == 1 -> FeedDayBlock.YESTERDAY
        else -> FeedDayBlock.EARLIER
    }
}

private fun dayStart(timeMillis: Long): Long = Calendar.getInstance().apply {
    this.timeInMillis = timeMillis
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis
