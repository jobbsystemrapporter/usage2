package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AiUsageViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                AppMainContainer()
            }
        }
    }
}

@Composable
fun AppMainContainer() {
    val navController = rememberNavController()
    val viewModel: AiUsageViewModel = viewModel()

    // Listen to backstack to show/hide bottom nav bar
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Show onboarding as the initial entry unless done
    var onboardingDone by remember { mutableStateOf(false) }

    if (!onboardingDone) {
        OnboardingScreen(onGetStartedClick = { onboardingDone = true })
    } else {
        Scaffold(
            bottomBar = {
                // Render bottom navigation unless on dedicated sub-screens (like add_usage)
                val currentRoute = currentDestination?.route
                if (currentRoute != "add_usage") {
                    NavigationBar(
                        modifier = Modifier
                            .navigationBarsPadding() // Notch/Gesture Safety rule
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .border(1.dp, BorderColor.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                            .testTag("app_bottom_nav"),
                        containerColor = DarkSurface,
                        tonalElevation = 8.dp
                    ) {
                        val items = listOf(
                            NavigationItem("dashboard", "Dashboard", Icons.Default.Dashboard, "tab_dashboard"),
                            NavigationItem("sessions", "Sessions", Icons.Default.Schedule, "tab_sessions"),
                            NavigationItem("history", "History", Icons.Default.History, "tab_history"),
                            NavigationItem("alerts", "Alerts", Icons.Default.NotificationsActive, "tab_alerts"),
                            NavigationItem("settings", "Settings", Icons.Default.Settings, "tab_settings")
                        )

                        items.forEach { item ->
                            val isSelected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.label,
                                        tint = if (isSelected) PrimaryNeon else TextSecondary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        fontSize = 11.sp,
                                        color = if (isSelected) PrimaryNeon else TextSecondary,
                                        fontWeight = if (isSelected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = PrimaryNeon.copy(alpha = 0.15f)
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "dashboard",
                modifier = Modifier
                    .fillMaxSize()
                    .background(DarkBg)
                    .padding(innerPadding)
            ) {
                composable("dashboard") {
                    DashboardScreen(
                        viewModel = viewModel,
                        onStartSessionClick = { navController.navigate("sessions") },
                        onAddUsageClick = { navController.navigate("add_usage") },
                        onNavigateToSettings = { navController.navigate("settings") }
                    )
                }
                
                composable("sessions") {
                    SessionsScreen(viewModel = viewModel)
                }
                
                composable("history") {
                    HistoryScreen(
                        viewModel = viewModel,
                        onAddUsageClick = { navController.navigate("add_usage") }
                    )
                }
                
                composable("alerts") {
                    AlertsScreen(viewModel = viewModel)
                }
                
                composable("settings") {
                    SettingsScreen(viewModel = viewModel)
                }

                composable("add_usage") {
                    AddUsageScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

data class NavigationItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val testTag: String
)
