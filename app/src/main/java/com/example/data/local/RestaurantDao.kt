package com.example.data.local

import androidx.room.*
import com.example.data.model.Restaurant
import com.example.data.model.SurpriseBag
import kotlinx.coroutines.flow.Flow

@Dao
interface RestaurantDao {
    @Query("SELECT * FROM restaurants")
    fun getAllRestaurantsCursor(): android.database.Cursor

    @Query("SELECT * FROM restaurants")
    fun getAllRestaurants(): Flow<List<Restaurant>>

    @Query("SELECT COUNT(*) FROM restaurants")
    suspend fun getRestaurantCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRestaurants(restaurants: List<Restaurant>)

    @Query("SELECT * FROM restaurants WHERE id = :id")
    suspend fun getRestaurantById(id: Long): Restaurant?

    @Query("DELETE FROM restaurants")
    suspend fun clearAll()

    // Surprise Bags DAO embedded inside same Dao or separate
    @Query("SELECT * FROM surprise_bags WHERE restaurantId = :restaurantId")
    fun getBagsByRestaurant(restaurantId: Long): Flow<List<SurpriseBag>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBags(bags: List<SurpriseBag>)

    @Query("SELECT * FROM surprise_bags WHERE id = :bagId")
    suspend fun getBagById(bagId: Long): SurpriseBag?
}
