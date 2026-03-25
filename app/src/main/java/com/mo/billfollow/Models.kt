package com.mo.billfollow

data class IncomeItem(
    val name: String,
    val amount: Double
)

data class ExpenseItem(
    val name: String,
    val amount: Double,
    val dueText: String = ""
)

data class SubscriptionItem(
    val name: String,
    val amount: Double,
    val dueText: String = ""
)