package com.ksheerasagara.app.data.repository

import com.ksheerasagara.app.data.HealthRecordEntity
import com.ksheerasagara.app.data.KsheeraDatabase
import com.ksheerasagara.app.data.VaccinationEntity
import kotlinx.coroutines.flow.Flow

class HealthRepository(private val db: KsheeraDatabase) {
    fun observeAllRecords(): Flow<List<HealthRecordEntity>> = db.healthRecordDao().observeAll()
    fun observeRecordsForCattle(cattleId: Long): Flow<List<HealthRecordEntity>> = db.healthRecordDao().observeForCow(cattleId)
    fun observeVaccinations(): Flow<List<VaccinationEntity>> = db.vaccinationDao().observeAll()
    fun observeVaccinationsForCattle(cattleId: Long): Flow<List<VaccinationEntity>> = db.vaccinationDao().observeForCow(cattleId)
    fun observeUpcomingVaccinations(): Flow<List<VaccinationEntity>> = db.vaccinationDao().observeUpcoming()
    suspend fun insertHealthRecord(record: HealthRecordEntity): Long = db.healthRecordDao().insert(record)
    suspend fun updateHealthRecord(record: HealthRecordEntity) = db.healthRecordDao().update(record)
    suspend fun deleteHealthRecord(record: HealthRecordEntity) = db.healthRecordDao().delete(record)
    suspend fun insertVaccination(vaccination: VaccinationEntity): Long = db.vaccinationDao().insert(vaccination)
    suspend fun updateVaccination(vaccination: VaccinationEntity) = db.vaccinationDao().update(vaccination)
}
