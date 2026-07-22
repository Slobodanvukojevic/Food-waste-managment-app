package com.example.data.network

import com.example.data.model.Order
import com.example.data.model.Restaurant
import com.example.data.model.SurpriseBag
import com.example.data.model.User
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @GET("api/restaurants")
    suspend fun getRestaurants(): List<Restaurant>

    @GET("api/restaurants/{id}")
    suspend fun getRestaurantById(@Path("id") id: Long): Restaurant

    @GET("api/restaurants/{restaurantId}/surprise-bags")
    suspend fun getSurpriseBagsForRestaurant(@Path("restaurantId") restaurantId: Long): List<SurpriseBag>

    @GET("api/orders")
    suspend fun getOrdersByUserId(@Query("userId") userId: Long): List<Order>

    @POST("api/orders")
    suspend fun createOrder(@Body orderRequest: Map<String, Any>): Order

    @GET("api/users/{id}")
    suspend fun getUserProfile(@Path("id") id: Long): User
}
