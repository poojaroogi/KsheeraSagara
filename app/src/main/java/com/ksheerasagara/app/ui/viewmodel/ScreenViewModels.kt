package com.ksheerasagara.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ksheerasagara.app.data.CowEntity
import com.ksheerasagara.app.data.ExpenseCategory
import com.ksheerasagara.app.data.ExpenseEntity
import com.ksheerasagara.app.data.HealthRecordEntity
import com.ksheerasagara.app.data.IncomeEntity
import com.ksheerasagara.app.data.PaymentEntity
import com.ksheerasagara.app.data.PaymentStatus
import com.ksheerasagara.app.data.VaccinationEntity
import com.ksheerasagara.app.data.model.DashboardSummary
import com.ksheerasagara.app.data.repository.CattleRepository
import com.ksheerasagara.app.data.repository.ExpenseRepository
import com.ksheerasagara.app.data.repository.HealthRepository
import com.ksheerasagara.app.data.repository.MilkRepository
import com.ksheerasagara.app.data.repository.PaymentRepository
import com.ksheerasagara.app.domain.InsightsCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    cattleRepository: CattleRepository,
    milkRepository: MilkRepository,
    expenseRepository: ExpenseRepository,
    paymentRepository: PaymentRepository
) : ViewModel() {
    val summary: StateFlow<DashboardSummary> = combine(
        cattleRepository.observeActive(),
        milkRepository.observeAll(),
        expenseRepository.observeAll(),
        paymentRepository.observeAll()
    ) { cattle, slips, expenses, payments ->
        InsightsCalculator.summarize(cattle, slips, expenses, payments)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardSummary())
}

class HerdViewModel(private val cattleRepository: CattleRepository) : ViewModel() {
    private val query = MutableStateFlow("")
    val cattle: StateFlow<List<CowEntity>> = query
        .combine(cattleRepository.observeAll()) { q, cattle ->
            if (q.isBlank()) cattle else cattle.filter { it.name.contains(q, true) || it.tagId.contains(q, true) || it.breed.contains(q, true) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun search(query: String) = this.query.update { query }
    fun delete(cattle: CowEntity) = viewModelScope.launch { cattleRepository.deleteCattle(cattle) }
    fun save(cattle: CowEntity) = viewModelScope.launch {
        if (cattle.id == 0L) cattleRepository.insertCattle(cattle) else cattleRepository.updateCattle(cattle)
    }
}

class CattleDetailsViewModel(
    cattleId: Long,
    cattleRepository: CattleRepository,
    milkRepository: MilkRepository,
    expenseRepository: ExpenseRepository,
    healthRepository: HealthRepository
) : ViewModel() {
    val cattle = cattleRepository.observeById(cattleId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val milkHistory = milkRepository.getMilkSlipsForCattle(cattleId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val expenses = expenseRepository.observeForCattle(cattleId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val health = healthRepository.observeRecordsForCattle(cattleId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val vaccinations = healthRepository.observeVaccinationsForCattle(cattleId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

class MilkLogViewModel(private val milkRepository: MilkRepository) : ViewModel() {
    private val query = MutableStateFlow("")
    val slips = combine(query, milkRepository.observeAll()) { q, slips ->
        if (q.isBlank()) slips else slips.filter { it.session.contains(q, true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun search(query: String) = this.query.update { query }
    fun saveSlip(slip: IncomeEntity) = viewModelScope.launch {
        if (slip.id == 0L) milkRepository.insertMilkSlip(slip) else milkRepository.updateMilkSlip(slip)
    }
    fun deleteSlip(slip: IncomeEntity) = viewModelScope.launch { milkRepository.deleteMilkSlip(slip) }
}

class ExpenseViewModel(private val expenseRepository: ExpenseRepository) : ViewModel() {
    private val category = MutableStateFlow<ExpenseCategory?>(null)
    val expenses = combine(category, expenseRepository.observeAll()) { selected, expenses ->
        selected?.let { wanted -> expenses.filter { it.category == wanted } } ?: expenses
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun filter(category: ExpenseCategory?) = this.category.update { category }
    fun saveExpense(expense: ExpenseEntity) = viewModelScope.launch {
        if (expense.id == 0L) expenseRepository.insertExpense(expense) else expenseRepository.updateExpense(expense)
    }
    fun deleteExpense(expense: ExpenseEntity) = viewModelScope.launch { expenseRepository.deleteExpense(expense) }
}

class PaymentViewModel(private val paymentRepository: PaymentRepository) : ViewModel() {
    private val filter = MutableStateFlow<PaymentStatus?>(null)
    val payments = combine(filter, paymentRepository.observeAll()) { selected, payments ->
        selected?.let { status -> payments.filter { it.status == status } } ?: payments
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setFilter(status: PaymentStatus?) = filter.update { status }
    fun markAsPaid(payment: PaymentEntity) = viewModelScope.launch {
        paymentRepository.updatePayment(payment.copy(status = PaymentStatus.PAID, paidDate = System.currentTimeMillis()))
    }
}

class MarketViewModel : ViewModel()

class InsightsViewModel(
    cattleRepository: CattleRepository,
    milkRepository: MilkRepository,
    expenseRepository: ExpenseRepository,
    paymentRepository: PaymentRepository
) : ViewModel() {
    val summary = combine(
        cattleRepository.observeActive(),
        milkRepository.observeAll(),
        expenseRepository.observeAll(),
        paymentRepository.observeAll()
    ) { cattle, milk, expenses, payments ->
        InsightsCalculator.summarize(cattle, milk, expenses, payments)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardSummary())
}
