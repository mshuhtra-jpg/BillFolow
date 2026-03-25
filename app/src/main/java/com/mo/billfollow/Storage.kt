package com.mo.billfollow

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object StorageManager {

    private const val PREF_NAME = "billflow_prefs"
    private const val KEY_INCOMES = "incomes"
    private const val KEY_EXPENSES = "expenses"
    private const val KEY_SUBSCRIPTIONS = "subscriptions"

    private val gson = Gson()

    fun saveIncomes(context: Context, incomes: List<IncomeItem>) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_INCOMES, gson.toJson(incomes)).apply()
    }

    fun loadIncomes(context: Context): MutableList<IncomeItem> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_INCOMES, null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<IncomeItem>>() {}.type
        return gson.fromJson(json, type) ?: mutableListOf()
    }

    fun saveExpenses(context: Context, expenses: List<ExpenseItem>) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_EXPENSES, gson.toJson(expenses)).apply()
    }

    fun loadExpenses(context: Context): MutableList<ExpenseItem> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_EXPENSES, null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<ExpenseItem>>() {}.type
        return gson.fromJson(json, type) ?: mutableListOf()
    }

    fun saveSubscriptions(context: Context, subscriptions: List<SubscriptionItem>) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_SUBSCRIPTIONS, gson.toJson(subscriptions)).apply()
    }

    fun loadSubscriptions(context: Context): MutableList<SubscriptionItem> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_SUBSCRIPTIONS, null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<SubscriptionItem>>() {}.type
        return gson.fromJson(json, type) ?: mutableListOf()
    }
}