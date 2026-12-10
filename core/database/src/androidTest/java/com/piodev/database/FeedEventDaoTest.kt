package com.piodev.database

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.piodev.database.dao.FeedEventDao
import com.piodev.database.entities.FeedEventEntity
import com.piodev.database.model.FeedEventType
import com.piodev.database.model.SyncStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class FeedEventDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var feedDao: FeedEventDao

    private companion object {
        const val RETENTION_DAYS = 10L
    }

    private val now = System.currentTimeMillis()
    private val threshold = now - TimeUnit.DAYS.toMillis(RETENTION_DAYS)
    private val oldCreatedAt = threshold - TimeUnit.DAYS.toMillis(1)

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        feedDao = db.feedEventDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun event(
        id: String,
        createdAt: Long = now,
        deletedAt: Long? = null,
        syncStatus: SyncStatus = SyncStatus.SYNCED,
        userId: String = "other-user"
    ) = FeedEventEntity(
        ID = id,
        CREATED_AT = createdAt,
        UPDATED_AT = null,
        DELETED_AT = deletedAt,
        SYNC_STATUS = syncStatus,
        userId = userId,
        eventType = FeedEventType.GENERAL
    )

    @Test
    fun visibleEventsFilterDeletedAndCurrentUser() = runBlocking {
        feedDao.insertAll(
            listOf(
                event("visible"),
                event("deleted", deletedAt = now),
                event("mine", userId = "current-user")
            )
        )

        val ids = feedDao.getVisibleFeedEvents("current-user").first().map { it.ID }

        assertEquals(listOf("visible"), ids)
    }

    @Test
    fun visibleEventsWithoutCurrentUserReturnsAllUsers() = runBlocking {
        feedDao.insertAll(
            listOf(
                event("first", userId = "user-a"),
                event("second", userId = "user-b")
            )
        )

        val ids = feedDao.getVisibleFeedEvents(null).first().map { it.ID }.sorted()

        assertEquals(listOf("first", "second"), ids)
    }

    @Test
    fun cleanupDeletesAllOldEventsRegardlessOfSyncStatus() = runBlocking {
        feedDao.insertAll(
            listOf(
                event("old-synced", createdAt = oldCreatedAt, syncStatus = SyncStatus.SYNCED),
                event("old-pending", createdAt = oldCreatedAt, syncStatus = SyncStatus.PENDING),
                event("recent-synced", createdAt = now, syncStatus = SyncStatus.SYNCED)
            )
        )

        feedDao.deleteOlderThan(threshold)

        val ids = feedDao.getVisibleFeedEvents(null).first().map { it.ID }.sorted()

        assertEquals(listOf("recent-synced"), ids)
    }
}
