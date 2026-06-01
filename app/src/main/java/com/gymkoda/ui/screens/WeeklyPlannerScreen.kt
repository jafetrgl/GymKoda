package com.gymkoda.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.gymkoda.ui.Screen
import com.gymkoda.viewmodel.PlannerViewModel

private val DAY_NAMES = listOf(
    1 to "Lunes",
    2 to "Martes",
    3 to "Miércoles",
    4 to "Jueves",
    5 to "Viernes",
    6 to "Sábado",
    7 to "Domingo"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeeklyPlannerScreen(navController: NavController) {
    val vm: PlannerViewModel = viewModel()
    val exercisesByDay by vm.allExercises.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("GymKoda", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.Records.route) }) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = "Récords")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            items(DAY_NAMES, key = { it.first }) { (day, name) ->
                val exercises = exercisesByDay[day] ?: emptyList()
                DayCard(
                    dayName = name,
                    exerciseCount = exercises.size,
                    onEdit = { navController.navigate(Screen.DayPlan(day).createRoute(day)) },
                    onStart = { navController.navigate(Screen.Workout(day).createRoute(day)) }
                )
            }
        }
    }
}

@Composable
private fun DayCard(
    dayName: String,
    exerciseCount: Int,
    onEdit: () -> Unit,
    onStart: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(dayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    if (exerciseCount > 0) "$exerciseCount ejercicio${if (exerciseCount > 1) "s" else ""}"
                    else "Sin ejercicios",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onEdit) { Text("Planificar") }
                if (exerciseCount > 0) {
                    Button(onClick = onStart) {
                        Icon(Icons.Default.FitnessCenter, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Entrenar")
                    }
                }
            }
        }
    }
}
