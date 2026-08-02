package com.example.calisthenicsapp.ui.programs

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import com.example.calisthenicsapp.ui.theme.NeonLime
import com.example.calisthenicsapp.ui.theme.NeonLime
import com.example.calisthenicsapp.ui.theme.DarkBackground
import com.example.calisthenicsapp.ui.theme.CardBackground

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.calisthenicsapp.data.entities.Program
import com.example.calisthenicsapp.viewmodel.CalisthenicsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgramsListScreen(
    viewModel: CalisthenicsViewModel,
    onProgramClick: (Program) -> Unit,
    onNavigateToStats: () -> Unit
) {
    val programs by viewModel.programs.collectAsState()
    
    val csvPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { viewModel.importCsv(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("I Miei Programmi") },
                actions = {
                    TextButton(onClick = onNavigateToStats) {
                        Text("Stats")
                    }
                    Button(onClick = { 
                        csvPickerLauncher.launch(arrayOf("text/csv", "text/comma-separated-values")) 
                    }) {
                        Text("Importa CSV")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { /* TODO: Crea programma manuale */ }) {
                Icon(Icons.Default.Add, contentDescription = "Aggiungi Programma")
            }
        }
    ) { paddingValues ->
        if (programs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("Nessun programma trovato. Importa un CSV o creane uno.")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(programs) { program ->
                    ProgramCard(program, onClick = { onProgramClick(program) })
                }
            }
        }
    }
}

@Composable
fun ProgramCard(program: Program, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = program.name, style = MaterialTheme.typography.titleLarge)
            if (!program.notes.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = program.notes, style = MaterialTheme.typography.bodyMedium)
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
