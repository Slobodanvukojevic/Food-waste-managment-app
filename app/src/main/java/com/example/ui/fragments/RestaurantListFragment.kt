package com.example.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.OrderViewModel
import com.example.ui.viewmodel.RestaurantViewModel
import com.example.ui.viewmodel.UserViewModel
import com.example.ui.screens.MainAppScreen

class RestaurantListFragment : Fragment() {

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
                    Surface(modifier = Modifier.fillMaxSize()) {
                        MainAppScreen(
                            restaurantViewModel = restaurantViewModel,
                            orderViewModel = orderViewModel,
                            userViewModel = userViewModel,
                            isTablet = (activity as? com.example.MainActivity)?.isTablet ?: false
                        )
                    }
                }
            }
        }
    }
}
