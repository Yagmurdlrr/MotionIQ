package com.yagmurdlr.motioniq.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.yagmurdlr.motioniq.ui.home.exercises
import com.yagmurdlr.motioniq.ui.summary.SummaryScreen
import com.yagmurdlr.motioniq.ui.summary.SummaryViewModel
import com.yagmurdlr.motioniq.ui.summary.estimateKcal
import com.yagmurdlr.motioniq.ui.workout.WorkoutScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "main",
        enterTransition = { fadeIn(tween(150)) },
        exitTransition = { fadeOut(tween(150)) },
        popEnterTransition = { fadeIn(tween(150)) },
        popExitTransition = { fadeOut(tween(150)) }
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
                },
                onFinish = { reps, seconds, reliability ->
                    navController.navigate("summary/$exerciseId/$reps/$seconds/$reliability") {
                        popUpTo("main")   // antrenman ekranını geçmişten çıkar
                    }
                }
            )
        }

        composable("summary/{exerciseId}/{reps}/{seconds}/{reliability}") { backStackEntry ->
            val exerciseId = backStackEntry.arguments?.getString("exerciseId") ?: "squat"
            val reps = backStackEntry.arguments?.getString("reps")?.toIntOrNull() ?: 0
            val seconds = backStackEntry.arguments?.getString("seconds")?.toIntOrNull() ?: 0
            val reliability = backStackEntry.arguments?.getString("reliability")?.toIntOrNull() ?: 0
            val exerciseName = exercises.find { it.id == exerciseId }?.name ?: "Egzersiz"

            val summaryViewModel: SummaryViewModel = viewModel()

            val profile by summaryViewModel.profile.collectAsState(initial = null)
            val kcal = if (reps == 0) 0 else estimateKcal(seconds, weightKg = profile?.weightKg ?: 70f)

            SummaryScreen(
                exerciseName = exerciseName,
                reps = reps,
                durationSeconds = seconds,
                kcal = kcal,
                reliability = reliability,
                onDone = {
                    summaryViewModel.saveSession(exerciseId, reps, seconds, kcal, reliability) {
                        navController.popBackStack()
                    }
                },
                onAgain = {
                    summaryViewModel.saveSession(exerciseId, reps, seconds, kcal, reliability) {
                        navController.navigate("workout/$exerciseId") {
                            popUpTo("main")
                        }
                    }
                }
            )
        }
    }
}