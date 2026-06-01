package com.gymkoda

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gymkoda.ui.Screen
import com.gymkoda.ui.screens.*
import com.gymkoda.ui.theme.GymKodaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GymKodaTheme {
                GymKodaApp()
            }
        }
    }
}

@Composable
fun GymKodaApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.WeeklyPlanner.route
    ) {
        composable(Screen.WeeklyPlanner.route) {
            WeeklyPlannerScreen(navController)
        }

        composable(Screen.Records.route) {
            RecordsScreen(navController)
        }

        composable(
            route = Screen.DayPlan().route,
            arguments = listOf(navArgument("dayOfWeek") { type = NavType.IntType })
        ) { backStackEntry ->
            val day = backStackEntry.arguments?.getInt("dayOfWeek") ?: 1
            DayPlanScreen(navController, day)
        }

        composable(
            route = Screen.Workout().route,
            arguments = listOf(navArgument("dayOfWeek") { type = NavType.IntType })
        ) { backStackEntry ->
            val day = backStackEntry.arguments?.getInt("dayOfWeek") ?: 1
            WorkoutScreen(navController, day)
        }
    }
}
