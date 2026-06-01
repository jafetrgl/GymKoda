package com.gymkoda.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Ejercicio planificado para un día de la semana.
 * dayOfWeek: 1=Lunes, 2=Martes, ..., 7=Domingo
 */
@Entity(tableName = "planned_exercises")
data class PlannedExercise(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayOfWeek: Int,       // 1-7
    val exerciseName: String,
    val targetSets: Int,
    val targetReps: Int,
    val restSeconds: Int = 120,
    val orderIndex: Int = 0
)
