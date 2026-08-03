package com.example.calisthenicsapp.wear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.Text
import com.google.android.gms.wearable.Wearable
import java.nio.charset.StandardCharsets
import android.view.WindowManager
import android.os.Vibrator
import android.os.VibrationEffect
import android.os.Build
import android.content.Context
import androidx.compose.foundation.lazy.items

class MainActivity : ComponentActivity() {

    // Stati condivisi (ideale in un ViewModel, per semplicità qui)
    private var isTimerActive by mutableStateOf(false)
    private var currentExercise by mutableStateOf("Nessun esercizio attivo")
    var currentNotes by mutableStateOf("")
    private var targetReps by mutableStateOf(0)
    
    // Per gestire il cambio reps sul watch
    private var repsDone by mutableStateOf(0)
    
    // Nuovi stati per serie e timer
    private var currentSet by mutableStateOf(1)
    private var totalSets by mutableStateOf(1)
    private var nextActionText by mutableStateOf("")
    
    private var programsList by mutableStateOf<List<Pair<Long, String>>>(emptyList())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        
        // Ascolta i messaggi dal telefono quando l'app è in foreground
        Wearable.getMessageClient(this).addListener { messageEvent ->
            val payload = String(messageEvent.data, StandardCharsets.UTF_8)
            when (messageEvent.path) {
                "/calisthenics/start_exercise" -> {
                    // payload formato: "NomeEsercizio|TargetReps|CurrentSet|TotalSets"
                    val parts = payload.split("|")
                    if (parts.isNotEmpty()) {
                        currentExercise = parts[0]
                        targetReps = parts.getOrNull(1)?.toIntOrNull() ?: 0
                        repsDone = targetReps
                        currentSet = parts.getOrNull(2)?.toIntOrNull() ?: 1
                        totalSets = parts.getOrNull(3)?.toIntOrNull() ?: 1
                        currentNotes = parts.getOrNull(4)?.let { String(android.util.Base64.decode(it, android.util.Base64.DEFAULT)) } ?: ""
                    }
                }
                "/calisthenics/start_timer" -> {
                    isTimerActive = true
                    nextActionText = payload
                }
                "/calisthenics/stop_timer" -> {
                    isTimerActive = false
                }
                "/calisthenics/timer_warning" -> {
                    vibrateWarning()
                }
                "/calisthenics/timer_finished" -> {
                    vibrateFinished()
                }
                "/calisthenics/programs_list" -> {
                    val parts = payload.split("|")
                    programsList = parts.mapNotNull {
                        val p = it.split(":")
                        if (p.size >= 2) Pair(p[0].toLongOrNull() ?: -1L, p[1]) else null
                    }
                }
            }
        }

        if (currentExercise == "Nessun esercizio attivo") {
            sendMessageToPhone("/calisthenics/request_programs", ByteArray(0))
        }

        setContent {
            WearApp(
                isTimerActive = isTimerActive,
                currentNotes = currentNotes,
                currentExercise = currentExercise,
                repsDone = repsDone,
                currentSet = currentSet,
                totalSets = totalSets,
                nextActionText = nextActionText,
                programsList = programsList,
                onRepsChanged = { repsDone = it },
                onSetCompleted = { sendSetCompleted(repsDone) },
                onTimerAdjust = { sendTimerAdjust(it) },
                onProgramSelected = { id ->
                    sendMessageToPhone("/calisthenics/start_program", id.toString().toByteArray(StandardCharsets.UTF_8))
                },
                onWorkoutFinished = { save ->
                    val payload = if (save) "yes" else "no"
                    sendMessageToPhone("/calisthenics/finish_workout", payload.toByteArray(StandardCharsets.UTF_8))
                    currentExercise = "Nessun esercizio attivo"
                    sendMessageToPhone("/calisthenics/request_programs", ByteArray(0))
                }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        sendMessageToPhone("/calisthenics/sync_state", ByteArray(0))
    }
    
    private fun sendSetCompleted(reps: Int) {
        // Invia messaggio al telefono
        val data = "$reps|0.0".toByteArray(StandardCharsets.UTF_8)
        sendMessageToPhone("/calisthenics/set_completed", data)
        // Simuliamo l'avvio del timer locale in attesa che il telefono confermi
        nextActionText = "Caricamento..."
        isTimerActive = true
    }
    
    private fun sendTimerAdjust(delta: Int) {
        val data = "$delta".toByteArray(StandardCharsets.UTF_8)
        sendMessageToPhone("/calisthenics/adjust_timer", data)
    }

    private fun sendMessageToPhone(path: String, data: ByteArray) {
        val nodeClient = Wearable.getNodeClient(this)
        nodeClient.connectedNodes.addOnSuccessListener { nodes ->
            nodes.forEach { node ->
                Wearable.getMessageClient(this).sendMessage(node.id, path, data)
            }
        }
    }
    
    private fun vibrateWarning() {
        val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val timings = longArrayOf(0, 100, 100, 100, 100, 100) // 3 vibrazioni brevi
            val amplitudes = intArrayOf(0, VibrationEffect.DEFAULT_AMPLITUDE, 0, VibrationEffect.DEFAULT_AMPLITUDE, 0, VibrationEffect.DEFAULT_AMPLITUDE)
            vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        } else {
            vibrator.vibrate(longArrayOf(0, 100, 100, 100, 100, 100), -1)
        }
    }
    
    private fun vibrateFinished() {
        val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(1000, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            vibrator.vibrate(1000)
        }
    }
}

@Composable
fun WearApp(
    isTimerActive: Boolean,
    currentNotes: String,
    currentExercise: String,
    repsDone: Int,
    currentSet: Int,
    totalSets: Int,
    nextActionText: String,
    programsList: List<Pair<Long, String>>,
    onRepsChanged: (Int) -> Unit,
    onSetCompleted: () -> Unit,
    onTimerAdjust: (Int) -> Unit,
    onProgramSelected: (Long) -> Unit,
    onWorkoutFinished: (Boolean) -> Unit
) {
    val DarkBackground = Color.Black
    val NeonLime = Color(0xFFD4FF32)
    val TextWhite = Color(0xFFFFFFFF)
    val context = LocalContext.current

    var showNotesDialog by remember { mutableStateOf(false) }

    if (showNotesDialog) {
        androidx.wear.compose.material.dialog.Dialog(
            showDialog = showNotesDialog,
            onDismissRequest = { showNotesDialog = false }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DarkBackground)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text("Note", color = NeonLime, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(currentNotes, color = TextWhite, fontSize = 12.sp, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { showNotesDialog = false },
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color.DarkGray)
                    ) {
                        Text("Chiudi", color = TextWhite, fontSize = 10.sp)
                    }
                }
            }
        }
    }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentAlignment = Alignment.Center
    ) {
        if (isTimerActive) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(16.dp)
            ) {
                Text("Recupero", color = NeonLime, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Spacer(modifier = Modifier.height(4.dp))
                if (nextActionText.isNotEmpty()) {
                    Text(
                        text = "Prossimo:\n$nextActionText", 
                        color = Color.White, 
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 16.sp,
                        maxLines = 4
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(
                        onClick = { onTimerAdjust(-15) },
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color.DarkGray)
                    ) {
                        Text("-15s", color = TextWhite)
                    }
                    Button(
                        onClick = { onTimerAdjust(15) },
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color.DarkGray)
                    ) {
                        Text("+15s", color = TextWhite)
                    }
                }
            }
        } else if (currentExercise == "Nessun esercizio attivo") {
            if (programsList.isEmpty()) {
                Text("In attesa...", color = Color.LightGray)
            } else {
                androidx.compose.foundation.lazy.LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 24.dp)
                ) {
                    item {
                        Text("Seleziona Allenamento", color = NeonLime, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    }
                    items(programsList) { program ->
                        Button(
                            onClick = { onProgramSelected(program.first) },
                            colors = ButtonDefaults.buttonColors(backgroundColor = Color.DarkGray),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(program.second, color = TextWhite, textAlign = TextAlign.Center, maxLines = 2)
                        }
                    }
                }
            }
        } else if (currentExercise == "Finito!") {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(16.dp).fillMaxSize()
            ) {
                Text(
                    text = "Allenamento Completato!\nVuoi salvarlo?",
                    color = NeonLime,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { onWorkoutFinished(true) },
                        colors = ButtonDefaults.buttonColors(backgroundColor = NeonLime, contentColor = DarkBackground)
                    ) {
                        Text("Si", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { onWorkoutFinished(false) },
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color.Red, contentColor = Color.White)
                    ) {
                        Text("No", fontWeight = FontWeight.Bold)
                    }
                }            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Serie $currentSet di $totalSets",
                    color = NeonLime,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = currentExercise,
                    color = TextWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                if (currentNotes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    androidx.wear.compose.material.Button(
                        onClick = { showNotesDialog = true },
                        modifier = Modifier.height(24.dp),
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color.DarkGray)
                    ) {
                        Text("Note", color = NeonLime, fontSize = 12.sp)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = { onRepsChanged(maxOf(0, repsDone - 1)) }) { Text("-") }
                    Text(
                        text = "$repsDone",
                        color = NeonLime,
                        fontSize = 24.sp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Button(onClick = { onRepsChanged(repsDone + 1) }) { Text("+") }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = onSetCompleted,
                    colors = ButtonDefaults.buttonColors(backgroundColor = NeonLime, contentColor = DarkBackground),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Fatto", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
