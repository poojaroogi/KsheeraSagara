package com.ksheerasagara.app.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.After
import org.junit.Before
import org.junit.Test

class KsheeraDatabaseTest {
    private lateinit var db: KsheeraDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, KsheeraDatabase::class.java).build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun deactivatedCowKeepsHistoricalIncome() = runTest {
        val cowId = db.cowDao().insert(CowEntity(name = "Ganga", breed = "Jersey", ageYears = 4, type = CattleType.COW, purchasePrice = 1.0, purchaseDate = 0))
        db.incomeDao().insert(IncomeEntity(cowId = cowId, date = 0, morningQuantity = 1.0, eveningQuantity = 1.0, fatPercentage = 4.0, pricePerLiter = 50.0))
        val cow = db.cowDao().observeAll().first().first()

        db.cowDao().update(cow.copy(isActive = false))

        assertEquals(0, db.cowDao().observeActive().first().size)
        assertEquals(1, db.incomeDao().observeAll().first().size)
    }

    @Test
    fun expenseCanBeGeneralOrCowLinked() = runTest {
        val cowId = db.cowDao().insert(CowEntity(name = "Lakshmi", breed = "Murrah", ageYears = 5, type = CattleType.BUFFALO, purchasePrice = 1.0, purchaseDate = 0))
        db.expenseDao().insert(ExpenseEntity(cowId = null, date = 0, category = ExpenseCategory.FODDER, description = "General", amount = 50.0))
        db.expenseDao().insert(ExpenseEntity(cowId = cowId, date = 0, category = ExpenseCategory.MEDICINE, description = "Linked", amount = 25.0))

        assertEquals(2, db.expenseDao().observeAll().first().size)
    }
}
