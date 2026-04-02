package com.example.cashregisterapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.cashregisterapp.ui.screens.HistoryScreen
import com.example.cashregisterapp.ui.screens.MainScreen
import com.example.cashregisterapp.ui.screens.ManagerScreen
import com.example.cashregisterapp.ui.screens.RestockScreen
import com.example.cashregisterapp.ui.theme.CashRegisterAppTheme
import com.example.cashregisterapp.viewmodel.CashRegisterViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: CashRegisterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CashRegisterAppTheme {
                CashRegisterApp(viewModel = viewModel)
            }
        }
    }
}

object AppRoutes {
    const val MAIN = "main"
    const val MANAGER = "manager"
    const val RESTOCK = "restock"
    const val HISTORY = "history"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashRegisterApp(
    viewModel: CashRegisterViewModel
) {
    val navController = rememberNavController()
    val navBackStackEntry = navController.currentBackStackEntryAsState().value
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route ?: AppRoutes.MAIN

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = when (currentRoute) {
                            AppRoutes.MANAGER -> "Manager Dashboard"
                            AppRoutes.RESTOCK -> "Restock"
                            AppRoutes.HISTORY -> "History"
                            else -> "Cash Register"
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    if (currentRoute != AppRoutes.MAIN) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.Outlined.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                },
                actions = {
                    when (currentRoute) {
                        AppRoutes.MAIN -> {
                            IconButton(
                                onClick = {
                                    navController.navigate(AppRoutes.MANAGER) {
                                        launchSingleTop = true
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Menu,
                                    contentDescription = "Manager"
                                )
                            }
                        }

                        AppRoutes.MANAGER -> {
                            IconButton(
                                onClick = {
                                    navController.navigate(AppRoutes.RESTOCK) {
                                        launchSingleTop = true
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Inventory2,
                                    contentDescription = "Restock"
                                )
                            }
                            IconButton(
                                onClick = {
                                    navController.navigate(AppRoutes.HISTORY) {
                                        launchSingleTop = true
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.History,
                                    contentDescription = "History"
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoutes.MAIN,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppRoutes.MAIN) {
                MainScreen(
                    viewModel = viewModel,
                    onOpenManager = { navController.navigate(AppRoutes.MANAGER) }
                )
            }
            composable(AppRoutes.MANAGER) {
                ManagerScreen(
                    viewModel = viewModel,
                    onOpenRestock = { navController.navigate(AppRoutes.RESTOCK) },
                    onOpenHistory = { navController.navigate(AppRoutes.HISTORY) },
                    onBackToMain = {
                        navController.navigate(AppRoutes.MAIN) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            composable(AppRoutes.RESTOCK) {
                RestockScreen(
                    viewModel = viewModel,
                    onBackToManager = { navController.popBackStack() }
                )
            }
            composable(AppRoutes.HISTORY) {
                HistoryScreen(viewModel = viewModel)
            }
        }
    }
}
