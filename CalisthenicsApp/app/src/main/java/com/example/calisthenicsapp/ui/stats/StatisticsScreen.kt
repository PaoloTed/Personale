package com.example.calisthenicsapp.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.ui.text.style.TextAlign
import com.example.calisthenicsapp.data.entities.WorkoutHistory
import com.example.calisthenicsapp.ui.theme.*
import com.example.calisthenicsapp.viewmodel.CalisthenicsViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.max

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    viewModel: CalisthenicsViewModel
) {
    val exerciseNames by viewModel.getLoggedExerciseNames().collectAsState(initial = emptyList())
    val workoutHistories by viewModel.getAllWorkoutHistories().collectAsState(initial = emptyList())
    
    var selectedExercise by remember { mutableStateOf<String?>(null) }
    var selectedDate by remember { mutableStateOf<java.time.LocalDate?>(null) }
    
    LaunchedEffect(exerciseNames) {
        if (selectedExercise == null && exerciseNames.isNotEmpty()) {
            selectedExercise = exerciseNames.first()
        }
    }

    val savedExercises by viewModel.savedExercises.collectAsState()
    val savedExercise = savedExercises.find { it.name == selectedExercise }
    
    val progress = selectedExercise?.let { 
        viewModel.getProgressForExercise(it).collectAsState(initial = emptyList()).value 
    } ?: emptyList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp)
    ) {
        Text(
            text = "Statistiche",
            color = TextWhite,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp, top = 24.dp)
        )
        
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            contentPadding = PaddingValues(bottom = 100.dp) // padding for bottom nav
        ) {
            
            // Heatmap Section
            item {
                Text("La tua costanza", color = TextWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                HeatmapWidget(workoutHistories) { clickedDate ->
                    selectedDate = clickedDate
                }
            }
            
            // Stats & Charts
            item {
                if (exerciseNames.isEmpty()) {
                    Text("Nessuna statistica disponibile. Completa qualche allenamento prima!", color = TextGray)
                } else {
                    Text("Andamento Esercizio:", color = TextWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Selettore Esercizi
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(exerciseNames) { name ->
                            val isSelected = name == selectedExercise
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedExercise = name },
                                label = { Text(name, color = if (isSelected) DarkBackground else TextWhite) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonLime,
                                    containerColor = CardBackground
                                )
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    if (savedExercise?.notes?.isNotBlank() == true) {
                        Text("Nota: ${savedExercise!!.notes}", color = NeonLime, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    if (progress.isNotEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = CardBackground),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text("Ripetizioni Massime", color = TextWhite, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(16.dp))
                                LineChart(
                                    data = progress.map { it.maxReps.toFloat() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp),
                                    lineColor = NeonLime,
                                    unitLabel = "reps"
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = CardBackground),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text("Carico Zavorra (Kg)", color = TextWhite, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(16.dp))
                                LineChart(
                                    data = progress.map { it.maxWeight },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp),
                                    lineColor = NeonPurple,
                                    unitLabel = "kg"
                                )
                            }
                        }
                    } else {
                        Text("Nessun dato per l'esercizio selezionato.", color = TextGray)
                    }
                }
            }
            
            // History Logs
            item {
                Text("Cronologia (History)", color = TextWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                
                if (workoutHistories.isEmpty()) {
                    Text("Nessun allenamento registrato.", color = TextGray)
                } else {
                    val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy - HH:mm").withZone(ZoneId.systemDefault())
                    workoutHistories.take(10).forEach { history ->
                        val dateStr = formatter.format(Instant.ofEpochMilli(history.date))
                        HistoryCard(history, dateStr)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
    
    if (selectedDate != null) {
        val zone = ZoneId.systemDefault()
        val workoutsOnDate = workoutHistories.filter {
            Instant.ofEpochMilli(it.date).atZone(zone).truncatedTo(ChronoUnit.DAYS).toLocalDate() == selectedDate
        }
        
        AlertDialog(
            onDismissRequest = { selectedDate = null },
            containerColor = CardBackground,
            title = { Text("Allenamenti del ${selectedDate}", color = TextWhite, fontWeight = FontWeight.Bold) },
            text = {
                if (workoutsOnDate.isEmpty()) {
                    Text("Nessun allenamento in questa data.", color = TextGray)
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp)
                    ) {
                        items(workoutsOnDate) { history ->
                            val formatter = DateTimeFormatter.ofPattern("HH:mm").withZone(zone)
                            val timeStr = formatter.format(Instant.ofEpochMilli(history.date))
                            HistoryCard(history, timeStr)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedDate = null }) {
                    Text("Chiudi", color = NeonLime)
                }
            }
        )
    }
}

@Composable
fun HeatmapWidget(histories: List<WorkoutHistory>, onDateClick: (java.time.LocalDate) -> Unit) {
    val zone = ZoneId.systemDefault()
    val workoutsPerDay = histories.groupBy { 
        Instant.ofEpochMilli(it.date).atZone(zone).truncatedTo(ChronoUnit.DAYS).toLocalDate()
    }.mapValues { it.value.size }

    var currentMonth by remember { mutableStateOf(java.time.YearMonth.now()) }
    val daysInMonth = currentMonth.lengthOfMonth()
    val firstDayOfWeek = currentMonth.atDay(1).dayOfWeek.value // 1 (Mon) - 7 (Sun)
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Month Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { currentMonth = currentMonth.minusMonths(1) }) {
                    Text("<", color = TextWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "${currentMonth.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${currentMonth.year}",
                    color = TextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                IconButton(onClick = { currentMonth = currentMonth.plusMonths(1) }) {
                    Text(">", color = TextWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Days of Week Header
            val daysOfWeek = listOf("Lun", "Mar", "Mer", "Gio", "Ven", "Sab", "Dom")
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                daysOfWeek.forEach { day ->
                    Text(text = day, color = TextGray, fontSize = 12.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Calendar Grid
            val totalCells = daysInMonth + (firstDayOfWeek - 1)
            val rows = Math.ceil(totalCells / 7.0).toInt()
            
            for (r in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    for (c in 0..6) {
                        val cellIndex = (r * 7) + c
                        val dayOfMonth = cellIndex - (firstDayOfWeek - 2)
                        
                        if (dayOfMonth in 1..daysInMonth) {
                            val date = currentMonth.atDay(dayOfMonth)
                            val workoutCount = workoutsPerDay[date] ?: 0
                            
                            val bgColor = when {
                                workoutCount > 1 -> NeonLime
                                workoutCount == 1 -> NeonLime.copy(alpha = 0.5f)
                                else -> DarkBackground.copy(alpha = 0.5f)
                            }
                            val textColor = if (workoutCount > 0) DarkBackground else TextWhite
                            
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(2.dp)
                                    .background(bgColor, RoundedCornerShape(8.dp))
                                    .clickable { onDateClick(date) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "$dayOfMonth", color = textColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f).aspectRatio(1f).padding(2.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryCard(history: WorkoutHistory, date: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardNeonPurple.copy(alpha = 0.9f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = history.programNameSnapshot, color = DarkBackground, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = date, color = DarkBackground.copy(alpha = 0.8f), fontSize = 14.sp)
                
                if (history.durationSeconds > 0) {
                    val minutes = history.durationSeconds / 60
                    val seconds = history.durationSeconds % 60
                    Text(text = "Durata: ${minutes}m ${seconds}s", color = DarkBackground.copy(alpha = 0.9f), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
                
                if (!history.notes.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Note: ${history.notes}", color = DarkBackground, fontSize = 14.sp, fontStyle = FontStyle.Italic)
                }
            }
        }
    }
}

@Composable
fun LineChart(
    data: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color,
    unitLabel: String = ""
) {
    if (data.isEmpty()) return
    
    val textMeasurer = rememberTextMeasurer()
    
    Canvas(modifier = modifier) {
        val maxDataValue = max(data.maxOrNull() ?: 1f, 1f)
        val minDataValue = 0f
        val range = maxDataValue - minDataValue
        
        val yMultiplier = size.height / range
        val yAxisPadding = 40.dp.toPx()
        val availableWidth = size.width - yAxisPadding
        val xStep = if (data.size > 1) availableWidth / (data.size - 1) else availableWidth

        val path = Path()
        
        data.forEachIndexed { index, value ->
            val x = yAxisPadding + index * xStep
            val y = size.height - ((value - minDataValue) * yMultiplier)
            val safeY = y.coerceIn(4.dp.toPx(), size.height - 4.dp.toPx())
            
            if (index == 0) {
                path.moveTo(x, safeY)
            } else {
                path.lineTo(x, safeY)
            }
            
            drawCircle(
                color = lineColor,
                radius = 4.dp.toPx(),
                center = Offset(x, safeY)
            )
            
            val textLayoutResult = textMeasurer.measure(
                text = "${value.toInt()} $unitLabel",
                style = TextStyle(color = TextWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            )
            
            drawText(
                textLayoutResult = textLayoutResult,
                topLeft = Offset(
                    x = 0f,
                    y = safeY - (textLayoutResult.size.height / 2)
                )
            )
        }
        
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 3.dp.toPx())
        )
    }
}
