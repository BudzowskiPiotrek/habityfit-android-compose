package com.piodev.database.dao

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.piodev.database.AppDatabase
import com.piodev.database.entities.RecordGoalEntity
import com.piodev.database.entities.UserEntity
import com.piodev.database.model.RecordGoalType
import com.piodev.database.model.Sex
import com.piodev.database.model.SyncStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecordGoalDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var goalDao: RecordGoalDao

    private val now = 1_000L

    @Before
    fun setUp() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        goalDao = db.recordGoalDao()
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

    private fun goal(
        id: String,
        userId: String = "u1",
        exerciseId: String = "ex1",
        goalType: RecordGoalType = RecordGoalType.ONE_RM,
        targetValue: Double = 100.0,
        completedAt: Long? = null,
        deletedAt: Long? = null,
        updatedAt: Long? = null,
        syncStatus: SyncStatus = SyncStatus.SYNCED
    ) = RecordGoalEntity(
        ID = id,
        CREATED_AT = now,
        UPDATED_AT = updatedAt,
        DELETED_AT = deletedAt,
        SYNC_STATUS = syncStatus,
        userId = userId,
        exerciseId = exerciseId,
        goalType = goalType,
        targetValue = targetValue,
        targetWeight = if (goalType == RecordGoalType.REPS) 50.0 else null,
        deadline = null,
        completedAt = completedAt
    )

    @Test
    fun moreThanFiveGoalsForSameExerciseArePreserved() = runBlocking {
        val goals = (1..4).map { goal("active-$it") } +
            (1..4).map { goal("done-$it", completedAt = 2_000L + it) }

        goalDao.insertAll(goals)

        assertEquals(4, goalDao.getActiveGoalsByUser("u1").first().size)
        assertEquals(4, goalDao.getGoalHistoryByUser("u1").first().size)
        assertTrue((1..8).all { goalDao.getGoalById(
            if (it <= 4) "active-$it" else "done-${it - 4}"
        ) != null })
    }

    @Test
    fun activeAndHistoryQueriesFilterAndOrder() = runBlocking {
        goalDao.insertAll(
            listOf(
                goal("old-done", completedAt = 2_000L),
                goal("active", completedAt = null),
                goal("recent-done", completedAt = 3_000L),
                goal("deleted-done", completedAt = 4_000L, deletedAt = now),
                goal("deleted-active", completedAt = null, deletedAt = now)
            )
        )

        val activeIds = goalDao.getActiveGoalsByUser("u1").first().map { it.ID }
        val historyIds = goalDao.getGoalHistoryByUser("u1").first().map { it.ID }

        assertEquals(listOf("active"), activeIds)
        assertEquals(listOf("recent-done", "old-done"), historyIds)
    }

    @Test
    fun markCompletedKeepsRowAndGoalAndMarksPending() = runBlocking {
        goalDao.insert(goal("g1", targetValue = 120.5))

        goalDao.markCompleted("g1", completedAt = 5_000L, updatedAt = 6_000L)

        val row = goalDao.getGoalById("g1")
        assertNotNull(row)
        assertEquals(120.5, row!!.targetValue, 0.0)
        assertEquals(RecordGoalType.ONE_RM, row.goalType)
        assertEquals(5_000L, row.completedAt)
        assertEquals(6_000L, row.UPDATED_AT)
        assertEquals(SyncStatus.PENDING, row.SYNC_STATUS)
        assertEquals(1, goalDao.getGoalHistoryByUser("u1").first().size)
        assertNull(goalDao.getActiveGoalForExercise("u1", "ex1"))
    }

    @Test
    fun softDeleteHidesGoalWithoutAffectingOthers() = runBlocking {
        goalDao.insertAll(
            listOf(
                goal("active-1"),
                goal("active-2", exerciseId = "ex2"),
                goal("done", completedAt = 2_000L)
            )
        )

        goalDao.softDeleteById("active-1", deletedAt = 3_000L, updatedAt = 4_000L)

        val deleted = goalDao.getGoalById("active-1")
        assertEquals(3_000L, deleted!!.DELETED_AT)
        assertEquals(4_000L, deleted.UPDATED_AT)
        assertEquals(SyncStatus.PENDING, deleted.SYNC_STATUS)
        assertEquals(listOf("active-2"), goalDao.getActiveGoalsByUser("u1").first().map { it.ID })
        assertEquals(listOf("done"), goalDao.getGoalHistoryByUser("u1").first().map { it.ID })
    }

    @Test
    fun goalsAreIsolatedByUser() = runBlocking {
        goalDao.insertAll(
            listOf(
                goal("mine", userId = "u1"),
                goal("mine-done", userId = "u1", completedAt = 2_000L),
                goal("other", userId = "u2"),
                goal("other-done", userId = "u2", completedAt = 2_000L)
            )
        )

        assertEquals(listOf("mine"), goalDao.getActiveGoalsByUser("u1").first().map { it.ID })
        assertEquals(listOf("mine-done"), goalDao.getGoalHistoryByUser("u1").first().map { it.ID })
        assertNull(goalDao.getActiveGoalForExercise("u1", "missing"))
    }
}
