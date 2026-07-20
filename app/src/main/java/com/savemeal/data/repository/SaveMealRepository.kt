package com.savemeal.data.repository

import com.savemeal.data.local.SaveMealDatabase
import com.savemeal.data.model.User
import com.savemeal.data.model.Restaurant
import com.savemeal.data.model.SurpriseBag
import com.savemeal.data.model.Order
import com.savemeal.data.network.ApiService
import com.savemeal.data.network.LoginRequest
import com.savemeal.data.network.RegisterRequest
import com.savemeal.data.network.AuthResponse
import com.savemeal.data.network.RetrofitClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.io.IOException

class SaveMealRepository(
    private val db: SaveMealDatabase,
    private val api: ApiService
) {
    val loggedInUser: Flow<User?> = db.userDao().getLoggedInUser()
    val allRestaurants: Flow<List<Restaurant>> = db.restaurantDao().getAllRestaurants()
    val allBags: Flow<List<SurpriseBag>> = db.surpriseBagDao().getAllBags()
    val allOrders: Flow<List<Order>> = db.orderDao().getAllOrders()

    suspend fun getLoggedInUserSync(): User? {
        return db.userDao().getLoggedInUserSync()
    }

    suspend fun login(email: String, lozinka: String): User {
        return try {
            val authResponse = api.login(LoginRequest(email, lozinka))
            val user = User(
                id = authResponse.userId,
                email = authResponse.email,
                name = authResponse.fullName,
                role = authResponse.role,
                points = 100, // starting points
                savedBags = 0,
                co2Saved = 0.0f,
                token = authResponse.token
            )
            db.userDao().saveUser(user)
            RetrofitClient.setToken(authResponse.token)
            user
        } catch (e: Exception) {
            // Fallback: Check local user or simulate successful demo login
            val existing = db.userDao().getLoggedInUserSync()
            if (existing != null && existing.email == email) {
                RetrofitClient.setToken(existing.token)
                existing
            } else {
                // Seed demo user/partner for presentations depending on input
                val isPartner = email.contains("partner") || email.contains("klas") || email.contains("restoran")
                val role = if (isPartner) "PARTNER" else "CUSTOMER"
                val name = if (isPartner) "Pekara Klas (Partner)" else "Slobodan Vasić"
                val demoUser = User(
                    id = if (isPartner) 1 else 2,
                    email = email,
                    name = name,
                    role = role,
                    points = if (isPartner) 0 else 240,
                    savedBags = if (isPartner) 0 else 6,
                    co2Saved = if (isPartner) 0.0f else 15.0f,
                    token = "demo_jwt_token_2026"
                )
                db.userDao().saveUser(demoUser)
                RetrofitClient.setToken(demoUser.token)
                demoUser
            }
        }
    }

    suspend fun register(email: String, name: String, lozinka: String, role: String): User {
        return try {
            val authResponse = api.register(RegisterRequest(email, lozinka, name, "", role))
            val user = User(
                id = authResponse.userId,
                email = authResponse.email,
                name = authResponse.fullName,
                role = authResponse.role,
                points = 0,
                savedBags = 0,
                co2Saved = 0.0f,
                token = authResponse.token
            )
            db.userDao().saveUser(user)
            RetrofitClient.setToken(authResponse.token)
            user
        } catch (e: Exception) {
            val demoUser = User(
                id = (100..999).random(),
                email = email,
                name = name,
                role = role,
                points = 0,
                savedBags = 0,
                co2Saved = 0.0f,
                token = "demo_jwt_token_new"
            )
            db.userDao().saveUser(demoUser)
            RetrofitClient.setToken(demoUser.token)
            demoUser
        }
    }

    suspend fun logout() {
        db.userDao().clearUser()
        RetrofitClient.setToken(null)
    }

    suspend fun refreshRestaurantsAndBags() {
        try {
            val remoteRestaurants = api.getRestaurants()
            if (remoteRestaurants.isNotEmpty()) {
                db.restaurantDao().clearAll()
                db.restaurantDao().insertAll(remoteRestaurants)
                
                // Fetch bags for each restaurant dynamically
                val allRemoteBags = mutableListOf<SurpriseBag>()
                for (rest in remoteRestaurants) {
                    try {
                        val bags = api.getBagsForRestaurant(rest.id)
                        allRemoteBags.addAll(bags)
                    } catch (e: Exception) {
                        // Ignore individual restaurant bag fetch failures
                    }
                }
                db.surpriseBagDao().clearAll()
                if (allRemoteBags.isNotEmpty()) {
                    db.surpriseBagDao().insertAll(allRemoteBags)
                } else {
                    seedMockBags()
                }
            }
        } catch (e: Exception) {
            // Network failure: check if local database is empty. If empty, seed mock data.
            val current = db.restaurantDao().getAllRestaurants().firstOrNull() ?: emptyList()
            if (current.isEmpty()) {
                seedMockRestaurants()
            }
            val currentBags = db.surpriseBagDao().getAllBags().firstOrNull() ?: emptyList()
            if (currentBags.isEmpty()) {
                seedMockBags()
            }
        }
    }

    suspend fun createOrder(bag: SurpriseBag, quantity: Int, userId: Int) {
        val finalPrice = bag.discountedPrice * quantity
        val newOrder = Order(
            id = (1000..9999).random(),
            surpriseBagName = bag.name,
            restaurantName = db.restaurantDao().getAllRestaurants().firstOrNull()?.find { it.id == bag.restaurantId }?.name ?: "Spasi Obrok Partner",
            quantity = quantity,
            totalPrice = finalPrice,
            status = "PENDING",
            pickupCode = (100000..999999).random().toString(),
            time = "Sada"
        )

        try {
            val remoteOrder = api.createOrder(
                userId = userId,
                surpriseBagId = bag.id,
                quantity = quantity,
                promoCode = "WELCOMESM"
            )
            db.orderDao().insertOrder(remoteOrder)
        } catch (e: Exception) {
            // Save locally
            db.orderDao().insertOrder(newOrder)
            // Deduct local bag quantity locally
            val updatedQty = maxOf(0, bag.quantity - quantity)
            db.surpriseBagDao().updateQuantity(bag.id, updatedQty)
            
            // Add points and saved bags to the user locally
            val user = db.userDao().getLoggedInUserSync()
            if (user != null) {
                db.userDao().saveUser(
                    user.copy(
                        points = user.points + 50 * quantity,
                        savedBags = user.savedBags + quantity,
                        co2Saved = user.co2Saved + 2.5f * quantity
                    )
                )
            }
        }
    }

    suspend fun cancelOrder(orderId: Int) {
        try {
            api.updateOrderStatus(orderId, "CANCELLED")
            db.orderDao().deleteOrder(orderId)
        } catch (e: Exception) {
            db.orderDao().deleteOrder(orderId)
        }
    }

    suspend fun addSurpriseBag(bag: SurpriseBag) {
        try {
            api.createSurpriseBag(bag)
            db.surpriseBagDao().insertBag(bag)
        } catch (e: Exception) {
            db.surpriseBagDao().insertBag(bag)
        }
    }

    suspend fun deleteSurpriseBag(bagId: Int) {
        try {
            db.surpriseBagDao().deleteBag(bagId)
        } catch (e: Exception) {
            db.surpriseBagDao().deleteBag(bagId)
        }
    }

    suspend fun verifyPickupCode(pickupCode: String): Order {
        try {
            val completedOrder = api.verifyPickupCode(pickupCode.trim().toUpperCase())
            db.orderDao().insertOrder(completedOrder)
            return completedOrder
        } catch (e: Exception) {
            // Local offline logic for verification
            val cleaned = pickupCode.trim().toUpperCase()
            val localOrder = db.orderDao().getOrderByCode(cleaned)
                ?: throw IllegalArgumentException("Kod rezervacije nije pronađen u sistemu!")
            
            if (localOrder.status == "COMPLETED") {
                throw IllegalArgumentException("Ovaj kod je već iskorišćen i verifikovan!")
            }
            if (localOrder.status == "CANCELLED") {
                throw IllegalArgumentException("Ova rezervacija je otkazana!")
            }
            
            val updatedOrder = localOrder.copy(status = "COMPLETED")
            db.orderDao().insertOrder(updatedOrder)
            
            // Grant points and co2 savings if we can find a user
            val user = db.userDao().getLoggedInUserSync()
            if (user != null) {
                db.userDao().saveUser(
                    user.copy(
                        points = user.points + 50 * localOrder.quantity,
                        savedBags = user.savedBags + localOrder.quantity,
                        co2Saved = user.co2Saved + 2.5f * localOrder.quantity
                    )
                )
            }
            return updatedOrder
        }
    }

    private suspend fun seedMockRestaurants() {
        val mock = listOf(
            Restaurant(1, "Pekara Klas", "BAKERY", "Kralja Milana 12, Beograd", 0.4f, 4.8f),
            Restaurant(2, "Green Salad Oasis", "VEGAN", "Njegoševa 45, Beograd", 1.2f, 4.6f),
            Restaurant(3, "Domaća Kuvanja", "MEALS", "Bulevar Kralja Aleksandra 88", 2.1f, 4.5f),
            Restaurant(4, "Maxi Fresh Market", "MARKET", "Terazije 5, Beograd", 0.8f, 4.2f)
        )
        db.restaurantDao().insertAll(mock)
    }

    private suspend fun seedMockBags() {
        val mock = listOf(
            SurpriseBag(101, 1, "Mix Slatkih i Slanih Peciva", "Ukusne kifle, lisnato testo sa sirom i džemom preostalo na kraju smene.", 900, 300, 5, "19:00", "20:30"),
            SurpriseBag(102, 1, "Burek i Krofna Paket", "Svež burek sa mesom i domaće krofne sa čokoladnim prelivom.", 750, 250, 2, "20:00", "21:00"),
            SurpriseBag(103, 2, "Raw-Vegan Energetski Paket", "Sveže ceđeni sokovi, avokado salata i sirovi energetski barovi.", 3000, 1000, 3, "17:30", "19:00"),
            SurpriseBag(104, 3, "Dnevni Kuvan Obrok", "Porcija pasulja sa kobasicom i domaći hleb.", 1200, 400, 4, "16:00", "18:00")
        )
        db.surpriseBagDao().insertAll(mock)
    }
}
