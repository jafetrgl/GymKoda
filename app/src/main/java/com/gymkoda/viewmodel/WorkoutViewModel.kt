package com.gymkoda.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gymkoda.data.database.AppDatabase
import com.gymkoda.data.database.entities.ExerciseSet
import com.gymkoda.data.database.entities.PlannedExercise
import com.gymkoda.data.database.entities.WorkoutSession
import com.gymkoda.data.repository.GymRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class WorkoutUiState(
    val session: WorkoutSession? = null,
    val plannedExercises: List<PlannedExercise> = emptyList(),
    val loggedSets: List<ExerciseSet> = emptyList(),
    // map exerciseName -> last week's sets
    val lastWeekSets: Map<String, List<ExerciseSet>> = emptyMap(),
    val isLoading: Boolean = true,
    val isWorkoutFinished: Boolean = false
)

data class TimerState(
    val isRunning: Boolean = false,
    val totalSeconds: Int = 120,
    val remainingSeconds: Int = 120,
    val exerciseName: String = ""
)

class WorkoutViewModel(app: Application) : AndroidViewModel(app) {

    private val db = AppDatabase.getInstance(app)
    private val repo = GymRepository(
        db.plannedExerciseDao(),
        db.workoutSessionDao(),
        db.exerciseSetDao(),
        db.personalRecordDao()
    )

    private val _uiState = MutableStateFlow(WorkoutUiState())
    val uiState: StateFlow<WorkoutUiState> = _uiState.asStateFlow()

    private val _timerState = MutableStateFlow(TimerState())
    val timerState: StateFlow<TimerState> = _timerState.asStateFlow()

    private val _elapsedSeconds = MutableStateFlow(0L)
    val elapsedSeconds: StateFlow<Long> = _elapsedSeconds.asStateFlow()

    private var timerJob: Job? = null
    private var workoutTimerJob: Job? = null
    private var loadJob: Job? = null
    private var currentDayOfWeek: Int = 1

    fun loadDay(dayOfWeek: Int) {
        if (currentDayOfWeek == dayOfWeek && !_uiState.value.isLoading && _uiState.value.session != null) return
        currentDayOfWeek = dayOfWeek
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            var session = repo.getOrCreateSessionForToday(dayOfWeek)

            // Inicializar startTimeEpochMs si no estaba guardado (ej: migración desde v1)
            if (session.startTimeEpochMs == 0L && session.durationSeconds == 0L) {
                session = repo.initStartTime(session)
            }

            // Collect planned exercises once
            val planned = repo.getExercisesForDay(dayOfWeek).first()

            // Collect last week's sets for each exercise
            val lastWeek = planned.associate { ex ->
                ex.exerciseName to repo.getLastWeekSets(dayOfWeek, ex.exerciseName, session.id)
            }

            _uiState.update {
                it.copy(
                    session = session,
                    plannedExercises = planned,
                    lastWeekSets = lastWeek,
                    isLoading = false
                )
            }

            // Arrancar el cronómetro solo si el entrenamiento no está finalizado
            if (session.durationSeconds == 0L) {
                startWorkoutTimer(session.startTimeEpochMs)
            } else {
                _elapsedSeconds.value = session.durationSeconds
            }

            // Keep logged sets updated reactively — this suspends until job is cancelled
            repo.getSetsForSession(session.id).collect { sets ->
                _uiState.update { it.copy(loggedSets = sets) }
            }
        }
    }

    fun logSet(exerciseName: String, setNumber: Int, reps: Int, weightKg: Float) {
        val session = _uiState.value.session ?: return
        viewModelScope.launch {
            repo.logSet(
                ExerciseSet(
                    sessionId = session.id,
                    exerciseName = exerciseName,
                    setNumber = setNumber,
                    reps = reps,
                    weightKg = weightKg
                )
            )
        }
    }

    fun deleteSet(set: ExerciseSet) = viewModelScope.launch {
        repo.deleteSet(set)
    }

    // ─── Cronómetro de entrenamiento ──────────────────────────────────────────

    private fun startWorkoutTimer(startTimeEpochMs: Long) {
        workoutTimerJob?.cancel()
        workoutTimerJob = viewModelScope.launch {
            while (true) {
                _elapsedSeconds.value = (System.currentTimeMillis() - startTimeEpochMs) / 1000L
                delay(1000L)
            }
        }
    }

    fun finishWorkout() {
        val session = _uiState.value.session ?: return
        if (session.durationSeconds > 0L) return  // ya finalizado
        workoutTimerJob?.cancel()
        val elapsed = _elapsedSeconds.value
        viewModelScope.launch {
            repo.finishSession(session.id, elapsed)
            _uiState.update { it.copy(isWorkoutFinished = true) }
        }
    }

    // ─── Temporizador de descanso ──────────────────────────────────────────────

    fun startTimer(seconds: Int, exerciseName: String) {
        timerJob?.cancel()
        _timerState.value = TimerState(
            isRunning = true,
            totalSeconds = seconds,
            remainingSeconds = seconds,
            exerciseName = exerciseName
        )
        timerJob = viewModelScope.launch {
            var remaining = seconds
            while (remaining > 0) {
                delay(1000L)
                remaining--
                _timerState.update { it.copy(remainingSeconds = remaining) }
            }
            _timerState.update { it.copy(isRunning = false) }
        }
    }

    fun stopTimer() {
        timerJob?.cancel()
        _timerState.update { it.copy(isRunning = false) }
    }

    fun resetTimer() {
        timerJob?.cancel()
        _timerState.update {
            it.copy(isRunning = false, remainingSeconds = it.totalSeconds)
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        workoutTimerJob?.cancel()
        loadJob?.cancel()
    }
}
