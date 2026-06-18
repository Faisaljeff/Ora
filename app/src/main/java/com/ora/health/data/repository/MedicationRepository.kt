package com.ora.health.data.repository

import com.ora.health.data.db.MedicationDao
import com.ora.health.data.model.Medication
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MedicationRepository @Inject constructor(
    private val dao: MedicationDao
) {
    val medications: Flow<List<Medication>> = dao.observeAll()

    suspend fun upsert(medication: Medication): Long = dao.upsert(medication)
    suspend fun delete(medication: Medication) = dao.delete(medication)
    suspend fun all(): List<Medication> = dao.getAll()
}
