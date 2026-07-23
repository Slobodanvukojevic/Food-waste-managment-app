package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.SurpriseBag
import com.example.ui.viewmodel.OrderViewModel
import com.example.ui.viewmodel.RestaurantViewModel
import com.example.ui.viewmodel.UserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchTab(
    restaurantViewModel: RestaurantViewModel,
    orderViewModel: OrderViewModel,
    userViewModel: UserViewModel,
    isTablet: Boolean = false,
    isMapView: Boolean,
    onNavigateToProfile: () -> Unit
) {
    val restaurants by restaurantViewModel.restaurants.collectAsStateWithLifecycle()
    val userLat by restaurantViewModel.userLatitude.collectAsStateWithLifecycle()
    val locationMode by restaurantViewModel.locationMode.collectAsStateWithLifecycle()
    val userLng by restaurantViewModel.userLongitude.collectAsStateWithLifecycle()
    val radiusKm by restaurantViewModel.searchRadiusKm.collectAsStateWithLifecycle()
    val selectedCategory by restaurantViewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by restaurantViewModel.searchQuery.collectAsStateWithLifecycle()

    val selectedRestaurantId by restaurantViewModel.selectedRestaurantId.collectAsStateWithLifecycle()
    val selectedRestaurant by restaurantViewModel.selectedRestaurant.collectAsStateWithLifecycle()
    val selectedRestaurantBags by restaurantViewModel.selectedRestaurantBags.collectAsStateWithLifecycle()
    val isRefreshing by restaurantViewModel.isRefreshing.collectAsStateWithLifecycle()
    val errorMessage by restaurantViewModel.errorMessage.collectAsStateWithLifecycle()
    
    val context = LocalContext.current
    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
            restaurantViewModel.clearError()
        }
    }
    



    val lastBookedOrder by orderViewModel.lastBookedOrder.collectAsStateWithLifecycle()

    var showBookingSheet by remember { mutableStateOf<SurpriseBag?>(null) }

    LaunchedEffect(lastBookedOrder) {
        if (lastBookedOrder != null) {
            showBookingSheet = null
        }
    }

    // Overlapping Screen state check
    if (!isTablet && selectedRestaurantId != null && selectedRestaurant != null) {
        RestaurantDetailsScreen(
            restaurant = selectedRestaurant!!,
            bags = selectedRestaurantBags,
            onBack = { restaurantViewModel.selectRestaurant(null) },
            onReserve = { bag -> showBookingSheet = bag }
        )
    } else {
        PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { restaurantViewModel.refresh() },
        modifier = Modifier.fillMaxSize()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Spasi Obrok",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = FontFamily.SansSerif
                    )
                    Text(
                        text = "Sačuvaj hranu, uštedi novac.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Eco,
                        contentDescription = "Eco",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Location Search Metric Slider Card
            LocationSettingsCard(
                userLat = userLat,
                userLng = userLng,
                radiusKm = radiusKm,
                locationMode = locationMode,
                onLocationModeChange = { restaurantViewModel.setLocationMode(it) },
                onRadiusChange = { restaurantViewModel.updateRadius(it) },
                onCoordsChange = { lat, lng -> restaurantViewModel.updateCoordinates(lat, lng) }
            )

            // Text search input bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { restaurantViewModel.updateSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .testTag("restaurant_search_input"),
                placeholder = { Text("Pretraži restorane ili adrese...", fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { restaurantViewModel.updateSearchQuery("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )

            // Category list selector
            CategoryRowSelector(
                selectedCategory = selectedCategory,
                onSelect = { restaurantViewModel.updateCategory(it) }
            )

            Text(
                text = if (isMapView) "Prikaz na mapi (${restaurants.size})" else "Rezultati (${restaurants.size})",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            )

            if (isMapView) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    RestaurantMapView(
                        restaurants = restaurants,
                        userLat = userLat,
                        userLng = userLng,
                        radiusKm = radiusKm,
                        onSelectRestaurant = { restaurantViewModel.selectRestaurant(it) },
                        shakeTrigger = restaurantViewModel.shakeTrigger
                    )
                }
            } else {
                if (restaurants.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Outlined.Storefront,
                        title = "Nema restorana u blizini",
                        description = "Povećajte radijus pretrage ili promenite lokaciju da biste videli ponude."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(restaurants, key = { it.id }) { r ->
                            RestaurantCard(
                                restaurant = r,
                                onClick = { restaurantViewModel.selectRestaurant(r.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}
    // Reservation bottom sheet summary
    showBookingSheet?.let { bag ->
        BookingBottomSheet(
            bag = bag,
            isBooking = orderViewModel.isBooking.collectAsStateWithLifecycle().value,
            errorMsg = orderViewModel.bookingError.collectAsStateWithLifecycle().value,
            userViewModel = userViewModel,
            onClose = { showBookingSheet = null },
            onConfirm = { qty ->
                orderViewModel.bookSurpriseBag(bag.id, qty)
            }
        )
    }

    // Reservation Timer & Tracking Overlay popup when booking is confirmed!
    lastBookedOrder?.let { order ->
        BookingSuccessDialog(
            order = order,
            onClose = { orderViewModel.clearLastBookedOrder() }
        )
    }
}
