package com.savemeal.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: Int,
    val email: String,
    val name: String,
    val role: String,
    val points: Int = 0,
    val savedBags: Int = 0,
    val co2Saved: Float = 0.0f,
    val token: String? = null // JWT Auth Token for REST calls
)

@Entity(tableName = "restaurants")
data class Restaurant(
    @PrimaryKey val id: Int,
    val name: String,
    val category: String,
    val address: String,
    val distanceKm: Float,
    val rating: Float
)

@Entity(tableName = "surprise_bags")
data class SurpriseBag(
    @PrimaryKey val id: Int,
    val restaurantId: Int,
    val name: String,
    val description: String,
    val originalPrice: Int,
    val discountedPrice: Int,
    val quantity: Int,
    val pickupStart: String,
    val pickupEnd: String
)

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey val id: Int,
    val surpriseBagName: String,
    val restaurantName: String,
    val quantity: Int,
    val totalPrice: Int,
    val status: String, // PENDING, COMPLETED, CANCELLED
    val pickupCode: String,
    val time: String
)
