package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Restaurant
import com.example.data.model.SurpriseBag
import com.example.data.repository.RestaurantRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class RestaurantViewModel(private val repository: RestaurantRepository) : ViewModel() {

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _errorMessage.value = null
            try {
                repository.sync()
            } catch (e: Exception) {
                _errorMessage.value = "Greška pri osvežavanju: ${e.localizedMessage}"
            } finally {
                _isRefreshing.value = false
            }
        }
    }
    
    fun clearError() {
        _errorMessage.value = null
    }

    private val _shakeTrigger = MutableSharedFlow<Unit>(replay = 0)
    val shakeTrigger: SharedFlow<Unit> = _shakeTrigger.asSharedFlow()

    fun triggerShake() {
        viewModelScope.launch {
            _shakeTrigger.emit(Unit)
        }
    }

    // User Location parameters (Stateful triggers for Spatial Query)
    private val _userLatitude = MutableStateFlow(45.2555) // Novi Sad center coordinate
    val userLatitude: StateFlow<Double> = _userLatitude.asStateFlow()

    private val _userLongitude = MutableStateFlow(19.8450)
    val userLongitude: StateFlow<Double> = _userLongitude.asStateFlow()

    private val _searchRadiusKm = MutableStateFlow(5.0) // 5 KM initial radius
    val searchRadiusKm: StateFlow<Double> = _searchRadiusKm.asStateFlow()

    private val _selectedCategory = MutableStateFlow("SVE")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Highly reactive combined search stream (updates automatically whenever location, radius, category, or search text changes)
    val restaurants: StateFlow<List<Restaurant>> = combine(
        _userLatitude,
        _userLongitude,
        _searchRadiusKm,
        _selectedCategory,
        _searchQuery
    ) { lat, lng, radius, category, query ->
        SearchParameters(lat, lng, radius, category, query)
    }.flatMapLatest { params ->
        repository.searchRestaurants(
            userLat = params.lat,
            userLng = params.lng,
            radiusKm = params.radius,
            category = params.category,
            query = params.query
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _selectedRestaurantId = MutableStateFlow<Long?>(null)
    val selectedRestaurantId: StateFlow<Long?> = _selectedRestaurantId.asStateFlow()

    val selectedRestaurant: StateFlow<Restaurant?> = _selectedRestaurantId.flatMapLatest { id ->
        if (id == null) flowOf(null)
        else repository.searchRestaurants(_userLatitude.value, _userLongitude.value, 100.0)
            .map { list -> list.find { it.id == id } }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val selectedRestaurantBags: StateFlow<List<SurpriseBag>> = _selectedRestaurantId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList())
        else repository.getBagsByRestaurant(id)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    enum class LocationMode {
        GPS,
        MANUAL
    }

    private val _locationMode = MutableStateFlow(LocationMode.MANUAL)
    val locationMode: StateFlow<LocationMode> = _locationMode.asStateFlow()

    fun setLocationMode(mode: LocationMode) {
        _locationMode.value = mode
    }

    fun updateCoordinates(lat: Double, lng: Double, fromGps: Boolean = false) {
        if (fromGps && _locationMode.value != LocationMode.GPS) {
            return
        }
        _userLatitude.value = lat
        _userLongitude.value = lng
    }

    fun updateRadius(radius: Double) {
        _searchRadiusKm.value = radius
    }

    fun updateCategory(category: String) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectRestaurant(restaurantId: Long?) {
        _selectedRestaurantId.value = restaurantId
    }

    private data class SearchParameters(
        val lat: Double,
        val lng: Double,
        val radius: Double,
        val category: String,
        val query: String
    )
}
