package com.example

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.data.local.AppDatabase
import com.example.data.repository.OrderRepository
import com.example.data.repository.RestaurantRepository
import com.example.ui.fragments.RestaurantDetailFragment
import com.example.ui.fragments.RestaurantListFragment
import com.example.ui.viewmodel.OrderViewModel
import com.example.ui.viewmodel.RestaurantViewModel
import com.example.ui.viewmodel.ViewModelFactory
import kotlinx.coroutines.launch

import com.example.data.repository.UserRepository
import com.example.ui.viewmodel.UserViewModel

class MainActivity : FragmentActivity() {

    private lateinit var database: AppDatabase
    private lateinit var restaurantRepository: RestaurantRepository
    private lateinit var orderRepository: OrderRepository
    private lateinit var userRepository: UserRepository
    private lateinit var restaurantViewModel: RestaurantViewModel
    private lateinit var orderViewModel: OrderViewModel
    private lateinit var userViewModel: UserViewModel

    var isTablet: Boolean = false
        private set

    // Modular helpers
    private lateinit var shakeDetector: com.example.util.ShakeDetector
    private lateinit var locationTracker: com.example.util.LocationTracker
    private lateinit var notificationHelper: com.example.util.NotificationHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        com.example.util.ServerConfig.init(this)

        // Initialize local database and repositories safely
        database = AppDatabase.getDatabase(this)
        restaurantRepository = RestaurantRepository(database.restaurantDao())
        orderRepository = OrderRepository(database.orderDao(), restaurantRepository)
        userRepository = UserRepository(database.userDao(), this)

        // ViewModel Factory Binding
        val factory = ViewModelFactory(restaurantRepository, orderRepository, userRepository)
        restaurantViewModel = ViewModelProvider(this, factory)[RestaurantViewModel::class.java]
        orderViewModel = ViewModelProvider(this, factory)[OrderViewModel::class.java]
        userViewModel = ViewModelProvider(this, factory)[UserViewModel::class.java]

        // Load responsive XML layout
        setContentView(R.layout.activity_main)

        // Determine tablet vs phone via layout configurations
        isTablet = findViewById<View>(R.id.fragment_container_detail) != null

        // Initialize modular helpers
        notificationHelper = com.example.util.NotificationHelper(this)
        notificationHelper.createNotificationChannel()

        shakeDetector = com.example.util.ShakeDetector(this) {
            restaurantViewModel.triggerShake()
        }

        locationTracker = com.example.util.LocationTracker(this) { lat, lng ->
            restaurantViewModel.updateCoordinates(lat, lng, fromGps = true)
        }

        // Set initial location mode dynamically based on system permission state
        val hasFineLocation = androidx.core.content.ContextCompat.checkSelfPermission(
            this,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        val hasCoarseLocation = androidx.core.content.ContextCompat.checkSelfPermission(
            this,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        if (hasFineLocation || hasCoarseLocation) {
            restaurantViewModel.setLocationMode(com.example.ui.viewmodel.RestaurantViewModel.LocationMode.GPS)
        } else {
            restaurantViewModel.setLocationMode(com.example.ui.viewmodel.RestaurantViewModel.LocationMode.MANUAL)
        }

        setupFragments(savedInstanceState)
        observeViewModelFlows()
    }

    private fun setupFragments(savedInstanceState: Bundle?) {
        if (savedInstanceState == null) {
            if (isTablet) {
                // Tablet Dual-pane configuration
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container_list, RestaurantListFragment())
                    .replace(R.id.fragment_container_detail, RestaurantDetailFragment())
                    .commit()
            } else {
                // Smartphone single-pane configuration
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, RestaurantListFragment())
                    .commit()
            }
        }

        // Keep ViewModel selected state synchronized with Fragment backstack
        supportFragmentManager.addOnBackStackChangedListener {
            if (!isTablet) {
                val currentFrag = supportFragmentManager.findFragmentById(R.id.fragment_container)
                if (currentFrag is RestaurantListFragment && restaurantViewModel.selectedRestaurantId.value != null) {
                    restaurantViewModel.selectRestaurant(null)
                }
            }
        }
    }

    private fun observeViewModelFlows() {
        // Collect current user to update the orderViewModel dynamic user ID association
        lifecycleScope.launch {
            userViewModel.currentUser.collect { user ->
                if (user != null) {
                    orderViewModel.setUserId(user.id)
                } else {
                    // Fall back to default guest user ID if not authenticated
                    orderViewModel.setUserId(999L)
                }
            }
        }

        // Collect location mode to dynamically start or stop GPS updates in active foreground state
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.RESUMED) {
                restaurantViewModel.locationMode.collect { mode ->
                    if (mode == com.example.ui.viewmodel.RestaurantViewModel.LocationMode.GPS) {
                        locationTracker.startTracking()
                    } else {
                        locationTracker.stopTracking()
                    }
                }
            }
        }

        // Collect Selected Restaurant transitions for responsive fragment presentation
        lifecycleScope.launch {
            restaurantViewModel.selectedRestaurantId.collect { id ->
                if (id != null) {
                    if (!isTablet) {
                        val currentFrag = supportFragmentManager.findFragmentById(R.id.fragment_container)
                        if (currentFrag !is RestaurantDetailFragment) {
                            supportFragmentManager.beginTransaction()
                                .replace(R.id.fragment_container, RestaurantDetailFragment())
                                .addToBackStack(null)
                                .commit()
                        }
                    } else {
                        // Already side-by-side; reload detail fragment to update the active restaurant ID
                        supportFragmentManager.beginTransaction()
                            .replace(R.id.fragment_container_detail, RestaurantDetailFragment())
                            .commit()
                    }
                } else {
                    if (!isTablet) {
                        val currentFrag = supportFragmentManager.findFragmentById(R.id.fragment_container)
                        if (currentFrag is RestaurantDetailFragment) {
                            supportFragmentManager.popBackStack()
                        }
                    } else {
                        // On tablets, clear selected detail or keep placeholder
                        val currentFrag = supportFragmentManager.findFragmentById(R.id.fragment_container_detail)
                        if (currentFrag !is RestaurantDetailFragment) {
                            supportFragmentManager.beginTransaction()
                                .replace(R.id.fragment_container_detail, RestaurantDetailFragment())
                                .commit()
                        }
                    }
                }
            }
        }

        // Collect Successful Order bookings and dispatch native push notifications
        lifecycleScope.launch {
            orderViewModel.bookingSuccessEvent.collect { order ->
                notificationHelper.postNotification(
                    title = "Uspešna rezervacija! 🍲",
                    message = "Uspešno ste rezervisali ${order.quantity}x '${order.surpriseBagName}' u '${order.restaurantName}'. Kod: ${order.pickupCode}."
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Register shake accelerometer detector
        shakeDetector.start()
    }

    override fun onPause() {
        super.onPause()
        // Unregister shake accelerometer detector
        shakeDetector.stop()
        // Stop real-time location updates
        locationTracker.stopTracking()
    }
}
