package com.example.data.model

import androidx.room.Entity
import com.squareup.moshi.JsonClass
import androidx.room.PrimaryKey

@JsonClass(generateAdapter = true)
@Entity(tableName = "restaurants")
data class Restaurant(
    @PrimaryKey val id: Long,
    val name: String,
    val description: String,
    val address: String,
    val imageUrl: String,
    val latitude: Double,
    val longitude: Double,
    val rating: Double,
    val category: String,
    val distance: Double? = null // Appended on geolocation search
)
