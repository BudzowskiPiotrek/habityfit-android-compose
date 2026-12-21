package com.piodev.habityfit.features.feed.presentation.state

import com.piodev.data.model.FeedEvent
import com.piodev.database.model.FeedEventType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class FeedSectionsBuilderTest {

    private val now = Calendar.getInstance().apply {
        set(2026, Calendar.DECEMBER, 16, 12, 0, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private fun timeAt(daysAgo: Int, hour: Int, minute: Int = 0): Long =
        Calendar.getInstance().apply {
            timeInMillis = now
            add(Calendar.DAY_OF_MONTH, -daysAgo)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    private fun event(
        id: String,
        type: FeedEventType,
        createdAt: Long,
        userId: String = "user-1",
        text: String? = "Tren Superior",
        userName: String? = "Ana",
        metricValue: Double? = null
    ) = FeedEvent(
        id = id,
        userId = userId,
        eventType = type,
        customText = text,
        createdAt = createdAt,
        userName = userName,
        metricValue = metricValue
    )

    @Test
    fun `empty list returns no sections`() {
        assertTrue(buildFeedSections(emptyList(), now).isEmpty())
    }

    @Test
    fun `events are split into today yesterday and earlier blocks`() {
        val events = listOf(
            event("1", FeedEventType.START_SESSION, timeAt(0, 10), userId = "u1"),
            event("2", FeedEventType.START_SESSION, timeAt(1, 10), userId = "u2"),
            event("3", FeedEventType.START_SESSION, timeAt(3, 10), userId = "u3")
        )

        val sections = buildFeedSections(events, now)

        assertEquals(
            listOf(FeedDayBlock.TODAY, FeedDayBlock.YESTERDAY, FeedDayBlock.EARLIER),
            sections.map { it.block }
        )
    }

    @Test
    fun `empty blocks are not shown`() {
        val events = listOf(
            event("1", FeedEventType.START_SESSION, timeAt(0, 10), userId = "u1")
        )

        val sections = buildFeedSections(events, now)

        assertEquals(1, sections.size)
        assertEquals(FeedDayBlock.TODAY, sections.first().block)
    }

    @Test
    fun `events are classified into their type lists ordered by recency`() {
        val events = listOf(
            event("1", FeedEventType.CHALLENGE_WIN, timeAt(0, 8), userId = "u4"),
            event("2", FeedEventType.NEW_RECORD, timeAt(0, 9), userId = "u3"),
            event("3", FeedEventType.GENERAL, timeAt(0, 10), userId = "u1", text = "Aviso"),
            event("4", FeedEventType.START_SESSION, timeAt(0, 11), userId = "u2"),
            event("5", FeedEventType.GENERAL, timeAt(0, 12), userId = "u1", text = "Aviso 2")
        )

        val section = buildFeedSections(events, now).single()

        assertEquals(listOf("5", "3"), section.general.map { it.id })
        assertEquals(listOf("4"), section.startSessions.map { it.id })
        assertEquals(listOf("2"), section.newRecords.map { it.id })
        assertEquals(listOf("1"), section.challengeWins.map { it.id })
    }

    @Test
    fun `start sessions group and dedupe by user session and day`() {
        val events = listOf(
            event("1", FeedEventType.START_SESSION, timeAt(0, 11), userId = "u1", metricValue = 1.0),
            event("2", FeedEventType.START_SESSION, timeAt(0, 10), userId = "u1", metricValue = 1.0),
            event("3", FeedEventType.START_SESSION, timeAt(0, 9), userId = "u2", metricValue = 1.0)
        )

        val section = buildFeedSections(events, now).single()

        assertEquals(listOf("1", "3"), section.startSessions.map { it.id })
    }

    @Test
    fun `dedupe is independent per event type`() {
        val events = listOf(
            event("1", FeedEventType.START_SESSION, timeAt(0, 11), userId = "u1", metricValue = 1.0),
            event("2", FeedEventType.NEW_RECORD, timeAt(0, 10), userId = "u1", metricValue = 1.0),
            event("3", FeedEventType.CHALLENGE_WIN, timeAt(0, 9), userId = "u1", metricValue = 1.0)
        )

        val section = buildFeedSections(events, now).single()

        assertEquals(listOf("1"), section.startSessions.map { it.id })
        assertEquals(listOf("2"), section.newRecords.map { it.id })
        assertEquals(listOf("3"), section.challengeWins.map { it.id })
    }

    @Test
    fun `structured session event takes activity and session from fields`() {
        val event = event(
            id = "1",
            type = FeedEventType.START_SESSION,
            createdAt = timeAt(0, 10),
            text = "Tren Superior",
            userName = "Eduardo",
            metricValue = 2.0
        )

        val info = parseSessionInfo(event)

        assertEquals("Eduardo", info.name)
        assertEquals("Tren Superior", info.activity)
        assertEquals(2, info.sessionNumber)
    }

    @Test
    fun `structured session events dedupe by user session and day`() {
        val events = listOf(
            event(
                id = "1",
                type = FeedEventType.START_SESSION,
                createdAt = timeAt(0, 11),
                userId = "u1",
                text = "Tren Inferior",
                metricValue = 3.0
            ),
            event(
                id = "2",
                type = FeedEventType.START_SESSION,
                createdAt = timeAt(0, 10),
                userId = "u1",
                text = "Tren Inferior",
                metricValue = 3.0
            )
        )

        val section = buildFeedSections(events, now).single()

        assertEquals(listOf("1"), section.startSessions.map { it.id })
    }

}
