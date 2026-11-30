package com.fitglass.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weight_entries")
data class WeightEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val weightKg: Float,
    val note: String = ""
)

@Entity(tableName = "achievements")
data class Achievement(
    @PrimaryKey val key: String,
    val title: String,
    val description: String,
    val earnedAt: Long
)

@Entity(tableName = "owned_rewards")
data class RewardOwned(
    @PrimaryKey val rewardId: String,
    val ownedAt: Long
)
