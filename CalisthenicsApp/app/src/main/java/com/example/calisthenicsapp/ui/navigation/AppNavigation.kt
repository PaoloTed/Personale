package com.example.calisthenicsapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.calisthenicsapp.ui.programs.ProgramsListScreen
import com.example.calisthenicsapp.ui.programs.ProgramDetailScreen
import com.example.calisthenicsapp.ui.workout.WorkoutScreen
import com.example.calisthenicsapp.ui.stats.StatisticsScreen
import com.example.calisthenicsapp.viewmodel.CalisthenicsViewModel

@Composable
fun AppNavigation(viewModel: CalisthenicsViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "programsList") {
        composable("programsList") {
            ProgramsListScreen(
                viewModel = viewModel, 
                onProgramClick = { program ->
                    navController.navigate("programDetail/${program.id}")
                },
                onNavigateToStats = {
                    navController.navigate("statistics")
                }
            )
        }
        
        composable(
            route = "programDetail/{programId}",
            arguments = listOf(navArgument("programId") { type = NavType.LongType })
        ) { backStackEntry ->
            val programId = backStackEntry.arguments?.getLong("programId") ?: return@composable
            ProgramDetailScreen(
                viewModel = viewModel, 
                programId = programId,
                onBack = { navController.popBackStack() },
                onStartWorkout = { 
                    navController.navigate("workout/$programId")
                }
            )
        }

        composable(
            route = "workout/{programId}",
            arguments = listOf(navArgument("programId") { type = NavType.LongType })
        ) { backStackEntry ->
            val programId = backStackEntry.arguments?.getLong("programId") ?: return@composable
            WorkoutScreen(
                viewModel = viewModel,
                programId = programId,
                onFinish = { navController.popBackStack(route = "programsList", inclusive = false) }
            )
        }

        composable("statistics") {
            StatisticsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
