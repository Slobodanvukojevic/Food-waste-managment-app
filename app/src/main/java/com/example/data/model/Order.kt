package com.example.data.model

import androidx.room.Entity
import com.squareup.moshi.JsonClass
import androidx.room.PrimaryKey

@JsonClass(generateAdapter = true)
@Entity(tableName = "orders")
data class Order(
    @PrimaryKey val id: Long,
    val userId: Long,
    val surpriseBagId: Long,
    val surpriseBagName: String,
    val restaurantId: Long,
    val restaurantName: String,
    val restaurantAddress: String,
    val quantity: Int,
    val totalPrice: Double,
    val status: String, // "PENDING", "CONFIRMED", "READY", "COMPLETED", "CANCELLED"
    val reservationTime: String,
    val pickupTime: String?,
    val pickupCode: String
)
