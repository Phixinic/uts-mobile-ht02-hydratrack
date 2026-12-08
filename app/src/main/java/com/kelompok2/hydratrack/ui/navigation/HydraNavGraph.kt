
package com.kelompok2.hydratrack.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kelompok2.hydratrack.ui.components.HydraBottomBar
import com.kelompok2.hydratrack.ui.screens.*
import com.kelompok2.hydratrack.viewmodel.HydrationViewModel
import kotlinx.coroutines.flow.collect

@Composable
fun HydraNavGraph() {

    val navController = rememberNavController()

    // One shared ViewModel
    val vm: HydrationViewModel = viewModel()

    val snackbar = remember {
        SnackbarHostState()
    }

    val backStackEntry by
    navController.currentBackStackEntryAsState()

    val currentRoute =
        backStackEntry?.destination?.route ?: "dashboard"

    val showBottomBar = currentRoute in listOf(
        "dashboard",
        "analytics",
        "riwayat",
        "profile"
    )

    // Navigation between main tabs
    fun navigateToTab(route: String) {

        if (currentRoute != route) {

            navController.navigate(route) {

                popUpTo("dashboard") {
                    saveState = true
                }

                launchSingleTop = true
                restoreState = true
            }
        }
    }

    // Messages from ViewModel
    LaunchedEffect(vm) {

        vm.pesan.collect { message ->

            snackbar.showSnackbar(message)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,

        snackbarHost = {
            SnackbarHost(snackbar)
        },

        bottomBar = {

            if (showBottomBar) {

                HydraBottomBar(
                    currentRoute = currentRoute,

                    onHomeClick = {
                        navigateToTab("dashboard")
                    },

                    onAnalyticsClick = {
                        navigateToTab("analytics")
                    },

                    onAddClick = {
                        navController.navigate(
                            "form?recordId=0"
                        )
                    },

                    onRecordsClick = {
                        navigateToTab("riwayat")
                    },

                    onProfileClick = {
                        navigateToTab("profile")
                    }
                )
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = "dashboard",
            modifier = Modifier.padding(innerPadding)
        ) {

            // DASHBOARD
            composable("dashboard") {

                DashboardScreen(
                    vm = vm,

                    onNavigateToHistory = {
                        navigateToTab("riwayat")
                    },

                    onNavigateToForm = {
                        navController.navigate(
                            "form?recordId=0"
                        )
                    },

                    onNavigateToDetail = { id ->
                        navController.navigate(
                            "detail/$id"
                        )
                    }
                )
            }

            // ANALYTICS
            composable("analytics") {

                AnalyticsScreen(
                    vm = vm
                )
            }

            // RECORDS / HISTORY
            composable("riwayat") {

                HistoryScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },

                    onNavigateToForm = {
                        navController.navigate(
                            "form?recordId=0"
                        )
                    },

                    onNavigateToDetail = { id ->
                        navController.navigate(
                            "detail/$id"
                        )
                    }
                )
            }

            // PROFILE
            composable("profile") {

                ProfileScreen(
                    vm = vm
                )
            }

            // ADD AND EDIT FORM
            composable(
                route = "form?recordId={recordId}",

                arguments = listOf(
                    navArgument("recordId") {

                        type = NavType.IntType
                        defaultValue = 0
                    }
                )
            ) { entry ->

                val recordId =
                    entry.arguments?.getInt(
                        "recordId"
                    ) ?: 0

                FormScreen(
                    recordId = recordId,

                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            // RECORD DETAIL
            composable(
                route = "detail/{id}",

                arguments = listOf(
                    navArgument("id") {

                        type = NavType.IntType
                    }
                )
            ) { entry ->

                val recordId =
                    entry.arguments?.getInt("id") ?: 0

                DetailScreen(
                    recordId = recordId,

                    onNavigateBack = {
                        navController.popBackStack()
                    },

                    onNavigateToEdit = { id ->

                        navController.navigate(
                            "form?recordId=$id"
                        )
                    }
                )
            }
        }
    }
}
