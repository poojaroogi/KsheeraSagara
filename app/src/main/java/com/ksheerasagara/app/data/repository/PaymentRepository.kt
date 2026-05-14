package com.ksheerasagara.app.data.repository

import com.ksheerasagara.app.data.KsheeraDatabase
import com.ksheerasagara.app.data.PaymentEntity
import com.ksheerasagara.app.data.PaymentStatus
import kotlinx.coroutines.flow.Flow

class PaymentRepository(private val db: KsheeraDatabase) {
    fun observeAll(): Flow<List<PaymentEntity>> = db.paymentDao().observeAll()
    fun observeByStatus(status: PaymentStatus): Flow<List<PaymentEntity>> = db.paymentDao().observeByStatus(status)
    fun search(query: String): Flow<List<PaymentEntity>> = db.paymentDao().search(query)
    suspend fun getById(id: Long): PaymentEntity? = db.paymentDao().getById(id)
    suspend fun insertPayment(payment: PaymentEntity): Long = db.paymentDao().insert(payment)
    suspend fun updatePayment(payment: PaymentEntity) = db.paymentDao().update(payment)
    suspend fun deletePayment(payment: PaymentEntity) = db.paymentDao().delete(payment)
}
