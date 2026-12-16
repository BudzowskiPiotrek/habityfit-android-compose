package com.piodev.habityfit.features.feed.data.repository

import com.piodev.data.mapper.toDomain
import com.piodev.data.mapper.toEntity
import com.piodev.data.model.FeedEvent
import com.piodev.database.dao.FeedEventDao
import com.piodev.database.model.FeedEventType
import com.piodev.habityfit.core.config.LimitsConfig
import com.piodev.habityfit.features.auth.domain.repository.AuthRepository
import com.piodev.habityfit.features.feed.domain.repository.FeedRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class FeedRepositoryImpl @Inject constructor(
    private val feedEventDao: FeedEventDao,
    private val authRepository: AuthRepository
) : FeedRepository {

    override fun getFeedEvents(): Flow<List<FeedEvent>> {
        return authRepository.getCurrentUser().flatMapLatest { user ->
            feedEventDao.getVisibleFeedEventsWithUser(user?.id)
                .map { items ->
                    items.map { item ->
                        item.event.toDomain().copy(
                            userName = item.user?.fullName
                                ?.trim()
                                ?.substringBefore(' ')
                        )
                    }
                }
        }
    }

    override suspend fun createFeedEvent(
        userId: String,
        eventType: FeedEventType,
        customText: String?,
        exerciseId: String,
        metricValue: Double?
    ): Result<Unit> {
        return try {
            val event = FeedEvent(
                id = UUID.randomUUID().toString(),
                userId = userId,
                eventType = eventType,
                exerciseId = exerciseId,
                metricValue = metricValue,
                customText = customText
            )
            feedEventDao.insert(event.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun cleanOldFeedEvents() {
        feedEventDao.deleteOlderThan(threshold())
    }

    private fun threshold(): Long =
        System.currentTimeMillis() - TimeUnit.DAYS.toMillis(LimitsConfig.FEED_RETENTION_DAYS)
}