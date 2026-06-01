package com.gymkoda.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Récord personal por ejercicio: máximo peso y máximas reps en una sola serie.
 */
@Entity(tableName = "personal_records")
data class PersonalRecord(
    @PrimaryKey val exerciseName: String,
    val maxWeightKg: Float,
    val maxReps: Int,
    val lastUpdatedEpochDay: Long
)
