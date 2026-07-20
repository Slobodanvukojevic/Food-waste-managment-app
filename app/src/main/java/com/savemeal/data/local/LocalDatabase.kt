package com.savemeal.data.local

import android.content.Context
import androidx.room.*
import com.savemeal.data.model.User
import com.savemeal.data.model.Restaurant
import com.savemeal.data.model.SurpriseBag
import com.savemeal.data.model.Order
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users LIMIT 1")
    fun getLoggedInUser(): Flow<User?>

    @Query("SELECT * FROM users LIMIT 1")
    suspend fun getLoggedInUserSync(): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUser(user: User)

    @Query("DELETE FROM users")
    suspend fun clearUser()
}

@Dao
interface RestaurantDao {
    @Query("SELECT * FROM restaurants")
    fun getAllRestaurants(): Flow<List<Restaurant>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(restaurants: List<Restaurant>)

    @Query("DELETE FROM restaurants")
    suspend fun clearAll()
}

@Dao
interface SurpriseBagDao {
    @Query("SELECT * FROM surprise_bags")
    fun getAllBags(): Flow<List<SurpriseBag>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(bags: List<SurpriseBag>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBag(bag: SurpriseBag)

    @Query("DELETE FROM surprise_bags WHERE id = :bagId")
    suspend fun deleteBag(bagId: Int)

    @Query("UPDATE surprise_bags SET quantity = :quantity WHERE id = :bagId")
    suspend fun updateQuantity(bagId: Int, quantity: Int)

    @Query("DELETE FROM surprise_bags")
    suspend fun clearAll()
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY id DESC")
    fun getAllOrders(): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE pickupCode = :code LIMIT 1")
    suspend fun getOrderByCode(code: String): Order?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: Order)

    @Query("UPDATE orders SET status = :status WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: Int, status: String)

    @Query("DELETE FROM orders WHERE id = :orderId")
    suspend fun deleteOrder(orderId: Int)

    @Query("DELETE FROM orders")
    suspend fun clearAll()
}

@Database(
    entities = [User::class, Restaurant::class, SurpriseBag::class, Order::class],
    version = 1,
    exportSchema = false
)
abstract class SaveMealDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun restaurantDao(): RestaurantDao
    abstract fun surpriseBagDao(): SurpriseBagDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: SaveMealDatabase? = null

        fun getDatabase(context: Context): SaveMealDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SaveMealDatabase::class.java,
                    "savemeal_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
