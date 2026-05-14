package com.ksheerasagara.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class CattleType { COW, BUFFALO }

enum class ExpenseCategory(val label: String) {
    FEED("Feed"),
    FODDER("Fodder"),
    MEDICINE("Medicine"),
    LABOR("Labor"),
    ELECTRICITY("Electricity"),
    TRANSPORT("Transport"),
    MAINTENANCE("Maintenance"),
    OTHER("Other")
}

enum class HealthStatus(val label: String) { HEALTHY("Healthy"), SICK("Sick"), DRY("Dry"), PREGNANT("Pregnant") }
enum class PaymentType(val label: String) { CUSTOMER("Customer"), SUPPLIER("Supplier") }
enum class PaymentStatus(val label: String) { PENDING("Pending"), PAID("Paid"), OVERDUE("Overdue") }
enum class MarketTrend(val label: String) { UP("Up"), DOWN("Down"), STABLE("Stable") }
enum class NotificationKind(val label: String) { VACCINATION("Vaccination"), MEDICINE("Medicine"), PREGNANCY("Pregnancy"), LOW_MILK("Low milk") }

@Entity(tableName = "cows")
data class CowEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val tagId: String = "",
    val breed: String,
    val ageYears: Int,
    val weight: Double = 0.0,
    val lactationStage: String = "",
    val type: CattleType,
    val purchasePrice: Double,
    val purchaseDate: Long,
    val milkYield: Double = 0.0,
    val imageUri: String? = null,
    val healthStatus: HealthStatus = HealthStatus.HEALTHY,
    val pregnancyStatus: String = "Not checked",
    val lastVaccinationDate: Long? = null,
    val notes: String = "",
    val dailyFeedCost: Double = 320.0,
    val lastMilkDate: Long? = null,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "income")
data class IncomeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cowId: Long,
    val date: Long,
    val morningQuantity: Double,
    val eveningQuantity: Double,
    val fatPercentage: Double,
    val pricePerLiter: Double,
    val snfPercentage: Double? = null,
    val session: String = "Morning",
    val createdAt: Long = System.currentTimeMillis()
) {
    val totalAmount: Double
        get() = (morningQuantity + eveningQuantity) * pricePerLiter
}

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cowId: Long?,
    val date: Long,
    val category: ExpenseCategory,
    val title: String = "",
    val description: String,
    val notes: String = "",
    val amount: Double,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "farm_settings")
data class FarmSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val farmName: String = "",
    val location: String = "",
    val defaultPricePerLiter: Double = 50.0,
    val setupComplete: Boolean = false,
    val darkTheme: Boolean = false,
    val languageCode: String = "en"
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean = true
)

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String = "",
    val partyName: String,
    val type: PaymentType,
    val status: PaymentStatus = PaymentStatus.PENDING,
    val amount: Double,
    val dueDate: Long,
    val paidDate: Long? = null,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "health_records")
data class HealthRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cowId: Long,
    val date: Long,
    val condition: String,
    val medicine: String = "",
    val doctorName: String = "",
    val notes: String = "",
    val visitDate: Long = date,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "vaccinations")
data class VaccinationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cowId: Long,
    val vaccineName: String,
    val lastDate: Long,
    val nextDueDate: Long,
    val completedDate: Long? = null,
    val status: String = "Pending",
    val notes: String = "",
    val completed: Boolean = false
)

@Entity(tableName = "notifications")
data class FarmNotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kind: NotificationKind,
    val title: String,
    val dueDate: Long,
    val cowId: Long? = null,
    val read: Boolean = false
)

@Entity(tableName = "market_insights")
data class MarketInsightEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val summary: String,
    val fullDescription: String,
    val suggestedAction: String,
    val saved: Boolean = false,
    val dismissed: Boolean = false
)

@Entity(tableName = "feed_prices")
data class FeedPriceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val currentPrice: Double,
    val unit: String,
    val trend: MarketTrend = MarketTrend.STABLE,
    val demandLevel: String = "Normal",
    val bestBuyingPeriod: String = "Buy in weekly lots",
    val suppliers: String = "Local cooperative, Nearby mandi",
    val advice: String = "Compare at least two suppliers before buying."
)

@Entity(tableName = "watchlist_items")
data class WatchlistItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemName: String,
    val itemType: String,
    val targetPrice: Double? = null,
    val notifyOnChange: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "trend_history")
data class TrendHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemName: String,
    val itemType: String,
    val date: Long,
    val price: Double,
    val changePercent: Double = 0.0
)

data class BackupPayload(
    val settings: FarmSettingsEntity,
    val cows: List<CowEntity>,
    val incomes: List<IncomeEntity>,
    val expenses: List<ExpenseEntity>,
    val reminders: List<ReminderEntity>,
    val payments: List<PaymentEntity> = emptyList(),
    val healthRecords: List<HealthRecordEntity> = emptyList(),
    val vaccinations: List<VaccinationEntity> = emptyList(),
    val exportedAt: Long = System.currentTimeMillis()
)
