package com.yagmurdlr.motioniq.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.yagmurdlr.motioniq.ui.workout.WorkoutScreen

@Composable
fun AppNavigation() {
    // Şoför: ekranlar arasında gidip gelmeyi o yönetiyor
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "main") {

        // 1. durak: alt menülü ana kısım
        composable("main") {
            MotionIQApp(
                onStartWorkout = { exerciseId ->
                    navController.navigate("workout/$exerciseId")
                }
            )
        }

        // 2. durak: antrenman ekranı. {exerciseId} = adresin içindeki değişken kısım
        composable("workout/{exerciseId}") { backStackEntry ->
            val exerciseId = backStackEntry.arguments?.getString("exerciseId") ?: "squat"
            WorkoutScreen(
                exerciseId = exerciseId,
                onBack = { navController.popBackStack() } // bir önceki ekrana dön
            )
        }
    }
}