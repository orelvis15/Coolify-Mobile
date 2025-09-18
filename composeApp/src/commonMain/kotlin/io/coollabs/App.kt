package io.coollabs

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.savedstate.read
import io.coollabs.screens.configuration.SettingsScreen
import io.coollabs.screens.dashboard.DashboardScreen
import io.coollabs.screens.instances.AddInstanceScreen
import io.coollabs.screens.instances.EditInstanceScreen
import io.coollabs.screens.instances.InstancesScreen
import io.coollabs.theme.AppTheme

@Composable
fun App() {
    val navController = rememberNavController()

    AppTheme {
        NavHost(
            navController = navController,
            startDestination = "instances"
        ) {
            composable("instances") {
                InstancesScreen(navController = navController)
            }
            composable("add_instance") {
                AddInstanceScreen(navController = navController)
            }
            composable("edit_instance/{instanceId}") { backStackEntry ->
                val instanceId = backStackEntry.arguments?.read { getStringOrNull("instanceId") }
                EditInstanceScreen(
                    navController = navController,
                    instanceId = instanceId
                )
            }
            composable("settings") {
                SettingsScreen(navController = navController)
            }
            composable("dashboard/{instanceId}") { backStackEntry ->
                val instanceId = backStackEntry.arguments?.read { getStringOrNull("instanceId") }
                DashboardScreen(
                    navController = navController,
                    instanceId = instanceId
                )
            }
        }
    }
}