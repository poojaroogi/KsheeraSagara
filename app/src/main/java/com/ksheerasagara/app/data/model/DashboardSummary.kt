package com.ksheerasagara.app.data.model

data class DashboardSummary(
    val totalMilkProduction: Double = 0.0,
    val monthlyIncome: Double = 0.0,
    val monthlyExpenses: Double = 0.0,
    val netProfit: Double = 0.0,
    val averageMilkYield: Double = 0.0,
    val duePaymentsTotal: Double = 0.0,
    val mostProfitableCattleId: Long? = null
)
