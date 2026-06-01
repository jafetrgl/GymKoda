package com.gymkoda.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.gymkoda.data.database.entities.PlannedExercise
import com.gymkoda.viewmodel.PlannerViewModel

private val DAY_NAMES_MAP = mapOf(
    1 to "Lunes", 2 to "Martes", 3 to "Miércoles", 4 to "Jueves",
    5 to "Viernes", 6 to "Sábado", 7 to "Domingo"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayPlanScreen(navController: NavController, dayOfWeek: Int) {
    val vm: PlannerViewModel = viewModel()
    val allExercises by vm.allExercises.collectAsState()
    val exercises = allExercises[dayOfWeek] ?: emptyList()

    var showDialog by remember { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<PlannedExercise?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(DAY_NAMES_MAP[dayOfWeek] ?: "Día $dayOfWeek") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { editTarget = null; showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Añadir ejercicio")
            }
        }
    ) { padding ->
        if (exercises.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Sin ejercicios", style = MaterialTheme.typography.titleMedium)
                    Text("Toca + para añadir", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(exercises, key = { it.id }) { ex ->
                    PlannedExerciseCard(
                        exercise = ex,
                        onEdit = { editTarget = ex; showDialog = true },
                        onDelete = { vm.deleteExercise(ex) }
                    )
                }
            }
        }
    }

    if (showDialog) {
        ExerciseFormDialog(
            initial = editTarget,
            onDismiss = { showDialog = false },
            onSave = { name, sets, reps, rest ->
                if (editTarget != null) {
                    vm.updateExercise(editTarget!!.copy(
                        exerciseName = name,
                        targetSets = sets,
                        targetReps = reps,
                        restSeconds = rest
                    ))
                } else {
                    vm.addExercise(dayOfWeek, name, sets, reps, rest)
                }
                showDialog = false
            }
        )
    }
}

@Composable
private fun PlannedExerciseCard(
    exercise: PlannedExercise,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        onClick = onEdit
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(exercise.exerciseName, fontWeight = FontWeight.SemiBold)
                Text(
                    "${exercise.targetSets} series × ${exercise.targetReps} reps · Descanso: ${exercise.restSeconds}s",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar",
                    tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun ExerciseFormDialog(
    initial: PlannedExercise?,
    onDismiss: () -> Unit,
    onSave: (name: String, sets: Int, reps: Int, rest: Int) -> Unit
) {
    var name by remember { mutableStateOf(initial?.exerciseName ?: "") }
    var sets by remember { mutableStateOf(initial?.targetSets?.toString() ?: "3") }
    var reps by remember { mutableStateOf(initial?.targetReps?.toString() ?: "10") }
    var rest by remember { mutableStateOf(initial?.restSeconds?.toString() ?: "120") }
    var nameError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nuevo ejercicio" else "Editar ejercicio") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; nameError = false },
                    label = { Text("Nombre del ejercicio") },
                    isError = nameError,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sets,
                        onValueChange = { sets = it },
                        label = { Text("Series") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = reps,
                        onValueChange = { reps = it },
                        label = { Text("Reps") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = rest,
                    onValueChange = { rest = it },
                    label = { Text("Descanso (segundos)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isBlank()) { nameError = true; return@Button }
                onSave(
                    name.trim(),
                    sets.toIntOrNull()?.coerceAtLeast(1) ?: 3,
                    reps.toIntOrNull()?.coerceAtLeast(1) ?: 10,
                    rest.toIntOrNull()?.coerceAtLeast(10) ?: 120
                )
            }) { Text("Guardar") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
