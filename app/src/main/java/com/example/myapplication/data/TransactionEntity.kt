package com.example.myapplication.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val userId: String = "",
    val amount: Double,
    val type: String, // "EXPENSE" or "INCOME"
    val category: String,
    val note: String,
    val date: String, // e.g., "24 Oct 2026"
    val monthYear: String // e.g., "October 2026" for filtering
)
