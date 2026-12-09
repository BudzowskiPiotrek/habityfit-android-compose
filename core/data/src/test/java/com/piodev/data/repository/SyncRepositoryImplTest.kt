package com.piodev.data.repository

import com.piodev.database.dao.BodyDao
import com.piodev.database.dao.ExerciseDao
import com.piodev.database.dao.ExerciseMuscleGroupDao
import com.piodev.database.dao.ExerciseSetDao
import com.piodev.database.dao.FeedEventDao
import com.piodev.database.dao.MuscleGroupDao
import com.piodev.database.dao.RoutineDao
import com.piodev.database.dao.RoutineExerciseDao
import com.piodev.database.dao.RoutineRequestDao
import com.piodev.database.dao.UserDao
import com.piodev.database.dao.UserInvitationDao
import com.piodev.database.dao.UserRelationDao
import com.piodev.database.dao.WorkoutDao
import com.piodev.database.dao.WorkoutExerciseDao
import com.piodev.database.entities.UserEntity
import com.piodev.database.model.SyncStatus
import com.piodev.network.api.FitnessApiService
import com.piodev.network.dto.common.SessionManager
import com.piodev.network.dto.response.ApiResponse
import com.piodev.network.dto.response.SyncErrorDetailDto
import com.piodev.network.dto.sync.SyncPayloadDto
import com.piodev.network.dto.sync.UserDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.util.Date

class SyncRepositoryImplTest {

    private val apiService = mockk<FitnessApiService>()
    private val userDao = mockk<UserDao>(relaxed = true)
    private val bodyDao = mockk<BodyDao>(relaxed = true)
    private val exerciseDao = mockk<ExerciseDao>(relaxed = true)
    private val routineDao = mockk<RoutineDao>(relaxed = true)
    private val workoutDao = mockk<WorkoutDao>(relaxed = true)
    private val routineExerciseDao = mockk<RoutineExerciseDao>(relaxed = true)
    private val workoutExerciseDao = mockk<WorkoutExerciseDao>(relaxed = true)
    private val exerciseSetDao = mockk<ExerciseSetDao>(relaxed = true)
    private val muscleGroupDao = mockk<MuscleGroupDao>(relaxed = true)
    private val exerciseMuscleGroupDao = mockk<ExerciseMuscleGroupDao>(relaxed = true)
    private val sessionManager = mockk<SessionManager>(relaxed = true)
    private val routineRequestDao = mockk<RoutineRequestDao>(relaxed = true)
    private val userRelationDao = mockk<UserRelationDao>(relaxed = true)
    private val userInvitationDao = mockk<UserInvitationDao>(relaxed = true)
    private val feedDao = mockk<FeedEventDao>(relaxed = true)

    private val repository = SyncRepositoryImpl(
        apiService = apiService,
        userDao = userDao,
        bodyDao = bodyDao,
        exerciseDao = exerciseDao,
        routineDao = routineDao,
        workoutDao = workoutDao,
        routineExerciseDao = routineExerciseDao,
        workoutExerciseDao = workoutExerciseDao,
        exerciseSetDao = exerciseSetDao,
        muscleGroupDao = muscleGroupDao,
        exerciseMuscleGroupDao = exerciseMuscleGroupDao,
        sessionManager = sessionManager,
        routineRequestDao = routineRequestDao,
        userRelationDao = userRelationDao,
        userInvitationDto = userInvitationDao,
        feedDao = feedDao
    )

    private fun stubEmptyPending() {
        coEvery { userDao.getPendingSync() } returns emptyList()
        coEvery { bodyDao.getPendingSync() } returns emptyList()
        coEvery { exerciseDao.getPendingSync() } returns emptyList()
        coEvery { routineDao.getPendingSync() } returns emptyList()
        coEvery { workoutDao.getPendingSync() } returns emptyList()
        coEvery { routineExerciseDao.getPendingSync() } returns emptyList()
        coEvery { workoutExerciseDao.getPendingSync() } returns emptyList()
        coEvery { exerciseSetDao.getPendingSync() } returns emptyList()
        coEvery { muscleGroupDao.getPendingSync() } returns emptyList()
        coEvery { exerciseMuscleGroupDao.getPendingSync() } returns emptyList()
        coEvery { routineRequestDao.getPendingSync() } returns emptyList()
        coEvery { userRelationDao.getPendingSync() } returns emptyList()
        coEvery { userInvitationDao.getPendingSync() } returns emptyList()
        coEvery { feedDao.getPendingSync() } returns emptyList()
    }

    private fun userEntity(id: String) = UserEntity(
        ID = id,
        CREATED_AT = 100L,
        UPDATED_AT = null,
        DELETED_AT = null,
        SYNC_STATUS = SyncStatus.PENDING,
        email = "$id@example.com",
        fullName = "User $id",
        sex = null,
        birthDate = null,
        height = null
    )

    private fun userDto(id: String) = UserDto(
        id = id,
        createdAt = Date(100L),
        updatedAt = null,
        deletedAt = null,
        email = "$id@example.com",
        fullName = "User $id",
        sex = null,
        birthDate = null,
        height = null,
        termsAcceptedAt = null
    )

    @Test
    fun `push without pending changes does not call the API`() = runTest {
        stubEmptyPending()

        val result = repository.pushLocalChanges()

        assertTrue(result.isSuccess)
        coVerify(exactly = 0) { apiService.uploadSyncData(any()) }
        coVerify(exactly = 0) { userDao.markAsSynced(any()) }
    }

    @Test
    fun `push sends pending users and marks only successful ids`() = runTest {
        stubEmptyPending()
        coEvery { userDao.getPendingSync() } returns listOf(userEntity("u1"), userEntity("u2"))
        coEvery { apiService.uploadSyncData(any()) } returns Response.success(
            ApiResponse(
                statusCode = 200,
                result = SyncErrorDetailDto(
                    itemIds = listOf("u1", "u2"),
                    success = listOf(true, false)
                )
            )
        )

        val result = repository.pushLocalChanges()

        assertTrue(result.isSuccess)
        coVerify {
            apiService.uploadSyncData(match { payload ->
                payload.users.map { it.id } == listOf("u1", "u2")
            })
        }
        coVerify { userDao.markAsSynced(listOf("u1")) }
    }

    @Test
    fun `push with no successful ids does not mark anything`() = runTest {
        stubEmptyPending()
        coEvery { userDao.getPendingSync() } returns listOf(userEntity("u1"))
        coEvery { apiService.uploadSyncData(any()) } returns Response.success(
            ApiResponse(
                statusCode = 200,
                result = SyncErrorDetailDto(
                    itemIds = listOf("u1"),
                    success = listOf(false)
                )
            )
        )

        val result = repository.pushLocalChanges()

        assertTrue(result.isSuccess)
        coVerify(exactly = 0) { userDao.markAsSynced(any()) }
    }

    @Test
    fun `push returns failure on non successful response`() = runTest {
        stubEmptyPending()
        coEvery { userDao.getPendingSync() } returns listOf(userEntity("u1"))
        val response = mockk<Response<ApiResponse<SyncErrorDetailDto>>>(relaxed = true)
        every { response.isSuccessful } returns false
        every { response.code() } returns 500
        coEvery { apiService.uploadSyncData(any()) } returns response

        val result = repository.pushLocalChanges()

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message.orEmpty().contains("500"))
        coVerify(exactly = 0) { userDao.markAsSynced(any()) }
    }

    @Test
    fun `pull without local user does not call the API`() = runTest {
        every { sessionManager.getUserId() } returns "user-1"
        coEvery { userDao.getUserById("user-1") } returns null

        val result = repository.pullRemoteChanges()

        assertTrue(result.isSuccess)
        coVerify(exactly = 0) { apiService.downloadSyncData(any()) }
        coVerify(exactly = 0) { userDao.updateLastSyncDate(any(), any()) }
    }

    @Test
    fun `pull saves token inserts users and updates last sync date`() = runTest {
        every { sessionManager.getUserId() } returns "user-1"
        coEvery { userDao.getUserById("user-1") } returns userEntity("user-1").copy(lastSyncDate = 123L)
        coEvery { apiService.downloadSyncData(any()) } returns Response.success(
            ApiResponse(
                statusCode = 200,
                result = SyncPayloadDto(
                    token = "new-token",
                    users = listOf(userDto("user-1"))
                )
            )
        )

        val result = repository.pullRemoteChanges()

        assertTrue(result.isSuccess)
        verify { sessionManager.saveToken("new-token") }
        coVerify {
            apiService.downloadSyncData(match { request ->
                request.userId == "user-1" && request.lastSync == Date(123L)
            })
        }
        coVerify { userDao.insertAll(any()) }
        coVerify { userDao.updateLastSyncDate("user-1", any()) }
    }

    @Test
    fun `pull returns failure on non successful response`() = runTest {
        every { sessionManager.getUserId() } returns "user-1"
        coEvery { userDao.getUserById("user-1") } returns userEntity("user-1")
        val response = mockk<Response<ApiResponse<SyncPayloadDto>>>(relaxed = true)
        every { response.isSuccessful } returns false
        every { response.code() } returns 500
        coEvery { apiService.downloadSyncData(any()) } returns response

        val result = repository.pullRemoteChanges()

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message.orEmpty().contains("500"))
        coVerify(exactly = 0) { userDao.updateLastSyncDate(any(), any()) }
    }

    @Test
    fun `syncAll fails when push fails and does not pull`() = runTest {
        stubEmptyPending()
        coEvery { userDao.getPendingSync() } returns listOf(userEntity("u1"))
        val response = mockk<Response<ApiResponse<SyncErrorDetailDto>>>(relaxed = true)
        every { response.isSuccessful } returns false
        every { response.code() } returns 500
        coEvery { apiService.uploadSyncData(any()) } returns response

        val result = repository.syncAll()

        assertTrue(result.isFailure)
        coVerify(exactly = 0) { apiService.downloadSyncData(any()) }
    }

    @Test
    fun `syncAll succeeds when push is empty and pull has no user`() = runTest {
        stubEmptyPending()
        every { sessionManager.getUserId() } returns "user-1"
        coEvery { userDao.getUserById("user-1") } returns null

        val result = repository.syncAll()

        assertTrue(result.isSuccess)
        coVerify { userDao.getPendingSync() }
        coVerify { userDao.getUserById("user-1") }
        assertFalse(result.isFailure)
        assertEquals(Unit, result.getOrNull())
    }

    @Test
    fun `hasPendingChanges is false when every dao is empty`() = runTest {
        stubEmptyPending()

        assertFalse(repository.hasPendingChanges())
    }

    @Test
    fun `hasPendingChanges is true when any dao has pending rows`() = runTest {
        stubEmptyPending()
        coEvery { exerciseSetDao.getPendingSync() } returns listOf(mockk(relaxed = true))

        assertTrue(repository.hasPendingChanges())
    }
}
