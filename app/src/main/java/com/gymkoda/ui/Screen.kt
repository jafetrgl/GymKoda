package com.gymkoda.ui

sealed class Screen(val route: String) {
    object WeeklyPlanner : Screen("weekly_planner")
    object Records : Screen("records")
    data class Workout(val dayOfWeek: Int = 0) : Screen("workout/{dayOfWeek}") {
        fun createRoute(day: Int) = "workout/$day"
    }
    data class DayPlan(val dayOfWeek: Int = 0) : Screen("day_plan/{dayOfWeek}") {
        fun createRoute(day: Int) = "day_plan/$day"
    }
}
