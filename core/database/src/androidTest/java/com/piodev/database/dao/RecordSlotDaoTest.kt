package com.piodev.database.dao

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.piodev.database.AppDatabase
import com.piodev.database.entities.RecordSlotEntity
import com.piodev.database.entities.UserEntity
import com.piodev.database.model.Sex
import com.piodev.database.model.SyncStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecordSlotDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var slotDao: RecordSlotDao

    private val now = 1_000L

    @Before
    fun setUp() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        slotDao = db.recordSlotDao()
        db.userDao().insert(user("u1"))
        db.userDao().insert(user("u2"))
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun user(id: String) = UserEntity(
        ID = id,
        CREATED_AT = now,
        UPDATED_AT = null,
        DELETED_AT = null,
        SYNC_STATUS = SyncStatus.SYNCED,
        email = "$id@test.com",
        fullName = "User $id",
        sex = Sex.MEN,
        birthDate = null,
        height = null
    )

    private fun slot(
        id: String,
        userId: String = "u1",
        slotIndex: Int,
        deletedAt: Long? = null,
        updatedAt: Long? = null,
        syncStatus: SyncStatus = SyncStatus.SYNCED
    ) = RecordSlotEntity(
        ID = id,
        CREATED_AT = now,
        UPDATED_AT = updatedAt,
        DELETED_AT = deletedAt,
        SYNC_STATUS = syncStatus,
        userId = userId,
        slotIndex = slotIndex,
        exerciseId = "ex-$id"
    )

    @Test
    fun activeSlotsAreOrderedBySlotIndex() = runBlocking {
        slotDao.insertAll(
            listOf(
                slot("s3", slotIndex = 2),
                slot("s1", slotIndex = 0),
                slot("deleted", slotIndex = 1, deletedAt = now)
            )
        )

        val ids = slotDao.getSlotsByUser("u1").first().map { it.ID }

        assertEquals(listOf("s1", "s3"), ids)
    }

    @Test
    fun softDeleteUpdatesFieldsAndHidesSlot() = runBlocking {
        slotDao.insert(slot("s1", slotIndex = 0))

        slotDao.softDeleteById("s1", deletedAt = 2_000L, updatedAt = 3_000L)

        val deleted = slotDao.getSlotById("s1")
        assertNotNull(deleted)
        assertEquals(2_000L, deleted!!.DELETED_AT)
        assertEquals(3_000L, deleted.UPDATED_AT)
        assertEquals(SyncStatus.PENDING, deleted.SYNC_STATUS)
        assertEquals(emptyList<RecordSlotEntity>(), slotDao.getSlotsByUser("u1").first())
    }

    @Test
    fun getSlotByUserAndIndexReturnsDeletedRowForRevival() = runBlocking {
        slotDao.insert(slot("s1", slotIndex = 0))
        slotDao.softDeleteById("s1", deletedAt = 2_000L, updatedAt = 2_000L)

        val row = slotDao.getSlotByUserAndIndex("u1", 0)

        assertNotNull(row)
        assertEquals("s1", row!!.ID)
        assertEquals(2_000L, row.DELETED_AT)
        assertNull(slotDao.getSlotByUserAndIndex("u1", 1))
    }

    @Test
    fun slotsAreIsolatedByUser() = runBlocking {
        slotDao.insertAll(
            listOf(
                slot("mine", userId = "u1", slotIndex = 0),
                slot("other", userId = "u2", slotIndex = 0)
            )
        )

        val ids = slotDao.getSlotsByUser("u1").first().map { it.ID }

        assertEquals(listOf("mine"), ids)
    }
}
