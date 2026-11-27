package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.ui.components.BottomNavigationBar
import com.example.myapplication.ui.screens.*
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.viewmodel.PocketWiseViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: PocketWiseViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val navBackStackEntry = navController.currentBackStackEntryAsState().value
                    val currentRoute = navBackStackEntry?.destination?.route

                    // Access Control Enforcement: Redirect to Lock screen if not signed in
                    LaunchedEffect(viewModel.isLoggedIn, currentRoute) {
                        if (currentRoute != null && currentRoute != "splash" && currentRoute != "lock") {
                            if (!viewModel.isLoggedIn) {
                                navController.navigate("lock") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        }
                    }

                    val startDestination = "splash"
                    val showBottomBar = viewModel.isLoggedIn && currentRoute in listOf("home", "transactions", "summary", "settings")

                    Scaffold(
                        bottomBar = {
                            if (showBottomBar) {
                                BottomNavigationBar(navController = navController)
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = startDestination,
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            composable("splash") {
                                SplashScreen(
                                    onTimeout = {
                                        val next = if (!viewModel.isLoggedIn) "lock"
                                        else if (viewModel.isPinLocked && !viewModel.unlockedState.value) "pin_lock"
                                        else "home"
                                        navController.navigate(next) {
                                            popUpTo("splash") { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable("lock") {
                                LockScreen(
                                    viewModel = viewModel,
                                    onAuthSuccess = {
                                        navController.navigate("home") {
                                            popUpTo("lock") { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable("pin_lock") {
                                PinLockScreen(
                                    viewModel = viewModel,
                                    onUnlocked = {
                                        navController.navigate("home") {
                                            popUpTo("pin_lock") { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable("home") {
                                HomeScreen(
                                    viewModel = viewModel,
                                    onNavigateToAddExpense = { navController.navigate("add_expense") },
                                    onNavigateToAddIncome = { navController.navigate("add_income") },
                                    onNavigateToTransactions = { navController.navigate("transactions") },
                                    onNavigateToSummary = { navController.navigate("summary") },
                                    onNavigateToPremium = { navController.navigate("premium") },
                                    onTransactionClick = { tx ->
                                        navController.navigate("edit_transaction/${tx.id}")
                                    }
                                )
                            }

                            composable("transactions") {
                                TransactionsScreen(
                                    viewModel = viewModel,
                                    onTransactionClick = { tx ->
                                        navController.navigate("edit_transaction/${tx.id}")
                                    }
                                )
                            }

                            composable("add_expense") {
                                AddExpenseScreen(
                                    viewModel = viewModel,
                                    onSaveComplete = {
                                        navController.popBackStack()
                                    }
                                )
                            }

                            composable("add_income") {
                                AddIncomeScreen(
                                    viewModel = viewModel,
                                    onSaveComplete = {
                                        navController.popBackStack()
                                    }
                                )
                            }

                            composable(
                                route = "edit_transaction/{id}",
                                arguments = listOf(navArgument("id") { type = NavType.LongType })
                            ) { backStackEntry ->
                                val id = backStackEntry.arguments?.getLong("id") ?: 0L
                                EditTransactionScreen(
                                    viewModel = viewModel,
                                    transactionId = id,
                                    onSaveComplete = {
                                        navController.popBackStack()
                                    }
                                )
                            }

                            composable("summary") {
                                SummaryScreen(viewModel = viewModel)
                            }

                            composable("settings") {
                                SettingsScreen(
                                    viewModel = viewModel,
                                    onNavigateToPremium = { navController.navigate("premium") },
                                    onLogout = {
                                        navController.navigate("lock") {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable("premium") {
                                PremiumScreen(
                                    viewModel = viewModel,
                                    onUpgraded = {
                                        navController.popBackStack()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
