package com.ksheerasagara.app.logic

import com.ksheerasagara.app.data.ExpenseCategory
import com.ksheerasagara.app.data.ExpenseEntity
import com.ksheerasagara.app.data.IncomeEntity
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

object FarmCalculators {
    fun totalIncome(incomes: List<IncomeEntity>): Double = incomes.sumOf { it.totalAmount }
    fun totalExpense(expenses: List<ExpenseEntity>): Double = expenses.sumOf { it.amount }
    fun netProfit(incomes: List<IncomeEntity>, expenses: List<ExpenseEntity>): Double = totalIncome(incomes) - totalExpense(expenses)
    fun profitMargin(income: Double, profit: Double): Double = if (income > 0) (profit / income) * 100 else 0.0
    fun cowProfit(cowId: Long, incomes: List<IncomeEntity>, expenses: List<ExpenseEntity>): Double =
        incomes.filter { it.cowId == cowId }.sumOf { it.totalAmount } - expenses.filter { it.cowId == cowId }.sumOf { it.amount }

    fun categoryTotals(expenses: List<ExpenseEntity>): Map<ExpenseCategory, Double> =
        expenses.groupBy { it.category }.mapValues { entry -> entry.value.sumOf { it.amount } }
}

object InsightEngine {
    fun generate(incomes: List<IncomeEntity>, expenses: List<ExpenseEntity>, cowCount: Int): List<String> {
        if (incomes.isEmpty() && expenses.isEmpty()) return emptyList()
        val income = FarmCalculators.totalIncome(incomes)
        val expense = FarmCalculators.totalExpense(expenses)
        val margin = FarmCalculators.profitMargin(income, income - expense)
        val fodder = expenses.filter { it.category == ExpenseCategory.FODDER }.sumOf { it.amount }
        val medicine = expenses.filter { it.category == ExpenseCategory.MEDICINE }.sumOf { it.amount }
        return buildList {
            if (margin < 15 && income > 0) add("Profit margin is below 15%; review fodder, labor, and price per liter.")
            if (fodder > expense * 0.45 && expense > 0) add("Fodder is the largest cost; compare bulk purchase options this month.")
            if (medicine > expense * 0.25 && expense > 0) add("Medicine costs are unusually high; schedule a health review.")
            if (cowCount > 0 && income / cowCount < 300.0) add("Average income per active animal is low today; check milk yield trends.")
            if (isEmpty()) add("Farm finances look steady for the selected period.")
        }
    }
}

object DateRanges {
    fun today(): Pair<Long, Long> {
        val start = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        return start to start + 86_399_999L
    }

    fun thisWeek(): Pair<Long, Long> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis to cal.timeInMillis + 7 * 86_400_000L - 1
    }

    fun thisMonth(): Pair<Long, Long> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val start = cal.timeInMillis
        cal.add(Calendar.MONTH, 1)
        return start to cal.timeInMillis - 1
    }

    fun thisYear(): Pair<Long, Long> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val start = cal.timeInMillis
        cal.add(Calendar.YEAR, 1)
        return start to cal.timeInMillis - 1
    }

    fun named(name: String): Pair<Long, Long> = when (name) {
        "Daily" -> today()
        "Weekly" -> thisWeek()
        "Yearly" -> thisYear()
        else -> thisMonth()
    }
}

fun todayStartMillis(): Long = DateRanges.today().first

fun money(value: Double): String =
    NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(value)
