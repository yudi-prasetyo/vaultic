package com.vaultic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.vaultic.presentation.dashboard.DashboardScreen
import com.vaultic.presentation.income.IncomeScreen
import com.vaultic.presentation.scanner.ScannerScreen
import com.vaultic.presentation.settings.SettingsScreen
import com.vaultic.ui.components.VaulticBottomNav
import com.vaultic.ui.navigation.Screen
import com.vaultic.ui.theme.VaulticTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VaulticTheme {
                VaulticApp()
            }
        }
    }
}

@Composable
fun VaulticApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    
    Scaffold(
        bottomBar = {
            val screens = listOf(
                Screen.Dashboard,
                Screen.Scanner,
                Screen.Income
            )
            
            VaulticBottomNav(
                navController = navController,
                currentRoute = currentDestination?.route
            )
        }
    ) { padding ->
        androidx.navigation.compose.NavHost(
            navController = navController,
            startDestination = Screen.Scanner.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Scanner.route) {
                ScannerScreen()
            }
            composable(Screen.Dashboard.route) {
                DashboardScreen()
            }
            composable(Screen.Income.route) {
                IncomeScreen()
            }
            composable(Screen.Settings.route) {
                SettingsScreen()
            }
        }
    }
}
