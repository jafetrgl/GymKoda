package com.gymkoda.data.database.dao

import androidx.room.*
import com.gymkoda.data.database.entities.ExerciseSet
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseSetDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(set: ExerciseSet): Long

    @Delete
    suspend fun delete(set: ExerciseSet)

    @Query("SELECT * FROM exercise_sets WHERE sessionId = :sessionId ORDER BY exerciseName ASC, setNumber ASC")
    fun getSetsForSession(sessionId: Long): Flow<List<ExerciseSet>>

    @Query("SELECT * FROM exercise_sets WHERE sessionId = :sessionId ORDER BY exerciseName ASC, setNumber ASC")
    suspend fun getSetsForSessionOnce(sessionId: Long): List<ExerciseSet>

    @Query("""
        SELECT es.* FROM exercise_sets es
        INNER JOIN workout_sessions ws ON es.sessionId = ws.id
        WHERE ws.dayOfWeek = :dayOfWeek
        AND es.exerciseName = :exerciseName
        ORDER BY ws.dateEpochDay DESC
        LIMIT 50
    """)
    suspend fun getLastSetsForExerciseOnDay(dayOfWeek: Int, exerciseName: String): List<ExerciseSet>
}
