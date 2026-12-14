package com.piodev.habityfit.features.informe.data.repository

import com.piodev.database.dao.InformeDao
import com.piodev.habityfit.features.informe.domain.model.InformePeriod
import com.piodev.habityfit.features.informe.domain.model.InformeSummary
import com.piodev.habityfit.features.informe.domain.model.MuscleGroupStat
import com.piodev.habityfit.features.informe.domain.repository.InformeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.Calendar
import javax.inject.Inject

class InformeRepositoryImpl @Inject constructor(
    private val dao: InformeDao
) : InformeRepository {

    override fun getInforme(userId: String, period: InformePeriod): Flow<InformeSummary> {
        val startDate = calculateStartDate(period)

        return combine(
            dao.getSessionStats(userId, startDate),
            dao.getSetStats(userId, startDate),
            dao.getMuscleGroupStats(userId, startDate)
        ) { sessionStats, setStats, muscleGroups ->
            InformeSummary(
                totalWorkouts = sessionStats.totalWorkouts,
                totalDurationMinutes = sessionStats.totalDuration,
                totalVolume = setStats.totalVolume,
                totalSets = setStats.totalSets,
                weeksInPeriod = calculateElapsedWeeks(startDate),
                muscleGroupStats = muscleGroups.map {
                    MuscleGroupStat(
                        muscleGroupId = it.muscleGroupId,
                        muscleGroupName = it.muscleGroupName,
                        totalVolume = it.totalVolume,
                        totalSets = it.totalSets,
                        minSets = it.minSets,
                        maxSets = it.maxSets
                    )
                }
            )
        }
    }

    private fun calculateElapsedWeeks(startDate: Long): Double {
        val millisPerWeek = 7L * 24 * 60 * 60 * 1000
        val elapsedMillis = System.currentTimeMillis() - startDate
        return (elapsedMillis.toDouble() / millisPerWeek).coerceAtLeast(1.0)
    }

    private fun calculateStartDate(period: InformePeriod): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        when (period) {
            InformePeriod.WEEK -> {
                calendar.add(Calendar.DAY_OF_MONTH, -6)
            }

            InformePeriod.MONTH -> {
                calendar.add(Calendar.DAY_OF_MONTH, -29)
            }

            InformePeriod.LAST_3_MONTHS -> {
                calendar.add(Calendar.DAY_OF_MONTH, -89)
            }

            InformePeriod.YEAR -> {
                calendar.set(Calendar.MONTH, Calendar.JANUARY)
                calendar.set(Calendar.DAY_OF_MONTH, 1)
            }
        }
        return calendar.timeInMillis
    }
}