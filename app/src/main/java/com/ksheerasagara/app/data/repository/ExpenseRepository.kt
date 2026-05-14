package com.ksheerasagara.app.data.repository

import com.ksheerasagara.app.data.ExpenseCategory
import com.ksheerasagara.app.data.ExpenseEntity
import com.ksheerasagara.app.data.KsheeraDatabase
import kotlinx.coroutines.flow.Flow

class ExpenseRepository(private val db: KsheeraDatabase) {
    fun observeAll(): Flow<List<ExpenseEntity>> = db.expenseDao().observeAll()
    fun observeBetween(start: Long, end: Long): Flow<List<ExpenseEntity>> = db.expenseDao().observeBetween(start, end)
    fun observeForCattle(cattleId: Long): Flow<List<ExpenseEntity>> = db.expenseDao().observeForCow(cattleId)
    fun observeByCategory(category: ExpenseCategory): Flow<List<ExpenseEntity>> = db.expenseDao().observeByCategory(category)
    fun search(query: String): Flow<List<ExpenseEntity>> = db.expenseDao().search(query)
    suspend fun getById(id: Long): ExpenseEntity? = db.expenseDao().getById(id)
    suspend fun insertExpense(expense: ExpenseEntity): Long = db.expenseDao().insert(expense)
    suspend fun updateExpense(expense: ExpenseEntity) = db.expenseDao().update(expense)
    suspend fun deleteExpense(expense: ExpenseEntity) = db.expenseDao().delete(expense)
}
