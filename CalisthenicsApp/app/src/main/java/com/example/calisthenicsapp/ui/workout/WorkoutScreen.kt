package com.example.calisthenicsapp.ui.workout

import android.media.MediaPlayer
import android.media.RingtoneManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.calisthenicsapp.data.entities.WorkoutExercise
import com.example.calisthenicsapp.viewmodel.CalisthenicsViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(
    viewModel: CalisthenicsViewModel,
    programId: Long,
    onFinish: () -> Unit
) {
    val context = LocalContext.current
    val exercises by viewModel.getExercisesForProgram(programId).collectAsState(initial = emptyList())
    val program = viewModel.programs.collectAsState().value.find { it.id == programId }

    var timerSeconds by remember { mutableStateOf(0) }
    var timerActive by remember { mutableStateOf(false) }

    LaunchedEffect(program) {
        program?.let {
            viewModel.startWorkoutSession(it)
        }
    }

    LaunchedEffect(timerActive, timerSeconds) {
        if (timerActive && timerSeconds > 0) {
            delay(1000L)
            timerSeconds--
            if (timerSeconds == 0) {
                timerActive = false
                try {
                    val notification = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    val r = MediaPlayer.create(context, notification)
                    r.start()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Allenamento in corso") },
                actions = {
                    Button(onClick = onFinish) {
                        Text("Termina")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (timerSeconds > 0) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Recupero: $timerSeconds s", style = MaterialTheme.typography.headlineMedium)
                        Button(onClick = { timerSeconds = 0; timerActive = false }) {
                            Text("Salta Recupero")
                        }
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                itemsIndexed(exercises) { _, exercise ->
                    ActiveExerciseCard(
                        exercise = exercise,
                        onSetComplete = { reps, weight, setNumber ->
                            viewModel.logSet(
                                exercise = exercise,
                                setNumber = setNumber,
                                repsDone = reps,
                                weightUsed = weight,
                                onTargetUpdated = {
                                    // Notifica futura implementabile qui
                                }
                            )
                            timerSeconds = exercise.restTimeSeconds
                            timerActive = true
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ActiveExerciseCard(
    exercise: WorkoutExercise,
    onSetComplete: (reps: Int, weight: Float, setNumber: Int) -> Unit
) {
    var setsCompleted by remember { mutableStateOf(0) }
    var repsInput by remember { mutableStateOf(exercise.repsTarget.toString()) }
    var weightInput by remember { mutableStateOf(exercise.weightTarget.toString()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (setsCompleted >= exercise.sets) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = exercise.exerciseName, style = MaterialTheme.typography.titleMedium)
            Text(text = "Target: ${exercise.sets} Serie x ${exercise.repsTarget} reps, +${exercise.weightTarget}kg", style = MaterialTheme.typography.bodyMedium)
            
            Spacer(modifier = Modifier.height(8.dp))
            
            if (setsCompleted < exercise.sets) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = repsInput,
                        onValueChange = { repsInput = it },
                        label = { Text("Reps Fatte") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = { weightInput = it },
                        label = { Text("Peso Kg") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Button(
                    onClick = {
                        val reps = repsInput.toIntOrNull() ?: 0
                        val weight = weightInput.toFloatOrNull() ?: 0f
                        setsCompleted++
                        onSetComplete(reps, weight, setsCompleted)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Completa Serie ${setsCompleted + 1}")
                }
            } else {
                Text("Tutte le serie completate!", color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
