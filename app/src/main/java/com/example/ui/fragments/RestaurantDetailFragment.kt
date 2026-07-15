package com.example.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.OrderViewModel
import com.example.ui.viewmodel.RestaurantViewModel
import com.example.ui.viewmodel.UserViewModel
import com.example.ui.screens.RestaurantDetailsScreen
import com.example.ui.screens.BookingBottomSheet
import com.example.ui.screens.BookingSuccessDialog
import com.example.ui.screens.EmptyStateView
import com.example.data.model.SurpriseBag
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.runtime.LaunchedEffect

class RestaurantDetailFragment : Fragment() {

    private lateinit var restaurantViewModel: RestaurantViewModel
    private lateinit var orderViewModel: OrderViewModel
    private lateinit var userViewModel: UserViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val activity = requireActivity()
        restaurantViewModel = ViewModelProvider(activity)[RestaurantViewModel::class.java]
        orderViewModel = ViewModelProvider(activity)[OrderViewModel::class.java]
        userViewModel = ViewModelProvider(activity)[UserViewModel::class.java]

        return ComposeView(requireContext()).apply {
            setContent {
                MyApplicationTheme {
                    val selectedRestaurant by restaurantViewModel.selectedRestaurant.collectAsState()
                    val selectedRestaurantBags by restaurantViewModel.selectedRestaurantBags.collectAsState()
                    val isBooking by orderViewModel.isBooking.collectAsState()
                    val bookingError by orderViewModel.bookingError.collectAsState()
                    val lastBookedOrder by orderViewModel.lastBookedOrder.collectAsState()
                    
                    var showBookingSheet by remember { mutableStateOf<SurpriseBag?>(null) }

                    LaunchedEffect(lastBookedOrder) {
                        if (lastBookedOrder != null) {
                            showBookingSheet = null
                        }
                    }

                    Surface(modifier = Modifier.fillMaxSize()) {
                        if (selectedRestaurant != null) {
                            RestaurantDetailsScreen(
                                restaurant = selectedRestaurant!!,
                                bags = selectedRestaurantBags,
                                onBack = { restaurantViewModel.selectRestaurant(null) },
                                onReserve = { bag -> showBookingSheet = bag }
                            )

                            if (showBookingSheet != null) {
                                BookingBottomSheet(
                                    bag = showBookingSheet!!,
                                    isBooking = isBooking,
                                    errorMsg = bookingError,
                                    userViewModel = userViewModel,
                                    onClose = { showBookingSheet = null },
                                    onConfirm = { qty ->
                                        orderViewModel.bookSurpriseBag(showBookingSheet!!.id, qty)
                                    }
                                )
                            }

                            lastBookedOrder?.let { order ->
                                BookingSuccessDialog(
                                    order = order,
                                    onClose = { orderViewModel.clearLastBookedOrder() }
                                )
                            }
                        } else {
                            EmptyStateView(
                                icon = Icons.Outlined.Storefront,
                                title = "Izaberite ugostitelja",
                                description = "Kliknite na restoran sa liste ili na mapi da biste videli njegovu ponudu i rezervisali pakete."
                            )
                        }
                    }
                }
            }
        }
    }
}
