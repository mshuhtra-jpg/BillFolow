package com.mo.billfollow

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Transactions : Screen("transactions")
    object Reports : Screen("reports")
    object More : Screen("more")
}