package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "redeemed_vouchers")
data class RedeemedVoucher(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // "GOOGLE_PLAY", "STEAM", "AMAZON"
    val code: String,
    val coinsSpent: Int,
    val status: String = "ACTIVE",
    val timestamp: Long = System.currentTimeMillis()
)
