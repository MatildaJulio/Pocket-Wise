package com.example.myapplication.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val userId: String,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val salt: String,
    val monthlyBudget: Double = 100000.0,
    val currency: String = "MWK",
    val pinCode: String = "",
    val isPinLocked: Boolean = false,
    val isPremium: Boolean = false
)
