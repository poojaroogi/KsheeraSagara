package com.ksheerasagara.app.data.repository

import com.ksheerasagara.app.data.IncomeEntity
import com.ksheerasagara.app.data.KsheeraDatabase
import kotlinx.coroutines.flow.Flow

class MilkRepository(private val db: KsheeraDatabase) {
    fun observeAll(): Flow<List<IncomeEntity>> = db.incomeDao().observeAll()
    fun observeBetween(start: Long, end: Long): Flow<List<IncomeEntity>> = db.incomeDao().observeBetween(start, end)
    fun getMilkSlipsForCattle(cattleId: Long): Flow<List<IncomeEntity>> = db.incomeDao().observeForCow(cattleId)
    fun observeBySession(sessionType: String): Flow<List<IncomeEntity>> = db.incomeDao().observeBySession(sessionType)
    suspend fun getById(id: Long): IncomeEntity? = db.incomeDao().getById(id)
    suspend fun insertMilkSlip(slip: IncomeEntity): Long = db.incomeDao().insert(slip)
    suspend fun updateMilkSlip(slip: IncomeEntity) = db.incomeDao().update(slip)
    suspend fun deleteMilkSlip(slip: IncomeEntity) = db.incomeDao().delete(slip)
}
