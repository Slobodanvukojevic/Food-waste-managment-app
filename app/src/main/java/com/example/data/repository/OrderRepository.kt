package com.example.data.repository

import com.example.data.local.OrderDao
import com.example.data.model.Order
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.*

class OrderRepository(
    private val orderDao: OrderDao,
    private val restaurantRepository: RestaurantRepository
) {

    private val secureRandom = SecureRandom()

    val allOrders: Flow<List<Order>> = orderDao.getAllOrders()
    val activeOrders: Flow<List<Order>> = orderDao.getActiveOrders()

    suspend fun getOrderById(id: Long): Order? {
        return withContext(Dispatchers.IO) {
            orderDao.getOrderById(id)
        }
    }

    /**
     * TRANSACTIONAL REAL-TIME RESERVATION ACTION
     * Subtracts stock, generates secure pickup validation credentials, 
     * and sets up live status simulation mimicking Spring Boot SSE state updates.
     */
    suspend fun bookSurpriseBag(bagId: Long, quantity: Int, userId: Long): Order? {
        return withContext(Dispatchers.IO) {
            val bag = restaurantRepository.getBagById(bagId) ?: return@withContext null
            
            if (bag.quantityAvailable < quantity || bag.status != "AVAILABLE") {
                return@withContext null
            }

            // Decrement quantity locally to keep UI in-sync in real-time
            val updatedQty = bag.quantityAvailable - quantity
            restaurantRepository.updateBagQuantity(bagId, updatedQty)

            val orderId = System.currentTimeMillis()
            val df = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            val timestampStr = df.format(Date())
            
            // Secure random validation code for restaurant pickup verification
            val code = generatePickupCode()

            val newOrder = Order(
                id = orderId,
                userId = userId,
                surpriseBagId = bagId,
                surpriseBagName = bag.name,
                restaurantId = bag.restaurantId,
                restaurantName = bag.restaurantName,
                restaurantAddress = "Zmaj Jovina 12, Novi Sad", // Seed reference
                quantity = quantity,
                totalPrice = bag.discountedPrice * quantity,
                status = "PENDING",
                reservationTime = timestampStr,
                pickupTime = null,
                pickupCode = code
            )

            orderDao.insertOrder(newOrder)

            // Start a reactive status updater mimicking WebSockets/SSE from our Spring Boot app
            simulateOrderStatusUpdates(orderId)

            newOrder
        }
    }

    suspend fun cancelOrder(orderId: Long) {
        withContext(Dispatchers.IO) {
            val existing = orderDao.getOrderById(orderId)
            if (existing != null && existing.status != "CANCELLED") {
                val cancelled = existing.copy(status = "CANCELLED")
                orderDao.insertOrder(cancelled)

                // Restore stock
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
                val df = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
                val completed = existing.copy(
                    status = "COMPLETED",
                    pickupTime = df.format(Date())
                )
                orderDao.insertOrder(completed)
            }
        }
    }

    private fun simulateOrderStatusUpdates(orderId: Long) {
        // Run as safe background async task detached from direct UI caller
        CoroutineScope(Dispatchers.Default).launch {
            // Wait 5 seconds: PENDING -> CONFIRMED
            delay(5000)
            updateStatusInDb(orderId, "CONFIRMED")

            // Wait 8 seconds: CONFIRMED -> READY FOR PICKUP
            delay(8000)
            updateStatusInDb(orderId, "READY")
        }
    }

    private suspend fun updateStatusInDb(orderId: Long, status: String) {
        val existing = orderDao.getOrderById(orderId)
        if (existing != null && existing.status != "CANCELLED" && existing.status != "COMPLETED") {
            val updated = existing.copy(status = status)
            orderDao.insertOrder(updated)
        }
    }

    private fun generatePickupCode(): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        val sb = StringBuilder("SM-")
        for (i in 0 until 4) {
            sb.append(chars[secureRandom.nextInt(chars.length)])
        }
        return sb.toString()
    }
}
