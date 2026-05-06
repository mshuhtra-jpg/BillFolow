package com.mo.billfollow

data class IncomeItem(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val amount: Double,
    val createdAt: Long = System.currentTimeMillis()
)

data class ExpenseItem(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val amount: Double,
    val category: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class SubscriptionItem(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val amount: Double,
    val dueDay: Int,
    val createdAt: Long = System.currentTimeMillis()
)

data class MonthData(
    val monthKey: String,
    val incomes: MutableList<IncomeItem> = mutableListOf(),
    val expenses: MutableList<ExpenseItem> = mutableListOf(),
    val subscriptions: MutableList<SubscriptionItem> = mutableListOf()
)

data class AppSettings(
    val biometricEnabled: Boolean = false
)

data class AppData(
    val userName: String = "",
    val userEmail: String = "",
    val settings: AppSettings = AppSettings(),
    val months: MutableMap<String, MonthData> = mutableMapOf()
)

data class MonthSummary(
    val monthKey: String,
    val incomeTotal: Double,
    val expenseTotal: Double,
    val subscriptionTotal: Double,
    val totalSpent: Double,
    val balance: Double
)