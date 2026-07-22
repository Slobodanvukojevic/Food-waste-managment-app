import re

with open("app/src/main/java/com/example/data/repository/RestaurantRepository.kt", "r") as f:
    content = f.read()

# Replace everything from `private val initialRestaurants` up to `suspend fun sync()`
pattern = re.compile(r"private val initialRestaurants = listOf\(.*?\)\s*suspend fun sync\(\) \{", re.DOTALL)

new_sync = """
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
    }"""

content = re.sub(pattern, new_sync.strip(), content)
with open("app/src/main/java/com/example/data/repository/RestaurantRepository.kt", "w") as f:
    f.write(content)
