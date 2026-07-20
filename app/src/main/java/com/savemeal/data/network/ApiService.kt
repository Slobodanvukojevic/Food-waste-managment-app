package com.savemeal.data.network

import com.savemeal.data.model.User
import com.savemeal.data.model.Restaurant
import com.savemeal.data.model.SurpriseBag
import com.savemeal.data.model.Order
import retrofit2.http.*

interface ApiService {
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @GET("api/restaurants")
    suspend fun getRestaurants(): List<Restaurant>

    @GET("api/restaurants/nearby")
    suspend fun getNearbyRestaurants(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("radius") radius: Double
    ): List<Restaurant>

    @GET("api/surprise-bags/restaurant/{restaurantId}")
    suspend fun getBagsForRestaurant(@Path("restaurantId") restaurantId: Int): List<SurpriseBag>

    @POST("api/surprise-bags")
    suspend fun createSurpriseBag(@Body bag: SurpriseBag): SurpriseBag

    @POST("api/orders")
    suspend fun createOrder(
        @Query("userId") userId: Int,
        @Query("surpriseBagId") surpriseBagId: Int,
        @Query("quantity") quantity: Int,
        @Query("promoCode") promoCode: String? = null
    ): Order

    @PUT("api/orders/{id}/status")
    suspend fun updateOrderStatus(
        @Path("id") orderId: Int,
        @Query("status") status: String
    ): Order

    @POST("api/orders/pickup")
    suspend fun verifyPickupCode(
        @Query("pickupCode") pickupCode: String
    ): Order
}

// Network Request Models
data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val email: String,
    val password: String,
    val fullName: String,
    val phone: String,
    val role: String
)

data class AuthResponse(
    val token: String,
    val email: String,
    val fullName: String,
    val role: String,
    val userId: Int
)
