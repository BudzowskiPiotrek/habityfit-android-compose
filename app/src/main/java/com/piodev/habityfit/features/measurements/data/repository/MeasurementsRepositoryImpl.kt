package com.piodev.habityfit.features.measurements.data.repository

import com.piodev.data.mapper.toDomain
import com.piodev.data.mapper.toEntity
import com.piodev.data.model.BodyMeasurement
import com.piodev.database.dao.BodyDao
import com.piodev.habityfit.features.measurements.domain.repository.MeasurementsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class MeasurementsRepositoryImpl @Inject constructor(
    private val dao: BodyDao
) : MeasurementsRepository {
    ////////////////////////////////////////////////////////////////////////////////////////////////
    // LECTURA
    ////////////////////////////////////////////////////////////////////////////////////////////////
    override fun getBodyData(userId: String): Flow<List<BodyMeasurement>> {
        return dao.getHistoryByUserId(userId).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getBodyById(id: String): BodyMeasurement? {
        return dao.getBodyById(id)?.toDomain()
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // ESCRITURA
    ////////////////////////////////////////////////////////////////////////////////////////////////
    override suspend fun saveBodyData(userId: String, body: BodyMeasurement) {
        val bodyEntity = body.copy(idUser = userId).toEntity()
        dao.insert(bodyEntity)
    }

    override suspend fun updateBody(body: BodyMeasurement) {

        val existing = dao.getBodyById(body.id)
        if (existing != null) {

            dao.update(body.copy(idUser = existing.idUser).toEntity(existing))
        }
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////
    // BORRAR
    ////////////////////////////////////////////////////////////////////////////////////////////////
    override suspend fun deleteBodyData(id: String) {
        dao.softDeleteById(
            id,
            date = System.currentTimeMillis()
        )
    }
}