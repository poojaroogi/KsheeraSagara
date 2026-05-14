package com.ksheerasagara.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ksheerasagara.app.auth.model.AuthUser
import com.ksheerasagara.app.auth.repository.AuthRepository
import com.ksheerasagara.app.data.BackupManager
import com.ksheerasagara.app.data.CowEntity
import com.ksheerasagara.app.data.ExpenseEntity
import com.ksheerasagara.app.data.FarmNotificationEntity
import com.ksheerasagara.app.data.FarmSettingsEntity
import com.ksheerasagara.app.data.FeedPriceEntity
import com.ksheerasagara.app.data.HealthRecordEntity
import com.ksheerasagara.app.data.IncomeEntity
import com.ksheerasagara.app.data.KsheeraRepository
import com.ksheerasagara.app.data.MarketInsightEntity
import com.ksheerasagara.app.data.PaymentEntity
import com.ksheerasagara.app.data.PaymentStatus
import com.ksheerasagara.app.data.ReminderEntity
import com.ksheerasagara.app.data.ReminderScheduler
import com.ksheerasagara.app.data.ReportExporter
import com.ksheerasagara.app.data.TrendHistoryEntity
import com.ksheerasagara.app.data.VaccinationEntity
import com.ksheerasagara.app.data.WatchlistItemEntity
import com.ksheerasagara.app.logic.DateRanges
import com.ksheerasagara.app.logic.FarmCalculators
import com.ksheerasagara.app.logic.InsightEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KsheeraUiState(
    val authUser: AuthUser? = null,
    val cows: List<CowEntity> = emptyList(),
    val activeCows: List<CowEntity> = emptyList(),
    val incomes: List<IncomeEntity> = emptyList(),
    val expenses: List<ExpenseEntity> = emptyList(),
    val settings: FarmSettingsEntity = FarmSettingsEntity(),
    val reminders: List<ReminderEntity> = emptyList(),
    val payments: List<PaymentEntity> = emptyList(),
    val healthRecords: List<HealthRecordEntity> = emptyList(),
    val vaccinations: List<VaccinationEntity> = emptyList(),
    val notifications: List<FarmNotificationEntity> = emptyList(),
    val marketInsights: List<MarketInsightEntity> = emptyList(),
    val feedPrices: List<FeedPriceEntity> = emptyList(),
    val watchlist: List<WatchlistItemEntity> = emptyList(),
    val trendHistory: List<TrendHistoryEntity> = emptyList(),
    val reportRange: String = "Monthly",
    val milkSlipSearch: String = "",
    val expenseFilter: String = "All",
    val cattleSearch: String = "",
    val paymentFilter: String = "All",
    val chartRange: String = "Weekly",
    val chartType: String = "Milk",
    val lastMessage: String? = null
) {
    val needsSetup: Boolean get() = !settings.setupComplete
    private val todayRange = DateRanges.today()
    private val reportBounds = DateRanges.named(reportRange)
    val todayIncomes: List<IncomeEntity> get() = incomes.filter { it.date in todayRange.first..todayRange.second }
    val todayExpenses: List<ExpenseEntity> get() = expenses.filter { it.date in todayRange.first..todayRange.second }
    val reportIncomes: List<IncomeEntity> get() = incomes.filter { it.date in reportBounds.first..reportBounds.second }
    val reportExpenses: List<ExpenseEntity> get() = expenses.filter { it.date in reportBounds.first..reportBounds.second }
    val todayIncome: Double get() = FarmCalculators.totalIncome(todayIncomes)
    val todayExpense: Double get() = FarmCalculators.totalExpense(todayExpenses)
    val todayProfit: Double get() = todayIncome - todayExpense
    val pendingPayments: List<PaymentEntity> get() = payments.filter { it.status == PaymentStatus.PENDING }
    val pendingAmount: Double get() = pendingPayments.sumOf { it.amount }
    val reportIncome: Double get() = FarmCalculators.totalIncome(reportIncomes)
    val reportExpense: Double get() = FarmCalculators.totalExpense(reportExpenses)
    val insights: List<String> get() = InsightEngine.generate(reportIncomes, reportExpenses, activeCows.size)
    val maxCowProfit: Double get() = activeCows.maxOfOrNull { cowProfit(it.id).coerceAtLeast(0.0) } ?: 1.0

    fun cowName(id: Long?): String = cows.firstOrNull { it.id == id }?.name.orEmpty()
    fun cowById(id: Long): CowEntity? = cows.firstOrNull { it.id == id }
    fun cowProfit(id: Long): Double = FarmCalculators.cowProfit(id, reportIncomes, reportExpenses)
    fun cowDailyProfit(id: Long): Double = FarmCalculators.cowProfit(id, todayIncomes, todayExpenses)
    fun cowHealth(id: Long): List<HealthRecordEntity> = healthRecords.filter { it.cowId == id }
    fun cowVaccinations(id: Long): List<VaccinationEntity> = vaccinations.filter { it.cowId == id }
    fun cowIncomes(id: Long): List<IncomeEntity> = incomes.filter { it.cowId == id }
    fun cowExpenses(id: Long): List<ExpenseEntity> = expenses.filter { it.cowId == id }
}

class AppViewModel(
    private val authRepository: AuthRepository,
    private val repository: KsheeraRepository,
    private val backupManager: BackupManager,
    private val reportExporter: ReportExporter,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {
    private val local = MutableStateFlow(LocalUi())

    private val databaseState = combine(
        repository.cows,
        repository.activeCows,
        repository.incomes,
        repository.expenses,
        repository.settings
    ) { cows, activeCows, incomes, expenses, settings ->
        CoreState(cows, activeCows, incomes, expenses, settings ?: FarmSettingsEntity())
    }

    private val farmOpsState = combine(repository.payments, repository.healthRecords, repository.vaccinations, repository.notifications) { payments, healthRecords, vaccinations, notifications ->
        FarmOpsState(payments, healthRecords, vaccinations, notifications)
    }

    private val marketState = combine(repository.marketInsights, repository.feedPrices, repository.watchlist, repository.trendHistory) { insights, feedPrices, watchlist, trendHistory ->
        MarketState(insights, feedPrices, watchlist, trendHistory)
    }

    private val sessionState = combine(repository.reminders, authRepository.user) { reminders, authUser ->
        SessionState(reminders, authUser)
    }

    val state: StateFlow<KsheeraUiState> = combine(databaseState, sessionState, local, farmOpsState, marketState) { core, session, local, farmOps, market ->
        KsheeraUiState(
            authUser = session.authUser,
            cows = core.cows,
            activeCows = core.activeCows,
            incomes = core.incomes,
            expenses = core.expenses,
            settings = core.settings,
            reminders = session.reminders,
            payments = farmOps.payments,
            healthRecords = farmOps.healthRecords,
            vaccinations = farmOps.vaccinations,
            notifications = farmOps.notifications,
            marketInsights = market.insights,
            feedPrices = market.feedPrices,
            watchlist = market.watchlist,
            trendHistory = market.trendHistory,
            reportRange = local.reportRange,
            milkSlipSearch = local.milkSlipSearch,
            expenseFilter = local.expenseFilter,
            cattleSearch = local.cattleSearch,
            paymentFilter = local.paymentFilter,
            chartRange = local.chartRange,
            chartType = local.chartType,
            lastMessage = local.lastMessage
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), KsheeraUiState())

    fun completeSetup(farmName: String, location: String, defaultPrice: Double) {
        viewModelScope.launch {
            repository.saveSettings(state.value.settings.copy(farmName = farmName, location = location, defaultPricePerLiter = defaultPrice, setupComplete = true))
        }
    }

    fun signInWithGoogle(user: AuthUser) {
        local.update { it.copy(lastMessage = "Signed in with Google as ${user.displayName}.") }
    }

    fun signInWithEmail(email: String, displayName: String, isNewAccount: Boolean) {
        viewModelScope.launch {
            val result = if (isNewAccount) {
                authRepository.signup(displayName, email, "password123")
            } else {
                authRepository.login(email, "password123")
            }
            local.update { it.copy(lastMessage = result.errorMessage ?: "Authentication successful.") }
        }
    }

    fun updateProfile(displayName: String, mobileNumber: String, location: String) {
        viewModelScope.launch {
            val result = authRepository.updateProfile(displayName, mobileNumber, location)
            local.update { it.copy(lastMessage = result.errorMessage ?: "Profile updated.") }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.logout()
            local.update { it.copy(lastMessage = "Logged out.") }
        }
    }

    fun seedDemoIfEmpty(force: Boolean = false) {
        viewModelScope.launch {
            if (force || state.value.cows.isEmpty()) repository.seedDemo()
        }
    }

    fun addCow(cow: CowEntity) = viewModelScope.launch { repository.addCow(cow) }
    fun updateCow(cow: CowEntity) = viewModelScope.launch { repository.updateCow(cow); message("Cattle updated.") }
    fun deactivateCow(cow: CowEntity) = viewModelScope.launch { repository.updateCow(cow.copy(isActive = false)); message("Cattle archived.") }
    fun deleteCow(cow: CowEntity) = viewModelScope.launch { repository.deleteCow(cow); message("Cattle deleted.") }
    fun addIncome(income: IncomeEntity) = viewModelScope.launch { repository.addIncome(income); message("Milk slip saved.") }
    fun deleteIncome(income: IncomeEntity) = viewModelScope.launch { repository.deleteIncome(income); message("Milk slip deleted.") }
    fun addExpense(expense: ExpenseEntity) = viewModelScope.launch { repository.addExpense(expense); message("Expense saved.") }
    fun deleteExpense(expense: ExpenseEntity) = viewModelScope.launch { repository.deleteExpense(expense); message("Expense deleted.") }
    fun setReportRange(range: String) = local.update { it.copy(reportRange = range) }
    fun setMilkSlipSearch(query: String) = local.update { it.copy(milkSlipSearch = query) }
    fun setExpenseFilter(filter: String) = local.update { it.copy(expenseFilter = filter) }
    fun setCattleSearch(query: String) = local.update { it.copy(cattleSearch = query) }
    fun setPaymentFilter(filter: String) = local.update { it.copy(paymentFilter = filter) }
    fun setChartRange(range: String) = local.update { it.copy(chartRange = range) }
    fun setChartType(type: String) = local.update { it.copy(chartType = type) }
    fun addPayment(payment: PaymentEntity) = viewModelScope.launch { repository.addPayment(payment); message("Payment added.") }
    fun markPaymentPaid(payment: PaymentEntity) = viewModelScope.launch { repository.updatePayment(payment.copy(status = PaymentStatus.PAID, paidDate = System.currentTimeMillis())); message("Payment marked paid.") }
    fun deletePayment(payment: PaymentEntity) = viewModelScope.launch { repository.deletePayment(payment); message("Payment deleted.") }
    fun addHealthRecord(record: HealthRecordEntity) = viewModelScope.launch { repository.addHealthRecord(record); message("Health record saved.") }
    fun deleteHealthRecord(record: HealthRecordEntity) = viewModelScope.launch { repository.deleteHealthRecord(record); message("Health record deleted.") }
    fun addVaccination(vaccination: VaccinationEntity) = viewModelScope.launch { repository.addVaccination(vaccination); message("Vaccination reminder saved.") }
    fun completeVaccination(vaccination: VaccinationEntity) = viewModelScope.launch { repository.updateVaccination(vaccination.copy(completed = true)); message("Vaccination completed.") }
    fun markNotificationRead(notification: FarmNotificationEntity) = viewModelScope.launch { repository.updateNotification(notification.copy(read = true)); message("Alert marked read.") }
    fun dismissInsight(insight: MarketInsightEntity) = viewModelScope.launch { repository.updateMarketInsight(insight.copy(dismissed = true)); message("Insight dismissed") }
    fun saveInsight(insight: MarketInsightEntity) = viewModelScope.launch { repository.updateMarketInsight(insight.copy(saved = true)); message("Insight saved.") }
    fun addToWatchlist(name: String, type: String, price: Double? = null) = viewModelScope.launch { repository.addWatchlistItem(WatchlistItemEntity(itemName = name, itemType = type, targetPrice = price)); message("Added to watchlist.") }
    fun removeFromWatchlist(item: WatchlistItemEntity) = viewModelScope.launch { repository.removeWatchlistItem(item); message("Removed from watchlist.") }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { repository.saveSettings(state.value.settings.copy(darkTheme = enabled)) }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch {
            repository.saveSettings(state.value.settings.copy(languageCode = code))
            local.update { it.copy(lastMessage = "Language preference saved: $code") }
        }
    }

    fun exportBackup() {
        viewModelScope.launch {
            val file = backupManager.export(repository.backup())
            local.update { it.copy(lastMessage = "Backup exported: ${file.name}") }
        }
    }

    fun restoreLatestBackup() {
        viewModelScope.launch {
            val payload = backupManager.latestBackup()
            if (payload == null) {
                local.update { it.copy(lastMessage = "No backup file found yet.") }
            } else {
                repository.restore(payload)
                local.update { it.copy(lastMessage = "Latest backup restored.") }
            }
        }
    }

    fun exportPdf() {
        viewModelScope.launch {
            val current = state.value
            val file = reportExporter.export(current.settings, current.cows, current.reportIncomes, current.reportExpenses, current.insights)
            local.update { it.copy(lastMessage = "PDF exported: ${file.name}") }
        }
    }

    fun scheduleDailyReminder() {
        viewModelScope.launch {
            repository.addReminder(ReminderEntity(title = "Record dairy income and expenses", hour = 19, minute = 0))
            reminderScheduler.scheduleDailyLedgerReminder()
            local.update { it.copy(lastMessage = "Daily ledger reminder enabled.") }
        }
    }

    private fun message(value: String) {
        local.update { it.copy(lastMessage = value) }
    }
}

private data class LocalUi(
    val reportRange: String = "Monthly",
    val milkSlipSearch: String = "",
    val expenseFilter: String = "All",
    val cattleSearch: String = "",
    val paymentFilter: String = "All",
    val chartRange: String = "Weekly",
    val chartType: String = "Milk",
    val lastMessage: String? = null
)

private data class CoreState(
    val cows: List<CowEntity>,
    val activeCows: List<CowEntity>,
    val incomes: List<IncomeEntity>,
    val expenses: List<ExpenseEntity>,
    val settings: FarmSettingsEntity
)

private data class SessionState(
    val reminders: List<ReminderEntity>,
    val authUser: AuthUser?
)

private data class FarmOpsState(
    val payments: List<PaymentEntity>,
    val healthRecords: List<HealthRecordEntity>,
    val vaccinations: List<VaccinationEntity>,
    val notifications: List<FarmNotificationEntity>
)

private data class MarketState(
    val insights: List<MarketInsightEntity>,
    val feedPrices: List<FeedPriceEntity>,
    val watchlist: List<WatchlistItemEntity>,
    val trendHistory: List<TrendHistoryEntity>
)
