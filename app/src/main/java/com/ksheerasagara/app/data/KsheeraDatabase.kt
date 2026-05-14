package com.ksheerasagara.app.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

class EnumConverters {
    @TypeConverter fun toCattleType(value: String): CattleType = CattleType.valueOf(value)
    @TypeConverter fun fromCattleType(value: CattleType): String = value.name
    @TypeConverter fun toExpenseCategory(value: String): ExpenseCategory = ExpenseCategory.valueOf(value)
    @TypeConverter fun fromExpenseCategory(value: ExpenseCategory): String = value.name
    @TypeConverter fun toHealthStatus(value: String): HealthStatus = HealthStatus.valueOf(value)
    @TypeConverter fun fromHealthStatus(value: HealthStatus): String = value.name
    @TypeConverter fun toPaymentType(value: String): PaymentType = PaymentType.valueOf(value)
    @TypeConverter fun fromPaymentType(value: PaymentType): String = value.name
    @TypeConverter fun toPaymentStatus(value: String): PaymentStatus = PaymentStatus.valueOf(value)
    @TypeConverter fun fromPaymentStatus(value: PaymentStatus): String = value.name
    @TypeConverter fun toMarketTrend(value: String): MarketTrend = MarketTrend.valueOf(value)
    @TypeConverter fun fromMarketTrend(value: MarketTrend): String = value.name
    @TypeConverter fun toNotificationKind(value: String): NotificationKind = NotificationKind.valueOf(value)
    @TypeConverter fun fromNotificationKind(value: NotificationKind): String = value.name
}

@Dao
interface CowDao {
    @Query("SELECT * FROM cows ORDER BY isActive DESC, name ASC")
    fun observeAll(): Flow<List<CowEntity>>

    @Query("SELECT * FROM cows WHERE isActive = 1 ORDER BY name ASC")
    fun observeActive(): Flow<List<CowEntity>>

    @Query("SELECT * FROM cows WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<CowEntity?>

    @Query("SELECT * FROM cows WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): CowEntity?

    @Query("SELECT * FROM cows WHERE name LIKE '%' || :query || '%' OR tagId LIKE '%' || :query || '%' OR breed LIKE '%' || :query || '%' ORDER BY isActive DESC, name ASC")
    fun search(query: String): Flow<List<CowEntity>>

    @Query("SELECT * FROM cows WHERE healthStatus = :status ORDER BY name ASC")
    fun filterByHealth(status: HealthStatus): Flow<List<CowEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cow: CowEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(cows: List<CowEntity>)

    @Update suspend fun update(cow: CowEntity)

    @Delete suspend fun delete(cow: CowEntity)
}

@Dao
interface IncomeDao {
    @Query("SELECT * FROM income ORDER BY date DESC, id DESC")
    fun observeAll(): Flow<List<IncomeEntity>>

    @Query("SELECT * FROM income WHERE date BETWEEN :start AND :end ORDER BY date DESC")
    fun observeBetween(start: Long, end: Long): Flow<List<IncomeEntity>>

    @Query("SELECT * FROM income WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): IncomeEntity?

    @Query("SELECT * FROM income WHERE cowId = :cowId ORDER BY date DESC, id DESC")
    fun observeForCow(cowId: Long): Flow<List<IncomeEntity>>

    @Query("SELECT * FROM income WHERE session = :sessionType ORDER BY date DESC, id DESC")
    fun observeBySession(sessionType: String): Flow<List<IncomeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(income: IncomeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(income: List<IncomeEntity>)

    @Update suspend fun update(income: IncomeEntity)

    @Delete suspend fun delete(income: IncomeEntity)

    @Query("DELETE FROM income")
    suspend fun clear()
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY date DESC, id DESC")
    fun observeAll(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE date BETWEEN :start AND :end ORDER BY date DESC")
    fun observeBetween(start: Long, end: Long): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ExpenseEntity?

    @Query("SELECT * FROM expenses WHERE cowId = :cowId ORDER BY date DESC, id DESC")
    fun observeForCow(cowId: Long): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE category = :category ORDER BY date DESC, id DESC")
    fun observeByCategory(category: ExpenseCategory): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' ORDER BY date DESC, id DESC")
    fun search(query: String): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: ExpenseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(expenses: List<ExpenseEntity>)

    @Update suspend fun update(expense: ExpenseEntity)

    @Delete suspend fun delete(expense: ExpenseEntity)

    @Query("DELETE FROM expenses")
    suspend fun clear()
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM farm_settings WHERE id = 1")
    fun observe(): Flow<FarmSettingsEntity?>

    @Query("SELECT * FROM farm_settings WHERE id = 1")
    suspend fun get(): FarmSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(settings: FarmSettingsEntity)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY hour, minute")
    fun observeAll(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders ORDER BY hour, minute")
    suspend fun getAll(): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reminder: ReminderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(reminders: List<ReminderEntity>)

    @Query("DELETE FROM reminders")
    suspend fun clear()
}

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments ORDER BY status ASC, dueDate ASC")
    fun observeAll(): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): PaymentEntity?

    @Query("SELECT * FROM payments WHERE status = :status ORDER BY dueDate ASC")
    fun observeByStatus(status: PaymentStatus): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE partyName LIKE '%' || :query || '%' OR note LIKE '%' || :query || '%' ORDER BY dueDate ASC")
    fun search(query: String): Flow<List<PaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(payment: PaymentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(payments: List<PaymentEntity>)

    @Update suspend fun update(payment: PaymentEntity)

    @Delete suspend fun delete(payment: PaymentEntity)
}

@Dao
interface HealthRecordDao {
    @Query("SELECT * FROM health_records ORDER BY date DESC")
    fun observeAll(): Flow<List<HealthRecordEntity>>

    @Query("SELECT * FROM health_records WHERE cowId = :cowId ORDER BY date DESC")
    fun observeForCow(cowId: Long): Flow<List<HealthRecordEntity>>

    @Query("SELECT * FROM health_records WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): HealthRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: HealthRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<HealthRecordEntity>)

    @Update suspend fun update(record: HealthRecordEntity)

    @Delete suspend fun delete(record: HealthRecordEntity)
}

@Dao
interface VaccinationDao {
    @Query("SELECT * FROM vaccinations ORDER BY nextDueDate ASC")
    fun observeAll(): Flow<List<VaccinationEntity>>

    @Query("SELECT * FROM vaccinations WHERE cowId = :cowId ORDER BY nextDueDate ASC")
    fun observeForCow(cowId: Long): Flow<List<VaccinationEntity>>

    @Query("SELECT * FROM vaccinations WHERE completed = 0 ORDER BY nextDueDate ASC")
    fun observeUpcoming(): Flow<List<VaccinationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vaccination: VaccinationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(vaccinations: List<VaccinationEntity>)

    @Update suspend fun update(vaccination: VaccinationEntity)
}

@Dao
interface FarmNotificationDao {
    @Query("SELECT * FROM notifications ORDER BY dueDate ASC")
    fun observeAll(): Flow<List<FarmNotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notification: FarmNotificationEntity): Long

    @Update suspend fun update(notification: FarmNotificationEntity)
}

@Dao
interface MarketInsightDao {
    @Query("SELECT * FROM market_insights ORDER BY id ASC")
    fun observeAll(): Flow<List<MarketInsightEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(insight: MarketInsightEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(insights: List<MarketInsightEntity>)

    @Update suspend fun update(insight: MarketInsightEntity)
}

@Dao
interface FeedPriceDao {
    @Query("SELECT * FROM feed_prices ORDER BY name ASC")
    fun observeAll(): Flow<List<FeedPriceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(feed: FeedPriceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(feed: List<FeedPriceEntity>)
}

@Dao
interface WatchlistDao {
    @Query("SELECT * FROM watchlist_items ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<WatchlistItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: WatchlistItemEntity): Long

    @Delete suspend fun delete(item: WatchlistItemEntity)
}

@Dao
interface TrendHistoryDao {
    @Query("SELECT * FROM trend_history ORDER BY date ASC")
    fun observeAll(): Flow<List<TrendHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(history: List<TrendHistoryEntity>)
}

@Database(
    entities = [
        CowEntity::class,
        IncomeEntity::class,
        ExpenseEntity::class,
        FarmSettingsEntity::class,
        ReminderEntity::class,
        PaymentEntity::class,
        HealthRecordEntity::class,
        VaccinationEntity::class,
        FarmNotificationEntity::class,
        MarketInsightEntity::class,
        FeedPriceEntity::class,
        WatchlistItemEntity::class,
        TrendHistoryEntity::class
    ],
    version = 3,
    exportSchema = true
)
@TypeConverters(EnumConverters::class)
abstract class KsheeraDatabase : RoomDatabase() {
    abstract fun cowDao(): CowDao
    abstract fun incomeDao(): IncomeDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun settingsDao(): SettingsDao
    abstract fun reminderDao(): ReminderDao
    abstract fun paymentDao(): PaymentDao
    abstract fun healthRecordDao(): HealthRecordDao
    abstract fun vaccinationDao(): VaccinationDao
    abstract fun farmNotificationDao(): FarmNotificationDao
    abstract fun marketInsightDao(): MarketInsightDao
    abstract fun feedPriceDao(): FeedPriceDao
    abstract fun watchlistDao(): WatchlistDao
    abstract fun trendHistoryDao(): TrendHistoryDao

    companion object {
        @Volatile private var instance: KsheeraDatabase? = null

        fun get(context: Context): KsheeraDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(context, KsheeraDatabase::class.java, "ksheera_sagara.db")
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
    }
}
