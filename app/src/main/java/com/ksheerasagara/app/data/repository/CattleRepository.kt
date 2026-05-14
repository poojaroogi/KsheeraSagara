package com.ksheerasagara.app.data.repository

import com.ksheerasagara.app.data.CowEntity
import com.ksheerasagara.app.data.HealthStatus
import com.ksheerasagara.app.data.KsheeraDatabase
import kotlinx.coroutines.flow.Flow

class CattleRepository(private val db: KsheeraDatabase) {
    fun observeAll(): Flow<List<CowEntity>> = db.cowDao().observeAll()
    fun observeActive(): Flow<List<CowEntity>> = db.cowDao().observeActive()
    fun observeById(id: Long): Flow<CowEntity?> = db.cowDao().observeById(id)
    fun searchCattle(query: String): Flow<List<CowEntity>> = db.cowDao().search(query)
    fun filterByHealth(status: HealthStatus): Flow<List<CowEntity>> = db.cowDao().filterByHealth(status)
    suspend fun getById(id: Long): CowEntity? = db.cowDao().getById(id)
    suspend fun insertCattle(cattle: CowEntity): Long = db.cowDao().insert(cattle)
    suspend fun updateCattle(cattle: CowEntity) = db.cowDao().update(cattle)
    suspend fun deleteCattle(cattle: CowEntity) = db.cowDao().delete(cattle)
}
