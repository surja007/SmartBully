package com.cyberguardian.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cyberguardian.app.presentation.screens.dashboard.DashboardScreen
import com.cyberguardian.app.presentation.screens.debug.DebugScreen
import com.cyberguardian.app.presentation.screens.logs.LogsScreen
import com.cyberguardian.app.presentation.screens.settings.SettingsScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "dashboard"
    ) {
        composable("dashboard") {
            DashboardScreen(
                onNavigateToLogs = { navController.navigate("logs") },
                onNavigateToSettings = { navController.navigate("settings") },
                onNavigateToDebug = { navController.navigate("debug") }
            )
        }
        composable("logs") {
            LogsScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable("settings") {
            SettingsScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable("debug") {
            DebugScreen()
        }
    }
}
