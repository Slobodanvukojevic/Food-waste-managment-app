package com.example.data.model

import androidx.room.Entity
import com.squareup.moshi.JsonClass
import androidx.room.PrimaryKey

@JsonClass(generateAdapter = true)
@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val email: String,
    val passwordHash: String, // simple hashed/stored string
    val fullName: String,
    val phone: String = "",
    val address: String = "",
    val joinedAt: Long = System.currentTimeMillis()
)
