package com.example.data.repository

import com.example.data.local.OrderDao
import com.example.data.model.Order
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class OrderRepository(
    private val orderDao: OrderDao,
    private val restaurantRepository: RestaurantRepository
) {
    val allOrders: Flow<List<Order>> = orderDao.getAllOrders()
    val activeOrders: Flow<List<Order>> = orderDao.getActiveOrders()

    suspend fun getOrderById(id: Long): Order? {
        return withContext(Dispatchers.IO) {
            orderDao.getOrderById(id)
        }
    }

    suspend fun syncOrders(userId: Long) {
        withContext(Dispatchers.IO) {
            try {
                val remoteOrders = com.example.data.network.ApiClient.apiService.getOrdersByUserId(userId)
                remoteOrders.forEach { orderDao.insertOrder(it) }
            } catch (e: Exception) {
                android.util.Log.e("OrderRepository", "Failed to sync orders", e)
            }
        }
    }

    suspend fun bookSurpriseBag(bagId: Long, quantity: Int, userId: Long): Order? {
        return withContext(Dispatchers.IO) {
            try {
                // Post to backend
                val orderRequest = mapOf(
                    "userId" to userId,
                    "surpriseBagId" to bagId,
                    "quantity" to quantity
                )
                val remoteOrder = com.example.data.network.ApiClient.apiService.createOrder(orderRequest)
                
                // Save locally
                orderDao.insertOrder(remoteOrder)
                
                // Update local quantity of the bag
                val bag = restaurantRepository.getBagById(bagId)
                if (bag != null) {
                    restaurantRepository.updateBagQuantity(bagId, bag.quantityAvailable - quantity)
                }
                
                remoteOrder
            } catch (e: Exception) {
                android.util.Log.e("OrderRepository", "Failed to book surprise bag", e)
                null
            }
        }
    }

    suspend fun cancelOrder(orderId: Long) {
        withContext(Dispatchers.IO) {
            val existing = orderDao.getOrderById(orderId)
            if (existing != null && existing.status != "CANCELLED") {
                // We should theoretically cancel it on the backend as well, but for this MVP:
                val cancelled = existing.copy(status = "CANCELLED")
                orderDao.insertOrder(cancelled)
                
                // Restore stock locally
                val bag = restaurantRepository.getBagById(existing.surpriseBagId)
                if (bag != null) {
                    restaurantRepository.updateBagQuantity(existing.surpriseBagId, bag.quantityAvailable + existing.quantity)
                }
            }
        }
    }

    suspend fun completePickup(orderId: Long) {
        withContext(Dispatchers.IO) {
            val existing = orderDao.getOrderById(orderId)
            if (existing != null) {
                // Should also complete on backend ideally
                val df = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.getDefault())
                val completed = existing.copy(
                    status = "COMPLETED",
                    pickupTime = df.format(java.util.Date())
                )
                orderDao.insertOrder(completed)
            }
        }
    }
}
