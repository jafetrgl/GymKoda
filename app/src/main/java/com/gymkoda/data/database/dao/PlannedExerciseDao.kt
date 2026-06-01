package com.gymkoda.data.database.dao

import androidx.room.*
import com.gymkoda.data.database.entities.PlannedExercise
import kotlinx.coroutines.flow.Flow

@Dao
interface PlannedExerciseDao {

    @Query("SELECT * FROM planned_exercises WHERE dayOfWeek = :day ORDER BY orderIndex ASC")
    fun getExercisesForDay(day: Int): Flow<List<PlannedExercise>>

    @Query("SELECT * FROM planned_exercises ORDER BY dayOfWeek ASC, orderIndex ASC")
    fun getAllPlannedExercises(): Flow<List<PlannedExercise>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(exercise: PlannedExercise): Long

    @Update
    suspend fun update(exercise: PlannedExercise)

    @Delete
    suspend fun delete(exercise: PlannedExercise)

    @Query("SELECT COUNT(*) FROM planned_exercises WHERE dayOfWeek = :day")
    suspend fun countForDay(day: Int): Int
}
