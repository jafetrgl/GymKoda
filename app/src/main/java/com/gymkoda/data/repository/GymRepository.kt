package com.gymkoda.data.repository

import com.gymkoda.data.database.dao.*
import com.gymkoda.data.database.entities.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class GymRepository(
    private val plannedExerciseDao: PlannedExerciseDao,
    private val workoutSessionDao: WorkoutSessionDao,
    private val exerciseSetDao: ExerciseSetDao,
    private val personalRecordDao: PersonalRecordDao
) {

    // ─── Rutina planificada ───────────────────────────────────────────────────

    fun getExercisesForDay(day: Int): Flow<List<PlannedExercise>> =
        plannedExerciseDao.getExercisesForDay(day)

    fun getAllPlannedExercises(): Flow<List<PlannedExercise>> =
        plannedExerciseDao.getAllPlannedExercises()

    suspend fun addPlannedExercise(exercise: PlannedExercise): Long =
        plannedExerciseDao.insert(exercise)

    suspend fun updatePlannedExercise(exercise: PlannedExercise) =
        plannedExerciseDao.update(exercise)

    suspend fun deletePlannedExercise(exercise: PlannedExercise) =
        plannedExerciseDao.delete(exercise)

    suspend fun countExercisesForDay(day: Int): Int =
        plannedExerciseDao.countForDay(day)

    // ─── Sesiones ─────────────────────────────────────────────────────────────

    suspend fun getOrCreateSessionForToday(dayOfWeek: Int): WorkoutSession {
        val today = LocalDate.now().toEpochDay()
        return workoutSessionDao.getSessionByDateAndDay(today, dayOfWeek)
            ?: run {
                val startMs = System.currentTimeMillis()
                val id = workoutSessionDao.insert(
                    WorkoutSession(
                        dateEpochDay = today,
                        dayOfWeek = dayOfWeek,
                        startTimeEpochMs = startMs
                    )
                )
                WorkoutSession(id = id, dateEpochDay = today, dayOfWeek = dayOfWeek, startTimeEpochMs = startMs)
            }
    }

    /** Guarda el instante de inicio si aún no estaba registrado. */
    suspend fun initStartTime(session: WorkoutSession): WorkoutSession {
        if (session.startTimeEpochMs != 0L) return session
        val startMs = System.currentTimeMillis()
        workoutSessionDao.setStartTime(session.id, startMs)
        return session.copy(startTimeEpochMs = startMs)
    }

    /** Guarda la duración total del entrenamiento. */
    suspend fun finishSession(sessionId: Long, durationSeconds: Long) =
        workoutSessionDao.setDuration(sessionId, durationSeconds)

    suspend fun getLastSessionForDay(day: Int): WorkoutSession? =
        workoutSessionDao.getLastSessionForDay(day)

    fun getAllSessions(): Flow<List<WorkoutSession>> =
        workoutSessionDao.getAllSessions()

    // ─── Series ───────────────────────────────────────────────────────────────

    suspend fun logSet(set: ExerciseSet): Long {
        val id = exerciseSetDao.insert(set)
        updatePersonalRecord(set)
        return id
    }

    suspend fun deleteSet(set: ExerciseSet) =
        exerciseSetDao.delete(set)

    fun getSetsForSession(sessionId: Long): Flow<List<ExerciseSet>> =
        exerciseSetDao.getSetsForSession(sessionId)

    /**
     * Devuelve los pesos/reps usados la última vez que se entrenó este ejercicio
     * en este día de la semana (excluyendo la sesión actual).
     */
    suspend fun getLastWeekSets(dayOfWeek: Int, exerciseName: String, currentSessionId: Long): List<ExerciseSet> {
        val all = exerciseSetDao.getLastSetsForExerciseOnDay(dayOfWeek, exerciseName)
        // Excluir la sesión actual y tomar la primera sesión diferente
        val lastSessionId = all.firstOrNull { it.sessionId != currentSessionId }?.sessionId
            ?: return emptyList()
        return all.filter { it.sessionId == lastSessionId }
    }

    // ─── Récords personales ───────────────────────────────────────────────────

    fun getAllPersonalRecords(): Flow<List<PersonalRecord>> =
        personalRecordDao.getAllRecords()

    private suspend fun updatePersonalRecord(set: ExerciseSet) {
        val current = personalRecordDao.getRecordForExercise(set.exerciseName)
        val today = LocalDate.now().toEpochDay()
        if (current == null) {
            personalRecordDao.insertOrUpdate(
                PersonalRecord(
                    exerciseName = set.exerciseName,
                    maxWeightKg = set.weightKg,
                    maxReps = set.reps,
                    lastUpdatedEpochDay = today
                )
            )
        } else {
            val newMaxWeight = maxOf(current.maxWeightKg, set.weightKg)
            val newMaxReps = maxOf(current.maxReps, set.reps)
            if (newMaxWeight > current.maxWeightKg || newMaxReps > current.maxReps) {
                personalRecordDao.insertOrUpdate(
                    current.copy(
                        maxWeightKg = newMaxWeight,
                        maxReps = newMaxReps,
                        lastUpdatedEpochDay = today
                    )
                )
            }
        }
    }
}
