package com.example.lifeos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.lifeos.ui.ExerciseScreen
import com.example.lifeos.ui.HabitScreen
import com.example.lifeos.ui.MainViewModel
import com.example.lifeos.ui.WorkoutLoggerScreen
import com.example.lifeos.ui.HabitDetailScreen


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val navController = rememberNavController()

            // START DESTINATION IS NOW "dashboard"
            NavHost(navController = navController, startDestination = "dashboard") {

                // 1. THE DASHBOARD (HABITS)
                composable("dashboard") {
                    HabitScreen(
                        viewModel = viewModel,
                        onNavigateToGym = { navController.navigate("gym_list") },
                        onHabitClick = { habitId -> navController.navigate("habit_detail/$habitId") } // <--- NEW CLICK
                    )
                }

                composable("habit_detail/{habitId}") { backStackEntry ->
                    val idStr = backStackEntry.arguments?.getString("habitId")
                    val habitId = idStr?.toIntOrNull() ?: 0

                    HabitDetailScreen(
                        viewModel = viewModel,
                        habitId = habitId,
                        onBack = { navController.popBackStack() }
                    )
                }

                // 2. THE GYM LIST
                composable("gym_list") {
                    ExerciseScreen(
                        viewModel = viewModel,
                        onExerciseClick = { id -> navController.navigate("logger/$id") }
                    )
                }

                // 3. THE LOGGER
                composable("logger/{exerciseId}") { backStackEntry ->
                    val idString = backStackEntry.arguments?.getString("exerciseId")
                    val exerciseId = idString?.toIntOrNull() ?: 0

                    WorkoutLoggerScreen(
                        viewModel = viewModel,
                        exerciseId = exerciseId,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}