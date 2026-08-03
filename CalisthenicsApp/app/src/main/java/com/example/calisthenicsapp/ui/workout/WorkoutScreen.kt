package com.example.calisthenicsapp.ui.workout

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calisthenicsapp.data.entities.WorkoutExercise
import com.example.calisthenicsapp.ui.theme.*
import com.example.calisthenicsapp.viewmodel.CalisthenicsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(
    viewModel: CalisthenicsViewModel,
    programId: Long,
    onFinish: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val exercises by viewModel.getExercisesForProgram(programId).collectAsState(initial = emptyList())
    val program = viewModel.programs.collectAsState().value.find { it.id == programId }

    val timerSeconds by viewModel.timerSeconds.collectAsState()
    
    // Evitiamo chiamate multiple a startWorkoutSession
    var sessionStarted by remember { mutableStateOf(false) }
    
    var showFinishDialog by remember { mutableStateOf(false) }
    var notesText by remember { mutableStateOf("") }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { /* Permesso accordato o negato */ }
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        
        if (program != null) {
            val historyId = viewModel.startWorkoutSession(program)
            if (exercises.isNotEmpty()) {
                viewModel.setCurrentExerciseForWear(exercises.first())
            }
        }
    }

    val currentExerciseIndex by viewModel.currentExerciseIndex.collectAsState()
    val currentSetIndex by viewModel.currentSetIndex.collectAsState()
    val nextActionText by viewModel.nextActionText.collectAsState()

    LaunchedEffect(nextActionText) {
        if (nextActionText == "Allenamento Completato!") {
            showFinishDialog = true
        }
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Allenamento in corso", color = TextWhite, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground),
                actions = {
                    Button(
                        onClick = { showFinishDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = DarkBackground),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Termina", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { paddingValues ->
        if (showFinishDialog) {
            AlertDialog(
                onDismissRequest = { showFinishDialog = false },
                containerColor = CardBackground,
                title = { Text("Allenamento completato!", color = TextWhite) },
                text = {
                    Column {
                        Text("Vuoi salvarlo?", color = TextWhite, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Aggiungi delle note (opzionale):", color = TextGray)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = notesText,
                            onValueChange = { notesText = it },
                            placeholder = { Text("Es. Ottime sensazioni...") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite,
                                focusedBorderColor = NeonLime,
                                unfocusedBorderColor = TextGray
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.finishWorkout(notesText.takeIf { it.isNotBlank() })
                        showFinishDialog = false
                        onFinish()
                    }) {
                        Text("Si", color = NeonLime, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { 
                        viewModel.discardWorkout()
                        showFinishDialog = false
                        onFinish()
                    }) {
                        Text("No", color = androidx.compose.ui.graphics.Color.Red, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(exercises) { index, exercise ->
                    val isPast = index < currentExerciseIndex
                    val isCurrent = index == currentExerciseIndex
                    val displaySet = if (isCurrent) currentSetIndex else if (isPast) exercise.sets else 1

                    ActiveExerciseCard(
                        exercise = exercise,
                        isCompleted = isPast,
                        currentSet = displaySet,
                        onSetComplete = { reps, weight ->
                            viewModel.logSet(
                                exercise = exercise,
                                setNumber = displaySet,
                                repsDone = reps,
                                weightUsed = weight,
                                onTargetUpdated = { }
                            )
                            // Timer is now handled automatically by logSet
                        }
                    )
                }
            }

            AnimatedVisibility(
                visible = timerSeconds > 0,
                enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(500)),
                exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(500)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp, start = 16.dp, end = 16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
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
                        IconButton(
                            onClick = { 
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.adjustTimer(-15)
                            },
                            modifier = Modifier.clip(CircleShape).background(DarkBackground.copy(alpha = 0.1f))
                        ) {
                            Text("-15s", color = DarkBackground, fontWeight = FontWeight.Bold)
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text(nextActionText, color = DarkBackground.copy(alpha = 0.8f), fontSize = 12.sp, maxLines = 1)
                            Text("${timerSeconds}s", color = DarkBackground, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                        }

                        IconButton(
                            onClick = { 
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.adjustTimer(15)
                            },
                            modifier = Modifier.clip(CircleShape).background(DarkBackground.copy(alpha = 0.1f))
                        ) {
                            Text("+15s", color = DarkBackground, fontWeight = FontWeight.Bold)
                        }
                        
                        IconButton(
                            onClick = { 
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.stopTimer()
                            },
                            modifier = Modifier.clip(CircleShape).background(DarkBackground.copy(alpha = 0.1f))
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Salta", tint = DarkBackground)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveExerciseCard(
    exercise: WorkoutExercise,
    isCompleted: Boolean,
    currentSet: Int,
    onSetComplete: (reps: Int, weight: Float) -> Unit
) {
    var repsInput by remember(currentSet) { mutableStateOf(exercise.repsTarget.toString()) }
    var weightInput by remember(currentSet) { mutableStateOf(exercise.weightTarget.toString()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) CardBackground else CardNeonPurple.copy(alpha = 0.9f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isCompleted) 0.dp else 4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = exercise.exerciseName, 
                style = MaterialTheme.typography.titleMedium,
                color = if (isCompleted) TextGray else DarkBackground,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
            Text(
                text = "Target: ${exercise.sets} Serie x ${exercise.repsTarget} reps, +${exercise.weightTarget}kg", 
                style = MaterialTheme.typography.bodyMedium,
                color = if (isCompleted) TextGray else DarkBackground.copy(alpha = 0.8f)
            )
            if (exercise.notes.isNotBlank()) {
                Text(
                    text = "Nota: ${exercise.notes}",
                    color = if (isCompleted) TextGray else DarkBackground.copy(alpha = 0.9f),
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            if (!isCompleted) {
                Text(
                    text = "Serie in corso: $currentSet di ${exercise.sets}",
                    color = DarkBackground,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = repsInput,
                        onValueChange = { repsInput = it },
                        label = { Text("Reps Fatte", color = DarkBackground.copy(alpha = 0.7f)) },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = DarkBackground,
                            unfocusedTextColor = DarkBackground,
                            focusedBorderColor = DarkBackground,
                            unfocusedBorderColor = DarkBackground.copy(alpha = 0.5f)
                        )
                    )
                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = { weightInput = it },
                        label = { Text("Peso Kg", color = DarkBackground.copy(alpha = 0.7f)) },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = DarkBackground,
                            unfocusedTextColor = DarkBackground,
                            focusedBorderColor = DarkBackground,
                            unfocusedBorderColor = DarkBackground.copy(alpha = 0.5f)
                        )
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = {
                        val reps = repsInput.toIntOrNull() ?: 0
                        val weight = weightInput.toFloatOrNull() ?: 0f
                        onSetComplete(reps, weight)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkBackground, contentColor = TextWhite)
                ) {
                    Text("Fatto! (Serie $currentSet)", fontWeight = FontWeight.Bold)
                }
            } else {
                Text(
                    text = "✓ Tutte le serie completate!", 
                    color = NeonLime, 
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
