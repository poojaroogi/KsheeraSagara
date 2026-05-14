package com.ksheerasagara.app.logic

import com.ksheerasagara.app.data.ExpenseCategory
import com.ksheerasagara.app.data.ExpenseEntity
import com.ksheerasagara.app.data.IncomeEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FarmCalculatorsTest {
    @Test
    fun incomeTotalUsesMorningAndEveningQuantity() {
        val income = IncomeEntity(cowId = 1, date = 0, morningQuantity = 5.5, eveningQuantity = 6.0, fatPercentage = 4.5, pricePerLiter = 50.0)

        assertEquals(575.0, income.totalAmount, 0.001)
    }

    @Test
    fun netProfitSubtractsAllExpenses() {
        val incomes = listOf(
            IncomeEntity(cowId = 1, date = 0, morningQuantity = 10.0, eveningQuantity = 0.0, fatPercentage = 4.0, pricePerLiter = 50.0)
        )
        val expenses = listOf(
            ExpenseEntity(cowId = null, date = 0, category = ExpenseCategory.FODDER, description = "Feed", amount = 125.0)
        )

        assertEquals(375.0, FarmCalculators.netProfit(incomes, expenses), 0.001)
    }

    @Test
    fun profitMarginIsZeroWhenIncomeIsZero() {
        assertEquals(0.0, FarmCalculators.profitMargin(0.0, -100.0), 0.001)
    }

    @Test
    fun cowProfitUsesOnlyLinkedIncomeAndExpense() {
        val incomes = listOf(
            IncomeEntity(cowId = 1, date = 0, morningQuantity = 4.0, eveningQuantity = 4.0, fatPercentage = 4.0, pricePerLiter = 50.0),
            IncomeEntity(cowId = 2, date = 0, morningQuantity = 8.0, eveningQuantity = 0.0, fatPercentage = 4.0, pricePerLiter = 50.0)
        )
        val expenses = listOf(
            ExpenseEntity(cowId = 1, date = 0, category = ExpenseCategory.MEDICINE, description = "Medicine", amount = 100.0),
            ExpenseEntity(cowId = null, date = 0, category = ExpenseCategory.FODDER, description = "General", amount = 100.0)
        )

        assertEquals(300.0, FarmCalculators.cowProfit(1, incomes, expenses), 0.001)
    }

    @Test
    fun insightsFlagHighFodderCost() {
        val insights = InsightEngine.generate(
            incomes = listOf(IncomeEntity(cowId = 1, date = 0, morningQuantity = 10.0, eveningQuantity = 10.0, fatPercentage = 4.0, pricePerLiter = 50.0)),
            expenses = listOf(ExpenseEntity(cowId = null, date = 0, category = ExpenseCategory.FODDER, description = "Feed", amount = 700.0)),
            cowCount = 1
        )

        assertTrue(insights.any { it.contains("Fodder") })
    }
}
