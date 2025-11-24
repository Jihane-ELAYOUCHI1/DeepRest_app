package com.example.sleepwell.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.sleepwell.models.SleepSession

@Dao
interface SleepSessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: SleepSession): Long

    @Update
    suspend fun update(session: SleepSession)

    @Delete
    suspend fun delete(session: SleepSession)

    @Query("SELECT * FROM sleep_sessions WHERE userId = :userId ORDER BY date DESC")
    fun getAllSessions(userId: Long): LiveData<List<SleepSession>>

    @Query("SELECT * FROM sleep_sessions WHERE userId = :userId ORDER BY date DESC LIMIT 1")
    suspend fun getLastSession(userId: Long): SleepSession?

    @Query("SELECT * FROM sleep_sessions WHERE userId = :userId ORDER BY date DESC LIMIT 7")
    suspend fun getLastSevenSessions(userId: Long): List<SleepSession>

    @Query("SELECT * FROM sleep_sessions WHERE userId = :userId AND date >= :startDate ORDER BY date DESC")
    suspend fun getSessionsFromDate(userId: Long, startDate: Long): List<SleepSession>

    @Query("SELECT AVG(duration) FROM sleep_sessions WHERE userId = :userId AND date >= :startDate")
    suspend fun getAverageDuration(userId: Long, startDate: Long): Float?

    @Query("DELETE FROM sleep_sessions WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: Long)
}