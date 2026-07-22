package com.example.data.model

import androidx.room.Entity
import com.squareup.moshi.JsonClass
import androidx.room.PrimaryKey

@JsonClass(generateAdapter = true)
@Entity(tableName = "surprise_bags")
data class SurpriseBag(
    @PrimaryKey val id: Long,
    val restaurantId: Long,
    val restaurantName: String,
    val name: String,
    val description: String,
    val originalPrice: Double,
    val discountedPrice: Double,
    val quantityAvailable: Int,
    val pickupStartTime: String,
    val pickupEndTime: String,
    val status: String // "AVAILABLE", "SOLD_OUT", "INACTIVE"
)
