package com.nammayantra.share

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nammayantra.share.ui.screens.BookingScreen
import com.nammayantra.share.ui.screens.HomeScreen
import com.nammayantra.share.ui.screens.LoginScreen
import com.nammayantra.share.ui.screens.MachineDetailsScreen
import com.nammayantra.share.ui.screens.OwnerDashboardScreen
import com.nammayantra.share.ui.screens.RequestStatusScreen
import com.nammayantra.share.ui.theme.NammaYantraTheme
import com.nammayantra.share.viewmodel.NammaYantraViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: NammaYantraViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NammaYantraTheme {
                val navController = rememberNavController()
                val uiState by viewModel.uiState.collectAsState()

                NavHost(navController = navController, startDestination = Routes.Login) {
                    composable(Routes.Login) {
                        LoginScreen(
                            uiState = uiState,
                            onLogin = viewModel::login,
                            onErrorShown = viewModel::clearError,
                            onLoggedIn = {
                                navController.navigate(Routes.Home) {
                                    popUpTo(Routes.Login) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(Routes.Home) {
                        HomeScreen(
                            uiState = uiState,
                            onMachineClick = { machineId -> navController.navigate(Routes.details(machineId)) },
                            onOwnerDashboardClick = { navController.navigate(Routes.OwnerDashboard) },
                            onStatusClick = { navController.navigate(Routes.RequestStatus) }
                        )
                    }

                    composable(
                        route = Routes.Details,
                        arguments = listOf(navArgument("machineId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val machineId = backStackEntry.arguments?.getString("machineId").orEmpty()
                        MachineDetailsScreen(
                            machine = uiState.machines.firstOrNull { it.id == machineId },
                            onBack = navController::popBackStack,
                            onRequestBooking = { navController.navigate(Routes.booking(machineId)) }
                        )
                    }

                    composable(
                        route = Routes.Booking,
                        arguments = listOf(navArgument("machineId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val machineId = backStackEntry.arguments?.getString("machineId").orEmpty()
                        BookingScreen(
                            machine = uiState.machines.firstOrNull { it.id == machineId },
                            isLoading = uiState.isLoading,
                            errorMessage = uiState.errorMessage,
                            calculatePrice = viewModel::calculatePrice,
                            onBack = navController::popBackStack,
                            onErrorShown = viewModel::clearError,
                            onRequestBooking = { machine, date, duration ->
                                viewModel.requestBooking(machine, date, duration)
                                navController.navigate(Routes.RequestStatus)
                            }
                        )
                    }

                    composable(Routes.RequestStatus) {
                        RequestStatusScreen(
                            uiState = uiState,
                            onBackHome = {
                                navController.navigate(Routes.Home) {
                                    popUpTo(Routes.Home) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(Routes.OwnerDashboard) {
                        OwnerDashboardScreen(
                            uiState = uiState,
                            onBack = navController::popBackStack,
                            onAddMachine = viewModel::addMachine,
                            onUpdateStatus = viewModel::updateRequestStatus,
                            onErrorShown = viewModel::clearError
                        )
                    }
                }
            }
        }
    }
}

object Routes {
    const val Login = "login"
    const val Home = "home"
    const val Details = "details/{machineId}"
    const val Booking = "booking/{machineId}"
    const val RequestStatus = "request-status"
    const val OwnerDashboard = "owner-dashboard"

    fun details(machineId: String) = "details/$machineId"
    fun booking(machineId: String) = "booking/$machineId"
}
