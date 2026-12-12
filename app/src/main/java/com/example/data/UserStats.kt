package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey val id: Int = 1,
    val coinBalance: Int = 250,
    val currentStreak: Int = 1,
    val lastCheckInTimestamp: Long = 0L,
    val totalCoinsEarned: Int = 250,
    val totalCoinsSpent: Int = 0,
    val quizesCompleted: Int = 0,
    val spinsCount: Int = 0,
    val cardsScratchedCount: Int = 0
)
