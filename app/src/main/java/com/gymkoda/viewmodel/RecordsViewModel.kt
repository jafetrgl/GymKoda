package com.gymkoda.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gymkoda.data.database.AppDatabase
import com.gymkoda.data.database.entities.PersonalRecord
import com.gymkoda.data.repository.GymRepository
import kotlinx.coroutines.flow.*

class RecordsViewModel(app: Application) : AndroidViewModel(app) {

    private val db = AppDatabase.getInstance(app)
    private val repo = GymRepository(
        db.plannedExerciseDao(),
        db.workoutSessionDao(),
        db.exerciseSetDao(),
        db.personalRecordDao()
    )

    val records: StateFlow<List<PersonalRecord>> =
        repo.getAllPersonalRecords()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
