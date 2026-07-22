package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Order
import com.example.data.repository.OrderRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class OrderViewModel(private val repository: OrderRepository) : ViewModel() {
    private val _userId = MutableStateFlow(999L) // Default user ID for active session
    val userId: StateFlow<Long> = _userId.asStateFlow()

    init {
        viewModelScope.launch {
            userId.collectLatest { id ->
                repository.syncOrders(id)
            }
        }
    }

    fun setUserId(id: Long) {
        _userId.value = id
    }

    private val _isBooking = MutableStateFlow(false)
    val isBooking: StateFlow<Boolean> = _isBooking.asStateFlow()

    private val _bookingError = MutableStateFlow<String?>(null)
    val bookingError: StateFlow<String?> = _bookingError.asStateFlow()

    private val _lastBookedOrder = MutableStateFlow<Order?>(null)
    val lastBookedOrder: StateFlow<Order?> = _lastBookedOrder.asStateFlow()

    private val _bookingSuccessEvent = MutableSharedFlow<Order>(replay = 0)
    val bookingSuccessEvent: SharedFlow<Order> = _bookingSuccessEvent.asSharedFlow()

    val orderHistory: StateFlow<List<Order>> = repository.allOrders
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val activeOrders: StateFlow<List<Order>> = repository.activeOrders
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun bookSurpriseBag(bagId: Long, quantity: Int) {
        viewModelScope.launch {
            _isBooking.value = true
            _bookingError.value = null
            try {
                val order = repository.bookSurpriseBag(bagId, quantity, _userId.value)
                if (order != null) {
                    _lastBookedOrder.value = order
                    _bookingSuccessEvent.emit(order)
                } else {
                    _bookingError.value = "Nema dovoljno slobodnih paketa na zalihama (ili greška sa serverom)."
                }
            } catch (e: Exception) {
                _bookingError.value = e.localizedMessage ?: "Greška prilikom rezervacije."
            } finally {
                _isBooking.value = false
            }
        }
    }

    fun cancelOrder(orderId: Long) {
        viewModelScope.launch {
            repository.cancelOrder(orderId)
            if (_lastBookedOrder.value?.id == orderId) {
                _lastBookedOrder.value = repository.getOrderById(orderId)
            }
        }
    }

    fun completePickup(orderId: Long) {
        viewModelScope.launch {
            repository.completePickup(orderId)
            if (_lastBookedOrder.value?.id == orderId) {
                _lastBookedOrder.value = repository.getOrderById(orderId)
            }
        }
    }

    fun clearLastBookedOrder() {
        _lastBookedOrder.value = null
    }
}
