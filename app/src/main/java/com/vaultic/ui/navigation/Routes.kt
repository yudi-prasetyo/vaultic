package com.vaultic.ui.navigation

sealed class Screen(val route: String, val title: String) {
    object Scanner : Screen("scanner", "Scanner")
    object Dashboard : Screen("dashboard", "Dashboard")
    object Income : Screen("income", "Income")
    object Settings : Screen("settings", "Settings")
}

val bottomNavItems = listOf(
    Screen.Scanner,
    Screen.Dashboard,
    Screen.Income,
    Screen.Settings
)
