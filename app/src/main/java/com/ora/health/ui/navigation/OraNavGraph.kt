package com.ora.health.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Person
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.ora.health.ui.calendar.CalendarScreen
import com.ora.health.ui.insights.InsightsScreen
import com.ora.health.ui.onboarding.OnboardingScreen
import com.ora.health.ui.settings.SettingsScreen
import com.ora.health.ui.sync.BackupSyncScreen
import com.ora.health.ui.today.TodayScreen

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Today : Screen("today")
    object Calendar : Screen("calendar")
    object Insights : Screen("insights")
    object Settings : Screen("settings")
    object BackupSync : Screen("backup_sync")
}

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Today, "Today", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavItem(Screen.Calendar, "Calendar", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    BottomNavItem(Screen.Insights, "Insights", Icons.Filled.Insights, Icons.Outlined.Insights),
    BottomNavItem(Screen.Settings, "Me", Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun OraNavGraph(
    navController: NavHostController,
    startDestination: String,
    onLogOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onFinished = {
                    navController.navigate(Screen.Today.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Today.route) {
            TodayScreen(
                onLogClick = onLogOpen,
                onOpenCalendar = {
                    navController.navigate(Screen.Calendar.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
        composable(Screen.Calendar.route) {
            CalendarScreen(onLogClick = onLogOpen)
        }
        composable(Screen.Insights.route) {
            InsightsScreen()
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                onOpenBackup = { navController.navigate(Screen.BackupSync.route) }
            )
        }
        composable(Screen.BackupSync.route) {
            BackupSyncScreen(onBack = { navController.popBackStack() })
        }
    }
}
