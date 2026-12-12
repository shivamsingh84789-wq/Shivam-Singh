package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transaction_records")
data class TransactionRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val coinsChange: Int,
    val type: String, // "EARNED" or "REDEEMED"
    val source: String,
    val timestamp: Long = System.currentTimeMillis()
)
