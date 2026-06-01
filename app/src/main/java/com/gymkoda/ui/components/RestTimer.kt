package com.gymkoda.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gymkoda.viewmodel.TimerState

@Composable
fun RestTimer(
    timerState: TimerState,
    onStop: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!timerState.isRunning && timerState.remainingSeconds == timerState.totalSeconds) return

    val progress = if (timerState.totalSeconds > 0)
        timerState.remainingSeconds.toFloat() / timerState.totalSeconds.toFloat()
    else 0f

    val color = when {
        progress > 0.5f -> MaterialTheme.colorScheme.primary
        progress > 0.25f -> Color(0xFFFFC107)
        else -> MaterialTheme.colorScheme.error
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Descanso — ${timerState.exerciseName}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))

            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.size(96.dp),
                    strokeWidth = 8.dp,
                    color = color,
                    trackColor = MaterialTheme.colorScheme.surface
                )
                Text(
                    text = formatTime(timerState.remainingSeconds),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (timerState.isRunning) {
                    OutlinedButton(onClick = onStop) {
                        Icon(Icons.Default.Pause, contentDescription = "Parar")
                        Spacer(Modifier.width(4.dp))
                        Text("Parar")
                    }
                }
                OutlinedButton(onClick = onReset) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reiniciar")
                    Spacer(Modifier.width(4.dp))
                    Text("Reiniciar")
                }
            }
        }
    }
}

fun formatTime(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%d:%02d".format(m, s)
}
