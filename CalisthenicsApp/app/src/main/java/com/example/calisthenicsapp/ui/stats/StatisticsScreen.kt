package com.example.calisthenicsapp.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.calisthenicsapp.viewmodel.CalisthenicsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    viewModel: CalisthenicsViewModel,
    onBack: () -> Unit
) {
    val exerciseNames by viewModel.getLoggedExerciseNames().collectAsState(initial = emptyList())
    var selectedExercise by remember { mutableStateOf<String?>(null) }
    
    LaunchedEffect(exerciseNames) {
        if (selectedExercise == null && exerciseNames.isNotEmpty()) {
            selectedExercise = exerciseNames.first()
        }
    }

    val progress = selectedExercise?.let { 
        viewModel.getProgressForExercise(it).collectAsState(initial = emptyList()).value 
    } ?: emptyList()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Statistiche") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Indietro")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            if (exerciseNames.isEmpty()) {
                Text("Nessuna statistica disponibile. Completa qualche allenamento prima!")
            } else {
                Text("Seleziona Esercizio:", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.height(100.dp)) {
                    items(exerciseNames) { name ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            RadioButton(
                                selected = (name == selectedExercise),
                                onClick = { selectedExercise = name }
                            )
                            Text(text = name)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                if (progress.isNotEmpty()) {
                    Text("Andamento Ripetizioni Massime", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    LineChart(
                        data = progress.map { it.maxReps.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        lineColor = MaterialTheme.colorScheme.primary
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text("Andamento Carico Zavorra (Kg)", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    LineChart(
                        data = progress.map { it.maxWeight },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        lineColor = MaterialTheme.colorScheme.secondary
                    )
                } else {
                    Text("Nessun dato per l'esercizio selezionato.")
                }
            }
        }
    }
}

@Composable
fun LineChart(
    data: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color
) {
    if (data.isEmpty()) return
    
    Canvas(modifier = modifier) {
        val maxDataValue = data.maxOrNull() ?: 1f
        // Evitiamo divisioni per zero dando un minimo di altezza
        val yMultiplier = if (maxDataValue > 0) size.height / maxDataValue else 0f
        
        val xStep = if (data.size > 1) size.width / (data.size - 1) else size.width

        val path = Path()
        
        data.forEachIndexed { index, value ->
            val x = index * xStep
            val y = size.height - (value * yMultiplier)
            
            if (index == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
            
            drawCircle(
                color = lineColor,
                radius = 4.dp.toPx(),
                center = Offset(x, y)
            )
        }
        
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 2.dp.toPx())
        )
    }
}
