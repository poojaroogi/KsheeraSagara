package com.ksheerasagara.app.data

import com.ksheerasagara.app.data.repository.CattleRepository
import com.ksheerasagara.app.data.repository.ExpenseRepository
import com.ksheerasagara.app.data.repository.HealthRepository
import com.ksheerasagara.app.data.repository.MilkRepository
import com.ksheerasagara.app.data.repository.PaymentRepository
import com.ksheerasagara.app.ai.api.OpenAIApiClient
import com.ksheerasagara.app.ai.repository.OpenAIRepository
import com.ksheerasagara.app.auth.repository.AuthRepository
import com.ksheerasagara.app.logic.DateRanges
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class KsheeraRepository(
    private val db: KsheeraDatabase,
    private val cattleRepository: CattleRepository,
    private val milkRepository: MilkRepository,
    private val expenseRepository: ExpenseRepository,
    private val paymentRepository: PaymentRepository,
    private val healthRepository: HealthRepository
) {
    val cows: Flow<List<CowEntity>> = cattleRepository.observeAll()
    val activeCows: Flow<List<CowEntity>> = cattleRepository.observeActive()
    val incomes: Flow<List<IncomeEntity>> = milkRepository.observeAll()
    val expenses: Flow<List<ExpenseEntity>> = expenseRepository.observeAll()
    val settings: Flow<FarmSettingsEntity?> = db.settingsDao().observe()
    val reminders: Flow<List<ReminderEntity>> = db.reminderDao().observeAll()
    val payments: Flow<List<PaymentEntity>> = paymentRepository.observeAll()
    val healthRecords: Flow<List<HealthRecordEntity>> = healthRepository.observeAllRecords()
    val vaccinations: Flow<List<VaccinationEntity>> = healthRepository.observeVaccinations()
    val notifications: Flow<List<FarmNotificationEntity>> = db.farmNotificationDao().observeAll()
    val marketInsights: Flow<List<MarketInsightEntity>> = db.marketInsightDao().observeAll()
    val feedPrices: Flow<List<FeedPriceEntity>> = db.feedPriceDao().observeAll()
    val watchlist: Flow<List<WatchlistItemEntity>> = db.watchlistDao().observeAll()
    val trendHistory: Flow<List<TrendHistoryEntity>> = db.trendHistoryDao().observeAll()

    suspend fun saveSettings(settings: FarmSettingsEntity) = db.settingsDao().upsert(settings)
    suspend fun addCow(cow: CowEntity) = cattleRepository.insertCattle(cow)
    suspend fun updateCow(cow: CowEntity) = cattleRepository.updateCattle(cow)
    suspend fun deleteCow(cow: CowEntity) = cattleRepository.deleteCattle(cow)
    suspend fun addIncome(income: IncomeEntity) = milkRepository.insertMilkSlip(income)
    suspend fun updateIncome(income: IncomeEntity) = milkRepository.updateMilkSlip(income)
    suspend fun deleteIncome(income: IncomeEntity) = milkRepository.deleteMilkSlip(income)
    suspend fun addExpense(expense: ExpenseEntity) = expenseRepository.insertExpense(expense)
    suspend fun updateExpense(expense: ExpenseEntity) = expenseRepository.updateExpense(expense)
    suspend fun deleteExpense(expense: ExpenseEntity) = expenseRepository.deleteExpense(expense)
    suspend fun addReminder(reminder: ReminderEntity) = db.reminderDao().insert(reminder)
    suspend fun addPayment(payment: PaymentEntity) = paymentRepository.insertPayment(payment)
    suspend fun updatePayment(payment: PaymentEntity) = paymentRepository.updatePayment(payment)
    suspend fun deletePayment(payment: PaymentEntity) = paymentRepository.deletePayment(payment)
    suspend fun addHealthRecord(record: HealthRecordEntity) = healthRepository.insertHealthRecord(record)
    suspend fun updateHealthRecord(record: HealthRecordEntity) = healthRepository.updateHealthRecord(record)
    suspend fun deleteHealthRecord(record: HealthRecordEntity) = healthRepository.deleteHealthRecord(record)
    suspend fun addVaccination(vaccination: VaccinationEntity) = healthRepository.insertVaccination(vaccination)
    suspend fun updateVaccination(vaccination: VaccinationEntity) = healthRepository.updateVaccination(vaccination)
    suspend fun updateNotification(notification: FarmNotificationEntity) = db.farmNotificationDao().update(notification)
    suspend fun updateMarketInsight(insight: MarketInsightEntity) = db.marketInsightDao().update(insight)
    suspend fun addWatchlistItem(item: WatchlistItemEntity) = db.watchlistDao().insert(item)
    suspend fun removeWatchlistItem(item: WatchlistItemEntity) = db.watchlistDao().delete(item)

    suspend fun backup(): BackupPayload = BackupPayload(
        settings = db.settingsDao().get() ?: FarmSettingsEntity(),
        cows = cows.first(),
        incomes = incomes.first(),
        expenses = expenses.first(),
        reminders = db.reminderDao().getAll(),
        payments = payments.first(),
        healthRecords = healthRecords.first(),
        vaccinations = vaccinations.first()
    )

    suspend fun restore(payload: BackupPayload) {
        db.settingsDao().upsert(payload.settings)
        db.incomeDao().clear()
        db.expenseDao().clear()
        db.reminderDao().clear()
        db.cowDao().insertAll(payload.cows)
        db.incomeDao().insertAll(payload.incomes)
        db.expenseDao().insertAll(payload.expenses)
        db.reminderDao().insertAll(payload.reminders)
    }

    suspend fun seedDemo() {
        if (cows.first().isNotEmpty()) return
        val today = DateRanges.today().first
        val yesterday = today - 86_400_000L
        val ganga = db.cowDao().insert(CowEntity(name = "Ganga", tagId = "C-101", breed = "Jersey", ageYears = 4, type = CattleType.COW, purchasePrice = 65000.0, purchaseDate = today, lastMilkDate = today, dailyFeedCost = 330.0))
        val lakshmi = db.cowDao().insert(CowEntity(name = "Lakshmi", tagId = "B-204", breed = "Murrah", ageYears = 5, type = CattleType.BUFFALO, purchasePrice = 90000.0, purchaseDate = today, healthStatus = HealthStatus.PREGNANT, pregnancyStatus = "5 months", lastMilkDate = today, dailyFeedCost = 420.0))
        val nandi = db.cowDao().insert(CowEntity(name = "Nandi", tagId = "C-118", breed = "Gir", ageYears = 3, type = CattleType.COW, purchasePrice = 58000.0, purchaseDate = today, healthStatus = HealthStatus.SICK, notes = "Mild fever, observe feed intake", lastMilkDate = yesterday, dailyFeedCost = 300.0))
        db.incomeDao().insert(IncomeEntity(cowId = ganga, date = today, morningQuantity = 5.5, eveningQuantity = 6.0, fatPercentage = 4.5, pricePerLiter = 50.0))
        db.incomeDao().insert(IncomeEntity(cowId = lakshmi, date = today, morningQuantity = 7.0, eveningQuantity = 6.5, fatPercentage = 6.5, pricePerLiter = 62.0))
        db.incomeDao().insert(IncomeEntity(cowId = nandi, date = yesterday, morningQuantity = 3.4, eveningQuantity = 3.1, fatPercentage = 4.1, pricePerLiter = 52.0))
        db.expenseDao().insert(ExpenseEntity(cowId = null, date = today, category = ExpenseCategory.FEED, description = "Green fodder for all cattle", amount = 1200.0))
        db.expenseDao().insert(ExpenseEntity(cowId = nandi, date = today, category = ExpenseCategory.MEDICINE, description = "Fever medicine", amount = 360.0))
        db.paymentDao().insert(PaymentEntity(partyName = "Ramesh Feed Supply", type = PaymentType.SUPPLIER, amount = 12400.0, dueDate = today - 3 * 86_400_000L, note = "Feed invoice"))
        db.paymentDao().insert(PaymentEntity(partyName = "Morning Cooperative", type = PaymentType.CUSTOMER, status = PaymentStatus.PAID, amount = 18650.0, dueDate = yesterday, paidDate = today, note = "Milk sale"))
        db.healthRecordDao().insert(HealthRecordEntity(cowId = nandi, date = today, condition = "Mild fever", medicine = "Paracetamol bolus", notes = "Recheck tomorrow morning"))
        db.vaccinationDao().insert(VaccinationEntity(cowId = ganga, vaccineName = "FMD", lastDate = today - 150 * 86_400_000L, nextDueDate = today + 30 * 86_400_000L))
        db.farmNotificationDao().insert(FarmNotificationEntity(kind = NotificationKind.VACCINATION, title = "FMD vaccine due for Ganga", dueDate = today + 30 * 86_400_000L, cowId = ganga))
        db.marketInsightDao().insertAll(
            listOf(
                MarketInsightEntity(title = "Milk demand rising", summary = "Festival demand is lifting rates.", fullDescription = "Nearby cooperatives report stronger demand for high-fat milk this week.", suggestedAction = "Hold premium quality milk for cooperative pickup and avoid distress selling."),
                MarketInsightEntity(title = "Fodder shortage alert", summary = "Dry hay stock is tightening.", fullDescription = "Regional dry hay arrivals are lower after unseasonal rain.", suggestedAction = "Buy seven days of dry hay now and compare sorghum mix prices."),
                MarketInsightEntity(title = "Government subsidy available", summary = "Feed machinery support is open.", fullDescription = "Small dairy units can apply for support on chaff cutters and feed mixing equipment.", suggestedAction = "Check eligibility documents and apply before the monthly cutoff.")
            )
        )
        db.feedPriceDao().insertAll(
            listOf(
                FeedPriceEntity(name = "Dry Hay", category = "Fodder", currentPrice = 1180.0, unit = "quintal", trend = MarketTrend.UP, demandLevel = "High", bestBuyingPeriod = "Early week mandi arrivals", advice = "Buy now if stock is below five days."),
                FeedPriceEntity(name = "Yellow Maize", category = "Feed", currentPrice = 2450.0, unit = "quintal", trend = MarketTrend.STABLE, demandLevel = "Normal", bestBuyingPeriod = "After Monday arrivals", advice = "Stable price; buy only required quantity."),
                FeedPriceEntity(name = "Soya Meal", category = "Protein", currentPrice = 4200.0, unit = "quintal", trend = MarketTrend.DOWN, demandLevel = "Medium", bestBuyingPeriod = "Wait 2-3 days", advice = "Prices are easing; delay bulk purchase if stock allows.")
            )
        )
        db.trendHistoryDao().insertAll(
            listOf("Milk", "Feed", "Fodder", "Medicine").flatMapIndexed { typeIndex, type ->
                (0..6).map { day ->
                    TrendHistoryEntity(
                        itemName = type,
                        itemType = type,
                        date = today - (6 - day) * 86_400_000L,
                        price = 48.0 + typeIndex * 120.0 + day * (if (type == "Milk") 0.8 else 18.0),
                        changePercent = day * 0.7
                    )
                }
            }
        )
        db.settingsDao().upsert(FarmSettingsEntity(farmName = "Shri Krishna Dairy", location = "Pune, Maharashtra", defaultPricePerLiter = 52.0, setupComplete = true))
    }
}

class AppContainer(context: android.content.Context) {
    private val db = KsheeraDatabase.get(context)
    val authRepository = AuthRepository(context)
    val cattleRepository = CattleRepository(db)
    val milkRepository = MilkRepository(db)
    val expenseRepository = ExpenseRepository(db)
    val paymentRepository = PaymentRepository(db)
    val healthRepository = HealthRepository(db)
    val repository = KsheeraRepository(db, cattleRepository, milkRepository, expenseRepository, paymentRepository, healthRepository)
    val aiRepository = OpenAIRepository(OpenAIApiClient.service)
    val backupManager = BackupManager(context)
    val reportExporter = ReportExporter(context)
    val reminderScheduler = ReminderScheduler(context)
}
