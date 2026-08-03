package com.example.calisthenicsapp.ui.programs

import android.net.Uri
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import com.example.calisthenicsapp.ui.theme.NeonLime
import com.example.calisthenicsapp.ui.theme.DarkBackground
import com.example.calisthenicsapp.ui.theme.CardBackground
import com.example.calisthenicsapp.ui.theme.TextWhite
import com.example.calisthenicsapp.ui.theme.TextGray

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.TotalCaloriesBurnedRecord
import com.example.calisthenicsapp.data.entities.Program
import com.example.calisthenicsapp.viewmodel.CalisthenicsViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgramsListScreen(
    viewModel: CalisthenicsViewModel,
    onProgramClick: (Program) -> Unit,
    onNavigateToStats: () -> Unit
) {
    val programs by viewModel.programs.collectAsState()
    val lastWorkoutDates by viewModel.lastWorkoutDates.collectAsState()
    var showAddProgramDialog by remember { mutableStateOf(false) }
    val weatherState by viewModel.weatherState.collectAsState()
    val todaySteps by viewModel.todaySteps.collectAsState()
    val todayCalories by viewModel.todayCalories.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            viewModel.fetchWeather(context)
        }
    }

    val healthPermissions = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(TotalCaloriesBurnedRecord::class)
    )

    val healthPermissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        if (granted.containsAll(healthPermissions)) {
            viewModel.fetchHealthData()
        }
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            viewModel.fetchWeather(context)
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }

        // Health Connect Permissions Check
        coroutineScope.launch {
            if (HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE) {
                val client = HealthConnectClient.getOrCreate(context)
                val granted = client.permissionController.getGrantedPermissions()
                if (granted.containsAll(healthPermissions)) {
                    viewModel.fetchHealthData()
                } else {
                    healthPermissionLauncher.launch(healthPermissions)
                }
            }
        }
    }
    
    val csvPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { viewModel.importCsv(it) }
    }

    if (showAddProgramDialog) {
        var programName by remember { mutableStateOf("") }
        var programNotes by remember { mutableStateOf("") }
        
        AlertDialog(
            onDismissRequest = { showAddProgramDialog = false },
            containerColor = CardBackground,
            title = { Text("Nuovo Allenamento", color = TextWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = programName,
                        onValueChange = { programName = it },
                        label = { Text("Nome Allenamento", color = TextGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonLime,
                            unfocusedBorderColor = TextGray,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        )
                    )
                    OutlinedTextField(
                        value = programNotes,
                        onValueChange = { programNotes = it },
                        label = { Text("Note (opzionale)", color = TextGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonLime,
                            unfocusedBorderColor = TextGray,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (programName.isNotBlank()) {
                            viewModel.createProgram(programName, programNotes)
                        }
                        showAddProgramDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = DarkBackground)
                ) {
                    Text("Crea")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddProgramDialog = false }) {
                    Text("Annulla", color = NeonLime)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("I Miei Programmi", fontWeight = FontWeight.Bold, color = NeonLime) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground),
                actions = {
                    TextButton(onClick = onNavigateToStats) {
                        Text("Stats", color = NeonLime)
                    }
                    TextButton(onClick = { 
                        csvPickerLauncher.launch(arrayOf("text/csv", "text/comma-separated-values")) 
                    }) {
                        Text("Importa CSV", color = NeonLime)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddProgramDialog = true }, containerColor = NeonLime) {
                Icon(Icons.Default.Add, contentDescription = "Aggiungi Programma", tint = DarkBackground)
            }
        },
        containerColor = DarkBackground
    ) { paddingValues ->
        if (programs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("Nessun programma trovato. Importa un CSV o creane uno.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    WeatherWidget(weatherState)
                }
                item {
                    HealthWidget(todaySteps, todayCalories)
                }
                items(programs, key = { it.id }) { program ->
                    ProgramCardSwipeable(
                        program = program,
                        lastDate = lastWorkoutDates[program.id],
                        onClick = { onProgramClick(program) },
                        onEdit = { newName -> viewModel.updateProgram(program.copy(name = newName)) },
                        onDelete = { viewModel.deleteProgram(program) }
                    )
                }
            }
        }
    }
}

@Composable
fun HealthWidget(steps: Long, calories: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "Passi", color = Color.Gray, fontSize = 14.sp)
                Text(text = "$steps", color = NeonLime, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "Calorie", color = Color.Gray, fontSize = 14.sp)
                Text(text = "${calories.toInt()} kcal", color = NeonLime, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgramCardSwipeable(program: Program, lastDate: Long?, onClick: () -> Unit, onEdit: (String) -> Unit, onDelete: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var editNameText by remember { mutableStateOf(program.name) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = CardBackground,
            title = { Text("Elimina Allenamento", color = Color.White) },
            text = { Text("Sei sicuro di voler eliminare '${program.name}'?", color = Color.LightGray) },
            confirmButton = {
                Button(
                    onClick = { 
                        showDeleteDialog = false
                        onDelete() 
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) { Text("Elimina", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Annulla", color = NeonLime) }
            }
        )
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = CardBackground,
            title = { Text("Rinomina Allenamento", color = Color.White) },
            text = {
                OutlinedTextField(
                    value = editNameText,
                    onValueChange = { editNameText = it },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = NeonLime,
                        unfocusedBorderColor = TextGray
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editNameText.isNotBlank()) {
                            onEdit(editNameText)
                        }
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = DarkBackground)
                ) {
                    Text("Salva")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Annulla", color = NeonLime) }
            }
        )
    }

    val dismissState = rememberDismissState(
        confirmValueChange = { dismissValue ->
            when (dismissValue) {
                DismissValue.DismissedToStart -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    showDeleteDialog = true
                    false
                }
                DismissValue.DismissedToEnd -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    editNameText = program.name
                    showEditDialog = true
                    false
                }
                else -> false
            }
        }
    )

    SwipeToDismiss(
        state = dismissState,
        background = {
            val direction = dismissState.dismissDirection
            val color by androidx.compose.animation.animateColorAsState(
                when (dismissState.targetValue) {
                    DismissValue.Default -> Color.Transparent
                    DismissValue.DismissedToEnd -> NeonLime
                    DismissValue.DismissedToStart -> Color(0xFFFF5252)
                }, label = ""
            )
            val alignment = when (direction) {
                DismissDirection.StartToEnd -> Alignment.CenterStart
                DismissDirection.EndToStart -> Alignment.CenterEnd
                else -> Alignment.Center
            }
            val icon = when (direction) {
                DismissDirection.StartToEnd -> Icons.Default.Edit
                DismissDirection.EndToStart -> Icons.Default.Delete
                else -> Icons.Default.Delete
            }
            val iconColor = when (direction) {
                DismissDirection.StartToEnd -> DarkBackground
                DismissDirection.EndToStart -> Color.White
                else -> Color.White
            }
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color, RoundedCornerShape(24.dp))
                    .padding(horizontal = 20.dp),
                contentAlignment = alignment
            ) {
                Icon(icon, contentDescription = null, tint = iconColor)
            }
        },
        dismissContent = {
            ProgramCard(program, lastDate, onClick)
        }
    )
}

@Composable
fun ProgramCard(program: Program, lastDate: Long?, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            CardBackground.copy(alpha = 0.9f),
                            CardBackground.copy(alpha = 0.6f)
                        )
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Text(
                    text = program.name, 
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                if (!program.notes.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = program.notes, 
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (lastDate != null) {
                    val dateStr = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date(lastDate))
                    Text(text = "Ultima esecuzione: $dateStr", color = NeonLime, fontSize = 12.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                }
            }
        }
    }
}


@Composable
fun WeatherWidget(weatherState: com.example.calisthenicsapp.data.WeatherState) {
    if (weatherState.isLoading) {
        Card(
            modifier = Modifier.fillMaxWidth().height(100.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = NeonLime)
            }
        }
        return
    }

    if (weatherState.error != null) {
        return
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = NeonLime),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "${weatherState.temperature}°C",
                    style = MaterialTheme.typography.headlineLarge,
                    color = DarkBackground,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = if (weatherState.isRaining) "Pioggia" else if (weatherState.isDay) "Soleggiato" else "Sereno",
                    color = DarkBackground.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Tramonto: ${weatherState.sunsetTime}",
                    color = DarkBackground.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Probabilità pioggia: ${weatherState.rainProbability}%",
                    color = DarkBackground.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
