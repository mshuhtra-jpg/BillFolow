package com.mo.billfollow

import android.content.Context
import com.google.gson.Gson
import java.text.SimpleDateFormat
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale

object AppStorage {
    private const val PREFS_NAME = "billfollow_prefs"
    private const val APP_DATA_KEY = "app_data"
    private val gson = Gson()

    fun load(context: Context): AppData {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(APP_DATA_KEY, null) ?: return AppData()
        return try {
            gson.fromJson(json, AppData::class.java) ?: AppData()
        } catch (_: Exception) {
            AppData()
        }
    }

    fun save(context: Context, appData: AppData) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(APP_DATA_KEY, gson.toJson(appData)).apply()
    }

    fun hasUserProfile(context: Context): Boolean {
        val data = load(context)
        return data.userName.isNotBlank() || data.userEmail.isNotBlank()
    }

    fun setUserProfile(context: Context, name: String, email: String) {
        val data = load(context)
        save(
            context,
            data.copy(
                userName = name.trim(),
                userEmail = email.trim()
            )
        )
    }

    fun getUserName(context: Context): String = load(context).userName
    fun getUserEmail(context: Context): String = load(context).userEmail

    fun setBiometricEnabled(context: Context, enabled: Boolean) {
        val data = load(context)
        save(context, data.copy(settings = data.settings.copy(biometricEnabled = enabled)))
    }

    fun isBiometricEnabled(context: Context): Boolean {
        return load(context).settings.biometricEnabled
    }

    private fun ensureMonth(data: AppData, monthKey: String): MonthData {
        val existing = data.months[monthKey]
        if (existing != null) return existing
        val newMonth = MonthData(monthKey = monthKey)
        data.months[monthKey] = newMonth
        return newMonth
    }

    fun addIncome(context: Context, monthKey: String, title: String, amount: Double) {
        val data = load(context)
        val month = ensureMonth(data, monthKey)
        month.incomes.add(
            IncomeItem(
                title = title.ifBlank { "Income" },
                amount = amount
            )
        )
        save(context, data)
    }

    fun addExpense(context: Context, monthKey: String, title: String, amount: Double, category: String) {
        val data = load(context)
        val month = ensureMonth(data, monthKey)
        month.expenses.add(
            ExpenseItem(
                title = title.ifBlank { "Expense" },
                amount = amount,
                category = category.ifBlank { "General" }
            )
        )
        save(context, data)
    }

    fun addSubscription(context: Context, monthKey: String, title: String, amount: Double, dueDay: Int) {
        val data = load(context)
        val month = ensureMonth(data, monthKey)
        month.subscriptions.add(
            SubscriptionItem(
                title = title.ifBlank { "Subscription" },
                amount = amount,
                dueDay = dueDay
            )
        )
        save(context, data)
    }

    fun getMonthData(context: Context, monthKey: String): MonthData {
        val data = load(context)
        return data.months[monthKey] ?: MonthData(monthKey)
    }

    fun getMonthSummary(context: Context, monthKey: String): MonthSummary {
        val month = getMonthData(context, monthKey)
        val incomeTotal = month.incomes.sumOf { it.amount }
        val expenseTotal = month.expenses.sumOf { it.amount }
        val subscriptionTotal = month.subscriptions.sumOf { it.amount }
        val totalSpent = expenseTotal + subscriptionTotal
        return MonthSummary(
            monthKey = monthKey,
            incomeTotal = incomeTotal,
            expenseTotal = expenseTotal,
            subscriptionTotal = subscriptionTotal,
            totalSpent = totalSpent,
            balance = incomeTotal - totalSpent
        )
    }

    fun getLast12MonthKeys(): List<String> {
        return try {
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM")
            val now = YearMonth.now()
            (11 downTo 0).map { offset ->
                now.minusMonths(offset.toLong()).format(formatter)
            }
        } catch (_: Exception) {
            val format = SimpleDateFormat("yyyy-MM", Locale.US)
            val cal = Calendar.getInstance()
            val result = mutableListOf<String>()
            for (i in 11 downTo 0) {
                val c = cal.clone() as Calendar
                c.add(Calendar.MONTH, -i)
                result.add(format.format(c.time))
            }
            result
        }
    }
}

fun currentMonthKey(): String {
    return try {
        YearMonth.now().format(DateTimeFormatter.ofPattern("yyyy-MM"))
    } catch (_: Exception) {
        SimpleDateFormat("yyyy-MM", Locale.US).format(Calendar.getInstance().time)
    }
}

fun formatMoney(value: Double): String {
    val text = String.format(Locale.US, "%.2f", value)
    return if (text.endsWith(".00")) text.dropLast(3) else text
}