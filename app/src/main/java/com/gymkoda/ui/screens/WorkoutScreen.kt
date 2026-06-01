package com.gymkoda.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.gymkoda.data.database.entities.ExerciseSet
import com.gymkoda.data.database.entities.PlannedExercise
import com.gymkoda.ui.components.RestTimer
import com.gymkoda.viewmodel.WorkoutViewModel
import kotlinx.coroutines.flow.StateFlow

private val DAY_NAMES_WK = mapOf(
    1 to "Lunes", 2 to "Martes", 3 to "Miércoles", 4 to "Jueves",
    5 to "Viernes", 6 to "Sábado", 7 to "Domingo"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(navController: NavController, dayOfWeek: Int) {
    val vm: WorkoutViewModel = viewModel()
    val uiState by vm.uiState.collectAsState()
    val timerState by vm.timerState.collectAsState()

    LaunchedEffect(dayOfWeek) { vm.loadDay(dayOfWeek) }

    // Navegar atrás cuando se finaliza el entrenamiento (evento único)
    LaunchedEffect(uiState.isWorkoutFinished) {
        if (uiState.isWorkoutFinished) navController.popBackStack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(DAY_NAMES_WK[dayOfWeek] ?: "Entrenamiento") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            // Cronómetro de entrenamiento
            item(key = "workout_timer") {
                WorkoutElapsedTimer(
                    elapsedSeconds = vm.elapsedSeconds,
                    isFinished = uiState.session?.durationSeconds?.let { it > 0L } ?: false
                )
            }

            // Timer de descanso flotante
            item(key = "timer") {
                RestTimer(
                    timerState = timerState,
                    onStop = { vm.stopTimer() },
                    onReset = { vm.resetTimer() }
                )
            }

            items(uiState.plannedExercises, key = { "ex_${it.id}" }) { plannedEx ->
                val loggedForEx = uiState.loggedSets.filter { it.exerciseName == plannedEx.exerciseName }
                val lastWeekForEx = uiState.lastWeekSets[plannedEx.exerciseName] ?: emptyList()

                ExerciseWorkoutCard(
                    planned = plannedEx,
                    loggedSets = loggedForEx,
                    lastWeekSets = lastWeekForEx,
                    onLogSet = { reps, weight ->
                        val nextSet = (loggedForEx.maxOfOrNull { it.setNumber } ?: 0) + 1
                        vm.logSet(plannedEx.exerciseName, nextSet, reps, weight)
                        vm.startTimer(plannedEx.restSeconds, plannedEx.exerciseName)
                    },
                    onDeleteSet = { vm.deleteSet(it) }
                )
            }

            // Botón finalizar entrenamiento
            if (uiState.session?.durationSeconds == 0L) {
                item(key = "finish_button") {
                    Button(
                        onClick = { vm.finishWorkout() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Finalizar entrenamiento")
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkoutElapsedTimer(
    elapsedSeconds: StateFlow<Long>,
    isFinished: Boolean
) {
    val seconds by elapsedSeconds.collectAsState()
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    val timeText = "%02d:%02d:%02d".format(h, m, s)
    val label = if (isFinished) "Tiempo total" else "Tiempo de entrenamiento"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isFinished)
                MaterialTheme.colorScheme.secondaryContainer
            else
                MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Timer,
                    contentDescription = null,
                    tint = if (isFinished)
                        MaterialTheme.colorScheme.onSecondaryContainer
                    else
                        MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isFinished)
                        MaterialTheme.colorScheme.onSecondaryContainer
                    else
                        MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text(
                timeText,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = if (isFinished)
                    MaterialTheme.colorScheme.onSecondaryContainer
                else
                    MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun ExerciseWorkoutCard(
    planned: PlannedExercise,
    loggedSets: List<ExerciseSet>,
    lastWeekSets: List<ExerciseSet>,
    onLogSet: (reps: Int, weight: Float) -> Unit,
    onDeleteSet: (ExerciseSet) -> Unit
) {
    var showLogForm by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Cabecera del ejercicio
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(planned.exerciseName, fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Objetivo: ${planned.targetSets} series × ${planned.targetReps} reps",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Timer, contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(2.dp))
                    Text("${planned.restSeconds}s",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Series de la semana pasada (referencia)
            if (lastWeekSets.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.surface)
                Spacer(Modifier.height(6.dp))
                Text("Semana anterior:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary)
                lastWeekSets.forEach { s ->
                    Text(
                        "  Serie ${s.setNumber}: ${s.reps} reps × ${"%.1f".format(s.weightKg)} kg",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Series registradas hoy
            if (loggedSets.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.surface)
                Spacer(Modifier.height(6.dp))
                Text("Hoy:", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface)
                loggedSets.forEach { s ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "  Serie ${s.setNumber}: ${s.reps} reps × ${"%.1f".format(s.weightKg)} kg",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { onDeleteSet(s) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Borrar serie",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Formulario para registrar serie
            if (showLogForm) {
                SetLogForm(
                    setNumber = (loggedSets.maxOfOrNull { it.setNumber } ?: 0) + 1,
                    suggestionReps = lastWeekSets.getOrNull(loggedSets.size)?.reps ?: planned.targetReps,
                    suggestionWeight = lastWeekSets.getOrNull(loggedSets.size)?.weightKg ?: 0f,
                    onLog = { r, w -> onLogSet(r, w); showLogForm = false },
                    onCancel = { showLogForm = false }
                )
            } else {
                Button(
                    onClick = { showLogForm = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Registrar serie ${(loggedSets.maxOfOrNull { it.setNumber } ?: 0) + 1}")
                }
            }
        }
    }
}

@Composable
private fun SetLogForm(
    setNumber: Int,
    suggestionReps: Int,
    suggestionWeight: Float,
    onLog: (reps: Int, weight: Float) -> Unit,
    onCancel: () -> Unit
) {
    var reps by remember { mutableStateOf(suggestionReps.toString()) }
    var weight by remember {
        mutableStateOf(
            if (suggestionWeight > 0f) String.format(java.util.Locale.US, "%.1f", suggestionWeight) else ""
        )
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Serie $setNumber", fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = reps,
                    onValueChange = { reps = it },
                    label = { Text("Reps") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Peso (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val r = reps.toIntOrNull() ?: return@Button
                        val w = weight.replace(',', '.').toFloatOrNull() ?: 0f
                        onLog(r, w)
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("✓ Guardar") }
                OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                    Text("Cancelar")
                }
            }
        }
    }
}
