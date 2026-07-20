package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.viewmodel.OrderViewModel
import com.example.ui.viewmodel.RestaurantViewModel
import com.example.ui.viewmodel.UserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    restaurantViewModel: RestaurantViewModel,
    orderViewModel: OrderViewModel,
    userViewModel: UserViewModel,
    isTablet: Boolean = false
) {
    var currentTab by remember { mutableStateOf("PRETRAGA") }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentTab == "PRETRAGA",
                    onClick = { currentTab = "PRETRAGA" },
                    icon = { Icon(Icons.Filled.Search, contentDescription = "Pretraga") },
                    label = { Text("Pretraga", fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.testTag("nav_search")
                )
                NavigationBarItem(
                    selected = currentTab == "MAPA",
                    onClick = { currentTab = "MAPA" },
                    icon = { Icon(Icons.Filled.Map, contentDescription = "Mapa") },
                    label = { Text("Mapa", fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.testTag("nav_map")
                )
                NavigationBarItem(
                    selected = currentTab == "PORUDZBINE",
                    onClick = { currentTab = "PORUDZBINE" },
                    icon = { Icon(Icons.Filled.ReceiptLong, contentDescription = "Porudžbine") },
                    label = { Text("Porudžbine", fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.testTag("nav_orders")
                )
                NavigationBarItem(
                    selected = currentTab == "PROFIL",
                    onClick = { currentTab = "PROFIL" },
                    icon = { Icon(Icons.Filled.Person, contentDescription = "Profil") },
                    label = { Text("Profil", fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.testTag("nav_profile")
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (currentTab) {
                "PRETRAGA" -> SearchTab(
                    restaurantViewModel = restaurantViewModel,
                    orderViewModel = orderViewModel,
                    userViewModel = userViewModel,
                    isTablet = isTablet,
                    isMapView = false,
                    onNavigateToProfile = { currentTab = "PROFIL" }
                )
                "MAPA" -> SearchTab(
                    restaurantViewModel = restaurantViewModel,
                    orderViewModel = orderViewModel,
                    userViewModel = userViewModel,
                    isTablet = isTablet,
                    isMapView = true,
                    onNavigateToProfile = { currentTab = "PROFIL" }
                )
                "PORUDZBINE" -> OrdersTab(
                    orderViewModel = orderViewModel,
                    userViewModel = userViewModel,
                    onNavigateToProfile = { currentTab = "PROFIL" }
                )
                "PROFIL" -> ProfileTab(userViewModel)
            }
        }
    }
}
