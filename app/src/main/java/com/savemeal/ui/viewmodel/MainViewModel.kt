package com.savemeal.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.savemeal.data.local.SaveMealDatabase
import com.savemeal.data.model.User
import com.savemeal.data.model.Restaurant
import com.savemeal.data.model.SurpriseBag
import com.savemeal.data.model.Order
import com.savemeal.data.network.RetrofitClient
import com.savemeal.data.repository.SaveMealRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: SaveMealRepository
    
    // UI Navigation State
    private val _currentScreen = MutableStateFlow("login")
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    // Expose flows from Repository
    val currentUser: StateFlow<User?>
    val restaurants: StateFlow<List<Restaurant>>
    val surpriseBags: StateFlow<List<SurpriseBag>>
    val orders: StateFlow<List<Order>>

    // General loading/error state
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        val db = SaveMealDatabase.getDatabase(application)
        val api = RetrofitClient.apiService
        repository = SaveMealRepository(db, api)

        currentUser = repository.loggedInUser.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        restaurants = repository.allRestaurants.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        surpriseBags = repository.allBags.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        orders = repository.allOrders.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // React to User Authentication token restoration
        viewModelScope.launch {
            val user = repository.getLoggedInUserSync()
            if (user != null) {
                RetrofitClient.setToken(user.token)
                if (user.role == "PARTNER") {
                    _currentScreen.value = "partner_bags"
                } else {
                    _currentScreen.value = "explore"
                }
                refreshData()
            }
        }
    }

    fun navigateTo(screen: String) {
        _currentScreen.value = screen
    }

    fun refreshData() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.refreshRestaurantsAndBags()
            _isLoading.value = false
        }
    }

    fun login(email: String, lozinka: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val user = repository.login(email, lozinka)
                if (user.role == "PARTNER") {
                    _currentScreen.value = "partner_bags"
                } else {
                    _currentScreen.value = "explore"
                }
                refreshData()
            } catch (e: Exception) {
                _errorMessage.value = "Prijava neuspešna. Proverite internet ili mrežnu vezu."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun register(email: String, name: String, lozinka: String, role: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val user = repository.register(email, name, lozinka, role)
                if (user.role == "PARTNER") {
                    _currentScreen.value = "partner_bags"
                } else {
                    _currentScreen.value = "explore"
                }
                refreshData()
            } catch (e: Exception) {
                _errorMessage.value = "Registracija neuspešna. Proverite unete podatke."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _currentScreen.value = "login"
        }
    }

    fun reserveBag(bag: SurpriseBag, quantity: Int) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.createOrder(bag, quantity, user.id)
            } catch (e: Exception) {
                _errorMessage.value = "Narudžbina nije uspela."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun cancelOrder(orderId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.cancelOrder(orderId)
            } catch (e: Exception) {
                _errorMessage.value = "Otkazivanje rezervacije nije uspelo."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addSurpriseBag(name: String, description: String, originalPrice: Int, discountedPrice: Int, quantity: Int, pickupStart: String, pickupEnd: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val user = currentUser.value
                val restaurantId = user?.id ?: 1
                val newBag = SurpriseBag(
                    id = (200..99999).random(),
                    restaurantId = restaurantId,
                    name = name,
                    description = description,
                    originalPrice = originalPrice,
                    discountedPrice = discountedPrice,
                    quantity = quantity,
                    pickupStart = pickupStart,
                    pickupEnd = pickupEnd
                )
                repository.addSurpriseBag(newBag)
                refreshData()
            } catch (e: Exception) {
                _errorMessage.value = "Kreiranje paketa nije uspelo."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteSurpriseBag(bagId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.deleteSurpriseBag(bagId)
                refreshData()
            } catch (e: Exception) {
                _errorMessage.value = "Brisanje paketa nije uspelo."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun verifyPickupCode(code: String, onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val order = repository.verifyPickupCode(code)
                onSuccess("Uspešno verifikovan kod! Spaseno ${order.quantity} paketa iz lokala ${order.restaurantName}.")
                refreshData()
            } catch (e: Exception) {
                onError(e.message ?: "Greška prilikom verifikacije koda.")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
