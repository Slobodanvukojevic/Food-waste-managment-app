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

    suspend fun sync() {
        withContext(Dispatchers.IO) {
            try {
                // Fetch from network
                val remoteRestaurants = com.example.data.network.ApiClient.apiService.getRestaurants()
                // Update local Room database with fresh data
                restaurantDao.insertRestaurants(remoteRestaurants)
                
                // Fetch surprise bags for each restaurant and update DB
                remoteRestaurants.forEach { restaurant ->
                    try {
                        val bags = com.example.data.network.ApiClient.apiService.getSurpriseBagsForRestaurant(restaurant.id)
                        restaurantDao.insertBags(bags)
                    } catch (e: Exception) {
                        android.util.Log.e("RestaurantRepository", "Failed to fetch bags for ${restaurant.name}", e)
                    }
                }
            } catch (e: Exception) {
                // Ignore network errors, fallback to local DB (Offline First approach)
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
        // Trigger sync
        sync()

        // Fetch from local Room DB
        restaurantDao.getAllRestaurants().collect { localList ->
            val processed = localList.map { r ->
                val dist = calculateDistance(userLat, userLng, r.latitude, r.longitude)
                r.copy(distance = dist)
            }.filter { r ->
                val distanceOk = r.distance != null && r.distance <= radiusKm
                val categoryOk = category == null || category == "SVE" || r.category.equals(category, ignoreCase = true)
                val queryOk = query.isEmpty() || r.name.contains(query, ignoreCase = true) || r.address.contains(query, ignoreCase = true)
                
                distanceOk && categoryOk && queryOk
            }.sortedBy { it.distance }
            
            emit(processed)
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
