package com.example.calisthenicsapp.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.calisthenicsapp.ui.programs.ProgramsListScreen
import com.example.calisthenicsapp.ui.programs.ProgramDetailScreen
import com.example.calisthenicsapp.ui.settings.SettingsScreen
import com.example.calisthenicsapp.ui.stats.StatisticsScreen
import com.example.calisthenicsapp.ui.theme.CardBackground
import com.example.calisthenicsapp.ui.theme.DarkBackground
import com.example.calisthenicsapp.ui.theme.NeonLime
import com.example.calisthenicsapp.ui.theme.TextGray
import com.example.calisthenicsapp.ui.theme.TextWhite
import com.example.calisthenicsapp.ui.workout.WorkoutScreen
import com.example.calisthenicsapp.viewmodel.CalisthenicsViewModel

@Composable
fun AppNavigation(viewModel: CalisthenicsViewModel) {
    val navController = rememberNavController()
    
    // Determine current route for bottom nav highlighting
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route?.substringBefore("/")

    val activeProgramId by viewModel.activeProgramId.collectAsState()
    val timerSeconds by viewModel.timerSeconds.collectAsState()
    val nextActionText by viewModel.nextActionText.collectAsState()

    Scaffold(
        bottomBar = {
            if (currentRoute != "workout") {
                CustomBottomNavigation(
                    currentRoute = currentRoute,
                    onHomeClick = { navController.navigate("programsList") { launchSingleTop = true } },
                    onStatsClick = { navController.navigate("statistics") { launchSingleTop = true } },
                    onSettingsClick = { navController.navigate("settings") { launchSingleTop = true } }
                )
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            NavHost(navController = navController, startDestination = "programsList") {
                composable("programsList") {
                    ProgramsListScreen(
                        viewModel = viewModel, 
                        onProgramClick = { program ->
                            navController.navigate("programDetail/${program.id}")
                        },
                        onNavigateToStats = {
                            navController.navigate("stats")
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
                        viewModel = viewModel
                    )
                }

                composable("settings") {
                    SettingsScreen(viewModel = viewModel)
                }
            }

            // Global Overlay per l'allenamento in background (se non siamo già in workout)
            if (activeProgramId != null && currentRoute != "workout") {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    GlobalWorkoutOverlay(
                        timerSeconds = timerSeconds,
                        nextActionText = nextActionText,
                        onReturnToWorkout = { navController.navigate("workout/$activeProgramId") },
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
fun GlobalWorkoutOverlay(
    timerSeconds: Int, 
    nextActionText: String,
    onReturnToWorkout: () -> Unit,
    viewModel: CalisthenicsViewModel
) {
    val haptic = LocalHapticFeedback.current

    AnimatedVisibility(
        visible = true,
        enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(500)),
        exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(500)),
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onReturnToWorkout() },
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = NeonLime)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Return Text
                Column(modifier = Modifier.weight(1f)) {
                    Text("Allenamento Attivo", color = DarkBackground, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    if (timerSeconds > 0) {
                        Text(nextActionText, color = DarkBackground.copy(alpha = 0.8f), fontSize = 12.sp, maxLines = 1)
                    } else {
                        Text("Tocca per tornare", color = DarkBackground.copy(alpha = 0.7f), fontSize = 12.sp)
                    }
                }

                // Timer Controls
                if (timerSeconds > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { 
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.adjustTimer(-15) 
                            },
                            modifier = Modifier.clip(CircleShape).background(DarkBackground.copy(alpha = 0.1f)).size(32.dp)
                        ) {
                            Text("-", color = DarkBackground, fontWeight = FontWeight.Bold)
                        }
                        
                        Text(
                            text = "${timerSeconds}s", 
                            color = DarkBackground, 
                            fontSize = 20.sp, 
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        
                        IconButton(
                            onClick = { 
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.adjustTimer(15) 
                            },
                            modifier = Modifier.clip(CircleShape).background(DarkBackground.copy(alpha = 0.1f)).size(32.dp)
                        ) {
                            Text("+", color = DarkBackground, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Icon(Icons.Default.Home, contentDescription = null, tint = DarkBackground) // Mock icon if no timer
                }
            }
        }
    }
}

@Composable
fun CustomBottomNavigation(
    currentRoute: String?,
    onHomeClick: () -> Unit,
    onStatsClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clip(RoundedCornerShape(40.dp))
            .background(CardBackground)
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            
            // Left: Statistics
            IconButton(onClick = onStatsClick) {
                val isSelected = currentRoute == "statistics"
                val tint = if (isSelected) DarkBackground else TextGray
                val modifier = if (isSelected) Modifier.clip(CircleShape).background(TextWhite).padding(8.dp) else Modifier
                Box(modifier = modifier, contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Person, contentDescription = "Stats", tint = tint)
                }
            }

            // Center: Home
            IconButton(onClick = onHomeClick) {
                val isSelected = currentRoute == "programsList" || currentRoute == "programDetail"
                val tint = if (isSelected) DarkBackground else TextGray
                val modifier = if (isSelected) Modifier.clip(CircleShape).background(TextWhite).padding(8.dp) else Modifier
                Box(modifier = modifier, contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Home, contentDescription = "Home", tint = tint)
                }
            }
            
            // Right: Settings
            IconButton(onClick = onSettingsClick) {
                val isSelected = currentRoute == "settings"
                val tint = if (isSelected) DarkBackground else TextGray
                val modifier = if (isSelected) Modifier.clip(CircleShape).background(TextWhite).padding(8.dp) else Modifier
                Box(modifier = modifier, contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = tint)
                }
            }
        }
    }
}
