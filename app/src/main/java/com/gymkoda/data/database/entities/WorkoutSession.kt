package com.gymkoda.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Sesión de entrenamiento realizada en una fecha concreta.
 */
@Entity(tableName = "workout_sessions")
data class WorkoutSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,       // LocalDate.toEpochDay()
    val dayOfWeek: Int,           // 1-7
    val notes: String = "",
    val startTimeEpochMs: Long = 0L,  // 0 = aún no iniciado
    val durationSeconds: Long = 0L    // 0 = en curso / no finalizado
)
