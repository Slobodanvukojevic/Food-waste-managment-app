package com.savemeal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import com.savemeal.theme.SaveMealTheme
import com.savemeal.ui.screens.*
import com.savemeal.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SaveMealTheme {
                MainAppContainer(viewModel)
            }
        }
    }
}

@Composable
fun MainAppContainer(viewModel: MainViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    Scaffold(
        bottomBar = {
            if (currentUser != null) {
                NavigationBar(
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    if (currentUser!!.role == "PARTNER") {
                        NavigationBarItem(
                            selected = currentScreen == "partner_bags",
                            onClick = { viewModel.navigateTo("partner_bags") },
                            icon = { Icon(Icons.Default.List, contentDescription = "Zalihe") },
                            label = { Text("Zalihe") },
                            modifier = Modifier.testTag("tab_partner_bags")
                        )
                        NavigationBarItem(
                            selected = currentScreen == "partner_terminal",
                            onClick = { viewModel.navigateTo("partner_terminal") },
                            icon = { Icon(Icons.Default.CheckCircle, contentDescription = "Terminal") },
                            label = { Text("Terminal") },
                            modifier = Modifier.testTag("tab_partner_terminal")
                        )
                    } else {
                        NavigationBarItem(
                            selected = currentScreen == "explore",
                            onClick = { viewModel.navigateTo("explore") },
                            icon = { Icon(Icons.Default.Search, contentDescription = "Istraži") },
                            label = { Text("Istraži") },
                            modifier = Modifier.testTag("tab_explore")
                        )
                        NavigationBarItem(
                            selected = currentScreen == "orders",
                            onClick = { viewModel.navigateTo("orders") },
                            icon = { Icon(Icons.Default.List, contentDescription = "Rezervacije") },
                            label = { Text("Rezervacije") },
                            modifier = Modifier.testTag("tab_orders")
                        )
                        NavigationBarItem(
                            selected = currentScreen == "stats",
                            onClick = { viewModel.navigateTo("stats") },
                            icon = { Icon(Icons.Default.Share, contentDescription = "Eko Učinak") },
                            label = { Text("Eko") },
                            modifier = Modifier.testTag("tab_stats")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.background.copy(alpha = 0.95f)
                        )
                    )
                )
        ) {
            when (currentScreen) {
                "login" -> LoginScreen(
                    viewModel = viewModel,
                    onNavigateToRegister = { viewModel.navigateTo("register") }
                )
                "register" -> RegisterScreen(
                    viewModel = viewModel,
                    onNavigateToLogin = { viewModel.navigateTo("login") }
                )
                "explore" -> ExploreScreen(viewModel = viewModel)
                "orders" -> OrdersScreen(viewModel = viewModel)
                "stats" -> StatsScreen(viewModel = viewModel)
                "partner_bags" -> PartnerBagsScreen(viewModel = viewModel)
                "partner_terminal" -> PartnerTerminalScreen(viewModel = viewModel)
            }
        }
    }
}
