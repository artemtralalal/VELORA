package com.fitglass.app.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface WeightDao {
    @Query("SELECT * FROM weight_entries ORDER BY timestamp ASC")
    fun observeAll(): LiveData<List<WeightEntry>>

    @Query("SELECT * FROM weight_entries ORDER BY timestamp DESC LIMIT 30")
    fun observeRecent(): LiveData<List<WeightEntry>>

    @Insert
    suspend fun insert(entry: WeightEntry)

    @Query("DELETE FROM weight_entries")
    suspend fun clear()
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements ORDER BY earnedAt DESC LIMIT 20")
    fun observeRecent(): LiveData<List<Achievement>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(a: Achievement)

    @Query("DELETE FROM achievements")
    suspend fun clear()
}

@Dao
interface RewardDao {
    @Query("SELECT * FROM owned_rewards")
    fun observeAll(): LiveData<List<RewardOwned>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(r: RewardOwned)

    @Query("SELECT EXISTS(SELECT 1 FROM owned_rewards WHERE rewardId = :id)")
    suspend fun isOwned(id: String): Boolean

    @Query("DELETE FROM owned_rewards")
    suspend fun clear()
}
