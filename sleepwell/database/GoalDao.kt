package com.example.sleepwell.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.sleepwell.models.Goal

@Dao
interface GoalDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(goal: Goal): Long

    @Update
    suspend fun update(goal: Goal)

    @Delete
    suspend fun delete(goal: Goal)

    @Query("SELECT * FROM goals WHERE userId = :userId ORDER BY startDate DESC")
    fun getAllGoals(userId: Long): LiveData<List<Goal>>

    @Query("SELECT * FROM goals WHERE userId = :userId AND isActive = 1 LIMIT 1")
    suspend fun getActiveGoal(userId: Long): Goal?

    @Query("SELECT * FROM goals WHERE userId = :userId ORDER BY startDate DESC")
    suspend fun getAllGoalsList(userId: Long): List<Goal>

    @Query("UPDATE goals SET isActive = 0 WHERE userId = :userId")
    suspend fun deactivateAllGoals(userId: Long)

    @Query("UPDATE goals SET achieved = :achieved WHERE id = :goalId")
    suspend fun updateAchievement(goalId: Long, achieved: Boolean)
}