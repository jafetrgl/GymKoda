package com.gymkoda.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gymkoda.data.database.AppDatabase
import com.gymkoda.data.database.entities.PlannedExercise
import com.gymkoda.data.repository.GymRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PlannerViewModel(app: Application) : AndroidViewModel(app) {

    private val db = AppDatabase.getInstance(app)
    private val repo = GymRepository(
        db.plannedExerciseDao(),
        db.workoutSessionDao(),
        db.exerciseSetDao(),
        db.personalRecordDao()
    )

    val allExercises: StateFlow<Map<Int, List<PlannedExercise>>> =
        repo.getAllPlannedExercises()
            .map { list -> list.groupBy { it.dayOfWeek } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun addExercise(
        day: Int,
        name: String,
        sets: Int,
        reps: Int,
        restSeconds: Int
    ) = viewModelScope.launch {
        val order = repo.countExercisesForDay(day)
        repo.addPlannedExercise(
            PlannedExercise(
                dayOfWeek = day,
                exerciseName = name.trim(),
                targetSets = sets,
                targetReps = reps,
                restSeconds = restSeconds,
                orderIndex = order
            )
        )
    }

    fun updateExercise(exercise: PlannedExercise) = viewModelScope.launch {
        repo.updatePlannedExercise(exercise)
    }

    fun deleteExercise(exercise: PlannedExercise) = viewModelScope.launch {
        repo.deletePlannedExercise(exercise)
    }
}
