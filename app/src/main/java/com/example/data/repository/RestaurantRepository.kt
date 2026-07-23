package com.example.data.repository

import com.example.data.local.RestaurantDao
import com.example.data.model.Restaurant
import com.example.data.model.SurpriseBag
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlin.math.*

class RestaurantRepository(private val restaurantDao: RestaurantDao) {

    suspend fun checkAndSeedIfEmpty() {
        withContext(Dispatchers.IO) {
            val count = restaurantDao.getRestaurantCount()
            if (count == 0) {
                val seedRestaurants = listOf(
                    Restaurant(
                        id = 1L,
                        name = "Pekara Violeta",
                        address = "Zmaj Jovina 12, Novi Sad",
                        category = "PEKARA",
                        description = "Sveža peciva, hleb i kolači pred kraj radnog vremena.",
                        latitude = 45.2530,
                        longitude = 19.8420,
                        rating = 4.8,
                        imageUrl = "https://images.unsplash.com/photo-1509440159596-0249088772ff?auto=format&fit=crop&w=600&q=80"
                    ),
                    Restaurant(
                        id = 2L,
                        name = "Picerija Ciao",
                        address = "Bulevar oslobođenja 45, Novi Sad",
                        category = "RESTORAN",
                        description = "Ukusne italijanske pice i testenine spremljene sa ljubavlju.",
                        latitude = 45.2580,
                        longitude = 19.8490,
                        rating = 4.6,
                        imageUrl = "https://images.unsplash.com/photo-1513104890138-7c749659a591?auto=format&fit=crop&w=600&q=80"
                    ),
                    Restaurant(
                        id = 3L,
                        name = "Zdravo & Ukusno Market",
                        address = "Futoška 10, Novi Sad",
                        category = "MARKET",
                        description = "Organsko voće, povrće i domaći mlječni proizvodi.",
                        latitude = 45.2510,
                        longitude = 19.8390,
                        rating = 4.9,
                        imageUrl = "https://images.unsplash.com/photo-1542838132-92c53300491e?auto=format&fit=crop&w=600&q=80"
                    )
                )
                restaurantDao.insertRestaurants(seedRestaurants)

                val seedBags = listOf(
                    SurpriseBag(
                        id = 101L,
                        restaurantId = 1L,
                        restaurantName = "Pekara Violeta",
                        name = "Slatko-slani miks peciva",
                        description = "Paket od 3-4 sveža lisnata peciva i hleba sa semenkama.",
                        originalPrice = 850.0,
                        discountedPrice = 350.0,
                        quantityAvailable = 5,
                        pickupStartTime = "19:00",
                        pickupEndTime = "21:00",
                        status = "AVAILABLE"
                    ),
                    SurpriseBag(
                        id = 102L,
                        restaurantId = 2L,
                        restaurantName = "Picerija Ciao",
                        name = "Porodični Pica Paket",
                        description = "Dva velika parčeta pice dana i dezert sorpresa.",
                        originalPrice = 1200.0,
                        discountedPrice = 450.0,
                        quantityAvailable = 3,
                        pickupStartTime = "21:30",
                        pickupEndTime = "22:30",
                        status = "AVAILABLE"
                    ),
                    SurpriseBag(
                        id = 103L,
                        restaurantId = 3L,
                        restaurantName = "Zdravo & Ukusno Market",
                        name = "Sveže organsko voće & smoothie paket",
                        description = "Korpa sezonskog voća pred kraj dana idealna za smutije.",
                        originalPrice = 750.0,
                        discountedPrice = 290.0,
                        quantityAvailable = 4,
                        pickupStartTime = "18:00",
                        pickupEndTime = "20:00",
                        status = "AVAILABLE"
                    )
                )
                restaurantDao.insertBags(seedBags)
            }
        }
    }

    suspend fun sync() {
        withContext(Dispatchers.IO) {
            checkAndSeedIfEmpty()
            try {
                // Fetch from network
                val remoteRestaurants = com.example.data.network.ApiClient.apiService.getRestaurants()
                if (remoteRestaurants.isNotEmpty()) {
                    restaurantDao.insertRestaurants(remoteRestaurants)
                    remoteRestaurants.forEach { restaurant ->
                        try {
                            val bags = com.example.data.network.ApiClient.apiService.getSurpriseBagsForRestaurant(restaurant.id)
                            if (bags.isNotEmpty()) {
                                restaurantDao.insertBags(bags)
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("RestaurantRepository", "Failed to fetch bags for ${restaurant.name}", e)
                        }
                    }
                }
            } catch (e: Exception) {
                // Offline fallback to Room DB
                android.util.Log.e("RestaurantRepository", "Network sync failed, using local data", e)
            }
        }
    }

    /**
     * ADVANCED SEARCH WITH HAVERSINE GEOLOCATION METRIC
     * Performs dynamic distance calculation and filters based on user coordinates.
     */
    fun searchRestaurants(
        userLat: Double,
        userLng: Double,
        radiusKm: Double,
        category: String? = null,
        query: String = ""
    ): Flow<List<Restaurant>> = flow {
        // Seed if empty
        checkAndSeedIfEmpty()

        // Fetch from local Room DB immediately
        restaurantDao.getAllRestaurants().collect { localList ->
            val processed = localList.map { r ->
                val dist = calculateDistance(userLat, userLng, r.latitude, r.longitude)
                r.copy(distance = dist)
            }.filter { r ->
                val distanceOk = r.distance != null && (r.distance <= radiusKm || radiusKm >= 50.0)
                val categoryOk = category == null || category == "SVE" || r.category.equals(category, ignoreCase = true)
                val queryOk = query.isEmpty() || r.name.contains(query, ignoreCase = true) || r.address.contains(query, ignoreCase = true)
                
                distanceOk && categoryOk && queryOk
            }.sortedBy { it.distance }
            
            val finalResult = if (processed.isEmpty() && query.isEmpty() && (category == null || category == "SVE")) {
                localList.map { r ->
                    val dist = calculateDistance(userLat, userLng, r.latitude, r.longitude)
                    r.copy(distance = dist)
                }.sortedBy { it.distance ?: Double.MAX_VALUE }
            } else {
                processed
            }

            emit(finalResult)
        }
    }.flowOn(Dispatchers.IO)

    fun getBagsByRestaurant(restaurantId: Long): Flow<List<SurpriseBag>> {
        return restaurantDao.getBagsByRestaurant(restaurantId).flowOn(Dispatchers.IO)
    }

    suspend fun getBagById(bagId: Long): SurpriseBag? {
        return withContext(Dispatchers.IO) {
            restaurantDao.getBagById(bagId)
        }
    }

    suspend fun updateBagQuantity(bagId: Long, newQuantity: Int) {
        withContext(Dispatchers.IO) {
            val existing = restaurantDao.getBagById(bagId)
            if (existing != null) {
                val updated = existing.copy(
                    quantityAvailable = newQuantity,
                    status = if (newQuantity <= 0) "SOLD_OUT" else "AVAILABLE"
                )
                restaurantDao.insertBags(listOf(updated))
            }
        }
    }

    /**
     * Highly accurate Haversine Formula for Client-Side spatial projection
     */
    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0 // Earth's radius in KM
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2.0) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2.0)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c // returns distance in kilometers
    }
}
