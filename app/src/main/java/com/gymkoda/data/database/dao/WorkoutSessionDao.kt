package com.gymkoda.data.database.dao

import androidx.room.*
import com.gymkoda.data.database.entities.WorkoutSession
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutSessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: WorkoutSession): Long

    @Query("SELECT * FROM workout_sessions WHERE dateEpochDay = :epochDay AND dayOfWeek = :dayOfWeek LIMIT 1")
    suspend fun getSessionByDateAndDay(epochDay: Long, dayOfWeek: Int): WorkoutSession?

    @Query("SELECT * FROM workout_sessions WHERE dayOfWeek = :day ORDER BY dateEpochDay DESC LIMIT 1")
    suspend fun getLastSessionForDay(day: Int): WorkoutSession?

    @Query("SELECT * FROM workout_sessions ORDER BY dateEpochDay DESC")
    fun getAllSessions(): Flow<List<WorkoutSession>>

    @Query("SELECT * FROM workout_sessions WHERE dayOfWeek = :day ORDER BY dateEpochDay DESC")
    fun getSessionsForDay(day: Int): Flow<List<WorkoutSession>>

    @Query("UPDATE workout_sessions SET startTimeEpochMs = :startMs WHERE id = :id")
    suspend fun setStartTime(id: Long, startMs: Long)

    @Query("UPDATE workout_sessions SET durationSeconds = :duration WHERE id = :id")
    suspend fun setDuration(id: Long, duration: Long)
}
