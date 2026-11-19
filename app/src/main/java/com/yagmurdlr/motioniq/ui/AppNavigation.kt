package com.yagmurdlr.motioniq.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.yagmurdlr.motioniq.ui.workout.WorkoutScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "main"
    ) {

        composable("main") {
            MotionIQApp(
                onStartWorkout = { exerciseId ->
                    navController.navigate("workout/$exerciseId")
                }
            )
        }

        composable("workout/{exerciseId}") { backStackEntry ->
            val exerciseId = backStackEntry.arguments?.getString("exerciseId") ?: "squat"
            WorkoutScreen(
                exerciseId = exerciseId,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}