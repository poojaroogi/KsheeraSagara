package com.ksheerasagara.app.domain

import com.ksheerasagara.app.data.CowEntity
import com.ksheerasagara.app.data.ExpenseEntity
import com.ksheerasagara.app.data.IncomeEntity
import com.ksheerasagara.app.data.PaymentEntity
import com.ksheerasagara.app.data.PaymentStatus
import com.ksheerasagara.app.data.model.DashboardSummary

object InsightsCalculator {
    fun summarize(
        cattle: List<CowEntity>,
        incomes: List<IncomeEntity>,
        expenses: List<ExpenseEntity>,
        payments: List<PaymentEntity>
    ): DashboardSummary {
        val milkProduction = incomes.sumOf { it.morningQuantity + it.eveningQuantity }
        val income = incomes.sumOf { it.totalAmount }
        val expense = expenses.sumOf { it.amount }
        val duePayments = payments.filter { it.status == PaymentStatus.PENDING || it.status == PaymentStatus.OVERDUE }.sumOf { it.amount }
        val averageYield = if (cattle.isEmpty()) 0.0 else milkProduction / cattle.size
        val profitableId = cattle.maxByOrNull { cattleItem ->
            incomes.filter { it.cowId == cattleItem.id }.sumOf { it.totalAmount } -
                expenses.filter { it.cowId == cattleItem.id }.sumOf { it.amount }
        }?.id
        return DashboardSummary(
            totalMilkProduction = milkProduction,
            monthlyIncome = income,
            monthlyExpenses = expense,
            netProfit = income - expense,
            averageMilkYield = averageYield,
            duePaymentsTotal = duePayments,
            mostProfitableCattleId = profitableId
        )
    }
}
