package com.piodev.habityfit.features.auth.data.repository

import com.piodev.data.repository.SyncRepository
import com.piodev.database.AppDatabase
import com.piodev.database.dao.UserDao
import com.piodev.network.api.FitnessApiService
import com.piodev.network.dto.common.SessionManager
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthRepositoryImplTest {

    private val apiService = mockk<FitnessApiService>()
    private val sessionManager = mockk<SessionManager>(relaxed = true)
    private val userDao = mockk<UserDao>(relaxed = true)
    private val sync = mockk<SyncRepository>()
    private val db = mockk<AppDatabase>(relaxed = true)

    private val repository = AuthRepositoryImpl(
        authApiService = apiService,
        sessionManager = sessionManager,
        userDao = userDao,
        sync = sync,
        db = db
    )

    @Test
    fun `logout clears data when push succeeds and nothing is pending`() = runTest {
        coEvery { sync.pushLocalChanges() } returns Result.success(Unit)
        coEvery { sync.hasPendingChanges() } returns false

        val result = repository.logout()

        assertTrue(result.isSuccess)
        coVerify { db.clearAllTables() }
        verify { sessionManager.clear() }
    }

    @Test
    fun `logout keeps data when push fails`() = runTest {
        coEvery { sync.pushLocalChanges() } returns Result.failure(Exception("offline"))

        val result = repository.logout()

        assertTrue(result.isFailure)
        coVerify(exactly = 0) { db.clearAllTables() }
        verify(exactly = 0) { sessionManager.clear() }
    }

    @Test
    fun `logout keeps data when pending changes remain after push`() = runTest {
        coEvery { sync.pushLocalChanges() } returns Result.success(Unit)
        coEvery { sync.hasPendingChanges() } returns true

        val result = repository.logout()

        assertTrue(result.isFailure)
        coVerify(exactly = 0) { db.clearAllTables() }
        verify(exactly = 0) { sessionManager.clear() }
    }

    @Test
    fun `forceLogout clears data without syncing`() = runTest {
        repository.forceLogout()

        coVerify(exactly = 0) { sync.pushLocalChanges() }
        coVerify { db.clearAllTables() }
        verify { sessionManager.clear() }
    }
}
